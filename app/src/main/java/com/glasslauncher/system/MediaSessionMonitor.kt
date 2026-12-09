package com.glasslauncher.system

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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

    private val _state = MutableStateFlow(MediaPlaybackState(hasNotificationAccess = hasNotificationAccess()))
    val state: StateFlow<MediaPlaybackState> = _state.asStateFlow()

    private var activeController: MediaController? = null
    private var isListening = false
    private var lastArtKey: String? = null
    private var lastArtImage: ImageBitmap? = null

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
            artBmp?.asImageBitmap().also {
                if (it != null) {
                    lastArtKey = artKey
                    lastArtImage = it
                }
            }
        }

        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val pbState = pb?.state
        val isPlaying = when (pbState) {
            PlaybackState.STATE_PLAYING,
            PlaybackState.STATE_BUFFERING,
            PlaybackState.STATE_SKIPPING_TO_NEXT,
            PlaybackState.STATE_SKIPPING_TO_PREVIOUS,
            PlaybackState.STATE_FAST_FORWARDING,
            PlaybackState.STATE_REWINDING -> true
            else -> false
        }
        val basePos = pb?.position?.coerceAtLeast(0L) ?: 0L
        val elapsedSinceUpdate = if (pbState == PlaybackState.STATE_PLAYING && pb.lastPositionUpdateTime > 0L) {
            ((SystemClock.elapsedRealtime() - pb.lastPositionUpdateTime) * pb.playbackSpeed).toLong()
                .coerceAtLeast(0L)
        } else 0L
        val position = if (duration > 0L) (basePos + elapsedSinceUpdate).coerceAtMost(duration) else basePos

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

    fun seekTo(positionMs: Long) {
        val target = positionMs.coerceAtLeast(0L)
        _state.value = _state.value.copy(positionMs = target)
        activeController?.transportControls?.seekTo(target)
    }

    fun togglePlayPause() {
        val ctrl = activeController ?: return
        val currentlyPlaying = _state.value.isPlaying
        // Optimistic 0ms UI flip so Play/Pause responds on the very next 90Hz frame
        _state.value = _state.value.copy(isPlaying = !currentlyPlaying)
        if (currentlyPlaying) {
            ctrl.transportControls.pause()
        } else {
            ctrl.transportControls.play()
        }
    }

    fun skipNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        val ctrl = activeController ?: return
        val pkg = ctrl.packageName
        if (pkg == "com.spotify.music") {
            // Spotify reliably honors hardware MediaButton KeyEvents for Previous track
            val down = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            val up = KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            ctrl.dispatchMediaButtonEvent(down)
            ctrl.dispatchMediaButtonEvent(up)
        } else {
            ctrl.transportControls.skipToPrevious()
        }
    }

    companion object {
        @Volatile
        var instance: MediaSessionMonitor? = null
            private set
    }
}
