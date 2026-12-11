package com.glasslauncher.ui.glass

import android.graphics.RuntimeShader
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

/**
 * Android 14 AGSL shader for the directional 1dp Liquid Glass specular border.
 * Light direction subtly responds to the gyroscope tilt vector (uTilt) with zero recompositions.
 */
private const val SPECULAR_BORDER_AGSL = """
    uniform float2 uResolution;
    uniform float2 uTilt;
    uniform float uIntensity;

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(uResolution, float2(1.0));
        float2 centered = uv - float2(0.5);
        // Primary top-left highlight angle shifted slightly by device tilt
        float2 lightDir = normalize(float2(-0.72 + uTilt.x * 0.45, -0.72 + uTilt.y * 0.45));
        float proj = dot(normalize(centered + float2(0.0001)), lightDir);
        float topLeftSpec = smoothstep(-0.15, 0.95, proj);
        // Subtle opposite rim catch-light
        float rimCatch = smoothstep(0.35, 1.0, -proj) * 0.35;
        float alpha = clamp((topLeftSpec * 0.95 + rimCatch + 0.08) * uIntensity, 0.0, 0.92);
        return half4(1.0, 1.0, 1.0, alpha);
    }
"""

@Composable
fun LiquidGlassSurface(
    hazeState: HazeState,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    blurRadius: Dp = 10.dp,
    tintColor: Color = Color(0xFF141820),
    tintAlpha: Float = 0.10f,
    specularAlpha: Float = 0.52f,
    tiltXProvider: () -> Float = { 0f },
    tiltYProvider: () -> Float = { 0f },
    content: @Composable BoxScope.() -> Unit
) {
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val shader = remember { RuntimeShader(SPECULAR_BORDER_AGSL) }

    val hazeStyle = remember(blurRadius, tintColor, tintAlpha) {
        // Orvyn shows the native wallpaper, which Android blurs behind the window when a pop-up
        // is open. Keep the glass light so that blurred wallpaper shows through instead of a solid tint.
        HazeStyle(
            // Scales with Glass Tint so Crystal, Smoked and Obsidian stay clearly different
            backgroundColor = tintColor.copy(alpha = glassBaseAlpha(tintAlpha)),
            tints = listOf(
                HazeTint(tintColor.copy(alpha = glassTintLayerAlpha(tintAlpha))),
                HazeTint(Color.White.copy(alpha = (tintAlpha * 0.30f).coerceAtMost(0.10f)))
            ),
            blurRadius = blurRadius,
            noiseFactor = 0.04f
        )
    }

    Box(
        modifier = modifier
            .clip(shape)
            .hazeChild(
                state = hazeState,
                style = hazeStyle
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        tintColor.copy(alpha = 0.10f),
                        Color(0xFF0A0D14).copy(alpha = 0.18f)
                    )
                )
            )
            .drawWithContent {
                drawContent()

                // Subtle top-left glass sheen
                val radiusPx = cornerRadius.toPx()
                val strokePx = 1.dp.toPx()
                shader.setFloatUniform("uResolution", size.width, size.height)
                shader.setFloatUniform("uTilt", tiltXProvider(), tiltYProvider())
                shader.setFloatUniform("uIntensity", specularAlpha)

                drawRoundRect(
                    brush = ShaderBrush(shader),
                    topLeft = Offset(strokePx / 2f, strokePx / 2f),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(radiusPx, radiusPx),
                    style = Stroke(width = strokePx)
                )
            },
        content = content
    )
}

/** Base fill of the glass for a Glass Tint value: light enough for the blurred wallpaper to show through. */
internal fun glassBaseAlpha(tintAlpha: Float): Float = (tintAlpha * 0.7f).coerceIn(0f, 0.5f)

/** Coloured tint layer on top of the base fill. */
internal fun glassTintLayerAlpha(tintAlpha: Float): Float = (tintAlpha * 0.5f).coerceIn(0f, 0.4f)
