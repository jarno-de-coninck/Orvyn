package com.glasslauncher.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.glasslauncher.data.model.IconPackInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import javax.inject.Inject
import javax.inject.Singleton

@androidx.compose.runtime.Immutable
data class LoadedAppIcon(
    val bitmap: ImageBitmap,
    val isFromIconPack: Boolean
)

@Singleton
class IconPackManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val pm: PackageManager = context.packageManager

    // ComponentInfo{pkg/cls} -> drawableName
    @Volatile
    private var activePackPackage: String? = null
    @Volatile
    private var packResources: Resources? = null
    @Volatile
    private var componentToDrawable: Map<String, String> = emptyMap()
    @Volatile
    private var packageToDrawable: Map<String, String> = emptyMap()

    // In-memory LRU bitmap cache for jitter-free 90Hz scrolling
    private val iconCache = LruCache<String, LoadedAppIcon>(180)

    fun discoverInstalledIconPacks(): List<IconPackInfo> {
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME"
        )
        val found = linkedMapOf<String, IconPackInfo>()
        for (action in actions) {
            val intent = Intent(action)
            val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            for (ri in resolved) {
                val pkg = ri.activityInfo?.packageName ?: continue
                if (pkg !in found) {
                    val label = ri.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                    found[pkg] = IconPackInfo(packageName = pkg, label = label)
                }
            }
        }
        // Explicitly include Icon Pack Studio export if installed even without standard intent
        val ipsExport = "ginlemon.iconpackstudio.exported"
        if (ipsExport !in found) {
            runCatching {
                val appInfo = pm.getApplicationInfo(ipsExport, 0)
                val label = pm.getApplicationLabel(appInfo).toString()
                found[ipsExport] = IconPackInfo(packageName = ipsExport, label = label)
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    suspend fun loadIconPack(packageName: String?) = withContext(Dispatchers.IO) {
        if (packageName == activePackPackage && (packageName == null || componentToDrawable.isNotEmpty())) {
            return@withContext
        }
        iconCache.evictAll()
        if (packageName.isNullOrBlank()) {
            activePackPackage = null
            packResources = null
            componentToDrawable = emptyMap()
            packageToDrawable = emptyMap()
            return@withContext
        }

        runCatching {
            val res = pm.getResourcesForApplication(packageName)
            val compMap = HashMap<String, String>(512)
            val pkgMap = HashMap<String, String>(256)

            val parser: XmlPullParser? = runCatching {
                val stream = res.assets.open("appfilter.xml")
                XmlPullParserFactory.newInstance().newPullParser().apply {
                    setInput(stream, "UTF-8")
                }
            }.getOrNull() ?: runCatching {
                val xmlId = res.getIdentifier("appfilter", "xml", packageName)
                if (xmlId != 0) res.getXml(xmlId) else null
            }.getOrNull()

            if (parser != null) {
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == "item") {
                        val comp = parser.getAttributeValue(null, "component")
                        val drawable = parser.getAttributeValue(null, "drawable")
                        if (!comp.isNullOrBlank() && !drawable.isNullOrBlank()) {
                            compMap[comp] = drawable
                            if (comp.startsWith("ComponentInfo{") && comp.endsWith("}")) {
                                val inner = comp.substring(14, comp.length - 1)
                                val slashIdx = inner.indexOf('/')
                                if (slashIdx > 0) {
                                    val pkg = inner.substring(0, slashIdx)
                                    pkgMap.putIfAbsent(pkg, drawable)
                                }
                            }
                        }
                    }
                    event = parser.next()
                }
            }

            activePackPackage = packageName
            packResources = res
            componentToDrawable = compMap
            packageToDrawable = pkgMap
        }.onFailure {
            activePackPackage = null
            packResources = null
            componentToDrawable = emptyMap()
            packageToDrawable = emptyMap()
        }
    }

    fun getCachedIcon(packageName: String, className: String): LoadedAppIcon? {
        val cacheKey = "${activePackPackage.orEmpty()}|$packageName/$className"
        return iconCache.get(cacheKey)
    }

    suspend fun loadIconBitmap(
        packageName: String,
        className: String,
        fallbackLoader: () -> Drawable?
    ): LoadedAppIcon? {
        val cacheKey = "${activePackPackage.orEmpty()}|$packageName/$className"
        iconCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val packDrawable = loadFromActivePack(packageName, className)
            val isThemed = packDrawable != null
            val drawable = packDrawable ?: fallbackLoader()
            val bitmap = drawable?.toImageBitmap(128) ?: return@withContext null
            val loaded = LoadedAppIcon(bitmap = bitmap, isFromIconPack = isThemed)
            iconCache.put(cacheKey, loaded)
            loaded
        }
    }

    private fun loadFromActivePack(packageName: String, className: String): Drawable? {
        val res = packResources ?: return null
        val packPkg = activePackPackage ?: return null
        val compKey = "ComponentInfo{$packageName/$className}"

        val drawableName = componentToDrawable[compKey]
            ?: packageToDrawable[packageName]
            ?: resolveAliasDrawable(packageName)
            ?: return null

        val resId = res.getIdentifier(drawableName, "drawable", packPkg)
        if (resId == 0) return null
        return runCatching { res.getDrawable(resId, null) }.getOrNull()
    }

    /**
     * Handles patched/forked packages (e.g. Morphe/ReVanced YouTube & YT Music) whose
     * package prefix differs from what Icon Pack Studio exported in appfilter.xml.
     */
    private fun resolveAliasDrawable(packageName: String): String? {
        val candidates = buildList {
            if (packageName.startsWith("app.morphe.")) {
                val suffix = packageName.removePrefix("app.morphe.")
                add("app.revanced.$suffix")
                add("com.google.$suffix")
            }
            if (packageName.startsWith("app.revanced.")) {
                val suffix = packageName.removePrefix("app.revanced.")
                add("com.google.$suffix")
            }
            when {
                packageName.endsWith(".youtube.music") -> {
                    add("app.revanced.android.apps.youtube.music")
                    add("com.google.android.apps.youtube.music")
                    add("com.google.android.music")
                }
                packageName.endsWith(".youtube") -> {
                    add("app.revanced.android.youtube")
                    add("com.google.android.youtube")
                }
            }
        }
        return candidates.firstNotNullOfOrNull { packageToDrawable[it] }
    }

    private fun Drawable.toImageBitmap(sizePx: Int): ImageBitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
        return bmp.asImageBitmap()
    }
}
