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
        serviceInstance = this
        MediaSessionMonitor.instance?.attach()
        NotificationRepository.instance?.let { repo ->
            repo.cancelCallback = { key -> runCatching { cancelNotification(key) } }
            repo.updateActiveNotifications(runCatching { activeNotifications }.getOrNull())
        }
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        if (serviceInstance === this) serviceInstance = null
        MediaSessionMonitor.instance?.detach()
        NotificationRepository.instance?.cancelCallback = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        serviceInstance = this
        NotificationRepository.instance?.updateActiveNotifications(
            runCatching { activeNotifications }.getOrNull()
        )
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        serviceInstance = this
        NotificationRepository.instance?.updateActiveNotifications(
            runCatching { activeNotifications }.getOrNull()
        )
    }

    companion object {
        @Volatile
        var serviceInstance: GlassNotificationListenerService? = null
            private set

        fun cancelByKey(key: String): Boolean {
            val svc = serviceInstance ?: return false
            return runCatching {
                svc.cancelNotification(key)
                true
            }.getOrDefault(false)
        }
    }
}
