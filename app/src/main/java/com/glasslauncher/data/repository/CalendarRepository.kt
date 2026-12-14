package com.glasslauncher.data.repository

import com.glasslauncher.R
import android.Manifest
import android.app.AlarmManager
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.CalendarContract
import android.text.Html
import androidx.core.content.ContextCompat
import com.glasslauncher.data.model.CalendarEventInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CalendarRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    // Read each time so a language change in Orvyn applies right away
    private val timeFormatter: DateTimeFormatter
        get() = DateTimeFormatter.ofLocalizedTime(java.time.format.FormatStyle.SHORT).withLocale(Locale.getDefault())
    private val dayFormatter: DateTimeFormatter
        get() = com.glasslauncher.data.model.DateStyle.SHORT.let { style ->
            DateTimeFormatter.ofPattern(
                runCatching { android.text.format.DateFormat.getBestDateTimePattern(Locale.getDefault(), style.skeleton) }.getOrDefault(style.pattern),
                Locale.getDefault()
            )
        }

    fun hasCalendarPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CALENDAR) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * Emits whenever Android's CalendarProvider updates (e.g., Google Calendar syncs a moved
     * class, room change, or new meeting) so the launcher never shows stale data.
     */
    fun observeCalendarChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        val registered = runCatching {
            context.contentResolver.registerContentObserver(
                CalendarContract.CONTENT_URI,
                true,
                observer
            )
            true
        }.getOrDefault(false)

        awaitClose {
            if (registered) {
                runCatching { context.contentResolver.unregisterContentObserver(observer) }
            }
        }
    }

    /**
     * Queries Google Calendar / Android CalendarProvider for the next upcoming (and currently
     * ongoing) events over the coming 7 days, including room/location and notes.
     */
    suspend fun getUpcomingEvents(limit: Int = 25): List<CalendarEventInfo> = withContext(Dispatchers.IO) {
        if (!hasCalendarPermission()) return@withContext emptyList()

        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        val endWindow = LocalDate.now(zone)
            .plusDays(8)
            .atStartOfDay(zone)
            .toInstant()
            .toEpochMilli()

        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, now)
        ContentUris.appendId(uriBuilder, endWindow)

        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.EVENT_LOCATION,
            CalendarContract.Instances.DESCRIPTION
        )

        runCatching {
            val events = mutableListOf<CalendarEventInfo>()
            context.contentResolver.query(
                uriBuilder.build(),
                projection,
                "${CalendarContract.Instances.VISIBLE} = 1",
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val today = LocalDate.now(zone)
                val tomorrow = today.plusDays(1)

                while (cursor.moveToNext() && events.size < limit) {
                    val allDay = cursor.getInt(4) == 1
                    val startMillis = cursor.getLong(2)
                    val endMillis = cursor.getLong(3).coerceAtLeast(startMillis)
                    if (allDay && startMillis < now) continue
                    if (!allDay && endMillis <= now) continue

                    val id = cursor.getLong(0)
                    val title = cursor.getString(1)?.trim().orEmpty()
                    if (title.isBlank()) continue
                    val location = cursor.getString(5)?.trim()?.takeIf { it.isNotBlank() }
                    val description = cleanEventDescription(cursor.getString(6))

                    val startZoned = Instant.ofEpochMilli(startMillis).atZone(zone)
                    val endZoned = Instant.ofEpochMilli(endMillis).atZone(zone)
                    val eventDate = startZoned.toLocalDate()
                    val isToday = eventDate == today

                    val dayLabel = when (eventDate) {
                        today -> context.getString(R.string.weather_today)
                        tomorrow -> context.getString(R.string.cal_tomorrow)
                        else -> eventDate.format(dayFormatter)
                    }

                    val timeRangeStr = if (allDay) {
                        context.getString(R.string.cal_all_day)
                    } else if (endMillis > startMillis) {
                        "${startZoned.format(timeFormatter)} – ${endZoned.format(timeFormatter)}"
                    } else {
                        startZoned.format(timeFormatter)
                    }

                    val meta = if (isToday) {
                        val diffMin = ((startMillis - now) / 60_000L)
                        when {
                            allDay -> context.getString(R.string.weather_today)
                            diffMin <= 0 -> context.getString(R.string.cal_now)
                            diffMin < 60 -> context.getString(R.string.cal_in_min, diffMin.toInt())
                            else -> context.getString(R.string.cal_in_hours, (diffMin / 60).toInt())
                        }
                    } else {
                        dayLabel
                    }

                    events += CalendarEventInfo(
                        id = id,
                        title = title,
                        startMillis = startMillis,
                        endMillis = endMillis,
                        isToday = isToday,
                        dayLabel = dayLabel,
                        timeLabel = if (allDay) context.getString(R.string.cal_all_day) else startZoned.format(timeFormatter),
                        timeRangeLabel = timeRangeStr,
                        metaLabel = meta,
                        location = location,
                        description = description
                    )
                }
            }
            events
        }.getOrDefault(emptyList())
    }

    fun getNextAlarmLabel(): String? {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return null
        val triggerTime = alarmManager.nextAlarmClock?.triggerTime ?: return null
        val zoned = Instant.ofEpochMilli(triggerTime).atZone(ZoneId.systemDefault())
        return zoned.format(timeFormatter)
    }

    private fun cleanEventDescription(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        // Strip <head> and <style> blocks that Microsoft Exchange/Outlook embeds in calendar invites
        val withoutHead = raw
            .replace(Regex("(?is)<head[^>]*>.*?</head>"), "")
            .replace(Regex("(?is)<style[^>]*>.*?</style>"), "")
            .replace(Regex("(?is)<script[^>]*>.*?</script>"), "")
        val plain = if (withoutHead.contains('<') && withoutHead.contains('>')) {
            Html.fromHtml(withoutHead, Html.FROM_HTML_MODE_COMPACT).toString()
        } else {
            withoutHead
        }
        return plain
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString("\n")
            .takeIf { it.isNotBlank() }
    }
}
