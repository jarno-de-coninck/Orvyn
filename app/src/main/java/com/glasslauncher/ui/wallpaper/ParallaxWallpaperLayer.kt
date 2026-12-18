package com.glasslauncher.ui.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.glasslauncher.R
import com.glasslauncher.ui.settings.PresetArtwork
import com.glasslauncher.ui.settings.drawPresetWallpaper
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private data class WallpaperBitmaps(
    val sharp: ImageBitmap,
    val blurred: ImageBitmap
)

// Process-level memory cache so resuming/returning from any app renders frame 0 with 0ms blank flash
private object WallpaperMemoryCache {
    @Volatile var cachedKey: String? = null
    @Volatile var cachedBitmaps: WallpaperBitmaps? = null
}

fun getCachedWallpaperBitmap(): ImageBitmap? = WallpaperMemoryCache.cachedBitmaps?.sharp
fun getCachedBlurredWallpaperBitmap(): ImageBitmap? = WallpaperMemoryCache.cachedBitmaps?.blurred

@Composable
fun ParallaxWallpaperLayer(
    wallpaperPath: String?,
    dimAlpha: Float,
    extraDimActive: Boolean,
    drawerBlurProgressProvider: () -> Float,
    parallaxEnabled: Boolean,
    parallaxIntensity: Float,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    hazeState: HazeState,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val maxOffsetPx = with(density) { (28.dp * parallaxIntensity).toPx() }
    val animatedExtraDim by animateFloatAsState(
        targetValue = if (extraDimActive) 0.24f else 0f,
        animationSpec = tween(durationMillis = 160),
        label = "extraDim"
    )

    val themeArtwork = wallpaperPath
        ?.takeIf { it.startsWith("__THEME__:") }
        ?.removePrefix("__THEME__:")
        ?.let { runCatching { PresetArtwork.valueOf(it) }.getOrNull() }
    val useSystemWallpaper = wallpaperPath.isNullOrBlank()
    val cacheKey = wallpaperPath ?: "__SYSTEM__"
    val initialCached = if (!useSystemWallpaper && themeArtwork == null && WallpaperMemoryCache.cachedKey == cacheKey) {
        WallpaperMemoryCache.cachedBitmaps
    } else null

    val bitmapState = androidx.compose.runtime.remember(cacheKey) {
        androidx.compose.runtime.mutableStateOf(initialCached)
    }
    val bitmaps by bitmapState
    androidx.compose.runtime.LaunchedEffect(cacheKey) {
        if (!useSystemWallpaper && themeArtwork == null && bitmapState.value == null) {
            val pathArg = if (wallpaperPath == "__STOCK__") null else wallpaperPath
            val loaded = withContext(Dispatchers.IO) {
                loadWallpaperAndBlur(context, pathArg)
            }
            if (loaded != null) {
                WallpaperMemoryCache.cachedKey = cacheKey
                WallpaperMemoryCache.cachedBitmaps = loaded
            }
            bitmapState.value = loaded
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Sharp wallpaper layer (Haze source for compact Liquid Glass cards)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .haze(state = hazeState)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (parallaxEnabled) {
                            scaleX = 1.14f
                            scaleY = 1.14f
                            translationX = -tiltXProvider() * maxOffsetPx
                            translationY = -tiltYProvider() * maxOffsetPx
                        } else {
                            scaleX = 1f
                            scaleY = 1f
                            translationX = 0f
                            translationY = 0f
                        }
                    }
            ) {
                val loaded = bitmaps
                if (themeArtwork != null) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawPresetWallpaper(themeArtwork)
                    }
                } else if (loaded != null) {
                    Image(
                        bitmap = loaded.sharp,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = (dimAlpha + animatedExtraDim).coerceIn(0f, 0.80f)))
            )
        }

        // Pre-blurred deep frosted backdrop for the App Drawer — draw-phase alpha only (0 recompositions!)
        val loaded = bitmaps
        if (themeArtwork != null) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = drawerBlurProgressProvider().coerceIn(0f, 1f)
                        alpha = p
                        val s = 1.06f + (p * 0.04f)
                        scaleX = s
                        scaleY = s
                    }
                    .blur(26.dp)
            ) {
                drawPresetWallpaper(themeArtwork)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = drawerBlurProgressProvider().coerceIn(0f, 1f)
                    }
                    .background(Color.Black.copy(alpha = 0.42f))
            )
        } else if (loaded != null) {
            Image(
                bitmap = loaded.blurred,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = drawerBlurProgressProvider().coerceIn(0f, 1f)
                        alpha = p
                        val s = 1.06f + (p * 0.04f)
                        scaleX = s
                        scaleY = s
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = drawerBlurProgressProvider().coerceIn(0f, 1f)
                    }
                    .background(Color.Black.copy(alpha = 0.28f))
            )
        } else {
            // System Android wallpaper mode: sleek translucent dark veil for the App Drawer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = drawerBlurProgressProvider().coerceIn(0f, 1f)
                    }
                    .background(Color(0xD90A0D14))
            )
        }
    }
}

private fun loadWallpaperAndBlur(context: Context, path: String?): WallpaperBitmaps? {
    val raw: Bitmap = runCatching {
        if (!path.isNullOrBlank() && File(path).exists()) {
            BitmapFactory.decodeFile(path)
        } else {
            BitmapFactory.decodeResource(context.resources, R.drawable.default_wallpaper)
        }
    }.getOrNull() ?: return null

    val targetW = 160
    val targetH = ((raw.height.toFloat() / raw.width.coerceAtLeast(1)) * targetW).toInt().coerceIn(160, 420)
    val small = Bitmap.createScaledBitmap(raw, targetW, targetH, true)
    val blurredBmp = fastBoxBlur(small, radius = 14)
    if (blurredBmp !== small) small.recycle()

    return WallpaperBitmaps(
        sharp = raw.asImageBitmap(),
        blurred = blurredBmp.asImageBitmap()
    )
}

private fun fastBoxBlur(src: Bitmap, radius: Int): Bitmap {
    val w = src.width
    val h = src.height
    val pix = IntArray(w * h)
    src.getPixels(pix, 0, w, 0, 0, w, h)
    val tmp = IntArray(w * h)

    repeat(2) {
        val div = radius * 2 + 1
        for (y in 0 until h) {
            var rSum = 0
            var gSum = 0
            var bSum = 0
            val rowOffset = y * w
            for (i in -radius..radius) {
                val c = pix[rowOffset + i.coerceIn(0, w - 1)]
                rSum += (c ushr 16) and 0xFF
                gSum += (c ushr 8) and 0xFF
                bSum += c and 0xFF
            }
            for (x in 0 until w) {
                tmp[rowOffset + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                val addIdx = (x + radius + 1).coerceAtMost(w - 1)
                val remIdx = (x - radius).coerceAtLeast(0)
                val cAdd = pix[rowOffset + addIdx]
                val cRem = pix[rowOffset + remIdx]
                rSum += ((cAdd ushr 16) and 0xFF) - ((cRem ushr 16) and 0xFF)
                gSum += ((cAdd ushr 8) and 0xFF) - ((cRem ushr 8) and 0xFF)
                bSum += (cAdd and 0xFF) - (cRem and 0xFF)
            }
        }
        for (x in 0 until w) {
            var rSum = 0
            var gSum = 0
            var bSum = 0
            for (i in -radius..radius) {
                val c = tmp[i.coerceIn(0, h - 1) * w + x]
                rSum += (c ushr 16) and 0xFF
                gSum += (c ushr 8) and 0xFF
                bSum += c and 0xFF
            }
            for (y in 0 until h) {
                pix[y * w + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
                val addIdx = (y + radius + 1).coerceAtMost(h - 1)
                val remIdx = (y - radius).coerceAtLeast(0)
                val cAdd = tmp[addIdx * w + x]
                val cRem = tmp[remIdx * w + x]
                rSum += ((cAdd ushr 16) and 0xFF) - ((cRem ushr 16) and 0xFF)
                gSum += ((cAdd ushr 8) and 0xFF) - ((cRem ushr 8) and 0xFF)
                bSum += (cAdd and 0xFF) - (cRem and 0xFF)
            }
        }
    }

    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
        setPixels(pix, 0, w, 0, 0, w, h)
    }
}
