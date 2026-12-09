package com.glasslauncher.system

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Immutable
data class MediaPlaybackState(
    val hasNotificationAccess: Boolean = false,
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val packageName: String? = null,
    val albumArt: ImageBitmap? = null,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

@Singleton
class MediaSessionMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val mediaSessionManager =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val listenerComponent =
        ComponentName(context, GlassNotificationListenerService::class.java)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(MediaPlaybackState(hasNotificationAccess = hasNotificationAccess()))
    val state: StateFlow<MediaPlaybackState> = _state.asStateFlow()

    private var activeController: MediaController? = null
    private var isListening = false
    private var lastArtKey: String? = null
    private var lastArtImage: ImageBitmap? = null
    private var artLoadJob: Job? = null

    // Short grace windows so Spotify's delayed/stale callbacks never snap UI backwards after tap/scrub
    @Volatile private var pendingPlayState: Boolean? = null
    @Volatile private var pendingPlayUntilMs: Long = 0L
    @Volatile private var pendingSeekTargetMs: Long? = null
    @Volatile private var pendingSeekUntilMs: Long = 0L

    private val controllerCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishFromController(activeController)
        }

        override fun onPlaybackStateChanged(playbackState: PlaybackState?) {
            publishFromController(activeController)
        }

        override fun onSessionDestroyed() {
            refreshSessions()
        }
    }

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            selectBestController(controllers.orEmpty())
        }

    init {
        instance = this
        attach()
    }

    fun hasNotificationAccess(): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ).orEmpty()
        return enabled.contains(listenerComponent.flattenToString()) ||
            enabled.contains(context.packageName)
    }

    fun attach() {
        val hasAccess = hasNotificationAccess()
        if (!hasAccess) {
            _state.value = MediaPlaybackState(hasNotificationAccess = false)
            return
        }
        if (!isListening) {
            runCatching {
                mediaSessionManager.addOnActiveSessionsChangedListener(
                    sessionsChangedListener,
                    listenerComponent
                )
                isListening = true
            }
        }
        refreshSessions()
    }

    fun detach() {
        if (isListening) {
            runCatching { mediaSessionManager.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
            isListening = false
        }
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
    }

    fun refreshSessions() {
        val hasAccess = hasNotificationAccess()
        if (!hasAccess) {
            _state.value = MediaPlaybackState(hasNotificationAccess = false)
            return
        }
        val controllers = runCatching {
            mediaSessionManager.getActiveSessions(listenerComponent)
        }.getOrDefault(emptyList())
        selectBestController(controllers)
    }

    private fun selectBestController(controllers: List<MediaController>) {
        val best = controllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull {
            it.metadata != null
        } ?: controllers.firstOrNull()

        if (best?.sessionToken != activeController?.sessionToken) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = best
            activeController?.registerCallback(controllerCallback)
        }
        publishFromController(activeController)
    }

    private fun publishFromController(controller: MediaController?) {
        if (controller == null) {
            _state.value = MediaPlaybackState(hasNotificationAccess = hasNotificationAccess())
            return
        }
        val meta = controller.metadata
        val pb = controller.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
            ?: ""
        val artKey = "$title|$artist|${controller.packageName}"

        val artImage: ImageBitmap? = if (artKey == lastArtKey && lastArtImage != null) {
            lastArtImage
        } else {
            val artBmp: Bitmap? = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
            if (artBmp != null) {
                artLoadJob?.cancel()
                artBmp.asImageBitmap().also {
                    lastArtKey = artKey
                    lastArtImage = it
                }
            } else {
                // Spotify often provides an art URI before (or instead of) an inline Bitmap — fetch async!
                val artUri = meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
                    ?: meta?.getString(MediaMetadata.METADATA_KEY_ART_URI)
                    ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
                if (!artUri.isNullOrBlank()) {
                    loadArtUriAsync(artKey, artUri)
                }
                // Keep previous art while fetching so the vinyl never flashes blank on Spotify
                lastArtImage
            }
        }

        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val pbState = pb?.state
        val rawIsPlaying = when (pbState) {
            PlaybackState.STATE_PLAYING,
            PlaybackState.STATE_BUFFERING,
            PlaybackState.STATE_SKIPPING_TO_NEXT,
            PlaybackState.STATE_SKIPPING_TO_PREVIOUS,
            PlaybackState.STATE_FAST_FORWARDING,
            PlaybackState.STATE_REWINDING -> true
            else -> false
        }

        val nowMs = SystemClock.elapsedRealtime()
        val isPlaying = if (pendingPlayState != null && nowMs < pendingPlayUntilMs) {
            if (rawIsPlaying == pendingPlayState) {
                pendingPlayState = null
                rawIsPlaying
            } else {
                pendingPlayState!!
            }
        } else {
            pendingPlayState = null
            rawIsPlaying
        }

        val basePos = pb?.position?.coerceAtLeast(0L) ?: 0L
        val speed = if (pb != null && pb.playbackSpeed > 0.1f) pb.playbackSpeed else 1f
        val elapsedSinceUpdate = if (pbState == PlaybackState.STATE_PLAYING && pb.lastPositionUpdateTime > 0L) {
            ((nowMs - pb.lastPositionUpdateTime) * speed).toLong().coerceAtLeast(0L)
        } else 0L
        val rawPosition = if (duration > 0L) (basePos + elapsedSinceUpdate).coerceAtMost(duration) else basePos

        val position = if (pendingSeekTargetMs != null && nowMs < pendingSeekUntilMs) {
            val target = pendingSeekTargetMs!!
            if (kotlin.math.abs(rawPosition - target) < 2500L) {
                pendingSeekTargetMs = null
                rawPosition
            } else {
                target
            }
        } else {
            pendingSeekTargetMs = null
            rawPosition
        }

        _state.value = MediaPlaybackState(
            hasNotificationAccess = true,
            isActive = title.isNotBlank() || isPlaying,
            isPlaying = isPlaying,
            title = title,
            artist = artist,
            packageName = controller.packageName,
            albumArt = artImage,
            positionMs = position,
            durationMs = duration
        )
    }

    private fun loadArtUriAsync(artKey: String, uriStr: String) {
        artLoadJob?.cancel()
        artLoadJob = scope.launch {
            val bmp = runCatching {
                if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
                    val conn = (URL(uriStr).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 2500
                        readTimeout = 2500
                        instanceFollowRedirects = true
                    }
                    try {
                        if (conn.responseCode == 200) conn.inputStream.use { BitmapFactory.decodeStream(it) }
                        else null
                    } finally {
                        conn.disconnect()
                    }
                } else {
                    context.contentResolver.openInputStream(Uri.parse(uriStr))?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }
            }.getOrNull() ?: return@launch

            val img = bmp.asImageBitmap()
            lastArtKey = artKey
            lastArtImage = img
            val cur = _state.value
            if ("${cur.title}|${cur.artist}|${cur.packageName}" == artKey) {
                _state.value = cur.copy(albumArt = img)
            }
        }
    }

    fun seekTo(positionMs: Long) {
        val target = positionMs.coerceAtLeast(0L)
        pendingSeekTargetMs = target
        pendingSeekUntilMs = SystemClock.elapsedRealtime() + 650L
        _state.value = _state.value.copy(positionMs = target)
        activeController?.transportControls?.seekTo(target)
    }

    fun togglePlayPause() {
        val ctrl = activeController ?: return
        val nextPlaying = !_state.value.isPlaying
        pendingPlayState = nextPlaying
        pendingPlayUntilMs = SystemClock.elapsedRealtime() + 550L
        _state.value = _state.value.copy(isPlaying = nextPlaying)
        if (nextPlaying) {
            ctrl.transportControls.play()
        } else {
            ctrl.transportControls.pause()
        }
    }

    fun skipNext() {
        pendingSeekTargetMs = 0L
        pendingSeekUntilMs = SystemClock.elapsedRealtime() + 500L
        activeController?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        val ctrl = activeController ?: return
        val currentPos = _state.value.positionMs
        pendingSeekTargetMs = 0L
        pendingSeekUntilMs = SystemClock.elapsedRealtime() + 650L
        _state.value = _state.value.copy(positionMs = 0L)

        fun dispatchPrevOnce() {
            val actions = ctrl.playbackState?.actions ?: 0L
            if ((actions and PlaybackState.ACTION_SKIP_TO_PREVIOUS) != 0L) {
                ctrl.transportControls.skipToPrevious()
            } else {
                val down = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                val up = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
                ctrl.dispatchMediaButtonEvent(down)
                ctrl.dispatchMediaButtonEvent(up)
            }
        }

        dispatchPrevOnce()
        // If >3s into a track, Spotify & YT Music only restart the current track on the first skipToPrevious();
        // fire a second skipToPrevious() 140ms later so tapping Previous reliably goes to the previous song!
        if (currentPos > 3000L) {
            scope.launch {
                kotlinx.coroutines.delay(140L)
                dispatchPrevOnce()
            }
        }
    }

    companion object {
        @Volatile
        var instance: MediaSessionMonitor? = null
            private set
    }
}
