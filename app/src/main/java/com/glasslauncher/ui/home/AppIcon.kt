package com.glasslauncher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.IconColorMode
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.system.LoadedAppIcon

// Clear crystal Liquid Glass specular catch-light rim (bright top-left & bottom-right refraction, zero black mud)
private val LiquidGlassRimBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.50f),
        Color.White.copy(alpha = 0.16f),
        Color.White.copy(alpha = 0.08f),
        Color.White.copy(alpha = 0.36f)
    )
)

// Airy clear-crystal translucent glass fill (lets wallpaper color shine through like a real frosted glass droplet)
private val LiquidGlassFillBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.18f),
        Color.White.copy(alpha = 0.10f),
        Color.White.copy(alpha = 0.14f)
    )
)

// Organic pebble / diagonal-rounded droplet shape (2 opposite corners extra rounded, matching classic clear glass icons)
private val LiquidGlassPebbleShape = RoundedCornerShape(
    topStartPercent = 34,
    topEndPercent = 50,
    bottomEndPercent = 34,
    bottomStartPercent = 50
)

private val TeardropIconShape = RoundedCornerShape(
    topStartPercent = 50,
    topEndPercent = 50,
    bottomEndPercent = 18,
    bottomStartPercent = 50
)

fun IconShapeStyle.toComposeShape(): Shape = when (this) {
    IconShapeStyle.PEBBLE -> LiquidGlassPebbleShape
    IconShapeStyle.SQUIRCLE -> RoundedCornerShape(percent = 28)
    IconShapeStyle.CIRCLE -> CircleShape
    IconShapeStyle.ROUNDED_SQUARE -> RoundedCornerShape(percent = 22)
    IconShapeStyle.SHARP_SQUARE -> RoundedCornerShape(6.dp)
    IconShapeStyle.TEARDROP -> TeardropIconShape
    IconShapeStyle.HEXAGON -> HexagonIconShape
    IconShapeStyle.DIAMOND -> DiamondIconShape
    IconShapeStyle.LEAF -> LeafIconShape
    IconShapeStyle.SCALLOP -> ScallopIconShape
    IconShapeStyle.ARCH -> RoundedCornerShape(50, 50, 12, 12)
    IconShapeStyle.CLOVER -> CloverIconShape
    IconShapeStyle.OCTAGON -> OctagonIconShape
    IconShapeStyle.TICKET -> TicketIconShape
}

private val OctagonIconShape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.28f, 0f)
    lineTo(w * 0.72f, 0f)
    lineTo(w, h * 0.28f)
    lineTo(w, h * 0.72f)
    lineTo(w * 0.72f, h)
    lineTo(w * 0.28f, h)
    lineTo(0f, h * 0.72f)
    lineTo(0f, h * 0.28f)
    close()
}

private val TicketIconShape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val r = w * 0.12f
    moveTo(r, 0f)
    lineTo(w - r, 0f)
    quadraticTo(w, 0f, w, r)
    lineTo(w, h * 0.38f)
    cubicTo(w - r, h * 0.38f, w - r, h * 0.62f, w, h * 0.62f)
    lineTo(w, h - r)
    quadraticTo(w, h, w - r, h)
    lineTo(r, h)
    quadraticTo(0f, h, 0f, h - r)
    lineTo(0f, h * 0.62f)
    cubicTo(r, h * 0.62f, r, h * 0.38f, 0f, h * 0.38f)
    lineTo(0f, r)
    quadraticTo(0f, 0f, r, 0f)
    close()
}

private val CloverIconShape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, h * 0.12f)
    cubicTo(w * 0.84f, -h * 0.19f, w * 1.19f, h * 0.16f, w * 0.88f, h * 0.5f)
    cubicTo(w * 1.19f, h * 0.84f, w * 0.84f, h * 1.19f, w * 0.5f, h * 0.88f)
    cubicTo(w * 0.16f, h * 1.19f, -w * 0.19f, h * 0.84f, w * 0.12f, h * 0.5f)
    cubicTo(-w * 0.19f, h * 0.16f, w * 0.16f, -h * 0.19f, w * 0.5f, h * 0.12f)
    close()
}

/** Rounded hexagon, flat top and bottom. */
private val HexagonIconShape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.25f, h * 0.06f)
    lineTo(w * 0.75f, h * 0.06f)
    lineTo(w * 0.98f, h * 0.5f)
    lineTo(w * 0.75f, h * 0.94f)
    lineTo(w * 0.25f, h * 0.94f)
    lineTo(w * 0.02f, h * 0.5f)
    close()
}

/** Square turned 45 degrees, with softened points. */
private val DiamondIconShape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    quadraticTo(w * 0.56f, h * 0.04f, w * 0.96f, h * 0.44f)
    quadraticTo(w * 1.0f, h * 0.5f, w * 0.96f, h * 0.56f)
    quadraticTo(w * 0.56f, h * 0.96f, w * 0.5f, h)
    quadraticTo(w * 0.44f, h * 0.96f, w * 0.04f, h * 0.56f)
    quadraticTo(0f, h * 0.5f, w * 0.04f, h * 0.44f)
    quadraticTo(w * 0.44f, h * 0.04f, w * 0.5f, 0f)
    close()
}

/** Two round corners and two tight ones, like a leaf. */
private val LeafIconShape = RoundedCornerShape(
    topStartPercent = 50,
    topEndPercent = 10,
    bottomEndPercent = 50,
    bottomStartPercent = 10
)

/** Eight soft petals around the edge. */
private val ScallopIconShape = androidx.compose.foundation.shape.GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(cx, cy)
    val petals = 8
    val steps = 96
    for (i in 0..steps) {
        val t = (i.toFloat() / steps) * (2.0 * Math.PI)
        val radius = r * (0.90f + 0.10f * kotlin.math.cos(petals * t).toFloat())
        val x = cx + radius * kotlin.math.cos(t).toFloat()
        val y = cy + radius * kotlin.math.sin(t).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** Reactive icon appearance defaults kept in sync with settings by HomeScreen. */
object IconAccent {
    var color by androidx.compose.runtime.mutableStateOf(Color(0xFF7DD3FC))
    var bgAlpha by androidx.compose.runtime.mutableFloatStateOf(1.0f)
    var glyphScale by androidx.compose.runtime.mutableFloatStateOf(1.0f)
    var colorMode by androidx.compose.runtime.mutableStateOf(IconColorMode.AUTO)
}

private val RoseQuartzFillBrush = Brush.linearGradient(listOf(Color(0xFFF9A8D4), Color(0xFFE879A6), Color(0xFFC0548A)))
private val AuroraFillBrush = Brush.linearGradient(listOf(Color(0xFF2DD4BF), Color(0xFF6366F1), Color(0xFFA855F7)))
private val CarbonFillBrush = Brush.linearGradient(listOf(Color(0xFF2A2D33), Color(0xFF121418), Color(0xFF1E2126)))

// Sculpted tactile Hardware Keycap (warm cream matte key with top bevel highlight + bottom shadow)
private val KeycapFillBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFF7F5EF),
        Color(0xFFEBE7DD),
        Color(0xFFDDD7C9)
    )
)

private val KeycapRimBrush = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.92f),
        Color(0xFFC8C2B4),
        Color(0xFFA8A193)
    )
)

// Cyber Neon midnight-violet squircle with hot-pink to electric-cyan edge
private val CyberNeonRimBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFFFF2A85),
        Color(0xFFA855F7),
        Color(0xFF22D3EE)
    )
)

private val CyberNeonFillBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xE01A0B2E),
        Color(0xEC0B0518)
    )
)

// Game Boy DMG-01 4-shade olive LCD tile
private val GameBoyFillBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF9BBC0F),
        Color(0xFF8BAC0F)
    )
)

internal fun isFramelessFolderStyle(style: IconFilterStyle): Boolean =
    style == IconFilterStyle.GLYPH ||
        style == IconFilterStyle.STICKER ||
        style == IconFilterStyle.LINEBIT ||
        style == IconFilterStyle.PURE_LINE

@Composable
fun SquircleAppIcon(
    app: AppInfo,
    iconPackKey: String?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconFilter: IconFilterStyle = IconFilterStyle.GLASS,
    iconShape: IconShapeStyle = IconShapeStyle.PEBBLE,
    cachedIconProvider: ((AppInfo) -> LoadedAppIcon?)? = null,
    accent: Color = IconAccent.color,
    bgAlpha: Float = IconAccent.bgAlpha,
    glyphScale: Float = IconAccent.glyphScale,
    colorMode: IconColorMode = IconAccent.colorMode
) {
    val shape = iconShape.toComposeShape()

    val revision = com.glasslauncher.system.CustomIconRevision.value
    var loaded by remember(app.componentKey, iconPackKey, revision) {
        mutableStateOf(cachedIconProvider?.invoke(app))
    }
    LaunchedEffect(app.componentKey, iconPackKey, revision) {
        if (loaded == null) {
            loaded = loadIcon(app)
        }
    }
    val brandColor = loaded?.let { Color(it.dominantColorArgb) } ?: accent
    val luminousBrand = androidx.compose.ui.graphics.lerp(brandColor, Color.White, 0.18f)

    val styleGlyphTint = when (iconFilter) {
        IconFilterStyle.GLASS -> Color.White.copy(alpha = 0.88f)
        IconFilterStyle.LUX_DARK -> luminousBrand
        IconFilterStyle.COLOR_GLASS -> luminousBrand
        IconFilterStyle.LINEBIT -> luminousBrand
        IconFilterStyle.PURE_LINE -> Color.White.copy(alpha = 0.94f)
        IconFilterStyle.PASTEL_SOFT -> Color(0xFF1F2430)
        IconFilterStyle.MONOCHROME -> Color.White.copy(alpha = 0.96f)
        IconFilterStyle.KEYCAP -> Color(0xFF191B20)
        IconFilterStyle.CYBER_NEON -> Color(0xFF67E8F9)
        IconFilterStyle.GAMEBOY_LCD -> Color(0xFF0F380F)
        IconFilterStyle.PHOSPHOR_CRT -> Color(0xFF4ADE80)
        IconFilterStyle.ORIGINAL -> Color.White
        IconFilterStyle.PAPER -> Color(0xFF23262B)
        IconFilterStyle.ROSE_QUARTZ -> Color.White
        IconFilterStyle.AURORA -> Color.White
        IconFilterStyle.CARBON -> Color(0xFFD6DAE0)
        IconFilterStyle.STICKER -> Color.White
        IconFilterStyle.TINTED -> androidx.compose.ui.graphics.lerp(accent, Color.White, 0.35f)
        IconFilterStyle.DUOTONE -> Color(0xFF0A0C12)
        IconFilterStyle.OUTLINED -> Color.White.copy(alpha = 0.95f)
        IconFilterStyle.GLYPH -> Color.White.copy(alpha = 0.96f)
        IconFilterStyle.LIGHTNING -> Color(0xFFE0F7FF)
        IconFilterStyle.OIL_PAINT -> Color(0xFFFFF8EC)
        IconFilterStyle.LIQUID_CHROME -> Color(0xFF1C2330)
        IconFilterStyle.CLAY_3D -> Color.White
        IconFilterStyle.HOLO_PRISM -> Color(0xFF1A202C)
    }

    val glyphTint = when (colorMode) {
        IconColorMode.AUTO -> styleGlyphTint
        IconColorMode.BRAND -> luminousBrand
        IconColorMode.ACCENT -> androidx.compose.ui.graphics.lerp(accent, Color.White, 0.16f)
        IconColorMode.WHITE -> Color.White.copy(alpha = 0.96f)
    }
    val effectiveScale = glyphScale.coerceIn(0.70f, 1.25f)
    val effectiveBgAlpha = bgAlpha.coerceIn(0.20f, 1.0f)

    // A picture the user picked for this app or folder: always shown as-is in the chosen shape
    loaded?.takeIf { it.isCustom }?.let { custom ->
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .border(0.6.dp, Color.White.copy(alpha = 0.22f), shape)
        ) {
            Image(
                bitmap = custom.bitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    // Virtual standalone Folder rendered in the exact active icon style
    if (app.componentKey.startsWith("folder:")) {
        if (isFramelessFolderStyle(iconFilter)) {
            val framelessSize = (size * 0.72f * effectiveScale).coerceAtMost(size)
            val useOutlined = iconFilter == IconFilterStyle.LINEBIT || iconFilter == IconFilterStyle.PURE_LINE
            Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
                if (iconFilter == IconFilterStyle.STICKER) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = app.label,
                        tint = if (colorMode == IconColorMode.AUTO) accent else glyphTint,
                        modifier = Modifier.size(framelessSize)
                    )
                } else {
                    val vec = if (useOutlined) Icons.Outlined.Folder else Icons.Rounded.Folder
                    Icon(
                        imageVector = vec,
                        contentDescription = null,
                        tint = Color.Black.copy(alpha = 0.34f),
                        modifier = Modifier.size(framelessSize).offset(y = 1.dp)
                    )
                    Icon(
                        imageVector = vec,
                        contentDescription = app.label,
                        tint = glyphTint,
                        modifier = Modifier.size(framelessSize)
                    )
                }
            }
            return
        }
        StyledIconFrame(
            shape = shape,
            iconFilter = iconFilter,
            size = size,
            accent = accent,
            brandColor = brandColor,
            bgAlpha = effectiveBgAlpha,
            modifier = modifier
        ) {
            val folderGlyphSize = (size * 0.52f * effectiveScale).coerceIn(size * 0.34f, size * 0.78f)
            when (iconFilter) {
                IconFilterStyle.CYBER_NEON -> Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = Color(0xFFFF2A85).copy(alpha = 0.65f),
                    modifier = Modifier.size(folderGlyphSize).offset(x = (-0.8).dp, y = 0.8.dp)
                )
                IconFilterStyle.PHOSPHOR_CRT -> Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = Color(0xFF22C55E).copy(alpha = 0.42f),
                    modifier = Modifier.size(folderGlyphSize).offset(y = 0.8.dp)
                )
                IconFilterStyle.LIGHTNING -> Icon(
                    imageVector = Icons.Outlined.Folder,
                    contentDescription = null,
                    tint = Color(0xFF38BDF8).copy(alpha = 0.50f),
                    modifier = Modifier.size(folderGlyphSize).offset(y = 0.6.dp)
                )
                IconFilterStyle.CLAY_3D, IconFilterStyle.OIL_PAINT -> Icon(
                    imageVector = Icons.Rounded.Folder,
                    contentDescription = null,
                    tint = Color.Black.copy(alpha = 0.24f),
                    modifier = Modifier.size(folderGlyphSize).offset(x = 0.8.dp, y = 1.1.dp)
                )
                else -> Unit
            }
            val folderVector = if (iconFilter == IconFilterStyle.COLOR_GLASS || iconFilter == IconFilterStyle.LIGHTNING) {
                Icons.Outlined.Folder
            } else {
                Icons.Rounded.Folder
            }
            Icon(
                imageVector = folderVector,
                contentDescription = app.label,
                tint = glyphTint,
                modifier = Modifier.size(folderGlyphSize)
            )
        }
        return
    }

    val icon = loaded

    if (icon != null && icon.isFromIconPack && iconFilter == IconFilterStyle.GLASS) {
        // Third-party icon pack explicitly chosen by the user
        Image(
            bitmap = icon.bitmap,
            contentDescription = app.label,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size)
        )
        return
    }

    if (iconFilter == IconFilterStyle.STICKER) {
        val pad = (size * (0.04f / effectiveScale)).coerceIn(0.dp, size * 0.22f)
        Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
            val art = icon?.stickerBitmap ?: icon?.bitmap
            if (art != null) {
                Image(bitmap = art, contentDescription = app.label, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(pad))
            } else {
                Text(app.label.take(1).uppercase(), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        return
    }

    // Frameless glyph & minimal vector-outline styles (Glyph Only, Colored Line / Linebit, White Line / Arcticons)
    if (iconFilter == IconFilterStyle.GLYPH || iconFilter == IconFilterStyle.LINEBIT || iconFilter == IconFilterStyle.PURE_LINE) {
        val pad = (size * (0.08f / effectiveScale)).coerceIn(0.dp, size * 0.28f)
        val bmp = if (iconFilter == IconFilterStyle.GLYPH) icon?.glyphBitmap else (icon?.outlineBitmap ?: icon?.glyphBitmap)
        Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.36f)),
                    modifier = Modifier.fillMaxSize().padding(pad).offset(y = 0.9.dp)
                )
                Image(
                    bitmap = bmp,
                    contentDescription = app.label,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(glyphTint),
                    modifier = Modifier.fillMaxSize().padding(pad)
                )
            } else {
                Text(app.label.take(1).uppercase(), color = glyphTint, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        return
    }

    if (icon != null && iconFilter == IconFilterStyle.ORIGINAL) {
        // Full-bleed crisp original app icon with a razor-thin specular glass rim (no double box!)
        Box(
            modifier = modifier
                .size(size)
                .clip(shape)
                .border(0.6.dp, Color.White.copy(alpha = 0.22f), shape)
        ) {
            Image(
                bitmap = icon.bitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        return
    }

    StyledIconFrame(
        shape = shape,
        iconFilter = iconFilter,
        size = size,
        accent = accent,
        brandColor = brandColor,
        bgAlpha = effectiveBgAlpha,
        modifier = modifier
    ) {
        if (icon != null) {
            val basePad = when (iconFilter) {
                IconFilterStyle.GLASS, IconFilterStyle.LUX_DARK -> size * 0.16f
                IconFilterStyle.KEYCAP, IconFilterStyle.CLAY_3D, IconFilterStyle.PASTEL_SOFT -> size * 0.17f
                IconFilterStyle.MONOCHROME, IconFilterStyle.GAMEBOY_LCD -> size * 0.16f
                else -> size * 0.15f
            }
            val glyphPadding = (basePad / effectiveScale).coerceIn(size * 0.04f, size * 0.30f)

            // Depth / glow pass behind the crisp foreground glyph
            val outlineBmp = icon.outlineBitmap ?: icon.glyphBitmap
            when (iconFilter) {
                IconFilterStyle.GLASS -> {
                    Image(
                        bitmap = icon.glyphBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.14f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(glyphPadding)
                            .offset(y = 0.8.dp)
                    )
                }
                IconFilterStyle.COLOR_GLASS -> {
                    // Pure crystal frosted glass + whisper-sheer brand tint inside the razor-sharp colored outline
                    Image(
                        bitmap = icon.glyphBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(glyphTint.copy(alpha = 0.11f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(glyphPadding)
                    )
                }
                IconFilterStyle.LUX_DARK -> {
                    // Subtle soft drop-depth inside recessed obsidian tile
                    Image(
                        bitmap = icon.glyphBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(glyphPadding)
                            .offset(y = 1.dp)
                    )
                }
                IconFilterStyle.CYBER_NEON -> {
                    Image(
                        bitmap = icon.glyphBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color(0xFFFF2A85).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(glyphPadding)
                            .offset(x = (-0.8).dp, y = 0.8.dp)
                    )
                }
                IconFilterStyle.PHOSPHOR_CRT -> {
                    Image(
                        bitmap = icon.glyphBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color(0xFF22C55E).copy(alpha = 0.42f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(glyphPadding)
                            .offset(y = 0.8.dp)
                    )
                }
                IconFilterStyle.LIGHTNING -> {
                    // Subtle restrained electric cyan bloom behind crisp ice-white icon
                    Image(
                        bitmap = icon.glyphBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color(0xFF38BDF8).copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(glyphPadding)
                            .offset(y = 0.7.dp)
                    )
                }
                IconFilterStyle.OIL_PAINT, IconFilterStyle.CLAY_3D -> {
                    Image(
                        bitmap = icon.glyphBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.24f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(glyphPadding)
                            .offset(x = 0.8.dp, y = 1.1.dp)
                    )
                }
                IconFilterStyle.LIQUID_CHROME -> {
                    Image(
                        bitmap = icon.glyphBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        colorFilter = ColorFilter.tint(Color.White.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(glyphPadding)
                            .offset(y = (-0.6).dp)
                    )
                }
                else -> Unit
            }

            // Crisp foreground glyph (COLOR_GLASS draws razor-sharp colored outline inside pure glass)
            val foregroundBitmap = if (iconFilter == IconFilterStyle.COLOR_GLASS) outlineBmp else icon.glyphBitmap
            Image(
                bitmap = foregroundBitmap,
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(glyphTint),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(glyphPadding)
            )
        } else {
            Text(
                text = app.label.take(1).uppercase(),
                color = glyphTint,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun StyledIconFrame(
    shape: Shape,
    iconFilter: IconFilterStyle,
    size: Dp,
    accent: Color,
    brandColor: Color = accent,
    bgAlpha: Float = 1.0f,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bgModifier = when (iconFilter) {
        // Pure crystal Frosted Glass tile - vibrancy lives in the razor-sharp colored icon outline inside
        IconFilterStyle.COLOR_GLASS -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(LiquidGlassFillBrush)
            .border(0.9.dp, LiquidGlassRimBrush, shape)

        // Lux Dark: deep velvety obsidian tile with soft recessed glow & subtle dark-graphite rim
        IconFilterStyle.LUX_DARK -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1D212D), Color(0xFF11141C), Color(0xFF151923))
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(brandColor.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(this.size.width * 0.5f, this.size.height * 0.55f),
                        radius = this.size.width * 0.58f
                    )
                )
            }
            .border(
                0.9.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.18f), Color.White.copy(alpha = 0.04f), brandColor.copy(alpha = 0.18f))),
                shape
            )

        // Soft Pastel (Delta-inspired): harmonious desaturated pastel tile
        IconFilterStyle.PASTEL_SOFT -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        androidx.compose.ui.graphics.lerp(brandColor, Color(0xFFF8F5EF), 0.64f),
                        androidx.compose.ui.graphics.lerp(brandColor, Color(0xFFE9E3D8), 0.58f)
                    )
                )
            )
            .border(0.8.dp, Color.White.copy(alpha = 0.55f), shape)

        // Sleek, restrained Electric Lightning rim: clean dark glass shape + thin glowing cyan outline
        // with just two subtle electric-arc kinks on opposite corners (zero messy spikes)
        IconFilterStyle.LIGHTNING -> Modifier
            .fillMaxSize()
            .drawBehind {
                val w = this.size.width
                val h = this.size.height
                val outline = shape.createOutline(this.size, layoutDirection, this)
                val basePath = Path().apply { addOutline(outline) }
                // Clean translucent dark electric glass interior
                drawPath(
                    basePath,
                    Brush.verticalGradient(listOf(Color(0xD60C1528), Color(0xE0070D1A)))
                )
                // Sleek glowing electric hairline rim around exact chosen shape
                drawPath(basePath, Color(0xFF0EA5E9).copy(alpha = 0.30f), style = Stroke(width = w * 0.075f))
                drawPath(basePath, Color(0xFF38BDF8).copy(alpha = 0.85f), style = Stroke(width = w * 0.032f))
                drawPath(basePath, Color(0xFFE0F7FF).copy(alpha = 0.92f), style = Stroke(width = w * 0.014f))

                // Two delicate crackling electric arcs delicately hugging opposite rim corners
                val pm = android.graphics.PathMeasure(basePath.asAndroidPath(), true)
                val len = pm.length
                if (len > 1f) {
                    val pos = FloatArray(2)
                    val tan = FloatArray(2)
                    val arc = Path()
                    listOf(0.08f, 0.58f).forEach { startFrac ->
                        val steps = 6
                        for (i in 0..steps) {
                            val d = ((startFrac + i * 0.028f) % 1f) * len
                            pm.getPosTan(d, pos, tan)
                            val nx = -tan[1]
                            val ny = tan[0]
                            val offset = if (i == 0 || i == steps) 0f else (if (i % 2 == 0) 1f else -1f) * w * 0.035f
                            val px = pos[0] + nx * offset
                            val py = pos[1] + ny * offset
                            if (i == 0) arc.moveTo(px, py) else arc.lineTo(px, py)
                        }
                    }
                    drawPath(arc, Color(0xFF38BDF8).copy(alpha = 0.65f), style = Stroke(width = w * 0.040f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(arc, Color.White, style = Stroke(width = w * 0.016f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }

        // Refined Painterly Gouache / Velvet Pigment (smooth blended studio tones, zero harsh stripes)
        IconFilterStyle.OIL_PAINT -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        androidx.compose.ui.graphics.lerp(brandColor, Color(0xFF34272F), 0.28f),
                        androidx.compose.ui.graphics.lerp(brandColor, Color(0xFF1D161D), 0.44f)
                    )
                )
            )
            .drawBehind {
                val w = this.size.width
                val h = this.size.height
                drawCircle(
                    Brush.radialGradient(
                        listOf(androidx.compose.ui.graphics.lerp(brandColor, Color(0xFFFFF4E0), 0.45f).copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(w * 0.24f, h * 0.20f),
                        radius = w * 0.68f
                    ),
                    radius = w * 0.68f,
                    center = Offset(w * 0.24f, h * 0.20f)
                )
                drawCircle(
                    Brush.radialGradient(
                        listOf(androidx.compose.ui.graphics.lerp(brandColor, Color(0xFFFDE68A), 0.30f).copy(alpha = 0.26f), Color.Transparent),
                        center = Offset(w * 0.80f, h * 0.78f),
                        radius = w * 0.56f
                    ),
                    radius = w * 0.56f,
                    center = Offset(w * 0.80f, h * 0.78f)
                )
            }
            .border(0.9.dp, Color(0xFFFFF7ED).copy(alpha = 0.30f), shape)

        // Refined Brushed Titanium / Liquid Silver (smooth anodized metal, zero harsh zebra bands)
        IconFilterStyle.LIQUID_CHROME -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xFFEAF0F7),
                        0.32f to Color(0xFFB8C4D4),
                        0.66f to Color(0xFFDCE4EE),
                        1.00f to Color(0xFF8C9AB0)
                    )
                )
            )
            .drawBehind {
                drawOval(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.55f), Color.Transparent),
                        center = Offset(this.size.width * 0.28f, this.size.height * 0.16f),
                        radius = this.size.width * 0.58f
                    ),
                    topLeft = Offset(-this.size.width * 0.08f, -this.size.height * 0.15f),
                    size = Size(this.size.width * 0.90f, this.size.height * 0.55f)
                )
            }
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color.White.copy(alpha = 0.90f), Color(0xFF64748B).copy(alpha = 0.55f), Color.White.copy(alpha = 0.75f))),
                shape
            )

        // Soft Matte 3D Clay: puffy dome highlight & clean tinted ambient base
        IconFilterStyle.CLAY_3D -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        androidx.compose.ui.graphics.lerp(brandColor, Color.White, 0.32f),
                        androidx.compose.ui.graphics.lerp(brandColor, Color.White, 0.10f),
                        androidx.compose.ui.graphics.lerp(brandColor, Color(0xFF1E1B2E), 0.18f)
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                        center = Offset(this.size.width * 0.28f, this.size.height * 0.22f),
                        radius = this.size.width * 0.56f
                    )
                )
            }
            .border(
                1.3.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.62f), Color.Transparent, Color.Black.copy(alpha = 0.22f))
                ),
                shape
            )

        // Refined Pearl Opal Iridescence (soft pastel pearl glow, zero harsh rainbow glare)
        IconFilterStyle.HOLO_PRISM -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE0F2FE),
                        Color(0xFFEDE9FE),
                        Color(0xFFFCE7F3),
                        Color(0xFFCCFBF1)
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.60f), Color.Transparent),
                        center = Offset(this.size.width * 0.25f, this.size.height * 0.22f),
                        radius = this.size.width * 0.60f
                    )
                )
            }
            .border(1.dp, Color.White.copy(alpha = 0.80f), shape)

        IconFilterStyle.MONOCHROME -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(Color(0xEB111217))
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape)

        IconFilterStyle.KEYCAP -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(KeycapFillBrush)
            .border(1.4.dp, KeycapRimBrush, shape)

        IconFilterStyle.CYBER_NEON -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(CyberNeonFillBrush)
            .border(1.2.dp, CyberNeonRimBrush, shape)

        IconFilterStyle.GAMEBOY_LCD -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(GameBoyFillBrush)
            .border(1.5.dp, Color(0xFF0F380F), shape)

        IconFilterStyle.PHOSPHOR_CRT -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(Color(0xEB041207))
            .border(1.1.dp, Color(0xFF4ADE80).copy(alpha = 0.65f), shape)

        IconFilterStyle.PAPER -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(Color(0xFFF4F1EA))
            .border(1.dp, Color.White, shape)

        IconFilterStyle.ROSE_QUARTZ -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(RoseQuartzFillBrush)
            .border(1.dp, Color.White.copy(alpha = 0.45f), shape)

        IconFilterStyle.AURORA -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(AuroraFillBrush)
            .border(1.dp, Color.White.copy(alpha = 0.40f), shape)

        IconFilterStyle.CARBON -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(CarbonFillBrush)
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape)

        IconFilterStyle.TINTED -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.34f), accent.copy(alpha = 0.14f))))
            .border(1.dp, accent.copy(alpha = 0.60f), shape)

        IconFilterStyle.DUOTONE -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(Brush.linearGradient(listOf(androidx.compose.ui.graphics.lerp(accent, Color.White, 0.18f), accent)))
            .border(1.dp, Color.White.copy(alpha = 0.30f), shape)

        IconFilterStyle.OUTLINED -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(Color.Black.copy(alpha = 0.22f))
            .border(1.6.dp, accent, shape)

        else -> Modifier
            .fillMaxSize()
            .clip(shape)
            .background(LiquidGlassFillBrush)
            .border(0.9.dp, LiquidGlassRimBrush, shape)
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // Separate background frame layer so dialing bgAlpha makes the tile glassy while the icon stays 100% sharp!
        Box(
            modifier = bgModifier.graphicsLayer { alpha = bgAlpha }
        )
        content()
    }
}
