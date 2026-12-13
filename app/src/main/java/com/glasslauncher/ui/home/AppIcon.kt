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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.AppInfo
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
}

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

@Composable
fun SquircleAppIcon(
    app: AppInfo,
    iconPackKey: String?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    iconFilter: IconFilterStyle = IconFilterStyle.GLASS,
    iconShape: IconShapeStyle = IconShapeStyle.PEBBLE,
    cachedIconProvider: ((AppInfo) -> LoadedAppIcon?)? = null
) {
    val shape = iconShape.toComposeShape()

    val glyphTint = when (iconFilter) {
        IconFilterStyle.GLASS -> Color.White.copy(alpha = 0.86f)
        IconFilterStyle.MONOCHROME -> Color.White.copy(alpha = 0.96f)
        IconFilterStyle.KEYCAP -> Color(0xFF191B20)
        IconFilterStyle.CYBER_NEON -> Color(0xFF67E8F9)
        IconFilterStyle.GAMEBOY_LCD -> Color(0xFF0F380F)
        IconFilterStyle.PHOSPHOR_CRT -> Color(0xFF4ADE80)
        IconFilterStyle.ORIGINAL -> Color.White
    }

    val revision = com.glasslauncher.system.CustomIconRevision.value
    var loaded by remember(app.componentKey, iconPackKey, revision) {
        mutableStateOf(cachedIconProvider?.invoke(app))
    }
    LaunchedEffect(app.componentKey, iconPackKey, revision) {
        if (loaded == null) {
            loaded = loadIcon(app)
        }
    }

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
        StyledIconFrame(shape = shape, iconFilter = iconFilter, size = size, modifier = modifier) {
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = app.label,
                tint = glyphTint,
                modifier = Modifier.size(size * 0.52f)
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

    StyledIconFrame(shape = shape, iconFilter = iconFilter, size = size, modifier = modifier) {
        if (icon != null) {
            val glyphPadding = when (iconFilter) {
                IconFilterStyle.GLASS -> size * 0.14f
                IconFilterStyle.KEYCAP -> size * 0.16f
                IconFilterStyle.MONOCHROME -> size * 0.15f
                IconFilterStyle.GAMEBOY_LCD -> size * 0.14f
                else -> size * 0.13f
            }

            // Depth / glow pass behind the crisp foreground glyph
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
                            .offset(y = 0.7.dp)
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
                else -> Unit
            }

            // Crisp pure vector/extracted foreground glyph floating cleanly on the tile
            Image(
                bitmap = icon.glyphBitmap,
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
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val frameModifier = when (iconFilter) {
        IconFilterStyle.MONOCHROME -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0xEB111217))
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape)

        IconFilterStyle.KEYCAP -> modifier
            .size(size)
            .clip(shape)
            .background(KeycapFillBrush)
            .border(1.4.dp, KeycapRimBrush, shape)

        IconFilterStyle.CYBER_NEON -> modifier
            .size(size)
            .clip(shape)
            .background(CyberNeonFillBrush)
            .border(1.2.dp, CyberNeonRimBrush, shape)

        IconFilterStyle.GAMEBOY_LCD -> modifier
            .size(size)
            .clip(shape)
            .background(GameBoyFillBrush)
            .border(1.5.dp, Color(0xFF0F380F), shape)

        IconFilterStyle.PHOSPHOR_CRT -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0xEB041207))
            .border(1.1.dp, Color(0xFF4ADE80).copy(alpha = 0.65f), shape)

        else -> modifier
            .size(size)
            .clip(shape)
            .background(LiquidGlassFillBrush)
            .border(0.9.dp, LiquidGlassRimBrush, shape)
    }

    Box(
        modifier = frameModifier,
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
