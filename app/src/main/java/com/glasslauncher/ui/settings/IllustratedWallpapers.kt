package com.glasslauncher.ui.settings

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// Shared portrait coordinates keep compositions consistent between the grid and the device.
internal fun DrawScope.illustration(content: DrawScope.() -> Unit) {
    clipRect { scale(size.width / 1000f, size.height / 2000f, Offset.Zero, content) }
}

private fun DrawScope.sky(top: Color, middle: Color, bottom: Color) {
    drawRect(Brush.verticalGradient(listOf(top, middle, bottom), endY = 2000f), size = Size(1000f, 2000f))
}

private fun DrawScope.halo(center: Offset, radius: Float, color: Color) {
    drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center, radius), radius, center)
}

private fun DrawScope.stars(seed: Int, limit: Int, time: Float, detail: Float) {
    val random = Random(seed)
    repeat((190 * detail).toInt()) {
        val pt = Offset(random.nextFloat() * 1000, random.nextFloat() * limit)
        drawCircle(Color.White.copy(alpha = random.nextFloat() * (0.62f + 0.34f * sin(time * 1.5f + it * 2.43f))), random.nextFloat() * 2.6f, pt)
        if (it % 27 == 0) {
            drawLine(Color.White, pt - Offset(0f, 8f), pt + Offset(0f, 8f), 1.5f)
            drawLine(Color.White, pt - Offset(5f, 0f), pt + Offset(5f, 0f), 1.5f)
        }
    }
}

internal fun DrawScope.orbitalDawn(time: Float = 0f, detail: Float = 1f) = illustration {
    sky(Color(0xFF08091E), Color(0xFF35205B), Color(0xFF120B23))
    stars(8, 2000, time, detail)
    val p = Offset(620f, 718f)
    halo(p, 660f, Color(0xFF9A5ECA))
    rotate(-26f + 5f * sin(time * 0.28f), p) {
        fun rings(start: Float) {
            repeat(34) {
                val r = 391f + it * 7f
                if (it !in 18..21) drawArc(
                    if (it % 3 == 0) Color(0xD5FFCEA2) else Color(0x88BC9CFD),
                    start, 180f, false, p - Offset(r, r * 0.23f), Size(2 * r, r * 0.46f),
                    style = Stroke(if (it % 4 == 0) 7f else 2f)
                )
            }
        }
        rings(180f)
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFE6AC), Color(0xFFFF946E),
            Color(0xFFC65388), Color(0xFF381B62), Color(0xFF100B24)), p - Offset(175f, 220f), 530f), 305f, p)
        if (time > 0f) {
            // Differential drift of the cloud belts across the lit hemisphere.
            clipPath(Path().apply { addOval(androidx.compose.ui.geometry.Rect(p, 304f)) }) {
                repeat(9) { i ->
                    val y = p.y - 235f + i * 55f
                    val shift = 70f * sin(time * (0.16f + i * 0.012f) + i)
                    drawPath(Path().apply {
                        moveTo(p.x - 332f, y)
                        cubicTo(p.x - 140f + shift, y + 84f, p.x + 82f + shift, y + 38f, p.x + 350f, y - 25f)
                    }, Color.White.copy(alpha = 0.07f), style = Stroke(4f + i % 3 * 6f))
                }
            }
        }
        rings(0f)
    }
    val moon = Offset(170f * sin(time * 0.24f), 72f * sin(time * 0.46f))
    drawCircle(Brush.radialGradient(listOf(Color(0xFFFFDCB2), Color(0xFF2C1A51)), Offset(159f, 1167f) + moon, 65f),
        45f, Offset(181f, 1196f) + moon)
    halo(Offset(800f, 2340f), 780f, Color(0xFFE78DA2))
    drawCircle(Color(0xFF100E29), 620f, Offset(800f, 2340f))
}

internal fun DrawScope.koiPond(time: Float = 0f, detail: Float = 1f) = illustration {
    sky(Color(0xFF04272C), Color(0xFF096566), Color(0xFF021B29))
    val rand = Random(23)
    repeat((42 * detail).toInt()) {
        val p = Offset(rand.nextFloat() * 1000, rand.nextFloat() * 2000)
        drawCircle(Color(0x4455D6C1), rand.nextFloat() * 8 + 2, p, style = Stroke(1.8f))
    }
    val flick = sin(time * 3.4f) * 28f
    fun fish(x: Float, y: Float, angle: Float, red: Color) = translate(x, y) {
        rotate(angle, Offset.Zero) {
            val fin = Color(0xB9FFEBCD)
            drawPath(Path().apply {
                moveTo(-48f, 148f)
                cubicTo(-135f, 199f, -44f, 240f, -102f + flick, 287f)
                quadraticTo(-45f, 265f, -32f, 220f)
                quadraticTo(-12f, 273f, 38f + flick, 260f)
                quadraticTo(-19f, 222f, -48f, 148f)
            }, fin)
            for (sign in listOf(-1f, 1f)) scale(sign, 1f, Offset.Zero) {
                drawPath(Path().apply {
                    moveTo(40f, -90f)
                    quadraticTo(125f, -88f, 131f, -6f)
                    quadraticTo(63f, -6f, 40f, -50f)
                }, fin)
            }
            val body = Path().apply {
                moveTo(-45f + flick * 0.25f, 195f)
                cubicTo(-105f, 90f, -19f, 41f, -55f, -81f)
                cubicTo(-94f, -239f, 76f, -265f, 71f, -84f)
                cubicTo(73f, 41f, -39f, 88f, -45f, 195f)
            }
            translate(12f, 21f) { drawPath(body, Color(0x4401161C)) }
            drawPath(body, Brush.horizontalGradient(listOf(Color(0xFF8FBBAD), Color(0xFFFFF8E3), Color(0xFFF5CEAC)), -80f, 80f))
            clipPath(body) {
                for (p in listOf(Offset(-20f,-174f), Offset(41f,-77f), Offset(8f,-50f), Offset(-42f,44f)))
                    drawCircle(red, 42f, p)
                for (i in 0..4) drawCircle(Color(0xFF282931), 9f + i, Offset(17f * sin(i * 3.8f), i * 41f - 115f))
            }
            for (sign in listOf(-1, 1)) drawCircle(Color(0xFF161623), 6f, Offset(50f * sign, -149f))
        }
    }
    val phase = time * 0.23f
    fun swim(a: Float, color: Color) {
        val x = 500f + 298f * sin(a)
        val y = 854f + 462f * cos(a)
        val angle = kotlin.math.atan2(298f * cos(a), 462f * sin(a)) * 57.29578f
        fish(x, y, angle + 3f * sin(time * 2.7f), color)
    }
    if (time == 0f) {
        fish(710f, 650f, 28f, Color(0xFFFF5424))
        fish(288f, 1050f, 212f, Color(0xFFFFAC25))
    } else {
        swim(phase + 2.04f, Color(0xFFFF5424))
        swim(phase - 1.10f, Color(0xFFFFAC25))
    }
    for (p in listOf(Offset(807f, 465f), Offset(213f, 1220f))) {
        repeat(3) {
            val ripple = (time * 0.21f + it / 3f) % 1f
            drawCircle(Color.White.copy(alpha = 0.25f * (1f - ripple)), 37f + ripple * 175f, p, style = Stroke(2.4f))
        }
    }
    for (p in listOf(Offset(40f, 430f), Offset(176f, 580f), Offset(917f, 1440f), Offset(682f, 1580f), Offset(785f, 1790f))) {
        val r = rand.nextFloat() * 80 + 115
        drawArc(Brush.radialGradient(listOf(Color(0xFF74AD66), Color(0xFF124C42)), p, r),
            rand.nextFloat() * 360f, 328f, true, p - Offset(r, r), Size(2*r, 2*r))
    }
    val lotus = Offset(793f + sin(time * 0.7f) * 9f, 1600f)
    repeat(15) { rotate(it * 137.5f, lotus) {
        val length = 114f - it * 4f
        drawOval(if (it < 9) Color(0xFFF58A9D) else Color(0xFFFFDFD2), lotus - Offset(20f, length), Size(40f, length))
    } }
    drawCircle(Color(0xFFFFCB60), 17f, lotus)
}

private fun DrawScope.ridge(base: Float, amplitude: Float, color: Color, seed: Int) {
    val random = Random(seed)
    drawPath(Path().apply {
        moveTo(0f, 2000f)
        for (x in 0..1000 step 8) lineTo(x.toFloat(), base + amplitude *
            (sin(x / 178f + seed) + 0.4f * cos(x / 79f + seed) + random.nextFloat() * 0.11f))
        lineTo(1000f, 2000f)
        close()
    }, color)
}

internal fun DrawScope.signalPeak(time: Float = 0f, detail: Float = 1f) = illustration {
    sky(Color(0xFF162944), Color(0xFFEF8154), Color(0xFFFFD18B))
    stars(32, 490, time, detail)
    halo(Offset(280f, 686f), 399f, Color(0xFFFFA238))
    drawCircle(Color(0xFFFFE8B3), 165f, Offset(280f, 686f))
    if (time > 0f) {
        repeat((7 * detail).toInt()) { i ->
            val x = (time * (22f + i * 1.8f) + 77f * i) % 1240f - 120f
            val y = 412f + 49f * sin(i * 7f) + 22f * cos(time * 0.67f + i)
            val flap = 12f * sin(time * 3.4f + i)
            drawPath(Path().apply {
                moveTo(x - 19f, y + flap)
                quadraticTo(x - 7f, y - 5f, x, y + 5f)
                quadraticTo(x + 7f, y - 5f, x + 19f, y + flap)
            }, Color(0xFF2D2337), style = Stroke(3f))
        }
    }
    ridge(790f, 120f, Color(0xFFAB5352), 8)
    ridge(903f, 131f, Color(0xFF743C50), 6)
    ridge(1040f, 100f, Color(0xFF412D47), 3)
    val ink = Color(0xFF181E35)
    translate(717f, 752f) {
        for (side in listOf(-1f, 1f)) {
            drawLine(ink, Offset(side * 67f, 0f), Offset(side * 109f, 432f), 18f)
            repeat(3) { drawLine(ink, Offset(side * (67 + it*14), it * 136f),
                Offset(-side * (81 + it*14), (it+1) * 136f), 9f) }
        }
        drawRect(ink, Offset(-140f, -18f), Size(280f, 24f))
        drawRect(ink, Offset(-104f,-106f), Size(208f, 94f))
        repeat(6) { drawRect(Color(0xFFFFCA73), Offset(-94f + it * 32f,-97f), Size(26f, 50f)) }
        drawPath(Path().apply { moveTo(-140f,-106f); lineTo(0f,-168f); lineTo(140f,-106f); close() }, ink)
        drawLine(ink, Offset(0f,-165f), Offset(0f,-260f), 5f)
        halo(Offset(0f,-260f), 60f + 33f * sin(time * 3f), Color(0xFFFF4C34))
        drawCircle(Color.White, 5f, Offset(0f,-260f))
    }
    ridge(1140f, 76f, ink, 5)
    val random = Random(213)
    repeat(55) {
        val x = random.nextFloat() * 1000f
        val h = random.nextFloat() * 325f + 60f
        val y = 1310f + random.nextFloat() * 245f
        repeat(4) { i ->
            val w = h * (0.08f + i * 0.031f)
            val top = y - h + i * h * 0.19f
            drawPath(Path().apply { moveTo(x,top); lineTo(x+w,top+h*0.49f); lineTo(x-w,top+h*0.49f); close() }, Color(0xFF0A1426))
        }
    }
    ridge(1410f, 60f, Color(0xFF0A1426), 13)
}

internal fun DrawScope.sakuraTram(time: Float = 0f, detail: Float = 1f) = illustration {
    sky(Color(0xFF2A2145), Color(0xFFFFA59C), Color(0xFF272144))
    drawCircle(Color(0xFFFFD5AC), 130f, Offset(670f, 706f))
    ridge(880f, 102f, Color(0xFF875775), 4)
    val ink = Color(0xFF211C38)
    val rand = Random(7)
    repeat(22) {
        val y = 862f + rand.nextFloat() * 146
        drawRect(Color(0xFF493351), Offset(50f * it, y), Size(58f, 300f))
    }
    drawRect(ink, Offset(0f,1144f), Size(1000f,856f))
    for (x in listOf(129f, 919f)) {
        drawLine(ink, Offset(x,620f), Offset(x,1150f), 12f)
        drawLine(ink, Offset(x-75,666f), Offset(x+75,666f), 9f)
    }
    repeat(3) { drawPath(Path().apply {
        moveTo(-20f, 629f + it*19)
        quadraticTo(500f, 854f + it*31, 1020f, 618f + it*19)
    }, ink, style = Stroke(3f)) }
    translate(68f + 62f * sin(time * 0.24f), 906f) {
        drawRoundRect(ink, Offset(0f,8f), Size(747f,230f), CornerRadius(31f))
        drawRoundRect(Color(0xFFF6D6B0), Offset(0f,0f), Size(747f,198f), CornerRadius(28f))
        drawRect(Color(0xFFBA384C), Offset(0f,132f), Size(747f,53f))
        repeat(10) { i ->
            val x = 16f + i * 72f
            drawRoundRect(ink, Offset(x,24f), Size(64f,91f), CornerRadius(8f))
            drawRect(Color(0xFFFFA752), Offset(x+5,30f), Size(54f,72f))
            drawRect(ink, Offset(x+29,30f), Size(4f,72f))
        }
        for (x in listOf(700f, 739f)) {
            halo(Offset(x,156f), 82f, Color(0xFFFF9E53))
            drawCircle(Color(0xFFFFF0C1), 10f, Offset(x,156f))
        }
    }
    for (i in 0..3) drawLine(Color(0xFF855365), Offset(0f,1150f+i*8), Offset(1000f,1150f+i*8), 3f)
    repeat(7) { i ->
        val end = Offset(740f - 98f*i, 250f + i*82)
        drawLine(ink, Offset(-40f, 50f), end, 14f, StrokeCap.Round)
        repeat((42 * detail).toInt()) {
            val p = end + Offset(rand.nextFloat()*265-150,rand.nextFloat()*202-123)
            drawCircle(if (it % 3 == 0) Color(0xFFE783A3) else Color(0xFFB75680), rand.nextFloat()*37f+4f,p)
        }
    }
    repeat((104 * detail).toInt()) {
        val drift = time * (15f + it % 9) + 31f * sin(time * 0.9f + it)
        val p = Offset((rand.nextFloat() * 1000 + drift + 1040f) % 1040f - 20f,
            (rand.nextFloat() * 2000 + time * (38f + it % 23)) % 2040f - 20f)
        rotate(rand.nextFloat()*180 + time * (29 + it % 45),p) { drawOval(Color(0xFFFFBAD1),p,Size(6f,14f)) }
    }
}

internal fun DrawScope.decoNocturne() = illustration {
    sky(Color(0xFF091819), Color(0xFF13413A), Color(0xFF061A21))
    val gilt = Brush.horizontalGradient(listOf(Color(0xFF885835), Color(0xFFFFE3A4), Color(0xFFAD7037)),0f,1000f)
    for (row in 0..6) for (col in -1..2) {
        val p = Offset(col * 500f + if (row % 2 == 0) 250f else 0f, row * 340f + 130f)
        drawCircle(Color(0xFF0C2928), 302f,p)
        repeat(5) { drawCircle(gilt, 302f - it*12f, p, style = Stroke(if (it == 2) 7f else 2f)) }
        for (i in -8..8) rotate(i * 10f,p) {
            drawLine(gilt,p,p-Offset(0f,246f),2f)
            drawOval(gilt,p-Offset(11f,240f),Size(22f,90f),style = Stroke(3f))
        }
        drawCircle(gilt,44f,p)
    }
    drawRect(Brush.verticalGradient(listOf(Color(0xBB041318), Color.Transparent, Color(0xDD041318)),endY=2000f), size=Size(1000f,2000f))
}

internal fun DrawScope.citrusPress() = illustration {
    sky(Color(0xFF214335),Color(0xFF12604F),Color(0xFF092C30))
    val rand = Random(58)
    for ((i,p) in listOf(Offset(109f,831f),Offset(896f,521f),Offset(611f,1282f),Offset(67f,1833f)).withIndex()) {
        val r = if (i == 2) 305f else 236f
        rotate(i * 82f + 14f,p) {
            drawOval(Color(0xFF87AB54),p-Offset(24f,r+160f),Size(90f,235f))
            drawOval(Color(0xFF477E3F),p-Offset(164f,r+87f),Size(186f,89f))
            drawCircle(Color(0xFFF99526),r,p)
            drawCircle(Color(0xFFFFE5B0),r-15,p)
            repeat(10) { j ->
                val color = if (i % 2 == 0) Color(0xFFFF6643) else Color(0xFFFFB221)
                drawArc(color.copy(alpha=0.76f+rand.nextFloat()*0.24f),j*36f,34f,true,
                    p-Offset(r-31,r-31),Size(2*r-62,2*r-62))
            }
            drawCircle(Color(0xFFFFE5B0),24f,p)
            repeat(190) {
                val angle = rand.nextFloat()*6.283f
                val point = p + Offset(cos(angle),sin(angle))*(rand.nextFloat()*(r-67)+28f)
                drawCircle(Color(0x55FFF2C4),rand.nextFloat()*4f,point)
            }
        }
    }
}
