package com.glasslauncher.data.repository

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.net.Uri
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import androidx.compose.ui.graphics.ImageBitmap
import com.glasslauncher.data.local.FavoriteAppDao
import com.glasslauncher.data.local.HiddenAppDao
import com.glasslauncher.data.local.RecentAppDao
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.FavoriteAppEntity
import com.glasslauncher.data.model.HiddenAppEntity
import com.glasslauncher.data.model.RecentAppEntity
import com.glasslauncher.system.IconPackManager
import com.glasslauncher.system.LoadedAppIcon
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val launcherApps: LauncherApps,
    private val userManager: UserManager,
    private val favoriteAppDao: FavoriteAppDao,
    private val hiddenAppDao: HiddenAppDao,
    private val recentAppDao: RecentAppDao,
    private val iconPackManager: IconPackManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _installedApps = MutableStateFlow<List<AppInfo>>(emptyList())
    val installedApps: StateFlow<List<AppInfo>> = _installedApps.asStateFlow()

    val favorites: Flow<List<FavoriteAppEntity>> = favoriteAppDao.observeAll()
    val hiddenApps: Flow<List<HiddenAppEntity>> = hiddenAppDao.observeAll()
    val recentApps: Flow<List<RecentAppEntity>> = recentAppDao.observeRecent(limit = 6)

    private val callback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) = refreshApps()
        override fun onPackageAdded(packageName: String, user: UserHandle) = refreshApps()
        override fun onPackageChanged(packageName: String, user: UserHandle) = refreshApps()
        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = refreshApps()
        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) = refreshApps()
    }

    init {
        launcherApps.registerCallback(callback)
        refreshApps()
    }

    fun refreshApps() {
        scope.launch {
            val profiles = userManager.userProfiles
            val result = mutableListOf<AppInfo>()
            for (profile in profiles) {
                val serial = userManager.getSerialNumberForUser(profile)
                val activities = launcherApps.getActivityList(null, profile)
                for (info in activities) {
                    val pkg = info.componentName.packageName
                    if (pkg == context.packageName) continue
                    val cls = info.componentName.className
                    val label = info.label?.toString()?.trim().orEmpty().ifBlank { pkg }
                    val firstChar = label.firstOrNull()?.uppercaseChar() ?: '#'
                    val sortKey = if (firstChar in 'A'..'Z') firstChar else '#'
                    result += AppInfo(
                        componentKey = "$pkg/$cls#$serial",
                        packageName = pkg,
                        className = cls,
                        userSerial = serial,
                        label = label,
                        sortKey = sortKey
                    )
                }
            }
            val sorted = result.sortedWith(compareBy<AppInfo> { it.sortKey == '#' }.thenBy { it.label.lowercase() })
            _installedApps.value = sorted

            // Seed sensible universal favorites on first install
            val existingFavs = favoriteAppDao.getAll()
            if (existingFavs.isEmpty() && sorted.isNotEmpty()) {
                restoreDefaultFavorites()
            }
        }
    }

    fun getCachedIcon(app: AppInfo): LoadedAppIcon? =
        iconPackManager.getCachedIcon(app.packageName, app.className)

    suspend fun loadIcon(app: AppInfo): LoadedAppIcon? {
        val user = userManager.getUserForSerialNumber(app.userSerial) ?: Process.myUserHandle()
        val component = ComponentName(app.packageName, app.className)
        return iconPackManager.loadIconBitmap(app.packageName, app.className) {
            runCatching {
                launcherApps.getActivityList(app.packageName, user)
                    .firstOrNull { it.componentName == component }
                    ?.getBadgedIcon(0)
            }.getOrNull()
        }
    }

    suspend fun prewarmIcons(apps: List<AppInfo>) {
        apps.take(24).forEach { loadIcon(it) }
    }

    fun launchApp(app: AppInfo) {
        val user = userManager.getUserForSerialNumber(app.userSerial) ?: Process.myUserHandle()
        val component = ComponentName(app.packageName, app.className)
        runCatching {
            val sourceBounds = com.glasslauncher.system.GestureNavContractHandler.getHomeIconRect(app.packageName)
            launcherApps.startMainActivity(component, user, sourceBounds, null)
            scope.launch {
                recentAppDao.upsert(RecentAppEntity(app.componentKey, System.currentTimeMillis()))
            }
        }
    }

    /** True when the app is a user-installed package that can be removed (not a system or folder entry). */
    fun canUninstall(app: AppInfo): Boolean {
        if (app.componentKey.startsWith("folder:")) return false
        val user = userManager.getUserForSerialNumber(app.userSerial) ?: Process.myUserHandle()
        val info = runCatching { launcherApps.getApplicationInfo(app.packageName, 0, user) }.getOrNull()
            ?: return false
        return isUserUninstallable(info.flags)
    }

    /** Opens the system uninstall confirmation for the app's package and profile. */
    fun requestUninstall(app: AppInfo): Boolean {
        val user = userManager.getUserForSerialNumber(app.userSerial) ?: Process.myUserHandle()
        val intent = Intent(Intent.ACTION_DELETE, Uri.fromParts("package", app.packageName, null)).apply {
            putExtra(Intent.EXTRA_USER, user)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun launchPackage(packageName: String): Boolean {
        val intent = context.packageManager.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    suspend fun toggleFavorite(app: AppInfo) {
        val current = favoriteAppDao.getAll()
        if (current.any { it.componentKey == app.componentKey }) {
            favoriteAppDao.delete(app.componentKey)
        } else {
            favoriteAppDao.upsert(FavoriteAppEntity(app.componentKey, position = current.size))
        }
    }

    suspend fun renameFavorite(app: AppInfo, newLabel: String?) {
        val current = favoriteAppDao.getAll().firstOrNull { it.componentKey == app.componentKey } ?: return
        val cleaned = newLabel?.trim()?.takeIf { it.isNotBlank() }
        favoriteAppDao.upsert(current.copy(customLabel = cleaned))
    }

    fun hasUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
        return mode == AppOpsManager.MODE_ALLOWED
    }

    suspend fun getMostUsedPackages(): Map<String, Long> = withContext(Dispatchers.IO) {
        if (!hasUsageStatsPermission()) return@withContext emptyMap()
        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return@withContext emptyMap()
        val end = System.currentTimeMillis()
        val start = end - 7L * 24 * 60 * 60 * 1000
        runCatching {
            usm.queryUsageStats(UsageStatsManager.INTERVAL_WEEKLY, start, end)
                .orEmpty()
                .groupBy { it.packageName }
                .mapValues { (_, stats) -> stats.sumOf { it.totalTimeInForeground } }
                .filterValues { it > 0L }
        }.getOrDefault(emptyMap())
    }

    suspend fun restoreDefaultFavorites() {
        val sorted = _installedApps.value
        if (sorted.isEmpty()) return

        val existing = favoriteAppDao.getAll()
        existing.forEach { favoriteAppDao.delete(it.componentKey) }

        val restored = mutableListOf<FavoriteAppEntity>()
        fun addFirstMatching(vararg pkgs: String) {
            val match = pkgs.firstNotNullOfOrNull { pkg -> sorted.firstOrNull { it.packageName == pkg } }
            if (match != null && restored.none { it.componentKey == match.componentKey }) {
                restored += FavoriteAppEntity(componentKey = match.componentKey, position = restored.size)
            }
        }

        // Universal cross-OEM defaults (Pixel, Samsung, OnePlus, Nothing, Xiaomi, etc.)
        addFirstMatching("com.google.android.dialer", "com.samsung.android.dialer", "com.android.dialer")
        addFirstMatching("com.google.android.apps.messaging", "com.samsung.android.messaging", "com.android.mms")
        addFirstMatching("com.android.chrome", "org.mozilla.firefox", "com.brave.browser", "com.sec.android.app.sbrowser")
        addFirstMatching("com.google.android.GoogleCamera", "com.sec.android.app.camera", "com.oplus.camera", "com.android.camera", "com.android.camera2")
        addFirstMatching("com.google.android.youtube")
        addFirstMatching("com.spotify.music", "com.google.android.apps.youtube.music")

        if (restored.size < 6) {
            for (app in sorted) {
                if (restored.size >= 6) break
                if (restored.none { it.componentKey == app.componentKey }) {
                    restored += FavoriteAppEntity(componentKey = app.componentKey, position = restored.size)
                }
            }
        }

        if (restored.isNotEmpty()) {
            favoriteAppDao.upsertAll(restored)
        }
    }

    suspend fun setHidden(componentKey: String, hidden: Boolean) {
        if (hidden) {
            hiddenAppDao.insert(HiddenAppEntity(componentKey))
            favoriteAppDao.delete(componentKey)
        } else {
            hiddenAppDao.delete(componentKey)
        }
    }

    suspend fun moveFavorite(componentKey: String, delta: Int) {
        val current = favoriteAppDao.getAll().toMutableList()
        val idx = current.indexOfFirst { it.componentKey == componentKey }
        if (idx == -1) return
        val targetIdx = (idx + delta).coerceIn(0, current.lastIndex)
        if (targetIdx == idx) return
        val item = current.removeAt(idx)
        current.add(targetIdx, item)
        val reindexed = current.mapIndexed { pos, entity -> entity.copy(position = pos) }
        favoriteAppDao.upsertAll(reindexed)
    }

    suspend fun addAppToFolder(parentKey: String, childKey: String) {
        if (parentKey == childKey) return
        val current = favoriteAppDao.getAll().firstOrNull { it.componentKey == parentKey } ?: return
        val existing = parseFolderKeys(current.folderItemsJson).toMutableList()
        if (childKey !in existing) {
            existing.add(childKey)
            favoriteAppDao.upsert(current.copy(folderItemsJson = Json.encodeToString(existing)))
        }
    }

    suspend fun removeAppFromFolder(parentKey: String, childKey: String) {
        val current = favoriteAppDao.getAll().firstOrNull { it.componentKey == parentKey } ?: return
        val existing = parseFolderKeys(current.folderItemsJson).toMutableList()
        if (existing.remove(childKey)) {
            favoriteAppDao.upsert(current.copy(folderItemsJson = Json.encodeToString(existing)))
        }
    }

    fun getAppShortcuts(app: AppInfo): List<ShortcutInfo> {
        if (!launcherApps.hasShortcutHostPermission()) return emptyList()
        val user = userManager.getUserForSerialNumber(app.userSerial) ?: Process.myUserHandle()
        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(app.packageName)
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
            )
        }
        return runCatching {
            launcherApps.getShortcuts(query, user).orEmpty().take(4)
        }.getOrDefault(emptyList())
    }

    fun launchShortcut(shortcut: ShortcutInfo) {
        runCatching {
            launcherApps.startShortcut(shortcut, null, null)
        }
    }

    fun parseFolderKeys(json: String): List<String> = runCatching {
        Json.decodeFromString<List<String>>(json)
    }.getOrDefault(emptyList())
}

/** System apps cannot be uninstalled by the user; only their updates can be removed from App info. */
internal fun isUserUninstallable(flags: Int): Boolean = (flags and ApplicationInfo.FLAG_SYSTEM) == 0
