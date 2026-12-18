package com.glasslauncher.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.util.LruCache
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.glasslauncher.data.model.IconPackInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

@androidx.compose.runtime.Immutable
data class LoadedAppIcon(
    val bitmap: ImageBitmap,
    val glyphBitmap: ImageBitmap,
    val isFromIconPack: Boolean,
    /** A picture the user picked for this app or folder; always drawn as-is. */
    val isCustom: Boolean = false,
    /** The app's own colored artwork with its background removed (the Sticker style). */
    val stickerBitmap: ImageBitmap? = null,
    /** Hollow anti-aliased edge outline of [glyphBitmap] (used by Colorful Glass and Lightning). */
    val outlineBitmap: ImageBitmap? = null,
    /** Vibrant brand color extracted from the app's icon (used by Colorful Glass, Oil Paint, 3D Clay). */
    val dominantColorArgb: Long = 0xFF7DD3FC
)

/** Bumped whenever a custom icon changes so every icon on screen reloads. */
object CustomIconRevision {
    var value by androidx.compose.runtime.mutableIntStateOf(0)
}

/** File name for a custom icon, safe for any package/class name. */
internal fun customIconFileName(packageName: String, className: String): String =
    "${packageName}__$className".replace(Regex("[^A-Za-z0-9._-]"), "_") + ".png"

/**
 * Picks the most vibrant brand color from an app's icon bitmap by binning hues weighted by
 * saturation and brightness. Falls back to a pleasant deterministic hue for monochrome icons.
 */
internal fun extractVibrantIconColor(bitmap: Bitmap, fallbackSeed: String): Long {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return fallbackBrandColor(fallbackSeed)
    val buckets = FloatArray(12)
    val sumR = FloatArray(12)
    val sumG = FloatArray(12)
    val sumB = FloatArray(12)
    val hsv = FloatArray(3)
    val stepX = (w / 18).coerceAtLeast(1)
    val stepY = (h / 18).coerceAtLeast(1)
    for (y in stepY until h - stepY step stepY) {
        for (x in stepX until w - stepX step stepX) {
            val px = bitmap.getPixel(x, y)
            if (AndroidColor.alpha(px) < 160) continue
            AndroidColor.colorToHSV(px, hsv)
            val sat = hsv[1]
            val v = hsv[2]
            if (sat < 0.22f || v < 0.18f) continue
            val weight = sat * sat * (0.4f + 0.6f * v)
            val bin = ((hsv[0] / 30f).toInt()).coerceIn(0, 11)
            buckets[bin] += weight
            sumR[bin] += AndroidColor.red(px) * weight
            sumG[bin] += AndroidColor.green(px) * weight
            sumB[bin] += AndroidColor.blue(px) * weight
        }
    }
    var bestBin = -1
    var bestScore = 0f
    for (i in 0 until 12) {
        if (buckets[i] > bestScore) {
            bestScore = buckets[i]
            bestBin = i
        }
    }
    if (bestBin < 0 || bestScore < 0.25f) return fallbackBrandColor(fallbackSeed)
    val r = (sumR[bestBin] / bestScore).toInt().coerceIn(0, 255)
    val g = (sumG[bestBin] / bestScore).toInt().coerceIn(0, 255)
    val b = (sumB[bestBin] / bestScore).toInt().coerceIn(0, 255)
    // Lift slightly into a clean vibrant range so dark icons still glow nicely in glass/clay/oil
    AndroidColor.RGBToHSV(r, g, b, hsv)
    hsv[1] = hsv[1].coerceIn(0.45f, 0.92f)
    hsv[2] = hsv[2].coerceIn(0.58f, 0.96f)
    return AndroidColor.HSVToColor(255, hsv).toLong() and 0xFFFFFFFFL
}

internal fun fallbackBrandColor(seed: String): Long {
    val palette = longArrayOf(
        0xFF38BDF8, 0xFF818CF8, 0xFFA855F7, 0xFFEC4899,
        0xFFF97316, 0xFFF59E0B, 0xFF10B981, 0xFF14B8A6
    )
    val idx = (seed.hashCode() and 0x7FFFFFFF) % palette.size
    return palette[idx]
}

@Singleton
class IconPackManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val pm: PackageManager = context.packageManager

    // ComponentInfo{pkg/cls} -> drawableName
    @Volatile
    private var activePackPackage: String? = null
    @Volatile
    private var packResources: Resources? = null
    @Volatile
    private var componentToDrawable: Map<String, String> = emptyMap()
    @Volatile
    private var packageToDrawable: Map<String, String> = emptyMap()

    // In-memory LRU bitmap cache for jitter-free 90Hz scrolling
    private val iconCache = LruCache<String, LoadedAppIcon>(180)

    fun discoverInstalledIconPacks(): List<IconPackInfo> {
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME"
        )
        val found = linkedMapOf<String, IconPackInfo>()
        for (action in actions) {
            val intent = Intent(action)
            val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            for (ri in resolved) {
                val pkg = ri.activityInfo?.packageName ?: continue
                if (pkg !in found) {
                    val label = ri.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                    found[pkg] = IconPackInfo(packageName = pkg, label = label)
                }
            }
        }
        // Explicitly include Icon Pack Studio export if installed even without standard intent
        val ipsExport = "ginlemon.iconpackstudio.exported"
        if (ipsExport !in found) {
            runCatching {
                val appInfo = pm.getApplicationInfo(ipsExport, 0)
                val label = pm.getApplicationLabel(appInfo).toString()
                found[ipsExport] = IconPackInfo(packageName = ipsExport, label = label)
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    suspend fun loadIconPack(packageName: String?) = withContext(Dispatchers.IO) {
        if (packageName == activePackPackage && (packageName == null || componentToDrawable.isNotEmpty())) {
            return@withContext
        }
        iconCache.evictAll()
        if (packageName.isNullOrBlank()) {
            activePackPackage = null
            packResources = null
            componentToDrawable = emptyMap()
            packageToDrawable = emptyMap()
            return@withContext
        }

        runCatching {
            val res = pm.getResourcesForApplication(packageName)
            val compMap = HashMap<String, String>(512)
            val pkgMap = HashMap<String, String>(256)

            val parser: XmlPullParser? = runCatching {
                val stream = res.assets.open("appfilter.xml")
                XmlPullParserFactory.newInstance().newPullParser().apply {
                    setInput(stream, "UTF-8")
                }
            }.getOrNull() ?: runCatching {
                val xmlId = res.getIdentifier("appfilter", "xml", packageName)
                if (xmlId != 0) res.getXml(xmlId) else null
            }.getOrNull()

            if (parser != null) {
                var event = parser.eventType
                while (event != XmlPullParser.END_DOCUMENT) {
                    if (event == XmlPullParser.START_TAG && parser.name == "item") {
                        val comp = parser.getAttributeValue(null, "component")
                        val drawable = parser.getAttributeValue(null, "drawable")
                        if (!comp.isNullOrBlank() && !drawable.isNullOrBlank()) {
                            compMap[comp] = drawable
                            if (comp.startsWith("ComponentInfo{") && comp.endsWith("}")) {
                                val inner = comp.substring(14, comp.length - 1)
                                val slashIdx = inner.indexOf('/')
                                if (slashIdx > 0) {
                                    val pkg = inner.substring(0, slashIdx)
                                    pkgMap.putIfAbsent(pkg, drawable)
                                }
                            }
                        }
                    }
                    event = parser.next()
                }
            }

            activePackPackage = packageName
            packResources = res
            componentToDrawable = compMap
            packageToDrawable = pkgMap
        }.onFailure {
            activePackPackage = null
            packResources = null
            componentToDrawable = emptyMap()
            packageToDrawable = emptyMap()
        }
    }

    private fun customIconFile(packageName: String, className: String): java.io.File =
        java.io.File(java.io.File(context.filesDir, "custom_icons"), customIconFileName(packageName, className))

    fun hasCustomIcon(packageName: String, className: String): Boolean =
        customIconFile(packageName, className).exists()

    /** Crops the picked image to a square, saves it and refreshes every icon on screen. */
    suspend fun setCustomIcon(packageName: String, className: String, uri: android.net.Uri): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                val decoded = android.graphics.ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE
                    val minSide = min(info.size.width, info.size.height).coerceAtLeast(1)
                    val scale = 256f / minSide
                    if (scale < 1f) {
                        decoder.setTargetSize(
                            (info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1)
                        )
                    }
                }
                val side = min(decoded.width, decoded.height)
                val square = Bitmap.createBitmap(decoded, (decoded.width - side) / 2, (decoded.height - side) / 2, side, side)
                val file = customIconFile(packageName, className)
                file.parentFile?.mkdirs()
                file.outputStream().use { square.compress(Bitmap.CompressFormat.PNG, 100, it) }
                evictIcon(packageName, className)
                true
            }.getOrDefault(false)
        }.also { if (it) withContext(Dispatchers.Main) { CustomIconRevision.value++ } }

    suspend fun clearCustomIcon(packageName: String, className: String) {
        withContext(Dispatchers.IO) {
            customIconFile(packageName, className).delete()
            evictIcon(packageName, className)
        }
        withContext(Dispatchers.Main) { CustomIconRevision.value++ }
    }

    private fun evictIcon(packageName: String, className: String) {
        val suffix = "|$packageName/$className"
        iconCache.snapshot().keys.filter { it.endsWith(suffix) }.forEach { iconCache.remove(it) }
    }

    fun getCachedIcon(packageName: String, className: String): LoadedAppIcon? {
        val cacheKey = "${activePackPackage.orEmpty()}|$packageName/$className"
        return iconCache.get(cacheKey)
    }

    suspend fun loadIconBitmap(
        packageName: String,
        className: String,
        fallbackLoader: () -> Drawable?
    ): LoadedAppIcon? {
        val cacheKey = "${activePackPackage.orEmpty()}|$packageName/$className"
        iconCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            customIconFile(packageName, className).takeIf { it.exists() }?.let { file ->
                android.graphics.BitmapFactory.decodeFile(file.absolutePath)?.let { bmp ->
                    val image = bmp.asImageBitmap()
                    val custom = LoadedAppIcon(bitmap = image, glyphBitmap = image, isFromIconPack = true, isCustom = true)
                    iconCache.put(cacheKey, custom)
                    return@withContext custom
                }
            }
            val packDrawable = loadFromActivePack(packageName, className)
            val isThemed = packDrawable != null
            val drawable = packDrawable ?: fallbackLoader() ?: return@withContext null
            val fullBitmap = drawable.toFullColorBitmap(144)
            val glyphBitmap = drawable.toPureWhiteGlyphBitmap(144)
            val stickerBitmap = runCatching { drawable.toColorCutoutBitmap(144) }.getOrNull()
            val outlineBitmap = runCatching { buildGlyphOutlineBitmap(glyphBitmap) }.getOrNull()
            val brandColor = extractVibrantIconColor(fullBitmap, packageName)
            val loaded = LoadedAppIcon(
                bitmap = fullBitmap.asImageBitmap(),
                glyphBitmap = glyphBitmap.asImageBitmap(),
                isFromIconPack = isThemed,
                stickerBitmap = stickerBitmap?.asImageBitmap(),
                outlineBitmap = outlineBitmap?.asImageBitmap(),
                dominantColorArgb = brandColor
            )
            iconCache.put(cacheKey, loaded)
            loaded
        }
    }

    private fun loadFromActivePack(packageName: String, className: String): Drawable? {
        val res = packResources ?: return null
        val packPkg = activePackPackage ?: return null
        val compKey = "ComponentInfo{$packageName/$className}"

        val drawableName = componentToDrawable[compKey]
            ?: packageToDrawable[packageName]
            ?: resolveAliasDrawable(packageName)
            ?: return null

        val resId = res.getIdentifier(drawableName, "drawable", packPkg)
        if (resId == 0) return null
        return runCatching { res.getDrawable(resId, null) }.getOrNull()
    }

    /**
     * Handles patched/forked packages (e.g. Morphe/ReVanced YouTube & YT Music) whose
     * package prefix differs from what Icon Pack Studio exported in appfilter.xml.
     */
    private fun resolveAliasDrawable(packageName: String): String? {
        val candidates = buildList {
            if (packageName.startsWith("app.morphe.")) {
                val suffix = packageName.removePrefix("app.morphe.")
                add("app.revanced.$suffix")
                add("com.google.$suffix")
            }
            if (packageName.startsWith("app.revanced.")) {
                val suffix = packageName.removePrefix("app.revanced.")
                add("com.google.$suffix")
            }
            when {
                packageName.endsWith(".youtube.music") -> {
                    add("app.revanced.android.apps.youtube.music")
                    add("com.google.android.apps.youtube.music")
                    add("com.google.android.music")
                }
                packageName.endsWith(".youtube") -> {
                    add("app.revanced.android.youtube")
                    add("com.google.android.youtube")
                }
            }
        }
        return candidates.firstNotNullOfOrNull { packageToDrawable[it] }
    }

    /**
     * The app's own artwork in full color with no background: the adaptive foreground layer, or a
     * legacy icon with its flat corner color keyed out. Used by the Sticker style.
     */
    private fun Drawable.toColorCutoutBitmap(sizePx: Int): Bitmap {
        var raw = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(raw)
        if (this is AdaptiveIconDrawable && foreground != null) {
            val bleed = (sizePx * 0.16f).toInt()
            foreground.setBounds(-bleed, -bleed, sizePx + bleed, sizePx + bleed)
            foreground.draw(c)
            // Some apps keep the whole logo in the background layer and leave the foreground
            // (almost) empty. Fall back to both layers and key out the plate instead.
            if (opaqueFraction(raw) < MIN_STICKER_COVERAGE) {
                raw.recycle()
                raw = toFullColorBitmap(sizePx)
            }
        } else {
            setBounds(0, 0, sizePx, sizePx)
            draw(c)
        }
        if (hasTransparentCorners(raw)) return raw
        // Background baked into the artwork: make pixels close to the corner color transparent
        val bg = raw.getPixel(1, 1)
        val pixels = IntArray(sizePx * sizePx)
        raw.getPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        for (i in pixels.indices) {
            val p = pixels[i]
            val dr = abs(AndroidColor.red(p) - AndroidColor.red(bg))
            val dg = abs(AndroidColor.green(p) - AndroidColor.green(bg))
            val db = abs(AndroidColor.blue(p) - AndroidColor.blue(bg))
            if (dr + dg + db < 48) pixels[i] = 0
        }
        raw.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
        // Safety guard: never return a blank icon if corner-keying erased the artwork
        if (opaqueFraction(raw) < MIN_STICKER_COVERAGE) {
            raw.recycle()
            return toFullColorBitmap(sizePx)
        }
        return raw
    }

    private fun Drawable.toFullColorBitmap(sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        if (this is AdaptiveIconDrawable) {
            // Draw background + foreground cropped cleanly to the adaptive safe viewport (no OEM mask clipping artifacts)
            val bleed = (sizePx * 0.22f).toInt()
            background?.let { bg ->
                bg.setBounds(-bleed, -bleed, sizePx + bleed, sizePx + bleed)
                bg.draw(canvas)
            }
            foreground?.let { fg ->
                fg.setBounds(-bleed, -bleed, sizePx + bleed, sizePx + bleed)
                fg.draw(canvas)
            }
        } else {
            setBounds(0, 0, sizePx, sizePx)
            draw(canvas)
        }
        return bmp
    }

    /**
     * Extracts a razor-sharp, transparent-background pure white glyph bitmap (alpha-encoded)
     * that can be cleanly tinted for Liquid Glass, Keycap, Cyber Neon, Monochrome, Game Boy, or CRT.
     *
     * Priority:
     * 1. Android 13+ AdaptiveIconDrawable.monochrome (native crisp single-color vector glyph!)
     * 2. AdaptiveIconDrawable.foreground (strips the colored square background completely, preserves internal detail)
     * 3. Legacy flat icon fallback (keys out uniform corner background and converts logo to clean glass-tone glyph)
     */
    private fun Drawable.toPureWhiteGlyphBitmap(sizePx: Int): Bitmap {
        // 1. Native Android 13+ Material You monochrome layer — cleanest possible vector glyph!
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && this is AdaptiveIconDrawable) {
            val mono = monochrome
            if (mono != null) {
                val raw = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
                val c = Canvas(raw)
                // Crop Android's 108dp->72dp adaptive safe-zone padding so the glyph fills the glass frame cleanly
                val bleed = (sizePx * 0.18f).toInt()
                mono.setBounds(-bleed, -bleed, sizePx + bleed, sizePx + bleed)
                mono.draw(c)
                if (hasMeaningfulAlpha(raw)) {
                    return convertAlphaToPureWhite(raw)
                }
                raw.recycle()
            }
        }

        // 2. AdaptiveIconDrawable foreground layer (completely removes the opaque colored square background!)
        if (this is AdaptiveIconDrawable && foreground != null) {
            val raw = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val c = Canvas(raw)
            val bleed = (sizePx * 0.16f).toInt()
            foreground.setBounds(-bleed, -bleed, sizePx + bleed, sizePx + bleed)
            foreground.draw(c)
            if (hasTransparentCorners(raw)) {
                return convertForegroundToCleanGlyph(raw)
            }
            // Some apps draw an opaque background inside foreground too — strip corner color cleanly
            return stripCornerBackgroundToGlyph(raw)
        }

        // 3. Legacy / third-party drawable
        val raw = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(raw)
        val pad = (sizePx * 0.08f).toInt()
        setBounds(pad, pad, sizePx - pad, sizePx - pad)
        draw(c)
        return if (hasTransparentCorners(raw)) {
            convertForegroundToCleanGlyph(raw)
        } else {
            stripCornerBackgroundToGlyph(raw)
        }
    }

    private fun hasMeaningfulAlpha(bmp: Bitmap): Boolean {
        val w = bmp.width
        val h = bmp.height
        val pix = IntArray(w * h)
        bmp.getPixels(pix, 0, w, 0, 0, w, h)
        var opaqueCount = 0
        for (p in pix) {
            if ((p ushr 24) > 32) opaqueCount++
        }
        val ratio = opaqueCount.toFloat() / pix.size
        return ratio in 0.02f..0.90f
    }

    private fun hasTransparentCorners(bmp: Bitmap): Boolean {
        val w = bmp.width
        val h = bmp.height
        val m = (w * 0.06f).toInt().coerceAtLeast(2)
        val corners = listOf(
            bmp.getPixel(m, m),
            bmp.getPixel(w - 1 - m, m),
            bmp.getPixel(m, h - 1 - m),
            bmp.getPixel(w - 1 - m, h - 1 - m)
        )
        return corners.count { (it ushr 24) < 40 } >= 3
    }

    private fun convertAlphaToPureWhite(bmp: Bitmap): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val pix = IntArray(w * h)
        bmp.getPixels(pix, 0, w, 0, 0, w, h)
        for (i in pix.indices) {
            val a = (pix[i] ushr 24) and 0xFF
            pix[i] = (a shl 24) or 0x00FFFFFF
        }
        bmp.setPixels(pix, 0, w, 0, 0, w, h)
        return bmp
    }

    /**
     * Converts a transparent-background colorful foreground (e.g. YouTube red badge + white play,
     * WhatsApp green bubble + white phone, Snapchat ghost, Discord Clyde) into a refined frosted
     * duotone white glyph that preserves internal contrast instead of flattening to a solid blob!
     */
    private fun convertForegroundToCleanGlyph(bmp: Bitmap): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val pix = IntArray(w * h)
        bmp.getPixels(pix, 0, w, 0, 0, w, h)

        var minLum = 1f
        var maxLum = 0f
        for (p in pix) {
            val a = (p ushr 24) and 0xFF
            if (a > 64) {
                val lum = pixelLuminance(p)
                if (lum < minLum) minLum = lum
                if (lum > maxLum) maxLum = lum
            }
        }
        val lumRange = maxLum - minLum

        for (i in pix.indices) {
            val p = pix[i]
            val a = (p ushr 24) and 0xFF
            if (a == 0) {
                pix[i] = 0
                continue
            }
            val finalAlpha = if (lumRange > 0.30f) {
                // Multi-tone foreground (e.g., white symbol inside colored badge, or dark outline around white symbol)
                val normLum = ((pixelLuminance(p) - minLum) / lumRange).coerceIn(0f, 1f)
                // Bright highlights stay razor-sharp 100%, mid-tones sit at 42% translucent glass, dark outlines carve clean negative space!
                val toneWeight = if (normLum < 0.14f && maxLum > 0.75f) {
                    0.08f
                } else {
                    0.36f + 0.64f * (normLum * normLum)
                }
                (a * toneWeight).toInt().coerceIn(0, 255)
            } else {
                // Uniform single-color logo (e.g., Discord Clyde, Spotify, simple vector glyph) -> crisp 100% white glyph
                a
            }
            pix[i] = (finalAlpha shl 24) or 0x00FFFFFF
        }
        bmp.setPixels(pix, 0, w, 0, 0, w, h)
        return bmp
    }

    /**
     * For opaque square legacy icons: samples the corner background color, smoothly strips
     * matching background pixels so only the crisp inner logo remains, then applies duotone glyph mapping.
     */
    private fun stripCornerBackgroundToGlyph(bmp: Bitmap): Bitmap {
        val w = bmp.width
        val h = bmp.height
        val pix = IntArray(w * h)
        bmp.getPixels(pix, 0, w, 0, 0, w, h)

        val bg = bmp.getPixel(4.coerceAtMost(w - 1), 4.coerceAtMost(h - 1))
        val bgR = AndroidColor.red(bg)
        val bgG = AndroidColor.green(bg)
        val bgB = AndroidColor.blue(bg)
        val bgLum = pixelLuminance(bg)

        for (i in pix.indices) {
            val p = pix[i]
            val a = (p ushr 24) and 0xFF
            if (a == 0) {
                pix[i] = 0
                continue
            }
            val dr = abs(AndroidColor.red(p) - bgR)
            val dg = abs(AndroidColor.green(p) - bgG)
            val db = abs(AndroidColor.blue(p) - bgB)
            val dist = max(dr, max(dg, db))
            val maskAlpha = when {
                dist < 24 -> 0
                dist < 64 -> ((dist - 24) * 255) / 40
                else -> 255
            }
            // If background is bright (e.g. white YouTube/Authenticator square), invert so the logo itself pops bright white!
            val lum = pixelLuminance(p)
            val detailWeight = if (bgLum > 0.65f) {
                (0.45f + 0.55f * (1f - lum)).coerceIn(0.35f, 1f)
            } else {
                (0.45f + 0.55f * lum).coerceIn(0.35f, 1f)
            }
            val finalAlpha = ((min(a, maskAlpha)) * detailWeight).toInt().coerceIn(0, 255)
            pix[i] = (finalAlpha shl 24) or 0x00FFFFFF
        }
        bmp.setPixels(pix, 0, w, 0, 0, w, h)
        return bmp
    }

    private fun opaqueFraction(bmp: Bitmap): Float {
        val w = bmp.width
        val h = bmp.height
        if (w <= 0 || h <= 0) return 0f
        val pix = IntArray(w * h)
        bmp.getPixels(pix, 0, w, 0, 0, w, h)
        var opaque = 0
        for (p in pix) {
            if (((p ushr 24) and 0xFF) >= 32) opaque++
        }
        return opaque.toFloat() / pix.size.toFloat()
    }

    private fun pixelLuminance(color: Int): Float {
        val r = AndroidColor.red(color) / 255f
        val g = AndroidColor.green(color) / 255f
        val b = AndroidColor.blue(color) / 255f
        return (0.299f * r + 0.587f * g + 0.114f * b).coerceIn(0f, 1f)
    }

    private companion object {
        const val MIN_STICKER_COVERAGE = 0.04f
    }
}

/**
 * Pure morphological gradient outline extractor (`maxAlpha - minAlpha` in a circular kernel):
 * turns filled app silhouettes into crisp, hollow anti-aliased outlines while preserving
 * already-thin line-art strokes intact.
 */
internal fun extractOutlineAlpha(alpha: IntArray, width: Int, height: Int, radius: Int = 3): IntArray {
    val out = IntArray(width * height)
    if (width <= 0 || height <= 0 || radius <= 0) return out
    val r2 = radius * radius
    val offsets = ArrayList<Pair<Int, Int>>()
    for (dy in -radius..radius) {
        for (dx in -radius..radius) {
            if (dx * dx + dy * dy <= r2) offsets.add(dx to dy)
        }
    }
    for (y in 0 until height) {
        val rowOffset = y * width
        for (x in 0 until width) {
            var maxA = 0
            var minA = 255
            for (k in 0 until offsets.size) {
                val nx = x + offsets[k].first
                val ny = y + offsets[k].second
                val a = if (nx in 0 until width && ny in 0 until height) {
                    alpha[ny * width + nx]
                } else {
                    0
                }
                if (a > maxA) maxA = a
                if (a < minA) minA = a
            }
            // Boost anti-aliased edges slightly so thin outlines read crisply at small launcher sizes
            val edge = ((maxA - minA) * 1.25f).toInt().coerceIn(0, 255)
            out[rowOffset + x] = edge
        }
    }
    return out
}

private fun buildGlyphOutlineBitmap(glyph: Bitmap): Bitmap {
    val w = glyph.width
    val h = glyph.height
    val src = IntArray(w * h)
    glyph.getPixels(src, 0, w, 0, 0, w, h)
    val alphas = IntArray(w * h) { (src[it] ushr 24) and 0xFF }
    // Radius 2 on 144x144 yields a razor-sharp ~1.3dp vector-like outline (Arcticons / Linebit feel)
    val outlineAlpha = extractOutlineAlpha(alphas, w, h, radius = 2)
    val outPixels = IntArray(w * h) { i ->
        val a = outlineAlpha[i]
        if (a <= 4) 0 else (a shl 24) or 0x00FFFFFF
    }
    return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply {
        setPixels(outPixels, 0, w, 0, 0, w, h)
    }
}
