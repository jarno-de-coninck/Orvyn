package com.glasslauncher.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.BuildConfig
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconPackInfo
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.repository.UpdateInfo
import com.glasslauncher.ui.glass.LiquidGlassSurface
import com.glasslauncher.ui.theme.toFontFamily
import dev.chrisbanes.haze.HazeState
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.roundToInt

@Composable
fun LauncherSettingsSheet(
    hazeState: HazeState,
    settings: LauncherSettings,
    installedIconPacks: ImmutableList<IconPackInfo>,
    hiddenApps: ImmutableList<AppInfo>,
    updateInfo: UpdateInfo?,
    isCheckingUpdates: Boolean,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onPickWallpaper: () -> Unit,
    onUseSystemWallpaper: () -> Unit,
    onUseParallaxWallpaper: () -> Unit,
    onUseStockWallpaper: () -> Unit,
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
    onApplyLookPreset: (Float, Float, Float, Float, LauncherFont) -> Unit,
    onUpdateGlassStyle: (
        blurDp: Float?,
        tintAlpha: Float?,
        specularAlpha: Float?,
        wallpaperDim: Float?,
        widgetHeightDp: Int?
    ) -> Unit,
    onSetParallax: (Boolean) -> Unit,
    onSetAutoHideAlphabet: (Boolean) -> Unit,
    onSelectFont: (LauncherFont) -> Unit,
    onSelectMediaStyle: (MediaPlayerStyle) -> Unit,
    onSelectIconPack: (String?) -> Unit,
    onSelectIconFilter: (IconFilterStyle) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Look", "Widgets", "Apps", "Gestures")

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
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = 30.dp,
            blurRadius = (settings.glassBlurRadiusDp + 10f).coerceAtMost(26f).dp,
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = (settings.glassTintAlpha + 0.18f).coerceAtMost(0.46f),
            specularAlpha = settings.specularBorderAlpha,
            tiltXProvider = tiltXProvider,
            tiltYProvider = tiltYProvider,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 600.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Bottom-sheet drag handle (swipe down to dismiss)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            var draggedY = 0f
                            detectVerticalDragGestures(
                                onDragStart = { draggedY = 0f },
                                onVerticalDrag = { _, dragAmount ->
                                    draggedY += dragAmount
                                },
                                onDragEnd = {
                                    if (draggedY > 60f) onDismiss()
                                }
                            )
                        }
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.30f))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GlassLauncher",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Subtle Update Available Banner (visible on any tab when a newer GitHub Release exists)
                if (updateInfo?.isUpdateAvailable == true) {
                    val downloadUrl = updateInfo.apkDownloadUrl ?: updateInfo.releasePageUrl
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF0284C7).copy(alpha = 0.28f))
                            .border(
                                width = 1.dp,
                                color = Color(0xFF7DD3FC).copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { onDownloadUpdate(downloadUrl) }
                            .padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Update available · v${updateInfo.latestVersion}",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = "Tap to download the latest APK",
                                fontSize = 11.5.sp,
                                color = Color(0xFFBAE6FD)
                            )
                        }
                        Text(
                            text = "Update",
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

                // Segmented Liquid Glass pill tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = Color.White.copy(alpha = if (active) 0.98f else 0.62f)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        0 -> { // Look
                            // Featured Live Home Screen Preview Studio CTA
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.24f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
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
                                            .background(Color(settings.palette.accentArgb).copy(alpha = 0.25f)),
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
                                            text = "Look Presets · Live Preview",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Swipe full home screen previews with your wallpaper & apps",
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.65f)
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.72f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            SettingsGroupCard {
                                Text(
                                    text = "Wallpaper",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                val isThemeWallpaper = settings.wallpaperFilePath?.startsWith("__THEME__:") == true
                                OptionRow(
                                    label = "Default Wallpaper",
                                    selected = settings.wallpaperFilePath.isNullOrBlank(),
                                    onClick = onUseSystemWallpaper
                                )
                                OptionRow(
                                    label = "Parallax Wallpaper",
                                    selected = !settings.wallpaperFilePath.isNullOrBlank() &&
                                        settings.wallpaperFilePath != "__STOCK__" &&
                                        !isThemeWallpaper,
                                    onClick = onUseParallaxWallpaper
                                )
                                OptionRow(
                                    label = "Built-In Dark Backdrop",
                                    selected = settings.wallpaperFilePath == "__STOCK__",
                                    onClick = onUseStockWallpaper
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .border(
                                            width = 1.dp,
                                            color = Color.White.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable(onClick = onPickWallpaper)
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Select New Wallpaper Photo",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White.copy(alpha = 0.94f)
                                    )
                                }
                            }

                            SettingsGroupCard {
                                Text(
                                    text = "Font",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                LauncherFont.entries.forEach { fontOption ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectFont(fontOption) }
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = settings.font == fontOption,
                                            onClick = { onSelectFont(fontOption) }
                                        )
                                        Text(
                                            text = fontOption.displayName,
                                            fontSize = 15.sp,
                                            fontFamily = fontOption.toFontFamily(),
                                            color = Color.White.copy(alpha = 0.94f)
                                        )
                                    }
                                }
                            }

                            SettingsGroupCard {
                                SettingSliderRow(
                                    label = "Glass Blur",
                                    valueText = "${settings.glassBlurRadiusDp.roundToInt()} dp",
                                    value = settings.glassBlurRadiusDp,
                                    range = 4f..28f,
                                    onChange = { onUpdateGlassStyle(it, null, null, null, null) }
                                )
                                SettingSliderRow(
                                    label = "Glass Tint",
                                    valueText = String.format("%.2f", settings.glassTintAlpha),
                                    value = settings.glassTintAlpha,
                                    range = 0.04f..0.36f,
                                    onChange = { onUpdateGlassStyle(null, it, null, null, null) }
                                )
                                SettingSliderRow(
                                    label = "Specular Edge",
                                    valueText = String.format("%.2f", settings.specularBorderAlpha),
                                    value = settings.specularBorderAlpha,
                                    range = 0.15f..0.85f,
                                    onChange = { onUpdateGlassStyle(null, null, it, null, null) }
                                )
                                SettingSliderRow(
                                    label = "Wallpaper Dim",
                                    valueText = "${(settings.wallpaperDimAlpha * 100).roundToInt()}%",
                                    value = settings.wallpaperDimAlpha,
                                    range = 0f..0.60f,
                                    onChange = { onUpdateGlassStyle(null, null, null, it, null) }
                                )
                            }
                        }

                        1 -> { // Widgets
                            SettingsActionCard(
                                title = "Manage Widget Stack",
                                subtitle = "Layer Android widgets, reorder, or remove",
                                onClick = {
                                    onDismiss()
                                    onOpenWidgetManager()
                                }
                            )
                            SettingsGroupCard {
                                SettingSliderRow(
                                    label = "Widget Card Height",
                                    valueText = "${settings.widgetStackHeightDp} dp",
                                    value = settings.widgetStackHeightDp.toFloat(),
                                    range = 84f..148f,
                                    onChange = { onUpdateGlassStyle(null, null, null, null, it.roundToInt()) }
                                )
                            }
                            SettingsGroupCard {
                                Text(
                                    text = "Media Player Preset",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                MediaPlayerStyle.entries.forEach { preset ->
                                    OptionRow(
                                        label = preset.displayName,
                                        selected = settings.mediaPlayerStyle == preset,
                                        onClick = { onSelectMediaStyle(preset) }
                                    )
                                }
                            }
                        }

                        2 -> { // Apps & Icons
                            SettingsGroupCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Most Used Apps on Home", fontSize = 14.sp, color = Color.White)
                                        Text(
                                            "Automatically surface your top 7 weekly apps instead of pinned favorites",
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.55f)
                                        )
                                    }
                                    Switch(
                                        checked = settings.useMostUsedApps,
                                        onCheckedChange = { enabled ->
                                            onSetUseMostUsedApps(enabled)
                                            if (enabled) onOpenUsageAccess()
                                        }
                                    )
                                }
                            }
                            SettingsActionCard(
                                title = "Reset Default Favorites",
                                subtitle = "Re-populate home favorites with your installed essentials",
                                onClick = {
                                    onRestoreFavorites()
                                    onDismiss()
                                }
                            )
                            SettingsGroupCard {
                                Text(
                                    text = "Icon Style Filter",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                IconFilterStyle.entries.forEach { style ->
                                    OptionRow(
                                        label = style.displayName,
                                        selected = settings.iconFilterStyle == style,
                                        onClick = { onSelectIconFilter(style) }
                                    )
                                }
                            }
                            SettingsGroupCard {
                                Text(
                                    text = "Icon Pack",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White.copy(alpha = 0.72f)
                                )
                                OptionRow(
                                    label = "System Default (Liquid Glass)",
                                    selected = settings.iconPackPackage == null,
                                    onClick = { onSelectIconPack(null) }
                                )
                                installedIconPacks.forEach { pack ->
                                    OptionRow(
                                        label = pack.label,
                                        selected = settings.iconPackPackage == pack.packageName,
                                        onClick = { onSelectIconPack(pack.packageName) }
                                    )
                                }
                            }
                            if (hiddenApps.isNotEmpty()) {
                                SettingsGroupCard {
                                    Text(
                                        text = "Hidden Apps",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White.copy(alpha = 0.72f)
                                    )
                                    hiddenApps.forEach { app ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onUnhideApp(app) }
                                                .padding(vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(app.label, fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f))
                                            Text("Unhide", fontSize = 12.sp, color = Color(0xFF7DD3FC))
                                        }
                                    }
                                }
                            }
                        }

                        else -> { // Gestures & Backup
                            SettingsGroupCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Gyroscope 3D Parallax", fontSize = 14.sp, color = Color.White)
                                        Text(
                                            "Subtle tilt shift & glass specular glint (~0.3%/day)",
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.55f)
                                        )
                                    }
                                    Switch(checked = settings.parallaxEnabled, onCheckedChange = onSetParallax)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Auto-Hide Alphabet", fontSize = 14.sp, color = Color.White)
                                        Text(
                                            "Only show right-edge letters while dragging",
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.55f)
                                        )
                                    }
                                    Switch(
                                        checked = settings.autoHideAlphabet,
                                        onCheckedChange = onSetAutoHideAlphabet
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Double-Tap to Lock Screen", fontSize = 14.sp, color = Color.White)
                                        Text(
                                            "Double-tap empty wallpaper space to lock (uses Accessibility)",
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.55f)
                                        )
                                    }
                                    Switch(
                                        checked = settings.doubleTapToLock,
                                        onCheckedChange = onSetDoubleTapToLock
                                    )
                                }
                            }
                            SettingsActionCard(
                                title = "Swipe-Down Notification Shade",
                                subtitle = "Enable GlassLauncher Accessibility Service",
                                onClick = onOpenAccessibilitySettings
                            )
                            SettingsActionCard(
                                title = "Save Settings (Export JSON)",
                                subtitle = "Backup glass look, favorites, folders & hidden apps",
                                onClick = onExportBackup
                            )
                            SettingsActionCard(
                                title = "Load Settings (Import JSON)",
                                subtitle = "Restore from a saved GlassLauncher backup",
                                onClick = onImportBackup
                            )
                            SettingsActionCard(
                                title = when {
                                    isCheckingUpdates -> "Checking for updates…"
                                    updateInfo?.isUpdateAvailable == true -> "Update Available · v${updateInfo.latestVersion}"
                                    else -> "Check for Updates (v${BuildConfig.VERSION_NAME})"
                                },
                                subtitle = when {
                                    updateInfo?.isUpdateAvailable == true -> "Tap to download the latest APK from GitHub Releases"
                                    updateInfo != null -> "You're on the latest release"
                                    else -> "Fetches latest release from GitHub"
                                },
                                onClick = {
                                    val url = updateInfo?.takeIf { it.isUpdateAvailable }?.let {
                                        it.apkDownloadUrl ?: it.releasePageUrl
                                    }
                                    if (url != null) onDownloadUpdate(url) else onCheckUpdates()
                                }
                            )
                            SettingsActionCard(
                                title = "Show Intro Guide",
                                subtitle = "Replay the quick setup & gestures tutorial",
                                onClick = {
                                    onDismiss()
                                    onReplayIntro()
                                }
                            )
                            SettingsActionCard(
                                title = "What's New / Changelog",
                                subtitle = "See what changed in v${BuildConfig.VERSION_NAME}",
                                onClick = {
                                    onDismiss()
                                    onOpenWhatsNew()
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.07f))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        content()
    }
}

@Composable
private fun SettingsActionCard(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.11f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.White)
        Text(subtitle, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.60f))
    }
}

@Composable
private fun SettingSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.82f))
            Text(valueText, fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.95f))
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range
        )
    }
}

@Composable
private fun OptionRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(label, fontSize = 14.sp, color = Color.White.copy(alpha = 0.92f))
    }
}
