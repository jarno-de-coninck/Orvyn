package com.glasslauncher.data.repository

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import com.glasslauncher.R
import com.glasslauncher.data.local.SettingsDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.net.URLEncoder
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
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
class WeatherRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {

    /**
     * Searches towns and cities by name or postcode (Open-Meteo geocoding, no account or key),
     * in the phone's language. Returns null when the service can't be reached.
     */
    suspend fun searchCities(query: String): List<WeatherCity>? = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        runCatching {
            val encoded = URLEncoder.encode(trimmed, "UTF-8")
            val lang = java.util.Locale.getDefault().language.ifBlank { "en" }
            val conn = URL("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=10&language=$lang&format=json")
                .openConnection() as HttpURLConnection
            conn.connectTimeout = 3500
            conn.readTimeout = 3500
            try {
                if (conn.responseCode != 200) return@runCatching null
                parseGeocodingResults(conn.inputStream.bufferedReader().readText())
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    fun hasLocationPermission(): Boolean =
        context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Approximate device location (coarse, never GPS). Null when permission is missing or no fix is available. */
    @Suppress("MissingPermission")
    private suspend fun deviceLocation(): Location? {
        if (!hasLocationPermission()) return null
        val lm = context.getSystemService(LocationManager::class.java) ?: return null
        val maxAgeMs = 3 * 60 * 60 * 1000L
        val now = System.currentTimeMillis()
        val lastKnown = listOf(LocationManager.FUSED_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .mapNotNull { provider -> runCatching { lm.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
        if (lastKnown != null && now - lastKnown.time < maxAgeMs) return lastKnown

        val provider = listOf(LocationManager.FUSED_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .firstOrNull { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
            ?: return lastKnown
        val fresh = withTimeoutOrNull(5000L) {
            suspendCancellableCoroutine<Location?> { cont ->
                val signal = android.os.CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    lm.getCurrentLocation(provider, signal, context.mainExecutor) { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }
                }.onFailure { if (cont.isActive) cont.resume(null) }
            }
        }
        return fresh ?: lastKnown
    }

    private suspend fun cityName(lat: Double, lon: Double): String {
        if (!Geocoder.isPresent()) return ""
        return withTimeoutOrNull(3000L) {
            suspendCancellableCoroutine<String> { cont ->
                runCatching {
                    Geocoder(context).getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<android.location.Address>) {
                            val a = addresses.firstOrNull()
                            val name = a?.locality ?: a?.subAdminArea ?: a?.adminArea ?: ""
                            if (cont.isActive) cont.resume(name)
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume("")
                        }
                    })
                }.onFailure { if (cont.isActive) cont.resume("") }
            }
        } ?: ""
    }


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
        val settings = settingsDataStore.settingsFlow.first()
        val fixedLat = settings.weatherCityLat
        val fixedLon = settings.weatherCityLon
        // A fixed city wins: the device location is never read
        val device = if (fixedLat != null && fixedLon != null) null else deviceLocation()
        if (fixedLat != null && fixedLon != null) {
            lat = fixedLat
            lon = fixedLon
            city = settings.weatherCityName.orEmpty()
        } else if (device != null) {
            // Round to about 1 km before anything leaves the phone
            lat = roundCoordinate(device.latitude)
            lon = roundCoordinate(device.longitude)
            city = cityName(device.latitude, device.longitude)
        } else runCatching {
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
                val label = if (i == 0) context.getString(R.string.weather_today) else runCatching {
                    java.time.LocalDate.parse(rawDate).format(DateTimeFormatter.ofPattern("EEE", java.util.Locale.getDefault()))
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

            val nowWord = context.getString(R.string.weather_now)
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
                    hourLabel = if (i == 0) nowWord else label,
                    rainChancePct = chance,
                    precipMm = mm,
                    tempC = hTemp
                )
            }

            val condition = context.getString(com.glasslauncher.ui.i18n.weatherConditionRes(code, isDay))
            val raining = precipNow >= 0.1 || code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
            val firstRainPt = points.firstOrNull { it.precipMm >= 0.1 || it.rainChancePct >= 40 }
            val firstDryAfterRain = if (raining) {
                points.drop(1).firstOrNull { it.precipMm < 0.1 && it.rainChancePct < 35 }
            } else null
            val peakMm = maxOf(precipNow, points.maxOfOrNull { it.precipMm } ?: 0.0)
            fun mm(v: Double) = String.format(java.util.Locale.getDefault(), "%.1f", v)
            val intensityWord = context.getString(
                when {
                    peakMm >= 4.0 -> R.string.rain_heavy
                    peakMm >= 1.2 -> R.string.rain_moderate
                    else -> R.string.rain_light
                }
            )

            val rainTimeLabel = when {
                raining && firstDryAfterRain != null -> context.getString(R.string.rain_stops, firstDryAfterRain.hourLabel)
                raining -> context.getString(R.string.rain_next_6h)
                firstRainPt != null && firstRainPt.hourLabel == nowWord -> context.getString(R.string.rain_soon)
                firstRainPt != null -> context.getString(R.string.rain_at, firstRainPt.hourLabel)
                else -> context.getString(R.string.rain_dry_6h)
            }
            val rainIntensityLabel = when {
                precipNow >= 0.1 -> context.getString(R.string.rain_amount, intensityWord, mm(precipNow))
                peakMm >= 0.1 -> context.getString(R.string.rain_amount, intensityWord, mm(peakMm))
                maxChance > 0 -> context.getString(R.string.rain_chance, maxChance)
                else -> context.getString(R.string.rain_dry_zero, 0)
            }
            val summary = when {
                precipNow >= 0.1 -> context.getString(
                    when {
                        peakMm >= 4.0 -> R.string.rain_now_heavy
                        peakMm >= 1.2 -> R.string.rain_now_moderate
                        else -> R.string.rain_now_light
                    },
                    mm(precipNow)
                )
                firstRainPt != null -> context.getString(R.string.rain_summary, rainTimeLabel, rainIntensityLabel)
                else -> context.getString(R.string.rain_dry_summary)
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
            existing ?: LiveWeatherInfo(
                condition = context.getString(R.string.weather_offline),
                rainSummary = context.getString(R.string.weather_no_connection)
            )
        }

        cached = fresh
        fetchedAtMs = now
        fresh
    }
}

/** Rounds a coordinate to 2 decimals (about 1 km) so the weather service never gets an exact position. */
internal fun roundCoordinate(value: Double): Double = kotlin.math.round(value * 100.0) / 100.0

data class WeatherCity(
    val name: String,
    val region: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
) {
    /** "Flanders, Belgium" style line shown under the city name so same-named places are easy to tell apart. */
    val detail: String get() = listOf(region, country).filter { it.isNotBlank() }.distinct().joinToString(", ")
}

/** Parses an Open-Meteo geocoding response. Places without a name or coordinates are skipped. */
internal fun parseGeocodingResults(body: String): List<WeatherCity> {
    val arr = JSONObject(body).optJSONArray("results") ?: return emptyList()
    return buildList {
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val lat = o.optDouble("latitude", Double.NaN)
            val lon = o.optDouble("longitude", Double.NaN)
            val name = o.optString("name")
            if (lat.isNaN() || lon.isNaN() || name.isBlank()) continue
            add(
                WeatherCity(
                    name = name,
                    region = o.optString("admin1"),
                    country = o.optString("country"),
                    latitude = lat,
                    longitude = lon
                )
            )
        }
    }
}
