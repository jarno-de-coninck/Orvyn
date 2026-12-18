package com.glasslauncher.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import com.glasslauncher.R
import com.glasslauncher.data.model.WidgetType
import androidx.annotation.StringRes
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.glasslauncher.ui.i18n.label
import androidx.compose.ui.graphics.toArgb
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.BuildConfig
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.HomeAlignment
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconPackInfo
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.SwipeDownAction
import com.glasslauncher.data.model.WeatherPosition
import com.glasslauncher.data.repository.SavedTheme
import com.glasslauncher.data.repository.visualSettings
import androidx.compose.material.icons.rounded.Share
import com.glasslauncher.data.repository.UpdateInfo
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.glass.LiquidGlassSurface
import com.glasslauncher.ui.home.SquircleAppIcon
import com.glasslauncher.ui.home.toComposeShape
import com.glasslauncher.ui.theme.toFontFamily
import dev.chrisbanes.haze.HazeState
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.roundToInt

private val ACCENT_SWATCHES = listOf(
    0xFF7DD3FCL,
    0xFF38BDF8L,
    0xFF60A5FAL,
    0xFFA78BFAL,
    0xFFF472B6L,
    0xFFFF4D94L,
    0xFFEF4444L,
    0xFFFB923CL,
    0xFFFBBF24L,
    0xFF9BBC0FL,
    0xFF34D399L,
    0xFFFFFFFFL
)

private enum class SettingsCategory(@StringRes val titleRes: Int, val icon: ImageVector) {
    SPACES(R.string.spaces, Icons.Rounded.DashboardCustomize),
    THEMES(R.string.cat_themes, Icons.Rounded.AutoAwesome),
    WALLPAPER(R.string.cat_wallpaper, Icons.Rounded.Wallpaper),
    GLASS(R.string.cat_glass, Icons.Rounded.Palette),
    CLOCK(R.string.cat_clock, Icons.Rounded.Schedule),
    ICONS(R.string.cat_icons, Icons.Rounded.Apps),
    LAYOUT(R.string.cat_layout, Icons.Rounded.DashboardCustomize),
    WIDGETS(R.string.cat_widgets, Icons.Rounded.Widgets),
    GESTURES(R.string.cat_gestures, Icons.Rounded.TouchApp),
    DRAWER(R.string.cat_drawer, Icons.Rounded.Search),
    SYSTEM(R.string.cat_system, Icons.Rounded.Settings)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LauncherSettingsSheet(
    onMotion: (Boolean?, Float?, Float?) -> Unit,
    onTopWidget: (WidgetType?) -> Unit,
    spaceContent: @Composable () -> Unit,
    hazeState: HazeState,
    settings: LauncherSettings,
    favorites: ImmutableList<AppInfo>,
    allApps: ImmutableList<AppInfo>,
    installedIconPacks: ImmutableList<IconPackInfo>,
    hiddenApps: ImmutableList<AppInfo>,
    savedThemes: ImmutableList<SavedTheme>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    updateInfo: UpdateInfo?,
    isCheckingUpdates: Boolean,
    updateDownloadProgress: Float? = null,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onPickWallpaperPhoto: (home: Boolean, lock: Boolean) -> Unit,
    wallpaperHistory: List<com.glasslauncher.data.repository.WallpaperHistoryItem>,
    activeHomeWallpaperFile: java.io.File? = null,
    onApplyWallpaperHistory: (com.glasslauncher.data.repository.WallpaperHistoryItem) -> Unit,
    onDeleteWallpaperHistory: (com.glasslauncher.data.repository.WallpaperHistoryItem) -> Unit,
    onShareTheme: (SavedTheme) -> Unit,
    onImportTheme: () -> Unit,
    onSaveTheme: (String) -> Unit,
    onApplySavedTheme: (SavedTheme) -> Unit,
    onDeleteSavedTheme: (String) -> Unit,
    onOpenLookPreviewAt: (Int) -> Unit,
    onOpenLayoutEditMode: () -> Unit,
    onOpenWidgetManager: () -> Unit,
    onRestoreFavorites: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    accessibilityOn: Boolean,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: (String) -> Unit,
    onReplayIntro: () -> Unit,
    onOpenWhatsNew: () -> Unit,
    onSetUseMostUsedApps: (Boolean) -> Unit,
    onSetDoubleTapToLock: (Boolean) -> Unit,
    onOpenUsageAccess: () -> Unit,
    onUnhideApp: (AppInfo) -> Unit,
    onApplyLookPreset: (Float, Float, Float, Float, LauncherFont, IconFilterStyle?) -> Unit,
    onUpdateGlassStyle: (Float?, Float?, Float?, Float?, Int?) -> Unit,
    onSetParallax: (Boolean) -> Unit,
    onSetParallaxIntensity: (Float) -> Unit,
    onSetAccentColor: (Long) -> Unit,
    onSetAutoWallpaperColors: (Boolean) -> Unit,
    onSetClockStyle: (ClockStyle) -> Unit,
    onSetClockSizeScale: (Float) -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetDepthClockEnabled: (Boolean) -> Unit,
    onSetClockBold: (Boolean) -> Unit,
    onSetClockAlignment: (HomeAlignment) -> Unit,
    onSetHomeLayoutStyle: (com.glasslauncher.data.model.HomeLayoutStyle) -> Unit,
    onSetShowWeatherInHeader: (Boolean) -> Unit,
    onSetWeatherPosition: (WeatherPosition) -> Unit,
    onSetWeatherDetail: (com.glasslauncher.data.model.WeatherDetail) -> Unit,
    onSetDateStyle: (com.glasslauncher.data.model.DateStyle) -> Unit,
    onApplyBuiltInWallpaper: (PresetArtwork, Boolean, Boolean) -> Unit,
    onSetSwipeApp: (Boolean, String?) -> Unit,
    onOpenWeatherLocation: () -> Unit,
    onSetClockLaunchPackage: (String?) -> Unit,
    onSetCalendarPillEnabled: (Boolean) -> Unit,
    onSetShowNextAlarm: (Boolean) -> Unit,
    onSetIconShape: (IconShapeStyle) -> Unit,
    onSetIconBgAlpha: (Float) -> Unit,
    onSetIconGlyphScale: (Float) -> Unit,
    onSetIconColorMode: (com.glasslauncher.data.model.IconColorMode) -> Unit,
    onSetIconSizeDp: (Int) -> Unit,
    onSetAppListSpacingDp: (Int) -> Unit,
    onSetShowAppLabels: (Boolean) -> Unit,
    onSetAppLabelBold: (Boolean) -> Unit,
    onSetAppLabelUppercase: (Boolean) -> Unit,
    onSetShowNotificationPreviews: (Boolean) -> Unit,
    onSetHideMediaWhenIdle: (Boolean) -> Unit,
    onSetHapticFeedbackEnabled: (Boolean) -> Unit,
    onSetShowDateInHeader: (Boolean) -> Unit,
    onSetShowStatusBar: (Boolean) -> Unit,
    onSetAppLabelSizeSp: (Int) -> Unit,
    onSetHomeAlignment: (HomeAlignment) -> Unit,
    onSetHomeTopSpacerDp: (Int) -> Unit,
    onSetSwipeDownAction: (SwipeDownAction) -> Unit,
    onSetDrawerAutoKeyboard: (Boolean) -> Unit,
    onSetDrawerShowRecents: (Boolean) -> Unit,
    onSetDrawerOnlineSearch: (Boolean) -> Unit,
    onSetAutoHideAlphabet: (Boolean) -> Unit,
    onSelectFont: (LauncherFont) -> Unit,
    onSelectMediaStyle: (MediaPlayerStyle) -> Unit,
    onSetMediaCardBackground: (Boolean) -> Unit,
    onSelectIconPack: (String?) -> Unit,
    onSelectIconFilter: (IconFilterStyle) -> Unit,
    onOpenStudio: (StudioTab) -> Unit,
    onDismiss: () -> Unit
) {
    var themeFilter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(StudioThemeFilter.ALL) }
    var query by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var activeCategory by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<SettingsCategory?>(null) }
    var isSavingTheme by remember { mutableStateOf(false) }
    var newThemeName by remember { mutableStateOf("") }

    BackHandler {
        if (activeCategory != null) {
            activeCategory = null
            isSavingTheme = false
        } else {
            onDismiss()
        }
    }

    val accent = Color(settings.palette.accentArgb)
    val previewApps = remember(favorites) { favorites.take(6) }
    val currentWallpaperFile = activeHomeWallpaperFile

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.48f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = 30.dp,
            blurRadius = settings.glassBlurRadiusDp.dp,
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = (settings.glassTintAlpha + 0.28f).coerceAtMost(0.58f),
            specularAlpha = settings.specularBorderAlpha,
            tiltXProvider = tiltXProvider,
            tiltYProvider = tiltYProvider,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .heightIn(max = 720.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.28f))
                )

                // Dynamic Header (Main Menu vs Sub-Page with Back Button)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        if (activeCategory != null) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable {
                                        activeCategory = null
                                        isSavingTheme = false
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.action_back),
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = activeCategory?.let { stringResource(it.titleRes) } ?: stringResource(R.string.settings_title),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (activeCategory == null) stringResource(R.string.version_label, BuildConfig.VERSION_NAME) else stringResource(R.string.settings_title),
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.54f)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Update banner (shown on root menu if available)
                if (activeCategory == null && updateInfo?.isUpdateAvailable == true) {
                    val downloadUrl = updateInfo.apkDownloadUrl ?: updateInfo.releasePageUrl
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(accent.copy(alpha = 0.18f))
                            .border(1.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(16.dp))
                            .clickable { onDownloadUpdate(downloadUrl) }
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.update_available, updateInfo.latestVersion),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = if (updateDownloadProgress != null) {
                                    stringResource(R.string.update_downloading, (updateDownloadProgress * 100).roundToInt())
                                } else {
                                    stringResource(R.string.update_tap_to_install)
                                },
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Text(
                            text = if (updateDownloadProgress != null) stringResource(R.string.percent_value, (updateDownloadProgress * 100).roundToInt()) else stringResource(R.string.action_install),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0A0C12),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accent)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                // Animated transition between Root Category Menu & Focused Sub-Pages
                AnimatedContent(
                    targetState = activeCategory,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                    label = "settingsPage"
                ) { category ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (category) {
                            null -> {
                                LiveSettingsPreviewCard(
                                    settings = settings,
                                    previewApps = previewApps,
                                    currentWallpaperFile = currentWallpaperFile,
                                    cachedIconProvider = cachedIconProvider,
                                    loadIcon = loadIcon,
                                    onOpenStudio = { onOpenStudio(StudioTab.LAYOUT) }
                                )
                                val iconSub = if (settings.iconPackPackage != null) {
                                    installedIconPacks.firstOrNull { it.packageName == settings.iconPackPackage }?.label ?: stringResource(R.string.summary_icon_pack)
                                } else {
                                    stringResource(R.string.two_part, settings.iconFilterStyle.label, settings.iconShape.label)
                                }
                                SettingsSectionCard(stringResource(R.string.personalize)) {
                                    CategoryMenuRow(Icons.Rounded.AutoAwesome, stringResource(R.string.studio_title), stringResource(R.string.studio_menu_subtitle), accent) { onOpenStudio(StudioTab.LAYOUT) }
                                    CategoryMenuRow(SettingsCategory.SPACES.icon, stringResource(R.string.spaces),
                                        stringResource(R.string.space_summary), accent) { activeCategory = SettingsCategory.SPACES }
                                }
                                SettingsSectionCard(stringResource(R.string.group_look)) {
                                    CategoryMenuRow(SettingsCategory.THEMES.icon, stringResource(SettingsCategory.THEMES.titleRes), stringResource(R.string.summary_themes, LOOK_PRESETS.size, savedThemes.size), accent) { activeCategory = SettingsCategory.THEMES }
                                    CategoryMenuRow(SettingsCategory.WALLPAPER.icon, stringResource(SettingsCategory.WALLPAPER.titleRes), stringResource(R.string.summary_wallpaper), accent) { activeCategory = SettingsCategory.WALLPAPER }
                                    CategoryMenuRow(SettingsCategory.GLASS.icon, stringResource(SettingsCategory.GLASS.titleRes), if (settings.autoWallpaperColors) stringResource(R.string.summary_colors_wallpaper) else stringResource(R.string.summary_colors_custom), accent) { activeCategory = SettingsCategory.GLASS }
                                    CategoryMenuRow(SettingsCategory.CLOCK.icon, stringResource(SettingsCategory.CLOCK.titleRes), stringResource(R.string.two_part, settings.clockStyle.label, settings.dateStyle.label), accent) { activeCategory = SettingsCategory.CLOCK }
                                    CategoryMenuRow(SettingsCategory.ICONS.icon, stringResource(SettingsCategory.ICONS.titleRes), stringResource(R.string.two_part, iconSub, settings.font.label), accent) { activeCategory = SettingsCategory.ICONS }
                                }
                                SettingsSectionCard(stringResource(R.string.group_home)) {
                                    CategoryMenuRow(SettingsCategory.LAYOUT.icon, stringResource(SettingsCategory.LAYOUT.titleRes), stringResource(R.string.summary_layout, settings.homeAlignment.label, settings.iconSizeDp), accent) { activeCategory = SettingsCategory.LAYOUT }
                                    CategoryMenuRow(SettingsCategory.WIDGETS.icon, stringResource(SettingsCategory.WIDGETS.titleRes), settings.mediaPlayerStyle.label, accent) { activeCategory = SettingsCategory.WIDGETS }
                                }
                                SettingsSectionCard(stringResource(R.string.navigation_group)) {
                                    CategoryMenuRow(SettingsCategory.GESTURES.icon, stringResource(SettingsCategory.GESTURES.titleRes), stringResource(R.string.summary_gestures, settings.swipeDownAction.label), accent) { activeCategory = SettingsCategory.GESTURES }
                                    CategoryMenuRow(SettingsCategory.DRAWER.icon, stringResource(SettingsCategory.DRAWER.titleRes), if (hiddenApps.isEmpty()) stringResource(R.string.summary_drawer) else pluralStringResource(R.plurals.summary_hidden_apps, hiddenApps.size, hiddenApps.size), accent) { activeCategory = SettingsCategory.DRAWER }
                                }
                                SettingsSectionCard(stringResource(R.string.group_system)) {
                                    CategoryMenuRow(SettingsCategory.SYSTEM.icon, stringResource(SettingsCategory.SYSTEM.titleRes), stringResource(R.string.summary_system, BuildConfig.VERSION_NAME), accent) { activeCategory = SettingsCategory.SYSTEM }
                                }
                            }

                            SettingsCategory.SPACES -> spaceContent()
                            SettingsCategory.THEMES -> {
                                SettingsSectionCard(stringResource(R.string.themes_yours)) {
                                    if (isSavingTheme) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.Black.copy(alpha = 0.28f))
                                                .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(modifier = Modifier.weight(1f)) {
                                                if (newThemeName.isEmpty()) {
                                                    Text(stringResource(R.string.themes_name_hint), fontSize = 13.sp, color = Color.White.copy(alpha = 0.42f))
                                                }
                                                BasicTextField(
                                                    value = newThemeName,
                                                    onValueChange = { newThemeName = it },
                                                    singleLine = true,
                                                    textStyle = TextStyle(color = Color.White, fontSize = 13.5.sp),
                                                    cursorBrush = SolidColor(accent),
                                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                    keyboardActions = KeyboardActions(
                                                        onDone = {
                                                            onSaveTheme(newThemeName)
                                                            newThemeName = ""
                                                            isSavingTheme = false
                                                        }
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                            Spacer(Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(accent)
                                                    .clickable {
                                                        onSaveTheme(newThemeName)
                                                        newThemeName = ""
                                                        isSavingTheme = false
                                                    }
                                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                                            ) {
                                                Text(stringResource(R.string.action_save), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A0C12))
                                            }
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(accent.copy(alpha = 0.14f))
                                                .border(0.9.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(13.dp))
                                                .clickable { isSavingTheme = true }
                                                .padding(vertical = 9.dp, horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Rounded.Add, null, tint = accent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(stringResource(R.string.themes_save_current), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                        }
                                    }
                                    ValueRow(
                                        title = stringResource(R.string.theme_import),
                                        value = stringResource(R.string.theme_share_info),
                                        accent = accent,
                                        onClick = onImportTheme
                                    )
                                    savedThemes.chunked(2).forEach { rowThemes ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            rowThemes.forEach { theme ->
                                                val themeSettings = theme.visualSettings(settings)
                                                val art = theme.wallpaperPath
                                                    ?.takeIf { it.startsWith("__THEME__:") }
                                                    ?.let { runCatching { PresetArtwork.valueOf(it.removePrefix("__THEME__:")) }.getOrNull() }
                                                LookOptionTile(
                                                    label = theme.name,
                                                    subtitle = stringResource(R.string.themes_tap_to_apply),
                                                    selected = false,
                                                    accent = accent,
                                                    onClick = { onApplySavedTheme(theme) },
                                                    modifier = Modifier.weight(1f),
                                                    overlay = {
                                                        Icon(
                                                            Icons.Rounded.Share, stringResource(R.string.theme_share, theme.name),
                                                            tint = Color.White,
                                                            modifier = Modifier.align(Alignment.TopStart).padding(4.dp)
                                                                .size(36.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.55f))
                                                                .clickable { onShareTheme(theme) }.padding(9.dp)
                                                        )
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.TopEnd)
                                                                .padding(5.dp)
                                                                .size(26.dp)
                                                                .clip(CircleShape)
                                                                .background(Color.Black.copy(alpha = 0.50f))
                                                                .clickable { onDeleteSavedTheme(theme.id) },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(Icons.Rounded.Close, stringResource(R.string.themes_delete, theme.name), tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
                                                        }
                                                    }
                                                ) {
                                                    MiniHome(
                                                        settings = themeSettings,
                                                        previewApps = previewApps,
                                                        loadIcon = loadIcon,
                                                        cachedIconProvider = cachedIconProvider,
                                                        parts = MiniHomeParts(media = false),
                                                        maxApps = 3,
                                                        background = { SavedThemeBackground(theme.wallpaperPath, art, themeSettings) }
                                                    )
                                                }
                                            }
                                            if (rowThemes.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.themes_builtin)) {
                                    ThemeMenu(themeFilter, accent) { themeFilter = it }
                                    ThemeSearch(query) { query = it }
                                    val filtered = LOOK_PRESETS.withIndex().filter {
                                        themeFilter.matches(it.value.artwork) && it.value.name.contains(query.trim(), true)
                                    }
                                    if (filtered.isEmpty()) Text(stringResource(R.string.no_themes), color = Color.White)
                                    filtered.chunked(2).forEach { rowItems ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            rowItems.forEach { (index, preset) ->
                                                LookOptionTile(
                                                    label = preset.name,
                                                    subtitle = stringResource(preset.taglineRes),
                                                    selected = false,
                                                    accent = preset.accentColor,
                                                    onClick = { onOpenLookPreviewAt(index) },
                                                    overlay = { if (preset.artwork in livingArt) LivingBadge(Modifier.align(Alignment.TopEnd)) },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    MiniHome(
                                                        settings = presetAsSettings(settings, preset),
                                                        previewApps = previewApps,
                                                        loadIcon = loadIcon,
                                                        cachedIconProvider = cachedIconProvider,
                                                        parts = MiniHomeParts(media = false),
                                                        maxApps = 3,
                                                        background = {
                                                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                                                drawPresetWallpaper(preset.artwork, preset.accentColor)
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            SettingsCategory.WALLPAPER -> {
                                SettingsSectionCard(stringResource(R.string.living)) { MotionControls(settings, onMotion) }
                                SettingsSectionCard(stringResource(R.string.wall_yours)) {
                                    WallpaperPhotoButton(accent = accent, onPick = onPickWallpaperPhoto)
                                    if (wallpaperHistory.isNotEmpty()) {
                                        WallpaperHistoryRow(
                                            items = wallpaperHistory,
                                            accent = accent,
                                            onApply = onApplyWallpaperHistory,
                                            onDelete = onDeleteWallpaperHistory
                                        )
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.wall_builtin)) {
                                    BuiltInWallpaperGrid(accent = accent, onApply = onApplyBuiltInWallpaper)
                                }
                                SettingsSectionCard(stringResource(R.string.wall_effects)) {
                                    SettingSwitchRow(stringResource(R.string.wall_parallax), settings.parallaxEnabled, accent, onSetParallax)
                                    if (settings.parallaxEnabled) {
                                        SettingSliderRow(stringResource(R.string.wall_parallax_depth), stringResource(R.string.percent_value, (settings.parallaxIntensity * 100).roundToInt()), settings.parallaxIntensity, 0.4f..1.8f, accent, onSetParallaxIntensity)
                                    }
                                    SettingSliderRow(stringResource(R.string.wall_dim), stringResource(R.string.percent_value, (settings.wallpaperDimAlpha * 100).roundToInt()), settings.wallpaperDimAlpha, 0f..0.55f, accent) {
                                        onUpdateGlassStyle(null, null, null, it, null)
                                    }
                                }
                            }

                            SettingsCategory.GLASS -> {
                                LiveSettingsPreviewCard(settings, previewApps, currentWallpaperFile, cachedIconProvider, loadIcon) { onOpenStudio(StudioTab.GLASS) }
                                SettingsSectionCard(stringResource(R.string.glass_accent)) {
                                    SettingSwitchRow(stringResource(R.string.glass_match_wallpaper), settings.autoWallpaperColors, accent, onSetAutoWallpaperColors)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        ACCENT_SWATCHES.forEach { argb ->
                                            val isSelected = !settings.autoWallpaperColors && settings.palette.accentArgb == argb
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(argb))
                                                    .border(if (isSelected) 2.5.dp else 1.dp, if (isSelected) Color.White else Color.White.copy(alpha = 0.25f), CircleShape)
                                                    .clickable { onSetAccentColor(argb) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isSelected) Icon(Icons.Rounded.Check, null, tint = Color(0xFF0A0C12), modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.glass_glass)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SegmentPill(stringResource(R.string.glass_crystal), settings.glassTintAlpha <= 0.11f, accent, { onUpdateGlassStyle(10f, 0.08f, 0.62f, null, null) }, Modifier.weight(1f))
                                        SegmentPill(stringResource(R.string.glass_smoked), settings.glassTintAlpha in 0.12f..0.20f, accent, { onUpdateGlassStyle(16f, 0.16f, 0.48f, null, null) }, Modifier.weight(1f))
                                        SegmentPill(stringResource(R.string.glass_obsidian), settings.glassTintAlpha > 0.20f, accent, { onUpdateGlassStyle(22f, 0.26f, 0.34f, null, null) }, Modifier.weight(1f))
                                    }
                                    SettingSliderRow(stringResource(R.string.glass_blur), stringResource(R.string.dp_value, settings.glassBlurRadiusDp.roundToInt()), settings.glassBlurRadiusDp, 4f..28f, accent) {
                                        onUpdateGlassStyle(it, null, null, null, null)
                                    }
                                    SettingSliderRow(stringResource(R.string.glass_tint), stringResource(R.string.percent_value, (settings.glassTintAlpha * 100).roundToInt()), settings.glassTintAlpha, 0.04f..0.36f, accent) {
                                        onUpdateGlassStyle(null, it, null, null, null)
                                    }
                                    SettingSliderRow(stringResource(R.string.glass_rim), stringResource(R.string.percent_value, (settings.specularBorderAlpha * 100).roundToInt()), settings.specularBorderAlpha, 0.15f..0.90f, accent) {
                                        onUpdateGlassStyle(null, null, it, null, null)
                                    }
                                }
                            }

                            SettingsCategory.CLOCK -> {
                                LiveSettingsPreviewCard(settings, previewApps, currentWallpaperFile, cachedIconProvider, loadIcon) { onOpenStudio(StudioTab.CLOCK) }
                                OptionStrip(
                                    title = stringResource(R.string.clock_style_title),
                                    value = settings.clockStyle.label,
                                    options = ClockStyle.entries,
                                    isSelected = { settings.clockStyle == it },
                                    label = { it.label },
                                    onSelect = onSetClockStyle,
                                    accent = accent,
                                    tileWidth = 104.dp
                                ) { style ->
                                    if (style == ClockStyle.HIDDEN) {
                                        Text(stringResource(R.string.state_off), color = Color.White.copy(alpha = 0.55f), fontSize = 14.sp)
                                    } else {
                                        com.glasslauncher.ui.home.ClockFace(style, 9, 41, settings.use24HourClock, accent, settings.font.toFontFamily(), baseSizeSp = 22f, bold = settings.clockBold)
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.clock_title)) {
                                    if (settings.clockStyle != ClockStyle.HIDDEN) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            HomeAlignment.entries.forEach { align ->
                                                SegmentPill(align.label, settings.clockAlignment == align, accent, { onSetClockAlignment(align) }, Modifier.weight(1f))
                                            }
                                        }
                                        SettingSliderRow(stringResource(R.string.clock_size), stringResource(R.string.percent_value, (settings.clockSizeScale * 100).roundToInt()), settings.clockSizeScale, 0.75f..1.85f, accent, onSetClockSizeScale)
                                        SettingSwitchRow(stringResource(R.string.clock_24h), settings.use24HourClock, accent, onSetUse24HourClock)
                                        SettingSwitchRow(stringResource(R.string.clock_bold), settings.clockBold, accent, onSetClockBold)
                                        SettingSwitchRow(
                                            label = stringResource(R.string.clock_depth),
                                            subtitle = stringResource(R.string.clock_depth_hint),
                                            checked = settings.depthClockEnabled,
                                            accent = accent,
                                            onCheckedChange = onSetDepthClockEnabled
                                        )
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.date_title)) {
                                    SettingSwitchRow(stringResource(R.string.date_show), settings.showDateInHeader, accent, onSetShowDateInHeader)
                                    if (settings.showDateInHeader) {
                                        OptionListRow(title = stringResource(R.string.date_format), value = settings.dateStyle.label, accent = accent) { close ->
                                            com.glasslauncher.data.model.DateStyle.entries.forEach { ds ->
                                                OptionItem(ds.label, settings.dateStyle == ds, accent) { onSetDateStyle(ds); close() }
                                            }
                                        }
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.weather_title)) {
                                    SettingSwitchRow(stringResource(R.string.weather_show), settings.showWeatherInHeader, accent, onSetShowWeatherInHeader)
                                    if (settings.showWeatherInHeader) {
                                        OptionListRow(title = stringResource(R.string.weather_position), value = settings.weatherPosition.label, accent = accent) { close ->
                                            WeatherPosition.entries.forEach { pos ->
                                                OptionItem(pos.label, settings.weatherPosition == pos, accent) { onSetWeatherPosition(pos); close() }
                                            }
                                        }
                                        OptionListRow(title = stringResource(R.string.weather_next_to_temp), value = settings.weatherDetail.label, accent = accent) { close ->
                                            com.glasslauncher.data.model.WeatherDetail.entries.forEach { d ->
                                                OptionItem(d.label, settings.weatherDetail == d, accent) { onSetWeatherDetail(d); close() }
                                            }
                                        }
                                        ValueRow(title = stringResource(R.string.weather_location), value = settings.weatherCityName ?: stringResource(R.string.state_automatic), accent = accent, onClick = onOpenWeatherLocation)
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.header_also)) {
                                    SettingSwitchRow(stringResource(R.string.header_next_event), settings.calendarPillEnabled, accent, onSetCalendarPillEnabled)
                                    SettingSwitchRow(stringResource(R.string.header_next_alarm), settings.showNextAlarm, accent, onSetShowNextAlarm)
                                    SettingSwitchRow(stringResource(R.string.header_status_bar), settings.showStatusBar, accent, onSetShowStatusBar)
                                }
                            }

                            SettingsCategory.ICONS -> {
                                LiveSettingsPreviewCard(settings, previewApps, currentWallpaperFile, cachedIconProvider, loadIcon) { onOpenStudio(StudioTab.ICONS) }
                                OptionStrip(
                                    title = stringResource(R.string.icons_style),
                                    value = if (settings.iconPackPackage != null) stringResource(R.string.summary_icon_pack) else settings.iconFilterStyle.label,
                                    options = IconFilterStyle.entries,
                                    isSelected = { settings.iconPackPackage == null && settings.iconFilterStyle == it },
                                    label = { it.label },
                                    onSelect = onSelectIconFilter,
                                    accent = accent
                                ) { style ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        previewApps.take(2).forEach { app ->
                                            SquircleAppIcon(app, null, loadIcon, size = 28.dp, iconFilter = style, iconShape = settings.iconShape, cachedIconProvider = cachedIconProvider, accent = accent)
                                        }
                                    }
                                }
                                OptionStrip(
                                    title = stringResource(R.string.icons_shape),
                                    value = settings.iconShape.label,
                                    options = IconShapeStyle.entries,
                                    isSelected = { settings.iconShape == it },
                                    label = { it.label },
                                    onSelect = onSetIconShape,
                                    accent = accent
                                ) { shapeOption ->
                                    previewApps.firstOrNull()?.let { app ->
                                        val shapePreviewFilter = if (com.glasslauncher.ui.home.isFramelessFolderStyle(settings.iconFilterStyle)) IconFilterStyle.GLASS else settings.iconFilterStyle
                                        SquircleAppIcon(app, settings.iconPackPackage, loadIcon, size = 36.dp, iconFilter = shapePreviewFilter, iconShape = shapeOption, cachedIconProvider = cachedIconProvider, accent = accent)
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.icons_fine_tune)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        com.glasslauncher.data.model.IconColorMode.entries.forEach { mode ->
                                            SegmentPill(mode.label, settings.iconColorMode == mode, accent, { onSetIconColorMode(mode) }, Modifier.weight(1f))
                                        }
                                    }
                                    SettingSliderRow(stringResource(R.string.icons_tile_opacity), stringResource(R.string.percent_value, (settings.iconBgAlpha * 100).roundToInt()), settings.iconBgAlpha, 0.20f..1.0f, accent, onSetIconBgAlpha)
                                    SettingSliderRow(stringResource(R.string.icons_symbol_size), stringResource(R.string.percent_value, (settings.iconGlyphScale * 100).roundToInt()), settings.iconGlyphScale, 0.70f..1.25f, accent, onSetIconGlyphScale)
                                }
                                SettingsSectionCard(stringResource(R.string.summary_icon_pack)) {
                                    OptionListRow(
                                        title = stringResource(R.string.summary_icon_pack),
                                        value = settings.iconPackPackage?.let { pkg -> installedIconPacks.firstOrNull { it.packageName == pkg }?.label ?: pkg } ?: stringResource(R.string.icons_pack_none),
                                        accent = accent
                                    ) { close ->
                                        OptionItem(stringResource(R.string.icons_pack_none), settings.iconPackPackage == null, accent) { onSelectIconPack(null); close() }
                                        installedIconPacks.forEach { pack ->
                                            OptionItem(pack.label, settings.iconPackPackage == pack.packageName, accent) { onSelectIconPack(pack.packageName); close() }
                                        }
                                    }
                                    StaticInfoRow(title = stringResource(R.string.icons_one_app), value = stringResource(R.string.icons_one_app_hint))
                                }
                                OptionStrip(
                                    title = stringResource(R.string.icons_font),
                                    value = settings.font.label,
                                    options = LauncherFont.entries,
                                    isSelected = { settings.font == it },
                                    label = { it.label },
                                    onSelect = onSelectFont,
                                    accent = accent
                                ) { fontOption ->
                                    Text("Aa", fontSize = 26.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontOption.toFontFamily(), color = Color.White)
                                }
                            }

                            SettingsCategory.LAYOUT -> {
                                LiveSettingsPreviewCard(
                                    settings = settings,
                                    previewApps = previewApps,
                                    currentWallpaperFile = currentWallpaperFile,
                                    cachedIconProvider = cachedIconProvider,
                                    loadIcon = loadIcon,
                                    onOpenStudio = { onOpenStudio(StudioTab.LAYOUT) }
                                )
                                OptionStrip(
                                    title = stringResource(R.string.layout_style_title),
                                    value = settings.homeLayoutStyle.label,
                                    options = com.glasslauncher.data.model.HomeLayoutStyle.entries,
                                    isSelected = { settings.homeLayoutStyle == it },
                                    label = { it.label },
                                    onSelect = onSetHomeLayoutStyle,
                                    accent = accent,
                                    tileWidth = 112.dp
                                ) { style ->
                                    ScaledToFit(designWidth = 360.dp, modifier = Modifier.fillMaxWidth()) {
                                        MiniHome(
                                            settings = settings.copy(homeLayoutStyle = style),
                                            previewApps = previewApps,
                                            loadIcon = loadIcon,
                                            cachedIconProvider = cachedIconProvider,
                                            parts = MiniHomeParts(media = false),
                                            maxApps = 4,
                                            background = { LiveWallpaperBackdrop(settings, currentWallpaperFile) }
                                        )
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.layout_spacing)) {
                                    ValueRow(title = stringResource(R.string.layout_edit_spacing), value = stringResource(R.string.layout_edit_spacing_hint), accent = accent, onClick = onOpenLayoutEditMode)
                                }
                                SettingsSectionCard(stringResource(R.string.layout_app_list)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HomeAlignment.entries.forEach { align ->
                                            SegmentPill(align.label, settings.homeAlignment == align, accent, { onSetHomeAlignment(align) }, Modifier.weight(1f))
                                        }
                                    }
                                    SettingSliderRow(stringResource(R.string.layout_icon_size), stringResource(R.string.dp_value, settings.iconSizeDp), settings.iconSizeDp.toFloat(), 28f..48f, accent) {
                                        onSetIconSizeDp(it.roundToInt())
                                    }
                                    SettingSliderRow(stringResource(R.string.layout_name_size), stringResource(R.string.sp_value, settings.appLabelSizeSp), settings.appLabelSizeSp.toFloat(), 12f..20f, accent) {
                                        onSetAppLabelSizeSp(it.roundToInt())
                                    }
                                    SettingSliderRow(stringResource(R.string.layout_row_spacing), stringResource(R.string.dp_value, settings.appListSpacingDp), settings.appListSpacingDp.toFloat(), 0f..14f, accent) {
                                        onSetAppListSpacingDp(it.roundToInt())
                                    }
                                    SettingSliderRow(stringResource(R.string.layout_top_space), stringResource(R.string.dp_plus_value, settings.homeTopSpacerDp), settings.homeTopSpacerDp.toFloat(), 0f..140f, accent) {
                                        onSetHomeTopSpacerDp(it.roundToInt())
                                    }
                                    SettingSwitchRow(stringResource(R.string.layout_app_names), settings.showAppLabels, accent, onSetShowAppLabels)
                                    if (settings.showAppLabels || settings.homeLayoutStyle == com.glasslauncher.data.model.HomeLayoutStyle.TEXT_ONLY) {
                                        SettingSwitchRow(stringResource(R.string.layout_label_bold), settings.appLabelBold, accent, onSetAppLabelBold)
                                        SettingSwitchRow(stringResource(R.string.layout_label_caps), settings.appLabelUppercase, accent, onSetAppLabelUppercase)
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.layout_on_home)) {
                                    SettingSwitchRow(stringResource(R.string.layout_notification_previews), settings.showNotificationPreviews, accent, onSetShowNotificationPreviews)
                                    SettingSwitchRow(stringResource(R.string.layout_most_used), settings.useMostUsedApps, accent) { enabled ->
                                        if (enabled) onOpenUsageAccess()
                                        onSetUseMostUsedApps(enabled)
                                    }
                                }
                            }

                            SettingsCategory.WIDGETS -> {
                                SettingsSectionCard(stringResource(R.string.top_widget)) { TopWidgetPicker(settings, onTopWidget) }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(18.dp))
                                ) {
                                    ScaledToFit(designWidth = 380.dp, modifier = Modifier.fillMaxWidth()) {
                                        MiniHome(settings, previewApps, loadIcon, cachedIconProvider, parts = MiniHomeParts(apps = false))
                                    }
                                }
                                OptionStrip(
                                    title = stringResource(R.string.widgets_music_player),
                                    value = settings.mediaPlayerStyle.label,
                                    options = MediaPlayerStyle.entries,
                                    isSelected = { settings.mediaPlayerStyle == it },
                                    label = { it.label },
                                    onSelect = onSelectMediaStyle,
                                    accent = accent,
                                    tileWidth = 150.dp
                                ) { style ->
                                    ScaledToFit(designWidth = 380.dp, modifier = Modifier.fillMaxWidth()) {
                                        MiniHome(settings.copy(mediaPlayerStyle = style), previewApps, loadIcon, cachedIconProvider, parts = MiniHomeParts(clock = false, apps = false))
                                    }
                                }
                                SettingsSectionCard(stringResource(R.string.widgets_music_player)) {
                                    SettingSwitchRow(stringResource(R.string.widgets_hide_idle), settings.hideMediaWhenIdle, accent, onSetHideMediaWhenIdle)
                                }
                                SettingsSectionCard(stringResource(R.string.widgets_stack)) {
                                    ValueRow(title = stringResource(R.string.widgets_manage), value = stringResource(R.string.widgets_manage_hint), accent = accent) { onDismiss(); onOpenWidgetManager() }
                                    SettingSwitchRow(stringResource(R.string.widgets_glass_card), settings.mediaCardBackground, accent, onSetMediaCardBackground)
                                }
                            }

                            SettingsCategory.GESTURES -> {
                                if (!accessibilityOn) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(accent.copy(alpha = 0.14f))
                                            .border(1.dp, accent.copy(alpha = 0.40f), RoundedCornerShape(16.dp))
                                            .clickable(onClick = onOpenAccessibilitySettings)
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Lock, null, tint = accent, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(stringResource(R.string.gestures_a11y_title), fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                            Text(stringResource(R.string.gestures_a11y_hint), fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.65f))
                                        }
                                        Icon(Icons.Rounded.ChevronRight, null, tint = Color.White.copy(alpha = 0.55f), modifier = Modifier.size(18.dp))
                                    }
                                }

                                SettingsSectionCard(stringResource(R.string.gestures_empty_space)) {
                                    OptionListRow(
                                        title = stringResource(R.string.gestures_swipe_down),
                                        value = settings.swipeDownAction.label,
                                        accent = accent
                                    ) { close ->
                                        SwipeDownAction.entries.forEach { action ->
                                            OptionItem(action.label, settings.swipeDownAction == action, accent) {
                                                onSetSwipeDownAction(action); close()
                                            }
                                        }
                                    }
                                    AppOptionListRow(
                                        title = stringResource(R.string.gestures_swipe_left),
                                        noneLabel = stringResource(R.string.state_off),
                                        selectedPackage = settings.swipeLeftPackage,
                                        allApps = allApps,
                                        settings = settings,
                                        accent = accent,
                                        loadIcon = loadIcon,
                                        cachedIconProvider = cachedIconProvider,
                                        onPick = { onSetSwipeApp(true, it) }
                                    )
                                    AppOptionListRow(
                                        title = stringResource(R.string.gestures_swipe_right),
                                        noneLabel = stringResource(R.string.state_off),
                                        selectedPackage = settings.swipeRightPackage,
                                        allApps = allApps,
                                        settings = settings,
                                        accent = accent,
                                        loadIcon = loadIcon,
                                        cachedIconProvider = cachedIconProvider,
                                        onPick = { onSetSwipeApp(false, it) }
                                    )
                                    OptionListRow(
                                        title = stringResource(R.string.gestures_double_tap),
                                        value = if (settings.doubleTapToLock) stringResource(R.string.gestures_lock) else stringResource(R.string.state_off),
                                        accent = accent
                                    ) { close ->
                                        OptionItem(stringResource(R.string.gestures_lock), settings.doubleTapToLock, accent) { onSetDoubleTapToLock(true); close() }
                                        OptionItem(stringResource(R.string.state_off), !settings.doubleTapToLock, accent) { onSetDoubleTapToLock(false); close() }
                                    }
                                    StaticInfoRow(title = stringResource(R.string.gestures_hold), value = stringResource(R.string.settings_title))
                                }

                                SettingsSectionCard(stringResource(R.string.gestures_on_clock)) {
                                    AppOptionListRow(
                                        title = stringResource(R.string.gestures_tap),
                                        noneLabel = stringResource(R.string.gestures_system_clock),
                                        selectedPackage = settings.clockLaunchPackage,
                                        allApps = allApps,
                                        settings = settings,
                                        accent = accent,
                                        loadIcon = loadIcon,
                                        cachedIconProvider = cachedIconProvider,
                                        preferClockApps = true,
                                        onPick = onSetClockLaunchPackage
                                    )
                                }

                                SettingsSectionCard(stringResource(R.string.gestures_feel)) {
                                    SettingSwitchRow(stringResource(R.string.gestures_haptics), settings.hapticFeedbackEnabled, accent, onSetHapticFeedbackEnabled)
                                    SettingSwitchRow(stringResource(R.string.gestures_autohide_scrubber), settings.autoHideAlphabet, accent, onSetAutoHideAlphabet)
                                }
                            }

                            SettingsCategory.DRAWER -> {
                                SettingsSectionCard(stringResource(R.string.drawer_title)) {
                                    SettingSwitchRow(stringResource(R.string.drawer_auto_keyboard), settings.drawerAutoKeyboard, accent, onSetDrawerAutoKeyboard)
                                    SettingSwitchRow(stringResource(R.string.drawer_recent_apps), settings.drawerShowRecents, accent, onSetDrawerShowRecents)
                                    SettingSwitchRow(stringResource(R.string.drawer_web_suggestions), settings.drawerOnlineSearch, accent, onSetDrawerOnlineSearch)
                                }

                                if (hiddenApps.isNotEmpty()) {
                                    SettingsSectionCard(pluralStringResource(R.plurals.hidden_apps_title, hiddenApps.size, hiddenApps.size)) {
                                        hiddenApps.forEach { app ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onUnhideApp(app) }.padding(vertical = 6.dp, horizontal = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(app.label, fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.90f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                Text(stringResource(R.string.action_unhide), fontSize = 12.sp, fontWeight = FontWeight.Medium, color = accent)
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsCategory.SYSTEM -> {
                                SettingsSectionCard(stringResource(R.string.about_title)) {
                                    ValueRow(
                                        title = if (isCheckingUpdates) stringResource(R.string.about_checking) else stringResource(R.string.about_check),
                                        value = stringResource(R.string.about_installed, BuildConfig.VERSION_NAME),
                                        accent = accent,
                                        onClick = onCheckUpdates
                                    )
                                    ValueRow(title = stringResource(R.string.about_whats_new), value = stringResource(R.string.about_whats_new_hint), accent = accent) { onDismiss(); onOpenWhatsNew() }
                                    ValueRow(title = stringResource(R.string.about_welcome), value = stringResource(R.string.about_welcome_hint), accent = accent) { onDismiss(); onReplayIntro() }
                                }
                                SettingsSectionCard(stringResource(R.string.about_language)) {
                                    LanguageRow(accent)
                                }
                                SettingsSectionCard(stringResource(R.string.backup_title)) {
                                    ValueRow(title = stringResource(R.string.backup_export), value = stringResource(R.string.backup_export_hint), accent = accent, onClick = onExportBackup)
                                    ValueRow(title = stringResource(R.string.backup_import), value = stringResource(R.string.backup_import_hint), accent = accent, onClick = onImportBackup)
                                    ValueRow(title = stringResource(R.string.backup_reset_home), value = stringResource(R.string.backup_reset_home_hint), accent = accent, onClick = onRestoreFavorites)
                                }
                                SettingsSectionCard(stringResource(R.string.permissions_title)) {
                                    ValueRow(
                                        title = stringResource(R.string.permissions_a11y),
                                        value = if (accessibilityOn) stringResource(R.string.permissions_a11y_on) else stringResource(R.string.permissions_a11y_off),
                                        accent = accent,
                                        onClick = onOpenAccessibilitySettings
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.56f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Color.White.copy(alpha = 0.45f), modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun LiveSettingsPreviewCard(
    settings: LauncherSettings,
    previewApps: List<AppInfo>,
    currentWallpaperFile: java.io.File?,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onOpenStudio: (() -> Unit)? = null
) {
    val accent = Color(settings.palette.accentArgb)
    // Live mini Home showing your current wallpaper, layout, clock, and icons
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
            .then(if (onOpenStudio != null) Modifier.clickable(onClick = onOpenStudio) else Modifier)
    ) {
        ScaledToFit(designWidth = 380.dp, modifier = Modifier.fillMaxWidth()) {
            MiniHome(
                settings = settings,
                previewApps = previewApps,
                loadIcon = loadIcon,
                cachedIconProvider = cachedIconProvider,
                parts = MiniHomeParts(media = false),
                maxApps = 4,
                background = { LiveWallpaperBackdrop(settings, currentWallpaperFile) }
            )
        }
        if (onOpenStudio != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color(0xD90A0D16))
                    .border(0.8.dp, accent.copy(alpha = 0.65f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = stringResource(R.string.studio_open_pill),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}


@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.8.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
            color = Color.White.copy(alpha = 0.56f)
        )
        content()
    }
}

@Composable
private fun SegmentPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.07f))
            .border(1.dp, if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = Color.White.copy(alpha = if (selected) 0.98f else 0.72f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.07f))
            .border(1.dp, if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.13f), RoundedCornerShape(11.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = Color.White.copy(alpha = if (selected) 0.98f else 0.76f)
        )
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) = SettingSwitchRow(
    label = label,
    subtitle = null,
    checked = checked,
    accent = accent,
    onCheckedChange = onCheckedChange
)

@Composable
private fun SettingSwitchRow(
    label: String,
    subtitle: String?,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(label, fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.92f))
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, fontSize = 11.sp, color = Color.White.copy(alpha = 0.54f), lineHeight = 14.sp)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0A0C12),
                checkedTrackColor = accent,
                uncheckedThumbColor = Color.White.copy(alpha = 0.75f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.14f),
                uncheckedBorderColor = Color.Transparent
            )
        )
    }
}

@Composable
private fun SettingSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.88f))
            Text(valueText, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = accent)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
            )
        )
    }
}

@Composable
private fun ActionLinkRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.05f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.94f))
            Text(subtitle, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.58f))
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Color.White.copy(alpha = 0.55f), modifier = Modifier.size(18.dp))
    }
}




/** One stringResource(R.string.wall_set_photo) button that first asks where the photo goes. */
@Composable
private fun WallpaperPhotoButton(accent: Color, onPick: (home: Boolean, lock: Boolean) -> Unit) {
    var choosing by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(0.9.dp, if (choosing) accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.18f), RoundedCornerShape(13.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { choosing = !choosing }
                .padding(vertical = 11.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Rounded.PhotoLibrary, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                text = if (choosing) stringResource(R.string.wall_use_photo_for) else stringResource(R.string.wall_set_photo),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                maxLines = 1
            )
        }
        if (choosing) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SegmentPill(stringResource(R.string.screen_home), false, accent, { choosing = false; onPick(true, false) }, Modifier.weight(1f))
                SegmentPill(stringResource(R.string.screen_lock), false, accent, { choosing = false; onPick(false, true) }, Modifier.weight(1f))
                SegmentPill(stringResource(R.string.screen_both), false, accent, { choosing = false; onPick(true, true) }, Modifier.weight(1f))
            }
        }
    }
}

/** Recent wallpapers, newest first. Tap to put one back exactly as it was; hold to remove it. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun WallpaperHistoryRow(
    items: List<com.glasslauncher.data.repository.WallpaperHistoryItem>,
    accent: Color,
    onApply: (com.glasslauncher.data.repository.WallpaperHistoryItem) -> Unit,
    onDelete: (com.glasslauncher.data.repository.WallpaperHistoryItem) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.wall_recent_hint), fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f), maxLines = 1)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEachIndexed { index, item ->
                val thumbState = remember(item.file) { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
                val thumb by thumbState
                androidx.compose.runtime.LaunchedEffect(item.file) {
                    thumbState.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        runCatching {
                            val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 8 }
                            android.graphics.BitmapFactory.decodeFile(item.file.absolutePath, opts)?.asImageBitmap()
                        }.getOrNull()
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(width = 58.dp, height = 104.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(
                                if (index == 0) 1.5.dp else 1.dp,
                                if (index == 0) accent else Color.White.copy(alpha = 0.16f),
                                RoundedCornerShape(12.dp)
                            )
                            .combinedClickable(onClick = { onApply(item) }, onLongClick = { onDelete(item) })
                    ) {
                        thumb?.let {
                            androidx.compose.foundation.Image(
                                bitmap = it,
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    Text(
                        text = when {
                            index == 0 -> stringResource(R.string.wall_latest)
                            item.home && item.lock -> stringResource(R.string.screen_both)
                            item.lock -> stringResource(R.string.screen_lock)
                            else -> stringResource(R.string.screen_home)
                        },
                        fontSize = 10.5.sp,
                        color = if (index == 0) accent else Color.White.copy(alpha = 0.70f),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * The one row style for every "this gesture does…" choice: title, current value underneath,
 * chevron. Tapping opens the options right below it in the same style.
 */
@Composable
private fun OptionListRow(
    title: String,
    value: String,
    accent: Color,
    options: @Composable ColumnScope.(close: () -> Unit) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { open = !open }
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 14.sp, color = Color.White.copy(alpha = 0.94f))
                Text(value, fontSize = 12.sp, color = accent.copy(alpha = 0.90f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(
                imageVector = if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.55f),
                modifier = Modifier.size(20.dp)
            )
        }
        if (open) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.24f))
                    .heightIn(max = 260.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                options { open = false }
            }
        }
    }
}

/** A row that only states what a gesture does (no choice to make). */
@Composable
private fun StaticInfoRow(title: String, value: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(title, fontSize = 14.sp, color = Color.White.copy(alpha = 0.94f))
        Text(value, fontSize = 12.sp, color = Color.White.copy(alpha = 0.58f))
    }
}

@Composable
private fun OptionItem(
    label: String,
    selected: Boolean,
    accent: Color,
    leading: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) accent.copy(alpha = 0.20f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        leading?.invoke()
        Text(label, fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.94f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (selected) Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(16.dp))
    }
}

/** Same row as [OptionListRow], with "none" plus every app to choose from. */
@Composable
private fun AppOptionListRow(
    title: String,
    noneLabel: String,
    selectedPackage: String?,
    allApps: ImmutableList<AppInfo>,
    settings: LauncherSettings,
    accent: Color,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    onPick: (String?) -> Unit,
    preferClockApps: Boolean = false
) {
    val value = remember(selectedPackage, allApps) {
        selectedPackage?.let { pkg -> allApps.firstOrNull { it.packageName == pkg }?.label ?: pkg } ?: noneLabel
    }
    val ordered = remember(allApps, preferClockApps) {
        if (!preferClockApps) allApps
        else allApps.sortedByDescending { app ->
            val l = app.label.lowercase()
            val p = app.packageName.lowercase()
            l.contains("clock") || l.contains("alarm") || l.contains("timer") || p.contains("clock") || p.contains("alarm")
        }
    }
    OptionListRow(title = title, value = value, accent = accent) { close ->
        OptionItem(noneLabel, selectedPackage == null, accent) { onPick(null); close() }
        ordered.forEach { app ->
            OptionItem(
                label = app.label,
                selected = selectedPackage == app.packageName,
                accent = accent,
                leading = {
                    SquircleAppIcon(app, settings.iconPackPackage, loadIcon, size = 22.dp, iconFilter = settings.iconFilterStyle, iconShape = settings.iconShape, cachedIconProvider = cachedIconProvider)
                }
            ) { onPick(app.packageName); close() }
        }
    }
}


/** A tappable row with its current value underneath, opening a page or action. */
@Composable
private fun ValueRow(title: String, value: String, accent: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 14.sp, color = Color.White.copy(alpha = 0.94f))
            Text(value, fontSize = 12.sp, color = accent.copy(alpha = 0.90f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Icon(Icons.Rounded.ChevronRight, null, tint = Color.White.copy(alpha = 0.50f), modifier = Modifier.size(20.dp))
    }
}

/** Orvyn's own wallpapers. Tap one, then choose where it goes. */
@Composable
private fun BuiltInWallpaperGrid(accent: Color, onApply: (PresetArtwork, Boolean, Boolean) -> Unit) {
    var picked by remember { mutableStateOf<PresetArtwork?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        var filter by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(StudioThemeFilter.ALL) }
        ThemeMenu(filter, accent) { filter = it; picked = null }
        LOOK_PRESETS.map { it.artwork }.filter { filter.matches(it) }.chunked(3).forEach { rowArt ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowArt.forEach { art ->
                    val isPicked = picked == art
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.6f)
                            .clip(RoundedCornerShape(12.dp))
                            .border(if (isPicked) 2.dp else 1.dp, if (isPicked) accent else Color.White.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                            .clickable { picked = if (isPicked) null else art }
                    ) {
                        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                            drawPresetWallpaper(art, LOOK_PRESETS.first { it.artwork == art }.accentColor)
                        }
                        if (art in livingArt) LivingBadge(Modifier.align(Alignment.TopEnd))
                        Text(
                            art.displayName,
                            fontSize = 10.5.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))))
                                .padding(horizontal = 7.dp, vertical = 5.dp)
                        )
                    }
                }
                repeat(3 - rowArt.size) { Spacer(Modifier.weight(1f)) }
            }
            if (picked != null && picked in rowArt) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.wall_set_on, picked!!.displayName), fontSize = 12.sp, color = Color.White.copy(alpha = 0.75f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val art = picked!!
                        SegmentPill(stringResource(R.string.screen_home), false, accent, { picked = null; onApply(art, true, false) }, Modifier.weight(1f))
                        SegmentPill(stringResource(R.string.screen_lock), false, accent, { picked = null; onApply(art, false, true) }, Modifier.weight(1f))
                        SegmentPill(stringResource(R.string.screen_both), false, accent, { picked = null; onApply(art, true, true) }, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** Two-column grid of mini-Home option tiles, the same for every visual setting. */
@Composable
private fun <T> LookOptionGrid(options: List<T>, tile: @Composable (T, Modifier) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.chunked(2).forEach { rowItems ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { option -> tile(option, Modifier.weight(1f)) }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** A built-in theme applied on top of your current settings, for previews. */
private fun presetAsSettings(base: LauncherSettings, preset: LookPreset): LauncherSettings = base.copy(
    font = preset.font,
    clockStyle = preset.clockStyle,
    clockSizeScale = preset.clockSizeScale,
    clockBold = preset.clockBold,
    clockAlignment = preset.clockAlignment,
    homeAlignment = preset.homeAlignment,
    homeLayoutStyle = preset.homeLayoutStyle,
    mediaPlayerStyle = preset.mediaPlayerStyle,
    mediaCardBackground = preset.mediaCardBackground,
    iconFilterStyle = preset.iconFilter,
    iconShape = preset.iconShape,
    iconPackPackage = null,
    showAppLabels = preset.showAppLabels,
    palette = base.palette.copy(
        accentArgb = preset.accentColor.toArgb().toLong() and 0xFFFFFFFFL,
        tintArgb = preset.surfaceTintColor.toArgb().toLong() and 0xFFFFFFFFL
    )
)

/** A saved theme's wallpaper: its built-in art, its saved photo, or a color wash if it has none. */
@Composable
private fun androidx.compose.foundation.layout.BoxScope.SavedThemeBackground(path: String?, art: PresetArtwork?, themeSettings: LauncherSettings) {
    val accent = Color(themeSettings.palette.accentArgb)
    val tint = Color(themeSettings.palette.tintArgb)
    if (art != null) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) { drawPresetWallpaper(art, accent) }
        return
    }
    val photoState = remember(path) { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    val photo by photoState
    androidx.compose.runtime.LaunchedEffect(path) {
        photoState.value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            path?.let {
                runCatching {
                    val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 }
                    android.graphics.BitmapFactory.decodeFile(it, opts)?.asImageBitmap()
                }.getOrNull()
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize().background(Brush.linearGradient(listOf(lerp(tint, accent, 0.35f), tint, Color(0xFF07090D)))))
    photo?.let {
        androidx.compose.foundation.Image(
            bitmap = it,
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * One option row: a title with the current value, then a short swipeable row of small tiles.
 * Used for clock style, music player, icon style, shape and font, so they all work the same.
 */
@Composable
private fun <T> OptionStrip(
    title: String,
    value: String,
    options: List<T>,
    isSelected: (T) -> Boolean,
    label: @Composable (T) -> String,
    onSelect: (T) -> Unit,
    accent: Color,
    tileWidth: androidx.compose.ui.unit.Dp = 84.dp,
    picture: @Composable (T) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.8.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title.uppercase(), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp, color = Color.White.copy(alpha = 0.56f), modifier = Modifier.weight(1f))
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        val listState = androidx.compose.foundation.lazy.rememberLazyListState(
            initialFirstVisibleItemIndex = options.indexOfFirst(isSelected).coerceAtLeast(0)
        )
        androidx.compose.foundation.lazy.LazyRow(
            state = listState,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(options.size) { i ->
                val option = options[i]
                val selected = isSelected(option)
                Column(
                    modifier = Modifier
                        .width(tileWidth)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f))
                        .border(if (selected) 2.dp else 1.dp, if (selected) accent else Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                        .clickable { onSelect(option) }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        picture(option)
                        // Look-only picture: a tap anywhere selects this option
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelect(option) }
                        )
                    }
                    Text(label(option), fontSize = 11.sp, color = Color.White.copy(alpha = if (selected) 1f else 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** Languages Orvyn ships, by tag, with each name written in its own language. */
private val APP_LANGUAGES = listOf("en" to "English", "nl" to "Nederlands", "fr" to "Français", "de" to "Deutsch")

/**
 * Per-app language (Android 13+): "System default" follows the phone; picking one overrides it.
 * Android remembers the choice and restarts Orvyn in that language.
 */
@Composable
private fun LanguageRow(accent: Color) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val localeManager = remember { context.getSystemService(android.app.LocaleManager::class.java) }
    val current = remember { localeManager?.applicationLocales?.toLanguageTags().orEmpty() }
    val currentName = APP_LANGUAGES.firstOrNull { current.startsWith(it.first) }?.second
    val systemLabel = stringResource(R.string.about_language_system)
    OptionListRow(title = stringResource(R.string.about_language), value = currentName ?: systemLabel, accent = accent) { close ->
        OptionItem(systemLabel, currentName == null, accent) {
            localeManager?.applicationLocales = android.os.LocaleList.getEmptyLocaleList()
            close()
        }
        APP_LANGUAGES.forEach { (tag, name) ->
            OptionItem(name, currentName == name, accent) {
                localeManager?.applicationLocales = android.os.LocaleList.forLanguageTags(tag)
                close()
            }
        }
    }
}
