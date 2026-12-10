package com.glasslauncher.data.repository

import android.annotation.SuppressLint
import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import com.glasslauncher.data.local.SettingsDataStore
import com.glasslauncher.data.model.GlassPalette
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class WallpaperRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore
) {
    /**
     * Re-activates the user's previously saved custom parallax photo immediately (no gallery popup)
     * and syncs it back to Android's system wallpaper, or tries to capture the current system
     * wallpaper if the OS allows it. Never forces a gallery popup.
     */
    @SuppressLint("MissingPermission")
    suspend fun activateSavedParallaxOrImportSystem(): Boolean = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "wallpapers")
        val existing = dir.listFiles()
            ?.filter { it.isFile && it.length() > 0L }
            ?.maxByOrNull { it.lastModified() }
        if (existing != null) {
            val bmp = runCatching { android.graphics.BitmapFactory.decodeFile(existing.absolutePath) }.getOrNull()
            val palette = if (bmp != null) {
                runCatching {
                    WallpaperManager.getInstance(context)
                        .setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM)
                }
                extractGlassPalette(bmp).also { bmp.recycle() }
            } else {
                GlassPalette()
            }
            settingsDataStore.updateWallpaper(existing.absolutePath, palette)
            return@withContext true
        }
        runCatching {
            val wm = WallpaperManager.getInstance(context)
            val drawable = wm.peekDrawable() ?: wm.drawable ?: return@withContext false
            val rawW = drawable.intrinsicWidth.takeIf { it > 0 } ?: 1080
            val rawH = drawable.intrinsicHeight.takeIf { it > 0 } ?: 2400
            val scale = max(1f, max(rawW / 1200f, rawH / 2640f))
            val targetW = (rawW / scale).toInt().coerceAtLeast(1)
            val targetH = (rawH / scale).toInt().coerceAtLeast(1)
            val bitmap = drawable.toBitmap(width = targetW, height = targetH, config = Bitmap.Config.ARGB_8888)
            saveBitmapAndActivate(bitmap, syncToSystem = false)
            true
        }.getOrDefault(false)
    }

    /**
     * Decodes the Photo Picker image using Android's native ImageDecoder (which respects EXIF
     * rotation and scales cleanly with parallax overscan), caches it locally as WebP, syncs it
     * to Android's WallpaperManager, and extracts a dynamic GlassPalette.
     */
    suspend fun saveWallpaperFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val maxW = 1200f
                val maxH = 2640f
                val w = info.size.width.toFloat().coerceAtLeast(1f)
                val h = info.size.height.toFloat().coerceAtLeast(1f)
                val scale = max(1f, max(w / maxW, h / maxH))
                if (scale > 1.05f) {
                    decoder.setTargetSize(
                        (w / scale).toInt().coerceAtLeast(1),
                        (h / scale).toInt().coerceAtLeast(1)
                    )
                }
            }

            saveBitmapAndActivate(bitmap, syncToSystem = true)
            true
        }.getOrDefault(false)
    }

    private suspend fun saveBitmapAndActivate(bitmap: Bitmap, syncToSystem: Boolean = true) {
        val dir = File(context.filesDir, "wallpapers").apply { mkdirs() }
        val outFile = File(dir, "active_${System.currentTimeMillis()}.webp")
        dir.listFiles()?.forEach { if (it.name != outFile.name) it.delete() }

        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, 92, fos)
        }

        if (syncToSystem) {
            runCatching {
                WallpaperManager.getInstance(context)
                    .setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
            }
        }

        val palette = extractGlassPalette(bitmap)
        bitmap.recycle()

        settingsDataStore.updateWallpaper(outFile.absolutePath, palette)
    }

    private fun extractGlassPalette(bitmap: Bitmap): GlassPalette {
        val p = Palette.from(bitmap).maximumColorCount(12).generate()
        val darkMuted = p.getDarkMutedColor(0xFF141820.toInt())
        val vibrant = p.getLightVibrantColor(p.getVibrantColor(0xFF7DD3FC.toInt()))
        val dominant = p.getDominantColor(0xFF141820.toInt())
        val isDark = ColorUtils.calculateLuminance(dominant) < 0.45

        return GlassPalette(
            tintArgb = darkMuted.toLong() and 0xFFFFFFFFL,
            borderHighlightArgb = 0xFFFFFFFFL,
            accentArgb = vibrant.toLong() and 0xFFFFFFFFL,
            isDarkWallpaper = isDark
        )
    }
}
