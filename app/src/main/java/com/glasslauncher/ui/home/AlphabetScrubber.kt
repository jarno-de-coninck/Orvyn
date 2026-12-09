package com.glasslauncher.ui.home

import android.view.HapticFeedbackConstants
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt

private val ALPHABET_KEYS: List<Char> = listOf('★') + ('A'..'Z').toList() + listOf('#')

@Composable
fun AlphabetScrubberOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onActiveLetterChanged: (Char?) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val density = LocalDensity.current

    var isScrubbing by remember { mutableStateOf(false) }
    var activeIndex by remember { mutableIntStateOf(-1) }
    var touchYFraction by remember { mutableFloatStateOf(0.5f) }

    // Smooth Niagara-style reveal on drag, completely hidden at rest
    val railAlpha by animateFloatAsState(
        targetValue = when {
            isScrubbing -> 1f
            settings.autoHideAlphabet -> 0f
            else -> 0.45f
        },
        animationSpec = tween(durationMillis = if (isScrubbing) 120 else 220),
        label = "railAlpha"
    )

    val smoothTouchY by animateFloatAsState(
        targetValue = touchYFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 750f
        ),
        label = "smoothTouchY"
    )

    val bubbleAlpha by animateFloatAsState(
        targetValue = if (isScrubbing && activeIndex >= 0) 1f else 0f,
        animationSpec = tween(durationMillis = if (isScrubbing) 110 else 170),
        label = "bubbleAlpha"
    )
    val bubbleScale by animateFloatAsState(
        targetValue = if (isScrubbing && activeIndex >= 0) 1f else 0.72f,
        animationSpec = spring(
            dampingRatio = 0.72f,
            stiffness = 560f
        ),
        label = "bubbleScale"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 96.dp, bottom = 36.dp)
    ) {
        val trackHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val bubbleSizePx = with(density) { 64.dp.toPx() }
        val maxWaveOffsetPx = with(density) { 26.dp.toPx() }

        // Floating Liquid Glass Letter Preview Bubble
        if (bubbleAlpha > 0.01f && activeIndex in ALPHABET_KEYS.indices) {
            val bubbleY = (smoothTouchY * trackHeightPx - bubbleSizePx / 2f)
                .coerceIn(0f, (trackHeightPx - bubbleSizePx).coerceAtLeast(0f))
                .roundToInt()

            LiquidGlassSurface(
                hazeState = hazeState,
                cornerRadius = 20.dp,
                blurRadius = settings.glassBlurRadiusDp.dp,
                tintColor = Color(settings.palette.tintArgb),
                tintAlpha = settings.glassTintAlpha + 0.06f,
                specularAlpha = settings.specularBorderAlpha,
                tiltXProvider = tiltXProvider,
                tiltYProvider = tiltYProvider,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 68.dp)
                    .offset { IntOffset(0, bubbleY) }
                    .size(64.dp)
                    .graphicsLayer {
                        alpha = bubbleAlpha
                        scaleX = bubbleScale
                        scaleY = bubbleScale
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = ALPHABET_KEYS[activeIndex].toString(),
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Light
                    )
                }
            }
        }

        // Right-edge touch zone + Niagara parabolic letter wave (no boxy border)
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .width(44.dp)
                .pointerInput(trackHeightPx) {
                    detectVerticalDragGestures(
                        onDragStart = { offset ->
                            isScrubbing = true
                            val frac = (offset.y / trackHeightPx).coerceIn(0f, 1f)
                            touchYFraction = frac
                            val idx = (frac * ALPHABET_KEYS.lastIndex).roundToInt()
                                .coerceIn(0, ALPHABET_KEYS.lastIndex)
                            activeIndex = idx
                            view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_FREQUENT_TICK)
                            onActiveLetterChanged(ALPHABET_KEYS[idx])
                        },
                        onVerticalDrag = { change, _ ->
                            change.consume()
                            val frac = (change.position.y / trackHeightPx).coerceIn(0f, 1f)
                            touchYFraction = frac
                            val idx = (frac * ALPHABET_KEYS.lastIndex).roundToInt()
                                .coerceIn(0, ALPHABET_KEYS.lastIndex)
                            if (idx != activeIndex) {
                                activeIndex = idx
                                view.performHapticFeedback(HapticFeedbackConstants.SEGMENT_FREQUENT_TICK)
                                onActiveLetterChanged(ALPHABET_KEYS[idx])
                            }
                        },
                        onDragEnd = {
                            val releasedOnFavorites = activeIndex == 0
                            isScrubbing = false
                            activeIndex = -1
                            if (releasedOnFavorites) {
                                onActiveLetterChanged(null)
                            }
                        },
                        onDragCancel = {
                            isScrubbing = false
                            activeIndex = -1
                        }
                    )
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            if (railAlpha > 0.01f) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(end = 10.dp)
                        .graphicsLayer { alpha = railAlpha },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    val activeFloatIdx = smoothTouchY * ALPHABET_KEYS.lastIndex
                    ALPHABET_KEYS.forEachIndexed { idx, letter ->
                        val dist = if (isScrubbing) abs(idx - activeFloatIdx) else 99f
                        // Smooth cosine parabolic arc (Niagara wave)
                        val wave = if (dist < 4.2f) {
                            cos((dist / 4.2f) * (PI / 2.0)).toFloat().coerceAtLeast(0f)
                        } else 0f

                        val scale = 1f + wave * 0.58f
                        val shiftX = -wave * maxWaveOffsetPx
                        val letterAlpha = (0.58f + wave * 0.42f).coerceIn(0f, 1f)

                        Text(
                            text = letter.toString(),
                            style = TextStyle(
                                color = Color.White.copy(alpha = letterAlpha),
                                fontSize = 11.sp,
                                fontWeight = if (wave > 0.65f) FontWeight.Bold else FontWeight.SemiBold,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.85f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            ),
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                translationX = shiftX
                            }
                        )
                    }
                }
            }
        }
    }
}
