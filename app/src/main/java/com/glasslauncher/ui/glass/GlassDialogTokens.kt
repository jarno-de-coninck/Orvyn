package com.glasslauncher.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.glasslauncher.data.model.LauncherSettings

/**
 * Shared visual tokens for every glass popup and modal dialog in Orvyn
 * so scrim darkness, corner radius, blur/tint response, and close buttons stay consistent.
 */
object GlassDialogTokens {
    const val ScrimAlpha = 0.46f
    val CornerRadius = 28.dp
    val HorizontalMargin = 22.dp
    val ContentPadding = 18.dp
    val CloseButtonSize = 30.dp

    fun blurRadius(settings: LauncherSettings): Dp =
        (settings.glassBlurRadiusDp + 8f).coerceIn(8f, 24f).dp

    fun tintAlpha(settings: LauncherSettings): Float =
        (settings.glassTintAlpha + 0.16f).coerceIn(0.16f, 0.44f)
}

@Composable
fun GlassDialogCloseButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(GlassDialogTokens.CloseButtonSize)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.10f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(16.dp)
        )
    }
}
