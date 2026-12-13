package com.glasslauncher.data.repository

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import com.glasslauncher.data.local.SettingsDataStore
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.GlassPalette
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.system.IconPackManager
import com.glasslauncher.ui.settings.PresetArtwork
import com.glasslauncher.ui.wallpaper.PresetWallpaperRenderer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class SavedTheme(
    val id: String,
    val name: String,
    val createdAt: Long,
    val wallpaperPath: String? = null,
    val wallpaperDimAlpha: Float = 0.14f,
    val parallaxEnabled: Boolean = true,
    val parallaxIntensity: Float = 1.0f,
    val glassBlurRadiusDp: Float = 10f,
    val glassTintAlpha: Float = 0.10f,
    val specularBorderAlpha: Float = 0.52f,
    val mediaPlayerStyle: String = MediaPlayerStyle.VINYL_STRIP.name,
    val font: String = LauncherFont.INTER.name,
    val clockStyle: String = ClockStyle.MINIMAL_LIGHT.name,
    val clockSizeScale: Float = 1.0f,
    val use24HourClock: Boolean = true,
    val showWeatherInHeader: Boolean = true,
    val calendarPillEnabled: Boolean = true,
    val showNextAlarm: Boolean = true,
    val iconPackPackage: String? = null,
    val iconFilterStyle: String = IconFilterStyle.GLASS.name,
    val iconShape: String = IconShapeStyle.PEBBLE.name,
    val iconSizeDp: Int = 38,
    val appListSpacingDp: Int = 6,
    val showAppLabels: Boolean = true,
    val paletteTintArgb: Long = 0xFF141820,
    val paletteAccentArgb: Long = 0xFF7DD3FC,
    val paletteIsDark: Boolean = true
)

@Singleton
class SavedThemeRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val iconPackManager: IconPackManager
) {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val dir: File get() = File(context.filesDir, "saved_themes").apply { mkdirs() }
    private val indexFile: File get() = File(dir, "themes.json")

    private val _savedThemes = MutableStateFlow<List<SavedTheme>>(emptyList())
    val savedThemes: StateFlow<List<SavedTheme>> = _savedThemes.asStateFlow()

    suspend fun loadAll() = withContext(Dispatchers.IO) {
        val loaded = runCatching {
            if (!indexFile.exists()) return@runCatching emptyList<SavedTheme>()
            json.decodeFromString<List<SavedTheme>>(indexFile.readText())
        }.getOrDefault(emptyList())
        _savedThemes.value = loaded
    }

    /**
     * [currentWallpaper] is the image Orvyn last set on the home screen (Android 14 doesn't let apps
     * read the wallpaper itself). A private copy is kept so applying the theme can set it again.
     */
    suspend fun saveCurrentTheme(name: String, settings: LauncherSettings, currentWallpaper: File? = null): SavedTheme = withContext(Dispatchers.IO) {
        val cleanName = name.trim().ifBlank { context.getString(com.glasslauncher.R.string.theme_default_name, _savedThemes.value.size + 1) }
        val id = "theme_${System.currentTimeMillis()}"

        // Preserve a dedicated copy of any custom photo wallpaper so later changes never overwrite it
        val preservedWallpaperPath: String? = when {
            currentWallpaper != null && currentWallpaper.exists() -> {
                val copy = File(dir, "wall_$id.webp")
                runCatching { currentWallpaper.copyTo(copy, overwrite = true) }
                if (copy.exists()) copy.absolutePath else null
            }
            settings.wallpaperFilePath.isNullOrBlank() -> null
            settings.wallpaperFilePath == "__STOCK__" -> "__STOCK__"
            settings.wallpaperFilePath.startsWith("__THEME__:") -> settings.wallpaperFilePath
            else -> {
                val src = File(settings.wallpaperFilePath)
                if (src.exists() && src.isFile) {
                    val copy = File(dir, "wall_$id.webp")
                    runCatching { src.copyTo(copy, overwrite = true) }
                    if (copy.exists()) copy.absolutePath else settings.wallpaperFilePath
                } else {
                    settings.wallpaperFilePath
                }
            }
        }

        val theme = SavedTheme(
            id = id,
            name = cleanName,
            createdAt = System.currentTimeMillis(),
            wallpaperPath = preservedWallpaperPath,
            wallpaperDimAlpha = settings.wallpaperDimAlpha,
            parallaxEnabled = settings.parallaxEnabled,
            parallaxIntensity = settings.parallaxIntensity,
            glassBlurRadiusDp = settings.glassBlurRadiusDp,
            glassTintAlpha = settings.glassTintAlpha,
            specularBorderAlpha = settings.specularBorderAlpha,
            mediaPlayerStyle = settings.mediaPlayerStyle.name,
            font = settings.font.name,
            clockStyle = settings.clockStyle.name,
            clockSizeScale = settings.clockSizeScale,
            use24HourClock = settings.use24HourClock,
            showWeatherInHeader = settings.showWeatherInHeader,
            calendarPillEnabled = settings.calendarPillEnabled,
            showNextAlarm = settings.showNextAlarm,
            iconPackPackage = settings.iconPackPackage,
            iconFilterStyle = settings.iconFilterStyle.name,
            iconShape = settings.iconShape.name,
            iconSizeDp = settings.iconSizeDp,
            appListSpacingDp = settings.appListSpacingDp,
            showAppLabels = settings.showAppLabels,
            paletteTintArgb = settings.palette.tintArgb,
            paletteAccentArgb = settings.palette.accentArgb,
            paletteIsDark = settings.palette.isDarkWallpaper
        )

        val updated = listOf(theme) + _savedThemes.value
        persistIndex(updated)
        _savedThemes.value = updated
        theme
    }

    suspend fun applySavedTheme(theme: SavedTheme) = withContext(Dispatchers.IO) {
        val palette = GlassPalette(
            tintArgb = theme.paletteTintArgb,
            accentArgb = theme.paletteAccentArgb,
            isDarkWallpaper = theme.paletteIsDark
        )
        settingsDataStore.updateWallpaper(theme.wallpaperPath, palette)
        // A saved theme brings its own colors, so stop following the wallpaper's
        settingsDataStore.updateAutoWallpaperColors(false)
        settingsDataStore.updateGlassStyle(
            blurDp = theme.glassBlurRadiusDp,
            tintAlpha = theme.glassTintAlpha,
            specularAlpha = theme.specularBorderAlpha,
            wallpaperDim = theme.wallpaperDimAlpha
        )
        settingsDataStore.updateParallax(theme.parallaxEnabled)
        settingsDataStore.updateParallaxIntensity(theme.parallaxIntensity)
        runCatching { LauncherFont.valueOf(theme.font) }.getOrNull()?.let { settingsDataStore.updateFont(it) }
        runCatching { ClockStyle.valueOf(theme.clockStyle) }.getOrNull()?.let { settingsDataStore.updateClockStyle(it) }
        settingsDataStore.updateClockSizeScale(theme.clockSizeScale)
        settingsDataStore.updateUse24HourClock(theme.use24HourClock)
        settingsDataStore.updateShowWeatherInHeader(theme.showWeatherInHeader)
        settingsDataStore.updateCalendarPillEnabled(theme.calendarPillEnabled)
        settingsDataStore.updateShowNextAlarm(theme.showNextAlarm)
        runCatching { MediaPlayerStyle.valueOf(theme.mediaPlayerStyle) }.getOrNull()?.let {
            settingsDataStore.updateMediaPlayerStyle(it)
        }
        runCatching { IconShapeStyle.valueOf(theme.iconShape) }.getOrNull()?.let {
            settingsDataStore.updateIconShape(it)
        }
        settingsDataStore.updateIconSizeDp(theme.iconSizeDp)
        settingsDataStore.updateAppListSpacingDp(theme.appListSpacingDp)
        settingsDataStore.updateShowAppLabels(theme.showAppLabels)

        iconPackManager.loadIconPack(theme.iconPackPackage)
        settingsDataStore.updateIconPack(theme.iconPackPackage)
        runCatching { IconFilterStyle.valueOf(theme.iconFilterStyle) }.getOrNull()?.let {
            settingsDataStore.updateIconFilterStyle(it)
        }

        // Applying a saved theme is an explicit choice: set its wallpaper as the Android wallpaper
        val wp = theme.wallpaperPath
        when {
            wp != null && wp.startsWith("__THEME__:") -> {
                val art = runCatching { PresetArtwork.valueOf(wp.removePrefix("__THEME__:")) }.getOrNull()
                if (art != null) {
                    PresetWallpaperRenderer.applyThemeAsSystemWallpaper(context, art)
                }
            }
            wp != null && wp != "__STOCK__" && File(wp).exists() -> {
                runCatching {
                    val bmp = BitmapFactory.decodeFile(wp)
                    if (bmp != null) {
                        try {
                            WallpaperManager.getInstance(context)
                                .setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM)
                        } finally {
                            bmp.recycle()
                        }
                    }
                }
            }
        }
    }

    suspend fun deleteSavedTheme(id: String) = withContext(Dispatchers.IO) {
        val target = _savedThemes.value.firstOrNull { it.id == id }
        val updated = _savedThemes.value.filterNot { it.id == id }
        persistIndex(updated)
        _savedThemes.value = updated
        // Delete copied wallpaper file if it belongs to saved_themes
        val wp = target?.wallpaperPath
        if (wp != null && wp.startsWith(dir.absolutePath)) {
            runCatching { File(wp).delete() }
        }
    }

    private fun persistIndex(list: List<SavedTheme>) {
        runCatching { indexFile.writeText(json.encodeToString(list)) }
    }
}
