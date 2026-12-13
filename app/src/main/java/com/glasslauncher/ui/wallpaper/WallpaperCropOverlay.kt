package com.glasslauncher.ui.wallpaper

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.roundToInt

/** Part of the source image (in its own pixels) that ends up on screen. */
data class CropBox(val left: Float, val top: Float, val width: Float, val height: Float)

/**
 * The image is first scaled to just cover the screen, then by [zoom] (1 = cover). [offsetX]/[offsetY]
 * move it in screen pixels from centered. Returns the visible part in source pixels.
 */
internal fun wallpaperCropBox(
    imgW: Float, imgH: Float, viewW: Float, viewH: Float,
    zoom: Float, offsetX: Float, offsetY: Float
): CropBox {
    val scale = max(viewW / imgW, viewH / imgH) * zoom
    val drawnLeft = (viewW - imgW * scale) / 2f + offsetX
    val drawnTop = (viewH - imgH * scale) / 2f + offsetY
    return CropBox(-drawnLeft / scale, -drawnTop / scale, viewW / scale, viewH / scale)
}

/** Keeps the image covering the whole screen: offsets can't reveal empty edges. */
internal fun clampWallpaperOffset(
    imgW: Float, imgH: Float, viewW: Float, viewH: Float,
    zoom: Float, offsetX: Float, offsetY: Float
): Pair<Float, Float> {
    val scale = max(viewW / imgW, viewH / imgH) * zoom
    val maxX = ((imgW * scale - viewW) / 2f).coerceAtLeast(0f)
    val maxY = ((imgH * scale - viewH) / 2f).coerceAtLeast(0f)
    return offsetX.coerceIn(-maxX, maxX) to offsetY.coerceIn(-maxY, maxY)
}

/**
 * Full-screen editor shown after picking a wallpaper photo: pinch to zoom, drag to place,
 * then apply. What you see here is exactly what lands on the chosen screen(s).
 */
@Composable
fun WallpaperCropOverlay(
    bitmap: Bitmap,
    targetLabel: String,
    accent: Color,
    onApply: (CropBox, Int, Int) -> Unit,
    onCancel: () -> Unit
) {
    BackHandler(onBack = onCancel)
    val image = remember(bitmap) { bitmap.asImageBitmap() }
    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        val viewW = with(density) { maxWidth.toPx() }
        val viewH = with(density) { maxHeight.toPx() }
        val imgW = bitmap.width.toFloat()
        val imgH = bitmap.height.toFloat()

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(bitmap) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        zoom = (zoom * gestureZoom).coerceIn(1f, 5f)
                        val (cx, cy) = clampWallpaperOffset(imgW, imgH, viewW, viewH, zoom, offsetX + pan.x, offsetY + pan.y)
                        offsetX = cx
                        offsetY = cy
                    }
                }
        ) {
            val scale = max(size.width / imgW, size.height / imgH) * zoom
            val left = (size.width - imgW * scale) / 2f + offsetX
            val top = (size.height - imgH * scale) / 2f + offsetY
            drawImage(
                image = image,
                dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                dstSize = IntSize((imgW * scale).roundToInt(), (imgH * scale).roundToInt())
            )
        }

        Text(
            text = stringResource(R.string.crop_hint),
            color = Color.White,
            fontSize = 13.sp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.Black.copy(alpha = 0.45f))
                .padding(horizontal = 14.dp, vertical = 7.dp)
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(onClick = onCancel),
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.action_cancel), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    modifier = Modifier
                        .weight(1.6f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accent)
                        .clickable {
                            onApply(
                                wallpaperCropBox(imgW, imgH, viewW, viewH, zoom, offsetX, offsetY),
                                viewW.roundToInt(),
                                viewH.roundToInt()
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(stringResource(R.string.crop_set_on, targetLabel), color = Color(0xFF0A0C12), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
