package com.glasslauncher.ui.settings

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.glasslauncher.R
import com.glasslauncher.data.model.LauncherSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

internal val livingArt = setOf(
    PresetArtwork.KOI_POND, PresetArtwork.SAKURA_TRAM,
    PresetArtwork.ORBITAL_DAWN, PresetArtwork.SIGNAL_PEAK
)

@Composable
internal fun LivingBadge(modifier: Modifier) {
    Icon(Icons.Rounded.PlayArrow, stringResource(R.string.living), tint = Color.White,
        modifier = modifier.padding(6.dp).size(23.dp).background(Color(0xC2151A22), CircleShape).padding(3.dp))
}

@Composable
internal fun MotionControls(settings: LauncherSettings, onChange: (Boolean?, Float?, Float?) -> Unit) {
    val accent = Color(settings.palette.accentArgb)
    StudioSwitch(stringResource(R.string.motion_enable), settings.livingEnabled, accent) { onChange(it, null, null) }
    Text(stringResource(R.string.motion_hint), color = Color.White.copy(alpha = 0.72f), fontSize = 12.sp)
    if (settings.livingEnabled) {
        StudioSlider(stringResource(R.string.motion_speed), "${(settings.motionSpeed * 100).toInt()}%",
            settings.motionSpeed, 0.25f..2f, accent) { onChange(null, it, null) }
        StudioSlider(stringResource(R.string.motion_detail), "${(settings.motionDetail * 100).toInt()}%",
            settings.motionDetail, 0.25f..1f, accent) { onChange(null, null, it) }
    }
}

@Composable
internal fun rememberBatterySaver(): Boolean {
    val context = LocalContext.current
    val power = remember(context) { context.getSystemService(PowerManager::class.java) }
    var saver by remember { mutableStateOf(power.isPowerSaveMode) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) { saver = power.isPowerSaveMode }
        }
        ContextCompat.registerReceiver(context, receiver, IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }
    return saver
}

internal data class PondTouch(val position: Offset, val started: Long)

@Composable
internal fun LivingCanvas(
    artwork: PresetArtwork, speed: Float, detail: Float, running: Boolean,
    touch: PondTouch? = null
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val rate by rememberUpdatedState(speed)
    var seconds by remember(artwork) { mutableFloatStateOf(0f) }
    // Read the clock only in draw, so icons and widgets never recompose per frame.
    LaunchedEffect(lifecycle, running, artwork) {
        if (!running) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var previous = withFrameNanos { it }
            while (isActive) {
                delay(34L)
                val frame = withFrameNanos { it }
                seconds += ((frame - previous) / 1e9f).coerceIn(0f, 0.12f) * rate
                previous = frame
            }
        }
    }
    Canvas(Modifier.fillMaxSize()) {
        val t = seconds
        when (artwork) {
            PresetArtwork.KOI_POND -> {
                koiPond(t, detail)
                if (touch != null && running) {
                    val age = (android.os.SystemClock.uptimeMillis() - touch.started) / 1000f
                    repeat(3) { i ->
                        val phase = age - i * 0.14f
                        if (phase in 0f..1.45f) drawCircle(Color.White.copy(alpha = 0.45f * (1f - phase / 1.45f)),
                            size.width * 0.23f * phase, touch.position, style = Stroke(1.3.dp.toPx()))
                    }
                }
            }
            PresetArtwork.ORBITAL_DAWN -> orbitalDawn(t, detail)
            PresetArtwork.SAKURA_TRAM -> sakuraTram(t, detail)
            PresetArtwork.SIGNAL_PEAK -> signalPeak(t, detail)
            else -> drawPresetWallpaper(artwork)
        }
    }
}
