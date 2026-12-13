package com.glasslauncher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SwipeDown
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.SwipeUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet

@Composable
fun OnboardingOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    allApps: ImmutableList<AppInfo>,
    favoriteKeys: ImmutableSet<String>,
    hasCalendarPermission: Boolean,
    hasContactsPermission: Boolean,
    hasNotificationAccess: Boolean,
    hasAccessibilityEnabled: Boolean,
    hasUsageStatsPermission: Boolean,
    hasLocationPermission: Boolean,
    isDefaultLauncher: Boolean,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onToggleFavorite: (AppInfo) -> Unit,
    onSetUseMostUsedApps: (Boolean) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onPickWallpaper: () -> Unit,
    onRequestCalendar: () -> Unit,
    onRequestContacts: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenUsageAccess: () -> Unit,
    onRefreshPermissions: () -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 4

    // Never allow the soft keyboard to pop up during onboarding
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        focusManager.clearFocus(force = true)
        keyboardController?.hide()
        onRefreshPermissions()
    }

    BackHandler {
        if (step > 0) step-- else onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = 30.dp,
            blurRadius = 22.dp,
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = 0.28f,
            specularAlpha = settings.specularBorderAlpha,
            tiltXProvider = tiltXProvider,
            tiltYProvider = tiltYProvider,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(totalSteps) { idx ->
                            Box(
                                modifier = Modifier
                                    .height(5.dp)
                                    .width(if (idx == step) 20.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = if (idx == step) 0.92f else 0.26f))
                            )
                        }
                    }
                    Text(
                        text = "Skip",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onFinish)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                AnimatedContent(targetState = step, label = "onboardingStep") { current ->
                    when (current) {
                        0 -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Welcome to Orvyn",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "A minimal, one-handed launcher built around frosted Liquid Glass, 16 full-screen themes, 3D parallax, live spacing controls, and instant search.",
                                color = Color.White.copy(alpha = 0.74f),
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            OnboardingActionTile(
                                icon = Icons.Rounded.Home,
                                title = if (isDefaultLauncher) "Default Launcher Active" else "Set as Default Launcher",
                                subtitle = if (isDefaultLauncher) "Orvyn is set as your Home app" else "Tap to make Orvyn your default Home screen",
                                done = isDefaultLauncher,
                                onClick = onSetDefaultLauncher
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.Image,
                                title = "Change your wallpaper",
                                subtitle = "Optional. Orvyn uses your Android wallpaper. A photo picked here is set as it",
                                done = false,
                                onClick = onPickWallpaper
                            )
                        }

                        1 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Choose Your Home Apps",
                                color = Color.White,
                                fontSize = 19.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            // Toggle between manual Favorites and dynamic Most Used Apps
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(Color.White.copy(alpha = 0.10f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Use Most Used Apps",
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "Automatically show your top 7 weekly apps",
                                        color = Color.White.copy(alpha = 0.60f),
                                        fontSize = 11.sp
                                    )
                                }
                                Switch(
                                    checked = settings.useMostUsedApps,
                                    onCheckedChange = { enabled ->
                                        onSetUseMostUsedApps(enabled)
                                        if (enabled && !hasUsageStatsPermission) {
                                            onOpenUsageAccess()
                                        }
                                    }
                                )
                            }

                            if (!settings.useMostUsedApps) {
                                Text(
                                    text = "Tap apps to pin on Home (${favoriteKeys.size} selected)",
                                    color = Color.White.copy(alpha = 0.64f),
                                    fontSize = 12.sp
                                )
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 260.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    items(allApps, key = { it.componentKey }) { app ->
                                        val selected = app.componentKey in favoriteKeys
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(
                                                    Color.White.copy(alpha = if (selected) 0.16f else 0.05f)
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (selected) Color(0xFF7DD3FC).copy(alpha = 0.5f) else Color.Transparent,
                                                    shape = RoundedCornerShape(13.dp)
                                                )
                                                .clickable { onToggleFavorite(app) }
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            SquircleAppIcon(
                                                app = app,
                                                iconPackKey = settings.iconPackPackage,
                                                loadIcon = loadIcon,
                                                size = 30.dp,
                                                iconFilter = settings.iconFilterStyle,
                                                iconShape = settings.iconShape,
                                                cachedIconProvider = cachedIconProvider
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = app.label,
                                                color = Color.White,
                                                fontSize = 14.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color(0xFF7DD3FC),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(
                                text = "Gestures & Studio Tools",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.SwipeUp,
                                title = "Swipe up anywhere",
                                subtitle = "App Drawer, instant math/units/currency, contacts & quick toggles"
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.SwipeRight,
                                title = "Swipe right on an app",
                                subtitle = "Pop-up folders, app shortcuts & swipeable inline notifications"
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.SwipeDown,
                                title = "Swipe down anywhere",
                                subtitle = "Notification shade, Search, or Lock (customizable in Settings)"
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.Lock,
                                title = "Hold or double-tap empty space",
                                subtitle = "Hold to open Settings, double-tap to lock. Hold and drag the music disc to scrub"
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.TouchApp,
                                title = "Long-press any app",
                                subtitle = "Rename, change the icon, hide or uninstall. Keep holding and drag to reorder"
                            )
                        }

                        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Optional Permissions",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Tap any item to enable it now. Nothing is tracked.",
                                color = Color.White.copy(alpha = 0.64f),
                                fontSize = 12.sp
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.CalendarMonth,
                                title = if (hasCalendarPermission) "Calendar Connected" else "Calendar Access",
                                subtitle = "Upcoming classes/meetings & room locations under the date",
                                done = hasCalendarPermission,
                                onClick = onRequestCalendar
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.Contacts,
                                title = if (hasContactsPermission) "Contacts Connected" else "Contacts Access",
                                subtitle = "1-tap Call & WhatsApp search inside the App Drawer",
                                done = hasContactsPermission,
                                onClick = onRequestContacts
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.LocationOn,
                                title = if (hasLocationPermission) "Location Connected" else "Approximate Location",
                                subtitle = "Accurate weather, even on a VPN. Rounded to about 1 km, or set a fixed city in Settings",
                                done = hasLocationPermission,
                                onClick = onRequestLocation
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.NotificationsActive,
                                title = if (hasNotificationAccess) "Notification Access On" else "Notification Access",
                                subtitle = "Live vinyl media controls & inline quick-reply",
                                done = hasNotificationAccess,
                                onClick = onOpenNotificationAccess
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.AccessibilityNew,
                                title = if (hasAccessibilityEnabled) "Accessibility On" else "Accessibility Service",
                                subtitle = "Swipe-down notification shade & double-tap to lock",
                                done = hasAccessibilityEnabled,
                                onClick = onOpenAccessibility
                            )
                            if (settings.useMostUsedApps) {
                                OnboardingActionTile(
                                    icon = Icons.Rounded.AutoGraph,
                                    title = if (hasUsageStatsPermission) "Usage Access On" else "Usage Access",
                                    subtitle = "Powers Most Used Apps home screen mode",
                                    done = hasUsageStatsPermission,
                                    onClick = onOpenUsageAccess
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 0) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable { step-- }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Back", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(if (step > 0) 1.6f else 1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.94f))
                            .clickable {
                                if (step < totalSteps - 1) step++ else onFinish()
                            }
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (step < totalSteps - 1) "Continue" else "Get Started",
                            color = Color(0xFF0A0C12),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GestureTipRow(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(19.dp))
        Column {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color.White.copy(alpha = 0.64f), fontSize = 11.sp)
        }
    }
}

@Composable
private fun OnboardingActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    done: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = if (done) 0.14f else 0.09f))
            .border(
                width = 1.dp,
                color = if (done) Color(0xFF86EFAC).copy(alpha = 0.42f) else Color.Transparent,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (done) Icons.Rounded.Check else icon,
            contentDescription = null,
            tint = if (done) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.90f),
            modifier = Modifier.size(19.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color.White.copy(alpha = 0.62f), fontSize = 11.sp)
        }
    }
}
