package com.glasslauncher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.R
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.repository.LiveWeatherInfo
import com.glasslauncher.ui.glass.GlassDialogCloseButton
import com.glasslauncher.ui.glass.GlassDialogTokens
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState

@Composable
fun WeatherPopupOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    weather: LiveWeatherInfo?,
    locationLabel: String,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onRefresh: () -> Unit,
    onChangeLocation: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    LaunchedEffect(Unit) { onRefresh() }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = 24 Hours, 1 = 7 Days
    val accentColor = Color(settings.palette.accentArgb)
    val w = weather ?: LiveWeatherInfo(
        condition = stringResource(R.string.weather_loading),
        rainSummary = stringResource(R.string.compact_checking)
    )
    val weatherWord = stringResource(R.string.weather_title)
    val todayWord = stringResource(R.string.weather_today)
    val weatherIcon = weatherIconForCode(w.weatherCode, w.isDay, w.isRaining)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = GlassDialogTokens.ScrimAlpha))
            // Consume all drag/pointer gestures so the background home screen can NEVER be interacted with
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent()
                    }
                }
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = GlassDialogTokens.HorizontalMargin),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = GlassDialogTokens.CornerRadius,
            blurRadius = GlassDialogTokens.blurRadius(settings),
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = GlassDialogTokens.tintAlpha(settings),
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
                    .padding(GlassDialogTokens.ContentPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top row: compact tappable location pill + refresh + close
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onChangeLocation)
                            .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = locationLabel,
                            color = Color.White.copy(alpha = 0.90f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.50f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(GlassDialogTokens.CloseButtonSize)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable(onClick = onRefresh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = Color.White.copy(alpha = 0.80f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        GlassDialogCloseButton(
                            onClick = onDismiss,
                            contentDescription = stringResource(R.string.action_close)
                        )
                    }
                }

                // Calm hero: big airy temperature paired with condition & rain note
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = w.tempC?.let { "${it}°" } ?: "--°",
                        color = Color.White,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.ExtraLight,
                        letterSpacing = (-1.5).sp
                    )
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier.weight(1f).padding(start = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = weatherIcon,
                                contentDescription = null,
                                tint = if (w.isRaining) accentColor else Color.White.copy(alpha = 0.92f),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = w.condition.ifBlank { weatherWord },
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (w.rainSummary.isNotBlank()) {
                            Text(
                                text = w.rainSummary,
                                color = if (w.isRaining) accentColor.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.58f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Whisper-quiet inline stats (no heavy nested box)
                if (w.feelsLikeC != null || w.windKmh != null || w.humidityPct != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WeatherStatMini(
                            Icons.Rounded.Thermostat,
                            (w.feelsLikeC ?: w.tempC)?.let { stringResource(R.string.weather_feels, it) } ?: "--°"
                        )
                        WeatherStatMini(
                            Icons.Rounded.Air,
                            stringResource(R.string.weather_wind_short, w.windKmh ?: 0)
                        )
                        WeatherStatMini(
                            Icons.Rounded.WaterDrop,
                            stringResource(R.string.weather_humidity, w.humidityPct ?: 0)
                        )
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.10f))

                // Soft segmented toggle: 24 Hours | 7 Days
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(stringResource(R.string.weather_24h), stringResource(R.string.weather_7d)).forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) Color.White.copy(alpha = 0.15f) else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = Color.White.copy(alpha = if (active) 0.96f else 0.56f),
                                fontSize = 12.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    // Calm 24-Hour Strip: time, temp, slim rain indicator only when relevant
                    if (w.hourly.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.05f))
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            w.hourly.forEach { pt ->
                                val showRain = pt.rainChancePct >= 15
                                val barHeightDp = if (showRain) {
                                    (6f + (pt.rainChancePct / 100f) * 32f).dp
                                } else {
                                    3.dp
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.width(36.dp)
                                ) {
                                    Text(
                                        text = pt.hourLabel,
                                        color = Color.White.copy(alpha = 0.52f),
                                        fontSize = 10.5.sp
                                    )
                                    Text(
                                        text = "${pt.tempC}°",
                                        color = Color.White.copy(alpha = 0.94f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Box(
                                        modifier = Modifier
                                            .height(40.dp)
                                            .width(6.dp),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(barHeightDp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (showRain) {
                                                        Brush.verticalGradient(
                                                            listOf(accentColor, accentColor.copy(alpha = 0.40f))
                                                        )
                                                    } else {
                                                        Brush.verticalGradient(
                                                            listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.10f))
                                                        )
                                                    }
                                                )
                                        )
                                    }
                                    Text(
                                        text = if (showRain) "${pt.rainChancePct}%" else "·",
                                        color = if (showRain) accentColor.copy(alpha = 0.90f) else Color.White.copy(alpha = 0.25f),
                                        fontSize = 10.sp,
                                        fontWeight = if (showRain) FontWeight.Medium else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Calm 7-Day Forecast
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val weekMin = w.daily.minOfOrNull { it.minTempC } ?: 0
                        val weekMax = (w.daily.maxOfOrNull { it.maxTempC } ?: 20).coerceAtLeast(weekMin + 1)
                        w.daily.forEach { day ->
                            val isWet = day.rainChancePct >= 35 || day.precipMm >= 0.5
                            val isToday = day.dayLabel == todayWord
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = day.dayLabel,
                                    color = if (isToday) Color.White else Color.White.copy(alpha = 0.84f),
                                    fontSize = 13.sp,
                                    fontWeight = if (isToday) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.width(48.dp)
                                )
                                Icon(
                                    imageVector = weatherIconForCode(day.weatherCode, true, isWet),
                                    contentDescription = null,
                                    tint = if (isWet) accentColor else Color.White.copy(alpha = 0.78f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (day.rainChancePct >= 15) "${day.rainChancePct}%" else "",
                                    color = accentColor.copy(alpha = 0.88f),
                                    fontSize = 11.sp,
                                    modifier = Modifier.width(34.dp)
                                )
                                Text(
                                    text = "${day.minTempC}°",
                                    color = Color.White.copy(alpha = 0.52f),
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(28.dp)
                                )
                                val startFrac = ((day.minTempC - weekMin).toFloat() / (weekMax - weekMin)).coerceIn(0f, 0.9f)
                                val endFrac = ((day.maxTempC - weekMin).toFloat() / (weekMax - weekMin)).coerceIn(startFrac + 0.1f, 1f)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.10f))
                                ) {
                                    Row(Modifier.fillMaxSize()) {
                                        if (startFrac > 0f) Spacer(Modifier.weight(startFrac))
                                        Box(
                                            modifier = Modifier
                                                .weight((endFrac - startFrac).coerceAtLeast(0.1f))
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(accentColor.copy(alpha = 0.85f), Color(0xFFFDE68A).copy(alpha = 0.90f))
                                                    )
                                                )
                                        )
                                        if (1f - endFrac > 0f) Spacer(Modifier.weight(1f - endFrac))
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${day.maxTempC}°",
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.width(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherStatMini(icon: ImageVector, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White.copy(alpha = 0.52f), modifier = Modifier.size(13.dp))
        Text(text = label, color = Color.White.copy(alpha = 0.72f), fontSize = 11.5.sp)
    }
}

private fun weatherIconForCode(code: Int, isDay: Boolean, isRaining: Boolean): ImageVector = when {
    code in listOf(95, 96, 99) -> Icons.Rounded.Thunderstorm
    isRaining -> Icons.Rounded.WaterDrop
    code in listOf(3, 45, 48) -> Icons.Rounded.Cloud
    isDay -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.NightsStay
}
