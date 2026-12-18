package com.glasslauncher.ui.widgets

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.glasslauncher.data.model.CalendarEventInfo
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.WidgetStackItemEntity
import com.glasslauncher.data.model.WidgetType
import com.glasslauncher.system.AppWidgetHostManager
import com.glasslauncher.system.MediaPlaybackState
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.absoluteValue

internal val LocalWidgetGlass = compositionLocalOf { Color.Transparent }

private val LocalMediaPreviewInteractive = compositionLocalOf { true }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WidgetStackCard(
    hazeState: HazeState,
    settings: LauncherSettings,
    stackedWidgets: ImmutableList<WidgetStackItemEntity>,
    appWidgetHostManager: AppWidgetHostManager,
    mediaState: MediaPlaybackState,
    nextEvent: CalendarEventInfo?,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaSeek: (Long) -> Unit,
    onOpenWidgetManager: () -> Unit,
    onOpenMusic: () -> Unit,
    onEnableMediaAccess: () -> Unit,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier,
    onSaveQuickNote: (String) -> Unit = {}
) {
    val items = stackedWidgets.filterNot {
        it.type == WidgetType.BUILT_IN_MEDIA && settings.hideMediaWhenIdle && mediaState.title.isBlank()
    }.ifEmpty {
        listOf(WidgetStackItemEntity(id = -1, type = WidgetType.BUILT_IN_MEDIA, position = 0, label = "Media"))
    }
    val pageCount = items.size
    val weatherIdx = items.indexOfFirst { it.type == WidgetType.BUILT_IN_WEATHER }
    val mediaIdx = items.indexOfFirst { it.type == WidgetType.BUILT_IN_MEDIA }
    val hasActiveMedia = mediaState.title.isNotBlank()
    val initialIdx = if (!hasActiveMedia && weatherIdx >= 0) weatherIdx else 0
    val pagerState = rememberPagerState(initialPage = initialIdx, pageCount = { pageCount })

    LaunchedEffect(hasActiveMedia, mediaState.isPlaying, items.size) {
        if ((mediaState.isPlaying || hasActiveMedia) && mediaIdx >= 0 && pagerState.currentPage != mediaIdx) {
            if (mediaState.isPlaying) {
                pagerState.animateScrollToPage(mediaIdx)
            }
        } else if (!hasActiveMedia && weatherIdx >= 0 && pagerState.currentPage != weatherIdx) {
            pagerState.animateScrollToPage(weatherIdx)
        }
    }

    var isPagerLockedForScrub by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Borderless floating stack for built-in widgets (Concept A); only 3rd-party Android AppWidgets use a glass card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height((settings.widgetStackHeightDp - 14).coerceIn(72, 130).dp)
        ) {
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !isPagerLockedForScrub,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val item = items.getOrNull(page) ?: return@HorizontalPager
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val clamped = pageOffset.coerceIn(0f, 1f)
                            val scale = lerp(0.92f, 1f, 1f - clamped)
                            scaleX = scale
                            scaleY = scale
                            alpha = lerp(0.35f, 1f, 1f - clamped)
                        }
                ) {
                    when (item.type) {
                        WidgetType.BUILT_IN_MEDIA -> MediaWidgetHost(
                            mediaState = mediaState,
                            style = settings.mediaPlayerStyle,
                            showCard = settings.mediaCardBackground,
                            accentColor = Color(settings.palette.accentArgb),
                            onPlayPause = onMediaPlayPause,
                            onNext = onMediaNext,
                            onPrev = onMediaPrev,
                            onSeek = onMediaSeek,
                            onScrubActiveChanged = { isPagerLockedForScrub = it },
                            onCycleStyle = onOpenWidgetManager,
                            onOpenMusic = onOpenMusic,
                            onEnableMediaAccess = onEnableMediaAccess
                        )
                        WidgetType.APP_WIDGET -> {
                            val widgetId = item.appWidgetId
                            if (widgetId != null) {
                                Box(modifier = Modifier.fillMaxSize().orvynWidgetCard(true)) {
                                    HostedAppWidgetPage(
                                        appWidgetId = widgetId,
                                        label = item.label,
                                        appWidgetHostManager = appWidgetHostManager
                                    )
                                }
                            }
                        }
                        else -> BuiltInCard(item.type, settings, nextEvent, onOpenCalendar, onOpenWidgetManager, onSaveQuickNote)
                    }
                }
            }
        }

        // Bouncy spring page indicator pills (only show when >1 stacked widget)
        if (pageCount > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pageCount) { index ->
                    val selected = pagerState.currentPage == index
                    val pillWidth by animateDpAsState(
                        targetValue = if (selected) 18.dp else 5.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "dotWidth_$index"
                    )
                    val pillAlpha by animateFloatAsState(
                        targetValue = if (selected) 0.90f else 0.28f,
                        animationSpec = tween(180),
                        label = "dotAlpha_$index"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(4.dp)
                            .width(pillWidth)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = pillAlpha))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
/** The shared glass card look used by the player, weather, agenda and Android widgets. */
@Composable
internal fun Modifier.orvynWidgetCard(enabled: Boolean): Modifier =
    if (!enabled) this else {
        val shape = RoundedCornerShape(20.dp)
        this
            .clip(shape)
            .background(LocalWidgetGlass.current)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .padding(horizontal = 6.dp)
    }

/** Live, non-interactive preview of a media player style with sample data, used in Settings. */
@Composable
fun MediaStylePreview(
    style: MediaPlayerStyle,
    showCard: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
    playing: Boolean = false
) {
    val sampleTitle = stringResource(R.string.sample_song_title)
    val sampleArtist = stringResource(R.string.sample_artist)
    val sample = remember(sampleTitle, sampleArtist, playing) {
        MediaPlaybackState(
            hasNotificationAccess = true,
            isActive = true,
            isPlaying = playing,
            title = sampleTitle,
            artist = sampleArtist,
            positionMs = 62_000L,
            durationMs = 190_000L
        )
    }
    Box(modifier = modifier.height(92.dp)) {
        CompositionLocalProvider(LocalMediaPreviewInteractive provides false) {
            MediaWidgetHost(
                mediaState = sample,
                style = style,
                showCard = showCard,
                accentColor = accentColor,
                onPlayPause = {},
                onNext = {},
                onPrev = {},
                onSeek = {},
                onScrubActiveChanged = {},
                onCycleStyle = {},
                onOpenMusic = {},
                onEnableMediaAccess = {}
            )
        }
    }
}

@Composable
private fun MediaWidgetHost(
    mediaState: MediaPlaybackState,
    style: MediaPlayerStyle,
    showCard: Boolean,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onScrubActiveChanged: (Boolean) -> Unit,
    onCycleStyle: () -> Unit,
    onOpenMusic: () -> Unit,
    onEnableMediaAccess: () -> Unit
) {
    val view = LocalView.current

    // Accurate live 1-second timer ticker while playing (never jumps backward on pause!)
    var livePositionMs by remember(mediaState.title, mediaState.artist) {
        mutableLongStateOf(mediaState.positionMs)
    }
    LaunchedEffect(mediaState.positionMs) {
        if (!mediaState.isPlaying || kotlin.math.abs(mediaState.positionMs - livePositionMs) > 2500L) {
            if (mediaState.isPlaying || mediaState.positionMs > livePositionMs) {
                livePositionMs = mediaState.positionMs
            }
        }
    }
    LaunchedEffect(mediaState.isPlaying, mediaState.durationMs) {
        while (mediaState.isPlaying && mediaState.durationMs > 0L) {
            delay(1000L)
            livePositionMs = (livePositionMs + 1000L).coerceAtMost(mediaState.durationMs)
        }
    }

    // Local scrubbing state so dragging tracks your finger 1:1 at 90Hz without spamming MediaSession IPC
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubFraction by remember { mutableFloatStateOf(0f) }

    val progressFraction = if (mediaState.durationMs > 0L) {
        (livePositionMs.toFloat() / mediaState.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val smoothPlaybackProgress by animateFloatAsState(
        targetValue = progressFraction,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "mediaProgress"
    )
    val displayedProgress = if (isScrubbing) scrubFraction else smoothPlaybackProgress
    val displayedPositionMs = if (isScrubbing && mediaState.durationMs > 0L) {
        (mediaState.durationMs * scrubFraction).toLong()
    } else livePositionMs

    val handleSeekCommit: (Float) -> Unit = { frac ->
        if (mediaState.durationMs > 0L) {
            val targetMs = (mediaState.durationMs * frac.coerceIn(0f, 1f)).toLong()
            livePositionMs = targetMs
            onSeek(targetMs)
        }
    }

    val interactive = LocalMediaPreviewInteractive.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (interactive) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!mediaState.hasNotificationAccess) onEnableMediaAccess()
                            else onOpenMusic()
                        }
                    )
                } else {
                    Modifier
                }
            )
    ) {
        if (!mediaState.hasNotificationAccess) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.media_enable),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.media_enable_hint),
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 12.sp
                )
            }
            return@Box
        }

        AnimatedContent(
            targetState = style,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
            label = "mediaStyle"
        ) { activeStyle ->
            when (activeStyle) {
                MediaPlayerStyle.VINYL_STRIP -> VinylStripMediaLayout(
                    mediaState = mediaState,
                    showCard = showCard,
                    livePositionMs = displayedPositionMs,
                    progress = displayedProgress,
                    isScrubbing = isScrubbing,
                    accentColor = accentColor,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrev = onPrev,
                    onScrubStart = { frac ->
                        isScrubbing = true
                        onScrubActiveChanged(true)
                        scrubFraction = frac
                    },
                    onScrubMove = { frac ->
                        scrubFraction = frac
                    },
                    onScrubEnd = { cancelled ->
                        val finalFrac = scrubFraction
                        isScrubbing = false
                        onScrubActiveChanged(false)
                        if (!cancelled) {
                            handleSeekCommit(finalFrac)
                        }
                    },
                    onTapSeek = handleSeekCommit
                )
                MediaPlayerStyle.CLASSIC_GLASS -> ClassicGlassMediaLayout(
                    mediaState = mediaState,
                    livePositionMs = displayedPositionMs,
                    progress = displayedProgress,
                    accentColor = accentColor,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrev = onPrev,
                    onSeekFraction = handleSeekCommit
                )
                MediaPlayerStyle.ALBUM_BACKDROP -> FullBleedArtMediaLayout(
                    mediaState = mediaState,
                    livePositionMs = displayedPositionMs,
                    progress = displayedProgress,
                    accentColor = accentColor,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrev = onPrev,
                    onSeekFraction = handleSeekCommit
                )
                MediaPlayerStyle.COMPACT_PILL -> CompactPillMediaLayout(
                    mediaState = mediaState,
                    progress = displayedProgress,
                    accentColor = accentColor,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrev = onPrev
                )
                MediaPlayerStyle.TAPE_DECK -> TapeDeckMediaLayout(
                    mediaState = mediaState,
                    showCard = showCard,
                    progress = displayedProgress,
                    accentColor = accentColor,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrev = onPrev,
                    onSeekFraction = handleSeekCommit
                )
                MediaPlayerStyle.MINIMAL -> MinimalMediaLayout(mediaState, accentColor, onPlayPause, onNext, onPrev)
                MediaPlayerStyle.MINIMAL_WAVE -> MinimalWaveMediaLayout(
                    mediaState = mediaState,
                    progress = displayedProgress,
                    accentColor = accentColor,
                    onPlayPause = onPlayPause,
                    onNext = onNext,
                    onPrev = onPrev,
                    onScrubStart = { frac ->
                        isScrubbing = true
                        onScrubActiveChanged(true)
                        scrubFraction = frac
                    },
                    onScrubMove = { frac ->
                        scrubFraction = frac
                    },
                    onScrubEnd = { finalFrac ->
                        isScrubbing = false
                        onScrubActiveChanged(false)
                        handleSeekCommit(finalFrac)
                    },
                    onSeekFraction = handleSeekCommit
                )
            }
        }
    }
}

/**
 * Preset 1 (Default): Vinyl Strip (#7 + #10 Hybrid)
 * Ultra-compact ~92dp Liquid Glass strip with slow-spinning circular vinyl album art,
 * zero dead space, inline artist + timer, tight right-side glass controls, and a scrubbable bottom edge bar.
 */
@Composable
private fun VinylStripMediaLayout(
    mediaState: MediaPlaybackState,
    showCard: Boolean,
    livePositionMs: Long,
    progress: Float,
    isScrubbing: Boolean,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onScrubStart: (Float) -> Unit,
    onScrubMove: (Float) -> Unit,
    onScrubEnd: (Boolean) -> Unit,
    onTapSeek: (Float) -> Unit
) {
    // Continuous smooth vinyl rotation while playing, freezes gently when paused
    var vinylAngle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(mediaState.isPlaying) {
        if (!mediaState.isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            androidx.compose.runtime.withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = (frameNanos - lastNanos) / 1_000_000_000f
                    vinylAngle = (vinylAngle + dtSec * 36f) % 360f
                }
                lastNanos = frameNanos
            }
        }
    }

    val discScale by animateFloatAsState(
        targetValue = if (mediaState.isPlaying) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "vinylScale"
    )

    // Track skip direction (+1 = Next, -1 = Previous) for smooth directional song transitions
    var skipDirection by remember { mutableIntStateOf(1) }
    val trackKey = "${mediaState.title}|${mediaState.artist}"

    val scrubView = LocalView.current
    val latestProgress by rememberUpdatedState(progress)
    val latestOnScrubStart by rememberUpdatedState(onScrubStart)
    val latestOnScrubMove by rememberUpdatedState(onScrubMove)
    val latestOnScrubEnd by rememberUpdatedState(onScrubEnd)
    var scrubOriginFrac by remember { mutableFloatStateOf(-1f) }

    val interactive = LocalMediaPreviewInteractive.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (interactive) {
                    Modifier.pointerInput(mediaState.durationMs) {
                        var originFrac = 0f
                        var rawFrac = 0f
                        var snappedToOrigin = true
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                if (mediaState.durationMs <= 0L) return@detectDragGesturesAfterLongPress
                                scrubView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                originFrac = latestProgress.coerceIn(0f, 1f)
                                rawFrac = originFrac
                                snappedToOrigin = true
                                scrubOriginFrac = originFrac
                                latestOnScrubStart(originFrac)
                            },
                            onDrag = { change, dragAmount ->
                                if (mediaState.durationMs <= 0L) return@detectDragGesturesAfterLongPress
                                change.consume()
                                // Velocity-sensitive scrubbing: slow drag = pinpoint precision, fast drag = zips further
                                val speedBoost = 1f + (kotlin.math.abs(dragAmount.x) / 12f).coerceAtMost(3.0f)
                                val deltaFrac = (dragAmount.x * speedBoost) / (size.width.coerceAtLeast(1) * 0.9f)
                                rawFrac = (rawFrac + deltaFrac).coerceIn(0f, 1f)

                                // Magnetic snap-back detent when dragging back near where you started
                                val nearOrigin = kotlin.math.abs(rawFrac - originFrac) < 0.032f
                                if (nearOrigin && !snappedToOrigin) {
                                    snappedToOrigin = true
                                    scrubView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                } else if (!nearOrigin && snappedToOrigin) {
                                    snappedToOrigin = false
                                }
                                val effectiveFrac = if (nearOrigin) originFrac else rawFrac
                                latestOnScrubMove(effectiveFrac)
                            },
                            onDragEnd = {
                                scrubOriginFrac = -1f
                                latestOnScrubEnd(snappedToOrigin)
                            },
                            onDragCancel = {
                                scrubOriginFrac = -1f
                                latestOnScrubEnd(true)
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .orvynWidgetCard(showCard)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Concept A: Spinning Vinyl Disc + Rim Circular Progress Ring (hold + drag left/right anywhere to seek!)
            // Size ring + disc from the space the card really has, so the ring stays a perfect circle
            BoxWithConstraints(
                modifier = Modifier.size(70.dp),
                contentAlignment = Alignment.Center
            ) {
                val ringDiameter = minOf(maxWidth, maxHeight)
                val discDiameter = ringDiameter * (60f / 70f)
                Canvas(modifier = Modifier.size(ringDiameter)) {
                    val strokePx = (if (isScrubbing) 3.6.dp else 2.2.dp).toPx()
                    val inset = strokePx / 2f
                    val arcSize = androidx.compose.ui.geometry.Size(
                        size.width - strokePx,
                        size.height - strokePx
                    )
                    drawArc(
                        color = Color.White.copy(alpha = if (isScrubbing) 0.28f else 0.16f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = Offset(inset, inset),
                        size = arcSize,
                        style = Stroke(width = strokePx)
                    )
                    val sweep = (progress.coerceIn(0f, 1f) * 360f).coerceAtLeast(if (mediaState.isPlaying || isScrubbing) 3f else 0f)
                    if (sweep > 0f) {
                        drawArc(
                            color = if (isScrubbing) accentColor else Color.White.copy(alpha = 0.94f),
                            startAngle = -90f,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    // Origin anchor dot on the vinyl rim while scrubbing so you can see & snap back to where you started
                    if (isScrubbing && scrubOriginFrac >= 0f) {
                        val angleRad = Math.toRadians((scrubOriginFrac * 360f - 90f).toDouble())
                        val r = (size.width - strokePx) / 2f
                        val cx = size.width / 2f + (r * kotlin.math.cos(angleRad)).toFloat()
                        val cy = size.height / 2f + (r * kotlin.math.sin(angleRad)).toFloat()
                        drawCircle(
                            color = Color.White,
                            radius = 3.2.dp.toPx(),
                            center = Offset(cx, cy)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(discDiameter)
                        .graphicsLayer {
                            scaleX = discScale
                            scaleY = discScale
                            rotationZ = vinylAngle
                        }
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    BurnDissolveAlbumArt(
                        trackKey = trackKey,
                        albumArt = mediaState.albumArt,
                        skipDirection = skipDirection,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(Color(0xE6080A0E))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            // Smooth directional slide + fade on Title/Artist with crisp clipping & readability shadow
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(4.dp)),
                verticalArrangement = Arrangement.Center
            ) {
                AnimatedContent(
                    targetState = mediaState.title to mediaState.artist,
                    transitionSpec = {
                        val dir = skipDirection
                        (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { dir * (it / 4) } +
                            fadeIn(tween(240))) togetherWith
                            (slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { -dir * (it / 4) } +
                                fadeOut(tween(160)))
                    },
                    label = "trackTextSwitch"
                ) { (title, artist) ->
                    Column {
                        Text(
                            text = (title.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_nothing)),
                            style = TextStyle(
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 18.sp,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 8f
                                )
                            ),
                            maxLines = 1,
                            modifier = Modifier.basicMarquee(
                                iterations = Int.MAX_VALUE,
                                initialDelayMillis = 1200,
                                velocity = 28.dp
                            )
                        )
                        val artistLine = if (mediaState.durationMs > 0L) {
                            stringResource(R.string.two_part, artist.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_tap_open), formatTimeMs(livePositionMs))
                        } else {
                            (artist.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_tap_open))
                        }
                        Text(
                            text = artistLine,
                            style = TextStyle(
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 12.sp,
                                lineHeight = 15.sp,
                                fontFeatureSettings = "tnum",
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.65f),
                                    offset = Offset(0f, 1.5f),
                                    blurRadius = 6f
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(Modifier.width(6.dp))

            // Clean floating transport buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BouncyMediaButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.media_previous),
                    buttonSize = 36.dp,
                    iconSize = 22.dp,
                    onClick = {
                        skipDirection = -1
                        onPrev()
                    }
                )
                BouncyPlayPauseButton(
                    isPlaying = mediaState.isPlaying,
                    size = 40.dp,
                    solidWhite = false,
                    onClick = onPlayPause
                )
                BouncyMediaButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.media_next),
                    buttonSize = 36.dp,
                    iconSize = 22.dp,
                    onClick = {
                        skipDirection = 1
                        onNext()
                    }
                )
            }
        }
    }
}

/**
 * Preset 2: Liquid Control (Compact)
 */
@Composable
private fun ClassicGlassMediaLayout(
    mediaState: MediaPlaybackState,
    livePositionMs: Long,
    progress: Float,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeekFraction: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtSquircle(
                mediaState = mediaState,
                size = 42.dp,
                cornerRadius = 12.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = (mediaState.title.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_nothing)),
                    color = Color.White,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = (mediaState.artist.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_tap_open_music)),
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (mediaState.isPlaying) {
                Spacer(Modifier.width(8.dp))
                AnimatedEqualizerBars(accentColor = accentColor)
            }
        }

        MediaSeekBarWithTimers(
            livePositionMs = livePositionMs,
            durationMs = mediaState.durationMs,
            progress = progress,
            accentColor = accentColor,
            onSeekFraction = onSeekFraction
        )
    }
}

/**
 * Preset 2: Full-Bleed Art Banner
 * Softly blurred & darkened album art fills the card behind the specular glass rim,
 * with crisp typography, live timers, and oversized pill controls.
 */
@Composable
private fun FullBleedArtMediaLayout(
    mediaState: MediaPlaybackState,
    livePositionMs: Long,
    progress: Float,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeekFraction: (Float) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        val art = mediaState.albumArt
        if (art != null) {
            Image(
                bitmap = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(18.dp)
                    .graphicsLayer { alpha = 0.55f }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = (mediaState.title.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_nothing)),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = (mediaState.artist.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_tap_open_music)),
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(12.dp))
                BouncyPlayPauseButton(
                    isPlaying = mediaState.isPlaying,
                    size = 44.dp,
                    solidWhite = true,
                    onClick = onPlayPause
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BouncyMediaButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.media_previous),
                    buttonSize = 34.dp,
                    iconSize = 24.dp,
                    onClick = onPrev
                )
                Box(modifier = Modifier.weight(1f)) {
                    MediaSeekBarWithTimers(
                        livePositionMs = livePositionMs,
                        durationMs = mediaState.durationMs,
                        progress = progress,
                        accentColor = Color.White,
                        onSeekFraction = onSeekFraction
                    )
                }
                BouncyMediaButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.media_next),
                    buttonSize = 34.dp,
                    iconSize = 24.dp,
                    onClick = onNext
                )
            }
        }
    }
}

/**
 * Preset 3: Editorial Minimal Split
 * Large squircle album art on the left, clean info + compact mono timer badge + bold controls on the right.
 */
@Composable
private fun EditorialMinimalMediaLayout(
    mediaState: MediaPlaybackState,
    livePositionMs: Long,
    progress: Float,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeekFraction: (Float) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AlbumArtSquircle(
            mediaState = mediaState,
            size = 86.dp,
            cornerRadius = 20.dp
        )
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = (mediaState.title.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_nothing)),
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = (mediaState.artist.takeIf { it.isNotBlank() } ?: stringResource(R.string.media_tap_open_music)),
                    color = Color.White.copy(alpha = 0.66f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(6.dp))

            MediaSeekBarWithTimers(
                livePositionMs = livePositionMs,
                durationMs = mediaState.durationMs,
                progress = progress,
                accentColor = accentColor,
                onSeekFraction = onSeekFraction
            )

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BouncyMediaButton(
                    icon = Icons.Rounded.SkipPrevious,
                    contentDescription = stringResource(R.string.media_previous),
                    buttonSize = 34.dp,
                    iconSize = 24.dp,
                    onClick = onPrev
                )
                BouncyPlayPauseButton(
                    isPlaying = mediaState.isPlaying,
                    size = 38.dp,
                    solidWhite = false,
                    onClick = onPlayPause
                )
                BouncyMediaButton(
                    icon = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.media_next),
                    buttonSize = 34.dp,
                    iconSize = 24.dp,
                    onClick = onNext
                )
            }
        }
    }
}

@Composable
private fun AlbumArtSquircle(
    mediaState: MediaPlaybackState,
    size: Dp,
    cornerRadius: Dp
) {
    val artScale by animateFloatAsState(
        targetValue = if (mediaState.isPlaying) 1f else 0.94f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "artScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = artScale
                scaleY = artScale
            }
            .clip(shape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.22f), shape),
        contentAlignment = Alignment.Center
    ) {
        val art = mediaState.albumArt
        if (art != null) {
            Image(
                bitmap = art,
                contentDescription = mediaState.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.80f),
                modifier = Modifier.size(size * 0.42f)
            )
        }
    }
}

@Composable
private fun MediaSeekBarWithTimers(
    livePositionMs: Long,
    durationMs: Long,
    progress: Float,
    accentColor: Color,
    onSeekFraction: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = formatTimeMs(livePositionMs),
            style = TextStyle(
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 10.5.sp,
                fontFeatureSettings = "tnum"
            )
        )

        // Inline scrubbable track
        val interactive = LocalMediaPreviewInteractive.current
        Box(
            modifier = Modifier
                .weight(1f)
                .height(16.dp)
                .then(
                    if (interactive) {
                        Modifier
                            .pointerInput(durationMs) {
                                detectTapGestures { offset ->
                                    val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    onSeekFraction(frac)
                                }
                            }
                            .pointerInput(durationMs) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    onSeekFraction(frac)
                                }
                            }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.92f), accentColor)
                            )
                        )
                )
            }
        }

        Text(
            text = if (durationMs > 0L) formatTimeMs(durationMs) else "--:--",
            style = TextStyle(
                color = Color.White.copy(alpha = 0.58f),
                fontSize = 10.5.sp,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

private fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.getDefault(), "%d:%02d", min, sec)
}

@Composable
private fun AnimatedEqualizerBars(accentColor: Color) {
    val transition = rememberInfiniteTransition(label = "eq")
    val bar1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(370), RepeatMode.Reverse),
        label = "b3"
    )

    Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        modifier = Modifier.height(14.dp)
    ) {
        listOf(bar1, bar2, bar3).forEach { h ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((14f * h).dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.95f))
            )
        }
    }
}

@Composable
private fun BouncyPlayPauseButton(
    isPlaying: Boolean,
    size: Dp,
    solidWhite: Boolean,
    onClick: () -> Unit
) {
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.85f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "playScale"
    )

    val bgAlpha by animateFloatAsState(
        targetValue = if (pressed) {
            if (solidWhite) 0.78f else 0.42f
        } else {
            if (solidWhite) 0.94f else 0.22f
        },
        animationSpec = tween(110),
        label = "playBgAlpha"
    )

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(Color.White.copy(alpha = bgAlpha))
            .border(1.dp, Color.White.copy(alpha = if (pressed) 0.65f else if (solidWhite) 0.95f else 0.32f), CircleShape)
            .then(
                if (LocalMediaPreviewInteractive.current) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null
                    ) {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onClick()
                    }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(
            targetState = isPlaying,
            transitionSpec = {
                (fadeIn(tween(140)) + scaleIn(initialScale = 0.72f)) togetherWith
                    (fadeOut(tween(110)) + scaleOut(targetScale = 0.72f))
            },
            contentAlignment = Alignment.Center,
            label = "playPauseIcon"
        ) { playing ->
            Icon(
                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (playing) stringResource(R.string.media_pause) else stringResource(R.string.media_play),
                tint = if (solidWhite) Color(0xFF0A0D12) else Color.White,
                modifier = Modifier
                    .size(size * 0.56f)
                    .graphicsLayer {
                        // Optical centering for the Play triangle
                        translationX = if (playing) 0f else this.size.width * 0.045f
                    }
            )
        }
    }
}

@Composable
private fun BouncyMediaButton(
    icon: ImageVector,
    contentDescription: String,
    buttonSize: Dp,
    iconSize: Dp,
    onClick: () -> Unit
) {
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.82f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "btnScale"
    )

    val pressGlowAlpha by animateFloatAsState(
        targetValue = if (pressed) 0.24f else 0f,
        animationSpec = tween(100),
        label = "btnGlow"
    )

    Box(
        modifier = Modifier
            .size(buttonSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(Color.White.copy(alpha = pressGlowAlpha))
            .then(
                if (LocalMediaPreviewInteractive.current) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null
                    ) {
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        onClick()
                    }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.size(iconSize)
        )
    }
}

/** Raw numbers only; the words are picked in the user's language when shown. */
private data class LiveWeatherState(
    val tempC: Int? = null,
    val weatherCode: Int = 2,
    val isDay: Boolean = true,
    val isRaining: Boolean = false,
    val precipNow: Double = 0.0,
    val maxRainChance: Int = 0,
    val loading: Boolean = true,
    val offline: Boolean = false
)

private object WeatherMemoryCache {
    @Volatile var cached: LiveWeatherState? = null
    @Volatile var fetchedAtMs: Long = 0L
}

private suspend fun fetchLiveWeather(): LiveWeatherState = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    val now = System.currentTimeMillis()
    val existing = WeatherMemoryCache.cached
    if (existing != null && now - WeatherMemoryCache.fetchedAtMs < 15 * 60 * 1000L) {
        return@withContext existing
    }
    var lat = 51.4988 // Vlissingen / Zeeland fallback
    var lon = 3.6136
    runCatching {
        val conn = java.net.URL("https://ipwho.is/").openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 2500
        conn.readTimeout = 2500
        if (conn.responseCode == 200) {
            val json = org.json.JSONObject(conn.inputStream.bufferedReader().readText())
            if (json.optBoolean("success", false)) {
                lat = json.optDouble("latitude", lat)
                lon = json.optDouble("longitude", lon)
            }
        }
        conn.disconnect()
    }
    val fresh = runCatching {
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,precipitation,weather_code,is_day" +
            "&hourly=precipitation_probability,precipitation&forecast_hours=6&timezone=auto"
        val conn = java.net.URL(url).openConnection() as java.net.HttpURLConnection
        conn.connectTimeout = 3000
        conn.readTimeout = 3000
        val body = conn.inputStream.bufferedReader().readText()
        conn.disconnect()
        val root = org.json.JSONObject(body)
        val current = root.getJSONObject("current")
        val temp = kotlin.math.round(current.optDouble("temperature_2m", 11.0)).toInt()
        val precipNow = current.optDouble("precipitation", 0.0)
        val code = current.optInt("weather_code", 0)
        val isDay = current.optInt("is_day", 1) == 1

        val hourly = root.optJSONObject("hourly")
        val probs = hourly?.optJSONArray("precipitation_probability")
        var maxRainChance = 0
        if (probs != null) {
            for (i in 0 until minOf(probs.length(), 6)) {
                val p = probs.optInt(i, 0)
                if (p > maxRainChance) maxRainChance = p
            }
        }

        val raining = precipNow >= 0.1 || code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99)
        LiveWeatherState(
            tempC = temp,
            weatherCode = code,
            isDay = isDay,
            isRaining = raining,
            precipNow = precipNow,
            maxRainChance = maxRainChance,
            loading = false
        )
    }.getOrElse {
        LiveWeatherState(tempC = null, loading = false, offline = true)
    }
    WeatherMemoryCache.cached = fresh
    WeatherMemoryCache.fetchedAtMs = now
    fresh
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactWeatherWidget(showCard: Boolean, onLongPress: () -> Unit) {
    var weather by remember { mutableStateOf(WeatherMemoryCache.cached ?: LiveWeatherState()) }

    LaunchedEffect(Unit) {
        weather = fetchLiveWeather()
    }

    val weatherIcon = when {
        weather.weatherCode in listOf(95, 96, 99) -> Icons.Rounded.Thunderstorm
        weather.isRaining -> Icons.Rounded.WaterDrop
        weather.weatherCode in listOf(3, 45, 48) -> Icons.Rounded.Cloud
        weather.isDay -> Icons.Rounded.WbSunny
        else -> Icons.Rounded.NightsStay
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .orvynWidgetCard(showCard)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = onLongPress
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = when {
                    weather.offline -> stringResource(R.string.weather_title)
                    else -> stringResource(com.glasslauncher.ui.i18n.weatherConditionRes(weather.weatherCode, weather.isDay))
                },
                style = TextStyle(
                    color = Color.White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.65f),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.WaterDrop,
                    contentDescription = null,
                    tint = if (weather.isRaining) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = when {
                        weather.loading -> stringResource(R.string.compact_checking)
                        weather.offline -> stringResource(R.string.weather_offline)
                        weather.precipNow >= 0.1 -> stringResource(
                            R.string.compact_rain_now,
                            String.format(java.util.Locale.getDefault(), "%.1f", weather.precipNow),
                            weather.maxRainChance
                        )
                        weather.maxRainChance >= 40 -> stringResource(R.string.compact_rain_likely, weather.maxRainChance)
                        weather.maxRainChance > 0 -> stringResource(R.string.compact_rain_chance, weather.maxRainChance)
                        else -> stringResource(R.string.compact_dry, 0)
                    },
                    style = TextStyle(
                        color = if (weather.isRaining) Color(0xFFBAE6FD) else Color.White.copy(alpha = 0.80f),
                        fontSize = 12.sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.65f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 6f
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = weatherIcon,
                contentDescription = null,
                tint = if (weather.isRaining) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.92f),
                modifier = Modifier.size(23.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = weather.tempC?.let { "${it}°" } ?: "--°",
                style = TextStyle(
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraLight,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.6f),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f
                    )
                )
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactAgendaWidget(
    nextEvent: CalendarEventInfo?,
    accentColor: Color,
    showCard: Boolean,
    onOpenCalendar: () -> Unit,
    onLongPress: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .orvynWidgetCard(showCard)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onOpenCalendar,
                onLongClick = onLongPress
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarToday,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(17.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.Center) {
            if (nextEvent != null) {
                Text(
                    text = nextEvent.title,
                    style = TextStyle(
                        color = Color.White,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Medium,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.65f),
                            offset = Offset(0f, 2f),
                            blurRadius = 8f
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subLine = buildString {
                    append(nextEvent.dayLabel)
                    append(" · ")
                    append(nextEvent.timeRangeLabel)
                    if (!nextEvent.location.isNullOrBlank()) {
                        append(" · ")
                        append(nextEvent.location.substringBefore(",").trim())
                    }
                }
                Text(
                    text = subLine,
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 11.5.sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.65f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 6f
                        )
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    text = stringResource(R.string.agenda_none),
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.90f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.65f),
                            offset = Offset(0f, 2f),
                            blurRadius = 8f
                        )
                    )
                )
                Text(
                    text = stringResource(R.string.agenda_open),
                    style = TextStyle(
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.6f),
                            offset = Offset(0f, 1f),
                            blurRadius = 5f
                        )
                    )
                )
            }
        }
    }
}

/**
 * Music Player Style 4: Floating Pill - compact Dynamic-Island frosted capsule with mini artwork,
 * animated accent equalizer bars, and tight transport controls.
 */
@Composable
private fun CompactPillMediaLayout(
    mediaState: MediaPlaybackState,
    progress: Float,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    val eqTransition = rememberInfiniteTransition(label = "pillEq")
    val eqPhase by eqTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing)),
        label = "pillEqPhase"
    )
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(CircleShape)
                .background(Color(0xB80E121B))
                .border(
                    1.dp,
                    Brush.horizontalGradient(listOf(accentColor.copy(alpha = 0.55f), Color.White.copy(alpha = 0.16f), accentColor.copy(alpha = 0.35f))),
                    CircleShape
                )
                .padding(start = 8.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(accentColor.copy(alpha = 0.55f), Color(0xFF151923)))),
                contentAlignment = Alignment.Center
            ) {
                val art = mediaState.albumArt
                if (art != null) {
                    Image(
                        bitmap = art,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = accentColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress.coerceIn(0f, 1f),
                        useCenter = false,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Canvas(modifier = Modifier.width(12.dp).height(10.dp)) {
                        val barW = size.width / 5f
                        for (i in 0 until 3) {
                            val hFrac = if (mediaState.isPlaying) {
                                0.32f + 0.68f * kotlin.math.abs(kotlin.math.sin(eqPhase + i * 1.3f))
                            } else {
                                listOf(0.45f, 0.80f, 0.55f)[i]
                            }
                            val bh = size.height * hFrac
                            drawLine(
                                color = accentColor,
                                start = Offset(barW * (i * 2 + 0.5f), size.height),
                                end = Offset(barW * (i * 2 + 0.5f), size.height - bh),
                                strokeWidth = barW,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    Text(
                        text = mediaState.title.ifBlank { stringResource(R.string.media_nothing) },
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (mediaState.artist.isNotBlank()) {
                    Text(
                        text = mediaState.artist,
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                BouncyMediaButton(Icons.Rounded.SkipPrevious, stringResource(R.string.media_previous), 28.dp, 16.dp, onPrev)
                BouncyPlayPauseButton(mediaState.isPlaying, 34.dp, solidWhite = false, onClick = onPlayPause)
                BouncyMediaButton(Icons.Rounded.SkipNext, stringResource(R.string.media_next), 28.dp, 16.dp, onNext)
            }
        }
    }
}

/**
 * Music Player Style 5: Cassette Deck - custom-printed album-art cassette label behind a
 * translucent dual-reel window with spinning sprocket hubs and scrubbable tape bar.
 */
@Composable
private fun TapeDeckMediaLayout(
    mediaState: MediaPlaybackState,
    showCard: Boolean,
    progress: Float,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeekFraction: (Float) -> Unit
) {
    val reelTransition = rememberInfiniteTransition(label = "tapeReel")
    val reelDeg by reelTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "tapeReelDeg"
    )
    val rotation = if (mediaState.isPlaying) reelDeg else 0f
    val interactive = LocalMediaPreviewInteractive.current

    Row(
        modifier = Modifier
            .fillMaxSize()
            .orvynWidgetCard(showCard)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Cassette shell with album artwork printed across the label & clear central reel window
        Box(
            modifier = Modifier
                .width(92.dp)
                .height(58.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.linearGradient(listOf(accentColor.copy(alpha = 0.34f), Color(0xFF141824))))
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                .then(
                    if (interactive) {
                        Modifier.pointerInput(mediaState.durationMs) {
                            detectTapGestures { offset ->
                                onSeekFraction((offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f))
                            }
                        }
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            // Album artwork printed as the cassette's sticker label
            val art = mediaState.albumArt
            if (art != null) {
                Image(
                    bitmap = art,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.22f), Color.Black.copy(alpha = 0.44f), Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
            }
            // Frosted translucent central cassette window framing the dual spinning reels
            Box(
                modifier = Modifier
                    .padding(horizontal = 7.dp, vertical = 10.dp)
                    .fillMaxSize()
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color.Black.copy(alpha = 0.36f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(9.dp))
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(2) { reelIdx ->
                        val outerRadiusScale = if (reelIdx == 0) (1f - progress * 0.25f) else (0.75f + progress * 0.25f)
                        Canvas(
                            modifier = Modifier
                                .size(25.dp)
                                .graphicsLayer { rotationZ = rotation }
                        ) {
                            val r = size.minDimension * 0.48f
                            drawCircle(Color.White.copy(alpha = 0.16f), radius = r * outerRadiusScale)
                            drawCircle(accentColor.copy(alpha = 0.90f), radius = r * 0.56f, style = Stroke(width = 1.8.dp.toPx()))
                            for (spoke in 0 until 3) {
                                val a = spoke * (2.0 * Math.PI / 3.0)
                                drawLine(
                                    color = Color.White.copy(alpha = 0.90f),
                                    start = center,
                                    end = Offset(center.x + (r * 0.52f * kotlin.math.cos(a)).toFloat(), center.y + (r * 0.52f * kotlin.math.sin(a)).toFloat()),
                                    strokeWidth = 1.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                            drawCircle(Color(0xFF0A0D14), radius = r * 0.22f)
                        }
                    }
                }
            }
            // Tape progress line along the bottom rim of the cassette
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .fillMaxWidth(0.76f)
                    .height(2.5.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.05f, 1f))
                        .height(2.5.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                text = mediaState.title.ifBlank { stringResource(R.string.media_nothing) },
                color = Color.White,
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (mediaState.artist.isNotBlank()) {
                Text(
                    text = mediaState.artist,
                    color = Color.White.copy(alpha = 0.68f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            BouncyMediaButton(Icons.Rounded.SkipPrevious, stringResource(R.string.media_previous), 28.dp, 16.dp, onPrev)
            BouncyPlayPauseButton(mediaState.isPlaying, 34.dp, solidWhite = true, onClick = onPlayPause)
            BouncyMediaButton(Icons.Rounded.SkipNext, stringResource(R.string.media_next), 28.dp, 16.dp, onNext)
        }
    }
}

@Composable
private fun MinimalCover(mediaState: MediaPlaybackState, accentColor: Color, side: Dp) {
    Box(
        modifier = Modifier
            .size(side)
            .clip(RoundedCornerShape(side * 0.23f))
            .background(Brush.linearGradient(listOf(accentColor.copy(alpha = 0.42f), Color(0xFF151924))))
            .border(0.9.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(side * 0.23f)),
        contentAlignment = Alignment.Center
    ) {
        val art = mediaState.albumArt
        if (art != null) {
            Image(
                bitmap = art,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(Icons.Rounded.MusicNote, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(24.dp))
        }
    }
}

@Composable
private fun MinimalMediaLayout(
    mediaState: MediaPlaybackState,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp)) {
        // Four equal slots keep the transport group centered at every preview width.
        val slot = minOf(maxWidth / 4f, maxHeight, 68.dp)
        val button = minOf(slot * 0.88f, 50.dp)
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center) {
            MinimalCover(mediaState, accentColor, slot * 0.96f)
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly) {
                BouncyMediaButton(Icons.Rounded.SkipPrevious, stringResource(R.string.media_previous), button, button * 0.57f, onPrev)
                BouncyPlayPauseButton(mediaState.isPlaying, button, solidWhite = true, onClick = onPlayPause)
                BouncyMediaButton(Icons.Rounded.SkipNext, stringResource(R.string.media_next), button, button * 0.57f, onNext)
            }
        }
    }
}

/**
 * Music Player Style 6: Minimal Wave - frameless rounded-square album cover on the left,
 * clean editorial title/controls on the right, and a draggable/tappable equalizer waveform timeline!
 */
@Composable
private fun MinimalWaveMediaLayout(
    mediaState: MediaPlaybackState,
    progress: Float,
    accentColor: Color,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onScrubStart: (Float) -> Unit,
    onScrubMove: (Float) -> Unit,
    onScrubEnd: (Float) -> Unit,
    onSeekFraction: (Float) -> Unit
) {
    val waveTransition = rememberInfiniteTransition(label = "waveAnim")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283185f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing)),
        label = "wavePhase"
    )
    val interactive = LocalMediaPreviewInteractive.current
    val view = LocalView.current
    var dragFrac by remember { mutableFloatStateOf(progress) }
    var draggingWave by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MinimalCover(mediaState, accentColor, 62.dp)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mediaState.title.ifBlank { stringResource(R.string.media_nothing) },
                        style = TextStyle(
                            color = Color.White,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            shadow = Shadow(Color.Black.copy(alpha = 0.55f), Offset(0f, 2f), 8f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (mediaState.artist.isNotBlank()) {
                        Text(
                            text = mediaState.artist,
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    BouncyMediaButton(Icons.Rounded.SkipPrevious, stringResource(R.string.media_previous), 32.dp, 18.dp, onPrev)
                    BouncyPlayPauseButton(mediaState.isPlaying, 32.dp, solidWhite = false, onClick = onPlayPause)
                    BouncyMediaButton(Icons.Rounded.SkipNext, stringResource(R.string.media_next), 32.dp, 18.dp, onNext)
                }
            }

            // Interactive equalizer waveform timeline - tap OR drag smoothly to scrub anywhere in the song!
            val shownProgress = if (draggingWave) dragFrac else progress.coerceIn(0f, 1f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .then(
                        if (interactive) {
                            Modifier
                                .pointerInput(mediaState.durationMs) {
                                    detectTapGestures { offset ->
                                        val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        onSeekFraction(frac)
                                    }
                                }
                                .pointerInput(mediaState.durationMs) {
                                    detectHorizontalDragGestures(
                                        onDragStart = { offset ->
                                            val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            draggingWave = true
                                            dragFrac = frac
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                            onScrubStart(frac)
                                        },
                                        onHorizontalDrag = { change, _ ->
                                            change.consume()
                                            val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                            dragFrac = frac
                                            onScrubMove(frac)
                                        },
                                        onDragEnd = {
                                            draggingWave = false
                                            onScrubEnd(dragFrac)
                                        },
                                        onDragCancel = {
                                            draggingWave = false
                                            onScrubEnd(progress.coerceIn(0f, 1f))
                                        }
                                    )
                                }
                        } else {
                            Modifier
                        }
                    )
            ) {
                val bars = 24
                val step = size.width / bars
                val barW = (step * 0.48f).coerceAtLeast(2.dp.toPx())
                val activeIdx = (shownProgress * (bars - 1)).toInt().coerceIn(0, bars - 1)
                for (i in 0 until bars) {
                    val baseH = 0.26f + 0.64f * kotlin.math.abs(kotlin.math.sin(i * 0.78 + 0.4)).toFloat()
                    val liveMod = if (mediaState.isPlaying && !draggingWave) {
                        0.76f + 0.24f * kotlin.math.sin(wavePhase + i * 0.55f)
                    } else if (draggingWave && i == activeIdx) {
                        1.15f
                    } else 1f
                    val h = size.height * (baseH * liveMod).coerceIn(0.20f, 1f)
                    val x = i * step + step * 0.5f
                    val top = (size.height - h) * 0.5f
                    val barColor = when {
                        i == activeIdx && draggingWave -> Color.White
                        i <= activeIdx -> accentColor
                        else -> Color.White.copy(alpha = 0.26f)
                    }
                    drawLine(
                        color = barColor,
                        start = Offset(x, top),
                        end = Offset(x, top + h),
                        strokeWidth = if (i == activeIdx && draggingWave) barW * 1.25f else barW,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

/**
 * Built-In Widget 4: Battery & Device - live Android battery ring, charging indicator,
 * battery temperature, and free internal storage in sleek Liquid Glass.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactBatteryWidget(
    accentColor: Color,
    showCard: Boolean,
    onLongPress: () -> Unit
) {
    val context = LocalContext.current
    var batteryPct by remember { mutableIntStateOf(100) }
    var isCharging by remember { mutableStateOf(false) }
    var tempC by remember { mutableFloatStateOf(0f) }
    var freeGb by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            runCatching {
                val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
                if (intent != null) {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                    if (level >= 0) batteryPct = ((level * 100f) / scale).toInt().coerceIn(0, 100)
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
                    tempC = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f
                }
                val stat = StatFs(Environment.getDataDirectory().path)
                freeGb = (stat.availableBlocksLong * stat.blockSizeLong) / (1024f * 1024f * 1024f)
            }
            delay(30_000L)
        }
    }

    val ringColor = when {
        isCharging -> Color(0xFF34D399)
        batteryPct <= 20 -> Color(0xFFF87171)
        else -> accentColor
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .orvynWidgetCard(showCard)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
                onLongClick = onLongPress
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.size(46.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(Color.White.copy(alpha = 0.16f), -90f, 360f, false, style = Stroke(width = 4.dp.toPx()))
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * (batteryPct / 100f),
                    useCenter = false,
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Icon(
                imageVector = if (isCharging) Icons.Rounded.Bolt else Icons.Rounded.BatteryChargingFull,
                contentDescription = null,
                tint = ringColor,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                text = if (isCharging) stringResource(R.string.widget_battery_charging, batteryPct) else stringResource(R.string.widget_battery_level, batteryPct),
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val meta = buildString {
                if (freeGb > 0f) append(stringResource(R.string.widget_storage_free, freeGb.toInt()))
                if (tempC > 0f) {
                    if (isNotEmpty()) append(" · ")
                    append("${tempC.toInt()}°C")
                }
            }
            if (meta.isNotEmpty()) {
                Text(
                    text = meta,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Built-In Widget 5: Quick Note - tap directly on Home to jot or update a short reminder,
 * persisted automatically in SettingsDataStore.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactNoteWidget(
    noteText: String,
    accentColor: Color,
    showCard: Boolean,
    onSaveNote: (String) -> Unit,
    onLongPress: () -> Unit
) {
    var editing by remember { mutableStateOf(false) }
    var draft by remember(noteText) { mutableStateOf(noteText) }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .orvynWidgetCard(showCard)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { editing = true },
                onLongClick = onLongPress
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accentColor.copy(alpha = 0.16f))
                .border(0.8.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.EditNote, null, tint = accentColor, modifier = Modifier.size(19.dp))
        }
        if (editing) {
            Box(modifier = Modifier.weight(1f)) {
                if (draft.isEmpty()) {
                    Text(
                        text = stringResource(R.string.widget_note_hint),
                        color = Color.White.copy(alpha = 0.48f),
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it.take(160) },
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                    cursorBrush = SolidColor(accentColor),
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accentColor)
                    .clickable {
                        onSaveNote(draft.trim())
                        editing = false
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Check, stringResource(R.string.action_save), tint = Color(0xFF0A0D14), modifier = Modifier.size(16.dp))
            }
        } else {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                Text(
                    text = noteText.ifBlank { stringResource(R.string.widget_note_empty) },
                    color = if (noteText.isBlank()) Color.White.copy(alpha = 0.65f) else Color.White,
                    fontSize = 13.5.sp,
                    fontWeight = if (noteText.isBlank()) FontWeight.Normal else FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.widget_note_tap),
                    color = accentColor.copy(alpha = 0.80f),
                    fontSize = 10.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * Built-In Widget 6: Focus Timer - 1-tap 25-minute Liquid Glass Pomodoro timer right on Home.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CompactFocusWidget(
    accentColor: Color,
    showCard: Boolean,
    onLongPress: () -> Unit
) {
    val totalSeconds = 25 * 60
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("focus_timer", 0) }
    var endsAt by remember { mutableLongStateOf(prefs.getLong("endsAt", 0)) }
    var remainingSec by remember { mutableIntStateOf(prefs.getInt("remaining", totalSeconds)) }
    val running = endsAt > 0L

    fun save(seconds: Int, end: Long) {
        remainingSec = seconds
        endsAt = end
        prefs.edit().putLong("endsAt", end).putInt("remaining", seconds).apply()
    }

    fun toggle() {
        val seconds = if (remainingSec == 0) totalSeconds else remainingSec
        save(seconds, if (running) 0L else System.currentTimeMillis() + seconds * 1000L)
    }

    LaunchedEffect(endsAt) {
        while (endsAt > 0L) {
            val left = endsAt - System.currentTimeMillis()
            if (left <= 0L) {
                save(0, 0L)
                break
            }
            remainingSec = ((left + 999L) / 1000L).coerceAtMost(totalSeconds.toLong()).toInt()
            delay((left - 1) % 1000L + 1)
        }
    }

    val progress = remainingSec.toFloat() / totalSeconds.toFloat()
    val timeText = String.format(Locale.getDefault(), "%02d:%02d", remainingSec / 60, remainingSec % 60)

    Row(
        modifier = Modifier
            .fillMaxSize()
            .orvynWidgetCard(showCard)
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { toggle() },
                onLongClick = onLongPress
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.size(44.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(Color.White.copy(alpha = 0.16f), -90f, 360f, false, style = Stroke(width = 3.5.dp.toPx()))
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Icon(Icons.Rounded.Timer, null, tint = accentColor, modifier = Modifier.size(18.dp))
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                text = if (running) stringResource(R.string.widget_focus_running) else stringResource(R.string.widget_focus_ready),
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.12f))
                    .clickable {
                        save(totalSeconds, 0L)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Refresh, stringResource(R.string.action_reset), tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(15.dp))
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (running) accentColor.copy(alpha = 0.28f) else accentColor)
                    .clickable {
                        toggle()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (running) stringResource(R.string.media_pause) else stringResource(R.string.media_play),
                    tint = if (running) Color.White else Color(0xFF0A0D14),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun StudioWidgetPreview(
    type: WidgetType, settings: LauncherSettings, event: CalendarEventInfo?,
    media: MediaPlaybackState, demoPlaying: Boolean
) {
    val accent = Color(settings.palette.accentArgb)
    val card = settings.mediaCardBackground
    when (type) {
        WidgetType.BUILT_IN_WEEK, WidgetType.BUILT_IN_YEAR, WidgetType.BUILT_IN_WORLD ->
            TimeWidget(type, accent, card, settings.use24HourClock, {}, {})
        WidgetType.BUILT_IN_NOTE -> CompactNoteWidget(settings.quickNote, accent, card, {}, {})
        WidgetType.BUILT_IN_WEATHER -> CompactWeatherWidget(card, {})
        WidgetType.BUILT_IN_BATTERY -> CompactBatteryWidget(accent, card, {})
        WidgetType.BUILT_IN_FOCUS -> CompactFocusWidget(accent, card, {})
        WidgetType.BUILT_IN_AGENDA -> CompactAgendaWidget(event, accent, card, {}, {})
        WidgetType.APP_WIDGET -> Box(Modifier.fillMaxSize().orvynWidgetCard(true), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.wm_android_widget), color = Color.White)
        }
        WidgetType.BUILT_IN_MEDIA -> if (media.title.isBlank()) {
            MediaStylePreview(settings.mediaPlayerStyle, card, accent, Modifier.fillMaxSize(), demoPlaying)
        } else {
            CompositionLocalProvider(LocalMediaPreviewInteractive provides false) {
                MediaWidgetHost(media, settings.mediaPlayerStyle, card, accent,
                    {}, {}, {}, {}, {}, {}, {}, {})
            }
        }
    }
}

@Composable
internal fun BuiltInCard(
    type: WidgetType,
    settings: LauncherSettings,
    nextEvent: CalendarEventInfo?,
    onOpenCalendar: () -> Unit,
    onOpenWidgetManager: () -> Unit,
    onSaveQuickNote: (String) -> Unit
) {
    when (type) {
        WidgetType.BUILT_IN_WEATHER -> CompactWeatherWidget(showCard = settings.mediaCardBackground, onLongPress = onOpenWidgetManager)
        WidgetType.BUILT_IN_AGENDA -> CompactAgendaWidget(
            nextEvent = nextEvent,
            accentColor = Color(settings.palette.accentArgb),
            showCard = settings.mediaCardBackground,
            onOpenCalendar = onOpenCalendar,
            onLongPress = onOpenWidgetManager
        )
        WidgetType.BUILT_IN_BATTERY -> CompactBatteryWidget(
            accentColor = Color(settings.palette.accentArgb),
            showCard = settings.mediaCardBackground,
            onLongPress = onOpenWidgetManager
        )
        WidgetType.BUILT_IN_NOTE -> CompactNoteWidget(
            noteText = settings.quickNote,
            accentColor = Color(settings.palette.accentArgb),
            showCard = settings.mediaCardBackground,
            onSaveNote = onSaveQuickNote,
            onLongPress = onOpenWidgetManager
        )
        WidgetType.BUILT_IN_FOCUS -> CompactFocusWidget(
            accentColor = Color(settings.palette.accentArgb),
            showCard = settings.mediaCardBackground,
            onLongPress = onOpenWidgetManager
        )
        WidgetType.BUILT_IN_WEEK, WidgetType.BUILT_IN_YEAR, WidgetType.BUILT_IN_WORLD ->
            TimeWidget(type, Color(settings.palette.accentArgb), settings.mediaCardBackground,
                settings.use24HourClock, onOpenCalendar, onOpenWidgetManager)
        WidgetType.BUILT_IN_MEDIA, WidgetType.APP_WIDGET -> Unit
    }
}
