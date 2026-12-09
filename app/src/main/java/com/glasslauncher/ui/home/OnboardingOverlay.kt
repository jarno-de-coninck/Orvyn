package com.glasslauncher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.SwipeDown
import androidx.compose.material.icons.rounded.SwipeRight
import androidx.compose.material.icons.rounded.SwipeUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState

@Composable
fun OnboardingOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    hasCalendarPermission: Boolean,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onPickWallpaper: () -> Unit,
    onRequestCalendar: () -> Unit,
    onRequestContacts: () -> Unit,
    onOpenNotificationAccess: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onFinish: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 3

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
            .padding(horizontal = 22.dp, vertical = 24.dp),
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
                    .padding(horizontal = 20.dp, vertical = 22.dp),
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
                                text = "Welcome to GlassLauncher",
                                color = Color.White,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "A minimal, one-handed Android launcher built around frosted glass surfaces, gyroscope parallax, and fast search. Everything stays on your device.",
                                color = Color.White.copy(alpha = 0.74f),
                                fontSize = 13.5.sp,
                                lineHeight = 19.sp
                            )
                            Spacer(Modifier.height(2.dp))
                            OnboardingActionTile(
                                icon = Icons.Rounded.Image,
                                title = "Pick your wallpaper",
                                subtitle = "Glass tints and parallax adapt automatically",
                                onClick = onPickWallpaper
                            )
                        }

                        1 -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Quick Gestures",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.SwipeUp,
                                title = "Swipe up anywhere",
                                subtitle = "Open App Drawer, instant math/units, contacts & search"
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.SwipeRight,
                                title = "Swipe right on an app",
                                subtitle = "Open pop-up folders, app shortcuts & quick-reply"
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.SwipeDown,
                                title = "Swipe down anywhere",
                                subtitle = "Pull down the Android notification shade"
                            )
                            GestureTipRow(
                                icon = Icons.Rounded.TouchApp,
                                title = "Long-press any app",
                                subtitle = "Pin, rename, reorder, or open GlassLauncher Settings"
                            )
                        }

                        else -> Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(
                                text = "Optional Permissions",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Grant only what you want — nothing is uploaded or tracked.",
                                color = Color.White.copy(alpha = 0.65f),
                                fontSize = 12.5.sp
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.CalendarMonth,
                                title = if (hasCalendarPermission) "Calendar Connected" else "Calendar Access",
                                subtitle = "Show upcoming meetings & room locations under the date",
                                done = hasCalendarPermission,
                                onClick = onRequestCalendar
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.Contacts,
                                title = "Contacts Access",
                                subtitle = "Search contacts directly in the App Drawer",
                                onClick = onRequestContacts
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.NotificationsActive,
                                title = "Notification Access",
                                subtitle = "Powers live media controls & inline quick-reply",
                                onClick = onOpenNotificationAccess
                            )
                            OnboardingActionTile(
                                icon = Icons.Rounded.AccessibilityNew,
                                title = "Accessibility Service",
                                subtitle = "Used strictly for the swipe-down notification shade gesture",
                                onClick = onOpenAccessibility
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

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
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(20.dp))
        Column {
            Text(title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color.White.copy(alpha = 0.64f), fontSize = 11.5.sp)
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
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White.copy(alpha = if (done) 0.14f else 0.09f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = if (done) Icons.Rounded.Check else icon,
            contentDescription = null,
            tint = if (done) Color(0xFF86EFAC) else Color.White.copy(alpha = 0.90f),
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Medium)
            Text(subtitle, color = Color.White.copy(alpha = 0.62f), fontSize = 11.5.sp)
        }
    }
}
