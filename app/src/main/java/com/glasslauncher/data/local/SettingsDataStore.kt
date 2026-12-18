package com.glasslauncher.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.glasslauncher.data.model.WidgetType
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.GlassPalette
import com.glasslauncher.data.model.HomeAlignment
import com.glasslauncher.data.model.HomeLayoutStyle
import com.glasslauncher.data.model.IconColorMode
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.SwipeDownAction
import com.glasslauncher.data.model.WeatherPosition
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glass_launcher_settings"
)

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val WALLPAPER_PATH = stringPreferencesKey("wallpaper_path")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val PARALLAX_ENABLED = booleanPreferencesKey("parallax_enabled")
        val PARALLAX_INTENSITY = floatPreferencesKey("parallax_intensity")
        val GLASS_BLUR_DP = floatPreferencesKey("glass_blur_dp")
        val GLASS_TINT_ALPHA = floatPreferencesKey("glass_tint_alpha")
        val SPECULAR_ALPHA = floatPreferencesKey("specular_alpha")
        val WIDGET_HEIGHT_DP = intPreferencesKey("widget_height_dp")
        val MEDIA_STYLE = stringPreferencesKey("media_player_style")
        val MEDIA_CARD_BG = booleanPreferencesKey("media_card_background")
        val FONT_FAMILY = stringPreferencesKey("launcher_font")
        val CLOCK_LAUNCH_PKG = stringPreferencesKey("clock_launch_pkg")
        val CLOCK_STYLE = stringPreferencesKey("clock_style")
        val CLOCK_SIZE_SCALE = floatPreferencesKey("clock_size_scale")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val DEPTH_CLOCK_ENABLED = booleanPreferencesKey("depth_clock_enabled")
        val CLOCK_BOLD = booleanPreferencesKey("clock_bold")
        val CLOCK_ALIGNMENT = stringPreferencesKey("clock_alignment")
        val SHOW_DATE_HEADER = booleanPreferencesKey("show_date_header")
        val SHOW_WEATHER_HEADER = booleanPreferencesKey("show_weather_header")
        val WEATHER_POSITION = stringPreferencesKey("weather_position")
        val WEATHER_DETAIL = stringPreferencesKey("weather_detail")
        val DATE_STYLE = stringPreferencesKey("date_style")
        val AUTO_WALLPAPER_COLORS = booleanPreferencesKey("auto_wallpaper_colors")
        val SWIPE_LEFT_PKG = stringPreferencesKey("swipe_left_pkg")
        val SWIPE_RIGHT_PKG = stringPreferencesKey("swipe_right_pkg")
        val WEATHER_CITY_NAME = stringPreferencesKey("weather_city_name")
        val WEATHER_CITY_LAT = doublePreferencesKey("weather_city_lat")
        val WEATHER_CITY_LON = doublePreferencesKey("weather_city_lon")
        val SHOW_STATUS_BAR = booleanPreferencesKey("show_status_bar")
        val ICON_PACK_PKG = stringPreferencesKey("icon_pack_pkg")
        val ICON_FILTER_STYLE = stringPreferencesKey("icon_filter_style")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val ICON_BG_ALPHA = floatPreferencesKey("icon_bg_alpha")
        val ICON_GLYPH_SCALE = floatPreferencesKey("icon_glyph_scale")
        val ICON_COLOR_MODE = stringPreferencesKey("icon_color_mode")
        val ICON_SIZE_DP = intPreferencesKey("icon_size_dp")
        val APP_LABEL_SIZE_SP = intPreferencesKey("app_label_size_sp")
        val APP_LABEL_BOLD = booleanPreferencesKey("app_label_bold")
        val APP_LABEL_UPPERCASE = booleanPreferencesKey("app_label_uppercase")
        val APP_LIST_SPACING_DP = intPreferencesKey("app_list_spacing_dp")
        val LIVING = booleanPreferencesKey("living")
        val SPEED = floatPreferencesKey("motion_speed")
        val DETAIL = floatPreferencesKey("motion_detail")
        val TOP_WIDGET = stringPreferencesKey("top_widget")
        val QUICK_NOTE = stringPreferencesKey("quick_note")
        val HOME_ALIGNMENT = stringPreferencesKey("home_alignment")
        val HOME_LAYOUT_STYLE = stringPreferencesKey("home_layout_style")
        val CLOCK_TOP_PADDING_DP = intPreferencesKey("clock_top_padding_dp")
        val WIDGET_GAP_DP = intPreferencesKey("widget_gap_dp")
        val HOME_TOP_SPACER_DP = intPreferencesKey("home_top_spacer_dp")
        val SHOW_APP_LABELS = booleanPreferencesKey("show_app_labels")
        val SHOW_NOTIFICATION_PREVIEWS = booleanPreferencesKey("show_notification_previews")
        val HIDE_MEDIA_WHEN_IDLE = booleanPreferencesKey("hide_media_when_idle")
        val HAPTIC_FEEDBACK_ENABLED = booleanPreferencesKey("haptic_feedback_enabled")
        val SWIPE_DOWN_ACTION = stringPreferencesKey("swipe_down_action")
        val DRAWER_AUTO_KEYBOARD = booleanPreferencesKey("drawer_auto_keyboard")
        val DRAWER_SHOW_RECENTS = booleanPreferencesKey("drawer_show_recents")
        val DRAWER_ONLINE_SEARCH = booleanPreferencesKey("drawer_online_search")
        val CALENDAR_PILL_ENABLED = booleanPreferencesKey("calendar_pill_enabled")
        val SHOW_NEXT_ALARM = booleanPreferencesKey("show_next_alarm")
        val AUTO_HIDE_ALPHABET = booleanPreferencesKey("auto_hide_alphabet")
        val USE_MOST_USED_APPS = booleanPreferencesKey("use_most_used_apps")
        val DOUBLE_TAP_TO_LOCK = booleanPreferencesKey("double_tap_to_lock")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val LAST_SEEN_VERSION_CODE = intPreferencesKey("last_seen_version_code")
        val PALETTE_TINT = longPreferencesKey("palette_tint")
        val PALETTE_ACCENT = longPreferencesKey("palette_accent")
        val PALETTE_IS_DARK = booleanPreferencesKey("palette_is_dark")
    }

    val settingsFlow: Flow<LauncherSettings> = context.settingsDataStore.data.map { prefs ->
        val defaults = LauncherSettings()
        LauncherSettings(
            // Orvyn always shows the native Android wallpaper; it never draws its own
            wallpaperFilePath = null,
            wallpaperDimAlpha = prefs[Keys.WALLPAPER_DIM] ?: defaults.wallpaperDimAlpha,
            parallaxEnabled = prefs[Keys.PARALLAX_ENABLED] ?: defaults.parallaxEnabled,
            parallaxIntensity = prefs[Keys.PARALLAX_INTENSITY] ?: defaults.parallaxIntensity,
            glassBlurRadiusDp = prefs[Keys.GLASS_BLUR_DP] ?: defaults.glassBlurRadiusDp,
            glassTintAlpha = prefs[Keys.GLASS_TINT_ALPHA] ?: defaults.glassTintAlpha,
            specularBorderAlpha = prefs[Keys.SPECULAR_ALPHA] ?: defaults.specularBorderAlpha,
            widgetStackHeightDp = prefs[Keys.WIDGET_HEIGHT_DP] ?: defaults.widgetStackHeightDp,
            mediaPlayerStyle = prefs[Keys.MEDIA_STYLE]?.let { name ->
                runCatching { MediaPlayerStyle.valueOf(name) }.getOrNull()
            } ?: defaults.mediaPlayerStyle,
            mediaCardBackground = prefs[Keys.MEDIA_CARD_BG] ?: defaults.mediaCardBackground,
            font = prefs[Keys.FONT_FAMILY]?.let { name ->
                runCatching { LauncherFont.valueOf(name) }.getOrNull()
            } ?: defaults.font,
            clockLaunchPackage = prefs[Keys.CLOCK_LAUNCH_PKG]?.takeIf { it.isNotBlank() }
                ?: defaults.clockLaunchPackage,
            clockStyle = prefs[Keys.CLOCK_STYLE]?.let { name ->
                runCatching { ClockStyle.valueOf(name) }.getOrNull()
            } ?: defaults.clockStyle,
            clockSizeScale = prefs[Keys.CLOCK_SIZE_SCALE] ?: defaults.clockSizeScale,
            use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: defaults.use24HourClock,
            depthClockEnabled = prefs[Keys.DEPTH_CLOCK_ENABLED] ?: defaults.depthClockEnabled,
            clockBold = prefs[Keys.CLOCK_BOLD] ?: defaults.clockBold,
            clockAlignment = prefs[Keys.CLOCK_ALIGNMENT]?.let { name ->
                runCatching { HomeAlignment.valueOf(name) }.getOrNull()
            } ?: defaults.clockAlignment,
            showDateInHeader = prefs[Keys.SHOW_DATE_HEADER] ?: defaults.showDateInHeader,
            showWeatherInHeader = prefs[Keys.SHOW_WEATHER_HEADER] ?: defaults.showWeatherInHeader,
            weatherPosition = prefs[Keys.WEATHER_POSITION]?.let { name ->
                runCatching { WeatherPosition.valueOf(name) }.getOrNull()
            } ?: defaults.weatherPosition,
            weatherCityName = prefs[Keys.WEATHER_CITY_NAME],
            weatherDetail = prefs[Keys.WEATHER_DETAIL]?.let { name ->
                runCatching { com.glasslauncher.data.model.WeatherDetail.valueOf(name) }.getOrNull()
            } ?: defaults.weatherDetail,
            dateStyle = prefs[Keys.DATE_STYLE]?.let { name ->
                runCatching { com.glasslauncher.data.model.DateStyle.valueOf(name) }.getOrNull()
            } ?: defaults.dateStyle,
            autoWallpaperColors = prefs[Keys.AUTO_WALLPAPER_COLORS] ?: defaults.autoWallpaperColors,
            swipeLeftPackage = prefs[Keys.SWIPE_LEFT_PKG]?.takeIf { it.isNotBlank() },
            swipeRightPackage = prefs[Keys.SWIPE_RIGHT_PKG]?.takeIf { it.isNotBlank() },
            weatherCityLat = prefs[Keys.WEATHER_CITY_LAT],
            weatherCityLon = prefs[Keys.WEATHER_CITY_LON],
            showStatusBar = prefs[Keys.SHOW_STATUS_BAR] ?: defaults.showStatusBar,
            iconPackPackage = if (prefs.contains(Keys.ICON_PACK_PKG)) {
                prefs[Keys.ICON_PACK_PKG]?.takeIf { it.isNotBlank() }
            } else {
                defaults.iconPackPackage
            },
            iconFilterStyle = prefs[Keys.ICON_FILTER_STYLE]?.let { name ->
                runCatching { IconFilterStyle.valueOf(name) }.getOrNull()
            } ?: defaults.iconFilterStyle,
            iconShape = prefs[Keys.ICON_SHAPE]?.let { name ->
                runCatching { IconShapeStyle.valueOf(name) }.getOrNull()
            } ?: defaults.iconShape,
            iconBgAlpha = (prefs[Keys.ICON_BG_ALPHA] ?: defaults.iconBgAlpha).coerceIn(0.20f, 1.0f),
            iconGlyphScale = (prefs[Keys.ICON_GLYPH_SCALE] ?: defaults.iconGlyphScale).coerceIn(0.70f, 1.25f),
            iconColorMode = prefs[Keys.ICON_COLOR_MODE]?.let { name ->
                runCatching { IconColorMode.valueOf(name) }.getOrNull()
            } ?: defaults.iconColorMode,
            iconSizeDp = prefs[Keys.ICON_SIZE_DP] ?: defaults.iconSizeDp,
            appLabelSizeSp = prefs[Keys.APP_LABEL_SIZE_SP] ?: defaults.appLabelSizeSp,
            appLabelBold = prefs[Keys.APP_LABEL_BOLD] ?: defaults.appLabelBold,
            appLabelUppercase = prefs[Keys.APP_LABEL_UPPERCASE] ?: defaults.appLabelUppercase,
            appListSpacingDp = prefs[Keys.APP_LIST_SPACING_DP] ?: defaults.appListSpacingDp,
            homeAlignment = prefs[Keys.HOME_ALIGNMENT]?.let { name ->
                runCatching { HomeAlignment.valueOf(name) }.getOrNull()
            } ?: defaults.homeAlignment,
            homeLayoutStyle = prefs[Keys.HOME_LAYOUT_STYLE]?.let { name ->
                runCatching { HomeLayoutStyle.valueOf(name) }.getOrNull()
            } ?: defaults.homeLayoutStyle,
            clockTopPaddingDp = prefs[Keys.CLOCK_TOP_PADDING_DP] ?: defaults.clockTopPaddingDp,
            widgetGapDp = prefs[Keys.WIDGET_GAP_DP] ?: defaults.widgetGapDp,
            homeTopSpacerDp = prefs[Keys.HOME_TOP_SPACER_DP] ?: defaults.homeTopSpacerDp,
            showAppLabels = prefs[Keys.SHOW_APP_LABELS] ?: defaults.showAppLabels,
            showNotificationPreviews = prefs[Keys.SHOW_NOTIFICATION_PREVIEWS] ?: defaults.showNotificationPreviews,
            hideMediaWhenIdle = prefs[Keys.HIDE_MEDIA_WHEN_IDLE] ?: defaults.hideMediaWhenIdle,
            livingEnabled = prefs[Keys.LIVING] ?: false,
            motionSpeed = prefs[Keys.SPEED] ?: 1f,
            motionDetail = prefs[Keys.DETAIL] ?: 1f,
            topWidget = WidgetType.entries.find { it.name == prefs[Keys.TOP_WIDGET] && it != WidgetType.APP_WIDGET },
            quickNote = prefs[Keys.QUICK_NOTE] ?: defaults.quickNote,
            hapticFeedbackEnabled = prefs[Keys.HAPTIC_FEEDBACK_ENABLED] ?: defaults.hapticFeedbackEnabled,
            swipeDownAction = prefs[Keys.SWIPE_DOWN_ACTION]?.let { name ->
                runCatching { SwipeDownAction.valueOf(name) }.getOrNull()
            } ?: defaults.swipeDownAction,
            drawerAutoKeyboard = prefs[Keys.DRAWER_AUTO_KEYBOARD] ?: defaults.drawerAutoKeyboard,
            drawerShowRecents = prefs[Keys.DRAWER_SHOW_RECENTS] ?: defaults.drawerShowRecents,
            drawerOnlineSearch = prefs[Keys.DRAWER_ONLINE_SEARCH] ?: defaults.drawerOnlineSearch,
            calendarPillEnabled = prefs[Keys.CALENDAR_PILL_ENABLED] ?: defaults.calendarPillEnabled,
            showNextAlarm = prefs[Keys.SHOW_NEXT_ALARM] ?: defaults.showNextAlarm,
            autoHideAlphabet = prefs[Keys.AUTO_HIDE_ALPHABET] ?: defaults.autoHideAlphabet,
            useMostUsedApps = prefs[Keys.USE_MOST_USED_APPS] ?: defaults.useMostUsedApps,
            doubleTapToLock = prefs[Keys.DOUBLE_TAP_TO_LOCK] ?: defaults.doubleTapToLock,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: defaults.onboardingCompleted,
            lastSeenVersionCode = prefs[Keys.LAST_SEEN_VERSION_CODE] ?: defaults.lastSeenVersionCode,
            palette = GlassPalette(
                tintArgb = prefs[Keys.PALETTE_TINT] ?: defaults.palette.tintArgb,
                accentArgb = prefs[Keys.PALETTE_ACCENT] ?: defaults.palette.accentArgb,
                isDarkWallpaper = prefs[Keys.PALETTE_IS_DARK] ?: defaults.palette.isDarkWallpaper
            )
        )
    }

    /**
     * Atomically writes all user-configurable settings in a single DataStore transaction.
     * Shared by both Backup/Restore and Saved Theme application so they never drift.
     */
    suspend fun applySettings(settings: LauncherSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs.remove(Keys.WALLPAPER_PATH)
            prefs[Keys.WALLPAPER_DIM] = settings.wallpaperDimAlpha
            prefs[Keys.PARALLAX_ENABLED] = settings.parallaxEnabled
            prefs[Keys.PARALLAX_INTENSITY] = settings.parallaxIntensity
            prefs[Keys.GLASS_BLUR_DP] = settings.glassBlurRadiusDp
            prefs[Keys.GLASS_TINT_ALPHA] = settings.glassTintAlpha
            prefs[Keys.SPECULAR_ALPHA] = settings.specularBorderAlpha
            prefs[Keys.WIDGET_HEIGHT_DP] = settings.widgetStackHeightDp
            prefs[Keys.MEDIA_STYLE] = settings.mediaPlayerStyle.name
            prefs[Keys.MEDIA_CARD_BG] = settings.mediaCardBackground
            prefs[Keys.FONT_FAMILY] = settings.font.name
            if (settings.clockLaunchPackage.isNullOrBlank()) prefs.remove(Keys.CLOCK_LAUNCH_PKG)
            else prefs[Keys.CLOCK_LAUNCH_PKG] = settings.clockLaunchPackage
            prefs[Keys.CLOCK_STYLE] = settings.clockStyle.name
            prefs[Keys.CLOCK_SIZE_SCALE] = settings.clockSizeScale
            prefs[Keys.USE_24H_CLOCK] = settings.use24HourClock
            prefs[Keys.DEPTH_CLOCK_ENABLED] = settings.depthClockEnabled
            prefs[Keys.CLOCK_BOLD] = settings.clockBold
            prefs[Keys.CLOCK_ALIGNMENT] = settings.clockAlignment.name
            prefs[Keys.SHOW_DATE_HEADER] = settings.showDateInHeader
            prefs[Keys.SHOW_WEATHER_HEADER] = settings.showWeatherInHeader
            prefs[Keys.WEATHER_POSITION] = settings.weatherPosition.name
            prefs[Keys.WEATHER_DETAIL] = settings.weatherDetail.name
            prefs[Keys.DATE_STYLE] = settings.dateStyle.name
            prefs[Keys.AUTO_WALLPAPER_COLORS] = settings.autoWallpaperColors
            if (settings.swipeLeftPackage.isNullOrBlank()) prefs.remove(Keys.SWIPE_LEFT_PKG)
            else prefs[Keys.SWIPE_LEFT_PKG] = settings.swipeLeftPackage
            if (settings.swipeRightPackage.isNullOrBlank()) prefs.remove(Keys.SWIPE_RIGHT_PKG)
            else prefs[Keys.SWIPE_RIGHT_PKG] = settings.swipeRightPackage
            if (settings.weatherCityName.isNullOrBlank() || settings.weatherCityLat == null || settings.weatherCityLon == null) {
                prefs.remove(Keys.WEATHER_CITY_NAME)
                prefs.remove(Keys.WEATHER_CITY_LAT)
                prefs.remove(Keys.WEATHER_CITY_LON)
            } else {
                prefs[Keys.WEATHER_CITY_NAME] = settings.weatherCityName
                prefs[Keys.WEATHER_CITY_LAT] = settings.weatherCityLat
                prefs[Keys.WEATHER_CITY_LON] = settings.weatherCityLon
            }
            prefs[Keys.SHOW_STATUS_BAR] = settings.showStatusBar
            prefs[Keys.ICON_PACK_PKG] = settings.iconPackPackage.orEmpty()
            prefs[Keys.ICON_FILTER_STYLE] = settings.iconFilterStyle.name
            prefs[Keys.ICON_SHAPE] = settings.iconShape.name
            prefs[Keys.ICON_BG_ALPHA] = settings.iconBgAlpha.coerceIn(0.20f, 1.0f)
            prefs[Keys.ICON_GLYPH_SCALE] = settings.iconGlyphScale.coerceIn(0.70f, 1.25f)
            prefs[Keys.ICON_COLOR_MODE] = settings.iconColorMode.name
            prefs[Keys.ICON_SIZE_DP] = settings.iconSizeDp
            prefs[Keys.APP_LABEL_SIZE_SP] = settings.appLabelSizeSp
            prefs[Keys.APP_LABEL_BOLD] = settings.appLabelBold
            prefs[Keys.APP_LABEL_UPPERCASE] = settings.appLabelUppercase
            prefs[Keys.APP_LIST_SPACING_DP] = settings.appListSpacingDp
            prefs[Keys.HOME_ALIGNMENT] = settings.homeAlignment.name
            prefs[Keys.HOME_LAYOUT_STYLE] = settings.homeLayoutStyle.name
            prefs[Keys.CLOCK_TOP_PADDING_DP] = settings.clockTopPaddingDp
            prefs[Keys.WIDGET_GAP_DP] = settings.widgetGapDp
            prefs[Keys.HOME_TOP_SPACER_DP] = settings.homeTopSpacerDp
            prefs[Keys.SHOW_APP_LABELS] = settings.showAppLabels
            prefs[Keys.SHOW_NOTIFICATION_PREVIEWS] = settings.showNotificationPreviews
            prefs[Keys.LIVING] = settings.livingEnabled
            prefs[Keys.SPEED] = settings.motionSpeed
            prefs[Keys.DETAIL] = settings.motionDetail
            prefs[Keys.TOP_WIDGET] = settings.topWidget?.name.orEmpty()
            prefs[Keys.HIDE_MEDIA_WHEN_IDLE] = settings.hideMediaWhenIdle
            prefs[Keys.HAPTIC_FEEDBACK_ENABLED] = settings.hapticFeedbackEnabled
            prefs[Keys.SWIPE_DOWN_ACTION] = settings.swipeDownAction.name
            prefs[Keys.DRAWER_AUTO_KEYBOARD] = settings.drawerAutoKeyboard
            prefs[Keys.DRAWER_SHOW_RECENTS] = settings.drawerShowRecents
            prefs[Keys.DRAWER_ONLINE_SEARCH] = settings.drawerOnlineSearch
            prefs[Keys.CALENDAR_PILL_ENABLED] = settings.calendarPillEnabled
            prefs[Keys.SHOW_NEXT_ALARM] = settings.showNextAlarm
            prefs[Keys.AUTO_HIDE_ALPHABET] = settings.autoHideAlphabet
            prefs[Keys.USE_MOST_USED_APPS] = settings.useMostUsedApps
            prefs[Keys.DOUBLE_TAP_TO_LOCK] = settings.doubleTapToLock
            prefs[Keys.PALETTE_TINT] = settings.palette.tintArgb
            prefs[Keys.PALETTE_ACCENT] = settings.palette.accentArgb
            prefs[Keys.PALETTE_IS_DARK] = settings.palette.isDarkWallpaper
        }
    }

    /** Updates the glass palette. The wallpaper itself always lives in Android, so no path is stored. */
    suspend fun updateWallpaper(@Suppress("UNUSED_PARAMETER") path: String?, palette: GlassPalette) {
        context.settingsDataStore.edit { prefs ->
            prefs.remove(Keys.WALLPAPER_PATH)
            prefs[Keys.PALETTE_TINT] = palette.tintArgb
            prefs[Keys.PALETTE_ACCENT] = palette.accentArgb
            prefs[Keys.PALETTE_IS_DARK] = palette.isDarkWallpaper
        }
    }

    suspend fun updateGlassStyle(
        blurDp: Float? = null,
        tintAlpha: Float? = null,
        specularAlpha: Float? = null,
        wallpaperDim: Float? = null,
        widgetHeightDp: Int? = null
    ) {
        context.settingsDataStore.edit { prefs ->
            blurDp?.let { prefs[Keys.GLASS_BLUR_DP] = it }
            tintAlpha?.let { prefs[Keys.GLASS_TINT_ALPHA] = it }
            specularAlpha?.let { prefs[Keys.SPECULAR_ALPHA] = it }
            wallpaperDim?.let { prefs[Keys.WALLPAPER_DIM] = it }
            widgetHeightDp?.let { prefs[Keys.WIDGET_HEIGHT_DP] = it }
        }
    }

    suspend fun updateParallax(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.PARALLAX_ENABLED] = enabled
        }
    }

    suspend fun updateIconPack(packageName: String?) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ICON_PACK_PKG] = packageName.orEmpty()
        }
    }

    suspend fun updateIconFilterStyle(style: IconFilterStyle) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ICON_FILTER_STYLE] = style.name
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setUseMostUsedApps(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USE_MOST_USED_APPS] = enabled
        }
    }

    suspend fun setDoubleTapToLock(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DOUBLE_TAP_TO_LOCK] = enabled
        }
    }

    suspend fun setLastSeenVersionCode(versionCode: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LAST_SEEN_VERSION_CODE] = versionCode
        }
    }

    suspend fun updateAutoHideAlphabet(enabled: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.AUTO_HIDE_ALPHABET] = enabled
        }
    }

    suspend fun updateMediaCardBackground(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.MEDIA_CARD_BG] = enabled }
    }

    suspend fun updateMediaPlayerStyle(style: MediaPlayerStyle) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.MEDIA_STYLE] = style.name
        }
    }

    suspend fun updateFont(font: LauncherFont) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.FONT_FAMILY] = font.name
        }
    }

    suspend fun updateParallaxIntensity(intensity: Float) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.PARALLAX_INTENSITY] = intensity }
    }

    suspend fun updateAccentColor(accentArgb: Long) {
        updateStudioColor(accentArgb, surface = false)
    }

    suspend fun updateStudioColor(argb: Long, surface: Boolean) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.AUTO_WALLPAPER_COLORS] = false
            prefs[if (surface) Keys.PALETTE_TINT else Keys.PALETTE_ACCENT] = argb
        }
    }

    suspend fun updateClockStyle(style: ClockStyle) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.CLOCK_STYLE] = style.name }
    }

    suspend fun updateClockSizeScale(scale: Float) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.CLOCK_SIZE_SCALE] = scale }
    }

    suspend fun updateUse24HourClock(use24h: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.USE_24H_CLOCK] = use24h }
    }

    suspend fun updateDepthClockEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.DEPTH_CLOCK_ENABLED] = enabled }
    }

    suspend fun updateClockBold(bold: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.CLOCK_BOLD] = bold }
    }

    suspend fun updateClockAlignment(alignment: HomeAlignment) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.CLOCK_ALIGNMENT] = alignment.name }
    }

    suspend fun updateShowWeatherInHeader(show: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.SHOW_WEATHER_HEADER] = show }
    }

    suspend fun updateCalendarPillEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.CALENDAR_PILL_ENABLED] = enabled }
    }

    suspend fun updateShowNextAlarm(show: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.SHOW_NEXT_ALARM] = show }
    }

    suspend fun updateIconShape(shape: IconShapeStyle) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.ICON_SHAPE] = shape.name }
    }

    suspend fun updateIconSizeDp(sizeDp: Int) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.ICON_SIZE_DP] = sizeDp }
    }

    suspend fun updateAppListSpacingDp(spacingDp: Int) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.APP_LIST_SPACING_DP] = spacingDp }
    }

    suspend fun updateShowAppLabels(show: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.SHOW_APP_LABELS] = show }
    }

    suspend fun updateShowNotificationPreviews(show: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.SHOW_NOTIFICATION_PREVIEWS] = show }
    }

    suspend fun setMotion(enabled: Boolean?, speed: Float?, detail: Float?) {
        context.settingsDataStore.edit { prefs ->
            enabled?.let { prefs[Keys.LIVING] = it }
            speed?.let { prefs[Keys.SPEED] = it.coerceIn(0.25f, 2f) }
            detail?.let { prefs[Keys.DETAIL] = it.coerceIn(0.25f, 1f) }
        }
    }

    suspend fun setTopWidget(type: WidgetType?) {
        context.settingsDataStore.edit { it[Keys.TOP_WIDGET] = type?.name.orEmpty() }
    }

    suspend fun updateHideMediaWhenIdle(hide: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.HIDE_MEDIA_WHEN_IDLE] = hide }
    }

    suspend fun updateHapticFeedbackEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.HAPTIC_FEEDBACK_ENABLED] = enabled }
    }

    suspend fun updateShowDateInHeader(show: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.SHOW_DATE_HEADER] = show }
    }

    suspend fun updateShowStatusBar(show: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.SHOW_STATUS_BAR] = show }
    }

    suspend fun updateAppLabelSizeSp(sizeSp: Int) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.APP_LABEL_SIZE_SP] = sizeSp }
    }

    suspend fun updateHomeAlignment(alignment: HomeAlignment) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.HOME_ALIGNMENT] = alignment.name }
    }

    suspend fun updateHomeLayoutStyle(style: HomeLayoutStyle) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.HOME_LAYOUT_STYLE] = style.name }
    }

    suspend fun updateHomeTopSpacerDp(dp: Int) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.HOME_TOP_SPACER_DP] = dp }
    }

    suspend fun updateClockTopPaddingDp(dp: Int) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.CLOCK_TOP_PADDING_DP] = dp }
    }

    suspend fun updateWidgetGapDp(dp: Int) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.WIDGET_GAP_DP] = dp }
    }

    suspend fun resetLayoutSpacing() {
        val d = LauncherSettings()
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CLOCK_TOP_PADDING_DP] = d.clockTopPaddingDp
            prefs[Keys.WIDGET_GAP_DP] = d.widgetGapDp
            prefs[Keys.HOME_TOP_SPACER_DP] = d.homeTopSpacerDp
            prefs[Keys.APP_LIST_SPACING_DP] = d.appListSpacingDp
        }
    }

    suspend fun updateSwipeDownAction(action: SwipeDownAction) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.SWIPE_DOWN_ACTION] = action.name }
    }

    suspend fun updateDrawerAutoKeyboard(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.DRAWER_AUTO_KEYBOARD] = enabled }
    }

    suspend fun updateDrawerShowRecents(show: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.DRAWER_SHOW_RECENTS] = show }
    }

    suspend fun updateDrawerOnlineSearch(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.DRAWER_ONLINE_SEARCH] = enabled }
    }

    /** Pass null to go back to automatic location. */
    suspend fun updateWeatherCity(name: String?, lat: Double?, lon: Double?) {
        context.settingsDataStore.edit { prefs ->
            if (name.isNullOrBlank() || lat == null || lon == null) {
                prefs.remove(Keys.WEATHER_CITY_NAME)
                prefs.remove(Keys.WEATHER_CITY_LAT)
                prefs.remove(Keys.WEATHER_CITY_LON)
            } else {
                prefs[Keys.WEATHER_CITY_NAME] = name
                prefs[Keys.WEATHER_CITY_LAT] = lat
                prefs[Keys.WEATHER_CITY_LON] = lon
            }
        }
    }

    suspend fun updateDateStyle(style: com.glasslauncher.data.model.DateStyle) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.DATE_STYLE] = style.name }
    }

    suspend fun updateAutoWallpaperColors(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.AUTO_WALLPAPER_COLORS] = enabled }
    }

    suspend fun updateWeatherDetail(detail: com.glasslauncher.data.model.WeatherDetail) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.WEATHER_DETAIL] = detail.name }
    }

    /** left = true for swipe left. Null package turns the gesture off. */
    suspend fun updateSwipeApp(left: Boolean, packageName: String?) {
        val key = if (left) Keys.SWIPE_LEFT_PKG else Keys.SWIPE_RIGHT_PKG
        context.settingsDataStore.edit { prefs ->
            if (packageName.isNullOrBlank()) prefs.remove(key) else prefs[key] = packageName
        }
    }

    suspend fun updateWeatherPosition(position: WeatherPosition) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.WEATHER_POSITION] = position.name }
    }

    suspend fun updateClockLaunchPackage(packageName: String?) {
        context.settingsDataStore.edit { prefs ->
            if (packageName.isNullOrBlank()) {
                prefs.remove(Keys.CLOCK_LAUNCH_PKG)
            } else {
                prefs[Keys.CLOCK_LAUNCH_PKG] = packageName
            }
        }
    }

    suspend fun updateIconBgAlpha(alpha: Float) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.ICON_BG_ALPHA] = alpha.coerceIn(0.20f, 1.0f) }
    }

    suspend fun updateIconGlyphScale(scale: Float) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.ICON_GLYPH_SCALE] = scale.coerceIn(0.70f, 1.25f) }
    }

    suspend fun updateIconColorMode(mode: IconColorMode) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.ICON_COLOR_MODE] = mode.name }
    }

    suspend fun updateAppLabelBold(bold: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.APP_LABEL_BOLD] = bold }
    }

    suspend fun updateAppLabelUppercase(uppercase: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.APP_LABEL_UPPERCASE] = uppercase }
    }

    suspend fun updateQuickNote(note: String) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.QUICK_NOTE] = note.take(180) }
    }
}
