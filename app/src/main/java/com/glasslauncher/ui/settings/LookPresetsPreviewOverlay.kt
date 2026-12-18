package com.glasslauncher.ui.settings

import com.glasslauncher.ui.i18n.label
import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.HomeAlignment
import com.glasslauncher.data.model.HomeLayoutStyle
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.home.SquircleAppIcon
import com.glasslauncher.ui.theme.toFontFamily
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class PresetArtwork {
    CRYSTAL_MIST,
    SYNTHWAVE_SUN,
    CRIMSON_MOON,
    NORTHERN_AURORA,
    TOPO_CONTOURS,
    CYBER_MATRIX,
    GOLDEN_DUNES,
    SWISS_BAUHAUS,
    ORBITAL_PLANET,
    SAKURA_WAVES,
    OLED_ECLIPSE,
    MONOLITH_NOIR,
    BLUEPRINT_CAD,
    SOLAR_FLARE,
    MATCHA_ZEN,
    MIDNIGHT_RAIN,
    NEBULA_BLOOM,
    OCEAN_RAYS,
    PEACH_DUSK,
    MOUNTAIN_MIST,
    DOT_GRID,
    CHROME_WAVES,
    CITY_NIGHT,
    PRISM_BEAM,
    POCKET_LCD,
    FRUTIGER_AERO,
    LIQUID_MERCURY,
    HIGH_VOLTAGE,
    GALLERY_IMPASTO,
    SOFT_CLAY,
    CATHEDRAL_PRISM,
    ALPINE_TWILIGHT,
    TOKYO_RAIN_BOKEH,
    GOLDEN_HOUR_COAST,
    MISTY_PINE_FOREST,
    VELVET_NORTHERN_SKY,
    SUNLIT_TRAVERTINE,
    SOLAR_DRIFT,
    JADE_CONTOURS,
    LUNAR_TIDE,
    KOI_POND,
    ORBITAL_DAWN,
    SAKURA_TRAM,
    SIGNAL_PEAK,
    DECO_NOCTURNE,
    CITRUS_PRESS
}

/** Built-in wallpaper names shown in Settings. */
val PresetArtwork.displayName: String
    get() = name.lowercase().split('_').joinToString(" ") { it.replaceFirstChar(Char::uppercase) }

/** Repeatable pseudo-random 0..1 so procedural wallpapers look the same every time. */
private fun hash01(i: Int, salt: Int): Float {
    var x = i * 374761393 + salt * 668265263
    x = (x xor (x ushr 13)) * 1274126177
    return ((x xor (x ushr 16)) and 0x7FFFFFFF) / 2147483647f
}

data class LookPreset(
    val name: String,
    @androidx.annotation.StringRes val taglineRes: Int,
    val blurDp: Float,
    val tintAlpha: Float,
    val specularAlpha: Float,
    val dimAlpha: Float,
    val font: LauncherFont,
    val clockStyle: ClockStyle,
    val accentColor: Color,
    val surfaceTintColor: Color,
    val artwork: PresetArtwork,
    val iconFilter: IconFilterStyle,
    val iconShape: IconShapeStyle,
    val showAppLabels: Boolean = true,
    val homeLayoutStyle: HomeLayoutStyle = HomeLayoutStyle.LIST,
    val homeAlignment: HomeAlignment = HomeAlignment.LEFT,
    val clockAlignment: HomeAlignment = HomeAlignment.LEFT,
    val clockSizeScale: Float = 1.0f,
    val clockBold: Boolean = false,
    val mediaPlayerStyle: MediaPlayerStyle = MediaPlayerStyle.VINYL_STRIP,
    val mediaCardBackground: Boolean = true
)

enum class ThemePart(val labelRes: Int) {
    ALL(R.string.theme_all), CLOCK(R.string.studio_tab_clock), ICONS(R.string.studio_tab_icons),
    GLASS(R.string.studio_tab_glass), LAYOUT(R.string.studio_tab_layout),
    FONT(R.string.studio_tab_font), MEDIA(R.string.studio_tab_media)
}

fun LookPreset.applyTo(current: LauncherSettings, part: ThemePart = ThemePart.ALL): LauncherSettings {
    val nextPalette = current.palette.copy(
        tintArgb = this.surfaceTintColor.value.shr(32).toLong(),
        accentArgb = this.accentColor.value.shr(32).toLong(),
        isDarkWallpaper = true
    )
    val full = current.copy(
        glassBlurRadiusDp = blurDp,
        glassTintAlpha = tintAlpha,
        specularBorderAlpha = specularAlpha,
        wallpaperDimAlpha = dimAlpha,
        font = font,
        clockStyle = clockStyle,
        clockSizeScale = clockSizeScale,
        clockBold = clockBold,
        clockAlignment = clockAlignment,
        homeAlignment = homeAlignment,
        homeLayoutStyle = homeLayoutStyle,
        mediaPlayerStyle = mediaPlayerStyle,
        mediaCardBackground = mediaCardBackground,
        iconPackPackage = null,
        iconFilterStyle = iconFilter,
        iconShape = iconShape,
        showAppLabels = showAppLabels,
        autoWallpaperColors = false,
        palette = nextPalette
    )
    return when (part) {
        ThemePart.ALL -> full
        ThemePart.CLOCK -> current.copy(clockStyle = clockStyle, clockBold = clockBold,
            clockAlignment = clockAlignment, clockSizeScale = clockSizeScale)
        ThemePart.ICONS -> current.copy(iconPackPackage = null, iconFilterStyle = iconFilter, iconShape = iconShape)
        ThemePart.GLASS -> current.copy(palette = nextPalette, autoWallpaperColors = false,
            glassBlurRadiusDp = blurDp, glassTintAlpha = tintAlpha, specularBorderAlpha = specularAlpha,
            wallpaperDimAlpha = dimAlpha)
        ThemePart.LAYOUT -> current.copy(homeAlignment = homeAlignment, homeLayoutStyle = homeLayoutStyle,
            showAppLabels = showAppLabels)
        ThemePart.FONT -> current.copy(font = font)
        ThemePart.MEDIA -> current.copy(mediaPlayerStyle = mediaPlayerStyle, mediaCardBackground = mediaCardBackground)
    }
}

val LOOK_PRESETS = listOf(
    LookPreset(
        name = "Koi Pond",
        taglineRes = com.glasslauncher.R.string.tagline_koi_pond,
        blurDp = 12f, tintAlpha = 0.16f, specularAlpha = 0.52f, dimAlpha = 0.12f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.RUNWAY,
        accentColor = Color(0xFFFFAC77), surfaceTintColor = Color(0xFF093631),
        artwork = PresetArtwork.KOI_POND,
        iconFilter = IconFilterStyle.PASTEL_SOFT, iconShape = IconShapeStyle.CLOVER,
        homeLayoutStyle = HomeLayoutStyle.LIST,
        clockAlignment = HomeAlignment.LEFT, clockSizeScale = 1.16f,
        mediaPlayerStyle = MediaPlayerStyle.MINIMAL
    ),
    LookPreset(
        name = "Orbital Dawn",
        taglineRes = com.glasslauncher.R.string.tagline_orbital_dawn,
        blurDp = 14f, tintAlpha = 0.17f, specularAlpha = 0.55f, dimAlpha = 0.13f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.ORBIT,
        accentColor = Color(0xFFFFC1AA), surfaceTintColor = Color(0xFF20173B),
        artwork = PresetArtwork.ORBITAL_DAWN,
        iconFilter = IconFilterStyle.HOLO_PRISM, iconShape = IconShapeStyle.OCTAGON,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER, clockSizeScale = 1.24f,
        mediaPlayerStyle = MediaPlayerStyle.MINIMAL_WAVE
    ),
    LookPreset(
        name = "Sakura Tram",
        taglineRes = com.glasslauncher.R.string.tagline_sakura_tram,
        blurDp = 16f, tintAlpha = 0.18f, specularAlpha = 0.58f, dimAlpha = 0.14f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.FLIP,
        accentColor = Color(0xFFFFAAC2), surfaceTintColor = Color(0xFF331831),
        artwork = PresetArtwork.SAKURA_TRAM,
        iconFilter = IconFilterStyle.ROSE_QUARTZ, iconShape = IconShapeStyle.TICKET,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.RIGHT, clockSizeScale = 1.05f,
        mediaPlayerStyle = MediaPlayerStyle.TAPE_DECK
    ),
    LookPreset(
        name = "Signal Peak",
        taglineRes = com.glasslauncher.R.string.tagline_signal_peak,
        blurDp = 18f, tintAlpha = 0.19f, specularAlpha = 0.61f, dimAlpha = 0.15f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MATRIX,
        accentColor = Color(0xFFFFA670), surfaceTintColor = Color(0xFF221627),
        artwork = PresetArtwork.SIGNAL_PEAK,
        iconFilter = IconFilterStyle.PHOSPHOR_CRT, iconShape = IconShapeStyle.OCTAGON,
        homeLayoutStyle = HomeLayoutStyle.TEXT_ONLY,
        clockAlignment = HomeAlignment.LEFT, clockSizeScale = 1.20f,
        mediaPlayerStyle = MediaPlayerStyle.COMPACT_PILL
    ),
    LookPreset(
        name = "Deco Nocturne",
        taglineRes = com.glasslauncher.R.string.tagline_deco_nocturne,
        blurDp = 20f, tintAlpha = 0.20f, specularAlpha = 0.64f, dimAlpha = 0.16f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFF4CD86), surfaceTintColor = Color(0xFF0B2827),
        artwork = PresetArtwork.DECO_NOCTURNE,
        iconFilter = IconFilterStyle.TINTED, iconShape = IconShapeStyle.ARCH,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.CENTER, clockSizeScale = 1.34f,
        mediaPlayerStyle = MediaPlayerStyle.MINIMAL
    ),
    LookPreset(
        name = "Citrus Press",
        taglineRes = com.glasslauncher.R.string.tagline_citrus_press,
        blurDp = 22f, tintAlpha = 0.21f, specularAlpha = 0.67f, dimAlpha = 0.17f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.FLIP,
        accentColor = Color(0xFFFFD45C), surfaceTintColor = Color(0xFF103023),
        artwork = PresetArtwork.CITRUS_PRESS,
        iconFilter = IconFilterStyle.STICKER, iconShape = IconShapeStyle.CLOVER,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER, clockSizeScale = 1.18f,
        mediaPlayerStyle = MediaPlayerStyle.VINYL_STRIP
    ),
    LookPreset(
        name = "Crystal Pebble",
        taglineRes = com.glasslauncher.R.string.tagline_crystal_pebble,
        blurDp = 12f, tintAlpha = 0.09f, specularAlpha = 0.56f, dimAlpha = 0.10f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFF7DD3FC), surfaceTintColor = Color(0xFF0E1B2B),
        artwork = PresetArtwork.CRYSTAL_MIST,
        iconFilter = IconFilterStyle.GLASS, iconShape = IconShapeStyle.PEBBLE
    ),
    LookPreset(
        name = "Solar Drift",
        taglineRes = com.glasslauncher.R.string.tagline_solar_drift,
        blurDp = 16f, tintAlpha = 0.14f, specularAlpha = 0.48f, dimAlpha = 0.08f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.OUTLINE,
        accentColor = Color(0xFFFFAD77), surfaceTintColor = Color(0xFF30142D),
        artwork = PresetArtwork.SOLAR_DRIFT,
        iconFilter = IconFilterStyle.CYBER_NEON, iconShape = IconShapeStyle.CIRCLE,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER, clockSizeScale = 1.32f,
        mediaPlayerStyle = MediaPlayerStyle.TAPE_DECK
    ),
    LookPreset(
        name = "Jade Contours",
        taglineRes = com.glasslauncher.R.string.tagline_jade_contours,
        blurDp = 16f, tintAlpha = 0.14f, specularAlpha = 0.48f, dimAlpha = 0.08f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MONO_TECH,
        accentColor = Color(0xFF84FAD2), surfaceTintColor = Color(0xFF082F2B),
        artwork = PresetArtwork.JADE_CONTOURS,
        iconFilter = IconFilterStyle.PURE_LINE, iconShape = IconShapeStyle.HEXAGON,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.RIGHT, clockSizeScale = 1.12f,
        mediaPlayerStyle = MediaPlayerStyle.COMPACT_PILL
    ),
    LookPreset(
        name = "Lunar Tide",
        taglineRes = com.glasslauncher.R.string.tagline_lunar_tide,
        blurDp = 16f, tintAlpha = 0.14f, specularAlpha = 0.48f, dimAlpha = 0.08f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFBFD3FF), surfaceTintColor = Color(0xFF131D42),
        artwork = PresetArtwork.LUNAR_TIDE,
        iconFilter = IconFilterStyle.LUX_DARK, iconShape = IconShapeStyle.PEBBLE,
        homeLayoutStyle = HomeLayoutStyle.LIST,
        clockAlignment = HomeAlignment.LEFT, clockSizeScale = 1.24f,
        mediaPlayerStyle = MediaPlayerStyle.MINIMAL_WAVE
    ),
    LookPreset(
        name = "Alpine Twilight",
        taglineRes = com.glasslauncher.R.string.tagline_alpine_twilight,
        blurDp = 14f, tintAlpha = 0.10f, specularAlpha = 0.58f, dimAlpha = 0.08f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFFFDA4AF), surfaceTintColor = Color(0xFF141B2D),
        artwork = PresetArtwork.ALPINE_TWILIGHT,
        iconFilter = IconFilterStyle.GLASS, iconShape = IconShapeStyle.SQUIRCLE,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.40f,
        mediaPlayerStyle = MediaPlayerStyle.ALBUM_BACKDROP
    ),
    LookPreset(
        name = "Tokyo Rain Bokeh",
        taglineRes = com.glasslauncher.R.string.tagline_tokyo_rain_bokeh,
        blurDp = 16f, tintAlpha = 0.14f, specularAlpha = 0.64f, dimAlpha = 0.12f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.SPLIT_ACCENT,
        accentColor = Color(0xFFF59E0B), surfaceTintColor = Color(0xFF1A1020),
        artwork = PresetArtwork.TOKYO_RAIN_BOKEH,
        iconFilter = IconFilterStyle.COLOR_GLASS, iconShape = IconShapeStyle.SQUIRCLE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.LEFT,
        clockBold = true,
        mediaPlayerStyle = MediaPlayerStyle.VINYL_STRIP
    ),
    LookPreset(
        name = "Golden Hour Coast",
        taglineRes = com.glasslauncher.R.string.tagline_golden_hour_coast,
        blurDp = 13f, tintAlpha = 0.12f, specularAlpha = 0.52f, dimAlpha = 0.10f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFFBBF24), surfaceTintColor = Color(0xFF241612),
        artwork = PresetArtwork.GOLDEN_HOUR_COAST,
        iconFilter = IconFilterStyle.OIL_PAINT, iconShape = IconShapeStyle.ROUNDED_SQUARE,
        homeLayoutStyle = HomeLayoutStyle.LIST,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.45f,
        mediaPlayerStyle = MediaPlayerStyle.CLASSIC_GLASS
    ),
    LookPreset(
        name = "Misty Pine Forest",
        taglineRes = com.glasslauncher.R.string.tagline_misty_pine_forest,
        blurDp = 11f, tintAlpha = 0.11f, specularAlpha = 0.44f, dimAlpha = 0.10f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.STACKED_VERTICAL,
        accentColor = Color(0xFFA7F3D0), surfaceTintColor = Color(0xFF10201C),
        artwork = PresetArtwork.MISTY_PINE_FOREST,
        iconFilter = IconFilterStyle.CLAY_3D, iconShape = IconShapeStyle.LEAF,
        homeLayoutStyle = HomeLayoutStyle.TEXT_ONLY,
        clockAlignment = HomeAlignment.LEFT,
        clockSizeScale = 1.25f,
        mediaPlayerStyle = MediaPlayerStyle.CLASSIC_GLASS
    ),
    LookPreset(
        name = "Velvet Northern Sky",
        taglineRes = com.glasslauncher.R.string.tagline_velvet_northern_sky,
        blurDp = 14f, tintAlpha = 0.12f, specularAlpha = 0.62f, dimAlpha = 0.08f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.OUTLINE,
        accentColor = Color(0xFF93C5FD), surfaceTintColor = Color(0xFF0B1224),
        artwork = PresetArtwork.VELVET_NORTHERN_SKY,
        iconFilter = IconFilterStyle.LIQUID_CHROME, iconShape = IconShapeStyle.CIRCLE,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.45f,
        clockBold = true,
        mediaPlayerStyle = MediaPlayerStyle.VINYL_STRIP
    ),
    LookPreset(
        name = "Sunlit Travertine",
        taglineRes = com.glasslauncher.R.string.tagline_sunlit_travertine,
        blurDp = 12f, tintAlpha = 0.16f, specularAlpha = 0.46f, dimAlpha = 0.14f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.WORDS,
        accentColor = Color(0xFFE7D3B8), surfaceTintColor = Color(0xFF2B221B),
        artwork = PresetArtwork.SUNLIT_TRAVERTINE,
        iconFilter = IconFilterStyle.PAPER, iconShape = IconShapeStyle.PEBBLE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.RIGHT,
        mediaPlayerStyle = MediaPlayerStyle.CLASSIC_GLASS
    ),
    LookPreset(
        name = "Frutiger Aero",
        taglineRes = com.glasslauncher.R.string.tagline_frutiger_aero,
        blurDp = 16f, tintAlpha = 0.10f, specularAlpha = 0.70f, dimAlpha = 0.08f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFF38BDF8), surfaceTintColor = Color(0xFF082F49),
        artwork = PresetArtwork.FRUTIGER_AERO,
        iconFilter = IconFilterStyle.COLOR_GLASS, iconShape = IconShapeStyle.CIRCLE,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.35f
    ),
    LookPreset(
        name = "Liquid Mercury",
        taglineRes = com.glasslauncher.R.string.tagline_liquid_mercury,
        blurDp = 14f, tintAlpha = 0.16f, specularAlpha = 0.78f, dimAlpha = 0.06f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.OUTLINE,
        accentColor = Color(0xFFE2E8F0), surfaceTintColor = Color(0xFF0F172A),
        artwork = PresetArtwork.LIQUID_MERCURY,
        iconFilter = IconFilterStyle.LIQUID_CHROME, iconShape = IconShapeStyle.PEBBLE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.45f,
        clockBold = true,
        mediaPlayerStyle = MediaPlayerStyle.CLASSIC_GLASS
    ),
    LookPreset(
        name = "High Voltage",
        taglineRes = com.glasslauncher.R.string.tagline_high_voltage,
        blurDp = 10f, tintAlpha = 0.18f, specularAlpha = 0.72f, dimAlpha = 0.08f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.NEON_GLOW,
        accentColor = Color(0xFF38BDF8), surfaceTintColor = Color(0xFF071024),
        artwork = PresetArtwork.HIGH_VOLTAGE,
        iconFilter = IconFilterStyle.LIGHTNING, iconShape = IconShapeStyle.HEXAGON,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.RIGHT,
        clockBold = true,
        mediaPlayerStyle = MediaPlayerStyle.ALBUM_BACKDROP
    ),
    LookPreset(
        name = "Gallery Impasto",
        taglineRes = com.glasslauncher.R.string.tagline_gallery_impasto,
        blurDp = 14f, tintAlpha = 0.16f, specularAlpha = 0.44f, dimAlpha = 0.12f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFF59E0B), surfaceTintColor = Color(0xFF1E1614),
        artwork = PresetArtwork.GALLERY_IMPASTO,
        iconFilter = IconFilterStyle.OIL_PAINT, iconShape = IconShapeStyle.SQUIRCLE,
        homeAlignment = HomeAlignment.CENTER,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.50f
    ),
    LookPreset(
        name = "Soft Clay",
        taglineRes = com.glasslauncher.R.string.tagline_soft_clay,
        blurDp = 16f, tintAlpha = 0.14f, specularAlpha = 0.42f, dimAlpha = 0.10f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.WORDS,
        accentColor = Color(0xFFFDA4AF), surfaceTintColor = Color(0xFF1F1A1A),
        artwork = PresetArtwork.SOFT_CLAY,
        iconFilter = IconFilterStyle.CLAY_3D, iconShape = IconShapeStyle.ROUNDED_SQUARE,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        mediaCardBackground = false
    ),
    LookPreset(
        name = "Cathedral Prism",
        taglineRes = com.glasslauncher.R.string.tagline_cathedral_prism,
        blurDp = 14f, tintAlpha = 0.16f, specularAlpha = 0.68f, dimAlpha = 0.10f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.SPLIT_ACCENT,
        accentColor = Color(0xFFF472B6), surfaceTintColor = Color(0xFF140E26),
        artwork = PresetArtwork.CATHEDRAL_PRISM,
        iconFilter = IconFilterStyle.HOLO_PRISM, iconShape = IconShapeStyle.DIAMOND,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.40f,
        clockBold = true
    ),
    LookPreset(
        name = "Synthwave 84",
        taglineRes = com.glasslauncher.R.string.tagline_synthwave_84,
        blurDp = 12f, tintAlpha = 0.18f, specularAlpha = 0.68f, dimAlpha = 0.10f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFFFF4D94), surfaceTintColor = Color(0xFF1A092B),
        artwork = PresetArtwork.SYNTHWAVE_SUN,
        iconFilter = IconFilterStyle.CYBER_NEON, iconShape = IconShapeStyle.ROUNDED_SQUARE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.35f,
        clockBold = true,
        mediaPlayerStyle = MediaPlayerStyle.ALBUM_BACKDROP
    ),
    LookPreset(
        name = "Crimson Kyoto",
        taglineRes = com.glasslauncher.R.string.tagline_crimson_kyoto,
        blurDp = 10f, tintAlpha = 0.16f, specularAlpha = 0.50f, dimAlpha = 0.12f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.STACKED_VERTICAL,
        accentColor = Color(0xFFEF4444), surfaceTintColor = Color(0xFF1F0A0F),
        artwork = PresetArtwork.CRIMSON_MOON,
        iconFilter = IconFilterStyle.DUOTONE, iconShape = IconShapeStyle.CIRCLE
    ),
    LookPreset(
        name = "Arctic Aurora",
        taglineRes = com.glasslauncher.R.string.tagline_arctic_aurora,
        blurDp = 18f, tintAlpha = 0.12f, specularAlpha = 0.60f, dimAlpha = 0.08f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFF34D399), surfaceTintColor = Color(0xFF061B20),
        artwork = PresetArtwork.NORTHERN_AURORA,
        iconFilter = IconFilterStyle.AURORA, iconShape = IconShapeStyle.PEBBLE,
        homeAlignment = HomeAlignment.RIGHT,
        clockAlignment = HomeAlignment.RIGHT,
        mediaPlayerStyle = MediaPlayerStyle.CLASSIC_GLASS
    ),
    LookPreset(
        name = "Topo Matte",
        taglineRes = com.glasslauncher.R.string.tagline_topo_matte,
        blurDp = 11f, tintAlpha = 0.14f, specularAlpha = 0.48f, dimAlpha = 0.12f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFF7DD3FC), surfaceTintColor = Color(0xFF101C28),
        artwork = PresetArtwork.TOPO_CONTOURS,
        iconFilter = IconFilterStyle.GLYPH, iconShape = IconShapeStyle.SQUIRCLE,
        homeLayoutStyle = HomeLayoutStyle.TEXT_ONLY,
        clockBold = true,
        mediaCardBackground = false
    ),
    LookPreset(
        name = "Cyber Terminal",
        taglineRes = com.glasslauncher.R.string.tagline_cyber_terminal,
        blurDp = 6f, tintAlpha = 0.22f, specularAlpha = 0.72f, dimAlpha = 0.18f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MONO_TECH,
        accentColor = Color(0xFF4ADE80), surfaceTintColor = Color(0xFF04140B),
        artwork = PresetArtwork.CYBER_MATRIX,
        iconFilter = IconFilterStyle.PHOSPHOR_CRT, iconShape = IconShapeStyle.SHARP_SQUARE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        mediaPlayerStyle = MediaPlayerStyle.CLASSIC_GLASS
    ),
    LookPreset(
        name = "Sahara Dusk",
        taglineRes = com.glasslauncher.R.string.tagline_sahara_dusk,
        blurDp = 14f, tintAlpha = 0.16f, specularAlpha = 0.48f, dimAlpha = 0.12f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFFBBF24), surfaceTintColor = Color(0xFF26140C),
        artwork = PresetArtwork.GOLDEN_DUNES,
        iconFilter = IconFilterStyle.PAPER, iconShape = IconShapeStyle.TEARDROP,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.50f
    ),
    LookPreset(
        name = "Swiss Bauhaus",
        taglineRes = com.glasslauncher.R.string.tagline_swiss_bauhaus,
        blurDp = 8f, tintAlpha = 0.16f, specularAlpha = 0.58f, dimAlpha = 0.14f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFFF97316), surfaceTintColor = Color(0xFF18181D),
        artwork = PresetArtwork.SWISS_BAUHAUS,
        iconFilter = IconFilterStyle.KEYCAP, iconShape = IconShapeStyle.SHARP_SQUARE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockBold = true
    ),
    LookPreset(
        name = "Deep Orbit",
        taglineRes = com.glasslauncher.R.string.tagline_deep_orbit,
        blurDp = 18f, tintAlpha = 0.20f, specularAlpha = 0.54f, dimAlpha = 0.14f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.STACKED_VERTICAL,
        accentColor = Color(0xFFA78BFA), surfaceTintColor = Color(0xFF110B28),
        artwork = PresetArtwork.ORBITAL_PLANET,
        iconFilter = IconFilterStyle.TINTED, iconShape = IconShapeStyle.CIRCLE,
        homeAlignment = HomeAlignment.CENTER,
        clockAlignment = HomeAlignment.CENTER
    ),
    LookPreset(
        name = "Sakura Drift",
        taglineRes = com.glasslauncher.R.string.tagline_sakura_drift,
        blurDp = 22f, tintAlpha = 0.16f, specularAlpha = 0.46f, dimAlpha = 0.10f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFF472B6), surfaceTintColor = Color(0xFF281224),
        artwork = PresetArtwork.SAKURA_WAVES,
        iconFilter = IconFilterStyle.ROSE_QUARTZ, iconShape = IconShapeStyle.SCALLOP,
        homeAlignment = HomeAlignment.CENTER,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.25f
    ),
    LookPreset(
        name = "Pocket Pixel",
        taglineRes = com.glasslauncher.R.string.tagline_pocket_pixel,
        blurDp = 8f, tintAlpha = 0.26f, specularAlpha = 0.40f, dimAlpha = 0.14f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MONO_TECH,
        accentColor = Color(0xFF9BBC0F), surfaceTintColor = Color(0xFF16240F),
        artwork = PresetArtwork.POCKET_LCD,
        iconFilter = IconFilterStyle.GAMEBOY_LCD, iconShape = IconShapeStyle.SHARP_SQUARE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockBold = true
    ),
    LookPreset(
        name = "Monolith Noir",
        taglineRes = com.glasslauncher.R.string.tagline_monolith_noir,
        blurDp = 10f, tintAlpha = 0.22f, specularAlpha = 0.38f, dimAlpha = 0.16f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.STACKED_VERTICAL,
        accentColor = Color(0xFFFFFFFF), surfaceTintColor = Color(0xFF08080B),
        artwork = PresetArtwork.MONOLITH_NOIR,
        iconFilter = IconFilterStyle.MONOCHROME, iconShape = IconShapeStyle.CIRCLE,
        showAppLabels = false,
        homeLayoutStyle = HomeLayoutStyle.TEXT_ONLY,
        homeAlignment = HomeAlignment.RIGHT,
        clockAlignment = HomeAlignment.RIGHT,
        mediaCardBackground = false
    ),
    LookPreset(
        name = "Blueprint CAD",
        taglineRes = com.glasslauncher.R.string.tagline_blueprint_cad,
        blurDp = 8f, tintAlpha = 0.16f, specularAlpha = 0.64f, dimAlpha = 0.10f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MONO_TECH,
        accentColor = Color(0xFF38BDF8), surfaceTintColor = Color(0xFF0A2044),
        artwork = PresetArtwork.BLUEPRINT_CAD,
        iconFilter = IconFilterStyle.OUTLINED, iconShape = IconShapeStyle.SHARP_SQUARE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN
    ),
    LookPreset(
        name = "Solar Flare",
        taglineRes = com.glasslauncher.R.string.tagline_solar_flare,
        blurDp = 14f, tintAlpha = 0.16f, specularAlpha = 0.54f, dimAlpha = 0.12f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFFFB923C), surfaceTintColor = Color(0xFF240E08),
        artwork = PresetArtwork.SOLAR_FLARE,
        iconFilter = IconFilterStyle.TINTED, iconShape = IconShapeStyle.TEARDROP,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.40f,
        clockBold = true
    ),
    LookPreset(
        name = "Matcha Zen",
        taglineRes = com.glasslauncher.R.string.tagline_matcha_zen,
        blurDp = 16f, tintAlpha = 0.14f, specularAlpha = 0.44f, dimAlpha = 0.10f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFF86EFAC), surfaceTintColor = Color(0xFF132119),
        artwork = PresetArtwork.MATCHA_ZEN,
        iconFilter = IconFilterStyle.TINTED, iconShape = IconShapeStyle.LEAF,
        homeLayoutStyle = HomeLayoutStyle.TEXT_ONLY,
        homeAlignment = HomeAlignment.CENTER,
        clockAlignment = HomeAlignment.CENTER,
        mediaCardBackground = false
    ),
    LookPreset(
        name = "Midnight Rain",
        taglineRes = com.glasslauncher.R.string.tagline_midnight_rain,
        blurDp = 14f, tintAlpha = 0.14f, specularAlpha = 0.56f, dimAlpha = 0.12f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFF60A5FA), surfaceTintColor = Color(0xFF0B1426),
        artwork = PresetArtwork.MIDNIGHT_RAIN,
        iconFilter = IconFilterStyle.GLASS, iconShape = IconShapeStyle.CIRCLE,
        mediaPlayerStyle = MediaPlayerStyle.ALBUM_BACKDROP
    ),
    LookPreset(
        name = "Nebula Bloom",
        taglineRes = com.glasslauncher.R.string.tagline_nebula_bloom,
        blurDp = 16f, tintAlpha = 0.14f, specularAlpha = 0.60f, dimAlpha = 0.08f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.NEON_GLOW,
        accentColor = Color(0xFFC084FC), surfaceTintColor = Color(0xFF140B2A),
        artwork = PresetArtwork.NEBULA_BLOOM,
        iconFilter = IconFilterStyle.AURORA, iconShape = IconShapeStyle.SCALLOP,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.35f
    ),
    LookPreset(
        name = "Ocean Rays",
        taglineRes = com.glasslauncher.R.string.tagline_ocean_rays,
        blurDp = 14f, tintAlpha = 0.12f, specularAlpha = 0.58f, dimAlpha = 0.08f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.SPLIT_ACCENT,
        accentColor = Color(0xFF5EEAD4), surfaceTintColor = Color(0xFF062A3B),
        artwork = PresetArtwork.OCEAN_RAYS,
        iconFilter = IconFilterStyle.TINTED, iconShape = IconShapeStyle.PEBBLE,
        homeAlignment = HomeAlignment.RIGHT,
        clockAlignment = HomeAlignment.RIGHT
    ),
    LookPreset(
        name = "Peach Dusk",
        taglineRes = com.glasslauncher.R.string.tagline_peach_dusk,
        blurDp = 12f, tintAlpha = 0.10f, specularAlpha = 0.62f, dimAlpha = 0.16f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.WORDS,
        accentColor = Color(0xFFFDA4AF), surfaceTintColor = Color(0xFF2A1430),
        artwork = PresetArtwork.PEACH_DUSK,
        iconFilter = IconFilterStyle.STICKER, iconShape = IconShapeStyle.SQUIRCLE,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER
    ),
    LookPreset(
        name = "Mountain Mist",
        taglineRes = com.glasslauncher.R.string.tagline_mountain_mist,
        blurDp = 16f, tintAlpha = 0.16f, specularAlpha = 0.46f, dimAlpha = 0.10f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFCBD5E1), surfaceTintColor = Color(0xFF1E293B),
        artwork = PresetArtwork.MOUNTAIN_MIST,
        iconFilter = IconFilterStyle.CARBON, iconShape = IconShapeStyle.LEAF,
        homeLayoutStyle = HomeLayoutStyle.TEXT_ONLY,
        homeAlignment = HomeAlignment.CENTER,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.45f
    ),
    LookPreset(
        name = "Dot Grid",
        taglineRes = com.glasslauncher.R.string.tagline_dot_grid,
        blurDp = 10f, tintAlpha = 0.18f, specularAlpha = 0.40f, dimAlpha = 0.06f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MONO_TECH,
        accentColor = Color(0xFFFBBF24), surfaceTintColor = Color(0xFF14161C),
        artwork = PresetArtwork.DOT_GRID,
        iconFilter = IconFilterStyle.PAPER, iconShape = IconShapeStyle.SQUIRCLE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN
    ),
    LookPreset(
        name = "Chrome Waves",
        taglineRes = com.glasslauncher.R.string.tagline_chrome_waves,
        blurDp = 18f, tintAlpha = 0.14f, specularAlpha = 0.72f, dimAlpha = 0.08f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.OUTLINE,
        accentColor = Color(0xFF93C5FD), surfaceTintColor = Color(0xFF111827),
        artwork = PresetArtwork.CHROME_WAVES,
        iconFilter = IconFilterStyle.CARBON, iconShape = IconShapeStyle.HEXAGON,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.40f,
        clockBold = true
    ),
    LookPreset(
        name = "City Night",
        taglineRes = com.glasslauncher.R.string.tagline_city_night,
        blurDp = 14f, tintAlpha = 0.20f, specularAlpha = 0.50f, dimAlpha = 0.10f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFFFCD34D), surfaceTintColor = Color(0xFF15122E),
        artwork = PresetArtwork.CITY_NIGHT,
        iconFilter = IconFilterStyle.DUOTONE, iconShape = IconShapeStyle.ROUNDED_SQUARE,
        homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
        clockAlignment = HomeAlignment.RIGHT,
        mediaPlayerStyle = MediaPlayerStyle.ALBUM_BACKDROP
    ),
    LookPreset(
        name = "Prism",
        taglineRes = com.glasslauncher.R.string.tagline_prism,
        blurDp = 12f, tintAlpha = 0.12f, specularAlpha = 0.66f, dimAlpha = 0.06f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFFF472B6), surfaceTintColor = Color(0xFF0E1020),
        artwork = PresetArtwork.PRISM_BEAM,
        iconFilter = IconFilterStyle.GLASS, iconShape = IconShapeStyle.DIAMOND,
        homeLayoutStyle = HomeLayoutStyle.ICON_DOCK,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.35f
    ),
    LookPreset(
        name = "Total Eclipse",
        taglineRes = com.glasslauncher.R.string.tagline_total_eclipse,
        blurDp = 14f, tintAlpha = 0.18f, specularAlpha = 0.52f, dimAlpha = 0.04f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.NEON_GLOW,
        accentColor = Color(0xFFFBBF24), surfaceTintColor = Color(0xFF0A0A0C),
        artwork = PresetArtwork.OLED_ECLIPSE,
        iconFilter = IconFilterStyle.OUTLINED, iconShape = IconShapeStyle.CIRCLE,
        homeLayoutStyle = HomeLayoutStyle.TEXT_ONLY,
        homeAlignment = HomeAlignment.CENTER,
        clockAlignment = HomeAlignment.CENTER,
        clockSizeScale = 1.45f,
        mediaCardBackground = false
    )
)

@Composable
fun LookPresetsPreviewOverlay(
    settings: LauncherSettings,
    favorites: ImmutableList<AppInfo>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onApplyPreset: (LookPreset, Boolean) -> Unit,
    onDismiss: () -> Unit,
    startIndex: Int? = null
) {
    BackHandler(onBack = onDismiss)

    var includeWallpaper by remember { mutableStateOf(true) }

    val initialIndex = remember(settings, startIndex) {
        startIndex?.coerceIn(0, LOOK_PRESETS.lastIndex)
            ?: LOOK_PRESETS.indexOfFirst { it.applyTo(settings) == settings }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { LOOK_PRESETS.size })
    val activePreset = LOOK_PRESETS[pagerState.currentPage]
    // Android owns the wallpaper, so compare only the launcher settings.
    val isCurrentlyActive = activePreset.applyTo(settings) == settings

    val previewApps = remember(favorites) { favorites.take(6) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE080A10))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.preview_title),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.preview_subtitle, LOOK_PRESETS.size),
                            color = Color.White.copy(alpha = 0.56f),
                            fontSize = 11.5.sp
                        )
                    }
                }
                Text(
                    text = "${pagerState.currentPage + 1} / ${LOOK_PRESETS.size}",
                    color = activePreset.accentColor,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(14.dp))

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 54.dp),
                pageSpacing = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val preset = LOOK_PRESETS[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .let { abs(it).coerceIn(0f, 1f) }
                val cardScale = lerp(1f, 0.90f, pageOffset)
                val cardAlpha = lerp(1f, 0.56f, pageOffset)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            alpha = cardAlpha
                        },
                    contentAlignment = Alignment.Center
                ) {
                    MiniHomeScreenPreview(
                        preset = preset,
                        previewApps = previewApps,
                        cachedIconProvider = cachedIconProvider,
                        loadIcon = loadIcon
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Compact page indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(LOOK_PRESETS.size) { idx ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(4.dp)
                            .width(if (active) 16.dp else 4.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) activePreset.accentColor
                                else Color.White.copy(alpha = 0.24f)
                            )
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = activePreset.name,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = activePreset.font.toFontFamily()
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(activePreset.taglineRes),
                color = Color.White.copy(alpha = 0.64f),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(
                        0.8.dp,
                        if (includeWallpaper) activePreset.accentColor.copy(alpha = 0.55f)
                        else Color.White.copy(alpha = 0.16f),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { includeWallpaper = !includeWallpaper }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(
                            if (includeWallpaper) activePreset.accentColor
                            else Color.White.copy(alpha = 0.20f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (includeWallpaper) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color(0xFF0A0C12),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
                Text(
                    text = if (includeWallpaper) stringResource(R.string.preview_include_wallpaper) else stringResource(R.string.preview_keep_wallpaper),
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isCurrentlyActive) Color.White.copy(alpha = 0.14f)
                        else Color.White.copy(alpha = 0.94f)
                    )
                    .clickable {
                        onApplyPreset(activePreset, includeWallpaper)
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCurrentlyActive) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = activePreset.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = if (isCurrentlyActive) stringResource(R.string.preview_active) else stringResource(R.string.preview_apply, activePreset.name),
                        color = if (isCurrentlyActive) Color.White else Color(0xFF0A0C12),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniHomeScreenPreview(
    preset: LookPreset,
    previewApps: List<AppInfo>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?
) {
    val fontFamily = preset.font.toFontFamily()
    val accentColor = preset.accentColor

    Box(
        modifier = Modifier
            .aspectRatio(9f / 19.2f)
            .clip(RoundedCornerShape(30.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = preset.specularAlpha.coerceIn(0.22f, 0.85f)),
                        Color.White.copy(alpha = 0.08f),
                        accentColor.copy(alpha = 0.45f)
                    )
                ),
                shape = RoundedCornerShape(30.dp)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPresetWallpaper(preset.artwork, accentColor)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("01:15", color = Color.White.copy(alpha = 0.80f), fontSize = 8.sp, fontFamily = fontFamily)
                Text("5G · 88%", color = Color.White.copy(alpha = 0.70f), fontSize = 8.sp, fontFamily = fontFamily)
            }

            Spacer(Modifier.height(10.dp))

            val clockHorizontalAlign = when (preset.clockAlignment) {
                HomeAlignment.LEFT -> Alignment.Start
                HomeAlignment.CENTER -> Alignment.CenterHorizontally
                HomeAlignment.RIGHT -> Alignment.End
            }
            val appHorizontalAlign = when (preset.homeAlignment) {
                HomeAlignment.LEFT -> Alignment.Start
                HomeAlignment.CENTER -> Alignment.CenterHorizontally
                HomeAlignment.RIGHT -> Alignment.End
            }
            val clockSp = 26f * preset.clockSizeScale.coerceIn(0.8f, 1.45f)

            // Header matching preset.clockAlignment, clockSizeScale, and clockBold
            if (preset.clockAlignment == HomeAlignment.LEFT) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    com.glasslauncher.ui.home.ClockFace(
                        style = preset.clockStyle,
                        hour = 1,
                        minute = 15,
                        use24h = true,
                        accent = accentColor,
                        fontFamily = fontFamily,
                        baseSizeSp = clockSp,
                        bold = preset.clockBold
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Rounded.Cloud, null, tint = Color.White.copy(alpha = 0.90f), modifier = Modifier.size(11.dp))
                            Text("10°", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Light, fontFamily = fontFamily)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            Icon(Icons.Rounded.WaterDrop, null, tint = accentColor, modifier = Modifier.size(8.dp))
                            Text(stringResource(R.string.rain_at, "04:00"), color = accentColor, fontSize = 7.5.sp, fontFamily = fontFamily)
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(com.glasslauncher.data.model.DateStyle.SHORT.label, color = Color.White.copy(alpha = 0.86f), fontSize = 9.5.sp, fontFamily = fontFamily)
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(4.dp).clip(CircleShape).background(accentColor))
                    Text(
                        text = stringResource(R.string.sample_event),
                        color = Color.White.copy(alpha = 0.76f),
                        fontSize = 7.5.sp,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = clockHorizontalAlign
                ) {
                    com.glasslauncher.ui.home.ClockFace(
                        style = preset.clockStyle,
                        hour = 1,
                        minute = 15,
                        use24h = true,
                        accent = accentColor,
                        fontFamily = fontFamily,
                        baseSizeSp = clockSp,
                        bold = preset.clockBold
                    )
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(com.glasslauncher.data.model.DateStyle.SHORT.label, color = Color.White.copy(alpha = 0.86f), fontSize = 9.sp, fontFamily = fontFamily)
                        Icon(Icons.Rounded.Cloud, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(10.dp))
                        Text("10°", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Light, fontFamily = fontFamily)
                    }
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(4.dp).clip(CircleShape).background(accentColor))
                        Text(
                            text = stringResource(R.string.sample_event),
                            color = Color.White.copy(alpha = 0.76f),
                            fontSize = 7.5.sp,
                            fontFamily = fontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Media Player matching preset.mediaPlayerStyle and mediaCardBackground
            val mediaCardBg = when {
                preset.mediaPlayerStyle == MediaPlayerStyle.ALBUM_BACKDROP -> Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.34f), preset.surfaceTintColor.copy(alpha = 0.42f))))
                    .border(0.7.dp, Color.White.copy(alpha = preset.specularAlpha * 0.50f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 7.dp)
                preset.mediaCardBackground || preset.mediaPlayerStyle == MediaPlayerStyle.CLASSIC_GLASS -> Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(preset.surfaceTintColor.copy(alpha = 0.28f))
                    .border(0.7.dp, Color.White.copy(alpha = preset.specularAlpha * 0.45f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                else -> Modifier
            }
            Row(
                modifier = Modifier.fillMaxWidth().then(mediaCardBg),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (preset.mediaPlayerStyle == MediaPlayerStyle.VINYL_STRIP) {
                    Box(modifier = Modifier.size(30.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawArc(Color.White.copy(alpha = 0.22f), -90f, 360f, false, style = Stroke(width = 1.5.dp.toPx()))
                            drawArc(accentColor, -90f, 165f, false, style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round))
                        }
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(accentColor.copy(alpha = 0.88f), Color(0xFF151822)))),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(Modifier.size(4.5.dp).clip(CircleShape).background(Color(0xFF0A0C12)))
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(7.dp))
                            .background(Brush.linearGradient(listOf(accentColor.copy(alpha = 0.88f), Color(0xFF181C28))))
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.preview_song_title), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(R.string.preview_song_meta), color = Color.White.copy(alpha = 0.72f), fontSize = 7.sp, fontFamily = fontFamily, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(10.dp))
                    Box(
                        modifier = Modifier
                            .size(17.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f))
                            .border(0.8.dp, Color.White.copy(alpha = preset.specularAlpha * 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(10.dp))
                    }
                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(10.dp))
                }
            }

            Spacer(Modifier.height(10.dp))

            // App section matching preset.homeLayoutStyle & preset.homeAlignment
            when (preset.homeLayoutStyle) {
                HomeLayoutStyle.TWO_COLUMN -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        previewApps.take(6).chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                pair.forEach { app ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(Color.White.copy(alpha = 0.09f))
                                            .border(0.6.dp, Color.White.copy(alpha = preset.specularAlpha * 0.38f), RoundedCornerShape(11.dp))
                                            .padding(horizontal = 6.dp, vertical = 5.dp)
                                    ) {
                                        SquircleAppIcon(
                                            accent = accentColor,
                                            app = app,
                                            iconPackKey = null,
                                            loadIcon = loadIcon,
                                            size = 18.dp,
                                            iconFilter = preset.iconFilter,
                                            iconShape = preset.iconShape,
                                            cachedIconProvider = cachedIconProvider
                                        )
                                        if (preset.showAppLabels) {
                                            Text(
                                                text = app.label,
                                                color = Color.White.copy(alpha = 0.94f),
                                                fontSize = 8.5.sp,
                                                fontFamily = fontFamily,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                HomeLayoutStyle.ICON_DOCK -> {
                    Spacer(Modifier.weight(1f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        previewApps.take(4).forEach { app ->
                            SquircleAppIcon(
                                accent = accentColor,
                                app = app,
                                iconPackKey = null,
                                loadIcon = loadIcon,
                                size = 28.dp,
                                iconFilter = preset.iconFilter,
                                iconShape = preset.iconShape,
                                cachedIconProvider = cachedIconProvider
                            )
                        }
                    }
                }

                HomeLayoutStyle.TEXT_ONLY -> {
                    Column(
                        horizontalAlignment = appHorizontalAlign,
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        previewApps.take(6).forEach { app ->
                            Text(
                                text = app.label,
                                color = Color.White.copy(alpha = 0.96f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                fontFamily = fontFamily,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                HomeLayoutStyle.LIST -> {
                    Column(
                        horizontalAlignment = appHorizontalAlign,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        previewApps.take(6).forEach { app ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                if (preset.homeAlignment == HomeAlignment.RIGHT && preset.showAppLabels) {
                                    Text(
                                        text = app.label,
                                        color = Color.White.copy(alpha = 0.96f),
                                        fontSize = 10.sp,
                                        fontFamily = fontFamily,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                SquircleAppIcon(
                                    accent = accentColor,
                                    app = app,
                                    iconPackKey = null,
                                    loadIcon = loadIcon,
                                    size = 22.dp,
                                    iconFilter = preset.iconFilter,
                                    iconShape = preset.iconShape,
                                    cachedIconProvider = cachedIconProvider
                                )
                                if (preset.homeAlignment != HomeAlignment.RIGHT && preset.showAppLabels) {
                                    Text(
                                        text = app.label,
                                        color = Color.White.copy(alpha = 0.96f),
                                        fontSize = 10.sp,
                                        fontFamily = fontFamily,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

fun DrawScope.drawPresetWallpaper(artwork: PresetArtwork, accent: Color = Color(0xFF7DD3FC)) {
    val w = size.width
    val h = size.height
    if (w < 1f || h < 1f) return
    when (artwork) {
        PresetArtwork.KOI_POND -> koiPond()
        PresetArtwork.ORBITAL_DAWN -> orbitalDawn()
        PresetArtwork.SAKURA_TRAM -> sakuraTram()
        PresetArtwork.SIGNAL_PEAK -> signalPeak()
        PresetArtwork.DECO_NOCTURNE -> decoNocturne()
        PresetArtwork.CITRUS_PRESS -> citrusPress()
        PresetArtwork.SOLAR_DRIFT -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF170E30), Color(0xFF902E57), Color(0xFF240D32))))
            val sun = Offset(w * 0.5f, h * 0.39f)
            drawCircle(Brush.radialGradient(listOf(accent, Color.Transparent), sun, w * 0.54f), w * 0.54f, sun)
            drawCircle(Brush.verticalGradient(listOf(Color(0xFFFFE6A3), Color(0xFFFF5269)),
                sun.y - w * 0.24f, sun.y + w * 0.24f), w * 0.24f, sun)
            repeat(6) { layer ->
                val y = h * (0.43f + layer * 0.056f)
                val rise = if (layer % 2 == 0) h * 0.09f else -h * 0.09f
                drawPath(Path().apply {
                    moveTo(0f, y - rise)
                    cubicTo(w * 0.32f, y + rise, w * 0.72f, y - rise, w, y + rise)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }, Color(0xFF160D29).copy(alpha = 0.46f))
            }
        }
        PresetArtwork.JADE_CONTOURS -> {
            drawRect(Brush.linearGradient(listOf(Color(0xFF082323), Color(0xFF12574B), Color(0xFF04191E))))
            repeat(62) { i ->
                val y = h * (i - 10) / 42f
                val wave = h * 0.19f * kotlin.math.sin(i * 0.13f)
                drawPath(Path().apply {
                    moveTo(0f, y + wave * 0.4f)
                    cubicTo(w * 0.48f, y - wave, w * 0.58f, y + wave, w, y - wave * 0.7f)
                }, accent.copy(alpha = if (i % 5 == 0) 0.48f else 0.17f), style = Stroke(w * 0.002f))
            }
        }
        PresetArtwork.LUNAR_TIDE -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF080D25), Color(0xFF485991)), endY = h * 0.52f))
            val moon = Offset(w * 0.72f, h * 0.32f)
            repeat(100) { i ->
                drawCircle(Color.White.copy(alpha = hash01(i, 2)), w * 0.0016f,
                    Offset(w * hash01(i, 3), h * 0.5f * hash01(i, 4)))
            }
            drawCircle(Brush.radialGradient(listOf(accent, Color.Transparent), moon, w * 0.34f), w * 0.34f, moon)
            drawCircle(Color(0xFFF4F6FF), w * 0.094f, moon)
            drawRect(Brush.verticalGradient(listOf(Color(0xFF283962), Color(0xFF060F22)), startY = h * 0.52f),
                topLeft = Offset(0f, h * 0.52f))
            repeat(220) { i ->
                val depth = i / 220f
                val x = moon.x + (hash01(i, 5) - 0.5f) * w * (0.15f + depth * 0.55f)
                val start = Offset(x, h * (0.52f + depth * 0.48f))
                drawLine(accent.copy(alpha = (1f - depth) * 0.6f), start,
                    start + Offset(w * hash01(i, 6) * 0.09f, 0f), w * 0.003f)
            }
        }
        PresetArtwork.CRYSTAL_MIST -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0C1826), Color(0xFF1A314A), Color(0xFF0E1722))))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF7DD3FC).copy(alpha = 0.36f), Color.Transparent), center = Offset(w * 0.78f, h * 0.28f), radius = w * 0.58f),
                radius = w * 0.58f, center = Offset(w * 0.78f, h * 0.28f)
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color.Transparent), center = Offset(w * 0.25f, h * 0.76f), radius = w * 0.55f),
                radius = w * 0.55f, center = Offset(w * 0.25f, h * 0.76f)
            )
        }

        PresetArtwork.SYNTHWAVE_SUN -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF120624), Color(0xFF3B0D48), Color(0xFF140726))))
            val sunCenter = Offset(w * 0.68f, h * 0.56f)
            val sunR = w * 0.34f
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFD166), Color(0xFFFF4D94), Color(0xFF9333EA))),
                radius = sunR, center = sunCenter
            )
            for (i in 0..4) {
                val stripeY = sunCenter.y + sunR * (0.12f + i * 0.18f)
                drawRect(Color(0xFF1A0830), topLeft = Offset(sunCenter.x - sunR, stripeY), size = Size(sunR * 2f, 3.dp.toPx()))
            }
            val horizonY = h * 0.68f
            drawRect(Color(0xFF0E0520), topLeft = Offset(0f, horizonY), size = Size(w, h - horizonY))
            for (i in 0..6) {
                val y = horizonY + (h - horizonY) * (i / 6f) * (i / 6f)
                drawLine(Color(0xFF22D3EE).copy(alpha = 0.35f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }
            for (i in -3..3) {
                drawLine(
                    Color(0xFFFF4D94).copy(alpha = 0.32f),
                    Offset(w * 0.5f + i * w * 0.14f, horizonY),
                    Offset(w * 0.5f + i * w * 0.52f, h),
                    strokeWidth = 1f
                )
            }
        }

        PresetArtwork.CRIMSON_MOON -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF140A0D), Color(0xFF2B1016), Color(0xFF0B070A))))
            drawCircle(Color(0xFFDC2626).copy(alpha = 0.85f), radius = w * 0.28f, center = Offset(w * 0.72f, h * 0.36f))
            val m1 = Path().apply {
                moveTo(0f, h * 0.74f); lineTo(w * 0.32f, h * 0.56f); lineTo(w * 0.68f, h * 0.70f)
                lineTo(w, h * 0.54f); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(m1, Color(0xFF1A0D12))
            val m2 = Path().apply {
                moveTo(0f, h * 0.84f); lineTo(w * 0.45f, h * 0.68f); lineTo(w * 0.85f, h * 0.80f)
                lineTo(w, h * 0.74f); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(m2, Color(0xFF090608))
        }

        PresetArtwork.NORTHERN_AURORA -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF040D14), Color(0xFF071F26), Color(0xFF050A10))))
            for (i in 0..3) {
                val p = Path().apply {
                    moveTo(-w * 0.1f, h * (0.28f + i * 0.12f))
                    cubicTo(w * 0.3f, h * (0.12f + i * 0.10f), w * 0.65f, h * (0.48f + i * 0.08f), w * 1.1f, h * (0.22f + i * 0.14f))
                }
                drawPath(
                    p,
                    brush = Brush.horizontalGradient(listOf(Color(0xFF10B981).copy(alpha = 0.35f), Color(0xFF38BDF8).copy(alpha = 0.28f), Color(0xFF818CF8).copy(alpha = 0.30f))),
                    style = Stroke(width = 36f - i * 5f, cap = StrokeCap.Round)
                )
            }
        }

        PresetArtwork.TOPO_CONTOURS -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0C141D), Color(0xFF14212E), Color(0xFF0A1018))))
            val cx = w * 0.76f
            val cy = h * 0.62f
            for (r in 1..10) {
                val path = Path()
                val baseR = r * w * 0.095f
                for (deg in 0..360 step 12) {
                    val rad = deg * PI / 180.0
                    val wobble = 1.0 + 0.14 * sin(rad * 3.0 + r) + 0.08 * cos(rad * 5.0)
                    val px = cx + (baseR * wobble * cos(rad)).toFloat()
                    val py = cy + (baseR * wobble * sin(rad) * 1.3f).toFloat()
                    if (deg == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, Color(0xFF7DD3FC).copy(alpha = 0.14f), style = Stroke(width = 1.2f))
            }
        }

        PresetArtwork.CYBER_MATRIX -> {
            drawRect(Color(0xFF040D09))
            val step = 18.dp.toPx()
            var y = step
            while (y < h) {
                var x = step
                while (x < w) {
                    val dist = abs(x - w * 0.72f) + abs(y - h * 0.52f)
                    val a = (0.36f - dist / (w * 1.8f)).coerceIn(0.05f, 0.36f)
                    drawCircle(Color(0xFF4ADE80).copy(alpha = a), radius = 1.6f, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }

        PresetArtwork.GOLDEN_DUNES -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF23131A), Color(0xFF7C3221), Color(0xFFD97706))))
            drawCircle(Color(0xFFFEF08A).copy(alpha = 0.85f), radius = w * 0.16f, center = Offset(w * 0.74f, h * 0.42f))
            val d1 = Path().apply {
                moveTo(0f, h * 0.62f); cubicTo(w * 0.35f, h * 0.54f, w * 0.65f, h * 0.72f, w, h * 0.60f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(d1, Color(0xFF92400E).copy(alpha = 0.85f))
            val d2 = Path().apply {
                moveTo(0f, h * 0.78f); cubicTo(w * 0.40f, h * 0.70f, w * 0.75f, h * 0.88f, w, h * 0.76f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(d2, Color(0xFF451A03))
        }

        PresetArtwork.SWISS_BAUHAUS -> {
            drawRect(Color(0xFF141418))
            drawCircle(Color(0xFFF97316).copy(alpha = 0.85f), radius = w * 0.36f, center = Offset(w * 0.84f, h * 0.54f))
            drawRect(Color(0xFF2563EB).copy(alpha = 0.70f), topLeft = Offset(w * 0.54f, h * 0.68f), size = Size(w * 0.5f, h * 0.35f))
            drawCircle(Color(0xFFFACC15).copy(alpha = 0.75f), radius = w * 0.14f, center = Offset(w * 0.64f, h * 0.30f))
        }

        PresetArtwork.ORBITAL_PLANET -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF070614), Color(0xFF171036), Color(0xFF06060E))))
            val pc = Offset(w * 0.78f, h * 0.56f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFC4B5FD), Color(0xFF6D28D9), Color(0xFF1E1B4B))),
                radius = w * 0.28f, center = pc
            )
            drawOval(
                color = Color(0xFFE9D5FF).copy(alpha = 0.55f),
                topLeft = Offset(pc.x - w * 0.52f, pc.y - w * 0.10f),
                size = Size(w * 1.04f, w * 0.20f),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        PresetArtwork.SAKURA_WAVES -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF201124), Color(0xFF582246), Color(0xFF1B1022))))
            for (i in 0..3) {
                val wave = Path().apply {
                    val y0 = h * (0.56f + i * 0.11f)
                    moveTo(0f, y0)
                    cubicTo(w * 0.35f, y0 - 26f, w * 0.68f, y0 + 26f, w, y0 - 10f)
                    lineTo(w, h); lineTo(0f, h); close()
                }
                drawPath(wave, Color(0xFFF472B6).copy(alpha = 0.14f + i * 0.08f))
            }
        }

        PresetArtwork.OLED_ECLIPSE -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1A2914), Color(0xFF283D1B), Color(0xFF13200E))))
            val pixelStep = 14.dp.toPx()
            var py = pixelStep
            while (py < h) {
                drawLine(Color(0xFF9BBC0F).copy(alpha = 0.07f), Offset(0f, py), Offset(w, py), strokeWidth = 1f)
                py += pixelStep
            }
            var px = pixelStep
            while (px < w) {
                drawLine(Color(0xFF9BBC0F).copy(alpha = 0.05f), Offset(px, 0f), Offset(px, h), strokeWidth = 1f)
                px += pixelStep
            }
            drawRect(Color(0xFF8BAC0F).copy(alpha = 0.32f), topLeft = Offset(w * 0.68f, h * 0.34f), size = Size(w * 0.16f, w * 0.16f))
            val hill1 = Path().apply {
                moveTo(0f, h * 0.72f); lineTo(w * 0.25f, h * 0.64f); lineTo(w * 0.55f, h * 0.70f)
                lineTo(w * 0.80f, h * 0.60f); lineTo(w, h * 0.66f); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(hill1, Color(0xFF306230).copy(alpha = 0.52f))
            val hill2 = Path().apply {
                moveTo(0f, h * 0.82f); lineTo(w * 0.40f, h * 0.76f); lineTo(w * 0.75f, h * 0.84f)
                lineTo(w, h * 0.78f); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(hill2, Color(0xFF0F380F).copy(alpha = 0.80f))
        }

        PresetArtwork.MONOLITH_NOIR -> {
            drawRect(Color(0xFF020204))
            val ec = Offset(w * 0.74f, h * 0.52f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.34f), Color.Transparent), center = ec, radius = w * 0.42f),
                radius = w * 0.42f, center = ec
            )
            drawCircle(Color(0xFF020204), radius = w * 0.25f, center = ec)
            drawCircle(Color.White.copy(alpha = 0.52f), radius = w * 0.25f, center = ec, style = Stroke(width = 1.4f))
        }

        PresetArtwork.BLUEPRINT_CAD -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0A224A), Color(0xFF0E326B), Color(0xFF071A3A))))
            val grid = 22.dp.toPx()
            var gx = grid
            while (gx < w) {
                drawLine(Color(0xFF38BDF8).copy(alpha = 0.14f), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += grid
            }
            var gy = grid
            while (gy < h) {
                drawLine(Color(0xFF38BDF8).copy(alpha = 0.14f), Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += grid
            }
            val cx = w * 0.72f
            val cy = h * 0.56f
            drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.35f), radius = w * 0.30f, center = Offset(cx, cy), style = Stroke(1.5f))
            drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.22f), radius = w * 0.18f, center = Offset(cx, cy), style = Stroke(1.2f))
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.32f), Offset(cx - w * 0.38f, cy), Offset(cx + w * 0.38f, cy), strokeWidth = 1f)
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.32f), Offset(cx, cy - w * 0.38f), Offset(cx, cy + w * 0.38f), strokeWidth = 1f)
        }

        PresetArtwork.SOLAR_FLARE -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF120708), Color(0xFF3A120A), Color(0xFF0D0506))))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFDE047).copy(alpha = 0.80f), Color(0xFFEA580C).copy(alpha = 0.45f), Color.Transparent), center = Offset(w * 0.76f, h * 0.68f), radius = w * 0.65f),
                radius = w * 0.65f, center = Offset(w * 0.76f, h * 0.68f)
            )
            drawCircle(Color(0xFF0A0405), radius = w * 0.32f, center = Offset(w * 0.80f, h * 0.74f))
        }

        PresetArtwork.MATCHA_ZEN -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF14211A), Color(0xFF1E3327), Color(0xFF0F1A14))))
            val rc = Offset(w * 0.78f, h * 0.64f)
            for (i in 1..7) {
                drawCircle(
                    color = Color(0xFF86EFAC).copy(alpha = (0.24f - i * 0.024f).coerceAtLeast(0.05f)),
                    radius = w * (0.12f * i),
                    center = rc,
                    style = Stroke(width = 1.6f)
                )
            }
        }

        PresetArtwork.MIDNIGHT_RAIN -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF080E1C), Color(0xFF11203B), Color(0xFF060B15))))
            for (i in 0..22) {
                val rx = ((i * 73) % 100) / 100f * w
                val ry = ((i * 41) % 100) / 100f * h
                val len = h * (0.05f + (i % 4) * 0.025f)
                drawLine(
                    color = Color(0xFF60A5FA).copy(alpha = 0.14f + (i % 3) * 0.07f),
                    start = Offset(rx, ry),
                    end = Offset(rx - len * 0.16f, ry + len),
                    strokeWidth = 1.3f,
                    cap = StrokeCap.Round
                )
            }
        }

        PresetArtwork.NEBULA_BLOOM -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF05060F), Color(0xFF0B0A1F), Color(0xFF05060F))))
            listOf(
                Triple(Offset(w * 0.30f, h * 0.36f), w * 0.75f, Color(0xFF7C3AED).copy(alpha = 0.38f)),
                Triple(Offset(w * 0.78f, h * 0.62f), w * 0.65f, Color(0xFF14B8A6).copy(alpha = 0.26f)),
                Triple(Offset(w * 0.58f, h * 0.18f), w * 0.48f, Color(0xFFEC4899).copy(alpha = 0.20f))
            ).forEach { (c, r, col) ->
                drawCircle(Brush.radialGradient(listOf(col, Color.Transparent), center = c, radius = r), radius = r, center = c)
            }
            for (i in 0 until 110) {
                val sx = hash01(i, 1) * w
                val sy = hash01(i, 2) * h
                drawCircle(Color.White.copy(alpha = 0.30f + hash01(i, 3) * 0.6f), radius = (0.5f + hash01(i, 4) * 1.1f).dp.toPx(), center = Offset(sx, sy))
            }
        }

        PresetArtwork.OCEAN_RAYS -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0B5A78), Color(0xFF07304A), Color(0xFF02121F))))
            for (i in 0 until 6) {
                val topX = w * (0.15f + i * 0.15f)
                val spread = w * (0.10f + hash01(i, 7) * 0.12f)
                val ray = Path().apply {
                    moveTo(topX - w * 0.03f, 0f)
                    lineTo(topX + w * 0.03f, 0f)
                    lineTo(topX + spread + w * 0.18f, h * 0.85f)
                    lineTo(topX - spread + w * 0.10f, h * 0.85f)
                    close()
                }
                drawPath(ray, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), endY = h * 0.85f))
            }
            for (i in 0 until 22) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = (2f + hash01(i, 9) * 5f).dp.toPx(),
                    center = Offset(hash01(i, 10) * w, h * (0.35f + hash01(i, 11) * 0.6f)),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }

        PresetArtwork.PEACH_DUSK -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFFFDBA74), Color(0xFFF472B6), Color(0xFF7C3AED), Color(0xFF1E1B4B), Color(0xFF0F0D24))))
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFFFF7ED).copy(alpha = 0.55f), Color.Transparent), center = Offset(w * 0.62f, h * 0.30f), radius = w * 0.42f),
                radius = w * 0.42f, center = Offset(w * 0.62f, h * 0.30f)
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFFB923C).copy(alpha = 0.35f), Color.Transparent), center = Offset(w * 0.15f, h * 0.48f), radius = w * 0.5f),
                radius = w * 0.5f, center = Offset(w * 0.15f, h * 0.48f)
            )
        }

        PresetArtwork.MOUNTAIN_MIST -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF3B4A63), Color(0xFF0F172A))))
            drawCircle(Color(0xFFF1F5F9).copy(alpha = 0.85f), radius = w * 0.07f, center = Offset(w * 0.72f, h * 0.20f))
            listOf(
                Triple(0.52f, Color(0xFF64748B), 1),
                Triple(0.62f, Color(0xFF475569), 2),
                Triple(0.72f, Color(0xFF1E293B), 3)
            ).forEach { (base, col, seed) ->
                val ridge = Path().apply {
                    moveTo(0f, h)
                    var x = 0f
                    while (x <= w) {
                        val t = x / w
                        val y = h * base - h * 0.08f * (sin(t * 6.0 + seed).toFloat() * 0.6f + sin(t * 13.0 + seed * 2).toFloat() * 0.4f)
                        lineTo(x, y)
                        x += w / 60f
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(ridge, col)
                drawRect(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.06f), Color.Transparent), startY = h * (base - 0.06f), endY = h * (base + 0.06f))
                )
            }
        }

        PresetArtwork.DOT_GRID -> {
            drawRect(Color(0xFF0B0D12))
            drawCircle(
                Brush.radialGradient(listOf(accent.copy(alpha = 0.32f), Color.Transparent), center = Offset(w * 0.72f, h * 0.30f), radius = w * 0.8f),
                radius = w * 0.8f, center = Offset(w * 0.72f, h * 0.30f)
            )
            val step = 22.dp.toPx()
            var gy = step / 2f
            while (gy < h) {
                var gx = step / 2f
                while (gx < w) {
                    drawCircle(Color.White.copy(alpha = 0.12f), radius = 1.2.dp.toPx(), center = Offset(gx, gy))
                    gx += step
                }
                gy += step
            }
        }

        PresetArtwork.CHROME_WAVES -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0A0F1A), Color(0xFF111827), Color(0xFF05070C))))
            for (band in 0 until 7) {
                val offset = h * (0.18f + band * 0.11f)
                val wave = Path().apply {
                    moveTo(0f, offset)
                    var x = 0f
                    while (x <= w) {
                        lineTo(x, offset + h * 0.05f * sin(x / w * 5.0 + band * 0.9).toFloat())
                        x += w / 50f
                    }
                    x = w
                    while (x >= 0f) {
                        lineTo(x, offset + h * 0.035f + h * 0.05f * sin(x / w * 5.0 + band * 0.9 + 0.4).toFloat())
                        x -= w / 50f
                    }
                    close()
                }
                drawPath(
                    wave,
                    Brush.horizontalGradient(listOf(Color(0xFFE2E8F0).copy(alpha = 0.26f), Color(0xFF93C5FD).copy(alpha = 0.14f), Color(0xFF64748B).copy(alpha = 0.04f)))
                )
            }
        }

        PresetArtwork.CITY_NIGHT -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0B1022), Color(0xFF1E1B4B), Color(0xFF3B2A6B))))
            for (i in 0 until 40) {
                drawCircle(Color.White.copy(alpha = 0.25f + hash01(i, 21) * 0.5f), radius = 0.8.dp.toPx(), center = Offset(hash01(i, 22) * w, hash01(i, 23) * h * 0.45f))
            }
            var bx = 0f
            var b = 0
            while (bx < w) {
                val bw = w * (0.07f + hash01(b, 31) * 0.09f)
                val bh = h * (0.18f + hash01(b, 32) * 0.30f)
                val top = h - bh
                drawRect(Color(0xFF0A0D18), topLeft = Offset(bx, top), size = Size(bw + 1f, bh))
                val win = 3.dp.toPx()
                var wy = top + win * 2
                while (wy < h - win * 2) {
                    var wx = bx + win
                    while (wx < bx + bw - win * 1.5f) {
                        if (hash01((wx * 7 + wy * 13).toInt(), 41) > 0.72f) {
                            drawRect(Color(0xFFFCD34D).copy(alpha = 0.55f), topLeft = Offset(wx, wy), size = Size(win, win * 1.3f))
                        }
                        wx += win * 2.2f
                    }
                    wy += win * 2.6f
                }
                bx += bw
                b++
            }
        }

        PresetArtwork.PRISM_BEAM -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF07080D), Color(0xFF0E1020), Color(0xFF07080D))))
            val apex = Offset(w * 0.45f, h * 0.40f)
            drawLine(Color.White.copy(alpha = 0.85f), Offset(0f, h * 0.47f), Offset(w * 0.40f, h * 0.43f), strokeWidth = 2.dp.toPx())
            val spectrum = listOf(0xFFEF4444, 0xFFF97316, 0xFFFACC15, 0xFF22C55E, 0xFF3B82F6, 0xFF8B5CF6)
            spectrum.forEachIndexed { i, c ->
                val wedge = Path().apply {
                    moveTo(w * 0.50f, h * 0.43f)
                    lineTo(w * 1.05f, h * (0.30f + i * 0.055f))
                    lineTo(w * 1.05f, h * (0.355f + i * 0.055f))
                    close()
                }
                drawPath(wedge, Color(c).copy(alpha = 0.55f))
            }
            val prism = Path().apply {
                moveTo(apex.x, apex.y - w * 0.14f)
                lineTo(apex.x + w * 0.13f, apex.y + w * 0.10f)
                lineTo(apex.x - w * 0.13f, apex.y + w * 0.10f)
                close()
            }
            drawPath(prism, Color.White.copy(alpha = 0.06f))
            drawPath(prism, Color.White.copy(alpha = 0.70f), style = Stroke(width = 1.5.dp.toPx()))
        }

        PresetArtwork.POCKET_LCD -> {
            // Dark olive handheld screen with chunky pixel hills and a pixel sun
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0F2A12), Color(0xFF16381A), Color(0xFF0B1F0D))))
            val px = 8.dp.toPx()
            val cols = (w / px).toInt() + 1
            for (c in 0 until cols) {
                val hill = h * (0.70f + 0.08f * sin(c * 0.35).toFloat() + 0.04f * sin(c * 0.9).toFloat())
                var y = hill
                while (y < h) {
                    val shade = if (y < hill + px * 2) Color(0xFF8BAC0F) else Color(0xFF306230)
                    drawRect(shade, topLeft = Offset(c * px, (y / px).toInt() * px), size = Size(px - 1f, px - 1f))
                    y += px
                }
            }
            val sunC = Offset(w * 0.72f, h * 0.24f)
            val sunR = 6
            for (dx in -sunR..sunR) for (dy in -sunR..sunR) {
                if (dx * dx + dy * dy <= sunR * sunR) {
                    drawRect(Color(0xFF9BBC0F), topLeft = Offset(sunC.x + dx * px, sunC.y + dy * px), size = Size(px - 1f, px - 1f))
                }
            }
            var gy = 0f
            while (gy < h) {
                drawRect(Color.Black.copy(alpha = 0.10f), topLeft = Offset(0f, gy), size = Size(w, 1f))
                gy += 3.dp.toPx()
            }
        }

        PresetArtwork.FRUTIGER_AERO -> {
            // Early-2000s aqua sky, sunlit rolling emerald hills, and glossy glass water bubbles
            drawRect(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xFF0284C7),
                        0.42f to Color(0xFF38BDF8),
                        0.72f to Color(0xFF0EA5E9),
                        1.00f to Color(0xFF047857)
                    )
                )
            )
            // Soft warm sunburst glow from top-right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFE0F2FE).copy(alpha = 0.65f), Color(0xFF7DD3FC).copy(alpha = 0.25f), Color.Transparent),
                    center = Offset(w * 0.82f, h * 0.14f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.82f, h * 0.14f)
            )
            // Lush curved emerald hills at bottom
            val hill1 = Path().apply {
                moveTo(0f, h * 0.72f)
                cubicTo(w * 0.30f, h * 0.62f, w * 0.70f, h * 0.80f, w, h * 0.68f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hill1, Brush.verticalGradient(listOf(Color(0xFF34D399).copy(alpha = 0.85f), Color(0xFF065F46))))
            val hill2 = Path().apply {
                moveTo(0f, h * 0.82f)
                cubicTo(w * 0.35f, h * 0.76f, w * 0.68f, h * 0.90f, w, h * 0.78f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(hill2, Brush.verticalGradient(listOf(Color(0xFF10B981).copy(alpha = 0.90f), Color(0xFF064E3B))))
            // Glossy translucent glass water bubbles
            val bubbles = listOf(
                Triple(0.24f, 0.32f, 0.16f),
                Triple(0.76f, 0.44f, 0.22f),
                Triple(0.54f, 0.24f, 0.09f),
                Triple(0.36f, 0.58f, 0.12f),
                Triple(0.80f, 0.68f, 0.08f)
            )
            bubbles.forEach { (bx, by, br) ->
                val c = Offset(w * bx, h * by)
                val r = w * br
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.14f), Color(0xFF7DD3FC).copy(alpha = 0.26f), Color.White.copy(alpha = 0.45f)),
                        center = c,
                        radius = r
                    ),
                    radius = r,
                    center = c
                )
                drawCircle(Color.White.copy(alpha = 0.55f), radius = r, center = c, style = Stroke(width = 1.4.dp.toPx()))
                // Specular crescent highlight inside bubble
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.85f), Color.Transparent),
                        center = Offset(c.x - r * 0.34f, c.y - r * 0.34f),
                        radius = r * 0.42f
                    ),
                    radius = r * 0.42f,
                    center = Offset(c.x - r * 0.34f, c.y - r * 0.34f)
                )
            }
        }

        PresetArtwork.LIQUID_MERCURY -> {
            // Pitch dark studio with sculpted molten chrome spheres & mercury wave ribbons
            drawRect(Brush.verticalGradient(listOf(Color(0xFF05070D), Color(0xFF0B101D), Color(0xFF05060A))))
            // Flowing molten chrome ribbon
            for (i in 0..4) {
                val p = Path().apply {
                    val y0 = h * (0.28f + i * 0.11f)
                    moveTo(-w * 0.1f, y0)
                    cubicTo(w * 0.32f, y0 - h * 0.12f, w * 0.66f, y0 + h * 0.14f, w * 1.1f, y0 - h * 0.05f)
                }
                drawPath(
                    p,
                    Brush.linearGradient(
                        listOf(Color(0xFF1E293B), Color(0xFFF8FAFC), Color(0xFF64748B), Color(0xFFE2E8F0), Color(0xFF0F172A))
                    ),
                    style = Stroke(width = (26 - i * 3).dp.toPx(), cap = StrokeCap.Round)
                )
            }
            // Sculpted liquid mercury orbs
            listOf(Triple(0.72f, 0.36f, 0.25f), Triple(0.28f, 0.64f, 0.18f), Triple(0.68f, 0.74f, 0.11f)).forEach { (ox, oy, orad) ->
                val c = Offset(w * ox, h * oy)
                val r = w * orad
                drawCircle(
                    brush = Brush.linearGradient(
                        colorStops = arrayOf(
                            0.00f to Color(0xFF0F172A),
                            0.24f to Color(0xFFFFFFFF),
                            0.46f to Color(0xFF64748B),
                            0.64f to Color(0xFF090D16),
                            0.88f to Color(0xFFCBD5E1),
                            1.00f to Color(0xFF334155)
                        ),
                        start = Offset(c.x - r, c.y - r),
                        end = Offset(c.x + r, c.y + r)
                    ),
                    radius = r,
                    center = c
                )
                drawCircle(Color.White.copy(alpha = 0.55f), radius = r, center = c, style = Stroke(width = 1.dp.toPx()))
            }
        }

        PresetArtwork.HIGH_VOLTAGE -> {
            // Midnight thundercloud storm with dramatic branching electric lightning bolts
            drawRect(Brush.verticalGradient(listOf(Color(0xFF030612), Color(0xFF0B1430), Color(0xFF050814))))
            // Electric storm cloud glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.36f), Color(0xFF6366F1).copy(alpha = 0.18f), Color.Transparent),
                    center = Offset(w * 0.55f, h * 0.28f),
                    radius = w * 0.90f
                ),
                radius = w * 0.90f,
                center = Offset(w * 0.55f, h * 0.28f)
            )
            val mainBolt = Path().apply {
                moveTo(w * 0.62f, 0f)
                lineTo(w * 0.48f, h * 0.18f)
                lineTo(w * 0.60f, h * 0.25f)
                lineTo(w * 0.38f, h * 0.46f)
                lineTo(w * 0.52f, h * 0.52f)
                lineTo(w * 0.26f, h * 0.78f)
                lineTo(w * 0.36f, h * 0.84f)
                lineTo(w * 0.18f, h)
            }
            val branch1 = Path().apply {
                moveTo(w * 0.48f, h * 0.18f)
                lineTo(w * 0.24f, h * 0.32f)
                lineTo(w * 0.14f, h * 0.42f)
            }
            val branch2 = Path().apply {
                moveTo(w * 0.38f, h * 0.46f)
                lineTo(w * 0.74f, h * 0.62f)
                lineTo(w * 0.88f, h * 0.74f)
            }
            listOf(mainBolt to 1f, branch1 to 0.6f, branch2 to 0.65f).forEach { (path, strength) ->
                drawPath(path, Color(0xFF38BDF8).copy(alpha = 0.32f * strength), style = Stroke(width = 22.dp.toPx() * strength, cap = StrokeCap.Round))
                drawPath(path, Color(0xFF7DD3FC).copy(alpha = 0.68f * strength), style = Stroke(width = 7.dp.toPx() * strength, cap = StrokeCap.Round))
                drawPath(path, Color.White.copy(alpha = 0.95f * strength), style = Stroke(width = 2.4.dp.toPx() * strength, cap = StrokeCap.Round))
            }
        }

        PresetArtwork.GALLERY_IMPASTO -> {
            // Museum abstract oil painting with sweeping curved impasto brushstrokes
            drawRect(Brush.verticalGradient(listOf(Color(0xFF172038), Color(0xFF23191B), Color(0xFF120E10))))
            val strokes = listOf(
                Triple(Color(0xFF1D4ED8), 0.18f, 0.16f),
                Triple(Color(0xFF0F766E), 0.32f, 0.18f),
                Triple(Color(0xFFD97706), 0.48f, 0.20f),
                Triple(Color(0xFFEA580C), 0.62f, 0.18f),
                Triple(Color(0xFFFDE68A), 0.40f, 0.09f),
                Triple(Color(0xFF9A3412), 0.78f, 0.22f)
            )
            strokes.forEachIndexed { idx, (color, yFrac, thickness) ->
                val p = Path().apply {
                    val y = h * yFrac
                    moveTo(-w * 0.15f, y + h * 0.06f)
                    cubicTo(
                        w * 0.30f, y - h * (0.10f - (idx % 2) * 0.04f),
                        w * 0.72f, y + h * (0.12f - (idx % 3) * 0.03f),
                        w * 1.15f, y - h * 0.05f
                    )
                }
                // Dark pigment under-stroke for physical oil depth
                drawPath(p, Color.Black.copy(alpha = 0.28f), style = Stroke(width = h * thickness, cap = StrokeCap.Round))
                drawPath(p, color.copy(alpha = 0.86f), style = Stroke(width = h * thickness * 0.86f, cap = StrokeCap.Round))
                drawPath(p, Color(0xFFFFFBEB).copy(alpha = 0.16f), style = Stroke(width = h * thickness * 0.24f, cap = StrokeCap.Round))
            }
        }

        PresetArtwork.SOFT_CLAY -> {
            // Warm tactile Japandi studio with pillowy 3D matte-clay arches & floating spheres
            drawRect(Brush.verticalGradient(listOf(Color(0xFF2B2422), Color(0xFF242A27), Color(0xFF1B1918))))
            // Soft sage & terracotta 3D clay spheres
            val clayShapes = listOf(
                Triple(Offset(w * 0.76f, h * 0.28f), w * 0.32f, Color(0xFFE07A5F)),
                Triple(Offset(w * 0.22f, h * 0.66f), w * 0.38f, Color(0xFF81B29A)),
                Triple(Offset(w * 0.72f, h * 0.78f), w * 0.24f, Color(0xFFF2CC8F))
            )
            clayShapes.forEach { (center, radius, base) ->
                drawCircle(
                    color = Color.Black.copy(alpha = 0.28f),
                    radius = radius,
                    center = Offset(center.x + 8.dp.toPx(), center.y + 12.dp.toPx())
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            androidx.compose.ui.graphics.lerp(base, Color.White, 0.35f),
                            base,
                            androidx.compose.ui.graphics.lerp(base, Color(0xFF1A1412), 0.42f)
                        ),
                        center = Offset(center.x - radius * 0.30f, center.y - radius * 0.30f),
                        radius = radius * 1.35f
                    ),
                    radius = radius,
                    center = center
                )
            }
        }

        PresetArtwork.CATHEDRAL_PRISM -> {
            // Luminous backlit stained-glass geometric mosaic with jewel facets and dark lead lines
            drawRect(Color(0xFF0A0814))
            val facets = listOf(
                Pair(listOf(Offset(0f, 0f), Offset(w * 0.55f, 0f), Offset(w * 0.35f, h * 0.32f), Offset(0f, h * 0.24f)), Color(0xFF2563EB)),
                Pair(listOf(Offset(w * 0.55f, 0f), Offset(w, 0f), Offset(w, h * 0.28f), Offset(w * 0.35f, h * 0.32f)), Color(0xFF9333EA)),
                Pair(listOf(Offset(0f, h * 0.24f), Offset(w * 0.35f, h * 0.32f), Offset(w * 0.22f, h * 0.62f), Offset(0f, h * 0.55f)), Color(0xFF0D9488)),
                Pair(listOf(Offset(w * 0.35f, h * 0.32f), Offset(w, h * 0.28f), Offset(w * 0.68f, h * 0.64f), Offset(w * 0.22f, h * 0.62f)), Color(0xFFDB2777)),
                Pair(listOf(Offset(w, h * 0.28f), Offset(w, h * 0.72f), Offset(w * 0.68f, h * 0.64f)), Color(0xFFD97706)),
                Pair(listOf(Offset(0f, h * 0.55f), Offset(w * 0.22f, h * 0.62f), Offset(w * 0.48f, h), Offset(0f, h)), Color(0xFF4F46E5)),
                Pair(listOf(Offset(w * 0.22f, h * 0.62f), Offset(w * 0.68f, h * 0.64f), Offset(w, h), Offset(w * 0.48f, h)), Color(0xFF059669)),
                Pair(listOf(Offset(w * 0.68f, h * 0.64f), Offset(w, h * 0.72f), Offset(w, h)), Color(0xFFE11D48))
            )
            val leadWidth = 3.5.dp.toPx()
            facets.forEach { (pts, col) ->
                val p = Path().apply {
                    moveTo(pts.first().x, pts.first().y)
                    pts.drop(1).forEach { lineTo(it.x, it.y) }
                    close()
                }
                drawPath(
                    p,
                    Brush.linearGradient(
                        listOf(
                            androidx.compose.ui.graphics.lerp(col, Color.White, 0.22f).copy(alpha = 0.80f),
                            col.copy(alpha = 0.62f),
                            androidx.compose.ui.graphics.lerp(col, Color.Black, 0.35f).copy(alpha = 0.82f)
                        )
                    )
                )
                drawPath(p, Color(0xFF09070F), style = Stroke(width = leadWidth))
            }
        }

        PresetArtwork.ALPINE_TWILIGHT -> {
            // Photorealistic blue-hour alpine peaks, twilight sky scatter, soft horizon mist, and mirrored lake
            val horizonY = h * 0.62f
            drawRect(
                Brush.verticalGradient(
                    0.00f to Color(0xFF0A1128),
                    0.22f to Color(0xFF192447),
                    0.44f to Color(0xFF4C3B69),
                    0.56f to Color(0xFFC26D7A),
                    0.62f to Color(0xFFF3B18A),
                    0.63f to Color(0xFF3E3554),
                    0.82f to Color(0xFF131B33),
                    1.00f to Color(0xFF080D1B)
                )
            )
            // Soft solar afterglow at the pass
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFFFFD8B0).copy(alpha = 0.55f), Color(0xFFE88488).copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(w * 0.54f, horizonY - h * 0.02f),
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = Offset(w * 0.54f, horizonY - h * 0.02f)
            )
            // Upper twilight stars fading down toward the horizon
            for (i in 0 until 65) {
                val sx = hash01(i, 41) * w
                val sy = hash01(i, 42) * horizonY * 0.62f
                val fade = (1f - sy / (horizonY * 0.62f)).coerceIn(0f, 1f)
                val r = (w * 0.0014f) + hash01(i, 43) * (w * 0.0022f)
                drawCircle(Color.White.copy(alpha = (0.18f + hash01(i, 44) * 0.68f) * fade), radius = r, center = Offset(sx, sy))
            }
            // Distant misty ridge
            fun buildRidge(baseY: Float, amp: Float, seed: Int, invert: Boolean = false): Path {
                val steps = 42
                return Path().apply {
                    moveTo(0f, if (invert) horizonY else baseY)
                    for (s in 0..steps) {
                        val t = s.toFloat() / steps
                        val x = t * w
                        val peak = (
                            sin(t * PI.toFloat() * 2.4f + seed) * 0.45f +
                            sin(t * PI.toFloat() * 5.7f + seed * 1.9f) * 0.28f +
                            cos(t * PI.toFloat() * 11.3f + seed * 0.7f) * 0.14f +
                            abs(sin(t * PI.toFloat() * 3.1f + seed * 2.3f)) * 0.28f
                        ) * amp
                        val y = if (invert) horizonY + (horizonY - (baseY - peak)) * 0.72f else baseY - peak
                        lineTo(x, y)
                    }
                    lineTo(w, if (invert) horizonY else h)
                    lineTo(0f, if (invert) horizonY else h)
                    close()
                }
            }
            drawPath(buildRidge(horizonY - h * 0.05f, h * 0.11f, 3), Brush.verticalGradient(listOf(Color(0xFF473E6B), Color(0xFF2A294B)), startY = horizonY - h * 0.20f, endY = horizonY))
            // Soft pink-blue valley mist between distant & main peaks
            drawRect(
                Brush.verticalGradient(listOf(Color.Transparent, Color(0xFFE7A9A0).copy(alpha = 0.24f), Color.Transparent), startY = horizonY - h * 0.12f, endY = horizonY + h * 0.02f),
                topLeft = Offset(0f, horizonY - h * 0.12f), size = Size(w, h * 0.14f)
            )
            // Main snow-kissed alpine ridge
            val mainRidge = buildRidge(horizonY - h * 0.01f, h * 0.14f, 11)
            drawPath(mainRidge, Brush.verticalGradient(listOf(Color(0xFF283456), Color(0xFF131B32)), startY = horizonY - h * 0.20f, endY = horizonY))
            // Subtle rosy alpenglow catch on the high snow faces
            drawPath(mainRidge, Brush.linearGradient(listOf(Color(0xFFFDA4AF).copy(alpha = 0.22f), Color.Transparent), start = Offset(w * 0.75f, horizonY - h * 0.16f), end = Offset(w * 0.25f, horizonY)))
            // Mirrored alpine lake below horizon
            drawRect(
                Brush.verticalGradient(
                    listOf(Color(0xFF43375A), Color(0xFF1A233E), Color(0xFF0A1021)),
                    startY = horizonY, endY = h
                ),
                topLeft = Offset(0f, horizonY), size = Size(w, h - horizonY)
            )
            drawPath(buildRidge(horizonY - h * 0.01f, h * 0.14f, 11, invert = true), Color(0xFF0C1224).copy(alpha = 0.62f))
            // Soft warm reflected afterglow on water
            drawCircle(
                Brush.radialGradient(
                    listOf(Color(0xFFF6B593).copy(alpha = 0.34f), Color(0xFFC26D7A).copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * 0.54f, horizonY + h * 0.06f),
                    radius = w * 0.55f
                ),
                radius = w * 0.55f,
                center = Offset(w * 0.54f, horizonY + h * 0.06f)
            )
            // Fine horizontal water ripples
            for (i in 0 until 38) {
                val t = i / 37f
                val y = horizonY + h * 0.015f + (t * t) * (h - horizonY) * 0.92f
                val rw = w * (0.08f + hash01(i, 48) * 0.32f)
                val rx = w * 0.52f + (hash01(i, 49) - 0.5f) * w * 0.75f - rw * 0.5f
                drawLine(
                    color = Color(0xFFFDE1C6).copy(alpha = (1f - t) * 0.22f),
                    start = Offset(rx, y),
                    end = Offset(rx + rw, y),
                    strokeWidth = (w * 0.0016f) * (1f + t)
                )
            }
        }

        PresetArtwork.TOKYO_RAIN_BOKEH -> {
            // Realistic moody night rain through glass: layered out-of-focus city bokeh orbs + wet streaks
            drawRect(
                Brush.verticalGradient(
                    0.00f to Color(0xFF090B16),
                    0.35f to Color(0xFF131126),
                    0.72f to Color(0xFF1A1326),
                    1.00f to Color(0xFF090A12)
                )
            )
            // Soft ambient street haze glows
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFF59E0B).copy(alpha = 0.22f), Color.Transparent), center = Offset(w * 0.25f, h * 0.62f), radius = w * 0.75f),
                radius = w * 0.75f, center = Offset(w * 0.25f, h * 0.62f)
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFFEC4899).copy(alpha = 0.22f), Color.Transparent), center = Offset(w * 0.78f, h * 0.36f), radius = w * 0.68f),
                radius = w * 0.68f, center = Offset(w * 0.78f, h * 0.36f)
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0xFF06B6D4).copy(alpha = 0.18f), Color.Transparent), center = Offset(w * 0.62f, h * 0.78f), radius = w * 0.65f),
                radius = w * 0.65f, center = Offset(w * 0.62f, h * 0.78f)
            )
            val bokehPalette = listOf(
                Color(0xFFFBBF24), Color(0xFFF59E0B), Color(0xFFFB7185),
                Color(0xFFEC4899), Color(0xFF38BDF8), Color(0xFF2DD4BF), Color(0xFFFDE68A)
            )
            // Back-layer huge soft optical bokeh discs
            for (i in 0 until 22) {
                val cx = hash01(i, 61) * w
                val cy = h * 0.14f + hash01(i, 62) * h * 0.78f
                val r = w * (0.07f + hash01(i, 63) * 0.13f)
                val col = bokehPalette[i % bokehPalette.size]
                drawCircle(
                    Brush.radialGradient(
                        0.00f to col.copy(alpha = 0.14f),
                        0.72f to col.copy(alpha = 0.22f),
                        0.88f to col.copy(alpha = 0.32f),
                        1.00f to Color.Transparent,
                        center = Offset(cx, cy), radius = r
                    ),
                    radius = r, center = Offset(cx, cy)
                )
            }
            // Mid-layer crisp-rim bokeh circles (realistic camera aperture look)
            for (i in 0 until 32) {
                val cx = hash01(i, 65) * w
                val cy = h * 0.10f + hash01(i, 66) * h * 0.84f
                val r = w * (0.022f + hash01(i, 67) * 0.055f)
                val col = bokehPalette[(i + 2) % bokehPalette.size]
                val alpha = 0.16f + hash01(i, 68) * 0.26f
                drawCircle(
                    Brush.radialGradient(
                        0.0f to col.copy(alpha = alpha * 0.75f),
                        0.82f to col.copy(alpha = alpha),
                        1.0f to col.copy(alpha = 0f),
                        center = Offset(cx, cy), radius = r
                    ),
                    radius = r, center = Offset(cx, cy)
                )
                drawCircle(col.copy(alpha = alpha * 0.55f), radius = r * 0.88f, center = Offset(cx, cy), style = Stroke(width = w * 0.0025f))
            }
            // Wet-glass raindrop trails & tiny specular beads
            for (i in 0 until 45) {
                val rx = hash01(i, 71) * w
                val ry = hash01(i, 72) * h
                val len = h * (0.025f + hash01(i, 73) * 0.075f)
                drawLine(
                    Brush.verticalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.20f)), startY = ry - len, endY = ry),
                    start = Offset(rx, ry - len),
                    end = Offset(rx, ry),
                    strokeWidth = w * 0.0028f,
                    cap = StrokeCap.Round
                )
                val dropR = w * (0.0035f + hash01(i, 74) * 0.0045f)
                drawCircle(Color.White.copy(alpha = 0.28f), radius = dropR, center = Offset(rx, ry))
                drawCircle(Color.White.copy(alpha = 0.60f), radius = dropR * 0.35f, center = Offset(rx - dropR * 0.25f, ry - dropR * 0.25f))
            }
        }

        PresetArtwork.GOLDEN_HOUR_COAST -> {
            // Realistic warm Pacific golden-hour sunset over shimmering twilight ocean
            val horizonY = h * 0.58f
            drawRect(
                Brush.verticalGradient(
                    0.00f to Color(0xFF1A1E3B),
                    0.18f to Color(0xFF3F2E56),
                    0.36f to Color(0xFF9C4D5D),
                    0.49f to Color(0xFFE07A5F),
                    0.56f to Color(0xFFF6BD60),
                    0.58f to Color(0xFFFFE5A8),
                    0.60f to Color(0xFF6B3D4E),
                    0.78f to Color(0xFF211C33),
                    1.00f to Color(0xFF0D0F1D)
                )
            )
            // Atmospheric sun halo & glowing solar disc just kissing the horizon
            val sunCenter = Offset(w * 0.50f, horizonY - h * 0.025f)
            drawCircle(
                Brush.radialGradient(
                    0.00f to Color(0xFFFFFBEB).copy(alpha = 0.92f),
                    0.16f to Color(0xFFFDE68A).copy(alpha = 0.65f),
                    0.42f to Color(0xFFF59E0B).copy(alpha = 0.28f),
                    1.00f to Color.Transparent,
                    center = sunCenter, radius = w * 0.78f
                ),
                radius = w * 0.78f, center = sunCenter
            )
            drawCircle(Color(0xFFFFF8DC).copy(alpha = 0.88f), radius = w * 0.085f, center = sunCenter)
            // Soft backlit cirrus cloud bands
            for (i in 0 until 9) {
                val cy = h * (0.16f + i * 0.044f)
                val cx = w * (0.15f + hash01(i, 81) * 0.70f)
                val cw = w * (0.42f + hash01(i, 82) * 0.45f)
                val ch = h * (0.016f + hash01(i, 83) * 0.018f)
                drawOval(
                    Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFFC994).copy(alpha = 0.24f), Color(0xFF7B3E57).copy(alpha = 0.16f), Color.Transparent), startX = cx - cw * 0.5f, endX = cx + cw * 0.5f),
                    topLeft = Offset(cx - cw * 0.5f, cy - ch * 0.5f),
                    size = Size(cw, ch)
                )
            }
            // Distant coastal headland silhouette
            val headland = Path().apply {
                moveTo(0f, horizonY)
                lineTo(0f, horizonY - h * 0.028f)
                quadraticTo(w * 0.18f, horizonY - h * 0.042f, w * 0.34f, horizonY)
                close()
            }
            drawPath(headland, Color(0xFF2B1C2D).copy(alpha = 0.72f))
            // Ocean surface base
            drawRect(
                Brush.verticalGradient(listOf(Color(0xFF472B3F), Color(0xFF1A182D), Color(0xFF0A0D18)), startY = horizonY, endY = h),
                topLeft = Offset(0f, horizonY), size = Size(w, h - horizonY)
            )
            // Shimmering broken golden sunlight path across the water
            for (i in 0 until 68) {
                val t = i / 67f
                val y = horizonY + h * 0.008f + (t * t) * (h - horizonY) * 0.94f
                val spread = w * (0.09f + t * 0.36f)
                val segW = w * (0.04f + hash01(i, 87) * (0.14f + t * 0.12f))
                val x = w * 0.50f + (hash01(i, 88) - 0.5f) * spread - segW * 0.5f
                val brightness = (1f - t * 0.65f) * (0.35f + hash01(i, 89) * 0.55f)
                drawLine(
                    color = androidx.compose.ui.graphics.lerp(Color(0xFFFFF3C4), Color(0xFFF59E0B), t).copy(alpha = brightness),
                    start = Offset(x, y),
                    end = Offset(x + segW, y),
                    strokeWidth = w * (0.0022f + t * 0.0045f),
                    cap = StrokeCap.Round
                )
            }
        }

        PresetArtwork.MISTY_PINE_FOREST -> {
            // Realistic Pacific Northwest fog-shrouded evergreen ridges & soft volumetric sunbeams
            drawRect(
                Brush.verticalGradient(
                    0.00f to Color(0xFF536966),
                    0.26f to Color(0xFF7B938E),
                    0.50f to Color(0xFF4C635D),
                    0.78f to Color(0xFF1A2B26),
                    1.00f to Color(0xFF091210)
                )
            )
            // Soft diagonal misty sunlight shafts from upper right
            for (b in 0 until 4) {
                val bx = w * (0.42f + b * 0.18f)
                val beam = Path().apply {
                    moveTo(bx, 0f)
                    lineTo(bx + w * 0.16f, 0f)
                    lineTo(bx - w * 0.24f, h * 0.80f)
                    lineTo(bx - w * 0.44f, h * 0.80f)
                    close()
                }
                drawPath(beam, Brush.verticalGradient(listOf(Color(0xFFE6F4EF).copy(alpha = 0.14f), Color.Transparent), startY = 0f, endY = h * 0.78f))
            }
            // Six depth-ordered pine-covered mountain ridges with mist veil between each layer
            val ridgeColors = listOf(
                Color(0xFF58706B), Color(0xFF425A55), Color(0xFF2E4540),
                Color(0xFF1D322D), Color(0xFF12231F), Color(0xFF08120F)
            )
            for (layer in 0 until 6) {
                val baseY = h * (0.34f + layer * 0.105f)
                val treeScale = h * (0.014f + layer * 0.007f)
                val ridgePath = Path().apply {
                    moveTo(0f, h)
                    val pts = 72
                    for (i in 0..pts) {
                        val t = i.toFloat() / pts
                        val x = t * w
                        val hill = sin(t * PI.toFloat() * (1.8f + layer * 0.4f) + layer * 1.7f) * h * 0.045f +
                            cos(t * PI.toFloat() * 3.7f + layer) * h * 0.018f
                        // Fine jagged conifer treetop silhouette
                        val spire = if (i % 2 == 0) hash01(i + layer * 97, 91) * treeScale else hash01(i + layer * 53, 92) * treeScale * 0.28f
                        lineTo(x, baseY + hill - spire)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(ridgePath, ridgeColors[layer])
                // Atmospheric valley fog clinging to the base of each ridge
                if (layer < 5) {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color(0xFFC8DCD6).copy(alpha = 0.20f - layer * 0.025f), Color.Transparent),
                            startY = baseY - h * 0.03f, endY = baseY + h * 0.12f
                        ),
                        topLeft = Offset(0f, baseY - h * 0.03f), size = Size(w, h * 0.15f)
                    )
                }
            }
        }

        PresetArtwork.VELVET_NORTHERN_SKY -> {
            // Photorealistic deep-space Milky Way sweeping over a quiet silhouetted ridge
            drawRect(
                Brush.verticalGradient(
                    0.00f to Color(0xFF03050C),
                    0.45f to Color(0xFF080F22),
                    0.78f to Color(0xFF0D1D33),
                    0.92f to Color(0xFF132C3B),
                    1.00f to Color(0xFF050A12)
                )
            )
            // Subtle emerald-blue horizon airglow
            drawRect(
                Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF34D399).copy(alpha = 0.11f), Color(0xFF38BDF8).copy(alpha = 0.14f), Color.Transparent), startY = h * 0.68f, endY = h * 0.94f),
                topLeft = Offset(0f, h * 0.68f), size = Size(w, h * 0.26f)
            )
            // Diagonal Milky Way dusty galactic band (layered soft nebular puffs)
            for (i in 0 until 26) {
                val t = i / 25f
                val cx = w * (0.12f + t * 0.78f) + (hash01(i, 101) - 0.5f) * w * 0.16f
                val cy = h * (0.04f + t * 0.80f) + (hash01(i, 102) - 0.5f) * h * 0.08f
                val r = w * (0.16f + hash01(i, 103) * 0.20f)
                val coreColor = if (i % 3 == 0) Color(0xFFFDE68A) else if (i % 2 == 0) Color(0xFF93C5FD) else Color(0xFFC4B5FD)
                drawCircle(
                    Brush.radialGradient(listOf(coreColor.copy(alpha = 0.085f), Color.Transparent), center = Offset(cx, cy), radius = r),
                    radius = r, center = Offset(cx, cy)
                )
            }
            // Dense starfield concentrated along the Milky Way diagonal + background stars
            val starColors = listOf(Color(0xFFFFFFFF), Color(0xFFDBEAFE), Color(0xFFFEF3C7), Color(0xFFE0E7FF))
            for (i in 0 until 190) {
                val inBand = i < 110
                val sx: Float
                val sy: Float
                if (inBand) {
                    val t = hash01(i, 105)
                    val spread = (hash01(i, 106) - 0.5f) * (hash01(i, 107) * 0.65f + 0.35f)
                    sx = (w * (0.10f + t * 0.82f) + spread * w * 0.38f).coerceIn(0f, w)
                    sy = (h * (0.02f + t * 0.82f) - spread * h * 0.14f).coerceIn(0f, h * 0.88f)
                } else {
                    sx = hash01(i, 108) * w
                    sy = hash01(i, 109) * h * 0.86f
                }
                val r = w * (0.0010f + hash01(i, 110) * hash01(i, 110) * 0.0038f)
                val col = starColors[i % starColors.size]
                val alpha = 0.25f + hash01(i, 111) * 0.72f
                drawCircle(col.copy(alpha = alpha), radius = r, center = Offset(sx, sy))
                if (r > w * 0.0032f) {
                    drawCircle(col.copy(alpha = alpha * 0.25f), radius = r * 3.2f, center = Offset(sx, sy))
                }
            }
            // Quiet dark silhouetted alpine horizon at bottom
            val ridge = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.87f)
                for (s in 0..32) {
                    val t = s / 32f
                    val y = h * 0.88f - abs(sin(t * PI.toFloat() * 2.7f + 0.6f)) * h * 0.055f - sin(t * PI.toFloat() * 7.2f) * h * 0.012f
                    lineTo(t * w, y)
                }
                lineTo(w, h)
                close()
            }
            drawPath(ridge, Color(0xFF04070E))
        }

        PresetArtwork.SUNLIT_TRAVERTINE -> {
            // Architectural warm sunlit limestone/plaster wall with diagonal sunlight & soft botanical window shadow
            drawRect(
                Brush.linearGradient(
                    listOf(Color(0xFF6B594B), Color(0xFF4A3D33), Color(0xFF28201B)),
                    start = Offset(w * 0.9f, 0f),
                    end = Offset(w * 0.1f, h)
                )
            )
            // Warm afternoon sunbeam parallelogram washing across the plaster wall
            val sunPatch = Path().apply {
                moveTo(w * 0.18f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.68f)
                lineTo(0f, h * 0.88f)
                lineTo(0f, h * 0.28f)
                close()
            }
            drawPath(
                sunPatch,
                Brush.linearGradient(
                    listOf(Color(0xFFDFC7AE).copy(alpha = 0.42f), Color(0xFFC4A484).copy(alpha = 0.24f), Color.Transparent),
                    start = Offset(w * 0.88f, h * 0.08f),
                    end = Offset(w * 0.10f, h * 0.85f)
                )
            )
            // Subtle organic travertine horizontal mineral veins
            for (i in 0 until 42) {
                val y = hash01(i, 121) * h
                val x = hash01(i, 122) * w * 0.6f
                val len = w * (0.25f + hash01(i, 123) * 0.65f)
                drawLine(
                    color = if (i % 2 == 0) Color(0xFFF5E6D3).copy(alpha = 0.055f) else Color(0xFF1F1712).copy(alpha = 0.08f),
                    start = Offset(x, y),
                    end = Offset(x + len, y + (hash01(i, 124) - 0.5f) * h * 0.012f),
                    strokeWidth = w * (0.003f + hash01(i, 125) * 0.012f),
                    cap = StrokeCap.Round
                )
            }
            // Soft diagonal architectural window mullion & botanical palm shadows
            for (b in 0 until 5) {
                val startY = h * (0.06f + b * 0.17f)
                val bar = Path().apply {
                    moveTo(0f, startY + h * 0.16f)
                    lineTo(w, startY - h * 0.08f)
                    lineTo(w, startY - h * 0.01f)
                    lineTo(0f, startY + h * 0.23f)
                    close()
                }
                drawPath(bar, Color(0xFF1C1510).copy(alpha = 0.22f))
            }
            // Soft botanical leaf shadow silhouettes on the right edge
            for (i in 0 until 6) {
                val lx = w * (0.58f + hash01(i, 128) * 0.40f)
                val ly = h * (0.14f + i * 0.12f)
                val lw = w * (0.28f + hash01(i, 129) * 0.18f)
                val lh = h * (0.045f + hash01(i, 130) * 0.03f)
                drawOval(
                    Brush.radialGradient(listOf(Color(0xFF17110C).copy(alpha = 0.30f), Color.Transparent), center = Offset(lx, ly), radius = lw * 0.65f),
                    topLeft = Offset(lx - lw * 0.5f, ly - lh * 0.5f),
                    size = Size(lw, lh)
                )
            }
            // Gentle vignette for crisp white text contrast
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1B1410).copy(alpha = 0.28f), Color.Transparent, Color(0xFF140F0C).copy(alpha = 0.45f))))
        }
    }
    drawRect(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.36f), Color.Transparent)))
}
