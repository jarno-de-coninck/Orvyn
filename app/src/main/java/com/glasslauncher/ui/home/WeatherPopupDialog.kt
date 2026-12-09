package com.glasslauncher.ui.home

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.repository.LiveWeatherInfo
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState

@Composable
fun WeatherPopupOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    weather: LiveWeatherInfo?,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    LaunchedEffect(Unit) { onRefresh() }

    val w = weather ?: LiveWeatherInfo(condition = "Loading…", rainSummary = "Fetching rain forecast…")
    val weatherIcon = when {
        w.weatherCode in listOf(95, 96, 99) -> Icons.Rounded.Thunderstorm
        w.isRaining -> Icons.Rounded.WaterDrop
        w.weatherCode in listOf(3, 45, 48) -> Icons.Rounded.Cloud
        w.isDay -> Icons.Rounded.WbSunny
        else -> Icons.Rounded.NightsStay
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = 28.dp,
            blurRadius = (settings.glassBlurRadiusDp + 8f).coerceAtMost(24f).dp,
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = (settings.glassTintAlpha + 0.16f).coerceAtMost(0.44f),
            specularAlpha = settings.specularBorderAlpha,
            tiltXProvider = tiltXProvider,
            tiltYProvider = tiltYProvider,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = weatherIcon,
                            contentDescription = null,
                            tint = if (w.isRaining) Color(0xFF7DD3FC) else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = buildString {
                                    append(w.condition.ifBlank { "Weather" })
                                    if (w.city.isNotBlank()) append(" · ${w.city}")
                                },
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = w.rainSummary,
                                color = Color(0xFFBAE6FD),
                                fontSize = 12.sp
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = w.tempC?.let { "${it}°" } ?: "--°",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Light
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = Color.White.copy(alpha = 0.80f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "NEXT 6 HOURS · RAIN FORECAST",
                    color = Color.White.copy(alpha = 0.48f),
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(12.dp))

                if (w.hourly.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        w.hourly.forEach { pt ->
                            val barHeightDp = (8f + (pt.rainChancePct / 100f) * 62f).dp
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${pt.rainChancePct}%",
                                    color = if (pt.rainChancePct >= 40) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.62f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Box(
                                    modifier = Modifier
                                        .height(72.dp)
                                        .width(14.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(barHeightDp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(
                                                if (pt.rainChancePct >= 30) {
                                                    Brush.verticalGradient(
                                                        listOf(Color(0xFF38BDF8), Color(0xFF0284C7).copy(alpha = 0.65f))
                                                    )
                                                } else {
                                                    Brush.verticalGradient(
                                                        listOf(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.12f))
                                                    )
                                                }
                                            )
                                    )
                                }
                                Text(
                                    text = "${pt.tempC}°",
                                    color = Color.White.copy(alpha = 0.90f),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = pt.hourLabel,
                                    color = Color.White.copy(alpha = 0.56f),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
