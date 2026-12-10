package com.glasslauncher.ui.settings

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import com.glasslauncher.data.repository.SavedTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.BuildConfig
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconPackInfo
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.repository.UpdateInfo
import com.glasslauncher.ui.glass.LiquidGlassSurface
import com.glasslauncher.ui.home.toComposeShape
import com.glasslauncher.ui.theme.toFontFamily
import dev.chrisbanes.haze.HazeState
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.roundToInt

private val ACCENT_SWATCHES = listOf(
    "Ice" to 0xFF7DD3FCL,
    "Rose" to 0xFFFF4D94L,
    "Emerald" to 0xFF34D399L,
    "Amber" to 0xFFFBBF24L,
    "Violet" to 0xFFA78BFAL,
    "Crimson" to 0xFFEF4444L,
    "Lime" to 0xFF9BBC0FL,
    "Snow" to 0xFFFFFFFFL
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LauncherSettingsSheet(
    hazeState: HazeState,
    settings: LauncherSettings,
    installedIconPacks: ImmutableList<IconPackInfo>,
    hiddenApps: ImmutableList<AppInfo>,
    savedThemes: ImmutableList<SavedTheme>,
    parallaxNeedsPhotoHint: Boolean,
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
    onSetCalendarPillEnabled: (Boolean) -> Unit,
    onSetShowNextAlarm: (Boolean) -> Unit,
    onSetIconShape: (IconShapeStyle) -> Unit,
    onSetIconSizeDp: (Int) -> Unit,
    onSetAppListSpacingDp: (Int) -> Unit,
    onSetShowAppLabels: (Boolean) -> Unit,
    onSetShowNotificationPreviews: (Boolean) -> Unit,
    onSetHideMediaWhenIdle: (Boolean) -> Unit,
    onSetHapticFeedbackEnabled: (Boolean) -> Unit,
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
    val tabs = listOf("Look", "Icons", "Features", "System")
    val accent = Color(settings.palette.accentArgb)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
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
            tintAlpha = (settings.glassTintAlpha + 0.24f).coerceAtMost(0.54f),
            specularAlpha = settings.specularBorderAlpha,
            tiltXProvider = tiltXProvider,
            tiltYProvider = tiltYProvider,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .heightIn(max = 680.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Drag handle
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.30f))
                )

                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Launcher Studio",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                        Text(
                            text = "v${BuildConfig.VERSION_NAME} · Customize everything",
                            fontSize = 11.5.sp,
                            color = Color.White.copy(alpha = 0.56f)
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
                            tint = Color.White.copy(alpha = 0.86f),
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
                            .background(accent.copy(alpha = 0.20f))
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .clickable { onDownloadUpdate(downloadUrl) }
                            .padding(horizontal = 13.dp, vertical = 10.dp),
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
                                    "Tap to download & install in-app"
                                },
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }
                        Text(
                            text = if (updateDownloadProgress != null) "${(updateDownloadProgress * 100).roundToInt()}%" else "Install",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0A0C12),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.94f))
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                // 4-tab segmented control
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    tabs.forEachIndexed { idx, title ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) Color.White.copy(alpha = 0.22f) else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = Color.White.copy(alpha = if (active) 0.98f else 0.62f)
                            )
                        }
                    }
                }

                // Tab content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> { // LOOK: Presets, Wallpaper, Accent, Font, Clock, Glass
                            // Featured 16-Preset Live Studio CTA
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(accent.copy(alpha = 0.16f))
                                    .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(18.dp))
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
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(accent.copy(alpha = 0.28f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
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
                                            text = "16 distinct full-screen themes, clocks & icon looks",
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.72f)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.80f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            // My Saved Themes (snapshots current wallpaper + all settings)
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
                                                    text = "Name this theme (e.g. Night Ride)…",
                                                    fontSize = 13.sp,
                                                    color = Color.White.copy(alpha = 0.44f)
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
                                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                        ) {
                                            Text(
                                                text = "Save",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF0A0C12)
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(accent.copy(alpha = 0.14f))
                                            .border(0.9.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(13.dp))
                                            .clickable { isSavingTheme = true }
                                            .padding(vertical = 9.dp, horizontal = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(16.dp)
                                        )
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
                                                    .background(Color.White.copy(alpha = 0.07f))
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
                                                            .size(12.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(theme.paletteAccentArgb))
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
                                                    Text(
                                                        text = "Apply",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = accent
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Delete theme",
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

                            // Wallpaper selector
                            SettingsSectionCard("Wallpaper") {
                                val isThemeWallpaper = settings.wallpaperFilePath?.startsWith("__THEME__:") == true
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SegmentPill(
                                        label = "Default",
                                        selected = settings.wallpaperFilePath.isNullOrBlank(),
                                        accent = accent,
                                        onClick = onUseSystemWallpaper,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SegmentPill(
                                        label = "Parallax",
                                        selected = !settings.wallpaperFilePath.isNullOrBlank() &&
                                            settings.wallpaperFilePath != "__STOCK__" &&
                                            !isThemeWallpaper,
                                        accent = accent,
                                        onClick = onUseParallaxWallpaper,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SegmentPill(
                                        label = "Dark",
                                        selected = settings.wallpaperFilePath == "__STOCK__",
                                        accent = accent,
                                        onClick = onUseStockWallpaper,
                                        modifier = Modifier.weight(1f)
                                    )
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
                                        .background(Color.White.copy(alpha = 0.10f))
                                        .border(0.9.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(13.dp))
                                        .clickable(onClick = onPickWallpaper)
                                        .padding(vertical = 9.dp, horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.88f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(7.dp))
                                    Text(
                                        text = "Select New Wallpaper Photo",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White.copy(alpha = 0.94f)
                                    )
                                }
                                SettingSwitchRow(
                                    label = "3D Gyroscope Parallax",
                                    checked = settings.parallaxEnabled,
                                    accent = accent,
                                    onCheckedChange = onSetParallax
                                )
                                if (settings.parallaxEnabled) {
                                    SettingSliderRow(
                                        label = "Parallax Depth",
                                        valueText = "${(settings.parallaxIntensity * 100).roundToInt()}%",
                                        value = settings.parallaxIntensity,
                                        range = 0.4f..1.8f,
                                        accent = accent,
                                        onChange = onSetParallaxIntensity
                                    )
                                }
                                SettingSliderRow(
                                    label = "Wallpaper Dim",
                                    valueText = "${(settings.wallpaperDimAlpha * 100).roundToInt()}%",
                                    value = settings.wallpaperDimAlpha,
                                    range = 0f..0.55f,
                                    accent = accent,
                                    onChange = { onUpdateGlassStyle(null, null, null, it, null) }
                                )
                            }

                            // Accent color swatches
                            SettingsSectionCard("Accent Color") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    ACCENT_SWATCHES.forEach { (_, argb) ->
                                        val isSelected = settings.palette.accentArgb == argb
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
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
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0A0C12),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Clock & Header
                            SettingsSectionCard("Clock & Header") {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ClockStyle.entries.forEach { style ->
                                        FilterChipPill(
                                            label = style.displayName,
                                            selected = settings.clockStyle == style,
                                            accent = accent,
                                            onClick = { onSetClockStyle(style) }
                                        )
                                    }
                                }
                                if (settings.clockStyle != ClockStyle.HIDDEN) {
                                    SettingSliderRow(
                                        label = "Clock Size",
                                        valueText = "${(settings.clockSizeScale * 100).roundToInt()}%",
                                        value = settings.clockSizeScale,
                                        range = 0.75f..1.35f,
                                        accent = accent,
                                        onChange = onSetClockSizeScale
                                    )
                                    SettingSwitchRow(
                                        label = "24-Hour Format",
                                        checked = settings.use24HourClock,
                                        accent = accent,
                                        onCheckedChange = onSetUse24HourClock
                                    )
                                }
                                SettingSwitchRow(
                                    label = "Show Live Weather & Rain",
                                    checked = settings.showWeatherInHeader,
                                    accent = accent,
                                    onCheckedChange = onSetShowWeatherInHeader
                                )
                                SettingSwitchRow(
                                    label = "Show Next Calendar Event",
                                    checked = settings.calendarPillEnabled,
                                    accent = accent,
                                    onCheckedChange = onSetCalendarPillEnabled
                                )
                                SettingSwitchRow(
                                    label = "Show Next Alarm",
                                    checked = settings.showNextAlarm,
                                    accent = accent,
                                    onCheckedChange = onSetShowNextAlarm
                                )
                            }

                            // Typography
                            SettingsSectionCard("Typography") {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LauncherFont.entries.forEach { fontOption ->
                                        val selected = settings.font == fontOption
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(if (selected) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.07f))
                                                .border(
                                                    1.dp,
                                                    if (selected) accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f),
                                                    RoundedCornerShape(11.dp)
                                                )
                                                .clickable { onSelectFont(fontOption) }
                                                .padding(horizontal = 11.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = fontOption.displayName,
                                                fontSize = 12.5.sp,
                                                fontFamily = fontOption.toFontFamily(),
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = Color.White.copy(alpha = if (selected) 0.98f else 0.78f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Glass Tuning
                            SettingsSectionCard("Liquid Glass Tuning") {
                                SettingSliderRow(
                                    label = "Glass Blur",
                                    valueText = "${settings.glassBlurRadiusDp.roundToInt()} dp",
                                    value = settings.glassBlurRadiusDp,
                                    range = 4f..28f,
                                    accent = accent,
                                    onChange = { onUpdateGlassStyle(it, null, null, null, null) }
                                )
                                SettingSliderRow(
                                    label = "Glass Tint",
                                    valueText = "${(settings.glassTintAlpha * 100).roundToInt()}%",
                                    value = settings.glassTintAlpha,
                                    range = 0.04f..0.36f,
                                    accent = accent,
                                    onChange = { onUpdateGlassStyle(null, it, null, null, null) }
                                )
                                SettingSliderRow(
                                    label = "Specular Rim",
                                    valueText = "${(settings.specularBorderAlpha * 100).roundToInt()}%",
                                    value = settings.specularBorderAlpha,
                                    range = 0.15f..0.90f,
                                    accent = accent,
                                    onChange = { onUpdateGlassStyle(null, null, it, null, null) }
                                )
                            }
                        }

                        1 -> { // ICONS & APP LIST
                            // Icon Shape visual selector
                            SettingsSectionCard("Icon Shape") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                                    .background(Color.White.copy(alpha = 0.18f))
                                                    .border(
                                                        1.dp,
                                                        if (selected) accent else Color.White.copy(alpha = 0.50f),
                                                        shapeOption.toComposeShape()
                                                    )
                                            )
                                            Text(
                                                text = shapeOption.displayName,
                                                fontSize = 10.5.sp,
                                                color = Color.White.copy(alpha = if (selected) 0.98f else 0.70f)
                                            )
                                        }
                                    }
                                }
                            }

                            // Built-in Icon Style Filter
                            SettingsSectionCard("Built-In Icon Style") {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    IconFilterStyle.entries.forEach { style ->
                                        FilterChipPill(
                                            label = style.displayName,
                                            selected = settings.iconPackPackage == null && settings.iconFilterStyle == style,
                                            accent = accent,
                                            onClick = { onSelectIconFilter(style) }
                                        )
                                    }
                                }
                            }

                            // Third-Party Icon Packs (Icon Pack Studio, etc.)
                            SettingsSectionCard("Installed Icon Packs") {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    FilterChipPill(
                                        label = "Built-In Engine",
                                        selected = settings.iconPackPackage == null,
                                        accent = accent,
                                        onClick = { onSelectIconPack(null) }
                                    )
                                    installedIconPacks.forEach { pack ->
                                        FilterChipPill(
                                            label = pack.label,
                                            selected = settings.iconPackPackage == pack.packageName,
                                            accent = accent,
                                            onClick = { onSelectIconPack(pack.packageName) }
                                        )
                                    }
                                }
                                if (installedIconPacks.isEmpty()) {
                                    Text(
                                        text = "Install any Android icon pack (e.g. Icon Pack Studio, Whicons, Lines) to use it here.",
                                        fontSize = 11.5.sp,
                                        color = Color.White.copy(alpha = 0.55f)
                                    )
                                }
                            }

                            // Sizing & Density
                            SettingsSectionCard("Home List Layout") {
                                SettingSliderRow(
                                    label = "Icon Size",
                                    valueText = "${settings.iconSizeDp} dp",
                                    value = settings.iconSizeDp.toFloat(),
                                    range = 28f..48f,
                                    accent = accent,
                                    onChange = { onSetIconSizeDp(it.roundToInt()) }
                                )
                                SettingSliderRow(
                                    label = "Row Spacing",
                                    valueText = "${settings.appListSpacingDp} dp",
                                    value = settings.appListSpacingDp.toFloat(),
                                    range = 0f..14f,
                                    accent = accent,
                                    onChange = { onSetAppListSpacingDp(it.roundToInt()) }
                                )
                                SettingSwitchRow(
                                    label = "Show App Names",
                                    checked = settings.showAppLabels,
                                    accent = accent,
                                    onCheckedChange = onSetShowAppLabels
                                )
                            }
                        }

                        2 -> { // FEATURES: Widgets, Media, Home Behavior, Gestures, Hidden Apps
                            SettingsSectionCard("Widgets & Media") {
                                ActionLinkRow(
                                    title = "Manage Widget Stack",
                                    subtitle = "Layer built-in cards & third-party Android widgets",
                                    onClick = {
                                        onDismiss()
                                        onOpenWidgetManager()
                                    }
                                )
                                Text(
                                    text = "Media Player Style",
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.64f)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    MediaPlayerStyle.entries.forEach { style ->
                                        SegmentPill(
                                            label = style.displayName,
                                            selected = settings.mediaPlayerStyle == style,
                                            accent = accent,
                                            onClick = { onSelectMediaStyle(style) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                SettingSwitchRow(
                                    label = "Hide Media Player When Idle",
                                    checked = settings.hideMediaWhenIdle,
                                    accent = accent,
                                    onCheckedChange = onSetHideMediaWhenIdle
                                )
                            }

                            SettingsSectionCard("Home & Gestures") {
                                SettingSwitchRow(
                                    label = "Inline Notification Previews",
                                    checked = settings.showNotificationPreviews,
                                    accent = accent,
                                    onCheckedChange = onSetShowNotificationPreviews
                                )
                                SettingSwitchRow(
                                    label = "Most Used Apps Mode",
                                    checked = settings.useMostUsedApps,
                                    accent = accent,
                                    onCheckedChange = { enabled ->
                                        if (enabled) onOpenUsageAccess()
                                        onSetUseMostUsedApps(enabled)
                                    }
                                )
                                SettingSwitchRow(
                                    label = "Double-Tap Empty Space to Lock",
                                    checked = settings.doubleTapToLock,
                                    accent = accent,
                                    onCheckedChange = onSetDoubleTapToLock
                                )
                                SettingSwitchRow(
                                    label = "Auto-Hide Alphabet Scrubber",
                                    checked = settings.autoHideAlphabet,
                                    accent = accent,
                                    onCheckedChange = onSetAutoHideAlphabet
                                )
                                SettingSwitchRow(
                                    label = "Haptic Feedback",
                                    checked = settings.hapticFeedbackEnabled,
                                    accent = accent,
                                    onCheckedChange = onSetHapticFeedbackEnabled
                                )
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
                                            Text(
                                                text = app.label,
                                                fontSize = 13.5.sp,
                                                color = Color.White.copy(alpha = 0.90f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "Unhide",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = accent
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> { // SYSTEM: Backup, Permissions, Updates, Intro, Changelog
                            SettingsSectionCard("Backup & Layout") {
                                ActionLinkRow(
                                    title = "Export Settings Backup (.json)",
                                    subtitle = "Save favorites, folders & appearance",
                                    onClick = onExportBackup
                                )
                                ActionLinkRow(
                                    title = "Import Settings Backup",
                                    subtitle = "Restore from a saved backup file",
                                    onClick = onImportBackup
                                )
                                ActionLinkRow(
                                    title = "Reset Default Favorites",
                                    subtitle = "Restore starter apps on Home",
                                    onClick = onRestoreFavorites
                                )
                            }

                            SettingsSectionCard("System & Permissions") {
                                ActionLinkRow(
                                    title = "Accessibility Service",
                                    subtitle = "Enables swipe-down notifications & double-tap lock",
                                    onClick = onOpenAccessibilitySettings
                                )
                            }

                            SettingsSectionCard("Updates & About") {
                                ActionLinkRow(
                                    title = if (isCheckingUpdates) "Checking GitHub Releases…" else "Check for Updates",
                                    subtitle = "Installed: v${BuildConfig.VERSION_NAME}",
                                    onClick = onCheckUpdates
                                )
                                ActionLinkRow(
                                    title = "What's New (Changelog)",
                                    subtitle = "See recent features & fixes",
                                    onClick = {
                                        onDismiss()
                                        onOpenWhatsNew()
                                    }
                                )
                                ActionLinkRow(
                                    title = "Replay Welcome Guide",
                                    subtitle = "Re-run setup & permissions walkthrough",
                                    onClick = {
                                        onDismiss()
                                        onReplayIntro()
                                    }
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
            fontSize = 12.sp,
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
            .padding(vertical = 2.dp),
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
            Text(
                text = label,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.88f)
            )
            Text(
                text = valueText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = accent
            )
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
            Text(
                text = title,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White.copy(alpha = 0.94f)
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = Color.White.copy(alpha = 0.58f)
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.55f),
            modifier = Modifier.size(18.dp)
        )
    }
}
