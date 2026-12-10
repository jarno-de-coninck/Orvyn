package com.glasslauncher.ui.settings

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
    0xFF7DD3FCL, // Ice
    0xFF38BDF8L, // Cobalt
    0xFF60A5FAL, // Indigo
    0xFFA78BFAL, // Violet
    0xFFF472B6L, // Sakura
    0xFFFF4D94L, // Synth Pink
    0xFFEF4444L, // Crimson
    0xFFFB923CL, // Solar
    0xFFFBBF24L, // Amber
    0xFF9BBC0FL, // DMG Lime
    0xFF34D399L, // Emerald
    0xFFFFFFFFL  // Pure Snow
)

private data class SettingsTabDef(val title: String, val icon: ImageVector)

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
    parallaxNeedsPhotoHint: Boolean,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    updateInfo: UpdateInfo?,
    isCheckingUpdates: Boolean,
    updateDownloadProgress: Float? = null,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onPickWallpaper: () -> Unit,
    onUseSystemWallpaper: () -> Unit,
    onUseParallaxWallpaper: () -> Unit,
    onUseStockWallpaper: () -> Unit,
    onSaveTheme: (String) -> Unit,
    onApplySavedTheme: (SavedTheme) -> Unit,
    onDeleteSavedTheme: (String) -> Unit,
    onOpenLookPreview: () -> Unit,
    onOpenLayoutEditMode: () -> Unit,
    onOpenWidgetManager: () -> Unit,
    onRestoreFavorites: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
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
    onSetClockStyle: (ClockStyle) -> Unit,
    onSetClockSizeScale: (Float) -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetShowWeatherInHeader: (Boolean) -> Unit,
    onSetWeatherPosition: (com.glasslauncher.data.model.WeatherPosition) -> Unit,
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
    onSelectIconPack: (String?) -> Unit,
    onSelectIconFilter: (IconFilterStyle) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var selectedTab by remember { mutableIntStateOf(0) }
    var isSavingTheme by remember { mutableStateOf(false) }
    var newThemeName by remember { mutableStateOf("") }
    var isPickingClockApp by remember { mutableStateOf(false) }

    val tabs = remember {
        listOf(
            SettingsTabDef("Style", Icons.Rounded.Palette),
            SettingsTabDef("Layout", Icons.Rounded.DashboardCustomize),
            SettingsTabDef("Behavior", Icons.Rounded.TouchApp),
            SettingsTabDef("System", Icons.Rounded.Settings)
        )
    }
    val accent = Color(settings.palette.accentArgb)
    val previewApps = remember(favorites) { favorites.take(3) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.46f))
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
                verticalArrangement = Arrangement.spacedBy(11.dp)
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

                // Clean Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Launcher Studio",
                            fontSize = 18.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} · Live customization",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.54f)
                        )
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

                // Update banner if available
                if (updateInfo?.isUpdateAvailable == true) {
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
                                text = "Update available · v${updateInfo.latestVersion}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = if (updateDownloadProgress != null) {
                                    "Downloading APK… ${(updateDownloadProgress * 100).roundToInt()}%"
                                } else {
                                    "Tap to install directly in-app"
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

                // Icon-badged 4-Tab Pill Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    tabs.forEachIndexed { idx, tab ->
                        val active = selectedTab == idx
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(13.dp))
                                .background(if (active) accent.copy(alpha = 0.24f) else Color.Transparent)
                                .border(
                                    width = if (active) 0.9.dp else 0.dp,
                                    color = if (active) accent.copy(alpha = 0.55f) else Color.Transparent,
                                    shape = RoundedCornerShape(13.dp)
                                )
                                .clickable { selectedTab = idx }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (active) accent else Color.White.copy(alpha = 0.54f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = tab.title,
                                fontSize = 11.5.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = Color.White.copy(alpha = if (active) 0.98f else 0.62f),
                                maxLines = 1
                            )
                        }
                    }
                }

                // Scrollable Content Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> { // STYLE: Live Preview, 16 Presets Studio, Saved Themes, Wallpaper, Accent & Glass, Typography
                            LiveSettingsPreviewCard(
                                settings = settings,
                                previewApps = previewApps,
                                cachedIconProvider = cachedIconProvider,
                                loadIcon = loadIcon
                            )

                            // Hero CTA: 16-Preset Themes Studio
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(accent.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f))
                                        )
                                    )
                                    .border(1.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(18.dp))
                                    .clickable(onClick = onOpenLookPreview)
                                    .padding(horizontal = 14.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(accent.copy(alpha = 0.30f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Themes & Presets Studio",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "16 full-screen themes with live previews & wallpapers",
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // My Saved Themes
                            SettingsSectionCard("My Saved Themes") {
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
                                                Text(
                                                    text = "Name (e.g. Night Ride)…",
                                                    fontSize = 13.sp,
                                                    color = Color.White.copy(alpha = 0.42f)
                                                )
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
                                        Text(
                                            text = "Save Current Theme + Wallpaper",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                    }
                                }

                                if (savedThemes.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        savedThemes.forEach { theme ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color.White.copy(alpha = 0.06f))
                                                    .border(0.7.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                                                    .clickable { onApplySavedTheme(theme) }
                                                    .padding(horizontal = 11.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(theme.paletteAccentArgb))
                                                            .border(1.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                                                    )
                                                    Text(
                                                        text = theme.name,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Color.White.copy(alpha = 0.94f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Text("Apply", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = accent)
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Delete",
                                                        tint = Color.White.copy(alpha = 0.45f),
                                                        modifier = Modifier
                                                            .size(15.dp)
                                                            .clickable { onDeleteSavedTheme(theme.id) }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Wallpaper
                            SettingsSectionCard("Wallpaper & Depth") {
                                val isThemeWallpaper = settings.wallpaperFilePath?.startsWith("__THEME__:") == true
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SegmentPill("Default", settings.wallpaperFilePath.isNullOrBlank(), accent, onUseSystemWallpaper, Modifier.weight(1f))
                                    SegmentPill(
                                        "Parallax",
                                        !settings.wallpaperFilePath.isNullOrBlank() && settings.wallpaperFilePath != "__STOCK__" && !isThemeWallpaper,
                                        accent,
                                        onUseParallaxWallpaper,
                                        Modifier.weight(1f)
                                    )
                                    SegmentPill("Dark", settings.wallpaperFilePath == "__STOCK__", accent, onUseStockWallpaper, Modifier.weight(1f))
                                }
                                if (parallaxNeedsPhotoHint) {
                                    Text(
                                        text = "Android 14 restricts reading the system wallpaper directly — tap below once to import your photo for full 3D parallax.",
                                        fontSize = 11.5.sp,
                                        color = accent.copy(alpha = 0.92f)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(Color.White.copy(alpha = 0.09f))
                                        .border(0.9.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(13.dp))
                                        .clickable(onClick = onPickWallpaper)
                                        .padding(vertical = 9.dp, horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.PhotoLibrary, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(7.dp))
                                    Text("Select New Wallpaper Photo", fontSize = 12.5.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.94f))
                                }
                                SettingSwitchRow("3D Gyroscope Parallax", settings.parallaxEnabled, accent, onSetParallax)
                                if (settings.parallaxEnabled) {
                                    SettingSliderRow("Parallax Depth", "${(settings.parallaxIntensity * 100).roundToInt()}%", settings.parallaxIntensity, 0.4f..1.8f, accent, onSetParallaxIntensity)
                                }
                                SettingSliderRow("Wallpaper Dim", "${(settings.wallpaperDimAlpha * 100).roundToInt()}%", settings.wallpaperDimAlpha, 0f..0.55f, accent) {
                                    onUpdateGlassStyle(null, null, null, it, null)
                                }
                            }

                            // Accent & Liquid Glass Material
                            SettingsSectionCard("Accent & Glass Material") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                                ) {
                                    ACCENT_SWATCHES.forEach { argb ->
                                        val isSelected = settings.palette.accentArgb == argb
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(Color(argb))
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 1.dp,
                                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.25f),
                                                    shape = CircleShape
                                                )
                                                .clickable { onSetAccentColor(argb) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isSelected) {
                                                Icon(Icons.Rounded.Check, null, tint = Color(0xFF0A0C12), modifier = Modifier.size(15.dp))
                                            }
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SegmentPill("Crystal", settings.glassTintAlpha <= 0.11f, accent, {
                                        onUpdateGlassStyle(10f, 0.08f, 0.62f, null, null)
                                    }, Modifier.weight(1f))
                                    SegmentPill("Smoked", settings.glassTintAlpha in 0.12f..0.20f, accent, {
                                        onUpdateGlassStyle(16f, 0.16f, 0.48f, null, null)
                                    }, Modifier.weight(1f))
                                    SegmentPill("Obsidian", settings.glassTintAlpha > 0.20f, accent, {
                                        onUpdateGlassStyle(22f, 0.26f, 0.34f, null, null)
                                    }, Modifier.weight(1f))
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

                            // Visual Typography Cards
                            SettingsSectionCard("Typography") {
                                val fonts = LauncherFont.entries
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    fonts.chunked(2).forEach { rowFonts ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            rowFonts.forEach { fontOption ->
                                                val selected = settings.font == fontOption
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(13.dp))
                                                        .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                                        .border(
                                                            1.dp,
                                                            if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f),
                                                            RoundedCornerShape(13.dp)
                                                        )
                                                        .clickable { onSelectFont(fontOption) }
                                                        .padding(horizontal = 11.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = "Aa",
                                                        fontSize = 18.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontFamily = fontOption.toFontFamily(),
                                                        color = if (selected) accent else Color.White.copy(alpha = 0.86f)
                                                    )
                                                    Text(
                                                        text = fontOption.displayName,
                                                        fontSize = 11.5.sp,
                                                        fontFamily = fontOption.toFontFamily(),
                                                        color = Color.White.copy(alpha = if (selected) 0.98f else 0.74f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            if (rowFonts.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        1 -> { // LAYOUT: Live Preview, Visual Clock Cards, Icon Shape & Style Cards, Home Alignment & Reachability
                            LiveSettingsPreviewCard(
                                settings = settings,
                                previewApps = previewApps,
                                cachedIconProvider = cachedIconProvider,
                                loadIcon = loadIcon
                            )

                            // Visual 2x3 Clock Style Preview Cards
                            SettingsSectionCard("Clock & Header") {
                                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                    ClockStyle.entries.chunked(3).forEach { rowStyles ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                                        ) {
                                            rowStyles.forEach { style ->
                                                val selected = settings.clockStyle == style
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                                        .border(
                                                            1.dp,
                                                            if (selected) accent.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.12f),
                                                            RoundedCornerShape(14.dp)
                                                        )
                                                        .clickable { onSetClockStyle(style) }
                                                        .padding(vertical = 10.dp, horizontal = 6.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier.height(28.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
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
                                                    Text(
                                                        text = style.displayName,
                                                        fontSize = 10.5.sp,
                                                        color = Color.White.copy(alpha = if (selected) 0.98f else 0.68f)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                if (settings.clockStyle != ClockStyle.HIDDEN) {
                                    SettingSliderRow("Clock Size", "${(settings.clockSizeScale * 100).roundToInt()}%", settings.clockSizeScale, 0.75f..1.35f, accent, onSetClockSizeScale)
                                    SettingSwitchRow("24-Hour Format", settings.use24HourClock, accent, onSetUse24HourClock)
                                }
                                SettingSwitchRow("Show Date", settings.showDateInHeader, accent, onSetShowDateInHeader)
                                SettingSwitchRow("Show Live Weather & Rain", settings.showWeatherInHeader, accent, onSetShowWeatherInHeader)
                                if (settings.showWeatherInHeader) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        com.glasslauncher.data.model.WeatherPosition.entries.forEach { pos ->
                                            SegmentPill(pos.displayName, settings.weatherPosition == pos, accent, { onSetWeatherPosition(pos) }, Modifier.weight(1f))
                                        }
                                    }
                                }
                                SettingSwitchRow("Show Next Calendar Event", settings.calendarPillEnabled, accent, onSetCalendarPillEnabled)
                                SettingSwitchRow("Show Next Alarm", settings.showNextAlarm, accent, onSetShowNextAlarm)
                                SettingSwitchRow("Show System Status Bar", settings.showStatusBar, accent, onSetShowStatusBar)
                            }

                            // Visual Icon Shape & Style Cards
                            SettingsSectionCard("Icons") {
                                Text("Shape", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    IconShapeStyle.entries.forEach { shapeOption ->
                                        val selected = settings.iconShape == shapeOption
                                        Column(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
                                                .border(
                                                    1.dp,
                                                    if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f),
                                                    RoundedCornerShape(14.dp)
                                                )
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
                                                    .border(
                                                        1.dp,
                                                        if (selected) accent else Color.White.copy(alpha = 0.50f),
                                                        shapeOption.toComposeShape()
                                                    )
                                            )
                                            Text(shapeOption.displayName, fontSize = 10.sp, color = Color.White.copy(alpha = if (selected) 0.98f else 0.70f))
                                        }
                                    }
                                }

                                Text("Built-In Style", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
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
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChipPill("Built-In Engine", settings.iconPackPackage == null, accent) { onSelectIconPack(null) }
                                    installedIconPacks.forEach { pack ->
                                        FilterChipPill(pack.label, settings.iconPackPackage == pack.packageName, accent) {
                                            onSelectIconPack(pack.packageName)
                                        }
                                    }
                                }
                            }

                            // Home List Alignment, Direct Drag Spacing Editor & Density
                            SettingsSectionCard("Home Spacing & Reachability") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(accent.copy(alpha = 0.16f))
                                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .clickable(onClick = onOpenLayoutEditMode)
                                        .padding(horizontal = 13.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Edit Home Spacing (Drag Live)",
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Drag Clock, Widget & Apps directly with live rulers",
                                            fontSize = 11.sp,
                                            color = Color.White.copy(alpha = 0.70f)
                                        )
                                    }
                                    Icon(Icons.Rounded.ChevronRight, null, tint = accent, modifier = Modifier.size(19.dp))
                                }
                                Text("Alignment", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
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

                        2 -> { // BEHAVIOR: Widgets & Media, Gestures, Home & App Drawer, Hidden Apps
                            SettingsSectionCard("Widgets & Media") {
                                ActionLinkRow(
                                    title = "Manage Widget Stack",
                                    subtitle = "Layer built-in cards & Android widgets",
                                    onClick = { onDismiss(); onOpenWidgetManager() }
                                )
                                Text("Media Player Style", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MediaPlayerStyle.entries.forEach { style ->
                                        SegmentPill(style.displayName, settings.mediaPlayerStyle == style, accent, { onSelectMediaStyle(style) }, Modifier.weight(1f))
                                    }
                                }
                                SettingSwitchRow("Hide Media Player When Idle", settings.hideMediaWhenIdle, accent, onSetHideMediaWhenIdle)
                            }

                            SettingsSectionCard("Gestures") {
                                Text("Swipe Down on Home", fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SwipeDownAction.entries.forEach { action ->
                                        SegmentPill(action.displayName, settings.swipeDownAction == action, accent, { onSetSwipeDownAction(action) }, Modifier.weight(1f))
                                    }
                                }
                                SettingSwitchRow("Double-Tap Empty Space to Lock", settings.doubleTapToLock, accent, onSetDoubleTapToLock)
                                SettingSwitchRow("Auto-Hide Alphabet Scrubber", settings.autoHideAlphabet, accent, onSetAutoHideAlphabet)
                                SettingSwitchRow("Haptic Feedback", settings.hapticFeedbackEnabled, accent, onSetHapticFeedbackEnabled)
                            }

                            SettingsSectionCard("Home & App Drawer") {
                                SettingSwitchRow("Inline Notification Previews", settings.showNotificationPreviews, accent, onSetShowNotificationPreviews)
                                SettingSwitchRow("Most Used Apps on Home", settings.useMostUsedApps, accent) { enabled ->
                                    if (enabled) onOpenUsageAccess()
                                    onSetUseMostUsedApps(enabled)
                                }
                                SettingSwitchRow("Auto-Open Keyboard in Drawer", settings.drawerAutoKeyboard, accent, onSetDrawerAutoKeyboard)
                                SettingSwitchRow("Show Recent Apps in Drawer", settings.drawerShowRecents, accent, onSetDrawerShowRecents)
                                SettingSwitchRow("Online Suggestions & Knowledge Cards", settings.drawerOnlineSearch, accent, onSetDrawerOnlineSearch)

                                val activeClockLabel = remember(settings.clockLaunchPackage, allApps) {
                                    settings.clockLaunchPackage?.let { pkg ->
                                        allApps.firstOrNull { it.packageName == pkg }?.label ?: pkg
                                    } ?: "System Default Clock"
                                }
                                ActionLinkRow(
                                    title = "Clock Tap App",
                                    subtitle = activeClockLabel,
                                    onClick = { isPickingClockApp = !isPickingClockApp }
                                )
                                if (isPickingClockApp) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.Black.copy(alpha = 0.24f))
                                            .padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(if (settings.clockLaunchPackage == null) accent.copy(alpha = 0.22f) else Color.Transparent)
                                                .clickable {
                                                    onSetClockLaunchPackage(null)
                                                    isPickingClockApp = false
                                                }
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("System Default Clock", fontSize = 12.5.sp, color = Color.White)
                                            if (settings.clockLaunchPackage == null) {
                                                Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(15.dp))
                                            }
                                        }
                                        val sortedClockCandidates = remember(allApps) {
                                            allApps.sortedByDescending { app ->
                                                val l = app.label.lowercase()
                                                val p = app.packageName.lowercase()
                                                l.contains("clock") || l.contains("alarm") || l.contains("timer") || l.contains("sleep") ||
                                                    p.contains("clock") || p.contains("alarm")
                                            }
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = 220.dp)
                                                .verticalScroll(rememberScrollState()),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                        sortedClockCandidates.forEach { app ->
                                            val isSelected = settings.clockLaunchPackage == app.packageName
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(9.dp))
                                                    .background(if (isSelected) accent.copy(alpha = 0.22f) else Color.Transparent)
                                                    .clickable {
                                                        onSetClockLaunchPackage(app.packageName)
                                                        isPickingClockApp = false
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    SquircleAppIcon(
                                                        app = app,
                                                        iconPackKey = settings.iconPackPackage,
                                                        loadIcon = loadIcon,
                                                        size = 22.dp,
                                                        iconFilter = settings.iconFilterStyle,
                                                        iconShape = settings.iconShape,
                                                        cachedIconProvider = cachedIconProvider
                                                    )
                                                    Text(
                                                        text = app.label,
                                                        fontSize = 12.5.sp,
                                                        color = Color.White.copy(alpha = 0.92f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                if (isSelected) {
                                                    Icon(Icons.Rounded.Check, null, tint = accent, modifier = Modifier.size(15.dp))
                                                }
                                            }
                                        }
                                        }
                                    }
                                }
                            }

                            if (hiddenApps.isNotEmpty()) {
                                SettingsSectionCard("Hidden Apps (${hiddenApps.size})") {
                                    hiddenApps.forEach { app ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onUnhideApp(app) }
                                                .padding(vertical = 6.dp, horizontal = 4.dp),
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

                        else -> { // SYSTEM
                            SettingsSectionCard("Backup & Restore") {
                                ActionLinkRow("Export Backup (.json)", "Save favorites, folders & appearance", onExportBackup)
                                ActionLinkRow("Import Backup", "Restore from a saved backup file", onImportBackup)
                                ActionLinkRow("Reset Starter Favorites", "Restore default apps on Home", onRestoreFavorites)
                            }
                            SettingsSectionCard("System & Permissions") {
                                ActionLinkRow("Accessibility Service", "Enables swipe-down notifications & double-tap lock", onOpenAccessibilitySettings)
                            }
                            SettingsSectionCard("Updates & About") {
                                ActionLinkRow(
                                    title = if (isCheckingUpdates) "Checking GitHub Releases…" else "Check for Updates",
                                    subtitle = "Installed: v${BuildConfig.VERSION_NAME}",
                                    onClick = onCheckUpdates
                                )
                                ActionLinkRow("What's New (Changelog)", "See recent features & fixes") { onDismiss(); onOpenWhatsNew() }
                                ActionLinkRow("Replay Welcome Guide", "Re-run setup & permissions walkthrough") { onDismiss(); onReplayIntro() }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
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
            Canvas(modifier = Modifier.matchParentSize()) {
                drawPresetWallpaper(themeArtwork, accent)
            }
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(settings.palette.tintArgb).copy(alpha = 0.90f),
                                accent.copy(alpha = 0.20f),
                                Color(0xFF0A0D14)
                            )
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
            // Live Header preview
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

            // Live App Rows preview (respects real icon size, shape, filter, alignment & labels!)
            val rowAlign = when (settings.homeAlignment) {
                HomeAlignment.LEFT -> Arrangement.Start
                HomeAlignment.CENTER -> Arrangement.Center
                HomeAlignment.RIGHT -> Arrangement.End
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically
            ) {
                previewApps.forEach { app ->
                    Row(
                        modifier = if (settings.homeAlignment == HomeAlignment.CENTER) Modifier.weight(1f) else Modifier,
                        horizontalArrangement = rowAlign,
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
            .border(
                1.dp,
                if (selected) accent.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.13f),
                RoundedCornerShape(16.dp)
            )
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
            .border(
                1.dp,
                if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.12f),
                RoundedCornerShape(12.dp)
            )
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
            .border(
                1.dp,
                if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.13f),
                RoundedCornerShape(11.dp)
            )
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
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            color = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.weight(1f)
        )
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
