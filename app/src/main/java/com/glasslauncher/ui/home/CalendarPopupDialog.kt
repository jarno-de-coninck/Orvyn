package com.glasslauncher.ui.home

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.glasslauncher.data.model.CalendarEventInfo
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.ui.glass.GlassDialogCloseButton
import com.glasslauncher.ui.glass.GlassDialogTokens
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import kotlinx.collections.immutable.ImmutableList

internal data class CalendarDayGroup(
    val dayLabel: String,
    val isToday: Boolean,
    val firstStartMillis: Long,
    val events: List<CalendarEventInfo>
)

internal fun isEventOngoing(event: CalendarEventInfo, nowMillis: Long): Boolean =
    event.startMillis <= nowMillis && event.endMillis > nowMillis

internal fun groupCalendarEventsByDay(events: List<CalendarEventInfo>): List<CalendarDayGroup> {
    if (events.isEmpty()) return emptyList()
    val grouped = LinkedHashMap<String, MutableList<CalendarEventInfo>>()
    for (event in events) {
        grouped.getOrPut(event.dayLabel) { mutableListOf() }.add(event)
    }
    return grouped.map { (dayLabel, dayEvents) ->
        CalendarDayGroup(
            dayLabel = dayLabel,
            isToday = dayEvents.any { it.isToday },
            firstStartMillis = dayEvents.first().startMillis,
            events = dayEvents
        )
    }
}

@Composable
fun CalendarPopupOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    events: ImmutableList<CalendarEventInfo>,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onRefreshCalendar: () -> Unit,
    onOpenEvent: (Long) -> Unit,
    onOpenDay: (Long) -> Unit = {},
    onAddEvent: () -> Unit = {},
    onOpenFullCalendar: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    // Always re-sync from CalendarProvider when opening so moved classes / room changes show immediately
    LaunchedEffect(Unit) {
        onRefreshCalendar()
    }

    val accentColor = Color(settings.palette.accentArgb)
    var expandedKey by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = GlassDialogTokens.ScrimAlpha))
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
                    .padding(GlassDialogTokens.ContentPadding)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.cal_upcoming),
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(GlassDialogTokens.CloseButtonSize)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.20f))
                                .border(1.dp, accentColor.copy(alpha = 0.42f), CircleShape)
                                .clickable {
                                    onDismiss()
                                    onAddEvent()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cal_add_event),
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        GlassDialogCloseButton(
                            onClick = onDismiss,
                            contentDescription = stringResource(R.string.action_close)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Meetings list (always shows location; tap any meeting to expand full details)
                if (events.isEmpty()) {
                    Text(
                        text = stringResource(R.string.cal_empty),
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 13.5.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    val dayGroups = remember(events) { groupCalendarEventsByDay(events) }
                    val nowMillis = remember(events) { System.currentTimeMillis() }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        dayGroups.forEach { group ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Clear day header pill (tap to open that day in Calendar) + full-width divider line
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                if (group.isToday) accentColor.copy(alpha = 0.22f)
                                                else Color.White.copy(alpha = 0.11f)
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (group.isToday) accentColor.copy(alpha = 0.48f)
                                                else Color.White.copy(alpha = 0.16f),
                                                shape = CircleShape
                                            )
                                            .clickable {
                                                onDismiss()
                                                onOpenDay(group.firstStartMillis)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        if (group.isToday) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(accentColor)
                                            )
                                        }
                                        Text(
                                            text = group.dayLabel,
                                            color = if (group.isToday) Color.White else Color.White.copy(alpha = 0.90f),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            letterSpacing = 0.25.sp
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.50f),
                                            modifier = Modifier.size(10.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(1.dp)
                                            .background(
                                                if (group.isToday) accentColor.copy(alpha = 0.35f)
                                                else Color.White.copy(alpha = 0.16f)
                                            )
                                    )
                                    if (group.events.size > 1) {
                                        Text(
                                            text = group.events.size.toString(),
                                            color = Color.White.copy(alpha = 0.48f),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }

                                group.events.forEach { event ->
                                    val key = "${event.id}_${event.startMillis}"
                                    val isExpanded = expandedKey == key
                                    val isOngoing = isEventOngoing(event, nowMillis)

                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                when {
                                                    isOngoing -> accentColor.copy(alpha = if (isExpanded) 0.20f else 0.13f)
                                                    isExpanded -> Color.White.copy(alpha = 0.13f)
                                                    else -> Color.White.copy(alpha = 0.07f)
                                                }
                                            )
                                            .then(
                                                if (isOngoing) {
                                                    Modifier.border(
                                                        width = 1.dp,
                                                        color = accentColor.copy(alpha = 0.42f),
                                                        shape = RoundedCornerShape(16.dp)
                                                    )
                                                } else Modifier
                                            )
                                            .animateContentSize(
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                    stiffness = Spring.StiffnessMediumLow
                                                )
                                            )
                                            .clickable {
                                                expandedKey = if (isExpanded) null else key
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .width(3.dp)
                                                    .height(if (event.location != null) 40.dp else 30.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (isOngoing || event.isToday) accentColor
                                                        else Color.White.copy(alpha = 0.35f)
                                                    )
                                            )
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = event.title,
                                                        color = Color.White,
                                                        fontSize = 13.5.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        maxLines = if (isExpanded) 4 else 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    if (isOngoing) {
                                                        Row(
                                                            modifier = Modifier
                                                                .clip(CircleShape)
                                                                .background(accentColor.copy(alpha = 0.24f))
                                                                .border(
                                                                    width = 1.dp,
                                                                    color = accentColor.copy(alpha = 0.50f),
                                                                    shape = CircleShape
                                                                )
                                                                .padding(horizontal = 7.dp, vertical = 2.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(5.dp)
                                                                    .clip(CircleShape)
                                                                    .background(accentColor)
                                                            )
                                                            Text(
                                                                text = stringResource(R.string.cal_now),
                                                                color = Color.White,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                    }
                                                }
                                                Spacer(Modifier.height(2.dp))
                                                Text(
                                                    text = event.timeRangeLabel,
                                                    color = Color.White.copy(alpha = 0.66f),
                                                    fontSize = 11.5.sp
                                                )
                                                if (!event.location.isNullOrBlank()) {
                                                    Spacer(Modifier.height(3.dp))
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.LocationOn,
                                                            contentDescription = null,
                                                            tint = accentColor.copy(alpha = 0.92f),
                                                            modifier = Modifier.size(12.dp)
                                                        )
                                                        Text(
                                                            text = event.location,
                                                            color = Color.White.copy(alpha = 0.88f),
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            maxLines = if (isExpanded) 3 else 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        AnimatedVisibility(visible = isExpanded) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 15.dp, top = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                HorizontalDivider(color = Color.White.copy(alpha = 0.10f))
                                                if (event.location.isNullOrBlank()) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.LocationOn,
                                                            contentDescription = null,
                                                            tint = Color.White.copy(alpha = 0.45f),
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                        Text(
                                                            text = stringResource(R.string.cal_no_location),
                                                            color = Color.White.copy(alpha = 0.55f),
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                }
                                                if (!event.description.isNullOrBlank()) {
                                                    Text(
                                                        text = event.description,
                                                        color = Color.White.copy(alpha = 0.72f),
                                                        fontSize = 12.sp,
                                                        lineHeight = 16.sp,
                                                        maxLines = 4,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Row(
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(Color.White.copy(alpha = 0.12f))
                                                        .clickable {
                                                            onDismiss()
                                                            onOpenEvent(event.id)
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Schedule,
                                                        contentDescription = null,
                                                        tint = Color.White.copy(alpha = 0.88f),
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.cal_open_event),
                                                        color = Color.White.copy(alpha = 0.92f),
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Open Full Calendar Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .clickable {
                            onDismiss()
                            onOpenFullCalendar()
                        }
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.cal_open_app),
                        color = Color(0xFF0A0D12),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = Color(0xFF0A0D12),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
