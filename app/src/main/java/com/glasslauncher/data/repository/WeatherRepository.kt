package com.glasslauncher.data.repository

import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.round

@Immutable
data class HourlyRainPoint(
    val hourLabel: String,
    val rainChancePct: Int,
    val precipMm: Double,
    val tempC: Int
)

@Immutable
data class DailyForecastPoint(
    val dayLabel: String,
    val weatherCode: Int,
    val rainChancePct: Int,
    val precipMm: Double,
    val minTempC: Int,
    val maxTempC: Int
)

@Immutable
data class LiveWeatherInfo(
    val condition: String = "",
    val city: String = "",
    val tempC: Int? = null,
    val feelsLikeC: Int? = null,
    val windKmh: Int? = null,
    val humidityPct: Int? = null,
    val weatherCode: Int = 2,
    val isDay: Boolean = true,
    val isRaining: Boolean = false,
    val currentPrecipMm: Double = 0.0,
    val maxRainChanceNext6h: Int = 0,
    val rainSummary: String = "",
    val rainTimeLabel: String = "",
    val rainIntensityLabel: String = "",
    val hourly: ImmutableList<HourlyRainPoint> = persistentListOf(),
    val daily: ImmutableList<DailyForecastPoint> = persistentListOf()
)

@Singleton
class WeatherRepository @Inject constructor() {

    @Volatile private var cached: LiveWeatherInfo? = null
    @Volatile private var fetchedAtMs: Long = 0L

    fun getCached(): LiveWeatherInfo? = cached

    suspend fun fetchWeather(force: Boolean = false): LiveWeatherInfo = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val existing = cached
        if (!force && existing != null && now - fetchedAtMs < 15 * 60 * 1000L) {
            return@withContext existing
        }

        var lat: Double? = null
        var lon: Double? = null
        var city = ""
        runCatching {
            val conn = URL("https://ipwho.is/").openConnection() as HttpURLConnection
            conn.connectTimeout = 2500
            conn.readTimeout = 2500
            if (conn.responseCode == 200) {
                val json = JSONObject(conn.inputStream.bufferedReader().readText())
                if (json.optBoolean("success", false)) {
                    lat = json.optDouble("latitude", Double.NaN).takeIf { !it.isNaN() }
                    lon = json.optDouble("longitude", Double.NaN).takeIf { !it.isNaN() }
                    city = json.optString("city", "")
                }
            }
            conn.disconnect()
        }
        if (lat == null || lon == null) {
            return@withContext existing ?: LiveWeatherInfo()
        }

        val fresh = runCatching {
            val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                "&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,precipitation,weather_code,is_day" +
                "&hourly=temperature_2m,precipitation_probability,precipitation&forecast_hours=24" +
                "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,precipitation_sum&forecast_days=7" +
                "&timezone=auto"
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.connectTimeout = 3500
            conn.readTimeout = 3500
            val body = conn.inputStream.bufferedReader().readText()
            conn.disconnect()

            val root = JSONObject(body)
            val current = root.getJSONObject("current")
            val temp = round(current.optDouble("temperature_2m", 10.0)).toInt()
            val feelsLike = round(current.optDouble("apparent_temperature", temp.toDouble())).toInt()
            val windKmh = round(current.optDouble("wind_speed_10m", 0.0)).toInt()
            val humidity = current.optInt("relative_humidity_2m", 0)
            val precipNow = current.optDouble("precipitation", 0.0)
            val code = current.optInt("weather_code", 0)
            val isDay = current.optInt("is_day", 1) == 1

            val dailyObj = root.optJSONObject("daily")
            val dTimes = dailyObj?.optJSONArray("time")
            val dCodes = dailyObj?.optJSONArray("weather_code")
            val dMaxs = dailyObj?.optJSONArray("temperature_2m_max")
            val dMins = dailyObj?.optJSONArray("temperature_2m_min")
            val dProbs = dailyObj?.optJSONArray("precipitation_probability_max")
            val dSums = dailyObj?.optJSONArray("precipitation_sum")
            val dailyPoints = mutableListOf<DailyForecastPoint>()
            val dCount = minOf(dTimes?.length() ?: 0, 7)
            for (i in 0 until dCount) {
                val rawDate = dTimes?.optString(i).orEmpty()
                val label = if (i == 0) "Today" else runCatching {
                    java.time.LocalDate.parse(rawDate).format(DateTimeFormatter.ofPattern("EEE"))
                }.getOrElse { rawDate.takeLast(5) }
                dailyPoints += DailyForecastPoint(
                    dayLabel = label,
                    weatherCode = dCodes?.optInt(i, 0) ?: 0,
                    rainChancePct = dProbs?.optInt(i, 0) ?: 0,
                    precipMm = dSums?.optDouble(i, 0.0) ?: 0.0,
                    minTempC = round(dMins?.optDouble(i, temp.toDouble()) ?: temp.toDouble()).toInt(),
                    maxTempC = round(dMaxs?.optDouble(i, temp.toDouble()) ?: temp.toDouble()).toInt()
                )
            }

            val hourlyObj = root.optJSONObject("hourly")
            val times = hourlyObj?.optJSONArray("time")
            val probs = hourlyObj?.optJSONArray("precipitation_probability")
            val precips = hourlyObj?.optJSONArray("precipitation")
            val temps = hourlyObj?.optJSONArray("temperature_2m")

            val points = mutableListOf<HourlyRainPoint>()
            var maxChance = 0
            val count = minOf(times?.length() ?: 0, 24)
            for (i in 0 until count) {
                val rawTime = times?.optString(i).orEmpty()
                val label = runCatching {
                    LocalDateTime.parse(rawTime).format(DateTimeFormatter.ofPattern("HH:00"))
                }.getOrElse { rawTime.takeLast(5) }
                val chance = probs?.optInt(i, 0) ?: 0
                val mm = precips?.optDouble(i, 0.0) ?: 0.0
                val hTemp = round(temps?.optDouble(i, temp.toDouble()) ?: temp.toDouble()).toInt()
                if (i < 6 && chance > maxChance) maxChance = chance
                points += HourlyRainPoint(
                    hourLabel = if (i == 0) "Now" else label,
                    rainChancePct = chance,
                    precipMm = mm,
                    tempC = hTemp
                )
            }

            val condition = when (code) {
                0 -> if (isDay) "Clear Sky" else "Clear Night"
                1, 2 -> if (isDay) "Partly Cloudy" else "Partly Clear"
                3 -> "Overcast"
                45, 48 -> "Foggy"
                51, 53, 55, 56, 57 -> "Drizzle"
                61, 63, 65, 66, 67 -> "Rain"
                71, 73, 75, 77 -> "Snow"
                80, 81, 82 -> "Showers"
                95, 96, 99 -> "Thunderstorm"
                else -> "Cloudy"
            }
            val raining = precipNow >= 0.1 || code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
            val firstRainPt = points.firstOrNull { it.precipMm >= 0.1 || it.rainChancePct >= 40 }
            val firstDryAfterRain = if (raining) {
                points.drop(1).firstOrNull { it.precipMm < 0.1 && it.rainChancePct < 35 }
            } else null
            val peakMm = maxOf(precipNow, points.maxOfOrNull { it.precipMm } ?: 0.0)
            val intensityWord = when {
                peakMm >= 4.0 -> "Heavy"
                peakMm >= 1.2 -> "Moderate"
                peakMm >= 0.1 -> "Light"
                else -> "Light"
            }

            val rainTimeLabel = when {
                raining && firstDryAfterRain != null -> "Stops ~${firstDryAfterRain.hourLabel}"
                raining -> "Rainy next 6h"
                firstRainPt != null && firstRainPt.hourLabel == "Now" -> "Rain soon"
                firstRainPt != null -> "Rain ~${firstRainPt.hourLabel}"
                else -> "Dry next 6h"
            }
            val rainIntensityLabel = when {
                precipNow >= 0.1 -> "$intensityWord · ${String.format("%.1f", precipNow)} mm"
                peakMm >= 0.1 -> "$intensityWord · ${String.format("%.1f", peakMm)} mm"
                maxChance > 0 -> "$maxChance% chance"
                else -> "Dry · 0%"
            }
            val summary = when {
                precipNow >= 0.1 -> "$intensityWord rain · ${String.format("%.1f", precipNow)} mm/h"
                firstRainPt != null -> "$rainTimeLabel · $rainIntensityLabel"
                else -> "Dry for the next 6 hours"
            }
            LiveWeatherInfo(
                condition = condition,
                city = city,
                tempC = temp,
                feelsLikeC = feelsLike,
                windKmh = windKmh,
                humidityPct = humidity,
                weatherCode = code,
                isDay = isDay,
                isRaining = raining,
                currentPrecipMm = precipNow,
                maxRainChanceNext6h = maxChance,
                rainSummary = summary,
                rainTimeLabel = rainTimeLabel,
                rainIntensityLabel = rainIntensityLabel,
                hourly = points.toImmutableList(),
                daily = dailyPoints.toImmutableList()
            )
        }.getOrElse {
            existing ?: LiveWeatherInfo(condition = "Offline", rainSummary = "No connection")
        }

        cached = fresh
        fetchedAtMs = now
        fresh
    }
}
