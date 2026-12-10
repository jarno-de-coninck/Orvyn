package com.glasslauncher.ui.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import com.glasslauncher.ui.settings.PresetArtwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders any of the 16 procedural PresetArtwork themes into a crisp high-resolution Bitmap
 * and applies it directly to Android's system WallpaperManager so Recents, transitions, and
 * the system wallpaper match the chosen theme seamlessly.
 */
object PresetWallpaperRenderer {

    suspend fun applyThemeAsSystemWallpaper(
        context: Context,
        artwork: PresetArtwork
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val dm = context.resources.displayMetrics
            val w = dm.widthPixels.coerceIn(720, 1440)
            val h = dm.heightPixels.coerceIn(1440, 3200)
            val bmp = renderToBitmap(artwork, w, h)
            try {
                val wm = WallpaperManager.getInstance(context)
                wm.setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM)
                true
            } finally {
                bmp.recycle()
            }
        }.getOrDefault(false)
    }

    fun renderToBitmap(artwork: PresetArtwork, width: Int, height: Int): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val w = width.toFloat()
        val h = height.toFloat()
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val dp = w / 390f

        when (artwork) {
            PresetArtwork.CRYSTAL_MIST -> {
                fillVGrad(c, w, h, intArrayOf(0xFF0C1826.toInt(), 0xFF1A314A.toInt(), 0xFF0E1722.toInt()))
                drawRadialGlow(c, w * 0.78f, h * 0.28f, w * 0.58f, 0x5C7DD3FC)
                drawRadialGlow(c, w * 0.25f, h * 0.76f, w * 0.55f, 0x3D38BDF8)
            }

            PresetArtwork.SYNTHWAVE_SUN -> {
                fillVGrad(c, w, h, intArrayOf(0xFF120624.toInt(), 0xFF3B0D48.toInt(), 0xFF140726.toInt()))
                val sx = w * 0.68f
                val sy = h * 0.56f
                val sr = w * 0.34f
                p.style = Paint.Style.FILL
                p.shader = LinearGradient(sx, sy - sr, sx, sy + sr, intArrayOf(0xFFFFD166.toInt(), 0xFFFF4D94.toInt(), 0xFF9333EA.toInt()), null, Shader.TileMode.CLAMP)
                c.drawCircle(sx, sy, sr, p)
                p.shader = null
                p.color = 0xFF1A0830.toInt()
                for (i in 0..4) {
                    val stripeY = sy + sr * (0.12f + i * 0.18f)
                    c.drawRect(sx - sr, stripeY, sx + sr, stripeY + 4f * dp, p)
                }
                val horizonY = h * 0.68f
                p.color = 0xFF0E0520.toInt()
                c.drawRect(0f, horizonY, w, h, p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.5f * dp
                p.color = 0x5922D3EE
                for (i in 0..6) {
                    val y = horizonY + (h - horizonY) * (i / 6f) * (i / 6f)
                    c.drawLine(0f, y, w, y, p)
                }
                p.color = 0x52FF4D94
                for (i in -3..3) {
                    c.drawLine(w * 0.5f + i * w * 0.14f, horizonY, w * 0.5f + i * w * 0.52f, h, p)
                }
            }

            PresetArtwork.CRIMSON_MOON -> {
                fillVGrad(c, w, h, intArrayOf(0xFF140A0D.toInt(), 0xFF2B1016.toInt(), 0xFF0B070A.toInt()))
                p.style = Paint.Style.FILL
                p.color = 0xD9DC2626.toInt()
                c.drawCircle(w * 0.72f, h * 0.36f, w * 0.28f, p)
                val m1 = Path().apply {
                    moveTo(0f, h * 0.74f); lineTo(w * 0.32f, h * 0.56f); lineTo(w * 0.68f, h * 0.70f)
                    lineTo(w, h * 0.54f); lineTo(w, h); lineTo(0f, h); close()
                }
                p.color = 0xFF1A0D12.toInt()
                c.drawPath(m1, p)
                val m2 = Path().apply {
                    moveTo(0f, h * 0.84f); lineTo(w * 0.45f, h * 0.68f); lineTo(w * 0.85f, h * 0.80f)
                    lineTo(w, h * 0.74f); lineTo(w, h); lineTo(0f, h); close()
                }
                p.color = 0xFF090608.toInt()
                c.drawPath(m2, p)
            }

            PresetArtwork.NORTHERN_AURORA -> {
                fillVGrad(c, w, h, intArrayOf(0xFF040D14.toInt(), 0xFF071F26.toInt(), 0xFF050A10.toInt()))
                p.style = Paint.Style.STROKE
                p.strokeCap = Paint.Cap.ROUND
                for (i in 0..3) {
                    val path = Path().apply {
                        moveTo(-w * 0.1f, h * (0.28f + i * 0.12f))
                        cubicTo(w * 0.3f, h * (0.12f + i * 0.10f), w * 0.65f, h * (0.48f + i * 0.08f), w * 1.1f, h * (0.22f + i * 0.14f))
                    }
                    p.strokeWidth = (42f - i * 6f) * dp
                    p.shader = LinearGradient(0f, 0f, w, 0f, intArrayOf(0x5910B981, 0x4738BDF8, 0x4D818CF8), null, Shader.TileMode.CLAMP)
                    c.drawPath(path, p)
                }
                p.shader = null
            }

            PresetArtwork.TOPO_CONTOURS -> {
                fillVGrad(c, w, h, intArrayOf(0xFF0C141D.toInt(), 0xFF14212E.toInt(), 0xFF0A1018.toInt()))
                val cx = w * 0.76f
                val cy = h * 0.62f
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.4f * dp
                p.color = 0x247DD3FC
                for (r in 1..10) {
                    val path = Path()
                    val baseR = r * w * 0.095f
                    for (deg in 0..360 step 10) {
                        val rad = deg * PI / 180.0
                        val wobble = 1.0 + 0.14 * sin(rad * 3.0 + r) + 0.08 * cos(rad * 5.0)
                        val px = cx + (baseR * wobble * cos(rad)).toFloat()
                        val py = cy + (baseR * wobble * sin(rad) * 1.3f).toFloat()
                        if (deg == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    path.close()
                    c.drawPath(path, p)
                }
            }

            PresetArtwork.CYBER_MATRIX -> {
                c.drawColor(0xFF040D09.toInt())
                p.style = Paint.Style.FILL
                val step = 20f * dp
                var y = step
                while (y < h) {
                    var x = step
                    while (x < w) {
                        val dist = abs(x - w * 0.72f) + abs(y - h * 0.52f)
                        val a = ((0.36f - dist / (w * 1.8f)).coerceIn(0.05f, 0.36f) * 255f).toInt()
                        p.color = Color.argb(a, 0x4A, 0xDE, 0x80)
                        c.drawCircle(x, y, 2.2f * dp, p)
                        x += step
                    }
                    y += step
                }
            }

            PresetArtwork.GOLDEN_DUNES -> {
                fillVGrad(c, w, h, intArrayOf(0xFF23131A.toInt(), 0xFF7C3221.toInt(), 0xFFD97706.toInt()))
                p.style = Paint.Style.FILL
                p.color = 0xD9FEF08A.toInt()
                c.drawCircle(w * 0.74f, h * 0.42f, w * 0.16f, p)
                val d1 = Path().apply {
                    moveTo(0f, h * 0.62f); cubicTo(w * 0.35f, h * 0.54f, w * 0.65f, h * 0.72f, w, h * 0.60f)
                    lineTo(w, h); lineTo(0f, h); close()
                }
                p.color = 0xD992400E.toInt()
                c.drawPath(d1, p)
                val d2 = Path().apply {
                    moveTo(0f, h * 0.78f); cubicTo(w * 0.40f, h * 0.70f, w * 0.75f, h * 0.88f, w, h * 0.76f)
                    lineTo(w, h); lineTo(0f, h); close()
                }
                p.color = 0xFF451A03.toInt()
                c.drawPath(d2, p)
            }

            PresetArtwork.SWISS_BAUHAUS -> {
                c.drawColor(0xFF141418.toInt())
                p.style = Paint.Style.FILL
                p.color = 0xD9F97316.toInt()
                c.drawCircle(w * 0.84f, h * 0.54f, w * 0.36f, p)
                p.color = 0xB32563EB.toInt()
                c.drawRect(w * 0.54f, h * 0.68f, w * 1.04f, h * 1.03f, p)
                p.color = 0xBFFACC15.toInt()
                c.drawCircle(w * 0.64f, h * 0.30f, w * 0.14f, p)
            }

            PresetArtwork.ORBITAL_PLANET -> {
                fillVGrad(c, w, h, intArrayOf(0xFF070614.toInt(), 0xFF171036.toInt(), 0xFF06060E.toInt()))
                val pcx = w * 0.78f
                val pcy = h * 0.56f
                val pr = w * 0.28f
                p.style = Paint.Style.FILL
                p.shader = RadialGradient(pcx - pr * 0.25f, pcy - pr * 0.25f, pr * 1.2f, intArrayOf(0xFFC4B5FD.toInt(), 0xFF6D28D9.toInt(), 0xFF1E1B4B.toInt()), null, Shader.TileMode.CLAMP)
                c.drawCircle(pcx, pcy, pr, p)
                p.shader = null
                p.style = Paint.Style.STROKE
                p.strokeWidth = 3.5f * dp
                p.color = 0x8CE9D5FF.toInt()
                c.drawOval(RectF(pcx - w * 0.52f, pcy - w * 0.10f, pcx + w * 0.52f, pcy + w * 0.10f), p)
            }

            PresetArtwork.SAKURA_WAVES -> {
                fillVGrad(c, w, h, intArrayOf(0xFF201124.toInt(), 0xFF582246.toInt(), 0xFF1B1022.toInt()))
                p.style = Paint.Style.FILL
                for (i in 0..3) {
                    val y0 = h * (0.56f + i * 0.11f)
                    val wave = Path().apply {
                        moveTo(0f, y0)
                        cubicTo(w * 0.35f, y0 - 30f * dp, w * 0.68f, y0 + 30f * dp, w, y0 - 12f * dp)
                        lineTo(w, h); lineTo(0f, h); close()
                    }
                    p.color = Color.argb(((0.14f + i * 0.08f) * 255f).toInt(), 0xF4, 0x72, 0xB6)
                    c.drawPath(wave, p)
                }
            }

            PresetArtwork.OLED_ECLIPSE -> {
                fillVGrad(c, w, h, intArrayOf(0xFF1A2914.toInt(), 0xFF283D1B.toInt(), 0xFF13200E.toInt()))
                val step = 16f * dp
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1f * dp
                p.color = 0x129BBC0F
                var py = step
                while (py < h) { c.drawLine(0f, py, w, py, p); py += step }
                var px = step
                while (px < w) { c.drawLine(px, 0f, px, h, p); px += step }
                p.style = Paint.Style.FILL
                p.color = 0x528BAC0F
                c.drawRect(w * 0.68f, h * 0.34f, w * 0.84f, h * 0.34f + w * 0.16f, p)
                val h1 = Path().apply {
                    moveTo(0f, h * 0.72f); lineTo(w * 0.25f, h * 0.64f); lineTo(w * 0.55f, h * 0.70f)
                    lineTo(w * 0.80f, h * 0.60f); lineTo(w, h * 0.66f); lineTo(w, h); lineTo(0f, h); close()
                }
                p.color = 0x85306230.toInt()
                c.drawPath(h1, p)
                val h2 = Path().apply {
                    moveTo(0f, h * 0.82f); lineTo(w * 0.40f, h * 0.76f); lineTo(w * 0.75f, h * 0.84f)
                    lineTo(w, h * 0.78f); lineTo(w, h); lineTo(0f, h); close()
                }
                p.color = 0xCC0F380F.toInt()
                c.drawPath(h2, p)
            }

            PresetArtwork.MONOLITH_NOIR -> {
                c.drawColor(0xFF020204.toInt())
                val ex = w * 0.74f
                val ey = h * 0.52f
                drawRadialGlow(c, ex, ey, w * 0.42f, 0x57FFFFFF)
                p.style = Paint.Style.FILL
                p.color = 0xFF020204.toInt()
                c.drawCircle(ex, ey, w * 0.25f, p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.6f * dp
                p.color = 0x85FFFFFF.toInt()
                c.drawCircle(ex, ey, w * 0.25f, p)
            }

            PresetArtwork.BLUEPRINT_CAD -> {
                fillVGrad(c, w, h, intArrayOf(0xFF0A224A.toInt(), 0xFF0E326B.toInt(), 0xFF071A3A.toInt()))
                val grid = 24f * dp
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1f * dp
                p.color = 0x2438BDF8
                var gx = grid
                while (gx < w) { c.drawLine(gx, 0f, gx, h, p); gx += grid }
                var gy = grid
                while (gy < h) { c.drawLine(0f, gy, w, gy, p); gy += grid }
                val cx = w * 0.72f
                val cy = h * 0.56f
                p.strokeWidth = 1.8f * dp
                p.color = 0x597DD3FC
                c.drawCircle(cx, cy, w * 0.30f, p)
                p.color = 0x387DD3FC
                c.drawCircle(cx, cy, w * 0.18f, p)
                p.color = 0x527DD3FC
                c.drawLine(cx - w * 0.38f, cy, cx + w * 0.38f, cy, p)
                c.drawLine(cx, cy - w * 0.38f, cx, cy + w * 0.38f, p)
            }

            PresetArtwork.SOLAR_FLARE -> {
                fillVGrad(c, w, h, intArrayOf(0xFF120708.toInt(), 0xFF3A120A.toInt(), 0xFF0D0506.toInt()))
                p.style = Paint.Style.FILL
                p.shader = RadialGradient(w * 0.76f, h * 0.68f, w * 0.65f, intArrayOf(0xCCFDE047.toInt(), 0x73EA580C, 0x00000000), null, Shader.TileMode.CLAMP)
                c.drawCircle(w * 0.76f, h * 0.68f, w * 0.65f, p)
                p.shader = null
                p.color = 0xFF0A0405.toInt()
                c.drawCircle(w * 0.80f, h * 0.74f, w * 0.32f, p)
            }

            PresetArtwork.MATCHA_ZEN -> {
                fillVGrad(c, w, h, intArrayOf(0xFF14211A.toInt(), 0xFF1E3327.toInt(), 0xFF0F1A14.toInt()))
                val rx = w * 0.78f
                val ry = h * 0.64f
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.8f * dp
                for (i in 1..7) {
                    val a = ((0.24f - i * 0.024f).coerceAtLeast(0.05f) * 255f).toInt()
                    p.color = Color.argb(a, 0x86, 0xEF, 0xAC)
                    c.drawCircle(rx, ry, w * (0.12f * i), p)
                }
            }

            PresetArtwork.MIDNIGHT_RAIN -> {
                fillVGrad(c, w, h, intArrayOf(0xFF080E1C.toInt(), 0xFF11203B.toInt(), 0xFF060B15.toInt()))
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.6f * dp
                p.strokeCap = Paint.Cap.ROUND
                for (i in 0..22) {
                    val rx = ((i * 73) % 100) / 100f * w
                    val ry = ((i * 41) % 100) / 100f * h
                    val len = h * (0.05f + (i % 4) * 0.025f)
                    val a = ((0.14f + (i % 3) * 0.07f) * 255f).toInt()
                    p.color = Color.argb(a, 0x60, 0xA5, 0xFA)
                    c.drawLine(rx, ry, rx - len * 0.16f, ry + len, p)
                }
            }
        }

        // Subtle left-side readability vignette
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(0f, 0f, w, 0f, 0x5C000000, 0x00000000, Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p)
        return bmp
    }

    private fun fillVGrad(c: Canvas, w: Float, h: Float, colors: IntArray) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h, colors, null, Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, 0f, w, h, p)
    }

    private fun drawRadialGlow(c: Canvas, cx: Float, cy: Float, radius: Float, centerColor: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, radius, intArrayOf(centerColor, Color.TRANSPARENT), null, Shader.TileMode.CLAMP)
        }
        c.drawCircle(cx, cy, radius, p)
    }
}
