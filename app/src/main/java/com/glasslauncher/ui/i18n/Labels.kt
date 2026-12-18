package com.glasslauncher.ui.i18n

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.DateStyle
import com.glasslauncher.data.model.HomeAlignment
import com.glasslauncher.data.model.HomeLayoutStyle
import com.glasslauncher.data.model.IconColorMode
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.SwipeDownAction
import com.glasslauncher.data.model.WeatherDetail
import com.glasslauncher.data.model.WeatherPosition
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Option names in the user's language. */
val MediaPlayerStyle.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val IconFilterStyle.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val IconColorMode.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val IconShapeStyle.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val ClockStyle.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val HomeAlignment.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val HomeLayoutStyle.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val SwipeDownAction.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val WeatherDetail.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val WeatherPosition.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)
val LauncherFont.label: String @Composable @ReadOnlyComposable get() = stringResource(labelRes)

/** The date pattern for [style] in [locale], with the parts in that language's usual order. */
fun DateStyle.patternFor(locale: Locale): String =
    runCatching { DateFormat.getBestDateTimePattern(locale, skeleton) }.getOrDefault(pattern)

fun DateStyle.formatterFor(locale: Locale): DateTimeFormatter = DateTimeFormatter.ofPattern(patternFor(locale), locale)

/** A date style shown as an example date (10 December) in the user's language. */
val DateStyle.label: String
    @Composable get() {
        val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
        return LocalDate.of(2026, 12, 10).format(formatterFor(locale))
    }
