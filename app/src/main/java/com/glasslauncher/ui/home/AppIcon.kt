package com.glasslauncher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.system.LoadedAppIcon

private val FallbackGlassColorFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0.15f) }
)

private val MonochromeInkFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.38f, 0.72f, 0.12f, 0f, -20f,
            0.38f, 0.72f, 0.12f, 0f, -20f,
            0.38f, 0.72f, 0.12f, 0f, -20f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

private val CyberNeonFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.40f, 0.25f, 0.85f, 0f, 25f,
            0.15f, 0.85f, 0.65f, 0f, 10f,
            0.75f, 0.35f, 1.10f, 0f, 35f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

private val GameBoyLcdFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.12f, 0.22f, 0.05f, 0f, 10f,
            0.28f, 0.56f, 0.12f, 0f, 22f,
            0.05f, 0.12f, 0.04f, 0f, 8f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

private val PhosphorCrtFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix(
        floatArrayOf(
            0.08f, 0.16f, 0.05f, 0f, 5f,
            0.45f, 1.05f, 0.25f, 0f, 28f,
            0.08f, 0.20f, 0.08f, 0f, 6f,
            0f, 0f, 0f, 1f, 0f
        )
    )
)

private val IconSpecularBorderBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.50f),
        Color.White.copy(alpha = 0.14f),
        Color.White.copy(alpha = 0.05f),
        Color.White.copy(alpha = 0.26f)
    )
)

private val IconGlassFillBrush = Brush.linearGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.12f),
        Color(0xFF121822).copy(alpha = 0.34f),
        Color(0xFF090C12).copy(alpha = 0.44f)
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
    cachedIconProvider: ((AppInfo) -> LoadedAppIcon?)? = null
) {
    val shape = when (iconFilter) {
        IconFilterStyle.MONOCHROME -> CircleShape
        IconFilterStyle.GAMEBOY_LCD -> RoundedCornerShape(4.dp)
        IconFilterStyle.PHOSPHOR_CRT -> RoundedCornerShape(6.dp)
        IconFilterStyle.KEYCAP -> RoundedCornerShape(percent = 24)
        else -> RoundedCornerShape(percent = 28)
    }

    val activeColorFilter: ColorFilter? = when (iconFilter) {
        IconFilterStyle.GLASS -> FallbackGlassColorFilter
        IconFilterStyle.ORIGINAL -> null
        IconFilterStyle.MONOCHROME -> MonochromeInkFilter
        IconFilterStyle.KEYCAP -> MonochromeInkFilter
        IconFilterStyle.CYBER_NEON -> CyberNeonFilter
        IconFilterStyle.GAMEBOY_LCD -> GameBoyLcdFilter
        IconFilterStyle.PHOSPHOR_CRT -> PhosphorCrtFilter
    }

    // Virtual standalone Folder rendered in the active icon style
    if (app.componentKey.startsWith("folder:")) {
        StyledIconFrame(shape = shape, iconFilter = iconFilter, size = size, modifier = modifier) {
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = app.label,
                tint = when (iconFilter) {
                    IconFilterStyle.KEYCAP -> Color(0xFF161618)
                    IconFilterStyle.GAMEBOY_LCD -> Color(0xFF0F380F)
                    IconFilterStyle.PHOSPHOR_CRT -> Color(0xFF39FF14)
                    IconFilterStyle.CYBER_NEON -> Color(0xFFFF4D94)
                    else -> Color.White.copy(alpha = 0.92f)
                },
                modifier = Modifier.size(size * 0.56f)
            )
        }
        return
    }

    var loaded by remember(app.componentKey, iconPackKey) {
        mutableStateOf(cachedIconProvider?.invoke(app))
    }

    LaunchedEffect(app.componentKey, iconPackKey) {
        if (loaded == null) {
            loaded = loadIcon(app)
        }
    }

    val icon = loaded

    if (icon != null && icon.isFromIconPack && iconFilter == IconFilterStyle.GLASS) {
        // Icon Pack Studio icons already carry their own glass squircle border
        Image(
            bitmap = icon.bitmap,
            contentDescription = app.label,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size)
        )
    } else if (icon != null && iconFilter == IconFilterStyle.ORIGINAL) {
        Image(
            bitmap = icon.bitmap,
            contentDescription = app.label,
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(shape)
        )
    } else {
        StyledIconFrame(shape = shape, iconFilter = iconFilter, size = size, modifier = modifier) {
            if (icon != null) {
                Image(
                    bitmap = icon.bitmap,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    colorFilter = activeColorFilter,
                    modifier = Modifier
                        .size(size)
                        .padding(if (iconFilter == IconFilterStyle.KEYCAP) 5.dp else 4.dp)
                        .clip(shape)
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    color = if (iconFilter == IconFilterStyle.KEYCAP) Color(0xFF161618) else Color.White.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun StyledIconFrame(
    shape: androidx.compose.ui.graphics.Shape,
    iconFilter: IconFilterStyle,
    size: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val frameModifier = when (iconFilter) {
        IconFilterStyle.MONOCHROME -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0xE6141418))
            .border(1.1.dp, Color.White.copy(alpha = 0.42f), shape)

        IconFilterStyle.KEYCAP -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFFF3F1EA))
            .border(1.4.dp, Color(0xFFC8C4B8), shape)

        IconFilterStyle.CYBER_NEON -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0xD90B0618))
            .border(
                1.3.dp,
                Brush.linearGradient(listOf(Color(0xFFFF2A85), Color(0xFF22D3EE))),
                shape
            )

        IconFilterStyle.GAMEBOY_LCD -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0xFF8BAC0F))
            .border(1.5.dp, Color(0xFF0F380F), shape)

        IconFilterStyle.PHOSPHOR_CRT -> modifier
            .size(size)
            .clip(shape)
            .background(Color(0xE0031406))
            .border(1.1.dp, Color(0xFF39FF14).copy(alpha = 0.68f), shape)

        else -> modifier
            .size(size)
            .clip(shape)
            .background(IconGlassFillBrush)
            .border(0.9.dp, IconSpecularBorderBrush, shape)
    }

    Box(modifier = frameModifier, contentAlignment = Alignment.Center) {
        content()
    }
}
