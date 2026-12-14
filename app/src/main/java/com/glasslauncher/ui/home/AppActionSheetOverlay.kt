package com.glasslauncher.ui.home

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ime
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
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
import androidx.compose.ui.focus.focusRequester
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
import com.glasslauncher.ui.glass.GlassDialogTokens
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
    onToggleFavorite: () -> Unit,
    onRename: (String?) -> Unit,
    onHide: () -> Unit,
    onAppInfo: () -> Unit,
    canUninstall: Boolean,
    onUninstall: () -> Unit,
    hasCustomIcon: Boolean,
    onChangeIcon: () -> Unit,
    onResetIcon: () -> Unit,
    onOpenLauncherSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val density = LocalDensity.current
    var cardHeightPx by remember { mutableIntStateOf(0) }
    var isRenaming by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = GlassDialogTokens.ScrimAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = GlassDialogTokens.HorizontalMargin),
        contentAlignment = Alignment.TopCenter
    ) {
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val topSafePx = with(density) { 56.dp.toPx() }
        // Keep the card above the keyboard while renaming (the window itself never resizes for it)
        val imeBottomPx = androidx.compose.foundation.layout.WindowInsets.ime.getBottom(density).toFloat()
        val bottomSafePx = maxOf(with(density) { 56.dp.toPx() }, imeBottomPx + with(density) { 12.dp.toPx() })
        val effectiveAnchor = if (anchorYPx > 0f) anchorYPx else screenHeightPx * 0.5f
        val maxTopPx = (screenHeightPx - bottomSafePx - cardHeightPx).coerceAtLeast(topSafePx)
        val topOffsetPx = (effectiveAnchor - cardHeightPx * 0.5f).coerceIn(topSafePx, maxTopPx)

        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = GlassDialogTokens.CornerRadius,
            blurRadius = GlassDialogTokens.blurRadius(settings),
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = GlassDialogTokens.tintAlpha(settings),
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
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onChangeIcon() }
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
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        InlineEditableTitle(
                            text = app.label,
                            isEditing = isRenaming && isFavorite,
                            editable = isFavorite,
                            accent = Color(settings.palette.accentArgb),
                            fontSize = 16.sp,
                            onStartEditing = { isRenaming = true },
                            onSave = { newName ->
                                onRename(newName)
                                isRenaming = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!isRenaming) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = when {
                                        hasCustomIcon -> stringResource(R.string.sheet_tap_edit)
                                        isFavorite -> stringResource(R.string.sheet_tap_icon_name)
                                        else -> stringResource(R.string.sheet_tap_icon)
                                    },
                                    color = Color.White.copy(alpha = 0.55f),
                                    fontSize = 11.5.sp,
                                    maxLines = 1
                                )
                                if (hasCustomIcon) {
                                    Text(" · ", color = Color.White.copy(alpha = 0.40f), fontSize = 11.5.sp)
                                    Text(
                                        text = stringResource(R.string.sheet_reset_icon),
                                        color = Color(settings.palette.accentArgb),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onResetIcon() }
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // One compact row of equal round actions
                Row(modifier = Modifier.fillMaxWidth()) {
                    val cell = Modifier.weight(1f)
                    RoundAction(
                        icon = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                        label = if (isFavorite) stringResource(R.string.sheet_unpin) else stringResource(R.string.sheet_pin),
                        modifier = cell,
                        onClick = { onDismiss(); onToggleFavorite() }
                    )
                    RoundAction(Icons.Rounded.FolderOpen, stringResource(R.string.sheet_folder), modifier = cell, onClick = { onDismiss(); onOpenPopupFolder() })
                    RoundAction(Icons.Rounded.VisibilityOff, stringResource(R.string.sheet_hide), modifier = cell, onClick = { onDismiss(); onHide() })
                    RoundAction(Icons.Rounded.Info, stringResource(R.string.sheet_info), modifier = cell, onClick = { onDismiss(); onAppInfo() })
                    if (canUninstall) {
                        RoundAction(
                            icon = Icons.Rounded.Delete,
                            label = stringResource(R.string.sheet_uninstall),
                            tint = Color(0xFFFFB4AB),
                            modifier = cell,
                            onClick = { onDismiss(); onUninstall() }
                        )
                    }
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.10f),
                    modifier = Modifier.padding(top = 4.dp)
                )

                // One quiet row to the launcher settings (per-app actions stay above)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onDismiss(); onOpenLauncherSettings() }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.80f),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.sheet_home_settings),
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.55f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RoundAction(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(tint?.copy(alpha = 0.20f) ?: Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = tint ?: Color.White.copy(alpha = 0.92f), modifier = Modifier.size(19.dp))
        }
        Text(
            text = label,
            color = tint ?: Color.White.copy(alpha = 0.90f),
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}


/**
 * A title that turns into a text field in the same spot when tapped. Saves on the keyboard's
 * Done key or the check mark; an empty name resets to the original.
 */
@Composable
internal fun InlineEditableTitle(
    text: String,
    isEditing: Boolean,
    editable: Boolean,
    accent: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    onStartEditing: () -> Unit,
    onSave: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = TextStyle(color = Color.White, fontSize = fontSize, fontWeight = FontWeight.SemiBold)
    if (!isEditing) {
        Text(
            text = text,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = editable, onClick = onStartEditing)
                .padding(vertical = 4.dp)
        )
        return
    }
    var value by remember(text) {
        mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(text, androidx.compose.ui.text.TextRange(0, text.length)))
    }
    val focusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    androidx.compose.runtime.LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        BasicTextField(
            value = value,
            onValueChange = { value = it },
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onSave(value.text) }),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .padding(vertical = 4.dp)
        )
        Spacer(Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(accent)
                .clickable { onSave(value.text) },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Check, contentDescription = stringResource(R.string.sheet_save_name), tint = Color.White, modifier = Modifier.size(16.dp))
        }
    }
}
