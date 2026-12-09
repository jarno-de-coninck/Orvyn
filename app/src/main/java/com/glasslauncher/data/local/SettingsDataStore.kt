package com.glasslauncher.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.glasslauncher.data.model.GlassPalette
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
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
        val FONT_FAMILY = stringPreferencesKey("launcher_font")
        val CLOCK_LAUNCH_PKG = stringPreferencesKey("clock_launch_pkg")
        val ICON_PACK_PKG = stringPreferencesKey("icon_pack_pkg")
        val ICON_FILTER_STYLE = stringPreferencesKey("icon_filter_style")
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
            wallpaperFilePath = prefs[Keys.WALLPAPER_PATH],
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
            font = prefs[Keys.FONT_FAMILY]?.let { name ->
                runCatching { LauncherFont.valueOf(name) }.getOrNull()
            } ?: defaults.font,
            clockLaunchPackage = prefs[Keys.CLOCK_LAUNCH_PKG]?.takeIf { it.isNotBlank() }
                ?: defaults.clockLaunchPackage,
            iconPackPackage = if (prefs.contains(Keys.ICON_PACK_PKG)) {
                prefs[Keys.ICON_PACK_PKG]?.takeIf { it.isNotBlank() }
            } else {
                defaults.iconPackPackage
            },
            iconFilterStyle = prefs[Keys.ICON_FILTER_STYLE]?.let { name ->
                runCatching { IconFilterStyle.valueOf(name) }.getOrNull()
            } ?: defaults.iconFilterStyle,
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

    suspend fun updateWallpaper(path: String?, palette: GlassPalette) {
        context.settingsDataStore.edit { prefs ->
            if (path.isNullOrBlank()) {
                prefs.remove(Keys.WALLPAPER_PATH)
            } else {
                prefs[Keys.WALLPAPER_PATH] = path
            }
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
}
