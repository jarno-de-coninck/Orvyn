package com.glasslauncher.ui.drawer

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shop
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.repository.InstantAnswer
import com.glasslauncher.data.repository.QuickContactInfo
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.glass.LiquidGlassSurface
import com.glasslauncher.ui.home.SquircleAppIcon
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay

internal fun computeDrawerScrollEnabled(wasEnabled: Boolean, drawerProgress: Float): Boolean = when {
    drawerProgress <= 0.02f -> false
    drawerProgress >= 0.985f -> true
    else -> wasEnabled
}

@Composable
fun AppDrawerOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    isDrawerOpen: Boolean,
    drawerProgressProvider: () -> Float,
    query: String,
    instantAnswer: InstantAnswer?,
    matchingContacts: ImmutableList<QuickContactInfo>,
    isFlashlightOn: Boolean,
    ringerModeLabel: String,
    googleSuggestions: ImmutableList<String>,
    recentApps: ImmutableList<AppInfo>,
    allApps: ImmutableList<AppInfo>,
    hiddenApps: ImmutableList<AppInfo> = persistentListOf(),
    favoriteKeys: ImmutableSet<String>,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onQueryChanged: (String) -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onAppLongPress: (AppInfo, Float) -> Unit,
    onDialContact: (String) -> Unit,
    onWhatsAppContact: (String) -> Unit,
    onToggleFlashlight: () -> Unit,
    onCycleRingerMode: () -> Unit,
    onGoogleSearch: (String) -> Unit,
    onPlayStoreSearch: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onDragDelta: (Float) -> Unit,
    onDragSettled: (Float) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val trimmed = query.trim()
    val filteredApps = remember(trimmed, allApps, hiddenApps) { rankAppMatches(allApps, trimmed, hiddenApps) }

    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var isListScrollEnabled by remember { mutableStateOf(false) }

    // Always snap to top when search results or async Google / Instant Answer cards arrive
    LaunchedEffect(trimmed, instantAnswer != null, googleSuggestions.size) {
        if (trimmed.isNotEmpty() || listState.firstVisibleItemIndex > 0) {
            listState.scrollToItem(0)
        }
    }

    // Hysteresis lock: prevents accidental scroll while sliding open, stays unlocked while dragging down to close
    LaunchedEffect(Unit) {
        androidx.compose.runtime.snapshotFlow { drawerProgressProvider() }.collect { p ->
            val next = computeDrawerScrollEnabled(isListScrollEnabled, p)
            if (next != isListScrollEnabled) {
                isListScrollEnabled = next
                if (!next) {
                    listState.scrollToItem(0)
                }
            }
        }
    }

    // Respect auto-keyboard preference on drawer open/close
    LaunchedEffect(isDrawerOpen, settings.drawerAutoKeyboard) {
        if (isDrawerOpen) {
            if (settings.drawerAutoKeyboard) {
                runCatching { focusRequester.requestFocus() }
                keyboardController?.show()
            }
        } else {
            keyboardController?.hide()
        }
    }

    // Allows pulling down smoothly when the list is at the very top, or pushing back up mid-close
    val pullDownConnection = remember(listState) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
                if (atTop && available.y > 0f && source == NestedScrollSource.UserInput) {
                    onDragDelta(available.y)
                    return Offset(0f, available.y)
                }
                if (drawerProgressProvider() < 0.999f && available.y < 0f && source == NestedScrollSource.UserInput) {
                    onDragDelta(available.y)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val atTop = listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset == 0
                val pulledDown = drawerProgressProvider() < 0.995f
                if ((atTop && available.y > 350f) || pulledDown) {
                    onDragSettled(available.y)
                    return available
                }
                return Velocity.Zero
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            // Top drag handle pill — swipe down here anytime to close smoothly
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onVerticalDrag = { _, dragAmount ->
                                onDragDelta(dragAmount)
                            },
                            onDragEnd = { onDragSettled(0f) },
                            onDragCancel = { onDragSettled(0f) }
                        )
                    }
                    .padding(top = 2.dp, bottom = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.32f))
                )
            }

            // Lightweight Glass Search Bar (zero Haze re-blur cost over the pre-blurred backdrop)
            val searchShape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(searchShape)
                    .background(Color.White.copy(alpha = 0.13f))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.45f),
                                Color.White.copy(alpha = 0.10f),
                                Color.White.copy(alpha = 0.25f)
                            )
                        ),
                        shape = searchShape
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.drawer_search_hint),
                                color = Color.White.copy(alpha = 0.48f),
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChanged,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            cursorBrush = SolidColor(Color(settings.palette.accentArgb)),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(
                                onSearch = {
                                    val topApp = filteredApps.firstOrNull()
                                    if (topApp != null) onLaunchApp(topApp)
                                    else if (trimmed.isNotEmpty()) onGoogleSearch(trimmed)
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.drawer_close),
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier
                            .size(22.dp)
                            .clickable {
                                if (query.isNotEmpty()) onQueryChanged("") else onDismiss()
                            }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                state = listState,
                userScrollEnabled = isListScrollEnabled,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(pullDownConnection),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (trimmed.isNotEmpty()) {
                    // 0. Liquid Glass Instant Answer Card (Units, Math, Currency, or Wikipedia + Image)
                    if (instantAnswer != null) {
                        item(key = "instant_answer") {
                            InstantAnswerGlassCard(
                                answer = instantAnswer,
                                accentColor = Color(settings.palette.accentArgb),
                                onOpenUrl = onOpenUrl
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    // 0b. Quick Hardware Toggles (#5: Flashlight & Sound/Vibrate)
                    val qLower = trimmed.lowercase()
                    val showFlashToggle = qLower.startsWith("fl") || qLower.startsWith("tor") || qLower.startsWith("lig")
                    val showSoundToggle = qLower.startsWith("mut") || qLower.startsWith("sil") || qLower.startsWith("vib") || qLower.startsWith("rin") || qLower.startsWith("sou")
                    if (showFlashToggle || showSoundToggle) {
                        item(key = "quick_toggles") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                DrawerSectionHeader(stringResource(R.string.drawer_quick_toggle))
                                if (showFlashToggle) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White.copy(alpha = if (isFlashlightOn) 0.22f else 0.10f))
                                            .clickable(onClick = onToggleFlashlight)
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Icon(
                                                imageVector = if (isFlashlightOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                                                contentDescription = null,
                                                tint = if (isFlashlightOn) Color(0xFFFDE047) else Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(stringResource(R.string.drawer_flashlight), color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                                        }
                                        Text(
                                            text = if (isFlashlightOn) "ON" else "OFF",
                                            color = if (isFlashlightOn) Color(0xFFFDE047) else Color.White.copy(alpha = 0.6f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                if (showSoundToggle) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White.copy(alpha = 0.10f))
                                            .clickable(onClick = onCycleRingerMode)
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(stringResource(R.string.drawer_sound_mode), color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Medium)
                                        }
                                        Text(
                                            text = ringerModeLabel,
                                            color = Color(0xFF7DD3FC),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                    }

                    // 0c. Quick Contacts (#4: Direct Call + WhatsApp)
                    if (matchingContacts.isNotEmpty()) {
                        item(key = "hdr_contacts") {
                            DrawerSectionHeader(stringResource(R.string.drawer_contacts))
                        }
                        items(matchingContacts, key = { "c_${it.id}" }) { contact ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(settings.palette.accentArgb).copy(alpha = 0.28f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = contact.name.firstOrNull()?.uppercase() ?: "?",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = contact.name,
                                        color = Color.White,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = contact.phoneNumber,
                                        color = Color.White.copy(alpha = 0.58f),
                                        fontSize = 11.5.sp,
                                        maxLines = 1
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF22C55E).copy(alpha = 0.22f))
                                            .clickable { onWhatsAppContact(contact.phoneNumber) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Chat,
                                            contentDescription = "WhatsApp",
                                            tint = Color(0xFF86EFAC),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .clickable { onDialContact(contact.phoneNumber) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Call,
                                            contentDescription = stringResource(R.string.drawer_call),
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                        item(key = "sp_contacts") { Spacer(Modifier.height(6.dp)) }
                    }

                    if (filteredApps.isNotEmpty()) {
                        if (settings.drawerOnlineSearch) {
                            item(key = "privacy_note") {
                                Row(
                                    modifier = Modifier.padding(start = 6.dp, top = 2.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.50f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.drawer_privacy_note),
                                        color = Color.White.copy(alpha = 0.50f),
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }
                        item(key = "hdr_matches") {
                            DrawerSectionHeader(stringResource(R.string.drawer_apps))
                        }
                        items(filteredApps, key = { "m_${it.componentKey}" }) { app ->
                            DrawerAppRow(
                                highlighted = app == filteredApps.first(),
                                app = app,
                                isFavorite = app.componentKey in favoriteKeys,
                                iconPackKey = settings.iconPackPackage,
                                iconFilter = settings.iconFilterStyle,
                                iconShape = settings.iconShape,
                                cachedIconProvider = cachedIconProvider,
                                loadIcon = loadIcon,
                                onLaunch = { onLaunchApp(app) },
                                hapticsEnabled = settings.hapticFeedbackEnabled,
                                onLongPress = { y -> onAppLongPress(app, y) }
                            )
                        }
                    }

                    item(key = "hdr_web") {
                        DrawerSectionHeader(stringResource(R.string.drawer_search_header))
                    }
                    item(key = "act_playstore") {
                        DrawerActionRow(
                            icon = Icons.Rounded.Shop,
                            title = "Play Store",
                            subtitle = stringResource(R.string.drawer_search_for, trimmed),
                            onClick = { onPlayStoreSearch(trimmed) }
                        )
                    }
                    item(key = "act_google") {
                        DrawerActionRow(
                            icon = Icons.Rounded.Public,
                            title = "Google",
                            subtitle = stringResource(R.string.drawer_search_for, trimmed),
                            onClick = { onGoogleSearch(trimmed) }
                        )
                    }

                    if (googleSuggestions.isNotEmpty()) {
                        item(key = "hdr_suggest") {
                            DrawerSectionHeader(stringResource(R.string.drawer_google_suggested))
                        }
                        items(googleSuggestions, key = { "sug_$it" }) { suggestion ->
                            DrawerActionRow(
                                icon = Icons.Rounded.NorthWest,
                                title = suggestion,
                                subtitle = null,
                                onClick = { onGoogleSearch(suggestion) }
                            )
                        }
                    }
                } else {
                    if (settings.drawerShowRecents && recentApps.isNotEmpty()) {
                        item(key = "hdr_recent") {
                            DrawerSectionHeader(stringResource(R.string.drawer_recent))
                        }
                        items(recentApps, key = { "rec_${it.componentKey}" }) { app ->
                            DrawerAppRow(
                                app = app,
                                isFavorite = app.componentKey in favoriteKeys,
                                iconPackKey = settings.iconPackPackage,
                                iconFilter = settings.iconFilterStyle,
                                iconShape = settings.iconShape,
                                cachedIconProvider = cachedIconProvider,
                                loadIcon = loadIcon,
                                onLaunch = { onLaunchApp(app) },
                                hapticsEnabled = settings.hapticFeedbackEnabled,
                                onLongPress = { y -> onAppLongPress(app, y) }
                            )
                        }
                        item(key = "sp_recent") {
                            Spacer(Modifier.height(10.dp))
                        }
                    }

                    item(key = "hdr_all") {
                        DrawerSectionHeader(stringResource(R.string.drawer_all_apps))
                    }
                    items(allApps, key = { "all_${it.componentKey}" }) { app ->
                        DrawerAppRow(
                            app = app,
                            isFavorite = app.componentKey in favoriteKeys,
                            iconPackKey = settings.iconPackPackage,
                            iconFilter = settings.iconFilterStyle,
                            iconShape = settings.iconShape,
                            cachedIconProvider = cachedIconProvider,
                            loadIcon = loadIcon,
                            onLaunch = { onLaunchApp(app) },
                            hapticsEnabled = settings.hapticFeedbackEnabled,
                                onLongPress = { y -> onAppLongPress(app, y) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InstantAnswerGlassCard(
    answer: InstantAnswer,
    accentColor: Color,
    onOpenUrl: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val shape = RoundedCornerShape(20.dp)
    var copied by remember(answer) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White.copy(alpha = 0.12f))
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.48f),
                        Color.White.copy(alpha = 0.10f),
                        Color.White.copy(alpha = 0.24f)
                    )
                ),
                shape = shape
            )
            .clickable {
                when {
                    answer.copyText != null -> {
                        clipboard.setText(AnnotatedString(answer.copyText))
                        copied = true
                    }
                    answer.openUrl != null -> onOpenUrl(answer.openUrl)
                }
            }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(answer.badgeRes).uppercase(),
                    color = accentColor,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = answer.title,
                    color = Color.White,
                    fontSize = if (answer.detail == null) 22.sp else 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (answer.subtitle.isNotBlank()) {
                    Text(
                        text = answer.subtitle,
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!answer.detail.isNullOrBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = answer.detail,
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.5.sp,
                        lineHeight = 16.5.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (answer.imageBitmap != null) {
                Spacer(Modifier.width(12.dp))
                Image(
                    bitmap = answer.imageBitmap,
                    contentDescription = answer.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                )
            } else if (answer.copyText != null) {
                Spacer(Modifier.width(10.dp))
                if (copied) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.24f))
                            .border(1.dp, accentColor.copy(alpha = 0.50f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_copied),
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.drawer_copy_result),
                            tint = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        color = Color.White.copy(alpha = 0.52f),
        fontSize = 11.sp,
        letterSpacing = 1.6.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 6.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppRow(
    app: AppInfo,
    isFavorite: Boolean,
    iconPackKey: String?,
    iconFilter: com.glasslauncher.data.model.IconFilterStyle,
    iconShape: com.glasslauncher.data.model.IconShapeStyle,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onLaunch: () -> Unit,
    hapticsEnabled: Boolean,
    onLongPress: (Float) -> Unit,
    highlighted: Boolean = false
) {
    val view = LocalView.current
    var rowCenterY by remember { mutableFloatStateOf(0f) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "drawerRowScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                val pos = coords.positionInRoot()
                rowCenterY = pos.y + coords.size.height / 2f
            }
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (highlighted) Modifier.background(Color.White.copy(alpha = 0.10f)) else Modifier
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onLaunch,
                onLongClick = {
                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    onLongPress(rowCenterY)
                }
            )
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SquircleAppIcon(
            app = app,
            iconPackKey = iconPackKey,
            loadIcon = loadIcon,
            size = 36.dp,
            iconFilter = iconFilter,
            iconShape = iconShape,
            cachedIconProvider = cachedIconProvider
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = app.label,
            color = Color.White.copy(alpha = 0.95f),
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (isFavorite) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = stringResource(R.string.drawer_favorite),
                tint = Color.White.copy(alpha = 0.50f),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun DrawerActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "drawerActionScale"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                color = Color.White.copy(alpha = 0.95f),
                fontSize = 14.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = Color.White.copy(alpha = 0.58f),
                    fontSize = 11.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Ranks drawer search results so what you are typing toward comes first:
 * 1. label starts with the query ("re" -> Reddit)
 * 2. a word inside the label starts with it ("mu" -> YT Music)
 * 3. the query appears anywhere in the label
 * 4. the letters appear in order, for small typos ("wtsap" -> WhatsApp)
 * Ties keep alphabetical order.
 */
internal fun rankAppMatches(
    apps: List<AppInfo>,
    query: String,
    hiddenApps: List<AppInfo> = emptyList()
): List<AppInfo> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    val visibleMatches = apps.mapNotNull { app ->
        val label = app.label.lowercase()
        val tier = when {
            label.startsWith(q) -> 0
            label.split(' ', '-', '_', '.').any { it.startsWith(q) } -> 1
            label.contains(q) -> 2
            q.length >= 3 && isSubsequence(q, label) -> 3
            else -> return@mapNotNull null
        }
        tier to app
    }.sortedWith(compareBy({ it.first }, { it.second.label.lowercase() })).map { it.second }

    if (hiddenApps.isEmpty()) return visibleMatches
    val seen = visibleMatches.mapTo(HashSet()) { it.componentKey }
    val exactHidden = hiddenApps.filter { hidden ->
        hidden.componentKey !in seen && hidden.label.trim().lowercase() == q
    }.sortedBy { it.label.lowercase() }

    return if (exactHidden.isEmpty()) visibleMatches else exactHidden + visibleMatches
}

private fun isSubsequence(needle: String, haystack: String): Boolean {
    var i = 0
    for (c in haystack) {
        if (i < needle.length && c == needle[i]) i++
    }
    return i == needle.length
}
