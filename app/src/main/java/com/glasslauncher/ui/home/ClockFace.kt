package com.glasslauncher.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.ClockStyle

internal fun resolveClockWeight(weight: FontWeight, bold: Boolean): FontWeight {
    if (!bold) return weight
    return if (weight >= FontWeight.Bold) FontWeight.ExtraBold else FontWeight.Bold
}

/**
 * The one clock used everywhere (Home, Settings previews, theme previews), so every style looks
 * the same wherever you see it. [baseSizeSp] is the size of the Minimal style; others scale from it.
 */
@Composable
fun ClockFace(
    style: ClockStyle,
    hour: Int,
    minute: Int,
    use24h: Boolean,
    accent: Color,
    fontFamily: FontFamily,
    baseSizeSp: Float,
    modifier: Modifier = Modifier,
    shadow: Shadow? = null,
    bold: Boolean = false
) {
    val time = clockTimeText(hour, minute, use24h)
    val white = Color.White.copy(alpha = 0.98f)
    fun style(size: Float, weight: FontWeight, color: Color = white, family: FontFamily = fontFamily, spacing: Float = -1f) = TextStyle(
        color = color,
        fontSize = size.sp,
        fontWeight = resolveClockWeight(weight, bold),
        fontFamily = family,
        letterSpacing = (spacing * size / 48f).sp,
        lineHeight = (size * 1.05f).sp,
        shadow = shadow
    )
    when (style) {
        ClockStyle.HIDDEN -> Unit
        ClockStyle.BOLD_MODERN -> Text(time, modifier = modifier, style = style(baseSizeSp * 1.04f, FontWeight.Bold, spacing = -2f))
        ClockStyle.MONO_TECH -> Text(
            time, modifier = modifier,
            style = style(baseSizeSp * 0.875f, FontWeight.Medium, accent, FontFamily.Monospace, spacing = 1.5f)
        )
        ClockStyle.CLASSIC_SERIF -> Text(time, modifier = modifier, style = style(baseSizeSp * 1.04f, FontWeight.Light, family = FontFamily.Serif, spacing = -0.5f))
        ClockStyle.STACKED_VERTICAL -> Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy((-baseSizeSp * 0.12f).dp)) {
            Text(time.substringBefore(':').padStart(2, '0'), style = style(baseSizeSp * 0.875f, FontWeight.Bold, spacing = -1.5f))
            Text(time.substringAfter(':'), style = style(baseSizeSp * 0.875f, FontWeight.Light, accent, spacing = -1.5f))
        }
        ClockStyle.SPLIT_ACCENT -> Row(modifier = modifier) {
            Text(time.substringBefore(':'), style = style(baseSizeSp, FontWeight.SemiBold))
            Text(":", style = style(baseSizeSp, FontWeight.Light, white.copy(alpha = 0.55f)))
            Text(time.substringAfter(':'), style = style(baseSizeSp, FontWeight.Light, accent))
        }
        ClockStyle.NEON_GLOW -> Text(
            time, modifier = modifier,
            style = style(baseSizeSp, FontWeight.Medium, accent).copy(
                shadow = Shadow(color = accent.copy(alpha = 0.85f), offset = Offset.Zero, blurRadius = baseSizeSp * 0.6f)
            )
        )
        ClockStyle.OUTLINE -> Text(
            time, modifier = modifier,
            style = style(baseSizeSp * 1.04f, FontWeight.Bold, spacing = -1.5f).copy(
                drawStyle = Stroke(width = (baseSizeSp / if (bold) 14f else 24f).coerceAtLeast(if (bold) 1.8f else 1f))
            )
        )
        ClockStyle.WORDS -> {
            val (first, second) = clockWords(
                hour,
                minute,
                androidx.compose.ui.res.stringArrayResource(com.glasslauncher.R.array.clock_words_hours).toList(),
                androidx.compose.ui.res.stringArrayResource(com.glasslauncher.R.array.clock_words_templates).toList()
            )
            Column(modifier = modifier) {
                Text(first, style = style(baseSizeSp * 0.52f, FontWeight.SemiBold, spacing = -0.5f))
                Text(second, style = style(baseSizeSp * 0.52f, FontWeight.Light, accent, spacing = -0.5f))
            }
        }
        ClockStyle.MINIMAL_LIGHT -> Text(time, modifier = modifier, style = style(baseSizeSp, FontWeight.Light))
    }
}

/** "09:41" or "9:41". */
fun clockTimeText(hour: Int, minute: Int, use24h: Boolean): String {
    val h = if (use24h) hour else ((hour + 11) % 12) + 1
    val hText = if (use24h) h.toString().padStart(2, '0') else h.toString()
    return "$hText:${minute.toString().padStart(2, '0')}"
}

/** English word-clock data; other languages come from res/values-<lang> string arrays. */
val ENGLISH_CLOCK_HOURS = listOf(
    "twelve", "one", "two", "three", "four", "five", "six",
    "seven", "eight", "nine", "ten", "eleven"
)
val ENGLISH_CLOCK_TEMPLATES = listOf(
    "{h}|o'clock|0", "five past|{h}|0", "ten past|{h}|0", "quarter past|{h}|0", "twenty past|{h}|0", "twenty-five past|{h}|0",
    "half past|{h}|0", "twenty-five to|{h}|1", "twenty to|{h}|1", "quarter to|{h}|1", "ten to|{h}|1", "five to|{h}|1"
)

/**
 * The time in words, rounded to the nearest five minutes, over two lines. [templates] holds one
 * "line one|line two|hour offset" per five minutes, so each language can phrase it its own way
 * (Dutch and German count "half" towards the next hour).
 */
fun clockWords(
    hour: Int,
    minute: Int,
    hours: List<String> = ENGLISH_CLOCK_HOURS,
    templates: List<String> = ENGLISH_CLOCK_TEMPLATES
): Pair<String, String> {
    val rounded = ((minute + 2) / 5) * 5
    val step = rounded / 5
    val (one, two, offset) = templates[step % 12].split("|").let { Triple(it[0], it[1], it.getOrElse(2) { "0" }.toInt()) }
    val shift = offset + if (step == 12) 1 else 0
    val h = hours[(((hour + shift) % 12) + 12) % 12]
    return one.replace("{h}", h) to two.replace("{h}", h)
}
