package com.glasslauncher.data.repository

import android.app.Notification
import android.app.RemoteInput
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.Immutable
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Immutable
data class InlineNotificationInfo(
    val key: String,
    val packageName: String,
    val title: String,
    val text: String,
    val postTime: Long,
    val canReply: Boolean = false
)

@Singleton
class NotificationRepository @Inject constructor() {

    private val _notificationsByPackage =
        MutableStateFlow<ImmutableMap<String, InlineNotificationInfo>>(persistentMapOf())
    val notificationsByPackage: StateFlow<ImmutableMap<String, InlineNotificationInfo>> =
        _notificationsByPackage.asStateFlow()

    @Volatile
    var cancelCallback: ((String) -> Unit)? = null

    private val replyActions = ConcurrentHashMap<String, Pair<Notification.Action, RemoteInput>>()

    /** Every clearable notification key per app, group summaries included. */
    @Volatile
    private var clearableKeysByPackage: Map<String, List<String>> = emptyMap()

    fun updateActiveNotifications(active: Array<StatusBarNotification>?) {
        if (active == null) {
            replyActions.clear()
            clearableKeysByPackage = emptyMap()
            _notificationsByPackage.value = persistentMapOf()
            return
        }
        clearableKeysByPackage = active
            .filter { it.isClearable }
            .groupBy({ it.packageName }, { it.key })
        val map = linkedMapOf<String, InlineNotificationInfo>()
        val newReplies = HashMap<String, Pair<Notification.Action, RemoteInput>>()
        // Newest first, skip ongoing media/foreground-service notifications
        val sorted = active.sortedByDescending { it.postTime }
        for (sbn in sorted) {
            val notif = sbn.notification ?: continue
            if (sbn.isOngoing) continue
            if ((notif.flags and Notification.FLAG_GROUP_SUMMARY) != 0) continue
            if (notif.category == Notification.CATEGORY_TRANSPORT ||
                notif.category == Notification.CATEGORY_SERVICE
            ) continue

            val extras = notif.extras ?: continue
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
            if (title.isBlank() && text.isBlank()) continue

            if (sbn.packageName !in map) {
                val replyPair = notif.actions?.firstNotNullOfOrNull { action ->
                    val ri = action.remoteInputs?.firstOrNull { it.allowFreeFormInput }
                    if (ri != null && action.actionIntent != null) action to ri else null
                }
                if (replyPair != null) {
                    newReplies[sbn.key] = replyPair
                }
                map[sbn.packageName] = InlineNotificationInfo(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    title = title,
                    text = text,
                    postTime = sbn.postTime,
                    canReply = replyPair != null
                )
            }
        }
        replyActions.clear()
        replyActions.putAll(newReplies)
        _notificationsByPackage.value = map.toImmutableMap()
    }

    fun sendQuickReply(context: Context, key: String, message: String): Boolean {
        val trimmed = message.trim()
        if (trimmed.isBlank()) return false
        val (action, remoteInput) = replyActions[key] ?: return false
        return runCatching {
            val intent = Intent()
            val bundle = Bundle().apply {
                putCharSequence(remoteInput.resultKey, trimmed)
            }
            RemoteInput.addResultsToIntent(arrayOf(remoteInput), intent, bundle)
            action.actionIntent.send(context, 0, intent)
            dismissNotification(key)
            true
        }.getOrDefault(false)
    }

    /**
     * Clears the app's notifications from the shade, not just the one shown in the preview:
     * apps post several plus a group summary, and clearing one left the rest behind.
     */
    fun dismissNotification(key: String) {
        val pkg = _notificationsByPackage.value.values.firstOrNull { it.key == key }?.packageName
        val keys = keysToClear(key, pkg, clearableKeysByPackage)
        // Optimistic instant removal
        _notificationsByPackage.value = _notificationsByPackage.value
            .filterKeys { it != pkg }
            .filterValues { it.key != key }
            .toImmutableMap()
        keys.forEach { k ->
            if (!com.glasslauncher.system.GlassNotificationListenerService.cancelByKey(k)) {
                cancelCallback?.invoke(k)
            }
        }
    }

    companion object {
        @Volatile
        var instance: NotificationRepository? = null
    }

    init {
        instance = this
    }
}

/** The shown notification plus every other clearable one from the same app. */
internal fun keysToClear(shownKey: String, packageName: String?, clearableByPackage: Map<String, List<String>>): List<String> {
    val sameApp = packageName?.let { clearableByPackage[it] }.orEmpty()
    return (listOf(shownKey) + sameApp).distinct()
}
