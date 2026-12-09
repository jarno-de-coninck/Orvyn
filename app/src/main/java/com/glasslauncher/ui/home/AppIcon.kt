package com.glasslauncher.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.glasslauncher.system.LoadedAppIcon

// Applied ONLY to unthemed system fallback icons so they match Icon Pack Studio's glass squircles
private val FallbackGlassColorFilter: ColorFilter = ColorFilter.colorMatrix(
    ColorMatrix().apply { setToSaturation(0.15f) }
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
    cachedIconProvider: ((AppInfo) -> LoadedAppIcon?)? = null
) {
    val squircle = RoundedCornerShape(percent = 28)

    // Virtual standalone Folder (e.g. "Map") rendered as a crisp Liquid Glass folder squircle
    if (app.componentKey.startsWith("folder:")) {
        Box(
            modifier = modifier
                .size(size)
                .clip(squircle)
                .background(IconGlassFillBrush)
                .border(width = 0.9.dp, brush = IconSpecularBorderBrush, shape = squircle),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = app.label,
                tint = Color.White.copy(alpha = 0.92f),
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

    if (icon != null && icon.isFromIconPack) {
        // Icon Pack Studio icons already carry their own glass squircle border — render cleanly with NO double border
        Image(
            bitmap = icon.bitmap,
            contentDescription = app.label,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size)
        )
    } else {
        // Unthemed fallback icons get our unified Liquid Glass squircle frame + monochrome glass filter
        Box(
            modifier = modifier
                .size(size)
                .clip(squircle)
                .background(IconGlassFillBrush)
                .border(width = 0.9.dp, brush = IconSpecularBorderBrush, shape = squircle),
            contentAlignment = Alignment.Center
        ) {
            if (icon != null) {
                Image(
                    bitmap = icon.bitmap,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    colorFilter = FallbackGlassColorFilter,
                    modifier = Modifier
                        .size(size)
                        .padding(4.dp)
                        .clip(squircle)
                )
            } else {
                Text(
                    text = app.label.take(1).uppercase(),
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
