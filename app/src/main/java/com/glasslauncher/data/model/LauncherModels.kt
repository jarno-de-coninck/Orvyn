package com.glasslauncher.data.model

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
    BUILT_IN_AGENDA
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

enum class MediaPlayerStyle(val displayName: String) {
    VINYL_STRIP("Vinyl Strip"),
    CLASSIC_GLASS("Liquid Control"),
    ALBUM_BACKDROP("Full-Bleed Art")
}

enum class IconFilterStyle(val displayName: String) {
    GLASS("Liquid Glass"),
    ORIGINAL("Original Color"),
    MONOCHROME("Monochrome Ink"),
    KEYCAP("Hardware Keycap"),
    CYBER_NEON("Cyber Neon"),
    GAMEBOY_LCD("Game Boy LCD"),
    PHOSPHOR_CRT("CRT Phosphor")
}

enum class IconShapeStyle(val displayName: String) {
    PEBBLE("Pebble"),
    SQUIRCLE("Squircle"),
    CIRCLE("Circle"),
    ROUNDED_SQUARE("Rounded"),
    SHARP_SQUARE("Square"),
    TEARDROP("Teardrop")
}

enum class ClockStyle(val displayName: String) {
    MINIMAL_LIGHT("Minimal"),
    BOLD_MODERN("Bold"),
    STACKED_VERTICAL("Stacked"),
    MONO_TECH("Mono"),
    CLASSIC_SERIF("Editorial"),
    HIDDEN("Hidden")
}

enum class HomeAlignment(val displayName: String) {
    LEFT("Left"),
    CENTER("Center"),
    RIGHT("Right")
}

enum class SwipeDownAction(val displayName: String) {
    NOTIFICATIONS("Notifications"),
    SEARCH("Search"),
    LOCK_SCREEN("Lock"),
    NONE("Off")
}

/** What the small line next to the temperature shows. */
enum class WeatherDetail(val displayName: String) {
    RAIN("Rain"),
    FEELS_LIKE("Feels like"),
    WIND("Wind"),
    NONE("Off")
}

enum class WeatherPosition(val displayName: String) {
    RIGHT("Top Right"),
    INLINE("With Date")
}

enum class LauncherFont(val displayName: String) {
    INTER("Inter"),
    OUTFIT("Outfit"),
    SPACE_GROTESK("Space Grotesk"),
    PLUS_JAKARTA("Plus Jakarta Sans"),
    SORA("Sora"),
    JETBRAINS_MONO("JetBrains Mono"),
    SYSTEM("System Default")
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
    val showDateInHeader: Boolean = true,
    val showWeatherInHeader: Boolean = true,
    val weatherPosition: WeatherPosition = WeatherPosition.RIGHT,
    val weatherDetail: WeatherDetail = WeatherDetail.RAIN,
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
    val iconSizeDp: Int = 38,
    val appLabelSizeSp: Int = 16,
    val appListSpacingDp: Int = 6,
    val homeAlignment: HomeAlignment = HomeAlignment.LEFT,
    val clockTopPaddingDp: Int = 38,
    val widgetGapDp: Int = 14,
    val homeTopSpacerDp: Int = 0,
    val showAppLabels: Boolean = true,
    val showNotificationPreviews: Boolean = true,
    val hideMediaWhenIdle: Boolean = true,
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
    val dayLabel: String = if (isToday) "Today" else "Tomorrow",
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
