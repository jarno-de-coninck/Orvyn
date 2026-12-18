package com.glasslauncher.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.R
import com.glasslauncher.data.model.WidgetType
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

internal val widgetNames = linkedMapOf(
    WidgetType.BUILT_IN_WEEK to R.string.widget_week,
    WidgetType.BUILT_IN_YEAR to R.string.widget_year,
    WidgetType.BUILT_IN_WORLD to R.string.widget_world,
    WidgetType.BUILT_IN_MEDIA to R.string.wm_card_media,
    WidgetType.BUILT_IN_WEATHER to R.string.weather_title,
    WidgetType.BUILT_IN_AGENDA to R.string.wm_card_up_next,
    WidgetType.BUILT_IN_BATTERY to R.string.wm_card_battery,
    WidgetType.BUILT_IN_NOTE to R.string.wm_card_note,
    WidgetType.BUILT_IN_FOCUS to R.string.wm_card_focus
)

internal fun weekStart(day: LocalDate, locale: Locale): LocalDate {
    val first = WeekFields.of(locale).firstDayOfWeek
    return day.minusDays(Math.floorMod(day.dayOfWeek.value - first.value, 7).toLong())
}

private val citySets = listOf(
    listOf("America/New_York", "Europe/London", "Asia/Tokyo"),
    listOf("America/Los_Angeles", "Europe/Amsterdam", "Asia/Singapore"),
    listOf("America/Toronto", "Asia/Kolkata", "Australia/Sydney")
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun TimeWidget(
    type: WidgetType, accent: Color, card: Boolean, use24h: Boolean,
    onCalendar: () -> Unit, onManage: () -> Unit
) {
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = ZonedDateTime.now()
            delay(60000L - System.currentTimeMillis() % 60000L)
        }
    }
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("widget_cities", 0) }
    var group by remember { mutableIntStateOf(prefs.getInt("group", 0) % citySets.size) }
    val locale = Locale.getDefault()
    val today = now.toLocalDate()
    Row(Modifier.fillMaxSize().orvynWidgetCard(card).combinedClickable(
        onClick = {
            if (type == WidgetType.BUILT_IN_WORLD) {
                group = (group + 1) % citySets.size
                prefs.edit().putInt("group", group).apply()
            } else onCalendar()
        }, onLongClick = onManage
    ).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly) {
        when (type) {
            WidgetType.BUILT_IN_WEEK -> {
                val start = weekStart(today, locale)
                repeat(7) { index ->
                    val date = start.plusDays(index.toLong())
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(date.dayOfWeek.getDisplayName(TextStyle.NARROW, locale),
                            color = Color.White.copy(alpha = 0.67f), fontSize = 11.sp)
                        Box(Modifier.size(30.dp).background(if (date == today) accent else Color.Transparent, CircleShape),
                            contentAlignment = Alignment.Center) {
                            Text(date.dayOfMonth.toString(), fontWeight = FontWeight.Bold, fontSize = 14.sp,
                                color = if (date == today && accent.luminance() > 0.18f) Color.Black else Color.White)
                        }
                    }
                }
            }
            WidgetType.BUILT_IN_YEAR -> {
                Column(Modifier.padding(end = 14.dp)) {
                    Text(today.year.toString(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    Text("${today.dayOfYear} / ${today.lengthOfYear()}", color = accent, fontSize = 12.sp)
                }
                Canvas(Modifier.weight(1f).fillMaxHeight(0.78f)) {
                    val dx = size.width / 37f
                    val dy = size.height / 10f
                    repeat(today.lengthOfYear()) { i ->
                        val point = Offset((i % 37 + 0.5f) * dx, (i / 37 + 0.5f) * dy)
                        val color = when {
                            i == today.dayOfYear - 1 -> Color.White
                            i < today.dayOfYear -> accent
                            else -> Color.White.copy(alpha = 0.23f)
                        }
                        drawCircle(color, minOf(dx,dy) * if (i == today.dayOfYear - 1) 0.49f else 0.31f, point)
                    }
                }
            }
            WidgetType.BUILT_IN_WORLD -> {
                val formatter = DateTimeFormatter.ofPattern(if (use24h) "HH:mm" else "h:mm a", locale)
                citySets[group].forEach { zone ->
                    val local = now.withZoneSameInstant(ZoneId.of(zone))
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(zone.substringAfter('/').replace('_', ' '), color = accent, fontSize = 11.sp, maxLines = 1)
                        Text(local.format(formatter), color = Color.White, fontWeight = FontWeight.SemiBold,
                            fontSize = if (use24h) 19.sp else 15.sp, maxLines = 1)
                        Text(local.dayOfWeek.getDisplayName(TextStyle.SHORT, locale), color = Color.White.copy(alpha = 0.65f), fontSize = 10.sp)
                    }
                }
            }
            else -> Unit
        }
    }
}
