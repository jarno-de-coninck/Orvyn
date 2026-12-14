package com.glasslauncher.data.repository

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Pure check deciding whether a segmented foreground cutout is suitable for Depth-Effect Clock.
 * Rejects empty/tiny cutouts (<3%), full-screen solid cutouts (>85% that would completely hide the
 * clock), and subjects that don't reach into the upper half where the clock lives.
 */
internal fun isValidDepthCutout(
    opaqueFraction: Float,
    topHalfOpaqueFraction: Float
): Boolean = opaqueFraction in 0.03f..0.85f && topHalfOpaqueFraction >= 0.004f

/**
 * Runs on-device ML Kit Subject Segmentation on a full-screen wallpaper bitmap and returns a
 * transparent ARGB_8888 bitmap containing only the foreground subject, or null if no suitable
 * foreground subject is detected.
 */
object WallpaperDepthSegmenter {

    suspend fun extractForegroundSubject(source: Bitmap): Bitmap? = withContext(Dispatchers.Default) {
        runCatching {
            val options = SubjectSegmenterOptions.Builder()
                .enableForegroundBitmap()
                .build()
            val segmenter = SubjectSegmentation.getClient(options)
            val input = InputImage.fromBitmap(source, 0)

            val foreground: Bitmap? = try {
                suspendCancellableCoroutine { cont ->
                    segmenter.process(input)
                        .addOnSuccessListener { result ->
                            if (cont.isActive) cont.resume(result.foregroundBitmap)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
            } finally {
                runCatching { segmenter.close() }
            }

            val fg = foreground ?: return@runCatching null
            val (totalFrac, topFrac) = measureOpaqueFractions(fg)
            if (!isValidDepthCutout(totalFrac, topFrac)) {
                return@runCatching null
            }
            // Ensure exact dimensions match source for pixel-accurate alignment
            if (fg.width == source.width && fg.height == source.height) {
                fg
            } else {
                Bitmap.createScaledBitmap(fg, source.width, source.height, true)
            }
        }.getOrNull()
    }

    private fun measureOpaqueFractions(bitmap: Bitmap): Pair<Float, Float> {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return 0f to 0f
        // Stride by 4px for fast O(N/16) check
        val step = 4
        var totalSamples = 0
        var totalOpaque = 0
        var topSamples = 0
        var topOpaque = 0
        val topLimit = (h * 0.55f).toInt()
        for (y in 0 until h step step) {
            val isTop = y < topLimit
            for (x in 0 until w step step) {
                val alpha = (bitmap.getPixel(x, y) ushr 24) and 0xFF
                totalSamples++
                if (isTop) topSamples++
                if (alpha >= 128) {
                    totalOpaque++
                    if (isTop) topOpaque++
                }
            }
        }
        val totalFrac = if (totalSamples > 0) totalOpaque.toFloat() / totalSamples else 0f
        val topFrac = if (topSamples > 0) topOpaque.toFloat() / topSamples else 0f
        return totalFrac to topFrac
    }
}
