package com.glasslauncher.ui.home

import com.glasslauncher.ui.settings.applyTo
import com.glasslauncher.ui.settings.ThemePart
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import com.glasslauncher.data.repository.shareJson
import android.content.pm.ShortcutInfo
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.glasslauncher.BuildConfig
import com.glasslauncher.data.local.SettingsDataStore
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.CalendarEventInfo
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconPackInfo
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.WidgetStackItemEntity
import com.glasslauncher.data.model.WidgetType
import com.glasslauncher.data.repository.AppRepository
import com.glasslauncher.data.repository.BackupRepository
import com.glasslauncher.data.repository.CalendarRepository
import com.glasslauncher.data.repository.ContactRepository
import com.glasslauncher.data.repository.GoogleSuggestRepository
import com.glasslauncher.data.repository.InlineNotificationInfo
import com.glasslauncher.data.repository.InstantAnswer
import com.glasslauncher.data.repository.InstantAnswerRepository
import com.glasslauncher.data.repository.LiveWeatherInfo
import com.glasslauncher.data.repository.NotificationRepository
import com.glasslauncher.data.repository.QuickContactInfo
import com.glasslauncher.data.repository.UpdateInfo
import com.glasslauncher.data.repository.UpdateRepository
import com.glasslauncher.data.repository.WallpaperRepository
import com.glasslauncher.data.repository.WeatherRepository
import com.glasslauncher.data.repository.WidgetRepository
import com.glasslauncher.system.AppWidgetHostManager
import com.glasslauncher.system.AvailableWidgetInfo
import com.glasslauncher.system.IconPackManager
import com.glasslauncher.system.LauncherAccessibilityService
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.system.MediaPlaybackState
import com.glasslauncher.system.MediaSessionMonitor
import com.glasslauncher.ui.drawer.rankAppMatches
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.persistentSetOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.collections.immutable.toImmutableSet
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class PermissionSnapshot(
    val hasContacts: Boolean = false,
    val hasNotificationAccess: Boolean = false,
    val hasAccessibility: Boolean = false,
    val hasUsageStats: Boolean = false,
    val hasLocation: Boolean = false,
    val isDefaultLauncher: Boolean = true
)

@Immutable
data class CitySearchState(
    val query: String = "",
    val results: ImmutableList<com.glasslauncher.data.repository.WeatherCity> = persistentListOf(),
    val isSearching: Boolean = false,
    val failed: Boolean = false
)

@Immutable
data class HomeUiState(
    val settings: LauncherSettings = LauncherSettings(),
    val settingsLoaded: Boolean = false,
    val favorites: ImmutableList<AppInfo> = persistentListOf(),
    val folderAppsByParent: ImmutableMap<String, ImmutableList<AppInfo>> = persistentMapOf(),
    val allApps: ImmutableList<AppInfo> = persistentListOf(),
    val hiddenAppsList: ImmutableList<AppInfo> = persistentListOf(),
    val recentApps: ImmutableList<AppInfo> = persistentListOf(),
    val hiddenKeys: ImmutableSet<String> = persistentSetOf(),
    val favoriteKeys: ImmutableSet<String> = persistentSetOf(),
    val installedIconPacks: ImmutableList<IconPackInfo> = persistentListOf(),
    val upcomingEvents: ImmutableList<CalendarEventInfo> = persistentListOf(),
    val nextEvent: CalendarEventInfo? = null,
    val hasCalendarPermission: Boolean = false,
    val nextAlarmLabel: String? = null
)

@OptIn(FlowPreview::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appRepository: AppRepository,
    private val wallpaperRepository: WallpaperRepository,
    private val calendarRepository: CalendarRepository,
    private val weatherRepository: WeatherRepository,
    private val contactRepository: ContactRepository,
    private val updateRepository: UpdateRepository,
    private val googleSuggestRepository: GoogleSuggestRepository,
    private val instantAnswerRepository: InstantAnswerRepository,
    private val notificationRepository: NotificationRepository,
    private val widgetRepository: WidgetRepository,
    private val spaces: com.glasslauncher.data.repository.SpaceRepository,
    private val backupRepository: BackupRepository,
    private val savedThemeRepository: com.glasslauncher.data.repository.SavedThemeRepository,
    private val appWidgetHostManager: AppWidgetHostManager,
    private val settingsDataStore: SettingsDataStore,
    private val iconPackManager: IconPackManager,
    private val mediaSessionMonitor: MediaSessionMonitor
) : ViewModel() {

    val mediaState: StateFlow<MediaPlaybackState> = mediaSessionMonitor.state
    val notificationsByPackage: StateFlow<ImmutableMap<String, InlineNotificationInfo>> =
        notificationRepository.notificationsByPackage
    val stackedWidgets: StateFlow<ImmutableList<WidgetStackItemEntity>> = widgetRepository.widgetStack
        .combine(MutableStateFlow(Unit)) { list, _ -> list.toImmutableList() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, persistentListOf())

    val savedThemes: StateFlow<ImmutableList<com.glasslauncher.data.repository.SavedTheme>> =
        savedThemeRepository.savedThemes
            .combine(MutableStateFlow(Unit)) { list, _ -> list.toImmutableList() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, persistentListOf())

    private val _parallaxNeedsPhotoHint = MutableStateFlow(false)
    val parallaxNeedsPhotoHint: StateFlow<Boolean> = _parallaxNeedsPhotoHint.asStateFlow()

    private val _homeGestureEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val homeGestureEvents: SharedFlow<Unit> = _homeGestureEvents.asSharedFlow()

    private val _replayOnboardingEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val replayOnboardingEvents: SharedFlow<Unit> = _replayOnboardingEvents.asSharedFlow()

    fun onHomeGestureTriggered() {
        _homeGestureEvents.tryEmit(Unit)
    }

    fun requestOnboardingPreview() {
        _replayOnboardingEvents.tryEmit(Unit)
    }

    fun listAvailableWidgets(): List<AvailableWidgetInfo> = appWidgetHostManager.listInstalledWidgets()

    fun addAppWidget(appWidgetId: Int, provider: android.content.ComponentName, label: String) {
        viewModelScope.launch { widgetRepository.addAppWidget(appWidgetId, provider, label) }
    }

    fun addBuiltInWidget(type: WidgetType, label: String) {
        viewModelScope.launch { widgetRepository.addBuiltInWidget(type, label) }
    }

    fun removeWidget(item: WidgetStackItemEntity) {
        viewModelScope.launch { widgetRepository.removeWidget(item) }
    }

    fun moveWidget(id: Long, delta: Int) {
        viewModelScope.launch { widgetRepository.moveWidget(id, delta) }
    }

    fun restoreDefaultFavorites() {
        viewModelScope.launch { appRepository.restoreDefaultFavorites() }
    }

    fun exportBackup(uri: Uri) {
        viewModelScope.launch { backupRepository.exportToUri(uri) }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch { backupRepository.importFromUri(uri) }
    }

    fun openAppInfo(app: AppInfo) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", app.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun canUninstall(app: AppInfo): Boolean = appRepository.canUninstall(app)

    fun uninstallApp(app: AppInfo) {
        if (!appRepository.requestUninstall(app)) openAppInfo(app)
    }

    private val _upcomingEvents = MutableStateFlow<List<CalendarEventInfo>>(emptyList())
    private val _nextAlarm = MutableStateFlow<String?>(null)
    private val _hasCalendarPerm = MutableStateFlow(calendarRepository.hasCalendarPermission())
    private val _iconPacks = MutableStateFlow<List<IconPackInfo>>(emptyList())

    private val _drawerSearchQuery = MutableStateFlow("")
    val drawerSearchQuery: StateFlow<String> = _drawerSearchQuery.asStateFlow()

    private val _googleSuggestions = MutableStateFlow<ImmutableList<String>>(persistentListOf())
    val googleSuggestions: StateFlow<ImmutableList<String>> = _googleSuggestions.asStateFlow()

    private val _instantAnswer = MutableStateFlow<InstantAnswer?>(null)
    val instantAnswer: StateFlow<InstantAnswer?> = _instantAnswer.asStateFlow()

    private val _weatherState = MutableStateFlow<LiveWeatherInfo?>(weatherRepository.getCached())
    val weatherState: StateFlow<LiveWeatherInfo?> = _weatherState.asStateFlow()

    private val _matchingContacts = MutableStateFlow<ImmutableList<QuickContactInfo>>(persistentListOf())
    val matchingContacts: StateFlow<ImmutableList<QuickContactInfo>> = _matchingContacts.asStateFlow()

    private val _isFlashlightOn = MutableStateFlow(false)
    val isFlashlightOn: StateFlow<Boolean> = _isFlashlightOn.asStateFlow()

    private val _ringerModeLabel = MutableStateFlow(currentRingerLabel())
    val ringerModeLabel: StateFlow<String> = _ringerModeLabel.asStateFlow()

    private val _updateInfo = MutableStateFlow<UpdateInfo?>(null)
    val updateInfo: StateFlow<UpdateInfo?> = _updateInfo.asStateFlow()

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    private val _permissions = MutableStateFlow(PermissionSnapshot())
    val permissions: StateFlow<PermissionSnapshot> = _permissions.asStateFlow()

    private val _mostUsedPackages = MutableStateFlow<Map<String, Long>>(emptyMap())
    val mostUsedApps: StateFlow<ImmutableList<AppInfo>> = combine(
        appRepository.installedApps,
        _mostUsedPackages,
        appRepository.recentApps
    ) { installed, usageMap, recents ->
        val byKey = installed.associateBy { it.componentKey }
        if (usageMap.isNotEmpty()) {
            installed
                .filter { (usageMap[it.packageName] ?: 0L) > 0L }
                .sortedByDescending { usageMap[it.packageName] ?: 0L }
                .take(7)
                .toImmutableList()
        } else {
            recents.mapNotNull { byKey[it.componentKey] }.take(7).toImmutableList()
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, persistentListOf())

    private fun currentRingerLabel(): String {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return context.getString(com.glasslauncher.R.string.ringer_sound)
        return context.getString(
            when (am.ringerMode) {
                AudioManager.RINGER_MODE_SILENT -> com.glasslauncher.R.string.ringer_silent
                AudioManager.RINGER_MODE_VIBRATE -> com.glasslauncher.R.string.ringer_vibrate
                else -> com.glasslauncher.R.string.ringer_ring
            }
        )
    }

    private val appsBundle = combine(
        appRepository.installedApps,
        appRepository.favorites,
        appRepository.hiddenApps,
        appRepository.recentApps
    ) { installed, favEntities, hiddenEntities, recentEntities ->
        val byKey = installed.associateBy { it.componentKey }
        val hiddenSet = hiddenEntities.map { it.componentKey }.toSet()
        val favKeys = favEntities.map { it.componentKey }.toSet()
        val favList = favEntities.mapNotNull { entity ->
            if (entity.componentKey.startsWith("folder:")) {
                val label = entity.customLabel?.ifBlank { null }
                    ?: entity.componentKey.removePrefix("folder:")
                AppInfo(
                    componentKey = entity.componentKey,
                    packageName = "com.glasslauncher.folder",
                    className = entity.componentKey,
                    userSerial = 0L,
                    label = label,
                    sortKey = label.firstOrNull()?.uppercaseChar() ?: '#'
                )
            } else {
                val base = byKey[entity.componentKey]
                val custom = entity.customLabel?.trim()?.takeIf { it.isNotBlank() }
                if (base != null && custom != null) base.copy(label = custom) else base
            }
        }
        val folders = favEntities.associate { entity ->
            val children = appRepository.parseFolderKeys(entity.folderItemsJson)
                .mapNotNull { byKey[it] }
                .toImmutableList()
            entity.componentKey to children
        }.toImmutableMap()
        val visibleAll = installed.filter { it.componentKey !in hiddenSet }
        val hiddenList = installed.filter { it.componentKey in hiddenSet }
        val recents = recentEntities.mapNotNull { byKey[it.componentKey] }
            .filter { it.componentKey !in hiddenSet }
        AppsBundle(favList, folders, visibleAll, hiddenList, recents, hiddenSet, favKeys)
    }

    private val contextBundle = combine(
        _upcomingEvents,
        _hasCalendarPerm,
        _nextAlarm,
        _iconPacks
    ) { events, hasPerm, alarm, packs ->
        ContextBundle(events, hasPerm, alarm, packs)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        settingsDataStore.settingsFlow,
        appsBundle,
        contextBundle
    ) { settings, apps, ctx ->
        HomeUiState(
            settings = settings,
            settingsLoaded = true,
            favorites = apps.favorites.toImmutableList(),
            folderAppsByParent = apps.folders,
            allApps = apps.visibleAll.toImmutableList(),
            hiddenAppsList = apps.hiddenList.toImmutableList(),
            recentApps = apps.recents.toImmutableList(),
            hiddenKeys = apps.hiddenKeys.toImmutableSet(),
            favoriteKeys = apps.favoriteKeys.toImmutableSet(),
            installedIconPacks = ctx.iconPacks.toImmutableList(),
            upcomingEvents = ctx.events.toImmutableList(),
            nextEvent = ctx.events.firstOrNull(),
            hasCalendarPermission = ctx.hasCalendarPerm,
            nextAlarmLabel = ctx.nextAlarm
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = HomeUiState()
    )

    init {
        // Keep active icon pack loaded and pre-warm top icons so drawer opens with 0ms icon lag
        combine(
            settingsDataStore.settingsFlow,
            appRepository.installedApps
        ) { settings, installed ->
            settings.iconPackPackage to installed
        }
            .onEach { (packPkg, installed) ->
                iconPackManager.loadIconPack(packPkg)
                if (installed.isNotEmpty()) {
                    appRepository.prewarmIcons(installed)
                }
            }
            .launchIn(viewModelScope)

        // Debounced Google Suggest + Online Instant Answers (promotes "= ..." Google answers + currency + Wikipedia)
        _drawerSearchQuery
            .debounce(240)
            .distinctUntilChanged()
            .onEach { q ->
                _matchingContacts.value = contactRepository.searchContacts(q).toImmutableList()

                // Privacy: while the text still finds an app or contact, nothing is sent online
                val allowOnline = shouldQueryOnline(
                    onlineEnabled = uiState.value.settings.drawerOnlineSearch,
                    query = q,
                    hasLocalAppMatch = rankAppMatches(uiState.value.allApps, q).isNotEmpty(),
                    hasContactMatch = _matchingContacts.value.isNotEmpty()
                )
                val rawSuggestions = if (allowOnline) {
                    googleSuggestRepository.fetchSuggestions(q)
                } else emptyList()
                val googleAnswer = rawSuggestions.firstOrNull { it.trimStart().startsWith("= ") }
                val filteredSuggestions = rawSuggestions.filterNot { it.trimStart().startsWith("= ") }
                _googleSuggestions.value = filteredSuggestions.toImmutableList()

                val localAnswer = instantAnswerRepository.computeLocalAnswer(q)
                if (localAnswer != null) {
                    _instantAnswer.value = localAnswer
                } else if (googleAnswer != null && _drawerSearchQuery.value == q) {
                    val cleanValue = googleAnswer.trimStart().removePrefix("= ").trim()
                    _instantAnswer.value = InstantAnswer(
                        title = cleanValue,
                        subtitle = q.trim(),
                        copyText = cleanValue,
                        badgeRes = com.glasslauncher.R.string.drawer_answer
                    )
                } else if (allowOnline && q.trim().length >= 3) {
                    val online = instantAnswerRepository.fetchOnlineAnswer(q)
                    if (_drawerSearchQuery.value == q) {
                        _instantAnswer.value = online
                    }
                }
            }
            .launchIn(viewModelScope)

        refreshContextSignals()
        startFollowingWallpaperColors()
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            wallpaperRepository.refreshHistory()
            wallpaperRepository.loadCachedDepthForeground()
        }
        _iconPacks.value = iconPackManager.discoverInstalledIconPacks()
        checkForUpdates()
        viewModelScope.launch { savedThemeRepository.loadAll() }

        // Live sync: whenever Google Calendar updates (moved class, room change, etc.), refresh immediately
        calendarRepository.observeCalendarChanges()
            .debounce(400)
            .onEach {
                _hasCalendarPerm.value = calendarRepository.hasCalendarPermission()
                _upcomingEvents.value = calendarRepository.getUpcomingEvents(limit = 25)
            }
            .launchIn(viewModelScope)
    }

    private var lastUpdateCheckMs = 0L

    fun refreshContextSignals() {
        viewModelScope.launch {
            _hasCalendarPerm.value = calendarRepository.hasCalendarPermission()
            _upcomingEvents.value = calendarRepository.getUpcomingEvents(limit = 25)
            _nextAlarm.value = calendarRepository.getNextAlarmLabel()
            _ringerModeLabel.value = currentRingerLabel()
            _weatherState.value = weatherRepository.fetchWeather(force = false)
            _mostUsedPackages.value = appRepository.getMostUsedPackages()
            refreshPermissions()
            mediaSessionMonitor.attach()
            viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                wallpaperRepository.refreshActiveWallpaperState()
            }
            // Auto-check GitHub Releases in the background every 30 minutes when returning to Home
            val now = System.currentTimeMillis()
            if (now - lastUpdateCheckMs > 30 * 60 * 1000L) {
                checkForUpdates()
            }
        }
    }

    fun refreshPermissions() {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        _hasCalendarPerm.value = calendarRepository.hasCalendarPermission()
        _permissions.value = PermissionSnapshot(
            hasContacts = contactRepository.hasContactsPermission(),
            hasNotificationAccess = enabledListeners.contains(context.packageName),
            hasAccessibility = LauncherAccessibilityService.isConnected(),
            hasUsageStats = appRepository.hasUsageStatsPermission(),
            hasLocation = weatherRepository.hasLocationPermission(),
            isDefaultLauncher = checkIsDefaultLauncher()
        )
    }

    private fun checkIsDefaultLauncher(): Boolean {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
            return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = context.packageManager.resolveActivity(homeIntent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == context.packageName
    }

    fun createDefaultLauncherIntent(): Intent {
        val roleManager = context.getSystemService(RoleManager::class.java)
        if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
            return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    fun getCachedIcon(app: AppInfo): LoadedAppIcon? = appRepository.getCachedIcon(app)

    suspend fun loadIcon(app: AppInfo): LoadedAppIcon? = appRepository.loadIcon(app)

    fun launchApp(app: AppInfo) = appRepository.launchApp(app)

    fun launchClockApp() {
        val target = uiState.value.settings.clockLaunchPackage
        if (!target.isNullOrBlank() && appRepository.launchPackage(target)) return

        // Try common OEM & Google clock packages directly (works on OnePlus/OxygenOS, Samsung, Pixel, Xiaomi without SET_ALARM permission)
        val knownClocks = listOf(
            "com.oneplus.deskclock",
            "com.coloros.alarmclock",
            "com.oplus.alarmclock",
            "com.google.android.deskclock",
            "com.sec.android.app.clockpackage",
            "com.android.deskclock"
        )
        for (pkg in knownClocks) {
            if (appRepository.launchPackage(pkg)) return
        }

        // Fallback: match any installed app named Clock / Klok / Alarm
        val detected = uiState.value.allApps.firstOrNull { app ->
            val l = app.label.lowercase()
            l == "clock" || l == "klok" || app.packageName.contains("deskclock") || app.packageName.contains("alarmclock")
        }
        if (detected != null) {
            appRepository.launchApp(detected)
            return
        }

        val showAlarms = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(showAlarms) }
    }

    private val _updateDownloadProgress = MutableStateFlow<Float?>(null)
    val updateDownloadProgress: StateFlow<Float?> = _updateDownloadProgress.asStateFlow()

    fun checkForUpdates() {
        if (_isCheckingUpdates.value) return
        lastUpdateCheckMs = System.currentTimeMillis()
        viewModelScope.launch {
            _isCheckingUpdates.value = true
            _updateInfo.value = updateRepository.checkForUpdates()
            _isCheckingUpdates.value = false
        }
    }

    fun installAvailableUpdate() {
        val info = _updateInfo.value ?: return
        val apkUrl = info.apkDownloadUrl
        if (apkUrl.isNullOrBlank()) {
            openUrl(info.releasePageUrl)
            return
        }
        if (_updateDownloadProgress.value != null) return
        viewModelScope.launch {
            _updateDownloadProgress.value = 0f
            val ok = updateRepository.downloadAndInstallApk(apkUrl) { progress ->
                _updateDownloadProgress.value = progress
            }
            _updateDownloadProgress.value = null
            if (!ok) {
                openUrl(info.releasePageUrl)
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            settingsDataStore.setOnboardingCompleted(true)
            settingsDataStore.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
        }
    }

    fun markWhatsNewSeen() {
        viewModelScope.launch {
            settingsDataStore.setLastSeenVersionCode(BuildConfig.VERSION_CODE)
        }
    }

    fun setUseSystemWallpaper() {
        viewModelScope.launch {
            settingsDataStore.updateWallpaper(null, com.glasslauncher.data.model.GlassPalette())
        }
    }

    fun setUseStockWallpaper() {
        viewModelScope.launch {
            settingsDataStore.updateWallpaper("__STOCK__", com.glasslauncher.data.model.GlassPalette())
        }
    }

    fun setUseMostUsedApps(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.setUseMostUsedApps(enabled)
            if (enabled) {
                _mostUsedPackages.value = appRepository.getMostUsedPackages()
            }
        }
    }

    fun setDoubleTapToLock(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.setDoubleTapToLock(enabled) }
    }

    /**
     * Android only lets a launcher lock the screen through its accessibility service. When that's
     * off, say so and open the page to turn it on instead of silently doing nothing.
     */
    fun triggerLockScreen(): Boolean {
        if (LauncherAccessibilityService.triggerLockScreen()) return true
        android.widget.Toast.makeText(
            context,
            context.getString(com.glasslauncher.R.string.lock_needs_a11y),
            android.widget.Toast.LENGTH_LONG
        ).show()
        openAccessibilitySettings()
        return false
    }

    fun openUsageAccessSettings() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openCalendarApp() {
        val builder = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
        val intent = Intent(Intent.ACTION_VIEW, builder.build()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openCalendarDay(epochMillis: Long) {
        val builder = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
        android.content.ContentUris.appendId(builder, epochMillis)
        val intent = Intent(Intent.ACTION_VIEW, builder.build()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openCalendarEvent(eventId: Long) {
        val uri = android.content.ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openNewCalendarEvent() {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openMusicApp() {
        val activePkg = mediaState.value.packageName
        if (!activePkg.isNullOrBlank() && appRepository.launchPackage(activePkg)) return
        val preferred = listOf(
            "app.morphe.android.apps.youtube.music",
            "com.google.android.apps.youtube.music",
            "com.spotify.music"
        )
        preferred.firstOrNull { appRepository.launchPackage(it) }
    }

    fun toggleMediaPlayPause() = mediaSessionMonitor.togglePlayPause()

    fun mediaSkipNext() = mediaSessionMonitor.skipNext()

    fun mediaSkipPrevious() = mediaSessionMonitor.skipPrevious()

    fun mediaSeekTo(positionMs: Long) = mediaSessionMonitor.seekTo(positionMs)

    fun setMediaCardBackground(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.updateMediaCardBackground(enabled) }
    }

    fun setMediaPlayerStyle(style: MediaPlayerStyle) {
        viewModelScope.launch { settingsDataStore.updateMediaPlayerStyle(style) }
    }

    fun setFont(font: LauncherFont) {
        viewModelScope.launch { settingsDataStore.updateFont(font) }
    }

    fun cycleMediaPlayerStyle() {
        val styles = MediaPlayerStyle.entries
        val current = uiState.value.settings.mediaPlayerStyle
        val next = styles[(styles.indexOf(current) + 1) % styles.size]
        setMediaPlayerStyle(next)
    }

    fun openNotificationAccessSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun onSearchQueryChanged(query: String) {
        _drawerSearchQuery.value = query
        // 0ms instant offline check for unit conversions & math
        val local = instantAnswerRepository.computeLocalAnswer(query)
        _instantAnswer.value = local
    }

    fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openGoogleSearch(query: String) {
        val encoded = Uri.encode(query.trim())
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun openPlayStoreSearch(query: String) {
        val encoded = Uri.encode(query.trim())
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=$encoded&c=apps")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val launched = runCatching { context.startActivity(marketIntent); true }.getOrDefault(false)
        if (!launched) {
            val webIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/search?q=$encoded&c=apps")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(webIntent) }
        }
    }

    fun toggleFavorite(app: AppInfo) {
        viewModelScope.launch { appRepository.toggleFavorite(app) }
    }

    fun renameFavorite(app: AppInfo, newLabel: String?) {
        viewModelScope.launch { appRepository.renameFavorite(app, newLabel) }
    }

    private val _citySearch = MutableStateFlow(CitySearchState())
    val citySearch: StateFlow<CitySearchState> = _citySearch.asStateFlow()
    private var citySearchJob: kotlinx.coroutines.Job? = null

    fun onCitySearchChanged(query: String) {
        _citySearch.value = _citySearch.value.copy(query = query)
        citySearchJob?.cancel()
        if (query.trim().length < 2) {
            _citySearch.value = CitySearchState(query = query)
            return
        }
        citySearchJob = viewModelScope.launch {
            kotlinx.coroutines.delay(300)
            _citySearch.value = _citySearch.value.copy(isSearching = true, failed = false)
            val results = weatherRepository.searchCities(query)
            _citySearch.value = CitySearchState(
                query = query,
                results = (results ?: emptyList()).toImmutableList(),
                failed = results == null
            )
        }
    }

    fun selectWeatherCity(city: com.glasslauncher.data.repository.WeatherCity) {
        viewModelScope.launch {
            settingsDataStore.updateWeatherCity(city.name, city.latitude, city.longitude)
            _citySearch.value = CitySearchState()
            _weatherState.value = weatherRepository.fetchWeather(force = true)
        }
    }

    fun useAutomaticWeatherLocation() {
        viewModelScope.launch {
            settingsDataStore.updateWeatherCity(null, null, null)
            _citySearch.value = CitySearchState()
            _weatherState.value = weatherRepository.fetchWeather(force = true)
        }
    }

    fun onLocationPermissionResult() {
        refreshPermissions()
        refreshWeather(force = true)
    }

    fun refreshWeather(force: Boolean = false) {
        viewModelScope.launch {
            _weatherState.value = weatherRepository.fetchWeather(force = force)
        }
    }

    fun sendQuickReply(notificationKey: String, message: String) {
        notificationRepository.sendQuickReply(context, notificationKey, message)
    }

    fun dialContact(phoneNumber: String) = contactRepository.dialContact(phoneNumber)

    fun openWhatsAppContact(phoneNumber: String) = contactRepository.openWhatsApp(phoneNumber)

    fun toggleFlashlight() {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
        runCatching {
            val camId = cm.cameraIdList.firstOrNull() ?: return
            val next = !_isFlashlightOn.value
            cm.setTorchMode(camId, next)
            _isFlashlightOn.value = next
        }
    }

    fun cycleRingerMode() {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            val next = when (am.ringerMode) {
                AudioManager.RINGER_MODE_NORMAL -> AudioManager.RINGER_MODE_VIBRATE
                AudioManager.RINGER_MODE_VIBRATE -> AudioManager.RINGER_MODE_SILENT
                else -> AudioManager.RINGER_MODE_NORMAL
            }
            am.ringerMode = next
            _ringerModeLabel.value = currentRingerLabel()
        }
    }

    fun hideApp(app: AppInfo) {
        viewModelScope.launch { appRepository.setHidden(app.componentKey, true) }
    }

    fun unhideApp(app: AppInfo) {
        viewModelScope.launch { appRepository.setHidden(app.componentKey, false) }
    }

    fun moveFavorite(app: AppInfo, delta: Int) {
        viewModelScope.launch { appRepository.moveFavorite(app.componentKey, delta) }
    }

    fun addAppToFolder(parentApp: AppInfo, childApp: AppInfo) {
        viewModelScope.launch { appRepository.addAppToFolder(parentApp.componentKey, childApp.componentKey) }
    }

    fun removeAppFromFolder(parentApp: AppInfo, childApp: AppInfo) {
        viewModelScope.launch { appRepository.removeAppFromFolder(parentApp.componentKey, childApp.componentKey) }
    }

    fun getAppShortcuts(app: AppInfo): List<ShortcutInfo> = appRepository.getAppShortcuts(app)

    fun launchShortcut(shortcut: ShortcutInfo) = appRepository.launchShortcut(shortcut)

    fun dismissNotification(key: String) = notificationRepository.dismissNotification(key)

    fun expandNotificationShade(): Boolean {
        if (LauncherAccessibilityService.triggerNotificationShade()) return true
        // Fallback for devices where StatusBarManager reflection is permitted without Accessibility
        return runCatching {
            val sbService = context.getSystemService("statusbar") ?: return@runCatching false
            val sbManager = Class.forName("android.app.StatusBarManager")
            sbManager.getMethod("expandNotificationsPanel").invoke(sbService)
            true
        }.getOrDefault(false)
    }

    fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    fun shareTheme(theme: com.glasslauncher.data.repository.SavedTheme) {
        viewModelScope.launch {
            runCatching {
                val uri = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val dir = java.io.File(context.cacheDir, "shared_themes").apply { mkdirs() }
                    val file = java.io.File(dir, "orvyn-${java.util.UUID.randomUUID()}.json")
                    file.writeText(theme.shareJson())
                    androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                }
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "application/json"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = android.content.ClipData.newRawUri("Orvyn", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure { themeMessage(com.glasslauncher.R.string.theme_transfer_error) }
        }
    }

    fun importTheme(uri: Uri) {
        viewModelScope.launch {
            runCatching { savedThemeRepository.importTheme(uri) }
                .onSuccess { themeMessage(com.glasslauncher.R.string.theme_imported) }
                .onFailure { themeMessage(com.glasslauncher.R.string.theme_transfer_error) }
        }
    }

    private fun themeMessage(message: Int) {
        android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    fun saveCurrentTheme(name: String) {
        viewModelScope.launch {
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                wallpaperRepository.refreshActiveWallpaperState()
            }
            val latestHomeWallpaper = wallpaperRepository.activeHomeWallpaperFile.value
            runCatching { savedThemeRepository.saveCurrentTheme(name, uiState.value.settings, latestHomeWallpaper) }
                .onFailure { themeMessage(com.glasslauncher.R.string.theme_transfer_error) }
        }
    }

    fun applySavedTheme(theme: com.glasslauncher.data.repository.SavedTheme, home: Boolean, lock: Boolean) {
        viewModelScope.launch {
            _parallaxNeedsPhotoHint.value = false
            if (!savedThemeRepository.applySavedTheme(theme, home, lock)) {
                themeMessage(com.glasslauncher.R.string.theme_failure)
            }
        }
    }

    fun deleteSavedTheme(id: String) {
        viewModelScope.launch {
            runCatching { savedThemeRepository.deleteSavedTheme(id) }
                .onFailure { themeMessage(com.glasslauncher.R.string.theme_transfer_error) }
        }
    }

    fun onWallpaperPicked(uri: Uri) {
        viewModelScope.launch {
            _parallaxNeedsPhotoHint.value = false
            settingsDataStore.updateParallax(true)
            wallpaperRepository.saveWallpaperFromUri(uri)
        }
    }

    fun updateGlassStyle(
        blurDp: Float? = null,
        tintAlpha: Float? = null,
        specularAlpha: Float? = null,
        wallpaperDim: Float? = null,
        widgetHeightDp: Int? = null
    ) {
        viewModelScope.launch {
            settingsDataStore.updateGlassStyle(blurDp, tintAlpha, specularAlpha, wallpaperDim, widgetHeightDp)
        }
    }

    fun applyLookPreset(
        preset: com.glasslauncher.ui.settings.LookPreset,
        home: Boolean,
        lock: Boolean,
        part: ThemePart = ThemePart.ALL
    ) {
        viewModelScope.launch {
            val current = settingsDataStore.settingsFlow.first()
            val updated = preset.applyTo(current, part)
            if (updated.iconPackPackage != current.iconPackPackage) iconPackManager.loadIconPack(null)
            settingsDataStore.applySettings(updated)
            if (home || lock) {
                val ok = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    val bmp = com.glasslauncher.ui.wallpaper.PresetWallpaperRenderer.render(context, preset.artwork)
                    try {
                        wallpaperRepository.applyBitmap(bmp, home, lock, preset.artwork)
                    } finally {
                        bmp.recycle()
                    }
                }
                if (!ok) themeMessage(com.glasslauncher.R.string.theme_failure)
            }
        }
    }

    fun applyLookPreset(
        blurDp: Float,
        tintAlpha: Float,
        specularAlpha: Float,
        wallpaperDim: Float,
        font: LauncherFont,
        iconFilter: IconFilterStyle? = null,
        themeArtwork: com.glasslauncher.ui.settings.PresetArtwork? = null,
        accentArgb: Long? = null,
        surfaceTintArgb: Long? = null,
        iconShape: com.glasslauncher.data.model.IconShapeStyle? = null,
        clockStyle: com.glasslauncher.data.model.ClockStyle? = null,
        showAppLabels: Boolean? = null
    ) {
        viewModelScope.launch {
            settingsDataStore.updateGlassStyle(
                blurDp = blurDp,
                tintAlpha = tintAlpha,
                specularAlpha = specularAlpha,
                wallpaperDim = wallpaperDim
            )
            settingsDataStore.updateFont(font)
            if (iconFilter != null) {
                iconPackManager.loadIconPack(null)
                settingsDataStore.updateIconPack(null)
                settingsDataStore.updateIconFilterStyle(iconFilter)
            }
            if (iconShape != null) settingsDataStore.updateIconShape(iconShape)
            if (clockStyle != null) settingsDataStore.updateClockStyle(clockStyle)
            if (showAppLabels != null) settingsDataStore.updateShowAppLabels(showAppLabels)
            val currentPalette = uiState.value.settings.palette
            val nextPalette = currentPalette.copy(
                tintArgb = surfaceTintArgb ?: currentPalette.tintArgb,
                accentArgb = accentArgb ?: currentPalette.accentArgb,
                isDarkWallpaper = true
            )
            if (accentArgb != null || themeArtwork != null) settingsDataStore.updateAutoWallpaperColors(false)
            if (themeArtwork != null) {
                settingsDataStore.updateWallpaper(
                    path = "__THEME__:${themeArtwork.name}",
                    palette = nextPalette
                )
                // Picking a theme is an explicit choice: set it as the Android wallpaper
                com.glasslauncher.ui.wallpaper.PresetWallpaperRenderer.applyThemeAsSystemWallpaper(
                    context = context,
                    artwork = themeArtwork
                )
            } else {
                settingsDataStore.updateWallpaper(
                    path = uiState.value.settings.wallpaperFilePath,
                    palette = nextPalette
                )
            }
        }
    }

    fun setIconFilterStyle(style: IconFilterStyle) {
        viewModelScope.launch {
            iconPackManager.loadIconPack(null)
            settingsDataStore.updateIconPack(null)
            settingsDataStore.updateIconFilterStyle(style)
        }
    }

    fun setParallaxEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.updateParallax(enabled) }
    }

    fun setParallaxIntensity(intensity: Float) {
        viewModelScope.launch { settingsDataStore.updateParallaxIntensity(intensity) }
    }

    fun setStudioColor(argb: Long, surface: Boolean) {
        viewModelScope.launch { settingsDataStore.updateStudioColor(argb, surface) }
    }

    fun setAccentColor(accentArgb: Long) {
        viewModelScope.launch {
            settingsDataStore.updateAccentColor(accentArgb)
        }
    }

    fun setAutoWallpaperColors(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.updateAutoWallpaperColors(enabled)
            if (enabled) wallpaperRepository.applyWallpaperColors()
        }
    }

    // Lazy: the init block (above in this file) starts listening before plain properties down here exist
    private val wallpaperColorsListener by lazy {
        android.app.WallpaperManager.OnColorsChangedListener { _, which ->
            if (which and android.app.WallpaperManager.FLAG_SYSTEM != 0) {
                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    wallpaperRepository.refreshActiveWallpaperState()
                    if (settingsDataStore.settingsFlow.first().autoWallpaperColors) wallpaperRepository.applyWallpaperColors()
                }
            }
        }
    }

    private fun startFollowingWallpaperColors() {
        runCatching {
            android.app.WallpaperManager.getInstance(context)
                .addOnColorsChangedListener(wallpaperColorsListener, android.os.Handler(android.os.Looper.getMainLooper()))
        }
        viewModelScope.launch {
            if (settingsDataStore.settingsFlow.first().autoWallpaperColors) wallpaperRepository.applyWallpaperColors()
        }
    }

    override fun onCleared() {
        runCatching { android.app.WallpaperManager.getInstance(context).removeOnColorsChangedListener(wallpaperColorsListener) }
        super.onCleared()
    }

    fun setClockStyle(style: com.glasslauncher.data.model.ClockStyle) {
        viewModelScope.launch { settingsDataStore.updateClockStyle(style) }
    }

    fun setClockSizeScale(scale: Float) {
        viewModelScope.launch { settingsDataStore.updateClockSizeScale(scale) }
    }

    val depthForeground: StateFlow<android.graphics.Bitmap?> = wallpaperRepository.depthForeground

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch { settingsDataStore.updateUse24HourClock(use24h) }
    }

    fun setDepthClockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsDataStore.updateDepthClockEnabled(enabled)
            if (enabled) {
                wallpaperRepository.ensureDepthForegroundFromLatestHistory()
            }
        }
    }

    fun setClockBold(bold: Boolean) {
        viewModelScope.launch { settingsDataStore.updateClockBold(bold) }
    }

    fun setClockAlignment(alignment: com.glasslauncher.data.model.HomeAlignment) {
        viewModelScope.launch { settingsDataStore.updateClockAlignment(alignment) }
    }

    fun setHomeLayoutStyle(style: com.glasslauncher.data.model.HomeLayoutStyle) {
        viewModelScope.launch { settingsDataStore.updateHomeLayoutStyle(style) }
    }

    fun setShowWeatherInHeader(show: Boolean) {
        viewModelScope.launch { settingsDataStore.updateShowWeatherInHeader(show) }
    }

    fun setCalendarPillEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.updateCalendarPillEnabled(enabled) }
    }

    fun setShowNextAlarm(show: Boolean) {
        viewModelScope.launch { settingsDataStore.updateShowNextAlarm(show) }
    }

    fun setIconShape(shape: com.glasslauncher.data.model.IconShapeStyle) {
        viewModelScope.launch { settingsDataStore.updateIconShape(shape) }
    }

    fun setIconSizeDp(sizeDp: Int) {
        viewModelScope.launch { settingsDataStore.updateIconSizeDp(sizeDp) }
    }

    fun setAppListSpacingDp(spacingDp: Int) {
        viewModelScope.launch { settingsDataStore.updateAppListSpacingDp(spacingDp) }
    }

    fun setShowAppLabels(show: Boolean) {
        viewModelScope.launch { settingsDataStore.updateShowAppLabels(show) }
    }

    fun setShowNotificationPreviews(show: Boolean) {
        viewModelScope.launch { settingsDataStore.updateShowNotificationPreviews(show) }
    }

    fun setHideMediaWhenIdle(hide: Boolean) {
        viewModelScope.launch { settingsDataStore.updateHideMediaWhenIdle(hide) }
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.updateHapticFeedbackEnabled(enabled) }
    }

    fun setShowDateInHeader(show: Boolean) {
        viewModelScope.launch { settingsDataStore.updateShowDateInHeader(show) }
    }

    fun setShowStatusBar(show: Boolean) {
        viewModelScope.launch { settingsDataStore.updateShowStatusBar(show) }
    }

    fun setAppLabelSizeSp(sizeSp: Int) {
        viewModelScope.launch { settingsDataStore.updateAppLabelSizeSp(sizeSp) }
    }

    fun setIconBgAlpha(alpha: Float) {
        viewModelScope.launch { settingsDataStore.updateIconBgAlpha(alpha) }
    }

    fun setIconGlyphScale(scale: Float) {
        viewModelScope.launch { settingsDataStore.updateIconGlyphScale(scale) }
    }

    fun setIconColorMode(mode: com.glasslauncher.data.model.IconColorMode) {
        viewModelScope.launch { settingsDataStore.updateIconColorMode(mode) }
    }

    fun setAppLabelBold(bold: Boolean) {
        viewModelScope.launch { settingsDataStore.updateAppLabelBold(bold) }
    }

    fun setAppLabelUppercase(uppercase: Boolean) {
        viewModelScope.launch { settingsDataStore.updateAppLabelUppercase(uppercase) }
    }

    fun setQuickNote(note: String) {
        viewModelScope.launch { settingsDataStore.updateQuickNote(note) }
    }

    fun setHomeAlignment(alignment: com.glasslauncher.data.model.HomeAlignment) {
        viewModelScope.launch { settingsDataStore.updateHomeAlignment(alignment) }
    }

    fun setHomeTopSpacerDp(dp: Int) {
        viewModelScope.launch { settingsDataStore.updateHomeTopSpacerDp(dp.coerceIn(-18, 140)) }
    }

    fun setClockTopPaddingDp(dp: Int) {
        viewModelScope.launch { settingsDataStore.updateClockTopPaddingDp(dp.coerceIn(0, 140)) }
    }

    fun setWidgetGapDp(dp: Int) {
        viewModelScope.launch { settingsDataStore.updateWidgetGapDp(dp.coerceIn(0, 96)) }
    }

    fun resetLayoutSpacing() {
        viewModelScope.launch { settingsDataStore.resetLayoutSpacing() }
    }

    fun setSwipeDownAction(action: com.glasslauncher.data.model.SwipeDownAction) {
        viewModelScope.launch { settingsDataStore.updateSwipeDownAction(action) }
    }

    fun setDrawerAutoKeyboard(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.updateDrawerAutoKeyboard(enabled) }
    }

    fun setDrawerShowRecents(show: Boolean) {
        viewModelScope.launch { settingsDataStore.updateDrawerShowRecents(show) }
    }

    fun setDrawerOnlineSearch(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.updateDrawerOnlineSearch(enabled) }
    }

    fun setWeatherPosition(position: com.glasslauncher.data.model.WeatherPosition) {
        viewModelScope.launch { settingsDataStore.updateWeatherPosition(position) }
    }

    /** A picked photo waiting in the zoom/position editor, and where it will go. */
    data class PendingWallpaper(val bitmap: android.graphics.Bitmap, val home: Boolean, val lock: Boolean)

    private val _pendingWallpaper = MutableStateFlow<PendingWallpaper?>(null)
    val pendingWallpaper: StateFlow<PendingWallpaper?> = _pendingWallpaper.asStateFlow()

    val wallpaperHistory: StateFlow<List<com.glasslauncher.data.repository.WallpaperHistoryItem>>
        get() = wallpaperRepository.history

    val activeSpace = spaces.active

    fun switchSpace(space: com.glasslauncher.data.repository.HomeSpace, artwork: Boolean) {
        viewModelScope.launch {
            runCatching { spaces.switchTo(space, artwork) }
                .onSuccess { if (!it) themeMessage(com.glasslauncher.R.string.theme_failure) }
                .onFailure { themeMessage(com.glasslauncher.R.string.space_error) }
        }
    }

    val activeArtwork = wallpaperRepository.artwork

    fun setMotion(enabled: Boolean?, speed: Float?, detail: Float?) {
        viewModelScope.launch { settingsDataStore.setMotion(enabled, speed, detail) }
    }

    fun setTopWidget(type: WidgetType?) {
        viewModelScope.launch { settingsDataStore.setTopWidget(type) }
    }

    val activeHomeWallpaperFile: StateFlow<java.io.File?>
        get() = wallpaperRepository.activeHomeWallpaperFile

    fun onWallpaperPhotoChosen(uri: Uri, home: Boolean, lock: Boolean) {
        viewModelScope.launch {
            val bmp = wallpaperRepository.decodeForEditing(uri) ?: return@launch
            _pendingWallpaper.value = PendingWallpaper(bmp, home, lock)
        }
    }

    fun applyPendingWallpaper(box: com.glasslauncher.ui.wallpaper.CropBox, width: Int, height: Int) {
        val pending = _pendingWallpaper.value ?: return
        _pendingWallpaper.value = null
        viewModelScope.launch {
            wallpaperRepository.applyCropped(pending.bitmap, box, width, height, pending.home, pending.lock)
        }
    }

    fun cancelPendingWallpaper() {
        _pendingWallpaper.value = null
    }

    fun applyBuiltInWallpaper(artwork: com.glasslauncher.ui.settings.PresetArtwork, home: Boolean, lock: Boolean) {
        viewModelScope.launch {
            val bmp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                com.glasslauncher.ui.wallpaper.PresetWallpaperRenderer.render(context, artwork)
            }
            try { wallpaperRepository.applyBitmap(bmp, home, lock, artwork) } finally { bmp.recycle() }
        }
    }

    fun applyWallpaperFromHistory(item: com.glasslauncher.data.repository.WallpaperHistoryItem) {
        viewModelScope.launch { wallpaperRepository.applyFromHistory(item) }
    }

    fun deleteWallpaperFromHistory(item: com.glasslauncher.data.repository.WallpaperHistoryItem) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) { wallpaperRepository.deleteFromHistory(item) }
    }

    fun hasCustomIcon(app: AppInfo): Boolean = iconPackManager.hasCustomIcon(app.packageName, app.className)

    fun setCustomIcon(app: AppInfo, uri: Uri) {
        viewModelScope.launch { iconPackManager.setCustomIcon(app.packageName, app.className, uri) }
    }

    fun resetCustomIcon(app: AppInfo) {
        viewModelScope.launch { iconPackManager.clearCustomIcon(app.packageName, app.className) }
    }

    fun setDateStyle(style: com.glasslauncher.data.model.DateStyle) {
        viewModelScope.launch { settingsDataStore.updateDateStyle(style) }
    }

    fun setWeatherDetail(detail: com.glasslauncher.data.model.WeatherDetail) {
        viewModelScope.launch { settingsDataStore.updateWeatherDetail(detail) }
    }

    fun setSwipeApp(left: Boolean, packageName: String?) {
        viewModelScope.launch { settingsDataStore.updateSwipeApp(left, packageName) }
    }

    fun launchPackage(packageName: String): Boolean = appRepository.launchPackage(packageName)

    fun setClockLaunchPackage(packageName: String?) {
        viewModelScope.launch { settingsDataStore.updateClockLaunchPackage(packageName) }
    }

    fun setAutoHideAlphabet(enabled: Boolean) {
        viewModelScope.launch { settingsDataStore.updateAutoHideAlphabet(enabled) }
    }

    fun selectIconPack(packageName: String?) {
        viewModelScope.launch {
            iconPackManager.loadIconPack(packageName)
            settingsDataStore.updateIconPack(packageName)
            if (!packageName.isNullOrBlank()) {
                settingsDataStore.updateIconFilterStyle(IconFilterStyle.GLASS)
            }
        }
    }

    private data class AppsBundle(
        val favorites: List<AppInfo>,
        val folders: ImmutableMap<String, ImmutableList<AppInfo>>,
        val visibleAll: List<AppInfo>,
        val hiddenList: List<AppInfo>,
        val recents: List<AppInfo>,
        val hiddenKeys: Set<String>,
        val favoriteKeys: Set<String>
    )

    private data class ContextBundle(
        val events: List<CalendarEventInfo>,
        val hasCalendarPerm: Boolean,
        val nextAlarm: String?,
        val iconPacks: List<IconPackInfo>
    )
}

/**
 * Online suggestions only fire for real web searches: never while the text still matches an
 * installed app or contact, so launching apps never leaks keystrokes to Google.
 */
internal fun shouldQueryOnline(
    onlineEnabled: Boolean,
    query: String,
    hasLocalAppMatch: Boolean,
    hasContactMatch: Boolean
): Boolean = onlineEnabled && query.trim().length >= 2 && !hasLocalAppMatch && !hasContactMatch
