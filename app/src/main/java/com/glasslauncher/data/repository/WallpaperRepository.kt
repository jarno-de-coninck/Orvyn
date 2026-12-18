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
import com.glasslauncher.ui.settings.PresetArtwork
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

    /**
     * Reads the Android wallpaper's main colors (allowed without any permission) and uses them for
     * Orvyn's accent and glass tint. Returns false when Android has no colors to share.
     */
    suspend fun applyWallpaperColors(): Boolean = withContext(Dispatchers.IO) {
        val colors = runCatching {
            WallpaperManager.getInstance(context).getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
        }.getOrNull() ?: return@withContext false
        val palette = paletteFromWallpaperColors(
            primary = colors.primaryColor.toArgb(),
            secondary = colors.secondaryColor?.toArgb(),
            tertiary = colors.tertiaryColor?.toArgb()
        )
        settingsDataStore.updateWallpaper(null, palette)
        true
    }

    private val historyDir get() = File(context.filesDir, "wallpaper_history")
    private val metaPrefs by lazy { context.getSharedPreferences("wallpaper_meta", Context.MODE_PRIVATE) }
    private val depthCutoutFile: File
        get() = File(File(context.filesDir, "wallpapers").apply { mkdirs() }, "depth_foreground.png")

    private val _depthForeground = kotlinx.coroutines.flow.MutableStateFlow<Bitmap?>(null)
    /** Cached foreground subject cutout aligned 1:1 with the Home wallpaper for Depth-Effect Clock. */
    val depthForeground: kotlinx.coroutines.flow.StateFlow<Bitmap?> = _depthForeground

    suspend fun loadCachedDepthForeground() = withContext(Dispatchers.IO) {
        val file = depthCutoutFile
        if (file.exists()) {
            _depthForeground.value = runCatching {
                android.graphics.BitmapFactory.decodeFile(file.absolutePath)
            }.getOrNull()
        }
    }

    suspend fun generateDepthForeground(source: Bitmap): Boolean = withContext(Dispatchers.IO) {
        val cutout = WallpaperDepthSegmenter.extractForegroundSubject(source)
        if (cutout != null) {
            runCatching {
                FileOutputStream(depthCutoutFile).use { fos ->
                    cutout.compress(Bitmap.CompressFormat.PNG, 100, fos)
                }
            }
            _depthForeground.value = cutout
            true
        } else {
            runCatching { depthCutoutFile.delete() }
            _depthForeground.value = null
            false
        }
    }

    suspend fun ensureDepthForegroundFromLatestHistory(): Boolean = withContext(Dispatchers.IO) {
        if (_depthForeground.value != null) return@withContext true
        loadCachedDepthForeground()
        if (_depthForeground.value != null) return@withContext true
        refreshHistory()
        val latestHome = _history.value.firstOrNull { it.home } ?: return@withContext false
        val bmp = runCatching {
            android.graphics.BitmapFactory.decodeFile(latestHome.file.absolutePath)
        }.getOrNull() ?: return@withContext false
        generateDepthForeground(bmp)
    }

    private val _history = kotlinx.coroutines.flow.MutableStateFlow<List<WallpaperHistoryItem>>(emptyList())
    /** Newest first. Each entry is the exact cropped image that was applied, plus where it went. */
    val history: kotlinx.coroutines.flow.StateFlow<List<WallpaperHistoryItem>> = _history

    private val _artwork = kotlinx.coroutines.flow.MutableStateFlow<PresetArtwork?>(null)
    val artwork: kotlinx.coroutines.flow.StateFlow<PresetArtwork?> = _artwork

    private val _activeHomeWallpaperFile = kotlinx.coroutines.flow.MutableStateFlow<File?>(null)
    /**
     * Points to the newest home wallpaper file from Orvyn history ONLY while that exact static
     * wallpaper is still active on Android (returns null when a live wallpaper or external
     * system wallpaper is active, so previews never show stale wallpapers).
     */
    val activeHomeWallpaperFile: kotlinx.coroutines.flow.StateFlow<File?> = _activeHomeWallpaperFile

    fun refreshHistory() {
        _history.value = historyDir.listFiles()
            ?.mapNotNull { parseHistoryFile(it) }
            ?.sortedByDescending { it.appliedAt }
            .orEmpty()
        refreshActiveWallpaperState()
    }

    fun refreshActiveWallpaperState() {
        val wm = WallpaperManager.getInstance(context)
        val isLive = runCatching { wm.wallpaperInfo != null }.getOrDefault(false)
        val currentSysId = runCatching { wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM) }.getOrDefault(-1)
        val savedId = metaPrefs.getInt(KEY_LAST_HOME_WALLPAPER_ID, -1)
        val matchesHistory = shouldUseHistoryWallpaper(
            isLiveWallpaper = isLive,
            currentSystemWallpaperId = currentSysId,
            lastAppliedWallpaperId = savedId
        )
        val name = if (matchesHistory) metaPrefs.getString("active_art", null) else null
        _artwork.value = PresetArtwork.entries.find { it.name == name }
        _activeHomeWallpaperFile.value = if (matchesHistory) {
            _history.value.firstOrNull { it.home }?.file
        } else {
            null
        }
    }

    private fun recordAppliedHomeWallpaperId(wm: WallpaperManager, artwork: PresetArtwork? = null) {
        val id = runCatching { wm.getWallpaperId(WallpaperManager.FLAG_SYSTEM) }.getOrDefault(-1)
        if (id >= 0) {
            metaPrefs.edit().putInt(KEY_LAST_HOME_WALLPAPER_ID, id).putString("active_art", artwork?.name).apply()
        }
    }

    /** Decodes a picked photo for the zoom/position editor (kept under ~12 MP so it stays fast). */
    suspend fun decodeForEditing(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val scale = max(1f, max(info.size.width, info.size.height) / 3200f)
                if (scale > 1.05f) {
                    decoder.setTargetSize((info.size.width / scale).toInt(), (info.size.height / scale).toInt())
                }
            }
        }.getOrNull()
    }

    /** Crops [source] to [box], scales it to the screen and sets it on home, lock or both, then records it. */
    suspend fun applyCropped(
        source: Bitmap,
        box: com.glasslauncher.ui.wallpaper.CropBox,
        outWidth: Int,
        outHeight: Int,
        home: Boolean,
        lock: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val l = box.left.toInt().coerceIn(0, source.width - 1)
            val t = box.top.toInt().coerceIn(0, source.height - 1)
            val w = box.width.toInt().coerceIn(1, source.width - l)
            val h = box.height.toInt().coerceIn(1, source.height - t)
            val cropped = Bitmap.createBitmap(source, l, t, w, h)
            val final = Bitmap.createScaledBitmap(cropped, outWidth.coerceAtLeast(1), outHeight.coerceAtLeast(1), true)
            setOnScreens(final, home, lock)
            saveToHistory(final, home, lock)
            if (home) generateDepthForeground(final)
            true
        }.getOrDefault(false)
    }

    /** Sets a finished full-screen image (e.g. a built-in wallpaper) on home, lock or both, and records it. */
    suspend fun applyBitmap(bitmap: Bitmap, home: Boolean, lock: Boolean, artwork: PresetArtwork? = null): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            setOnScreens(bitmap, home, lock, artwork)
            saveToHistory(bitmap, home, lock, artwork)
            if (home) generateDepthForeground(bitmap)
            true
        }.getOrDefault(false)
    }

    /** Puts a wallpaper from history back, exactly as it was cropped, on the same screens. */
    suspend fun applyFromHistory(item: WallpaperHistoryItem): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val bmp = android.graphics.BitmapFactory.decodeFile(item.file.absolutePath) ?: return@runCatching false
            val key = "art_${item.file.name}"
            val name = metaPrefs.getString(key, null)
            setOnScreens(bmp, item.home, item.lock, PresetArtwork.entries.find { it.name == name })
            if (item.home) generateDepthForeground(bmp)
            item.file.setLastModified(System.currentTimeMillis())
            val renamed = File(historyDir, historyFileName(System.currentTimeMillis(), item.home, item.lock))
            if (item.file.renameTo(renamed)) {
                metaPrefs.edit().remove(key).putString("art_${renamed.name}", name).apply()
            }
            refreshHistory()
            true
        }.getOrDefault(false)
    }

    fun deleteFromHistory(item: WallpaperHistoryItem) {
        if (item.file.delete() && item.file == _activeHomeWallpaperFile.value) {
            metaPrefs.edit().remove(KEY_LAST_HOME_WALLPAPER_ID).apply()
        }
        metaPrefs.edit().remove("art_${item.file.name}").apply()
        refreshHistory()
    }

    private fun setOnScreens(bitmap: Bitmap, home: Boolean, lock: Boolean, artwork: PresetArtwork? = null) {
        val wm = WallpaperManager.getInstance(context)
        val crop = android.graphics.Rect(0, 0, bitmap.width, bitmap.height)
        // Encode once as high-quality JPEG bytes; calling FLAG_SYSTEM and FLAG_LOCK separately
        // via setStream avoids OxygenOS/ColorOS Android 14 silently dropping FLAG_LOCK on
        // combined FLAG_SYSTEM | FLAG_LOCK setBitmap calls.
        val jpegBytes = java.io.ByteArrayOutputStream().use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out)
            out.toByteArray()
        }
        if (home) {
            val streamOk = runCatching {
                wm.setStream(java.io.ByteArrayInputStream(jpegBytes), crop, true, WallpaperManager.FLAG_SYSTEM)
                true
            }.onFailure { e ->
                android.util.Log.w("WallpaperRepository", "setStream FLAG_SYSTEM failed, trying setBitmap", e)
            }.getOrDefault(false)
            if (!streamOk) {
                wm.setBitmap(bitmap, crop, true, WallpaperManager.FLAG_SYSTEM)
            }
            recordAppliedHomeWallpaperId(wm, artwork)
        }
        if (lock) {
            val streamOk = runCatching {
                wm.setStream(java.io.ByteArrayInputStream(jpegBytes), crop, true, WallpaperManager.FLAG_LOCK)
                true
            }.onFailure { e ->
                android.util.Log.w("WallpaperRepository", "setStream FLAG_LOCK failed, trying setBitmap", e)
            }.getOrDefault(false)
            if (!streamOk) {
                wm.setBitmap(bitmap, crop, true, WallpaperManager.FLAG_LOCK)
            }
        }
    }

    private fun saveToHistory(bitmap: Bitmap, home: Boolean, lock: Boolean, artwork: PresetArtwork? = null) {
        historyDir.mkdirs()
        val file = File(historyDir, historyFileName(System.currentTimeMillis(), home, lock))
        file.outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.WEBP_LOSSY, 90, it)
        }
        metaPrefs.edit().putString("art_${file.name}", artwork?.name).apply()
        // Keep the 12 most recent
        historyDir.listFiles()?.sortedByDescending { it.name }?.drop(12)?.forEach {
            metaPrefs.edit().remove("art_${it.name}").apply()
            it.delete()
        }
        refreshHistory()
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
                val wm = WallpaperManager.getInstance(context)
                wm.setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                recordAppliedHomeWallpaperId(wm)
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

    companion object {
        private const val KEY_LAST_HOME_WALLPAPER_ID = "last_home_wallpaper_id"
    }
}

/**
 * Builds Orvyn's palette from the wallpaper's main colors: the glass tint is a dark shade of the
 * main color, the accent is the most colorful of the three, lightened until it reads on dark glass.
 */
internal fun paletteFromWallpaperColors(primary: Int, secondary: Int?, tertiary: Int?): GlassPalette {
    val candidates = listOfNotNull(primary, secondary, tertiary)
    val accentBase = candidates.maxByOrNull { saturationOf(it) } ?: primary
    var accent = accentBase
    var steps = 0
    while (luminanceOf(accent) < 0.45 && steps < 12) {
        accent = mixArgb(accent, 0xFFFFFFFF.toInt(), 0.15f)
        steps++
    }
    val tint = mixArgb(primary, 0xFF0A0D14.toInt(), 0.62f)
    return GlassPalette(
        tintArgb = tint.toLong() and 0xFFFFFFFFL,
        borderHighlightArgb = 0xFFFFFFFFL,
        accentArgb = accent.toLong() and 0xFFFFFFFFL,
        isDarkWallpaper = luminanceOf(primary) < 0.45
    )
}

private fun channel(c: Int, shift: Int) = (c shr shift) and 0xFF

internal fun mixArgb(a: Int, b: Int, t: Float): Int {
    fun m(shift: Int) = (channel(a, shift) + (channel(b, shift) - channel(a, shift)) * t).toInt().coerceIn(0, 255)
    return (0xFF shl 24) or (m(16) shl 16) or (m(8) shl 8) or m(0)
}

internal fun luminanceOf(c: Int): Double {
    fun lin(v: Int): Double {
        val s = v / 255.0
        return if (s <= 0.03928) s / 12.92 else Math.pow((s + 0.055) / 1.055, 2.4)
    }
    return 0.2126 * lin(channel(c, 16)) + 0.7152 * lin(channel(c, 8)) + 0.0722 * lin(channel(c, 0))
}

private fun saturationOf(c: Int): Float {
    val r = channel(c, 16); val g = channel(c, 8); val b = channel(c, 0)
    val max = maxOf(r, g, b); val min = minOf(r, g, b)
    return if (max == 0) 0f else (max - min) / max.toFloat()
}

internal fun shouldUseHistoryWallpaper(
    isLiveWallpaper: Boolean,
    currentSystemWallpaperId: Int,
    lastAppliedWallpaperId: Int
): Boolean = !isLiveWallpaper && lastAppliedWallpaperId >= 0 && currentSystemWallpaperId == lastAppliedWallpaperId

data class WallpaperHistoryItem(val file: File, val appliedAt: Long, val home: Boolean, val lock: Boolean)

/** "1700000000000_hl.webp" = applied at that time to home (h) and/or lock (l). */
internal fun historyFileName(appliedAt: Long, home: Boolean, lock: Boolean): String =
    "${appliedAt}_${if (home) "h" else ""}${if (lock) "l" else ""}.webp"

internal fun parseHistoryFile(file: File): WallpaperHistoryItem? {
    val match = Regex("""^(\d+)_(h?)(l?)\.webp$""").find(file.name) ?: return null
    val (time, h, l) = match.destructured
    if (h.isEmpty() && l.isEmpty()) return null
    return WallpaperHistoryItem(file, time.toLong(), h.isNotEmpty(), l.isNotEmpty())
}
