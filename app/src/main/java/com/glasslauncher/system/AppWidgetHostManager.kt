package com.glasslauncher.system

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.SizeF
import androidx.compose.runtime.Immutable
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Immutable
data class AvailableWidgetInfo(
    val provider: ComponentName,
    val label: String,
    val appLabel: String,
    val providerInfo: AppWidgetProviderInfo
)

@Singleton
class AppWidgetHostManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    val appWidgetManager: AppWidgetManager = AppWidgetManager.getInstance(context)
    val appWidgetHost: AppWidgetHost = AppWidgetHost(context, HOST_ID)

    @Volatile
    private var isListening = false

    fun startListening() {
        if (!isListening) {
            runCatching {
                appWidgetHost.startListening()
                isListening = true
            }
        }
    }

    fun stopListening() {
        if (isListening) {
            runCatching {
                appWidgetHost.stopListening()
                isListening = false
            }
        }
    }

    fun allocateWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteWidgetId(appWidgetId: Int) {
        runCatching { appWidgetHost.deleteAppWidgetId(appWidgetId) }
    }

    fun bindWidgetIfAllowed(appWidgetId: Int, provider: ComponentName): Boolean =
        appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, provider)

    fun createBindIntent(appWidgetId: Int, provider: ComponentName): Intent =
        Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider)
        }

    fun getProviderInfo(appWidgetId: Int): AppWidgetProviderInfo? =
        appWidgetManager.getAppWidgetInfo(appWidgetId)

    fun createHostView(activityContext: Context, appWidgetId: Int, widthDp: Float, heightDp: Float): AppWidgetHostView? {
        val info = getProviderInfo(appWidgetId) ?: return null
        return runCatching {
            appWidgetHost.createView(activityContext, appWidgetId, info).apply {
                setAppWidget(appWidgetId, info)
                updateAppWidgetSize(Bundle(), listOf(SizeF(widthDp, heightDp)))
            }
        }.getOrNull()
    }

    fun listInstalledWidgets(): List<AvailableWidgetInfo> {
        val pm = context.packageManager
        return runCatching {
            appWidgetManager.installedProviders.mapNotNull { info ->
                val provider = info.provider ?: return@mapNotNull null
                val label = info.loadLabel(pm)?.trim().orEmpty().ifBlank { provider.shortClassName }
                val appLabel = runCatching {
                    val appInfo = pm.getApplicationInfo(provider.packageName, 0)
                    pm.getApplicationLabel(appInfo).toString()
                }.getOrDefault(provider.packageName)
                AvailableWidgetInfo(
                    provider = provider,
                    label = label,
                    appLabel = appLabel,
                    providerInfo = info
                )
            }.sortedWith(compareBy({ it.appLabel.lowercase() }, { it.label.lowercase() }))
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val HOST_ID = 1024
    }
}
