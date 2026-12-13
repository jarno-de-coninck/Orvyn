package com.glasslauncher.ui.home

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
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
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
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
    val w = weather ?: LiveWeatherInfo(condition = stringResource(R.string.weather_loading), rainSummary = stringResource(R.string.compact_checking))
    val weatherWord = stringResource(R.string.weather_title)
    val todayWord = stringResource(R.string.weather_today)
    val weatherIcon = weatherIconForCode(w.weatherCode, w.isDay, w.isRaining)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.46f))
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
            .padding(horizontal = 22.dp),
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
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(
                            imageVector = weatherIcon,
                            contentDescription = null,
                            tint = if (w.isRaining) accentColor else Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = buildString {
                                    append(w.condition.ifBlank { weatherWord })
                                    if (w.city.isNotBlank()) append(" · ${w.city}")
                                },
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = w.rainSummary,
                                color = accentColor.copy(alpha = 0.92f),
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
                                contentDescription = stringResource(R.string.action_close),
                                tint = Color.White.copy(alpha = 0.80f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .clickable(onClick = onChangeLocation)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = locationLabel,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = stringResource(R.string.weather_change),
                        color = accentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Feels-like · Wind · Humidity strip
                if (w.feelsLikeC != null || w.windKmh != null || w.humidityPct != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.07f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        WeatherStatMini(Icons.Rounded.Thermostat, (w.feelsLikeC ?: w.tempC)?.let { stringResource(R.string.weather_feels, it) } ?: "--°")
                        WeatherStatMini(Icons.Rounded.Air, stringResource(R.string.weather_wind_short, w.windKmh ?: 0))
                        WeatherStatMini(Icons.Rounded.WaterDrop, stringResource(R.string.weather_humidity, w.humidityPct ?: 0))
                    }
                }

                // Segmented toggle: 24 Hours | 7 Days
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(stringResource(R.string.weather_24h), stringResource(R.string.weather_7d)).forEachIndexed { idx, label ->
                        val active = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) Color.White.copy(alpha = 0.22f) else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = Color.White.copy(alpha = if (active) 0.98f else 0.62f),
                                fontSize = 12.5.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                if (selectedTab == 0) {
                    // Scrollable 24-Hour Rain & Temperature Bar Chart
                    if (w.hourly.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            w.hourly.forEach { pt ->
                                val barHeightDp = (8f + (pt.rainChancePct / 100f) * 62f).dp
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.width(38.dp)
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
                } else {
                    // 7-Day Week View
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val weekMin = w.daily.minOfOrNull { it.minTempC } ?: 0
                        val weekMax = (w.daily.maxOfOrNull { it.maxTempC } ?: 20).coerceAtLeast(weekMin + 1)
                        w.daily.forEach { day ->
                            val isWet = day.rainChancePct >= 35 || day.precipMm >= 0.5
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = day.dayLabel,
                                    color = Color.White.copy(alpha = 0.92f),
                                    fontSize = 13.sp,
                                    fontWeight = if (day.dayLabel == todayWord) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.width(48.dp)
                                )
                                Icon(
                                    imageVector = weatherIconForCode(day.weatherCode, true, isWet),
                                    contentDescription = null,
                                    tint = if (isWet) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (day.rainChancePct > 0) "${day.rainChancePct}%" else "",
                                    color = Color(0xFF7DD3FC),
                                    fontSize = 11.sp,
                                    modifier = Modifier.width(34.dp)
                                )
                                Text(
                                    text = "${day.minTempC}°",
                                    color = Color.White.copy(alpha = 0.58f),
                                    fontSize = 12.sp,
                                    modifier = Modifier.width(28.dp)
                                )
                                // Temperature range bar
                                val startFrac = ((day.minTempC - weekMin).toFloat() / (weekMax - weekMin)).coerceIn(0f, 0.9f)
                                val endFrac = ((day.maxTempC - weekMin).toFloat() / (weekMax - weekMin)).coerceIn(startFrac + 0.1f, 1f)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                ) {
                                    Row(Modifier.fillMaxSize()) {
                                        if (startFrac > 0f) Spacer(Modifier.weight(startFrac))
                                        Box(
                                            modifier = Modifier
                                                .weight((endFrac - startFrac).coerceAtLeast(0.1f))
                                                .height(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(Color(0xFF38BDF8), Color(0xFFFBBF24))
                                                    )
                                                )
                                        )
                                        if (1f - endFrac > 0f) Spacer(Modifier.weight(1f - endFrac))
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${day.maxTempC}°",
                                    color = Color.White,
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
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White.copy(alpha = 0.68f), modifier = Modifier.size(13.dp))
        Text(text = label, color = Color.White.copy(alpha = 0.86f), fontSize = 11.5.sp)
    }
}

private fun weatherIconForCode(code: Int, isDay: Boolean, isRaining: Boolean): ImageVector = when {
    code in listOf(95, 96, 99) -> Icons.Rounded.Thunderstorm
    isRaining -> Icons.Rounded.WaterDrop
    code in listOf(3, 45, 48) -> Icons.Rounded.Cloud
    isDay -> Icons.Rounded.WbSunny
    else -> Icons.Rounded.NightsStay
}
