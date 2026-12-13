package com.glasslauncher.ui.i18n

import androidx.annotation.StringRes
import com.glasslauncher.R

/** Weather condition name for an Open-Meteo weather code, in the user's language. */
@StringRes
fun weatherConditionRes(code: Int, isDay: Boolean): Int = when (code) {
    0 -> if (isDay) R.string.weather_clear_day else R.string.weather_clear_night
    1, 2 -> if (isDay) R.string.weather_partly_cloudy else R.string.weather_partly_clear
    3 -> R.string.weather_overcast
    45, 48 -> R.string.weather_fog
    51, 53, 55, 56, 57 -> R.string.weather_drizzle
    61, 63, 65, 66, 67 -> R.string.weather_rain
    71, 73, 75, 77 -> R.string.weather_snow
    80, 81, 82 -> R.string.weather_showers
    95, 96, 99 -> R.string.weather_thunder
    else -> R.string.weather_cloudy
}
