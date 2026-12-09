package com.glasslauncher.ui.widgets

import android.graphics.BitmapShader
import android.graphics.RuntimeShader
import android.graphics.Shader
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp

/**
 * Android 14 AGSL whitish-fire burn-dissolve shader.
 * Smooth 2-octave organic flame noise + directional sweep erodes the previous album cover
 * with a luminous silver-white / ice-white fire rim, cleanly revealing the new art beneath.
 */
private const val ALBUM_BURN_DISSOLVE_AGSL = """
    uniform shader uOldArt;
    uniform float2 uResolution;
    uniform float2 uBmpSize;
    uniform float uProgress;
    uniform float uDirection;

    float hash21(float2 p) {
        p = fract(p * float2(123.34, 456.21));
        p += dot(p, p + 45.32);
        return fract(p.x * p.y);
    }

    float valueNoise(float2 p) {
        float2 i = floor(p);
        float2 f = fract(p);
        float2 u = f * f * (3.0 - 2.0 * f);
        float a = hash21(i);
        float b = hash21(i + float2(1.0, 0.0));
        float c = hash21(i + float2(0.0, 1.0));
        float d = hash21(i + float2(1.0, 1.0));
        return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
    }

    float fbm(float2 p) {
        float v = 0.0;
        v += 0.65 * valueNoise(p);
        v += 0.35 * valueNoise(p * 2.1 + float2(5.2, 1.7));
        return v;
    }

    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(uResolution, float2(1.0));

        float viewAspect = uResolution.x / max(uResolution.y, 1.0);
        float bmpAspect = uBmpSize.x / max(uBmpSize.y, 1.0);
        float2 sampleUv = uv;
        if (bmpAspect > viewAspect) {
            float scale = viewAspect / bmpAspect;
            sampleUv.x = (uv.x - 0.5) * scale + 0.5;
        } else {
            float scale = bmpAspect / viewAspect;
            sampleUv.y = (uv.y - 0.5) * scale + 0.5;
        }
        half4 oldColor = uOldArt.eval(sampleUv * uBmpSize);

        // Directional flame sweep with gentle upward flicker drift
        float sweep = (uDirection >= 0.0) ? uv.x : (1.0 - uv.x);
        float2 flameUv = uv * float2(4.6, 5.4) + float2(0.0, uProgress * 1.4);
        float noiseVal = fbm(flameUv) * 0.58 + sweep * 0.42;

        float threshold = mix(-0.18, 1.20, uProgress);
        float dist = noiseVal - threshold;

        if (dist < -0.06) {
            return half4(0.0);
        }

        // Soft feathered dissolve edge
        float alphaMask = smoothstep(-0.06, 0.05, dist);

        // Whitish-silver liquid fire glow along the burn front
        float outerGlow = 1.0 - smoothstep(0.0, 0.18, abs(dist));
        float whiteCore = 1.0 - smoothstep(0.0, 0.075, abs(dist));

        half3 whiteFire = mix(half3(0.84, 0.92, 1.0), half3(1.0, 1.0, 1.0), half(whiteCore));
        half3 burnedRgb = mix(oldColor.rgb, whiteFire, half(outerGlow * 0.95));

        return half4(burnedRgb * half(alphaMask), oldColor.a * half(alphaMask));
    }
"""

@Composable
fun BurnDissolveAlbumArt(
    trackKey: String,
    albumArt: ImageBitmap?,
    skipDirection: Int,
    modifier: Modifier = Modifier
) {
    var displayedArt by remember { mutableStateOf(albumArt) }
    var burningOldArt by remember { mutableStateOf<ImageBitmap?>(null) }

    val burnProgress = remember { Animatable(1f) }
    val shader = remember { RuntimeShader(ALBUM_BURN_DISSOLVE_AGSL) }
    val shaderBrush = remember(shader) { ShaderBrush(shader) }

    // Only trigger the burn once BOTH the previous and new album covers are fully fetched & non-null
    LaunchedEffect(albumArt) {
        val prev = displayedArt
        val next = albumArt
        if (next != null && next.width > 0 && prev != null && prev.width > 0 && next !== prev) {
            burningOldArt = prev
            displayedArt = next
            burnProgress.snapTo(0f)
            burnProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 920, easing = FastOutSlowInEasing)
            )
            burningOldArt = null
        } else if (next != null && next.width > 0) {
            displayedArt = next
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center
    ) {
        // 1. Newly fetched album art underneath
        val current = displayedArt
        if (current != null) {
            Image(
                bitmap = current,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.80f),
                modifier = Modifier.size(24.dp)
            )
        }

        // 2. Previous album art burning away in pure draw-phase (0 recompositions per 90Hz frame!)
        val old = burningOldArt
        if (old != null) {
            val oldAndroidBmp = remember(old) { old.asAndroidBitmap() }
            val bmpShader = remember(oldAndroidBmp) {
                BitmapShader(oldAndroidBmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = burnProgress.value
                if (p < 0.999f) {
                    shader.setInputShader("uOldArt", bmpShader)
                    shader.setFloatUniform("uResolution", size.width, size.height)
                    shader.setFloatUniform(
                        "uBmpSize",
                        oldAndroidBmp.width.toFloat(),
                        oldAndroidBmp.height.toFloat()
                    )
                    shader.setFloatUniform("uProgress", p)
                    shader.setFloatUniform("uDirection", if (skipDirection >= 0) 1f else -1f)
                    drawRect(brush = shaderBrush)
                }
            }
        }
    }
}
