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

private enum class SettingsCategory(val title: String, val icon: ImageVector) {
    THEMES("Themes", Icons.Rounded.AutoAwesome),
    WALLPAPER("Wallpaper", Icons.Rounded.Wallpaper),
    CLOCK("Clock & Header", Icons.Rounded.Schedule),
    ICONS("Icons & Typography", Icons.Rounded.Apps),
    LAYOUT("Home Layout & Sizing", Icons.Rounded.DashboardCustomize),
    GLASS("Colors & Liquid Glass", Icons.Rounded.Palette),
    GESTURES("Gestures", Icons.Rounded.TouchApp),
    WIDGETS("Widgets & Media", Icons.Rounded.Widgets),
    DRAWER("Home & Drawer", Icons.Rounded.Search),
    SYSTEM("Backup, Updates & System", Icons.Rounded.Settings)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LauncherSettingsSheet(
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
    onApplyWallpaperHistory: (com.glasslauncher.data.repository.WallpaperHistoryItem) -> Unit,
    onDeleteWallpaperHistory: (com.glasslauncher.data.repository.WallpaperHistoryItem) -> Unit,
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
    onSetShowWeatherInHeader: (Boolean) -> Unit,
    onSetWeatherPosition: (WeatherPosition) -> Unit,
    onSetWeatherDetail: (com.glasslauncher.data.model.WeatherDetail) -> Unit,
    onSetSwipeApp: (Boolean, String?) -> Unit,
    onOpenWeatherLocation: () -> Unit,
    onSetClockLaunchPackage: (String?) -> Unit,
    onSetCalendarPillEnabled: (Boolean) -> Unit,
    onSetShowNextAlarm: (Boolean) -> Unit,
    onSetIconShape: (IconShapeStyle) -> Unit,
    onSetIconSizeDp: (Int) -> Unit,
    onSetAppListSpacingDp: (Int) -> Unit,
    onSetShowAppLabels: (Boolean) -> Unit,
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
    onDismiss: () -> Unit
) {
    var activeCategory by remember { mutableStateOf<SettingsCategory?>(null) }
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
    val previewApps = remember(favorites) { favorites.take(3) }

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
                                    contentDescription = "Back",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = activeCategory?.title ?: "Orvyn Settings",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (activeCategory == null) "v${BuildConfig.VERSION_NAME} · Clean studio controls" else "Tap back to return to all categories",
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
                            contentDescription = "Close",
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
                                text = "Update v${updateInfo.latestVersion} available",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = if (updateDownloadProgress != null) {
                                    "Downloading APK… ${(updateDownloadProgress * 100).roundToInt()}%"
                                } else {
                                    "Tap to download & install directly"
                                },
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Text(
                            text = if (updateDownloadProgress != null) "${(updateDownloadProgress * 100).roundToInt()}%" else "Install",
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
                                // Live Mini-Preview
                                LiveSettingsPreviewCard(
                                    settings = settings,
                                    previewApps = previewApps,
                                    cachedIconProvider = cachedIconProvider,
                                    loadIcon = loadIcon
                                )

                                // Two Hero Action Shortcuts
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(accent.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f))
                                                )
                                            )
                                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                            .clickable { activeCategory = SettingsCategory.THEMES }
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, null, tint = accent, modifier = Modifier.size(18.dp))
                                        Column {
                                            Text("Themes", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1)
                                            Text("${LOOK_PRESETS.size + savedThemes.size} themes", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.65f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                                            .clickable(onClick = onOpenLayoutEditMode)
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Rounded.DashboardCustomize, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(18.dp))
                                        Column {
                                            Text("Edit Spacing", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Drag live", fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.65f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }

                                // 7 Clean Organized Category Rows
                                val wallpaperSub = "Home and lock screen photo"
                                val iconSub = if (settings.iconPackPackage != null) {
                                    installedIconPacks.firstOrNull { it.packageName == settings.iconPackPackage }?.label ?: "Custom Icon Pack"
                                } else {
                                    "${settings.iconFilterStyle.displayName} · ${settings.iconShape.displayName}"
                                }

                                CategoryMenuRow(
                                    icon = SettingsCategory.WALLPAPER.icon,
                                    title = SettingsCategory.WALLPAPER.title,
                                    subtitle = wallpaperSub,
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.WALLPAPER }
                                )
                                CategoryMenuRow(
                                    icon = SettingsCategory.CLOCK.icon,
                                    title = SettingsCategory.CLOCK.title,
                                    subtitle = "${settings.clockStyle.displayName} · Weather ${settings.weatherPosition.displayName}",
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.CLOCK }
                                )
                                CategoryMenuRow(
                                    icon = SettingsCategory.ICONS.icon,
                                    title = SettingsCategory.ICONS.title,
                                    subtitle = "$iconSub · ${settings.font.displayName}",
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.ICONS }
                                )
                                CategoryMenuRow(
                                    icon = SettingsCategory.LAYOUT.icon,
                                    title = SettingsCategory.LAYOUT.title,
                                    subtitle = "${settings.homeAlignment.displayName} · ${settings.iconSizeDp}dp icons",
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.LAYOUT }
                                )
                                CategoryMenuRow(
                                    icon = SettingsCategory.GLASS.icon,
                                    title = SettingsCategory.GLASS.title,
                                    subtitle = "Blur ${settings.glassBlurRadiusDp.roundToInt()}dp · Accent & tint",
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.GLASS }
                                )
                                CategoryMenuRow(
                                    icon = SettingsCategory.GESTURES.icon,
                                    title = SettingsCategory.GESTURES.title,
                                    subtitle = "Swipe down: ${settings.swipeDownAction.displayName}",
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.GESTURES }
                                )
                                CategoryMenuRow(
                                    icon = SettingsCategory.WIDGETS.icon,
                                    title = SettingsCategory.WIDGETS.title,
                                    subtitle = settings.mediaPlayerStyle.displayName,
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.WIDGETS }
                                )
                                CategoryMenuRow(
                                    icon = SettingsCategory.DRAWER.icon,
                                    title = SettingsCategory.DRAWER.title,
                                    subtitle = if (hiddenApps.isEmpty()) "Search, recents, previews" else "Search, recents · ${hiddenApps.size} hidden",
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.DRAWER }
                                )
                                CategoryMenuRow(
                                    icon = SettingsCategory.SYSTEM.icon,
                                    title = SettingsCategory.SYSTEM.title,
                                    subtitle = "v${BuildConfig.VERSION_NAME} · Backup, Updates & Permissions",
                                    accent = accent,
                                    onClick = { activeCategory = SettingsCategory.SYSTEM }
                                )
                            }

                            SettingsCategory.THEMES -> {
                                SettingsSectionCard("Orvyn Themes") {
                                    Text(
                                        text = "Tap a theme to preview it full screen before applying.",
                                        fontSize = 11.5.sp,
                                        color = Color.White.copy(alpha = 0.60f)
                                    )
                                    LOOK_PRESETS.withIndex().chunked(2).forEach { rowItems ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            rowItems.forEach { (index, preset) ->
                                                ThemePreviewTile(
                                                    name = preset.name,
                                                    subtitle = preset.tagline,
                                                    accent = preset.accentColor,
                                                    font = preset.font,
                                                    clockStyle = preset.clockStyle,
                                                    iconFilter = preset.iconFilter,
                                                    iconShape = preset.iconShape,
                                                    showLabels = preset.showAppLabels,
                                                    previewApps = previewApps,
                                                    iconPackKey = null,
                                                    loadIcon = loadIcon,
                                                    cachedIconProvider = cachedIconProvider,
                                                    onClick = { onOpenLookPreviewAt(index) },
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                                        drawPresetWallpaper(preset.artwork, preset.accentColor)
                                                    }
                                                }
                                            }
                                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                                SettingsSectionCard("Your Themes") {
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
                                                    Text("Name (e.g. Night Ride)…", fontSize = 13.sp, color = Color.White.copy(alpha = 0.42f))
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
                                                Text("Save", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0A0C12))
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
                                            Text("Save Current Look + Wallpaper", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                        }
                                    }

                                    if (savedThemes.isNotEmpty()) {
                                        savedThemes.chunked(2).forEach { rowThemes ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                rowThemes.forEach { theme ->
                                                    val themeAccent = Color(theme.paletteAccentArgb)
                                                    val themeTint = Color(theme.paletteTintArgb)
                                                    val art = theme.wallpaperPath
                                                        ?.takeIf { it.startsWith("__THEME__:") }
                                                        ?.let { runCatching { PresetArtwork.valueOf(it.removePrefix("__THEME__:")) }.getOrNull() }
                                                    ThemePreviewTile(
                                                        name = theme.name,
                                                        subtitle = "Tap to apply",
                                                        accent = themeAccent,
                                                        font = runCatching { LauncherFont.valueOf(theme.font) }.getOrDefault(LauncherFont.INTER),
                                                        clockStyle = runCatching { ClockStyle.valueOf(theme.clockStyle) }.getOrDefault(ClockStyle.MINIMAL_LIGHT),
                                                        iconFilter = runCatching { IconFilterStyle.valueOf(theme.iconFilterStyle) }.getOrDefault(IconFilterStyle.GLASS),
                                                        iconShape = runCatching { com.glasslauncher.data.model.IconShapeStyle.valueOf(theme.iconShape) }.getOrDefault(com.glasslauncher.data.model.IconShapeStyle.PEBBLE),
                                                        showLabels = theme.showAppLabels,
                                                        previewApps = previewApps,
                                                        iconPackKey = theme.iconPackPackage,
                                                        loadIcon = loadIcon,
                                                        cachedIconProvider = cachedIconProvider,
                                                        onClick = { onApplySavedTheme(theme) },
                                                        onDelete = { onDeleteSavedTheme(theme.id) },
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        if (art != null) {
                                                            androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                                                                drawPresetWallpaper(art, themeAccent)
                                                            }
                                                        } else {
                                                            val wallThumb by androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, theme.wallpaperPath) {
                                                                value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                                    theme.wallpaperPath?.let { path ->
                                                                        runCatching {
                                                                            val opts = android.graphics.BitmapFactory.Options().apply { inSampleSize = 6 }
                                                                            android.graphics.BitmapFactory.decodeFile(path, opts)?.asImageBitmap()
                                                                        }.getOrNull()
                                                                    }
                                                                }
                                                            }
                                                            Box(
                                                                modifier = Modifier
                                                                    .fillMaxSize()
                                                                    .background(
                                                                        Brush.linearGradient(
                                                                            listOf(lerp(themeTint, themeAccent, 0.35f), themeTint, Color(0xFF07090D))
                                                                        )
                                                                    )
                                                            ) {
                                                                wallThumb?.let {
                                                                    androidx.compose.foundation.Image(
                                                                        bitmap = it,
                                                                        contentDescription = null,
                                                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                                        modifier = Modifier.fillMaxSize()
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                if (rowThemes.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsCategory.WALLPAPER -> {
                                SettingsSectionCard("Wallpaper") {
                                    Text(
                                        text = "Orvyn always shows your Android wallpaper. A photo or theme you pick here is set as your Android wallpaper.",
                                        fontSize = 11.5.sp,
                                        color = Color.White.copy(alpha = 0.62f)
                                    )
                                    WallpaperPhotoButton(accent = accent, onPick = onPickWallpaperPhoto)
                                    if (wallpaperHistory.isNotEmpty()) {
                                        WallpaperHistoryRow(
                                            items = wallpaperHistory,
                                            accent = accent,
                                            onApply = onApplyWallpaperHistory,
                                            onDelete = onDeleteWallpaperHistory
                                        )
                                    }
                                    SettingSwitchRow("3D Gyroscope Parallax", settings.parallaxEnabled, accent, onSetParallax)
                                    if (settings.parallaxEnabled) {
                                        SettingSliderRow("Parallax Depth", "${(settings.parallaxIntensity * 100).roundToInt()}%", settings.parallaxIntensity, 0.4f..1.8f, accent, onSetParallaxIntensity)
                                    }
                                    SettingSliderRow("Wallpaper Dim", "${(settings.wallpaperDimAlpha * 100).roundToInt()}%", settings.wallpaperDimAlpha, 0f..0.55f, accent) {
                                        onUpdateGlassStyle(null, null, null, it, null)
                                    }
                                }
                            }

                            SettingsCategory.CLOCK -> {
                                LiveSettingsPreviewCard(settings, previewApps, cachedIconProvider, loadIcon)
                                SettingsSectionCard("Clock Style") {
                                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                        ClockStyle.entries.chunked(3).forEach { rowStyles ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                                rowStyles.forEach { style ->
                                                    val selected = settings.clockStyle == style
                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(14.dp))
                                                            .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                                            .border(1.dp, if (selected) accent.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                                            .clickable { onSetClockStyle(style) }
                                                            .padding(vertical = 10.dp, horizontal = 6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Box(modifier = Modifier.height(28.dp), contentAlignment = Alignment.Center) {
                                                            when (style) {
                                                                ClockStyle.MINIMAL_LIGHT -> Text("01:40", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Light)
                                                                ClockStyle.BOLD_MODERN -> Text("01:40", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                                                ClockStyle.STACKED_VERTICAL -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                    Text("01", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 11.sp)
                                                                    Text("40", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Light, lineHeight = 11.sp)
                                                                }
                                                                ClockStyle.MONO_TECH -> Text("01:40", color = accent, fontSize = 14.sp, fontFamily = FontFamily.Monospace)
                                                                ClockStyle.CLASSIC_SERIF -> Text("01:40", color = Color.White, fontSize = 16.sp, fontFamily = FontFamily.Serif)
                                                                ClockStyle.HIDDEN -> Text("—", color = Color.White.copy(alpha = 0.45f), fontSize = 16.sp)
                                                            }
                                                        }
                                                        Text(style.displayName, fontSize = 10.5.sp, color = Color.White.copy(alpha = if (selected) 0.98f else 0.68f))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    if (settings.clockStyle != ClockStyle.HIDDEN) {
                                        SettingSliderRow("Clock Size", "${(settings.clockSizeScale * 100).roundToInt()}%", settings.clockSizeScale, 0.75f..1.35f, accent, onSetClockSizeScale)
                                        SettingSwitchRow("24-Hour Format", settings.use24HourClock, accent, onSetUse24HourClock)
                                    }
                                }
                                SettingsSectionCard("Header Elements") {
                                    SettingSwitchRow("Show Date", settings.showDateInHeader, accent, onSetShowDateInHeader)
                                    SettingSwitchRow("Show Live Weather & Rain", settings.showWeatherInHeader, accent, onSetShowWeatherInHeader)
                                    if (settings.showWeatherInHeader) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            WeatherPosition.entries.forEach { pos ->
                                                SegmentPill(pos.displayName, settings.weatherPosition == pos, accent, { onSetWeatherPosition(pos) }, Modifier.weight(1f))
                                            }
                                        }
                                        Text("Next to the Temperature", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            com.glasslauncher.data.model.WeatherDetail.entries.forEach { d ->
                                                SegmentPill(d.displayName, settings.weatherDetail == d, accent, { onSetWeatherDetail(d) }, Modifier.weight(1f))
                                            }
                                        }
                                        CategoryMenuRow(
                                            icon = Icons.Rounded.LocationOn,
                                            title = "Weather Location",
                                            subtitle = settings.weatherCityName ?: "Automatic",
                                            accent = accent,
                                            onClick = onOpenWeatherLocation
                                        )
                                    }
                                    SettingSwitchRow("Show Next Calendar Event", settings.calendarPillEnabled, accent, onSetCalendarPillEnabled)
                                    SettingSwitchRow("Show Next Alarm", settings.showNextAlarm, accent, onSetShowNextAlarm)
                                    SettingSwitchRow("Show System Status Bar", settings.showStatusBar, accent, onSetShowStatusBar)
                                }
                            }

                            SettingsCategory.ICONS -> {
                                LiveSettingsPreviewCard(settings, previewApps, cachedIconProvider, loadIcon)
                                SettingsSectionCard("Icon Shape & Built-In Style") {
                                    Text("Shape", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        IconShapeStyle.entries.forEach { shapeOption ->
                                            val selected = settings.iconShape == shapeOption
                                            Column(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                                    .border(1.dp, if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(14.dp))
                                                    .clickable { onSetIconShape(shapeOption) }
                                                    .padding(horizontal = 11.dp, vertical = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(26.dp)
                                                        .clip(shapeOption.toComposeShape())
                                                        .background(Color.White.copy(alpha = 0.16f))
                                                        .border(1.dp, if (selected) accent else Color.White.copy(alpha = 0.50f), shapeOption.toComposeShape())
                                                )
                                                Text(shapeOption.displayName, fontSize = 10.sp, color = Color.White.copy(alpha = if (selected) 0.98f else 0.70f))
                                            }
                                        }
                                    }

                                    Text("Built-In Style", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IconFilterStyle.entries.forEach { style ->
                                            val selected = settings.iconPackPackage == null && settings.iconFilterStyle == style
                                            IconFilterPreviewTile(
                                                style = style,
                                                iconShape = settings.iconShape,
                                                previewApps = previewApps,
                                                cachedIconProvider = cachedIconProvider,
                                                loadIcon = loadIcon,
                                                selected = selected,
                                                accent = accent,
                                                onClick = { onSelectIconFilter(style) }
                                            )
                                        }
                                    }

                                    Text("Installed Icon Packs", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChipPill("Built-In Engine", settings.iconPackPackage == null, accent) { onSelectIconPack(null) }
                                        installedIconPacks.forEach { pack ->
                                            FilterChipPill(pack.label, settings.iconPackPackage == pack.packageName, accent) {
                                                onSelectIconPack(pack.packageName)
                                            }
                                        }
                                    }
                                }

                                SettingsSectionCard("Typography") {
                                    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                        LauncherFont.entries.chunked(2).forEach { rowFonts ->
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                                                rowFonts.forEach { fontOption ->
                                                    val selected = settings.font == fontOption
                                                    Row(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .clip(RoundedCornerShape(13.dp))
                                                            .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                                            .border(1.dp, if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(13.dp))
                                                            .clickable { onSelectFont(fontOption) }
                                                            .padding(horizontal = 11.dp, vertical = 9.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Text("Aa", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontOption.toFontFamily(), color = if (selected) accent else Color.White.copy(alpha = 0.86f))
                                                        Text(fontOption.displayName, fontSize = 11.5.sp, fontFamily = fontOption.toFontFamily(), color = Color.White.copy(alpha = if (selected) 0.98f else 0.74f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                }
                                                if (rowFonts.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsCategory.LAYOUT -> {
                                LiveSettingsPreviewCard(settings, previewApps, cachedIconProvider, loadIcon)
                                SettingsSectionCard("Direct Spacing Editor") {
                                    ActionLinkRow(
                                        title = "Edit Home Spacing Live (Drag ↕)",
                                        subtitle = "Drag Clock, Widget & Apps directly on your Home screen",
                                        onClick = onOpenLayoutEditMode
                                    )
                                }
                                SettingsSectionCard("Alignment & Sizing") {
                                    Text("Alignment", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        HomeAlignment.entries.forEach { align ->
                                            SegmentPill(align.displayName, settings.homeAlignment == align, accent, { onSetHomeAlignment(align) }, Modifier.weight(1f))
                                        }
                                    }
                                    SettingSliderRow("Thumb Reach Offset", "+${settings.homeTopSpacerDp} dp", settings.homeTopSpacerDp.toFloat(), 0f..140f, accent) {
                                        onSetHomeTopSpacerDp(it.roundToInt())
                                    }
                                    SettingSliderRow("Icon Size", "${settings.iconSizeDp} dp", settings.iconSizeDp.toFloat(), 28f..48f, accent) {
                                        onSetIconSizeDp(it.roundToInt())
                                    }
                                    SettingSliderRow("Label Size", "${settings.appLabelSizeSp} sp", settings.appLabelSizeSp.toFloat(), 12f..20f, accent) {
                                        onSetAppLabelSizeSp(it.roundToInt())
                                    }
                                    SettingSliderRow("Row Spacing", "${settings.appListSpacingDp} dp", settings.appListSpacingDp.toFloat(), 0f..14f, accent) {
                                        onSetAppListSpacingDp(it.roundToInt())
                                    }
                                    SettingSwitchRow("Show App Names", settings.showAppLabels, accent, onSetShowAppLabels)
                                }
                            }

                            SettingsCategory.GLASS -> {
                                LiveSettingsPreviewCard(settings, previewApps, cachedIconProvider, loadIcon)
                                SettingsSectionCard("Accent Color") {
                                    SettingSwitchRow("Colors from Wallpaper", settings.autoWallpaperColors, accent, onSetAutoWallpaperColors)
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        ACCENT_SWATCHES.forEach { argb ->
                                            val isSelected = settings.palette.accentArgb == argb
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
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
                                SettingsSectionCard("Liquid Glass Material") {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        SegmentPill("Crystal", settings.glassTintAlpha <= 0.11f, accent, { onUpdateGlassStyle(10f, 0.08f, 0.62f, null, null) }, Modifier.weight(1f))
                                        SegmentPill("Smoked", settings.glassTintAlpha in 0.12f..0.20f, accent, { onUpdateGlassStyle(16f, 0.16f, 0.48f, null, null) }, Modifier.weight(1f))
                                        SegmentPill("Obsidian", settings.glassTintAlpha > 0.20f, accent, { onUpdateGlassStyle(22f, 0.26f, 0.34f, null, null) }, Modifier.weight(1f))
                                    }
                                    SettingSliderRow("Glass Blur", "${settings.glassBlurRadiusDp.roundToInt()} dp", settings.glassBlurRadiusDp, 4f..28f, accent) {
                                        onUpdateGlassStyle(it, null, null, null, null)
                                    }
                                    SettingSliderRow("Glass Tint", "${(settings.glassTintAlpha * 100).roundToInt()}%", settings.glassTintAlpha, 0.04f..0.36f, accent) {
                                        onUpdateGlassStyle(null, it, null, null, null)
                                    }
                                    SettingSliderRow("Specular Rim", "${(settings.specularBorderAlpha * 100).roundToInt()}%", settings.specularBorderAlpha, 0.15f..0.90f, accent) {
                                        onUpdateGlassStyle(null, null, it, null, null)
                                    }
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
                                            Text("Turn on Orvyn in Accessibility", fontSize = 13.5.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                            Text("Needed for any gesture set to Lock", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.65f))
                                        }
                                        Icon(Icons.Rounded.ChevronRight, null, tint = Color.White.copy(alpha = 0.55f), modifier = Modifier.size(18.dp))
                                    }
                                }

                                SettingsSectionCard("On Empty Home Space") {
                                    OptionListRow(
                                        title = "Swipe down",
                                        value = settings.swipeDownAction.displayName,
                                        accent = accent
                                    ) { close ->
                                        SwipeDownAction.entries.forEach { action ->
                                            OptionItem(action.displayName, settings.swipeDownAction == action, accent) {
                                                onSetSwipeDownAction(action); close()
                                            }
                                        }
                                    }
                                    AppOptionListRow(
                                        title = "Swipe left",
                                        noneLabel = "Off",
                                        selectedPackage = settings.swipeLeftPackage,
                                        allApps = allApps,
                                        settings = settings,
                                        accent = accent,
                                        loadIcon = loadIcon,
                                        cachedIconProvider = cachedIconProvider,
                                        onPick = { onSetSwipeApp(true, it) }
                                    )
                                    AppOptionListRow(
                                        title = "Swipe right",
                                        noneLabel = "Off",
                                        selectedPackage = settings.swipeRightPackage,
                                        allApps = allApps,
                                        settings = settings,
                                        accent = accent,
                                        loadIcon = loadIcon,
                                        cachedIconProvider = cachedIconProvider,
                                        onPick = { onSetSwipeApp(false, it) }
                                    )
                                    OptionListRow(
                                        title = "Double-tap",
                                        value = if (settings.doubleTapToLock) "Lock" else "Off",
                                        accent = accent
                                    ) { close ->
                                        OptionItem("Lock", settings.doubleTapToLock, accent) { onSetDoubleTapToLock(true); close() }
                                        OptionItem("Off", !settings.doubleTapToLock, accent) { onSetDoubleTapToLock(false); close() }
                                    }
                                    StaticInfoRow(title = "Hold", value = "Settings")
                                }

                                SettingsSectionCard("On the Clock") {
                                    AppOptionListRow(
                                        title = "Tap",
                                        noneLabel = "System clock",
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

                                SettingsSectionCard("Feel") {
                                    SettingSwitchRow("Haptic feedback", settings.hapticFeedbackEnabled, accent, onSetHapticFeedbackEnabled)
                                    SettingSwitchRow("Auto-hide alphabet scrubber", settings.autoHideAlphabet, accent, onSetAutoHideAlphabet)
                                }
                            }

                            SettingsCategory.WIDGETS -> {
                                SettingsSectionCard("Music Player") {
                                    MediaStyleCarousel(
                                        selected = settings.mediaPlayerStyle,
                                        showCard = settings.mediaCardBackground,
                                        accent = accent,
                                        onSelect = onSelectMediaStyle
                                    )
                                    SettingSwitchRow("Hide when nothing is playing", settings.hideMediaWhenIdle, accent, onSetHideMediaWhenIdle)
                                }
                                SettingsSectionCard("Widget Stack") {
                                    ActionLinkRow("Manage widgets", "Add, order or remove cards and Android widgets") { onDismiss(); onOpenWidgetManager() }
                                    SettingSwitchRow("Glass card behind widgets", settings.mediaCardBackground, accent, onSetMediaCardBackground)
                                }
                            }

                            SettingsCategory.DRAWER -> {
                                SettingsSectionCard("Home") {
                                    SettingSwitchRow("Notification previews", settings.showNotificationPreviews, accent, onSetShowNotificationPreviews)
                                    SettingSwitchRow("Most used apps", settings.useMostUsedApps, accent) { enabled ->
                                        if (enabled) onOpenUsageAccess()
                                        onSetUseMostUsedApps(enabled)
                                    }
                                }
                                SettingsSectionCard("App Drawer") {
                                    SettingSwitchRow("Open keyboard automatically", settings.drawerAutoKeyboard, accent, onSetDrawerAutoKeyboard)
                                    SettingSwitchRow("Recent apps", settings.drawerShowRecents, accent, onSetDrawerShowRecents)
                                    SettingSwitchRow("Web suggestions", settings.drawerOnlineSearch, accent, onSetDrawerOnlineSearch)
                                }

                                if (hiddenApps.isNotEmpty()) {
                                    SettingsSectionCard("Hidden Apps (${hiddenApps.size})") {
                                        hiddenApps.forEach { app ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onUnhideApp(app) }.padding(vertical = 6.dp, horizontal = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(app.label, fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.90f), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                Text("Unhide", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = accent)
                                            }
                                        }
                                    }
                                }
                            }

                            SettingsCategory.SYSTEM -> {
                                SettingsSectionCard("Updates & About") {
                                    ActionLinkRow(
                                        title = if (isCheckingUpdates) "Checking GitHub Releases…" else "Check for Updates",
                                        subtitle = "Installed: v${BuildConfig.VERSION_NAME}",
                                        onClick = onCheckUpdates
                                    )
                                    ActionLinkRow("What's New (Changelog)", "See recent features & fixes") { onDismiss(); onOpenWhatsNew() }
                                    ActionLinkRow("Replay Welcome Guide", "Re-run setup & permissions walkthrough") { onDismiss(); onReplayIntro() }
                                }
                                SettingsSectionCard("Backup & Restore") {
                                    ActionLinkRow("Export Backup (.json)", "Save favorites, folders & appearance", onExportBackup)
                                    ActionLinkRow("Import Backup", "Restore from a saved backup file", onImportBackup)
                                    ActionLinkRow("Reset Starter Favorites", "Restore default apps on Home", onRestoreFavorites)
                                }
                                SettingsSectionCard("Permissions") {
                                    ActionLinkRow("Accessibility Service", "Enables swipe-down notifications & double-tap lock", onOpenAccessibilitySettings)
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
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.8.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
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
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?
) {
    val accent = Color(settings.palette.accentArgb)
    val fontFamily = settings.font.toFontFamily()
    val themeArtwork = settings.wallpaperFilePath
        ?.takeIf { it.startsWith("__THEME__:") }
        ?.removePrefix("__THEME__:")
        ?.let { runCatching { PresetArtwork.valueOf(it) }.getOrNull() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
    ) {
        if (themeArtwork != null) {
            Canvas(modifier = Modifier.matchParentSize()) { drawPresetWallpaper(themeArtwork, accent) }
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(settings.palette.tintArgb).copy(alpha = 0.90f), accent.copy(alpha = 0.20f), Color(0xFF0A0D14))
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = (settings.wallpaperDimAlpha + 0.14f).coerceIn(0.14f, 0.55f)))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (settings.clockStyle != ClockStyle.HIDDEN) {
                        val clockText = if (settings.use24HourClock) "21:40" else "9:40"
                        val scale = settings.clockSizeScale.coerceIn(0.75f, 1.35f)
                        when (settings.clockStyle) {
                            ClockStyle.STACKED_VERTICAL -> Column(verticalArrangement = Arrangement.spacedBy((-4).dp)) {
                                Text("21", color = Color.White, fontSize = (16f * scale).sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily, lineHeight = (16f * scale).sp)
                                Text("40", color = accent, fontSize = (16f * scale).sp, fontWeight = FontWeight.Light, fontFamily = fontFamily, lineHeight = (16f * scale).sp)
                            }
                            ClockStyle.BOLD_MODERN -> Text(clockText, color = Color.White, fontSize = (24f * scale).sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily)
                            ClockStyle.MONO_TECH -> Text(clockText, color = accent, fontSize = (21f * scale).sp, fontFamily = FontFamily.Monospace)
                            ClockStyle.CLASSIC_SERIF -> Text(clockText, color = Color.White, fontSize = (24f * scale).sp, fontWeight = FontWeight.Light, fontFamily = FontFamily.Serif)
                            else -> Text(clockText, color = Color.White, fontSize = (24f * scale).sp, fontWeight = FontWeight.Light, fontFamily = fontFamily)
                        }
                    }
                    if (settings.showDateInHeader) {
                        Text("Thu, 10 Dec", color = Color.White.copy(alpha = 0.76f), fontSize = 11.sp, fontFamily = fontFamily)
                    }
                }
                if (settings.showWeatherInHeader) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Rounded.Cloud, null, tint = accent, modifier = Modifier.size(13.dp))
                        Text("10°", color = Color.White.copy(alpha = 0.92f), fontSize = 13.sp, fontFamily = fontFamily)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                previewApps.forEach { app ->
                    Row(
                        modifier = if (settings.homeAlignment == HomeAlignment.CENTER) Modifier.weight(1f) else Modifier,
                        horizontalArrangement = when (settings.homeAlignment) {
                            HomeAlignment.LEFT -> Arrangement.Start
                            HomeAlignment.CENTER -> Arrangement.Center
                            HomeAlignment.RIGHT -> Arrangement.End
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val previewIconDp = (settings.iconSizeDp * 0.72f).roundToInt().coerceIn(22, 34)
                        SquircleAppIcon(
                            app = app,
                            iconPackKey = settings.iconPackPackage,
                            loadIcon = loadIcon,
                            size = previewIconDp.dp,
                            iconFilter = settings.iconFilterStyle,
                            iconShape = settings.iconShape,
                            cachedIconProvider = cachedIconProvider
                        )
                        if (settings.showAppLabels) {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = app.label,
                                color = Color.White.copy(alpha = 0.92f),
                                fontSize = (settings.appLabelSizeSp * 0.72f).sp,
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

@Composable
private fun IconFilterPreviewTile(
    style: IconFilterStyle,
    iconShape: IconShapeStyle,
    previewApps: List<AppInfo>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
            .border(1.dp, if (selected) accent.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.13f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(11.dp))
                .background(Color.Black.copy(alpha = 0.28f))
                .padding(horizontal = 7.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            previewApps.take(3).forEach { app ->
                SquircleAppIcon(
                    app = app,
                    iconPackKey = null,
                    loadIcon = loadIcon,
                    size = 28.dp,
                    iconFilter = style,
                    iconShape = iconShape,
                    cachedIconProvider = cachedIconProvider
                )
            }
        }
        Text(
            text = style.displayName,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = Color.White.copy(alpha = if (selected) 0.98f else 0.78f),
            maxLines = 1
        )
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
) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onCheckedChange(!checked) }.padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.5.sp, color = Color.White.copy(alpha = 0.92f), modifier = Modifier.weight(1f))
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

/** Swipe left/right through live previews of each music player style; the one you land on is used. */
@Composable
private fun MediaStyleCarousel(
    selected: MediaPlayerStyle,
    showCard: Boolean,
    accent: Color,
    onSelect: (MediaPlayerStyle) -> Unit
) {
    val styles = MediaPlayerStyle.entries
    val pagerState = androidx.compose.foundation.pager.rememberPagerState(
        initialPage = styles.indexOf(selected).coerceAtLeast(0)
    ) { styles.size }
    val latestOnSelect by androidx.compose.runtime.rememberUpdatedState(onSelect)
    androidx.compose.runtime.LaunchedEffect(pagerState) {
        androidx.compose.runtime.snapshotFlow { pagerState.settledPage }.collect { page ->
            styles.getOrNull(page)?.let { if (it != selected) latestOnSelect(it) }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Music Player · ${styles[pagerState.currentPage].displayName}",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.weight(1f)
            )
            Text("Swipe to change", fontSize = 11.sp, color = Color.White.copy(alpha = 0.50f))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.22f))
                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
        ) {
            androidx.compose.foundation.pager.HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { page ->
                Box(modifier = Modifier.padding(10.dp)) {
                    com.glasslauncher.ui.widgets.MediaStylePreview(
                        style = styles[page],
                        showCard = showCard,
                        accentColor = accent,
                        modifier = Modifier.fillMaxWidth()
                    )
                    // Previews are look-only: swallow taps so the sample controls stay inert
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {}
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            styles.indices.forEach { i ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(width = if (i == pagerState.currentPage) 16.dp else 5.dp, height = 5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(if (i == pagerState.currentPage) accent else Color.White.copy(alpha = 0.35f))
                )
            }
        }
    }
}


/**
 * A theme shown as a tiny Home screen: its wallpaper, clock in its font, and real app icons drawn in
 * its icon style and shape, so every part of the look is visible before you pick it.
 */
@Composable
private fun ThemePreviewTile(
    name: String,
    subtitle: String,
    accent: Color,
    font: LauncherFont,
    clockStyle: ClockStyle,
    iconFilter: IconFilterStyle,
    iconShape: com.glasslauncher.data.model.IconShapeStyle,
    showLabels: Boolean,
    previewApps: List<AppInfo>,
    iconPackKey: String?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
    background: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit
) {
    val family = font.toFontFamily()
    val clockWeight = if (clockStyle.name.contains("BOLD")) FontWeight.Bold else FontWeight.Light
    Box(
        modifier = modifier
            .aspectRatio(0.66f)
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        background()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 10.dp, end = 10.dp, top = 12.dp)
        ) {
            Text("12:45", fontFamily = family, fontWeight = clockWeight, fontSize = 24.sp, color = Color.White, maxLines = 1)
            Text("Sun 13 · 7°", fontFamily = family, fontSize = 9.sp, color = accent, maxLines = 1)
            Spacer(Modifier.height(10.dp))
            previewApps.take(3).forEach { app ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    SquircleAppIcon(
                        app = app,
                        iconPackKey = iconPackKey,
                        loadIcon = loadIcon,
                        size = 18.dp,
                        iconFilter = iconFilter,
                        iconShape = iconShape,
                        cachedIconProvider = cachedIconProvider
                    )
                    if (showLabels) {
                        Spacer(Modifier.width(6.dp))
                        Text(app.label, fontFamily = family, fontSize = 9.5.sp, color = Color.White.copy(alpha = 0.92f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        if (onDelete != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.40f))
                    .clickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, "Delete $name", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(14.dp))
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.72f))))
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** One "Set Wallpaper Photo" button that first asks where the photo goes. */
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
                text = if (choosing) "Use the photo for…" else "Set Wallpaper Photo",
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
                SegmentPill("Home", false, accent, { choosing = false; onPick(true, false) }, Modifier.weight(1f))
                SegmentPill("Lock", false, accent, { choosing = false; onPick(false, true) }, Modifier.weight(1f))
                SegmentPill("Both", false, accent, { choosing = false; onPick(true, true) }, Modifier.weight(1f))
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
        Text("Recent · tap to restore, hold to remove", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f), maxLines = 1)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEachIndexed { index, item ->
                val thumb by androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, item.file) {
                    value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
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
                            index == 0 -> "Latest"
                            item.home && item.lock -> "Both"
                            item.lock -> "Lock"
                            else -> "Home"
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
