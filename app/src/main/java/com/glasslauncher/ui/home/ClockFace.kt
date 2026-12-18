package com.glasslauncher.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
        ClockStyle.FLIP -> Row(modifier, horizontalArrangement = Arrangement.spacedBy((baseSizeSp * 0.065f).dp)) {
            time.split(':').forEachIndexed { index, digits ->
                Box(
                    Modifier.background(
                        Brush.verticalGradient(listOf(Color(0xFF353641), Color(0xFF13151D))),
                        RoundedCornerShape((baseSizeSp * 0.14f).dp)
                    ).drawWithContent {
                        drawContent()
                        drawLine(Color.Black.copy(alpha = 0.72f), Offset(0f, center.y),
                            Offset(size.width, center.y), size.height * 0.028f)
                    }.padding(horizontal = (baseSizeSp * 0.11f).dp, vertical = (baseSizeSp * 0.06f).dp)
                ) {
                    Text(digits.padStart(2, '0'), style = style(baseSizeSp * 0.83f, FontWeight.Bold,
                        if (index == 0) white else accent, FontFamily.Monospace, -2f), maxLines = 1)
                }
            }
        }
        ClockStyle.ORBIT -> Row(modifier, verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((baseSizeSp * 0.12f).dp)) {
            Canvas(Modifier.size(baseSizeSp.dp)) {
                val r = size.minDimension / 2f
                fun point(ticks: Float, radius: Float): Offset {
                    val angle = ticks * kotlin.math.PI / 30
                    return center + Offset(kotlin.math.sin(angle).toFloat(), -kotlin.math.cos(angle).toFloat()) * (r * radius)
                }
                drawCircle(Color.Black.copy(alpha = 0.28f))
                drawCircle(white.copy(alpha = 0.26f), r * 0.94f, style = Stroke(r * 0.055f))
                drawArc(accent, -90f, minute * 6f, false, topLeft = Offset(r * 0.06f, r * 0.06f),
                    size = size * 0.94f, style = Stroke(r * 0.10f, cap = StrokeCap.Round))
                repeat(12) { drawCircle(white, r * 0.035f, point(it * 5f, 0.75f)) }
                drawLine(white, center, point((hour % 12) * 5 + minute / 12f, 0.44f), r * 0.12f, StrokeCap.Round)
                drawLine(accent, center, point(minute.toFloat(), 0.66f), r * 0.085f, StrokeCap.Round)
                drawCircle(white, r * 0.08f)
            }
            Text(time, style = style(baseSizeSp * 0.64f, FontWeight.Medium), maxLines = 1)
        }
        ClockStyle.MATRIX -> MatrixClock(time, accent, baseSizeSp, bold, modifier)
        ClockStyle.RUNWAY -> Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Text(time.substringBefore(':'), style = style(baseSizeSp, FontWeight.Black, spacing = -3f)
                .copy(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic))
            Text(" / ", style = style(baseSizeSp * 0.74f, FontWeight.Thin, accent))
            Text(time.substringAfter(':'), style = style(baseSizeSp * 0.90f, FontWeight.Light, family = FontFamily.Serif))
        }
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

// Five columns per digit, with a separate three-column separator.
private val clockPixels = arrayOf(
    intArrayOf(14,17,19,21,25,17,14), intArrayOf(4,12,4,4,4,4,14),
    intArrayOf(14,17,1,2,4,8,31), intArrayOf(30,1,1,14,1,1,30),
    intArrayOf(2,6,10,18,31,2,2), intArrayOf(31,16,16,30,1,1,30),
    intArrayOf(14,16,16,30,17,17,14), intArrayOf(31,1,2,4,8,8,8),
    intArrayOf(14,17,17,14,17,17,14), intArrayOf(14,17,17,15,1,1,14)
)

@Composable
private fun MatrixClock(time: String, accent: Color, base: Float, bold: Boolean, modifier: Modifier) {
    val columns = (time.length - 1) * 6 + 1
    Canvas(modifier.size((base * columns / 9f).dp, (base * 7f / 9f).dp)
        .semantics { contentDescription = time }) {
        val unit = minOf(size.width / columns, size.height / 7f)
        var x = 0
        for (c in time) {
            if (c == ':') {
                for (y in listOf(2, 4)) drawCircle(Color.White, unit * 0.42f, Offset((x + 0.5f) * unit, (y + 0.5f) * unit))
                x += 2
            } else {
                clockPixels[c.digitToInt()].forEachIndexed { y, bits ->
                    repeat(5) { col ->
                        val on = bits and (16 shr col) != 0
                        drawCircle(if (on) accent else Color.White.copy(alpha = 0.09f),
                            unit * (if (bold) 0.48f else 0.39f), Offset((x + col + 0.5f) * unit, (y + 0.5f) * unit))
                    }
                }
                x += 6
            }
        }
    }
}
