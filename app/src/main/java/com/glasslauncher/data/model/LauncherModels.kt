package com.glasslauncher.data.model

import androidx.annotation.StringRes
import com.glasslauncher.R

import androidx.compose.runtime.Immutable
import androidx.room.Entity
import androidx.room.PrimaryKey

@Immutable
data class AppInfo(
    val componentKey: String,
    val packageName: String,
    val className: String,
    val userSerial: Long,
    val label: String,
    val sortKey: Char
)

@kotlinx.serialization.Serializable
@Entity(tableName = "favorite_apps")
data class FavoriteAppEntity(
    @PrimaryKey val componentKey: String,
    val position: Int,
    val customLabel: String? = null,
    val folderItemsJson: String = "[]"
)

@Entity(tableName = "hidden_apps")
data class HiddenAppEntity(
    @PrimaryKey val componentKey: String
)

@Entity(tableName = "recent_apps")
data class RecentAppEntity(
    @PrimaryKey val componentKey: String,
    val lastLaunchedAt: Long
)

enum class WidgetType {
    APP_WIDGET,
    BUILT_IN_MEDIA,
    BUILT_IN_WEATHER,
    BUILT_IN_AGENDA,
    BUILT_IN_BATTERY,
    BUILT_IN_NOTE,
    BUILT_IN_FOCUS,
    BUILT_IN_WEEK,
    BUILT_IN_YEAR,
    BUILT_IN_WORLD
}

@Entity(tableName = "widget_stack")
data class WidgetStackItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: WidgetType,
    val appWidgetId: Int? = null,
    val providerComponent: String? = null,
    val position: Int,
    val label: String
)

@Immutable
data class GlassPalette(
    val tintArgb: Long = 0xFF141820,
    val borderHighlightArgb: Long = 0xFFFFFFFF,
    val accentArgb: Long = 0xFF7DD3FC,
    val isDarkWallpaper: Boolean = true
)

enum class MediaPlayerStyle(@StringRes val labelRes: Int) {
    VINYL_STRIP(R.string.media_style_vinyl_strip),
    CLASSIC_GLASS(R.string.media_style_classic_glass),
    ALBUM_BACKDROP(R.string.media_style_album_backdrop),
    COMPACT_PILL(R.string.media_style_compact_pill),
    TAPE_DECK(R.string.media_style_tape_deck),
    MINIMAL_WAVE(R.string.media_style_minimal_wave),
    MINIMAL(R.string.media_style_minimal)
}

enum class IconColorMode(@StringRes val labelRes: Int) {
    AUTO(R.string.icon_color_auto),
    BRAND(R.string.icon_color_brand),
    ACCENT(R.string.icon_color_accent),
    WHITE(R.string.icon_color_white)
}

enum class IconFilterStyle(@StringRes val labelRes: Int) {
    GLASS(R.string.icon_style_glass),
    LUX_DARK(R.string.icon_style_lux_dark),
    COLOR_GLASS(R.string.icon_style_color_glass),
    LINEBIT(R.string.icon_style_linebit),
    PURE_LINE(R.string.icon_style_pure_line),
    PASTEL_SOFT(R.string.icon_style_pastel_soft),
    ORIGINAL(R.string.icon_style_original),
    MONOCHROME(R.string.icon_style_monochrome),
    KEYCAP(R.string.icon_style_keycap),
    CYBER_NEON(R.string.icon_style_cyber_neon),
    GAMEBOY_LCD(R.string.icon_style_gameboy_lcd),
    PHOSPHOR_CRT(R.string.icon_style_phosphor_crt),
    PAPER(R.string.icon_style_paper),
    ROSE_QUARTZ(R.string.icon_style_rose_quartz),
    AURORA(R.string.icon_style_aurora),
    CARBON(R.string.icon_style_carbon),
    STICKER(R.string.icon_style_sticker),
    TINTED(R.string.icon_style_tinted),
    DUOTONE(R.string.icon_style_duotone),
    OUTLINED(R.string.icon_style_outlined),
    GLYPH(R.string.icon_style_glyph),
    LIGHTNING(R.string.icon_style_lightning),
    OIL_PAINT(R.string.icon_style_oil_paint),
    LIQUID_CHROME(R.string.icon_style_liquid_chrome),
    CLAY_3D(R.string.icon_style_clay_3d),
    HOLO_PRISM(R.string.icon_style_holo_prism)
}

enum class IconShapeStyle(@StringRes val labelRes: Int) {
    PEBBLE(R.string.icon_shape_pebble),
    SQUIRCLE(R.string.icon_shape_squircle),
    CIRCLE(R.string.icon_shape_circle),
    ROUNDED_SQUARE(R.string.icon_shape_rounded_square),
    SHARP_SQUARE(R.string.icon_shape_sharp_square),
    TEARDROP(R.string.icon_shape_teardrop),
    HEXAGON(R.string.icon_shape_hexagon),
    DIAMOND(R.string.icon_shape_diamond),
    LEAF(R.string.icon_shape_leaf),
    SCALLOP(R.string.icon_shape_scallop),
    ARCH(R.string.icon_shape_arch),
    TICKET(R.string.icon_shape_ticket),
    CLOVER(R.string.icon_shape_clover),
    OCTAGON(R.string.icon_shape_octagon)
}

enum class ClockStyle(@StringRes val labelRes: Int) {
    MINIMAL_LIGHT(R.string.clock_style_minimal_light),
    BOLD_MODERN(R.string.clock_style_bold_modern),
    STACKED_VERTICAL(R.string.clock_style_stacked_vertical),
    MONO_TECH(R.string.clock_style_mono_tech),
    CLASSIC_SERIF(R.string.clock_style_classic_serif),
    SPLIT_ACCENT(R.string.clock_style_split_accent),
    NEON_GLOW(R.string.clock_style_neon_glow),
    OUTLINE(R.string.clock_style_outline),
    WORDS(R.string.clock_style_words),
    HIDDEN(R.string.clock_style_hidden),
    FLIP(R.string.clock_style_flip),
    ORBIT(R.string.clock_style_orbit),
    MATRIX(R.string.clock_style_matrix),
    RUNWAY(R.string.clock_style_runway)
}

/**
 * How the date under the clock is written. [skeleton] lets Android order the parts for the
 * user's language; [pattern] is the English fallback used in tests.
 */
enum class DateStyle(val skeleton: String, val pattern: String) {
    SHORT("EEEdMMM", "EEE, d MMM"),
    LONG("EEEEdMMMM", "EEEE d MMMM"),
    DAY("EEEE", "EEEE"),
    NUMERIC("dM", "dd/MM")
}

enum class HomeAlignment(@StringRes val labelRes: Int) {
    LEFT(R.string.align_left),
    CENTER(R.string.align_center),
    RIGHT(R.string.align_right)
}

enum class HomeLayoutStyle(@StringRes val labelRes: Int) {
    LIST(R.string.layout_style_list),
    TWO_COLUMN(R.string.layout_style_two_column),
    ICON_DOCK(R.string.layout_style_icon_dock),
    TEXT_ONLY(R.string.layout_style_text_only)
}

enum class SwipeDownAction(@StringRes val labelRes: Int) {
    NOTIFICATIONS(R.string.swipe_down_notifications),
    SEARCH(R.string.swipe_down_search),
    LOCK_SCREEN(R.string.swipe_down_lock_screen),
    NONE(R.string.swipe_down_none)
}

/** What the small line next to the temperature shows. */
enum class WeatherDetail(@StringRes val labelRes: Int) {
    RAIN(R.string.weather_detail_rain),
    FEELS_LIKE(R.string.weather_detail_feels_like),
    WIND(R.string.weather_detail_wind),
    NONE(R.string.weather_detail_none)
}

enum class WeatherPosition(@StringRes val labelRes: Int) {
    RIGHT(R.string.weather_pos_right),
    INLINE(R.string.weather_pos_inline)
}

enum class LauncherFont(@StringRes val labelRes: Int) {
    INTER(R.string.font_inter),
    OUTFIT(R.string.font_outfit),
    SPACE_GROTESK(R.string.font_space_grotesk),
    PLUS_JAKARTA(R.string.font_plus_jakarta),
    SORA(R.string.font_sora),
    JETBRAINS_MONO(R.string.font_jetbrains_mono),
    SYSTEM(R.string.font_system)
}

@Immutable
data class LauncherSettings(
    /** Always null: Orvyn only ever shows the native Android wallpaper. */
    val wallpaperFilePath: String? = null,
    val wallpaperDimAlpha: Float = 0.14f,
    val parallaxEnabled: Boolean = true,
    val parallaxIntensity: Float = 1.0f,
    val glassBlurRadiusDp: Float = 10f,
    val glassTintAlpha: Float = 0.10f,
    val specularBorderAlpha: Float = 0.52f,
    val widgetStackHeightDp: Int = 92,
    val mediaPlayerStyle: MediaPlayerStyle = MediaPlayerStyle.VINYL_STRIP,
    /** Glass card behind the Vinyl player. */
    val mediaCardBackground: Boolean = true,
    val font: LauncherFont = LauncherFont.INTER,
    val clockStyle: ClockStyle = ClockStyle.MINIMAL_LIGHT,
    val clockSizeScale: Float = 1.0f,
    val use24HourClock: Boolean = true,
    /** Tuck the Home clock behind the wallpaper's foreground subject (ML Kit subject segmentation). */
    val depthClockEnabled: Boolean = false,
    /** Render every clock style in bold weight (and thicker outline stroke). */
    val clockBold: Boolean = false,
    /** Independent horizontal alignment for the clock header. */
    val clockAlignment: HomeAlignment = HomeAlignment.LEFT,
    val showDateInHeader: Boolean = true,
    val showWeatherInHeader: Boolean = true,
    val weatherPosition: WeatherPosition = WeatherPosition.RIGHT,
    val weatherDetail: WeatherDetail = WeatherDetail.RAIN,
    val dateStyle: DateStyle = DateStyle.SHORT,
    /** Accent and glass tint follow the Android wallpaper's colors. Off once you pick an accent yourself. */
    val autoWallpaperColors: Boolean = true,
    /** Apps opened by swiping left / right on empty Home space. Null = off. */
    val swipeLeftPackage: String? = null,
    val swipeRightPackage: String? = null,
    /** Fixed weather city chosen by the user. When set, Orvyn never reads the device location. */
    val weatherCityName: String? = null,
    val weatherCityLat: Double? = null,
    val weatherCityLon: Double? = null,
    val showStatusBar: Boolean = true,
    val clockLaunchPackage: String? = null,
    val iconPackPackage: String? = null,
    val iconFilterStyle: IconFilterStyle = IconFilterStyle.GLASS,
    val iconShape: IconShapeStyle = IconShapeStyle.PEBBLE,
    val iconBgAlpha: Float = 1.0f,
    val iconGlyphScale: Float = 1.0f,
    val iconColorMode: IconColorMode = IconColorMode.AUTO,
    val iconSizeDp: Int = 38,
    val appLabelSizeSp: Int = 16,
    val appLabelBold: Boolean = false,
    val appLabelUppercase: Boolean = false,
    val appListSpacingDp: Int = 6,
    val homeAlignment: HomeAlignment = HomeAlignment.LEFT,
    val homeLayoutStyle: HomeLayoutStyle = HomeLayoutStyle.LIST,
    val clockTopPaddingDp: Int = 38,
    val widgetGapDp: Int = 14,
    val homeTopSpacerDp: Int = 0,
    val showAppLabels: Boolean = true,
    val showNotificationPreviews: Boolean = true,
    val livingEnabled: Boolean = false,
    val motionSpeed: Float = 1f,
    val motionDetail: Float = 1f,
    val topWidget: WidgetType? = null,
    val hideMediaWhenIdle: Boolean = true,
    val quickNote: String = "",
    val hapticFeedbackEnabled: Boolean = true,
    val swipeDownAction: SwipeDownAction = SwipeDownAction.NOTIFICATIONS,
    val drawerAutoKeyboard: Boolean = false,
    val drawerShowRecents: Boolean = true,
    val drawerOnlineSearch: Boolean = true,
    val calendarPillEnabled: Boolean = true,
    val showNextAlarm: Boolean = true,
    val autoHideAlphabet: Boolean = true,
    val useMostUsedApps: Boolean = false,
    val doubleTapToLock: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val lastSeenVersionCode: Int = 0,
    val palette: GlassPalette = GlassPalette()
)

@Immutable
data class CalendarEventInfo(
    val id: Long,
    val title: String,
    val startMillis: Long,
    val endMillis: Long = startMillis,
    val isToday: Boolean,
    val dayLabel: String = "",
    val timeLabel: String,
    val timeRangeLabel: String = timeLabel,
    val metaLabel: String,
    val location: String? = null,
    val description: String? = null
)

@Immutable
data class IconPackInfo(
    val packageName: String,
    val label: String
)
