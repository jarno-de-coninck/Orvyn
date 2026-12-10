package com.glasslauncher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState

/**
 * Clean, minimal Liquid Glass action sheet shown when long-pressing an app.
 * Replaces the stock Android DropdownMenu and includes a direct entry to Launcher Settings.
 */
@Composable
fun AppActionSheetOverlay(
    app: AppInfo,
    anchorYPx: Float,
    isFavorite: Boolean,
    hazeState: HazeState,
    settings: LauncherSettings,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onOpenPopupFolder: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRename: (String?) -> Unit,
    onHide: () -> Unit,
    onAppInfo: () -> Unit,
    onOpenLayoutEditMode: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val density = LocalDensity.current
    var cardHeightPx by remember { mutableIntStateOf(0) }
    var isRenaming by remember { mutableStateOf(false) }
    var renameText by remember(app.componentKey) { mutableStateOf(app.label) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 28.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val topSafePx = with(density) { 56.dp.toPx() }
        val bottomSafePx = with(density) { 56.dp.toPx() }
        val effectiveAnchor = if (anchorYPx > 0f) anchorYPx else screenHeightPx * 0.5f
        val maxTopPx = (screenHeightPx - bottomSafePx - cardHeightPx).coerceAtLeast(topSafePx)
        val topOffsetPx = (effectiveAnchor - cardHeightPx * 0.5f).coerceIn(topSafePx, maxTopPx)

        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = 28.dp,
            blurRadius = (settings.glassBlurRadiusDp + 6f).coerceAtMost(24f).dp,
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = (settings.glassTintAlpha + 0.16f).coerceAtMost(0.45f),
            specularAlpha = settings.specularBorderAlpha,
            tiltXProvider = tiltXProvider,
            tiltYProvider = tiltYProvider,
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, topOffsetPx.roundToInt()) }
                .onSizeChanged { cardHeightPx = it.height }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SquircleAppIcon(
                        app = app,
                        iconPackKey = settings.iconPackPackage,
                        loadIcon = loadIcon,
                        size = 34.dp,
                        iconFilter = settings.iconFilterStyle,
                        iconShape = settings.iconShape,
                        cachedIconProvider = cachedIconProvider
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = app.label,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (isFavorite) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = if (isRenaming) 0.22f else 0.10f))
                                .clickable { isRenaming = !isRenaming },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Rename",
                                tint = Color.White.copy(alpha = 0.88f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                if (isRenaming && isFavorite) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black.copy(alpha = 0.26f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = renameText,
                            onValueChange = { renameText = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            cursorBrush = SolidColor(Color(settings.palette.accentArgb)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    onRename(renameText)
                                    onDismiss()
                                }
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(Color(settings.palette.accentArgb))
                                .clickable {
                                    onRename(renameText)
                                    onDismiss()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Save name",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Primary 2-column quick action tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassActionPill(
                        icon = Icons.Rounded.FolderOpen,
                        label = "Folder",
                        onClick = { onDismiss(); onOpenPopupFolder() },
                        modifier = Modifier.weight(1f)
                    )
                    GlassActionPill(
                        icon = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        label = if (isFavorite) "Unpin" else "Favorite",
                        onClick = { onDismiss(); onToggleFavorite() },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isFavorite) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassActionPill(
                            icon = Icons.Rounded.ArrowUpward,
                            label = "Move up",
                            onClick = { onDismiss(); onMoveUp() },
                            modifier = Modifier.weight(1f)
                        )
                        GlassActionPill(
                            icon = Icons.Rounded.ArrowDownward,
                            label = "Move down",
                            onClick = { onDismiss(); onMoveDown() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassActionPill(
                        icon = Icons.Rounded.VisibilityOff,
                        label = "Hide app",
                        onClick = { onDismiss(); onHide() },
                        modifier = Modifier.weight(1f)
                    )
                    GlassActionPill(
                        icon = Icons.Rounded.Info,
                        label = "App info",
                        onClick = { onDismiss(); onAppInfo() },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.10f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                // Direct entry to Edit Layout & Launcher Settings (side-by-side, accent-tinted)
                val accent = Color(settings.palette.accentArgb)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable {
                                onDismiss()
                                onOpenLayoutEditMode()
                            }
                            .padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "↕ Spacing",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1.25f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.18f))
                            .clickable {
                                onDismiss()
                                onOpenLauncherSettings()
                            }
                            .padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Settings",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassActionPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.86f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.92f),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
