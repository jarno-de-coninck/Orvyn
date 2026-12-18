package com.glasslauncher.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.home.ClockFace
import com.glasslauncher.ui.home.SquircleAppIcon
import com.glasslauncher.ui.theme.toFontFamily
import com.glasslauncher.ui.i18n.label
import com.glasslauncher.ui.widgets.MediaStylePreview
import kotlin.math.roundToInt

/**
 * Lays [content] out at real phone width ([designWidth]) and shrinks it to fit the space it gets,
 * so a preview shows the true layout and sizes, just smaller.
 */
@Composable
fun ScaledToFit(designWidth: Dp, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier.clipToBounds()) { measurables, constraints ->
        val designPx = designWidth.roundToPx()
        val available = constraints.maxWidth
        val scale = available.toFloat() / designPx
        val placeable = measurables.first().measure(Constraints(minWidth = designPx, maxWidth = designPx))
        layout(available, (placeable.height * scale).roundToInt()) {
            placeable.placeWithLayer(0, 0) {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0f)
            }
        }
    }
}

/** Which parts of Home a preview shows. */
data class MiniHomeParts(val clock: Boolean = true, val media: Boolean = true, val apps: Boolean = true)

/**
 * Home exactly as [settings] would draw it (clock, date and weather, music player, app rows),
 * at real size. Wrap it in [ScaledToFit] to show it small. [background] defaults to a dark
 * backdrop with an accent glow; themes pass their own art.
 */
@Composable
fun MiniHome(
    settings: LauncherSettings,
    previewApps: List<AppInfo>,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    parts: MiniHomeParts = MiniHomeParts(),
    maxApps: Int = 4,
    background: (@Composable BoxScope.() -> Unit)? = null
) {
    val accent = Color(settings.palette.accentArgb)
    val family = settings.font.toFontFamily()
    val shadow = Shadow(Color.Black.copy(alpha = 0.45f), Offset(0f, 3f), 10f)
    Box(modifier = Modifier.fillMaxWidth()) {
        if (background != null) {
            Box(modifier = Modifier.matchParentSize()) { background() }
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.46f)
                            )
                        )
                    )
            )
        }
        val clockAlign = when (settings.clockAlignment) {
            com.glasslauncher.data.model.HomeAlignment.LEFT -> Alignment.Start
            com.glasslauncher.data.model.HomeAlignment.CENTER -> Alignment.CenterHorizontally
            com.glasslauncher.data.model.HomeAlignment.RIGHT -> Alignment.End
        }
        val appAlign = when (settings.homeAlignment) {
            com.glasslauncher.data.model.HomeAlignment.LEFT -> Alignment.Start
            com.glasslauncher.data.model.HomeAlignment.CENTER -> Alignment.CenterHorizontally
            com.glasslauncher.data.model.HomeAlignment.RIGHT -> Alignment.End
        }
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 26.dp, vertical = 24.dp)) {
            if (parts.clock) {
                Column(horizontalAlignment = clockAlign, modifier = Modifier.fillMaxWidth()) {
                    if (settings.clockStyle != ClockStyle.HIDDEN) {
                        ClockFace(
                            style = settings.clockStyle,
                            hour = 9,
                            minute = 41,
                            use24h = settings.use24HourClock,
                            accent = accent,
                            fontFamily = family,
                            baseSizeSp = 48f * settings.clockSizeScale.coerceIn(0.75f, 1.85f),
                            shadow = shadow,
                            bold = settings.clockBold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (settings.showDateInHeader) {
                            Text(
                                settings.dateStyle.label,
                                color = Color.White.copy(alpha = 0.88f), fontSize = 16.sp, fontFamily = family
                            )
                        }
                        if (settings.showWeatherInHeader) {
                            Text("14°", color = Color.White.copy(alpha = 0.88f), fontSize = 16.sp, fontFamily = family)
                            Text(androidx.compose.ui.res.stringResource(com.glasslauncher.R.string.rain_at, "15:00"), color = accent, fontSize = 14.sp, fontFamily = family)
                        }
                    }
                }
            }
            if (parts.media) {
                Spacer(Modifier.height(22.dp))
                MediaStylePreview(
                    style = settings.mediaPlayerStyle,
                    showCard = settings.mediaCardBackground,
                    accentColor = accent,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (parts.apps) {
                Spacer(Modifier.height(20.dp))
                when (settings.homeLayoutStyle) {
                    com.glasslauncher.data.model.HomeLayoutStyle.TWO_COLUMN -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            previewApps.take(maxApps.coerceAtLeast(4)).chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { app ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Color.White.copy(alpha = 0.08f))
                                                .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                                                .padding(horizontal = 10.dp, vertical = 8.dp)
                                        ) {
                                            SquircleAppIcon(
                                                app = app,
                                                iconPackKey = settings.iconPackPackage,
                                                loadIcon = loadIcon,
                                                size = (settings.iconSizeDp - 4).coerceAtLeast(28).dp,
                                                iconFilter = settings.iconFilterStyle,
                                                iconShape = settings.iconShape,
                                                cachedIconProvider = cachedIconProvider,
                                                accent = accent
                                            )
                                            Text(
                                                if (settings.appLabelUppercase) app.label.uppercase() else app.label,
                                                color = Color.White.copy(alpha = 0.94f),
                                                fontSize = (settings.appLabelSizeSp - 2).coerceAtLeast(12).sp,
                                                fontWeight = if (settings.appLabelBold) FontWeight.Bold else FontWeight.Medium,
                                                fontFamily = family,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    com.glasslauncher.data.model.HomeLayoutStyle.ICON_DOCK -> {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 28.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            previewApps.take(4).forEach { app ->
                                SquircleAppIcon(
                                    app = app,
                                    iconPackKey = settings.iconPackPackage,
                                    loadIcon = loadIcon,
                                    size = (settings.iconSizeDp + 10).coerceAtMost(56).dp,
                                    iconFilter = settings.iconFilterStyle,
                                    iconShape = settings.iconShape,
                                    cachedIconProvider = cachedIconProvider,
                                    accent = accent
                                )
                            }
                        }
                    }

                    com.glasslauncher.data.model.HomeLayoutStyle.TEXT_ONLY -> {
                        Column(
                            horizontalAlignment = appAlign,
                            verticalArrangement = Arrangement.spacedBy((settings.appListSpacingDp + 10).dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            previewApps.take(maxApps).forEach { app ->
                                Text(
                                    if (settings.appLabelUppercase) app.label.uppercase() else app.label,
                                    color = Color.White.copy(alpha = 0.96f),
                                    fontSize = (settings.appLabelSizeSp + 4).sp,
                                    fontWeight = if (settings.appLabelBold) FontWeight.Bold else FontWeight.Medium,
                                    fontFamily = family,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    com.glasslauncher.data.model.HomeLayoutStyle.LIST -> {
                        Column(
                            horizontalAlignment = appAlign,
                            verticalArrangement = Arrangement.spacedBy((settings.appListSpacingDp + 10).dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            previewApps.take(maxApps).forEach { app ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (settings.homeAlignment == com.glasslauncher.data.model.HomeAlignment.RIGHT && settings.showAppLabels) {
                                        Text(
                                            if (settings.appLabelUppercase) app.label.uppercase() else app.label,
                                            color = Color.White.copy(alpha = 0.95f),
                                            fontSize = settings.appLabelSizeSp.sp,
                                            fontWeight = if (settings.appLabelBold) FontWeight.SemiBold else FontWeight.Normal,
                                            fontFamily = family,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.width(14.dp))
                                    }
                                    SquircleAppIcon(
                                        app = app,
                                        iconPackKey = settings.iconPackPackage,
                                        loadIcon = loadIcon,
                                        size = settings.iconSizeDp.dp,
                                        iconFilter = settings.iconFilterStyle,
                                        iconShape = settings.iconShape,
                                        cachedIconProvider = cachedIconProvider,
                                        accent = accent
                                    )
                                    if (settings.homeAlignment != com.glasslauncher.data.model.HomeAlignment.RIGHT && settings.showAppLabels) {
                                        Spacer(Modifier.width(14.dp))
                                        Text(
                                            if (settings.appLabelUppercase) app.label.uppercase() else app.label,
                                            color = Color.White.copy(alpha = 0.95f),
                                            fontSize = settings.appLabelSizeSp.sp,
                                            fontWeight = if (settings.appLabelBold) FontWeight.SemiBold else FontWeight.Normal,
                                            fontFamily = family,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * The one tile used by every visual picker in Settings (themes, clock, music player, icons, fonts):
 * a mini Home with the option applied, its name underneath, and an accent ring when it's in use.
 */
@Composable
fun LookOptionTile(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    previewAspect: Float = 0.92f,
    overlay: (@Composable BoxScope.() -> Unit)? = null,
    preview: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.04f))
            .border(if (selected) 2.dp else 1.dp, if (selected) accent else Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Same preview height on every tile so rows always line up
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(previewAspect)
                .clip(RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.TopStart
        ) {
            ScaledToFit(designWidth = 380.dp, modifier = Modifier.fillMaxWidth()) { preview() }
            // The preview is look-only: one tap anywhere picks this option
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onClick
                    )
            )
            overlay?.invoke(this)
        }
        Column(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
            Text(
                label,
                fontSize = 12.5.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = Color.White.copy(alpha = if (selected) 1f else 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(subtitle, fontSize = 10.5.sp, color = Color.White.copy(alpha = 0.60f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
