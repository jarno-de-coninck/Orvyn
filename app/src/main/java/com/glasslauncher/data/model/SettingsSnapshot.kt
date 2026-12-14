package com.glasslauncher.data.model

import kotlinx.serialization.Serializable

/**
 * Serializable snapshot of user-configurable [LauncherSettings].
 * Shared by both Backup/Restore (full restore) and Saved Themes (visual-only apply)
 * so both paths go through one atomic SettingsDataStore.applySettings() write.
 */
@Serializable
data class LauncherSettingsSnapshot(
    val wallpaperDimAlpha: Float = 0.14f,
    val parallaxEnabled: Boolean = true,
    val parallaxIntensity: Float = 1.0f,
    val glassBlurRadiusDp: Float = 10f,
    val glassTintAlpha: Float = 0.10f,
    val specularBorderAlpha: Float = 0.52f,
    val widgetStackHeightDp: Int = 92,
    val mediaPlayerStyle: String = MediaPlayerStyle.VINYL_STRIP.name,
    val mediaCardBackground: Boolean = true,
    val font: String = LauncherFont.INTER.name,
    val clockStyle: String = ClockStyle.MINIMAL_LIGHT.name,
    val clockSizeScale: Float = 1.0f,
    val use24HourClock: Boolean = true,
    val depthClockEnabled: Boolean = false,
    val clockBold: Boolean = false,
    val showDateInHeader: Boolean = true,
    val showWeatherInHeader: Boolean = true,
    val weatherPosition: String = WeatherPosition.RIGHT.name,
    val weatherDetail: String = WeatherDetail.RAIN.name,
    val dateStyle: String = DateStyle.SHORT.name,
    val autoWallpaperColors: Boolean = true,
    val swipeLeftPackage: String? = null,
    val swipeRightPackage: String? = null,
    val weatherCityName: String? = null,
    val weatherCityLat: Double? = null,
    val weatherCityLon: Double? = null,
    val showStatusBar: Boolean = true,
    val clockLaunchPackage: String? = null,
    val iconPackPackage: String? = null,
    val iconFilterStyle: String = IconFilterStyle.GLASS.name,
    val iconShape: String = IconShapeStyle.PEBBLE.name,
    val iconSizeDp: Int = 38,
    val appLabelSizeSp: Int = 16,
    val appListSpacingDp: Int = 6,
    val homeAlignment: String = HomeAlignment.LEFT.name,
    val clockTopPaddingDp: Int = 38,
    val widgetGapDp: Int = 14,
    val homeTopSpacerDp: Int = 0,
    val showAppLabels: Boolean = true,
    val showNotificationPreviews: Boolean = true,
    val hideMediaWhenIdle: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val swipeDownAction: String = SwipeDownAction.NOTIFICATIONS.name,
    val drawerAutoKeyboard: Boolean = false,
    val drawerShowRecents: Boolean = true,
    val drawerOnlineSearch: Boolean = true,
    val calendarPillEnabled: Boolean = true,
    val showNextAlarm: Boolean = true,
    val autoHideAlphabet: Boolean = true,
    val useMostUsedApps: Boolean = false,
    val doubleTapToLock: Boolean = true,
    val paletteTintArgb: Long = 0xFF141820,
    val paletteAccentArgb: Long = 0xFF7DD3FC,
    val paletteIsDark: Boolean = true
)

fun LauncherSettings.toSnapshot(): LauncherSettingsSnapshot = LauncherSettingsSnapshot(
    wallpaperDimAlpha = wallpaperDimAlpha,
    parallaxEnabled = parallaxEnabled,
    parallaxIntensity = parallaxIntensity,
    glassBlurRadiusDp = glassBlurRadiusDp,
    glassTintAlpha = glassTintAlpha,
    specularBorderAlpha = specularBorderAlpha,
    widgetStackHeightDp = widgetStackHeightDp,
    mediaPlayerStyle = mediaPlayerStyle.name,
    mediaCardBackground = mediaCardBackground,
    font = font.name,
    clockStyle = clockStyle.name,
    clockSizeScale = clockSizeScale,
    use24HourClock = use24HourClock,
    depthClockEnabled = depthClockEnabled,
    clockBold = clockBold,
    showDateInHeader = showDateInHeader,
    showWeatherInHeader = showWeatherInHeader,
    weatherPosition = weatherPosition.name,
    weatherDetail = weatherDetail.name,
    dateStyle = dateStyle.name,
    autoWallpaperColors = autoWallpaperColors,
    swipeLeftPackage = swipeLeftPackage,
    swipeRightPackage = swipeRightPackage,
    weatherCityName = weatherCityName,
    weatherCityLat = weatherCityLat,
    weatherCityLon = weatherCityLon,
    showStatusBar = showStatusBar,
    clockLaunchPackage = clockLaunchPackage,
    iconPackPackage = iconPackPackage,
    iconFilterStyle = iconFilterStyle.name,
    iconShape = iconShape.name,
    iconSizeDp = iconSizeDp,
    appLabelSizeSp = appLabelSizeSp,
    appListSpacingDp = appListSpacingDp,
    homeAlignment = homeAlignment.name,
    clockTopPaddingDp = clockTopPaddingDp,
    widgetGapDp = widgetGapDp,
    homeTopSpacerDp = homeTopSpacerDp,
    showAppLabels = showAppLabels,
    showNotificationPreviews = showNotificationPreviews,
    hideMediaWhenIdle = hideMediaWhenIdle,
    hapticFeedbackEnabled = hapticFeedbackEnabled,
    swipeDownAction = swipeDownAction.name,
    drawerAutoKeyboard = drawerAutoKeyboard,
    drawerShowRecents = drawerShowRecents,
    drawerOnlineSearch = drawerOnlineSearch,
    calendarPillEnabled = calendarPillEnabled,
    showNextAlarm = showNextAlarm,
    autoHideAlphabet = autoHideAlphabet,
    useMostUsedApps = useMostUsedApps,
    doubleTapToLock = doubleTapToLock,
    paletteTintArgb = palette.tintArgb,
    paletteAccentArgb = palette.accentArgb,
    paletteIsDark = palette.isDarkWallpaper
)

private inline fun <reified T : Enum<T>> parseEnumOrDefault(name: String, fallback: T): T =
    runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)

/**
 * Merges this snapshot onto [base].
 * - When [visualOnly] is true (applying a Saved Theme), only visual/look preferences are applied
 *   and [LauncherSettings.autoWallpaperColors] is turned off so the theme's own palette sticks.
 * - When [visualOnly] is false (restoring a Backup), all user settings are restored while keeping
 *   device-local flags like onboarding and last-seen version intact.
 */
fun LauncherSettingsSnapshot.applyTo(
    base: LauncherSettings,
    visualOnly: Boolean = false
): LauncherSettings {
    val palette = GlassPalette(
        tintArgb = paletteTintArgb,
        accentArgb = paletteAccentArgb,
        isDarkWallpaper = paletteIsDark
    )
    val withVisuals = base.copy(
        wallpaperDimAlpha = wallpaperDimAlpha,
        parallaxEnabled = parallaxEnabled,
        parallaxIntensity = parallaxIntensity,
        glassBlurRadiusDp = glassBlurRadiusDp,
        glassTintAlpha = glassTintAlpha,
        specularBorderAlpha = specularBorderAlpha,
        mediaPlayerStyle = parseEnumOrDefault(mediaPlayerStyle, base.mediaPlayerStyle),
        mediaCardBackground = mediaCardBackground,
        font = parseEnumOrDefault(font, base.font),
        clockStyle = parseEnumOrDefault(clockStyle, base.clockStyle),
        clockSizeScale = clockSizeScale,
        use24HourClock = use24HourClock,
        depthClockEnabled = depthClockEnabled,
        clockBold = clockBold,
        showWeatherInHeader = showWeatherInHeader,
        weatherPosition = parseEnumOrDefault(weatherPosition, base.weatherPosition),
        weatherDetail = parseEnumOrDefault(weatherDetail, base.weatherDetail),
        dateStyle = parseEnumOrDefault(dateStyle, base.dateStyle),
        calendarPillEnabled = calendarPillEnabled,
        showNextAlarm = showNextAlarm,
        iconPackPackage = iconPackPackage,
        iconFilterStyle = parseEnumOrDefault(iconFilterStyle, base.iconFilterStyle),
        iconShape = parseEnumOrDefault(iconShape, base.iconShape),
        iconSizeDp = iconSizeDp,
        appLabelSizeSp = appLabelSizeSp,
        appListSpacingDp = appListSpacingDp,
        homeAlignment = parseEnumOrDefault(homeAlignment, base.homeAlignment),
        showAppLabels = showAppLabels,
        autoWallpaperColors = if (visualOnly) false else autoWallpaperColors,
        palette = palette
    )
    if (visualOnly) return withVisuals

    return withVisuals.copy(
        widgetStackHeightDp = widgetStackHeightDp,
        showDateInHeader = showDateInHeader,
        swipeLeftPackage = swipeLeftPackage?.takeIf { it.isNotBlank() },
        swipeRightPackage = swipeRightPackage?.takeIf { it.isNotBlank() },
        weatherCityName = weatherCityName?.takeIf { it.isNotBlank() },
        weatherCityLat = weatherCityLat,
        weatherCityLon = weatherCityLon,
        showStatusBar = showStatusBar,
        clockLaunchPackage = clockLaunchPackage?.takeIf { it.isNotBlank() },
        clockTopPaddingDp = clockTopPaddingDp,
        widgetGapDp = widgetGapDp,
        homeTopSpacerDp = homeTopSpacerDp,
        showNotificationPreviews = showNotificationPreviews,
        hideMediaWhenIdle = hideMediaWhenIdle,
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        swipeDownAction = parseEnumOrDefault(swipeDownAction, base.swipeDownAction),
        drawerAutoKeyboard = drawerAutoKeyboard,
        drawerShowRecents = drawerShowRecents,
        drawerOnlineSearch = drawerOnlineSearch,
        autoHideAlphabet = autoHideAlphabet,
        useMostUsedApps = useMostUsedApps,
        doubleTapToLock = doubleTapToLock
    )
}
