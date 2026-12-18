package com.glasslauncher.data.repository

import android.content.Context
import android.graphics.BitmapFactory
import com.glasslauncher.data.local.SettingsDataStore
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.DateStyle
import com.glasslauncher.data.model.HomeAlignment
import com.glasslauncher.data.model.HomeLayoutStyle
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.LauncherSettingsSnapshot
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.WeatherDetail
import com.glasslauncher.data.model.WeatherPosition
import com.glasslauncher.data.model.applyTo
import com.glasslauncher.system.IconPackManager
import com.glasslauncher.ui.settings.PresetArtwork
import com.glasslauncher.ui.wallpaper.PresetWallpaperRenderer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    val mediaCardBackground: Boolean = true,
    val font: String = LauncherFont.INTER.name,
    val clockStyle: String = ClockStyle.MINIMAL_LIGHT.name,
    val clockSizeScale: Float = 1.0f,
    val use24HourClock: Boolean = true,
    val depthClockEnabled: Boolean? = null,
    val showDateInHeader: Boolean? = null,
    val clockTopPaddingDp: Int? = null,
    val widgetGapDp: Int? = null,
    val homeTopSpacerDp: Int? = null,
    val widgetStackHeightDp: Int? = null,
    val clockBold: Boolean = false,
    val clockAlignment: String = HomeAlignment.LEFT.name,
    val dateStyle: String = DateStyle.SHORT.name,
    val showWeatherInHeader: Boolean = true,
    val weatherPosition: String = WeatherPosition.RIGHT.name,
    val weatherDetail: String = WeatherDetail.RAIN.name,
    val calendarPillEnabled: Boolean = true,
    val showNextAlarm: Boolean = true,
    val iconPackPackage: String? = null,
    val iconFilterStyle: String = IconFilterStyle.GLASS.name,
    val iconShape: String = IconShapeStyle.PEBBLE.name,
    val iconBgAlpha: Float = 1.0f,
    val iconGlyphScale: Float = 1.0f,
    val iconColorMode: String = com.glasslauncher.data.model.IconColorMode.AUTO.name,
    val iconSizeDp: Int = 38,
    val appLabelSizeSp: Int = 16,
    val appLabelBold: Boolean = false,
    val appLabelUppercase: Boolean = false,
    val appListSpacingDp: Int = 6,
    val homeAlignment: String = HomeAlignment.LEFT.name,
    val homeLayoutStyle: String = HomeLayoutStyle.LIST.name,
    val showAppLabels: Boolean = true,
    val paletteTintArgb: Long = 0xFF141820,
    val paletteAccentArgb: Long = 0xFF7DD3FC,
    val paletteIsDark: Boolean = true
)

internal fun SavedTheme.toVisualSnapshot(): LauncherSettingsSnapshot = LauncherSettingsSnapshot(
    wallpaperDimAlpha = wallpaperDimAlpha,
    parallaxEnabled = parallaxEnabled,
    parallaxIntensity = parallaxIntensity,
    glassBlurRadiusDp = glassBlurRadiusDp,
    glassTintAlpha = glassTintAlpha,
    specularBorderAlpha = specularBorderAlpha,
    mediaPlayerStyle = mediaPlayerStyle,
    mediaCardBackground = mediaCardBackground,
    font = font,
    clockStyle = clockStyle,
    clockSizeScale = clockSizeScale,
    use24HourClock = use24HourClock,
    clockBold = clockBold,
    clockAlignment = clockAlignment,
    dateStyle = dateStyle,
    showWeatherInHeader = showWeatherInHeader,
    weatherPosition = weatherPosition,
    weatherDetail = weatherDetail,
    calendarPillEnabled = calendarPillEnabled,
    showNextAlarm = showNextAlarm,
    iconPackPackage = iconPackPackage,
    iconFilterStyle = iconFilterStyle,
    iconShape = iconShape,
    iconBgAlpha = iconBgAlpha,
    iconGlyphScale = iconGlyphScale,
    iconColorMode = iconColorMode,
    iconSizeDp = iconSizeDp,
    appLabelSizeSp = appLabelSizeSp,
    appLabelBold = appLabelBold,
    appLabelUppercase = appLabelUppercase,
    appListSpacingDp = appListSpacingDp,
    homeAlignment = homeAlignment,
    homeLayoutStyle = homeLayoutStyle,
    showAppLabels = showAppLabels,
    autoWallpaperColors = false,
    paletteTintArgb = paletteTintArgb,
    paletteAccentArgb = paletteAccentArgb,
    paletteIsDark = paletteIsDark
)

// Older themes omitted these fields. Keep the current layout when importing one.
internal fun SavedTheme.visualSettings(base: LauncherSettings): LauncherSettings =
    toVisualSnapshot().applyTo(base, visualOnly = true).copy(
        depthClockEnabled = depthClockEnabled ?: base.depthClockEnabled,
        showDateInHeader = showDateInHeader ?: base.showDateInHeader,
        clockTopPaddingDp = clockTopPaddingDp ?: base.clockTopPaddingDp,
        widgetGapDp = widgetGapDp ?: base.widgetGapDp,
        homeTopSpacerDp = homeTopSpacerDp ?: base.homeTopSpacerDp,
        widgetStackHeightDp = widgetStackHeightDp ?: base.widgetStackHeightDp,
    )

private val savedThemesJson = Json { ignoreUnknownKeys = true; prettyPrint = true }

internal fun encodeSavedThemes(list: List<SavedTheme>): String = savedThemesJson.encodeToString(list)

internal fun decodeSavedThemes(raw: String): List<SavedTheme> =
    runCatching { savedThemesJson.decodeFromString<List<SavedTheme>>(raw) }.getOrDefault(emptyList())

@Singleton
class SavedThemeRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val wallpaperRepository: WallpaperRepository,
    private val iconPackManager: IconPackManager
) {
    private val dir: File get() = File(context.filesDir, "saved_themes").apply { mkdirs() }
    private val indexFile: File get() = File(dir, "themes.json")

    private val _savedThemes = MutableStateFlow<List<SavedTheme>>(emptyList())
    val savedThemes: StateFlow<List<SavedTheme>> = _savedThemes.asStateFlow()

    suspend fun loadAll() = withContext(Dispatchers.IO) {
        val loaded = runCatching {
            if (!indexFile.exists()) return@runCatching emptyList<SavedTheme>()
            decodeSavedThemes(indexFile.readText())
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
            wallpaperRepository.artwork.value != null -> "__THEME__:${wallpaperRepository.artwork.value?.name}"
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
            depthClockEnabled = settings.depthClockEnabled,
            showDateInHeader = settings.showDateInHeader,
            clockTopPaddingDp = settings.clockTopPaddingDp,
            widgetGapDp = settings.widgetGapDp,
            homeTopSpacerDp = settings.homeTopSpacerDp,
            widgetStackHeightDp = settings.widgetStackHeightDp,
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
            mediaCardBackground = settings.mediaCardBackground,
            font = settings.font.name,
            clockStyle = settings.clockStyle.name,
            clockSizeScale = settings.clockSizeScale,
            use24HourClock = settings.use24HourClock,
            clockBold = settings.clockBold,
            clockAlignment = settings.clockAlignment.name,
            dateStyle = settings.dateStyle.name,
            showWeatherInHeader = settings.showWeatherInHeader,
            weatherPosition = settings.weatherPosition.name,
            weatherDetail = settings.weatherDetail.name,
            calendarPillEnabled = settings.calendarPillEnabled,
            showNextAlarm = settings.showNextAlarm,
            iconPackPackage = settings.iconPackPackage,
            iconFilterStyle = settings.iconFilterStyle.name,
            iconShape = settings.iconShape.name,
            iconBgAlpha = settings.iconBgAlpha,
            iconGlyphScale = settings.iconGlyphScale,
            iconColorMode = settings.iconColorMode.name,
            iconSizeDp = settings.iconSizeDp,
            appLabelSizeSp = settings.appLabelSizeSp,
            appLabelBold = settings.appLabelBold,
            appLabelUppercase = settings.appLabelUppercase,
            appListSpacingDp = settings.appListSpacingDp,
            homeAlignment = settings.homeAlignment.name,
            homeLayoutStyle = settings.homeLayoutStyle.name,
            showAppLabels = settings.showAppLabels,
            paletteTintArgb = settings.palette.tintArgb,
            paletteAccentArgb = settings.palette.accentArgb,
            paletteIsDark = settings.palette.isDarkWallpaper
        )

        addTheme(theme)
        theme
    }

    suspend fun applySavedTheme(theme: SavedTheme, home: Boolean, lock: Boolean): Boolean = withContext(Dispatchers.IO) {
        val current = settingsDataStore.settingsFlow.first()
        val merged = theme.visualSettings(current)
        settingsDataStore.applySettings(merged)
        iconPackManager.loadIconPack(merged.iconPackPackage)

        if (!home && !lock) return@withContext true
        val wp = theme.wallpaperPath ?: return@withContext true
        val bitmap = when {
            wp.startsWith("__THEME__:") -> {
                val art = PresetArtwork.entries.find { it.name == wp.removePrefix("__THEME__:") }
                    ?: return@withContext false
                PresetWallpaperRenderer.render(context, art)
            }
            File(wp).isFile -> BitmapFactory.decodeFile(wp) ?: return@withContext false
            else -> return@withContext false
        }
        try {
            wallpaperRepository.applyBitmap(bitmap, home, lock, PresetArtwork.entries.find { wp == "__THEME__:${it.name}" })
        } finally {
            bitmap.recycle()
        }
    }

    suspend fun importTheme(uri: android.net.Uri) = withContext(Dispatchers.IO) {
        val raw = requireNotNull(context.contentResolver.openInputStream(uri)).use { input ->
            val buffer = ByteArray(MAX_THEME_BYTES + 1)
            var size = 0
            while (size < buffer.size) {
                val count = input.read(buffer, size, buffer.size - size)
                if (count < 0) break
                size += count
            }
            require(size <= MAX_THEME_BYTES)
            buffer.decodeToString(0, size)
        }
        val theme = parseSharedTheme(raw)
        addTheme(theme)
    }

    @Synchronized
    private fun addTheme(theme: SavedTheme) {
        val updated = listOf(theme) + _savedThemes.value
        persistIndex(updated)
        _savedThemes.value = updated
    }

    suspend fun deleteSavedTheme(id: String) = withContext(Dispatchers.IO) {
        removeTheme(id)
    }

    @Synchronized
    private fun removeTheme(id: String) {
        val target = _savedThemes.value.firstOrNull { it.id == id } ?: return
        val updated = _savedThemes.value.filterNot { it.id == id }
        persistIndex(updated)
        _savedThemes.value = updated
        // Delete copied wallpaper file if it belongs to saved_themes
        val wp = target.wallpaperPath
        if (wp != null && wp.startsWith(dir.absolutePath)) {
            runCatching { File(wp).delete() }
        }
    }

    private fun persistIndex(list: List<SavedTheme>) {
        val index = android.util.AtomicFile(indexFile)
        val output = index.startWrite()
        try {
            output.write(encodeSavedThemes(list).toByteArray())
            index.finishWrite(output)
        } catch (e: Exception) {
            index.failWrite(output)
            throw e
        }
    }
}
