package com.glasslauncher.ui.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.glasslauncher.ui.settings.LOOK_PRESETS
import com.glasslauncher.ui.settings.PresetArtwork
import com.glasslauncher.ui.settings.drawPresetWallpaper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Turns a built-in wallpaper into a full-screen image using the exact same drawing code as the
 * previews in Settings, so what you pick is what you get.
 */
object PresetWallpaperRenderer {

    fun render(context: Context, artwork: PresetArtwork): Bitmap {
        val dm = context.resources.displayMetrics
        val w = dm.widthPixels.coerceIn(720, 1440)
        val h = dm.heightPixels.coerceIn(1440, 3200)
        val image = ImageBitmap(w, h)
        CanvasDrawScope().draw(
            density = Density(dm.density),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(image),
            size = Size(w.toFloat(), h.toFloat())
        ) {
            drawPresetWallpaper(artwork, LOOK_PRESETS.first { it.artwork == artwork }.accentColor)
        }
        return image.asAndroidBitmap()
    }

    suspend fun applyThemeAsSystemWallpaper(
        context: Context,
        artwork: PresetArtwork
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val bmp = render(context, artwork)
            try {
                WallpaperManager.getInstance(context).setBitmap(bmp, null, true, WallpaperManager.FLAG_SYSTEM)
                true
            } finally {
                bmp.recycle()
            }
        }.getOrDefault(false)
    }
}
