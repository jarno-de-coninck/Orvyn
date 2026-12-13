package com.glasslauncher.data.repository

import android.graphics.BitmapFactory
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

@Immutable
data class InstantAnswer(
    val title: String,
    val subtitle: String,
    val detail: String? = null,
    val imageBitmap: ImageBitmap? = null,
    val copyText: String? = null,
    val openUrl: String? = null,
    @androidx.annotation.StringRes val badgeRes: Int = com.glasslauncher.R.string.drawer_answer
)

@Singleton
class InstantAnswerRepository @Inject constructor() {

    /**
     * Step 1 (0ms offline): Unit conversions & math expressions.
     */
    fun computeLocalAnswer(rawQuery: String): InstantAnswer? {
        val cleaned = rawQuery.trim()
            .replace(Regex("^(what'?s|what is|convert|how much is|calculate)\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
            .trimEnd('?')
            .trim()
        if (cleaned.length < 2) return null

        tryUnitConversion(cleaned)?.let { return it }
        tryPercentageMath(cleaned)?.let { return it }
        tryMathEvaluation(cleaned)?.let { return it }
        return null
    }

    private fun tryPercentageMath(input: String): InstantAnswer? {
        // e.g. "20% of 150" or "15% off 80"
        val ofRegex = Regex("^([+-]?\\d+(?:[.,]\\d+)?)%\\s+of\\s+([+-]?\\d+(?:[.,]\\d+)?)$", RegexOption.IGNORE_CASE)
        ofRegex.matchEntire(input)?.let { m ->
            val pct = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
            val base = m.groupValues[2].replace(',', '.').toDoubleOrNull() ?: return null
            val res = formatNumber(base * (pct / 100.0))
            return InstantAnswer(title = res, subtitle = "${formatNumber(pct)}% × ${formatNumber(base)}", copyText = res, badgeRes = com.glasslauncher.R.string.badge_math)
        }
        val offRegex = Regex("^([+-]?\\d+(?:[.,]\\d+)?)%\\s+off\\s+([+-]?\\d+(?:[.,]\\d+)?)$", RegexOption.IGNORE_CASE)
        offRegex.matchEntire(input)?.let { m ->
            val pct = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
            val base = m.groupValues[2].replace(',', '.').toDoubleOrNull() ?: return null
            val res = formatNumber(base * (1.0 - pct / 100.0))
            return InstantAnswer(title = res, subtitle = "${formatNumber(base)} − ${formatNumber(pct)}%", copyText = res, badgeRes = com.glasslauncher.R.string.badge_math)
        }
        return null
    }

    /**
     * Step 2 (debounced async): Live currency conversion (Frankfurter) or Wikipedia rich card with image.
     */
    suspend fun fetchOnlineAnswer(rawQuery: String): InstantAnswer? = withContext(Dispatchers.IO) {
        val cleaned = rawQuery.trim()
            .replace(Regex("^(what'?s|what is|who is|convert|tell me about)\\s+", RegexOption.IGNORE_CASE), "")
            .trim()
            .trimEnd('?')
            .trim()
        if (cleaned.length < 3) return@withContext null

        // 1. Live currency conversion (e.g. "50 usd in eur", "120 eur to gbp")
        tryCurrencyConversion(cleaned)?.let { return@withContext it }

        // 2. Wikipedia rich knowledge card with thumbnail image
        fetchWikipediaCard(cleaned)
    }

    // ---- UNIT CONVERTER (0ms offline) ----

    private fun tryUnitConversion(input: String): InstantAnswer? {
        // Flexible height formats: "5'11 in cm", "5'1ft in cm", "5ft 11 in cm", "5'11"" (auto-cm!)
        val heightRegex = Regex(
            "^(\\d+)\\s*(?:'|ft|feet|foot)\\s*(\\d+(?:\\.\\d+)?)\\s*(?:\"|in|inch|inches|ft|feet)?(?:\\s+(?:in|to|into|=)\\s+(cm|centimeters|m|meter|meters|mm|in|inches))?$",
            RegexOption.IGNORE_CASE
        )
        heightRegex.matchEntire(input)?.let { hm ->
            val feet = hm.groupValues[1].toDoubleOrNull() ?: return null
            val inches = hm.groupValues[2].toDoubleOrNull() ?: return null
            if (inches < 12.0 || input.contains('\'')) {
                val target = hm.groupValues[3].lowercase(Locale.US).ifBlank { "cm" }
                val totalInches = feet * 12.0 + inches
                val totalCm = totalInches * 2.54
                val (res, unit) = when (target) {
                    "cm", "centimeters" -> totalCm to "cm"
                    "m", "meter", "meters" -> (totalCm / 100.0) to "m"
                    "mm" -> (totalCm * 10.0) to "mm"
                    else -> totalInches to "in"
                }
                val fmt = formatNumber(res)
                return InstantAnswer(
                    title = "$fmt $unit",
                    subtitle = "${feet.toInt()}'${formatNumber(inches)}\"",
                    copyText = "$fmt $unit",
                    badgeRes = com.glasslauncher.R.string.badge_convert
                )
            }
        }

        val regex = Regex(
            "^([+-]?\\d+(?:[.,]\\d+)?)\\s*([a-zA-Z°/]+)\\s+(?:in|to|into|=)\\s+([a-zA-Z°/]+)$",
            RegexOption.IGNORE_CASE
        )
        val match = regex.matchEntire(input) ?: return null
        val value = match.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
        val fromRaw = match.groupValues[2].lowercase(Locale.US)
        val toRaw = match.groupValues[3].lowercase(Locale.US)

        // Temperature special cases
        val tempFrom = normalizeTemp(fromRaw)
        val tempTo = normalizeTemp(toRaw)
        if (tempFrom != null && tempTo != null) {
            val celsius = when (tempFrom) {
                "°C" -> value
                "°F" -> (value - 32.0) * 5.0 / 9.0
                else -> value - 273.15
            }
            val result = when (tempTo) {
                "°C" -> celsius
                "°F" -> celsius * 9.0 / 5.0 + 32.0
                else -> celsius + 273.15
            }
            val formatted = formatNumber(result)
            return InstantAnswer(
                title = "$formatted $tempTo",
                subtitle = "${formatNumber(value)} $tempFrom",
                copyText = "$formatted $tempTo",
                badgeRes = com.glasslauncher.R.string.badge_convert
            )
        }

        // Linear unit tables (factor to base unit)
        val categories = listOf(
            // Speed -> m/s
            mapOf(
                "m/s" to (1.0 to "m/s"), "mps" to (1.0 to "m/s"),
                "km/h" to (1.0 / 3.6 to "km/h"), "kmh" to (1.0 / 3.6 to "km/h"), "kph" to (1.0 / 3.6 to "km/h"),
                "mph" to (0.44704 to "mph"), "mp" to (0.44704 to "mph"),
                "kt" to (0.514444 to "knots"), "knots" to (0.514444 to "knots")
            ),
            // Length -> meters
            mapOf(
                "mm" to (0.001 to "mm"), "cm" to (0.01 to "cm"), "centimeters" to (0.01 to "cm"),
                "m" to (1.0 to "m"), "meter" to (1.0 to "m"), "meters" to (1.0 to "m"),
                "km" to (1000.0 to "km"), "kilometers" to (1000.0 to "km"),
                "in" to (0.0254 to "in"), "inch" to (0.0254 to "in"), "inches" to (0.0254 to "in"),
                "ft" to (0.3048 to "ft"), "feet" to (0.3048 to "ft"), "foot" to (0.3048 to "ft"),
                "yd" to (0.9144 to "yd"), "mi" to (1609.344 to "mi"), "mile" to (1609.344 to "mi"), "miles" to (1609.344 to "mi")
            ),
            // Mass -> kg
            mapOf(
                "mg" to (1e-6 to "mg"), "g" to (0.001 to "g"), "gram" to (0.001 to "g"), "grams" to (0.001 to "g"),
                "kg" to (1.0 to "kg"), "kgs" to (1.0 to "kg"), "kilo" to (1.0 to "kg"), "kilos" to (1.0 to "kg"),
                "oz" to (0.0283495 to "oz"), "lb" to (0.45359237 to "lb"), "lbs" to (0.45359237 to "lbs")
            ),
            // Time -> seconds
            mapOf(
                "s" to (1.0 to "sec"), "sec" to (1.0 to "sec"), "secs" to (1.0 to "sec"), "seconds" to (1.0 to "sec"),
                "min" to (60.0 to "min"), "mins" to (60.0 to "min"), "minutes" to (60.0 to "min"),
                "h" to (3600.0 to "hrs"), "hr" to (3600.0 to "hrs"), "hrs" to (3600.0 to "hrs"), "hours" to (3600.0 to "hrs"),
                "d" to (86400.0 to "days"), "day" to (86400.0 to "days"), "days" to (86400.0 to "days")
            ),
            // Volume -> liters
            mapOf(
                "ml" to (0.001 to "mL"), "cl" to (0.01 to "cL"), "l" to (1.0 to "L"), "liter" to (1.0 to "L"), "liters" to (1.0 to "L"),
                "floz" to (0.0295735 to "fl oz"), "cup" to (0.236588 to "cups"), "cups" to (0.236588 to "cups"),
                "gal" to (3.78541 to "gal"), "gallon" to (3.78541 to "gal")
            ),
            // Digital storage -> MB
            mapOf(
                "kb" to (1.0 / 1024.0 to "KB"), "mb" to (1.0 to "MB"),
                "gb" to (1024.0 to "GB"), "tb" to (1024.0 * 1024.0 to "TB")
            )
        )

        for (table in categories) {
            val f = table[fromRaw]
            val t = table[toRaw]
            if (f != null && t != null) {
                val result = (value * f.first) / t.first
                val formatted = formatNumber(result)
                return InstantAnswer(
                    title = "$formatted ${t.second}",
                    subtitle = "${formatNumber(value)} ${f.second}",
                    copyText = "$formatted ${t.second}",
                    badgeRes = com.glasslauncher.R.string.badge_convert
                )
            }
        }
        return null
    }

    private fun normalizeTemp(u: String): String? = when (u) {
        "c", "°c", "celsius" -> "°C"
        "f", "°f", "fahrenheit" -> "°F"
        "k", "kelvin" -> "K"
        else -> null
    }

    // ---- MATH EVALUATOR (0ms offline) ----

    private fun tryMathEvaluation(input: String): InstantAnswer? {
        // Handle "18% of 450"
        val pctRegex = Regex("^([+-]?\\d+(?:\\.\\d+)?)%\\s+of\\s+([+-]?\\d+(?:\\.\\d+)?)$", RegexOption.IGNORE_CASE)
        pctRegex.matchEntire(input)?.let { m ->
            val p = m.groupValues[1].toDoubleOrNull() ?: return null
            val total = m.groupValues[2].toDoubleOrNull() ?: return null
            val res = (p / 100.0) * total
            val fmt = formatNumber(res)
            return InstantAnswer(title = "= $fmt", subtitle = input, copyText = fmt, badgeRes = com.glasslauncher.R.string.badge_math)
        }

        // Only evaluate expressions that contain at least one operator and only math characters
        if (!input.any { it in "+-*/^" }) return null
        if (!input.all { it.isDigit() || it in "+-*/^(). xX" }) return null
        val expr = input.replace('x', '*').replace('X', '*').replace(" ", "")
        val result = runCatching { MathParser(expr).parse() }.getOrNull() ?: return null
        if (!result.isFinite()) return null
        val fmt = formatNumber(result)
        return InstantAnswer(
            title = "= $fmt",
            subtitle = input,
            copyText = fmt,
            badgeRes = com.glasslauncher.R.string.badge_math
        )
    }

    // ---- CURRENCY CONVERTER (Frankfurter API — free, no key) ----

    private fun tryCurrencyConversion(input: String): InstantAnswer? {
        val currencies = setOf("eur", "usd", "gbp", "jpy", "chf", "cad", "aud", "sek", "nok", "dkk", "pln", "brl", "inr", "krw", "cny")
        val regex = Regex("^(\\d+(?:[.,]\\d+)?)\\s*([a-zA-Z]{3})\\s+(?:in|to|into|=)\\s+([a-zA-Z]{3})$", RegexOption.IGNORE_CASE)
        val m = regex.matchEntire(input) ?: return null
        val amount = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
        val from = m.groupValues[2].lowercase(Locale.US)
        val to = m.groupValues[3].lowercase(Locale.US)
        if (from !in currencies || to !in currencies || from == to) return null

        val fromUp = from.uppercase(Locale.US)
        val toUp = to.uppercase(Locale.US)
        val body = httpGet("https://api.frankfurter.app/latest?amount=$amount&from=$fromUp&to=$toUp") ?: return null
        val rates = JSONObject(body).optJSONObject("rates") ?: return null
        val converted = rates.optDouble(toUp, Double.NaN)
        if (converted.isNaN()) return null

        val fmt = String.format(Locale.US, "%.2f", converted)
        return InstantAnswer(
            title = "$fmt $toUp",
            subtitle = "${formatNumber(amount)} $fromUp",
            copyText = "$fmt $toUp",
            badgeRes = com.glasslauncher.R.string.badge_currency
        )
    }

    // ---- UNIVERSAL KNOWLEDGE CARD WITH IMAGE (Wikipedia 1-shot search + DuckDuckGo fallback) ----

    private fun fetchWikipediaCard(query: String): InstantAnswer? {
        if (query.length < 3 || query.all { it.isDigit() || it in "+-*/. " }) return null
        val encoded = URLEncoder.encode(query, "UTF-8")

        // 1. Single-shot Wikipedia search + extract + thumbnail (handles typos & lowercase!)
        val wikiUrl = "https://en.wikipedia.org/w/api.php?action=query&format=json" +
            "&generator=search&gsrsearch=$encoded&gsrlimit=1" +
            "&prop=extracts|pageimages|info&exintro=1&explaintext=1&exsentences=2" +
            "&piprop=thumbnail&pithumbsize=320&inprop=url"
        val body = httpGet(wikiUrl)
        if (body != null) {
            val pages = runCatching {
                JSONObject(body).optJSONObject("query")?.optJSONObject("pages")
            }.getOrNull()
            val firstKey = pages?.keys()?.let { if (it.hasNext()) it.next() else null }
            val pageObj = firstKey?.let { pages.optJSONObject(it) }
            if (pageObj != null) {
                val displayTitle = pageObj.optString("title").trim()
                val extract = pageObj.optString("extract").trim()
                if (displayTitle.isNotBlank() && extract.isNotBlank()) {
                    val thumbUrl = pageObj.optJSONObject("thumbnail")?.optString("source")?.takeIf { it.isNotBlank() }
                    val pageUrl = pageObj.optString("fullurl").takeIf { it.isNotBlank() }
                    val imgBitmap = thumbUrl?.let { downloadBitmap(it) }
                    return InstantAnswer(
                        title = displayTitle,
                        subtitle = "Wikipedia",
                        detail = extract,
                        imageBitmap = imgBitmap,
                        openUrl = pageUrl ?: "https://en.wikipedia.org/wiki/${URLEncoder.encode(displayTitle.replace(' ', '_'), "UTF-8")}",
                        badgeRes = com.glasslauncher.R.string.badge_info
                    )
                }
            }
        }

        // 2. DuckDuckGo Instant Answer fallback (definitions, quick facts, pop culture)
        val ddgBody = httpGet("https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1") ?: return null
        val ddg = runCatching { JSONObject(ddgBody) }.getOrNull() ?: return null
        val heading = ddg.optString("Heading").trim()
        val abstractText = ddg.optString("AbstractText").trim()
        val answer = ddg.optString("Answer").trim()
        val abstractUrl = ddg.optString("AbstractURL").trim().takeIf { it.isNotBlank() }
        val imgRel = ddg.optString("Image").trim()
        val imgUrl = when {
            imgRel.startsWith("http") -> imgRel
            imgRel.startsWith("/") -> "https://duckduckgo.com$imgRel"
            else -> null
        }

        return when {
            answer.isNotBlank() -> InstantAnswer(
                title = answer,
                subtitle = query,
                copyText = answer,
                badgeRes = com.glasslauncher.R.string.drawer_answer
            )
            heading.isNotBlank() && abstractText.isNotBlank() -> InstantAnswer(
                title = heading,
                subtitle = ddg.optString("AbstractSource"),
                detail = abstractText,
                imageBitmap = imgUrl?.let { downloadBitmap(it) },
                openUrl = abstractUrl,
                badgeRes = com.glasslauncher.R.string.badge_info
            )
            else -> null
        }
    }

    private fun httpGet(urlStr: String): String? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 2500
            readTimeout = 3000
            setRequestProperty("User-Agent", "Orvyn/1.4 (Android)")
        }
        try {
            if (conn.responseCode != 200) return null
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun downloadBitmap(urlStr: String): ImageBitmap? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            instanceFollowRedirects = true
            connectTimeout = 2500
            readTimeout = 3000
            setRequestProperty("User-Agent", "Orvyn/1.4 (Android)")
        }
        try {
            if (conn.responseCode != 200) return null
            conn.inputStream.use { BitmapFactory.decodeStream(it)?.asImageBitmap() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun formatNumber(value: Double): String {
        val rounded = value.roundToLong()
        return if (abs(value - rounded) < 1e-6) {
            rounded.toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    private class MathParser(private val s: String) {
        private var pos = 0

        fun parse(): Double {
            val v = parseExpression()
            if (pos != s.length) error("Unexpected char")
            return v
        }

        private fun parseExpression(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; x += parseTerm() }
                    '-' -> { pos++; x -= parseTerm() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < s.length) {
                when (s[pos]) {
                    '*' -> { pos++; x *= parseFactor() }
                    '/' -> { pos++; x /= parseFactor() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos < s.length && s[pos] == '+') { pos++; return parseFactor() }
            if (pos < s.length && s[pos] == '-') { pos++; return -parseFactor() }
            var x: Double
            if (pos < s.length && s[pos] == '(') {
                pos++
                x = parseExpression()
                if (pos < s.length && s[pos] == ')') pos++
            } else {
                val start = pos
                while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
                if (start == pos) error("Expected number")
                x = s.substring(start, pos).toDouble()
            }
            if (pos < s.length && s[pos] == '^') {
                pos++
                x = x.pow(parseFactor())
            }
            return x
        }
    }
}
