package com.glasslauncher.ui.widgets

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import android.os.Bundle
import android.util.SizeF
import android.widget.FrameLayout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.glasslauncher.system.AppWidgetHostManager

@Composable
fun HostedAppWidgetPage(
    appWidgetId: Int,
    label: String,
    appWidgetHostManager: AppWidgetHostManager,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        val widthDp = maxWidth.value.coerceAtLeast(120f)
        val heightDp = maxHeight.value.coerceAtLeast(72f)
        val info = appWidgetHostManager.getProviderInfo(appWidgetId)

        if (info == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.widget_unavailable, label),
                    color = Color.White.copy(alpha = 0.60f),
                    fontSize = 12.sp
                )
            }
        } else {
            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        val hostView = appWidgetHostManager.createHostView(ctx, appWidgetId, widthDp, heightDp)
                        if (hostView != null) {
                            addView(
                                hostView,
                                FrameLayout.LayoutParams(
                                    FrameLayout.LayoutParams.MATCH_PARENT,
                                    FrameLayout.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                    }
                },
                update = { container ->
                    val child = container.getChildAt(0) as? android.appwidget.AppWidgetHostView
                    child?.updateAppWidgetSize(Bundle(), listOf(SizeF(widthDp, heightDp)))
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
