package com.glasslauncher.system

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.glasslauncher.data.repository.NotificationRepository

/**
 * Lightweight NotificationListenerService powering:
 * 1. Live MediaSessionManager metadata & transport controls
 * 2. Niagara-style inline notification previews + swipe-to-dismiss
 */
class GlassNotificationListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        MediaSessionMonitor.instance?.attach()
        NotificationRepository.instance?.let { repo ->
            repo.cancelCallback = { key -> runCatching { cancelNotification(key) } }
            repo.updateActiveNotifications(runCatching { activeNotifications }.getOrNull())
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        MediaSessionMonitor.instance?.detach()
        NotificationRepository.instance?.cancelCallback = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        NotificationRepository.instance?.updateActiveNotifications(
            runCatching { activeNotifications }.getOrNull()
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        NotificationRepository.instance?.updateActiveNotifications(
            runCatching { activeNotifications }.getOrNull()
        )
    }
}
