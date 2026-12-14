package com.glasslauncher.ui.home

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import android.content.pm.ShortcutInfo
import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RemoveCircleOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import kotlinx.coroutines.launch
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.repository.InlineNotificationInfo
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.glass.GlassDialogTokens
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.roundToInt

@Composable
fun PopupFolderOverlay(
    parentApp: AppInfo,
    anchorYPx: Float,
    inlineNotification: InlineNotificationInfo?,
    folderApps: ImmutableList<AppInfo>,
    shortcuts: List<ShortcutInfo>,
    allApps: ImmutableList<AppInfo>,
    hazeState: HazeState,
    settings: LauncherSettings,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onLaunchApp: (AppInfo) -> Unit,
    onLaunchShortcut: (ShortcutInfo) -> Unit,
    onDismissNotification: (String) -> Unit,
    onSendQuickReply: (String, String) -> Unit,
    onAddAppToFolder: (AppInfo) -> Unit,
    onRemoveAppFromFolder: (AppInfo) -> Unit,
    onRename: (String) -> Unit,
    onChangeIcon: () -> Unit,
    onDismiss: () -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var isRenaming by remember { mutableStateOf(false) }
    var isAddingApp by remember { mutableStateOf(false) }

    BackHandler {
        when {
            isAddingApp -> isAddingApp = false
            isEditing -> isEditing = false
            else -> onDismiss()
        }
    }

    val density = LocalDensity.current
    var cardHeightPx by remember { mutableIntStateOf(0) }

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
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 15.dp)
            ) {
                // Minimal Header: icon + title + single Edit/Done toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(enabled = !isAddingApp) { onChangeIcon() }
                        ) {
                            SquircleAppIcon(
                                app = parentApp,
                                iconPackKey = settings.iconPackPackage,
                                loadIcon = loadIcon,
                                size = 26.dp,
                                iconFilter = settings.iconFilterStyle,
                                iconShape = settings.iconShape,
                                cachedIconProvider = cachedIconProvider
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        if (isAddingApp) {
                            Text(
                                text = stringResource(R.string.folder_add_to, parentApp.label),
                                color = Color.White,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            InlineEditableTitle(
                                text = parentApp.label,
                                isEditing = isRenaming,
                                editable = true,
                                accent = Color(settings.palette.accentArgb),
                                fontSize = 15.5.sp,
                                onStartEditing = { isRenaming = true },
                                onSave = { newName ->
                                    onRename(newName)
                                    isRenaming = false
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (isEditing || isAddingApp) {
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .clickable {
                                    if (isAddingApp) {
                                        isAddingApp = false
                                    } else {
                                        isEditing = false
                                    }
                                }
                                .padding(horizontal = 11.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(R.string.action_done),
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_done),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .clickable { isEditing = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = stringResource(R.string.folder_edit),
                                tint = Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.09f))
                Spacer(Modifier.height(8.dp))

                if (isAddingApp) {
                    val folderKeys = remember(folderApps) { folderApps.map { it.componentKey }.toSet() }
                    val candidates = remember(allApps, folderKeys, parentApp) {
                        allApps.filter { it.componentKey != parentApp.componentKey && it.componentKey !in folderKeys }
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 310.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(candidates, key = { it.componentKey }) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        onAddAppToFolder(app)
                                        isAddingApp = false
                                    }
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SquircleAppIcon(
                                    app = app,
                                    iconPackKey = settings.iconPackPackage,
                                    loadIcon = loadIcon,
                                    size = 32.dp,
                                    iconFilter = settings.iconFilterStyle,
                                    iconShape = settings.iconShape,
                                    cachedIconProvider = cachedIconProvider
                                )
                                Spacer(Modifier.width(14.dp))
                                Text(
                                    text = app.label,
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.action_add),
                                    tint = Color.White.copy(alpha = 0.55f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                } else {
                    // 0. Active Notification at the top (swipe left/right to dismiss + inline Quick Reply!)
                    if (inlineNotification != null) {
                        var replyText by remember(inlineNotification.key) { mutableStateOf("") }
                        val notifOffsetX = remember(inlineNotification.key) { Animatable(0f) }
                        val notifScope = rememberCoroutineScope()
                        val notifView = LocalView.current
                        val dismissThresholdPx = with(density) { 88.dp.toPx() }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    translationX = notifOffsetX.value
                                    alpha = (1f - (kotlin.math.abs(notifOffsetX.value) / (dismissThresholdPx * 2.2f)))
                                        .coerceIn(0.15f, 1f)
                                }
                                .pointerInput(inlineNotification.key) {
                                    detectHorizontalDragGestures(
                                        onHorizontalDrag = { change, dragAmount ->
                                            change.consume()
                                            notifScope.launch {
                                                notifOffsetX.snapTo(notifOffsetX.value + dragAmount)
                                            }
                                        },
                                        onDragEnd = {
                                            if (kotlin.math.abs(notifOffsetX.value) >= dismissThresholdPx) {
                                                notifView.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                                onDismissNotification(inlineNotification.key)
                                            } else {
                                                notifScope.launch {
                                                    notifOffsetX.animateTo(
                                                        0f,
                                                        animationSpec = spring(
                                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                                            stiffness = Spring.StiffnessMedium
                                                        )
                                                    )
                                                }
                                            }
                                        },
                                        onDragCancel = {
                                            notifScope.launch { notifOffsetX.animateTo(0f) }
                                        }
                                    )
                                }
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable {
                                    onDismiss()
                                    onLaunchApp(parentApp)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    if (inlineNotification.title.isNotBlank()) {
                                        Text(
                                            text = inlineNotification.title,
                                            color = Color.White,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (inlineNotification.text.isNotBlank()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = inlineNotification.text,
                                            color = Color.White.copy(alpha = 0.78f),
                                            fontSize = 12.5.sp,
                                            lineHeight = 16.sp,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.12f))
                                        .clickable { onDismissNotification(inlineNotification.key) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.notif_dismiss),
                                        tint = Color.White.copy(alpha = 0.80f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            if (inlineNotification.canReply) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black.copy(alpha = 0.24f))
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                        if (replyText.isEmpty()) {
                                            Text(
                                                text = stringResource(R.string.notif_quick_reply),
                                                color = Color.White.copy(alpha = 0.45f),
                                                fontSize = 12.5.sp
                                            )
                                        }
                                        BasicTextField(
                                            value = replyText,
                                            onValueChange = { replyText = it },
                                            singleLine = true,
                                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                                            cursorBrush = SolidColor(Color(settings.palette.accentArgb)),
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                            keyboardActions = KeyboardActions(
                                                onSend = {
                                                    if (replyText.isNotBlank()) {
                                                        onSendQuickReply(inlineNotification.key, replyText)
                                                        replyText = ""
                                                    }
                                                }
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Spacer(Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (replyText.isNotBlank()) Color(settings.palette.accentArgb)
                                                else Color.White.copy(alpha = 0.12f)
                                            )
                                            .clickable(enabled = replyText.isNotBlank()) {
                                                onSendQuickReply(inlineNotification.key, replyText)
                                                replyText = ""
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Send,
                                            contentDescription = stringResource(R.string.notif_send),
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }

                    // 1. Clean, Airy Folder Apps List (no boxes, no '-' unless editing!)
                    if (folderApps.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            folderApps.forEach { child ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            if (isEditing) {
                                                onRemoveAppFromFolder(child)
                                            } else {
                                                onDismiss()
                                                onLaunchApp(child)
                                            }
                                        }
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    SquircleAppIcon(
                                        app = child,
                                        iconPackKey = settings.iconPackPackage,
                                        loadIcon = loadIcon,
                                        size = 34.dp,
                                        iconFilter = settings.iconFilterStyle,
                                        iconShape = settings.iconShape,
                                        cachedIconProvider = cachedIconProvider
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Text(
                                        text = child.label,
                                        color = Color.White.copy(alpha = 0.96f),
                                        fontSize = 15.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AnimatedVisibility(
                                        visible = isEditing,
                                        enter = fadeIn(),
                                        exit = fadeOut()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RemoveCircleOutline,
                                            contentDescription = stringResource(R.string.folder_remove),
                                            tint = Color(0xFFFF8A8A).copy(alpha = 0.88f),
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clickable { onRemoveAppFromFolder(child) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Android App Shortcuts (only when not editing)
                    if (shortcuts.isNotEmpty() && !isEditing) {
                        if (folderApps.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                            Spacer(Modifier.height(6.dp))
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            shortcuts.forEach { shortcut ->
                                val label = shortcut.shortLabel?.toString()
                                    ?: shortcut.longLabel?.toString()
                                    ?: stringResource(R.string.folder_shortcut)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            onDismiss()
                                            onLaunchShortcut(shortcut)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(Color.White.copy(alpha = 0.10f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = null,
                                            tint = Color.White.copy(alpha = 0.86f),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = label,
                                        color = Color.White.copy(alpha = 0.92f),
                                        fontSize = 14.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 3. Edit-only "+ Add app" button
                    AnimatedVisibility(visible = isEditing) {
                        Column {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable { isAddingApp = true }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.folder_add_app),
                                    color = Color.White,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }

                    if (folderApps.isEmpty() && shortcuts.isEmpty() && !isEditing) {
                        Text(
                            text = stringResource(R.string.folder_empty_hint, parentApp.label),
                            color = Color.White.copy(alpha = 0.58f),
                            fontSize = 13.sp,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
