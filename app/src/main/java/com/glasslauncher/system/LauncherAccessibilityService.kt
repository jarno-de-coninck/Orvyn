package com.glasslauncher.system

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Minimal opt-in AccessibilityService used solely to expand the notification shade
 * cleanly on Android 14 / OxygenOS 14 when swiping down anywhere on the home screen.
 * Reads zero screen content.
 */
class LauncherAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    fun expandNotificationShade(): Boolean =
        performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)

    fun lockScreen(): Boolean =
        performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)

    companion object {
        @Volatile
        var instance: LauncherAccessibilityService? = null
            private set

        fun isConnected(): Boolean = instance != null

        fun triggerNotificationShade(): Boolean =
            instance?.expandNotificationShade() == true

        fun triggerLockScreen(): Boolean =
            instance?.lockScreen() == true
    }
}
