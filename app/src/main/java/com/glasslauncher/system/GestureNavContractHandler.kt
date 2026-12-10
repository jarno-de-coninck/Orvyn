package com.glasslauncher.system

import android.content.ComponentName
import android.content.Intent
import android.graphics.Rect
import android.graphics.RectF
import android.os.Build
import android.os.Bundle
import android.os.Message
import android.util.Log
import android.view.View
import java.util.concurrent.ConcurrentHashMap

/**
 * Implements Android's AOSP Launcher3 `gesture_nav_contract_v1` handshake so Android 13/14/15/16+
 * gesture navigation smoothly animates closing apps back into their matching Orvyn Home icon
 * instead of stalling or dropping frames.
 */
object GestureNavContractHandler {

    internal const val EXTRA_GESTURE_CONTRACT = "gesture_nav_contract_v1"
    internal const val EXTRA_ICON_POSITION = "gesture_nav_contract_icon_position"
    internal const val EXTRA_REMOTE_CALLBACK = "android.intent.extra.REMOTE_CALLBACK"
    private const val TAG = "OrvynGestureNav"

    private val iconBoundsByPackage = ConcurrentHashMap<String, RectF>()

    fun registerHomeIconBounds(packageName: String, bounds: RectF) {
        if (bounds.width() > 0f && bounds.height() > 0f) {
            iconBoundsByPackage[packageName] = RectF(bounds)
        }
    }

    fun getHomeIconRect(packageName: String): Rect? {
        val b = iconBoundsByPackage[packageName] ?: return null
        return Rect(b.left.toInt(), b.top.toInt(), b.right.toInt(), b.bottom.toInt())
    }

    fun clearHomeIconBounds() {
        iconBoundsByPackage.clear()
    }

    internal fun resolveTargetBounds(
        packageName: String?,
        screenWidth: Int,
        screenHeight: Int
    ): RectF {
        if (!packageName.isNullOrBlank()) {
            iconBoundsByPackage[packageName]?.let { return RectF(it) }
        }
        // Clean center-bottom fallback target when closing an app not pinned on Home
        val size = (minOf(screenWidth, screenHeight) * 0.12f).coerceAtLeast(96f)
        val cx = screenWidth * 0.5f
        val cy = screenHeight * 0.62f
        return RectF(cx - size / 2f, cy - size / 2f, cx + size / 2f, cy + size / 2f)
    }

    @Suppress("DEPRECATION")
    fun handleIntent(intent: Intent?, decorView: View): Boolean {
        if (intent == null) return false
        val extras = intent.getBundleExtra(EXTRA_GESTURE_CONTRACT) ?: return false
        intent.removeExtra(EXTRA_GESTURE_CONTRACT)

        val componentName: ComponentName? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelable(Intent.EXTRA_COMPONENT_NAME, ComponentName::class.java)
        } else {
            extras.getParcelable(Intent.EXTRA_COMPONENT_NAME)
        }
        val callback: Message? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            extras.getParcelable(EXTRA_REMOTE_CALLBACK, Message::class.java)
        } else {
            extras.getParcelable(EXTRA_REMOTE_CALLBACK)
        }

        if (callback == null || callback.replyTo == null) return false

        val width = decorView.width.takeIf { it > 0 } ?: decorView.resources.displayMetrics.widthPixels
        val height = decorView.height.takeIf { it > 0 } ?: decorView.resources.displayMetrics.heightPixels
        val targetRect = resolveTargetBounds(componentName?.packageName, width, height)

        return runCatching {
            val resultBundle = Bundle().apply {
                putParcelable(EXTRA_ICON_POSITION, targetRect)
            }
            val reply = Message.obtain().apply {
                copyFrom(callback)
                data = resultBundle
            }
            callback.replyTo.send(reply)
            true
        }.onFailure {
            Log.w(TAG, "GestureNavContract reply failed", it)
        }.getOrDefault(false)
    }
}
