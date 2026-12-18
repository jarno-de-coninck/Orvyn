package com.glasslauncher.ui.home

import com.glasslauncher.R
import com.glasslauncher.ui.settings.PondTouch
import com.glasslauncher.ui.settings.LivingCanvas
import com.glasslauncher.ui.settings.PresetArtwork
import com.glasslauncher.ui.settings.SpacePanel
import com.glasslauncher.ui.settings.livingArt
import com.glasslauncher.ui.settings.rememberBatterySaver
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.res.stringResource
import android.Manifest
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.view.HapticFeedbackConstants
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.zIndex
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.glasslauncher.BuildConfig
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.CalendarEventInfo
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.WidgetType
import com.glasslauncher.data.repository.InlineNotificationInfo
import com.glasslauncher.data.repository.LiveWeatherInfo
import com.glasslauncher.system.AppWidgetHostManager
import com.glasslauncher.system.AvailableWidgetInfo
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.system.ParallaxSensorController
import com.glasslauncher.ui.drawer.AppDrawerOverlay
import com.glasslauncher.ui.glass.LiquidGlassSurface
import com.glasslauncher.ui.settings.LauncherSettingsSheet
import com.glasslauncher.ui.settings.LookPresetsPreviewOverlay
import com.glasslauncher.ui.theme.GlassLauncherTheme
import com.glasslauncher.ui.theme.toFontFamily
import com.glasslauncher.ui.i18n.formatterFor
import com.glasslauncher.ui.wallpaper.ParallaxWallpaperLayer
import com.glasslauncher.ui.widgets.WidgetManagerSheet
import com.glasslauncher.ui.widgets.WidgetStackCard
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    parallaxController: ParallaxSensorController,
    appWidgetHostManager: AppWidgetHostManager
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val mediaState by viewModel.mediaState.collectAsStateWithLifecycle()
    val stackedWidgets by viewModel.stackedWidgets.collectAsStateWithLifecycle()
    val notifications by viewModel.notificationsByPackage.collectAsStateWithLifecycle()
    val drawerQuery by viewModel.drawerSearchQuery.collectAsStateWithLifecycle()
    val instantAnswer by viewModel.instantAnswer.collectAsStateWithLifecycle()
    val googleSuggestions by viewModel.googleSuggestions.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val matchingContacts by viewModel.matchingContacts.collectAsStateWithLifecycle()
    val isFlashlightOn by viewModel.isFlashlightOn.collectAsStateWithLifecycle()
    val ringerModeLabel by viewModel.ringerModeLabel.collectAsStateWithLifecycle()
    val updateInfo by viewModel.updateInfo.collectAsStateWithLifecycle()
    val isCheckingUpdates by viewModel.isCheckingUpdates.collectAsStateWithLifecycle()
    val updateDownloadProgress by viewModel.updateDownloadProgress.collectAsStateWithLifecycle()
    val savedThemes by viewModel.savedThemes.collectAsStateWithLifecycle()
    val depthForegroundBitmap by viewModel.depthForeground.collectAsStateWithLifecycle()
    val depthForegroundImage = remember(depthForegroundBitmap) { depthForegroundBitmap?.asImageBitmap() }
    var dismissedUpdateVersion by remember { mutableStateOf<String?>(null) }
    var dismissedDefaultLauncherBanner by remember { mutableStateOf(false) }
    val permissions by viewModel.permissions.collectAsStateWithLifecycle()
    val mostUsedApps by viewModel.mostUsedApps.collectAsStateWithLifecycle()

    val hazeState = remember { HazeState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val density = LocalDensity.current
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var activeScrubLetter by remember { mutableStateOf<Char?>(null) }
    var isSettingsOpen by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    var isLookPreviewOpen by remember { mutableStateOf(false) }
    var lookPreviewStart by remember { mutableStateOf<Int?>(null) }
    var studioTab by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<com.glasslauncher.ui.settings.StudioTab?>(null) }
    var expandedStudio by remember(studioTab) { mutableStateOf(false) }
    var chooseTarget by remember { mutableStateOf<((Boolean, Boolean) -> Unit)?>(null) }
    val applySaved: (com.glasslauncher.data.repository.SavedTheme) -> Unit = { theme ->
        if (theme.wallpaperPath == null || theme.wallpaperPath == "__STOCK__") {
            viewModel.applySavedTheme(theme, false, false)
        } else {
            chooseTarget = { home, lock -> viewModel.applySavedTheme(theme, home, lock) }
        }
    }
    chooseTarget?.let { apply ->
        ThemeTargetDialog(onDismiss = { chooseTarget = null }) { home, lock ->
            chooseTarget = null
            apply(home, lock)
        }
    }
    // Hold-and-drag reorder of home apps
    var reorderKey by remember { mutableStateOf<String?>(null) }
    var reorderOffsetY by remember { mutableFloatStateOf(0f) }
    var reorderPitchPx by remember { mutableFloatStateOf(1f) }
    var isLayoutEditMode by remember { mutableStateOf(false) }
    var isWidgetManagerOpen by remember { mutableStateOf(false) }
    var isCalendarPopupOpen by remember { mutableStateOf(false) }
    var isWeatherPopupOpen by remember { mutableStateOf(false) }
    var isWeatherLocationOpen by remember { mutableStateOf(false) }
    var forceShowOnboarding by remember { mutableStateOf(false) }
    var forceShowWhatsNew by remember { mutableStateOf(false) }
    var popupFolderParent by remember { mutableStateOf<AppInfo?>(null) }
    var actionSheetApp by remember { mutableStateOf<AppInfo?>(null) }
    var overlayAnchorY by remember { mutableFloatStateOf(0f) }
    val citySearch by viewModel.citySearch.collectAsStateWithLifecycle()
    val pendingWallpaper by viewModel.pendingWallpaper.collectAsStateWithLifecycle()
    val wallpaperHistory by viewModel.wallpaperHistory.collectAsStateWithLifecycle()
    val artwork by viewModel.activeArtwork.collectAsStateWithLifecycle()
    val currentSpace by viewModel.activeSpace.collectAsStateWithLifecycle()
    val batterySaver = rememberBatterySaver()
    val activeHomeWallpaperFile by viewModel.activeHomeWallpaperFile.collectAsStateWithLifecycle()
    var pendingBindWidget by remember { mutableStateOf<Pair<Int, AvailableWidgetInfo>?>(null) }

    // Continuous 0f (closed) .. 1f (open) drawer progress
    val drawerProgress = remember { Animatable(0f) }
    // Rubber-band bob when swiping down to pull the notification shade
    val swipeDownBobPx = remember { Animatable(0f) }

    val isHomeInteractive by remember { derivedStateOf { drawerProgress.value < 0.05f } }
    val isDrawerFullyOpen by remember { derivedStateOf { drawerProgress.value > 0.985f } }

    val drawerAnimSpec = remember {
        tween<Float>(durationMillis = 280, easing = FastOutSlowInEasing)
    }

    fun animateDrawerTo(target: Float) {
        scope.launch {
            if (target == 0f) {
                focusManager.clearFocus(force = true)
                keyboardController?.hide()
                viewModel.onSearchQueryChanged("")
            }
            drawerProgress.animateTo(target, animationSpec = drawerAnimSpec)
        }
    }

    // Guarantee the keyboard can never stay open while on the Home Screen
    LaunchedEffect(isHomeInteractive) {
        if (isHomeInteractive) {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.replayOnboardingEvents.collect {
            isSettingsOpen = false
            isLookPreviewOpen = false
            isLayoutEditMode = false
            forceShowOnboarding = true
        }
    }

    // Swiping up on Android Home gesture pill while in drawer, scrubber, or overlays returns cleanly to Favorites
    LaunchedEffect(Unit) {
        viewModel.homeGestureEvents.collect {
            chooseTarget = null
            studioTab = null
            isSettingsOpen = false
            isLookPreviewOpen = false
            isLayoutEditMode = false
            isWidgetManagerOpen = false
            isCalendarPopupOpen = false
            isWeatherPopupOpen = false
            isWeatherLocationOpen = false
            popupFolderParent = null
            actionSheetApp = null
            activeScrubLetter = null
            if (drawerProgress.value > 0.01f) {
                animateDrawerTo(0f)
            }
        }
    }

    val defaultLauncherPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshPermissions()
    }

    val widgetBindLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val pending = pendingBindWidget
        pendingBindWidget = null
        if (pending != null) {
            val (widgetId, info) = pending
            if (result.resultCode == Activity.RESULT_OK) {
                viewModel.addAppWidget(widgetId, info.provider, info.label)
            } else {
                appWidgetHostManager.deleteWidgetId(widgetId)
            }
        }
    }

    // Consume system Back on Home so Android NEVER finishes/reloads the launcher activity
    BackHandler(
        enabled = !isSettingsOpen && !isLookPreviewOpen && !isWidgetManagerOpen &&
            !isCalendarPopupOpen && !isWeatherPopupOpen &&
            popupFolderParent == null && actionSheetApp == null
    ) {
        when {
            isLayoutEditMode -> isLayoutEditMode = false
            drawerProgress.value > 0.05f -> animateDrawerTo(0f)
            activeScrubLetter != null -> activeScrubLetter = null
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.onWallpaperPicked(uri)
    }

    // Settings asks "Home, Lock or Both" first, then this picker runs with that choice
    // Target screens for the next photo picked from the gallery (saveable so photo picker return never resets Lock)
    var wallpaperTargetHome by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
    var wallpaperTargetLock by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(false) }
    val wallpaperTargetPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onWallpaperPhotoChosen(uri, wallpaperTargetHome, wallpaperTargetLock)
        }
    }

    // Tapping an app's or folder's icon picks a picture for it
    var iconPickTarget by remember { mutableStateOf<AppInfo?>(null) }
    val iconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val target = iconPickTarget
        if (uri != null && target != null) viewModel.setCustomIcon(target, uri)
        iconPickTarget = null
    }

    val calendarPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.refreshContextSignals()
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> viewModel.onLocationPermissionResult() }

    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> viewModel.refreshPermissions() }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }

    val importThemeLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importTheme(uri)
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            val msToNextMinute = (60 - now.second) * 1000L
            delay(msToNextMinute.coerceAtLeast(1000L))
        }
    }

    val persisted = uiState.settings
    var livePalette by remember(studioTab, persisted.palette, persisted.autoWallpaperColors) {
        mutableStateOf<com.glasslauncher.data.model.GlassPalette?>(null)
    }
    val settings = livePalette?.let { persisted.copy(palette = it, autoWallpaperColors = false) } ?: persisted
    // Accent-based icon styles (Tinted Glass, Duotone, Outline) follow the current accent
    androidx.compose.runtime.SideEffect {
        IconAccent.color = Color(settings.palette.accentArgb)
        IconAccent.bgAlpha = settings.iconBgAlpha
        IconAccent.glyphScale = settings.iconGlyphScale
        IconAccent.colorMode = settings.iconColorMode
    }
    val tiltXProvider = { parallaxController.tiltX }
    val tiltYProvider = { parallaxController.tiltY }

    // Drive native Android System Wallpaper parallax via WallpaperManager.setWallpaperOffsets
    // (requires zero permissions and works directly on the user's current Android wallpaper)
    LaunchedEffect(settings.wallpaperFilePath, settings.parallaxEnabled, settings.parallaxIntensity) {
        if (!settings.wallpaperFilePath.isNullOrBlank() || !settings.parallaxEnabled) return@LaunchedEffect
        val wm = android.app.WallpaperManager.getInstance(context)
        val strength = (0.14f * settings.parallaxIntensity).coerceIn(0.05f, 0.25f)
        while (true) {
            val token = view.windowToken
            if (token != null) {
                runCatching {
                    val xOff = (0.5f - parallaxController.tiltX * strength).coerceIn(0f, 1f)
                    val yOff = (0.5f - parallaxController.tiltY * strength).coerceIn(0f, 1f)
                    wm.setWallpaperOffsets(token, xOff, yOff)
                }
            }
            delay(16L)
        }
    }

    // Toggle immersive status bar visibility cleanly
    LaunchedEffect(settings.showStatusBar) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val controller = androidx.core.view.WindowInsetsControllerCompat(window, window.decorView)
        if (settings.showStatusBar) {
            controller.show(androidx.core.view.WindowInsetsCompat.Type.statusBars())
        } else {
            controller.systemBarsBehavior =
                androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(androidx.core.view.WindowInsetsCompat.Type.statusBars())
        }
    }

    // Blur the live Android system wallpaper behind the window whenever any pop-up, sheet, or drawer is open
    val anyOverlayOpen = isSettingsOpen || studioTab != null || isLookPreviewOpen || isCalendarPopupOpen || isWidgetManagerOpen ||
        isWeatherPopupOpen || isWeatherLocationOpen || popupFolderParent != null || actionSheetApp != null ||
        !settings.onboardingCompleted || forceShowOnboarding || forceShowWhatsNew || isDrawerFullyOpen
    LaunchedEffect(anyOverlayOpen, studioTab, settings.wallpaperFilePath, settings.glassBlurRadiusDp) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        runCatching {
            // Keep the live Android wallpaper razor-sharp (unblurred) while Live Studio is open!
            val useSystemBlur = anyOverlayOpen && studioTab == null && settings.wallpaperFilePath.isNullOrBlank()
            if (useSystemBlur) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                // Glass Blur slider (4 to 28 dp) drives how strongly the wallpaper behind pop-ups is blurred
                val blurPx = windowBlurRadiusPx(settings.glassBlurRadiusDp)
                window.attributes = window.attributes.apply { blurBehindRadius = blurPx }
                window.setBackgroundBlurRadius(blurPx)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                window.attributes = window.attributes.apply { blurBehindRadius = 0 }
                window.setBackgroundBlurRadius(0)
            }
        }
    }

    val homeContentBlurDp by animateFloatAsState(
        targetValue = if (anyOverlayOpen && !isDrawerFullyOpen && !expandedStudio) 16f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "homeOverlayBlur"
    )

    val motionArt = artwork?.takeIf { settings.livingEnabled && !batterySaver && it in livingArt }
    val playing = !anyOverlayOpen || expandedStudio
    var pondTouch by remember(motionArt) { mutableStateOf<PondTouch?>(null) }
    val spaceContent: @Composable () -> Unit = {
        SpacePanel(currentSpace, Color(settings.palette.accentArgb), viewModel::switchSpace)
    }
    val widgetGlass = Color(settings.palette.tintArgb).copy(alpha = settings.glassTintAlpha.coerceIn(0f, 0.6f))
    androidx.compose.runtime.CompositionLocalProvider(com.glasslauncher.ui.widgets.LocalWidgetGlass provides widgetGlass) {
    GlassLauncherTheme(font = settings.font) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenHeightPx = with(density) { maxHeight.toPx() }.coerceAtLeast(1f)
        val screenSizePx = IntSize(
            with(density) { maxWidth.toPx() }.roundToInt().coerceAtLeast(1),
            screenHeightPx.roundToInt().coerceAtLeast(1)
        )
        val dragRangePx = (screenHeightPx * 0.40f).coerceAtLeast(1f)
        val swipeThresholdPx = with(density) { 52.dp.toPx() }
        val maxBobPx = with(density) { 26.dp.toPx() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(motionArt, playing) {
                    if (motionArt == PresetArtwork.KOI_POND && playing) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            pondTouch = PondTouch(down.position, down.uptimeMillis)
                        }
                    }
                }
                .pointerInput(settings.doubleTapToLock, isHomeInteractive, isLayoutEditMode, anyOverlayOpen, settings.hapticFeedbackEnabled) {
                    detectTapGestures(
                        onLongPress = {
                            if (isHomeInteractive && !isLayoutEditMode && !anyOverlayOpen) {
                                if (settings.hapticFeedbackEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                isSettingsOpen = true
                            }
                        },
                        onDoubleTap = {
                            if (settings.doubleTapToLock && isHomeInteractive && !isLayoutEditMode && !anyOverlayOpen) {
                                if (viewModel.triggerLockScreen() && settings.hapticFeedbackEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                            }
                        }
                    )
                }
                // Optional: swipe left / right on empty Home space opens a chosen app
                .pointerInput(
                    anyOverlayOpen,
                    isLayoutEditMode,
                    isHomeInteractive,
                    swipeThresholdPx,
                    settings.hapticFeedbackEnabled,
                    settings.swipeLeftPackage,
                    settings.swipeRightPackage
                ) {
                    if (settings.swipeLeftPackage == null && settings.swipeRightPackage == null) return@pointerInput
                    var totalDx = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { totalDx = 0f },
                        onHorizontalDrag = { _, dx -> totalDx += dx },
                        onDragEnd = {
                            if (!anyOverlayOpen && !isLayoutEditMode && isHomeInteractive &&
                                kotlin.math.abs(totalDx) > swipeThresholdPx
                            ) {
                                val pkg = if (totalDx < 0f) settings.swipeLeftPackage else settings.swipeRightPackage
                                if (pkg != null) {
                                    if (settings.hapticFeedbackEnabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    viewModel.launchPackage(pkg)
                                }
                            }
                            totalDx = 0f
                        },
                        onDragCancel = { totalDx = 0f }
                    )
                }
                .pointerInput(anyOverlayOpen, isLayoutEditMode, swipeThresholdPx, settings.swipeDownAction) {
                    var cumulativeDy = 0f
                    var crossedUp = false
                    var triggeredDown = false
                    detectVerticalDragGestures(
                        onDragStart = {
                            cumulativeDy = 0f
                            crossedUp = false
                            triggeredDown = false
                        },
                        onVerticalDrag = { _, dragAmount ->
                            // Any sheet, pop-up, tutorial or What's New blocks home swipes underneath it
                            if (anyOverlayOpen || isLayoutEditMode || drawerProgress.value > 0.05f) {
                                return@detectVerticalDragGestures
                            }
                            cumulativeDy += dragAmount
                            // Swipe up threshold haptic
                            if (-cumulativeDy >= swipeThresholdPx && !crossedUp) {
                                crossedUp = true
                                if (settings.hapticFeedbackEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.GESTURE_THRESHOLD_ACTIVATE)
                                }
                            } else if (-cumulativeDy < swipeThresholdPx * 0.8f && crossedUp) {
                                crossedUp = false
                            }
                            // Rubber-band downward bob while dragging down
                            if (cumulativeDy > 0f && !triggeredDown && settings.swipeDownAction != com.glasslauncher.data.model.SwipeDownAction.NONE) {
                                val damped = (cumulativeDy * 0.30f).coerceAtMost(maxBobPx)
                                scope.launch { swipeDownBobPx.snapTo(damped) }
                            } else if (cumulativeDy <= 0f && swipeDownBobPx.value > 0f) {
                                scope.launch { swipeDownBobPx.snapTo(0f) }
                            }
                            // Customizable swipe-down action
                            if (cumulativeDy >= swipeThresholdPx * 1.15f && !triggeredDown && settings.swipeDownAction != com.glasslauncher.data.model.SwipeDownAction.NONE) {
                                triggeredDown = true
                                if (settings.hapticFeedbackEnabled) {
                                    view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                }
                                when (settings.swipeDownAction) {
                                    com.glasslauncher.data.model.SwipeDownAction.NOTIFICATIONS -> viewModel.expandNotificationShade()
                                    com.glasslauncher.data.model.SwipeDownAction.SEARCH -> animateDrawerTo(1f)
                                    com.glasslauncher.data.model.SwipeDownAction.LOCK_SCREEN -> { viewModel.triggerLockScreen() }
                                    com.glasslauncher.data.model.SwipeDownAction.NONE -> Unit
                                }
                                scope.launch {
                                    swipeDownBobPx.animateTo(
                                        0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            }
                        },
                        onDragEnd = {
                            if (-cumulativeDy >= swipeThresholdPx && drawerProgress.value < 0.05f && !triggeredDown) {
                                animateDrawerTo(1f)
                            }
                            if (swipeDownBobPx.value > 0f) {
                                scope.launch {
                                    swipeDownBobPx.animateTo(
                                        0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            }
                            cumulativeDy = 0f
                            crossedUp = false
                            triggeredDown = false
                        },
                        onDragCancel = {
                            if (swipeDownBobPx.value > 0f) {
                                scope.launch {
                                    swipeDownBobPx.animateTo(
                                        0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        )
                                    )
                                }
                            }
                            cumulativeDy = 0f
                            crossedUp = false
                            triggeredDown = false
                        }
                    )
                }
        ) {
            if (motionArt != null) {
                LivingCanvas(motionArt, settings.motionSpeed, settings.motionDetail, playing, pondTouch)
            }
            // 1. In-App Parallax Wallpaper Layer (Haze source + zero-cost pre-blurred drawer backdrop)
            ParallaxWallpaperLayer(
                wallpaperPath = settings.wallpaperFilePath,
                dimAlpha = settings.wallpaperDimAlpha,
                extraDimActive = activeScrubLetter != null,
                drawerBlurProgressProvider = { drawerProgress.value },
                parallaxEnabled = settings.parallaxEnabled,
                parallaxIntensity = settings.parallaxIntensity,
                tiltXProvider = tiltXProvider,
                tiltYProvider = tiltYProvider,
                hazeState = hazeState
            )

            // 2. Main Home Content — rock-solid steady icons/clock + Concept A Figma Live Canvas Spacing Editor
            var liveClockTopDp by remember(settings.clockTopPaddingDp) { mutableFloatStateOf(settings.clockTopPaddingDp.toFloat()) }
            var liveWidgetGapDp by remember(settings.widgetGapDp) { mutableFloatStateOf(settings.widgetGapDp.toFloat()) }
            var liveAppsGapDp by remember(settings.homeTopSpacerDp) { mutableFloatStateOf((18 + settings.homeTopSpacerDp).toFloat()) }
            var draggingSection by remember { mutableStateOf<String?>(null) }

            val editScale by animateFloatAsState(
                targetValue = if (isLayoutEditMode) 0.93f else 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
                label = "layoutEditScale"
            )
            // Silky GPU-accelerated spring settle when returning to Home from another app (Android 13/14/15/16+)
            val homeReturnScale = remember { Animatable(1f) }
            var leftHome by remember { mutableStateOf(false) }
            LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
                leftHome = true
            }
            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                if (leftHome) {
                    leftHome = false
                    scope.launch {
                        homeReturnScale.snapTo(0.955f)
                        homeReturnScale.animateTo(
                            1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
            }
            val editAccent = Color(settings.palette.accentArgb)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (homeContentBlurDp > 0.5f) Modifier.blur(homeContentBlurDp.dp) else Modifier)
                    .graphicsLayer {
                        val p = drawerProgress.value
                        val combinedScale = editScale * homeReturnScale.value
                        alpha = if (studioTab != null && !expandedStudio) 0f else lerp(1f, 0f, (p * 1.4f).coerceIn(0f, 1f))
                        scaleX = combinedScale
                        scaleY = combinedScale
                        translationY = -p * 28f + swipeDownBobPx.value
                    }
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .then(
                        if (isLayoutEditMode) {
                            Modifier
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(Color.Black.copy(alpha = 0.22f))
                                .border(1.5.dp, editAccent.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                                .padding(start = 16.dp, end = 22.dp, bottom = 74.dp)
                        } else {
                            Modifier.padding(start = 24.dp, end = 34.dp, bottom = 18.dp)
                        }
                    )
            ) {
                settings.topWidget?.let { type ->
                    Box(Modifier.fillMaxWidth().height(78.dp)) {
                        com.glasslauncher.ui.widgets.BuiltInCard(type, settings, uiState.nextEvent,
                            { isCalendarPopupOpen = true }, { isWidgetManagerOpen = true }, viewModel::setQuickNote)
                    }
                }
                // Top Edge <-> Clock gap (exact 1:1 live ruler in Edit Layout mode)
                if (isLayoutEditMode) {
                    LayoutRulerGap(
                        heightDp = liveClockTopDp,
                        label = stringResource(R.string.dp_value, liveClockTopDp.toInt()),
                        accent = editAccent,
                        highlighted = draggingSection == "clock",
                        onDragDeltaDp = { d ->
                            draggingSection = "clock"
                            liveClockTopDp = (liveClockTopDp + d).coerceIn(0f, 140f)
                        },
                        onDragEnd = {
                            draggingSection = null
                            viewModel.setClockTopPaddingDp(liveClockTopDp.toInt())
                        }
                    )
                } else {
                    Spacer(Modifier.height(liveClockTopDp.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isLayoutEditMode) {
                                Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (draggingSection == "clock") editAccent.copy(alpha = 0.18f)
                                        else Color.White.copy(alpha = 0.05f)
                                    )
                                    .border(
                                        1.2.dp,
                                        if (draggingSection == "clock") editAccent else editAccent.copy(alpha = 0.45f),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            } else Modifier
                        )
                ) {
                    ClockAndCalendarHeader(
                        now = now,
                        nextAlarmLabel = if (settings.showNextAlarm) uiState.nextAlarmLabel else null,
                        nextEvent = uiState.nextEvent,
                        weather = weatherState,
                        hasCalendarPermission = uiState.hasCalendarPermission,
                        calendarPillEnabled = settings.calendarPillEnabled,
                        settings = settings,
                        depthForeground = if (settings.depthClockEnabled) depthForegroundImage else null,
                        screenSize = screenSizePx,
                        onClockClick = { if (!isLayoutEditMode) viewModel.launchClockApp() },
                        onWeatherClick = { if (!isLayoutEditMode) isWeatherPopupOpen = true },
                        onCalendarClick = {
                            if (!isLayoutEditMode) {
                                if (uiState.hasCalendarPermission) {
                                    isCalendarPopupOpen = true
                                } else {
                                    calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                                }
                            }
                        }
                    )
                    if (isLayoutEditMode) {
                        EditDragCaptureOverlay(
                            badgeText = stringResource(R.string.edit_drag_clock),
                            accent = editAccent,
                            active = draggingSection == "clock",
                            onDragStart = { draggingSection = "clock" },
                            onDragDeltaDp = { d -> liveClockTopDp = (liveClockTopDp + d).coerceIn(6f, 140f) },
                            onDragEnd = {
                                draggingSection = null
                                viewModel.setClockTopPaddingDp(liveClockTopDp.toInt())
                            }
                        )
                    }
                }

                val hasNonMediaWidget = stackedWidgets.any { it.type != WidgetType.BUILT_IN_MEDIA }
                val shouldShowWidgetStack = !settings.hideMediaWhenIdle || mediaState.title.isNotBlank() || hasNonMediaWidget

                AnimatedVisibility(
                    visible = shouldShowWidgetStack || isLayoutEditMode,
                    enter = fadeIn(tween(220)) + expandVertically(tween(240)),
                    exit = fadeOut(tween(180)) + shrinkVertically(tween(200))
                ) {
                    Column {
                        if (isLayoutEditMode) {
                            LayoutRulerGap(
                                heightDp = liveWidgetGapDp,
                                label = stringResource(R.string.dp_value, liveWidgetGapDp.toInt()),
                                accent = editAccent,
                                highlighted = draggingSection == "widget",
                                onDragDeltaDp = { d ->
                                    draggingSection = "widget"
                                    liveWidgetGapDp = (liveWidgetGapDp + d).coerceIn(0f, 96f)
                                },
                                onDragEnd = {
                                    draggingSection = null
                                    viewModel.setWidgetGapDp(liveWidgetGapDp.toInt())
                                }
                            )
                        } else {
                            Spacer(Modifier.height(liveWidgetGapDp.dp))
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isLayoutEditMode) {
                                        Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                if (draggingSection == "widget") editAccent.copy(alpha = 0.18f)
                                                else Color.White.copy(alpha = 0.05f)
                                            )
                                            .border(
                                                1.2.dp,
                                                if (draggingSection == "widget") editAccent else editAccent.copy(alpha = 0.45f),
                                                RoundedCornerShape(16.dp)
                                            )
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    } else Modifier
                                )
                        ) {
                            WidgetStackCard(
                                hazeState = hazeState,
                                settings = settings,
                                stackedWidgets = stackedWidgets,
                                appWidgetHostManager = appWidgetHostManager,
                                mediaState = mediaState,
                                nextEvent = uiState.nextEvent,
                                tiltXProvider = tiltXProvider,
                                tiltYProvider = tiltYProvider,
                                onMediaPlayPause = viewModel::toggleMediaPlayPause,
                                onMediaNext = viewModel::mediaSkipNext,
                                onMediaPrev = viewModel::mediaSkipPrevious,
                                onMediaSeek = viewModel::mediaSeekTo,
                                onOpenWidgetManager = { if (!isLayoutEditMode) isWidgetManagerOpen = true },
                                onOpenMusic = viewModel::openMusicApp,
                                onEnableMediaAccess = viewModel::openNotificationAccessSettings,
                                onOpenCalendar = { if (!isLayoutEditMode) isCalendarPopupOpen = true },
                                onSaveQuickNote = viewModel::setQuickNote
                            )
                            if (isLayoutEditMode) {
                                EditDragCaptureOverlay(
                                    badgeText = stringResource(R.string.edit_drag_widget),
                                    accent = editAccent,
                                    active = draggingSection == "widget",
                                    onDragStart = { draggingSection = "widget" },
                                    onDragDeltaDp = { d -> liveWidgetGapDp = (liveWidgetGapDp + d).coerceIn(0f, 96f) },
                                    onDragEnd = {
                                        draggingSection = null
                                        viewModel.setWidgetGapDp(liveWidgetGapDp.toInt())
                                    }
                                )
                            }
                        }
                    }
                }

                // Widget <-> Apps gap (exact 1:1 live ruler in Edit Layout mode)
                if (isLayoutEditMode) {
                    LayoutRulerGap(
                        heightDp = liveAppsGapDp,
                        label = stringResource(R.string.dp_value, liveAppsGapDp.toInt()),
                        accent = editAccent,
                        highlighted = draggingSection == "apps",
                        onDragDeltaDp = { d ->
                            draggingSection = "apps"
                            liveAppsGapDp = (liveAppsGapDp + d).coerceIn(0f, 158f)
                        },
                        onDragEnd = {
                            draggingSection = null
                            viewModel.setHomeTopSpacerDp((liveAppsGapDp - 18f).toInt().coerceIn(-18, 140))
                        }
                    )
                } else {
                    Spacer(Modifier.height(liveAppsGapDp.coerceAtLeast(0f).dp))
                }

                val homeBaseApps = if (settings.useMostUsedApps && mostUsedApps.isNotEmpty()) {
                    mostUsedApps
                } else {
                    uiState.favorites
                }
                val displayedApps = remember(activeScrubLetter, homeBaseApps, uiState.allApps) {
                    when (val letter = activeScrubLetter) {
                        null, '★' -> homeBaseApps
                        else -> {
                            val exact = uiState.allApps.filter { it.sortKey == letter }
                            if (exact.isNotEmpty()) exact.take(8)
                            else uiState.allApps.filter { it.sortKey >= letter }.take(8)
                        }
                    }
                }

                if (activeScrubLetter != null && activeScrubLetter != '★') {
                    Row(
                        modifier = Modifier
                            .padding(start = 6.dp, bottom = 6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable { activeScrubLetter = null }
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.scrub_back_favorites, activeScrubLetter.toString()),
                            color = Color.White.copy(alpha = 0.90f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isLayoutEditMode) {
                                Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (draggingSection == "apps") editAccent.copy(alpha = 0.18f)
                                        else Color.White.copy(alpha = 0.05f)
                                    )
                                    .border(
                                        1.2.dp,
                                        if (draggingSection == "apps") editAccent else editAccent.copy(alpha = 0.45f),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                            } else Modifier
                        )
                ) {
                when (settings.homeLayoutStyle) {
                    com.glasslauncher.data.model.HomeLayoutStyle.TWO_COLUMN -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy((settings.appListSpacingDp + 4).dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            displayedApps.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { app ->
                                        val hasFolder = uiState.folderAppsByParent[app.componentKey]?.isNotEmpty() == true
                                        val inlineNotif = if (settings.showNotificationPreviews) notifications[app.packageName] else null
                                        HomeTwoColumnTile(
                                            app = app,
                                            hasFolderItems = hasFolder,
                                            hasNotification = inlineNotif != null,
                                            iconPackKey = settings.iconPackPackage,
                                            iconFilter = settings.iconFilterStyle,
                                            iconShape = settings.iconShape,
                                            iconSizeDp = (settings.iconSizeDp - 2).coerceIn(28, 44),
                                            labelSizeSp = (settings.appLabelSizeSp - 1).coerceIn(12, 18),
                                            labelBold = settings.appLabelBold,
                                            labelUppercase = settings.appLabelUppercase,
                                            accentColor = Color(settings.palette.accentArgb),
                                            hapticsEnabled = settings.hapticFeedbackEnabled,
                                            cachedIconProvider = viewModel::getCachedIcon,
                                            loadIcon = viewModel::loadIcon,
                                            onLaunch = { anchorY ->
                                                activeScrubLetter = null
                                                if (app.componentKey.startsWith("folder:")) {
                                                    overlayAnchorY = anchorY
                                                    popupFolderParent = app
                                                } else {
                                                    viewModel.launchApp(app)
                                                }
                                            },
                                            onLongPress = { anchorY ->
                                                overlayAnchorY = anchorY
                                                actionSheetApp = app
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    com.glasslauncher.data.model.HomeLayoutStyle.ICON_DOCK -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy((settings.appListSpacingDp + 10).dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            displayedApps.chunked(4).forEach { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    rowApps.forEach { app ->
                                        val inlineNotif = if (settings.showNotificationPreviews) notifications[app.packageName] else null
                                        HomeIconDockCell(
                                            app = app,
                                            hasNotification = inlineNotif != null,
                                            iconPackKey = settings.iconPackPackage,
                                            iconFilter = settings.iconFilterStyle,
                                            iconShape = settings.iconShape,
                                            iconSizeDp = (settings.iconSizeDp + 8).coerceIn(40, 58),
                                            accentColor = Color(settings.palette.accentArgb),
                                            hapticsEnabled = settings.hapticFeedbackEnabled,
                                            cachedIconProvider = viewModel::getCachedIcon,
                                            loadIcon = viewModel::loadIcon,
                                            onLaunch = { anchorY ->
                                                activeScrubLetter = null
                                                if (app.componentKey.startsWith("folder:")) {
                                                    overlayAnchorY = anchorY
                                                    popupFolderParent = app
                                                } else {
                                                    viewModel.launchApp(app)
                                                }
                                            },
                                            onLongPress = { anchorY ->
                                                overlayAnchorY = anchorY
                                                actionSheetApp = app
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    com.glasslauncher.data.model.HomeLayoutStyle.TEXT_ONLY -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy((settings.appListSpacingDp + 4).dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            displayedApps.forEach { app ->
                                val hasFolder = uiState.folderAppsByParent[app.componentKey]?.isNotEmpty() == true
                                val inlineNotif = if (settings.showNotificationPreviews) notifications[app.packageName] else null
                                HomeTextOnlyRow(
                                    app = app,
                                    hasFolderItems = hasFolder,
                                    inlineNotification = inlineNotif,
                                    labelSizeSp = (settings.appLabelSizeSp + 4).coerceIn(16, 26),
                                    labelBold = settings.appLabelBold,
                                    labelUppercase = settings.appLabelUppercase,
                                    alignment = settings.homeAlignment,
                                    accentColor = Color(settings.palette.accentArgb),
                                    hapticsEnabled = settings.hapticFeedbackEnabled,
                                    onLaunch = { anchorY ->
                                        activeScrubLetter = null
                                        if (app.componentKey.startsWith("folder:")) {
                                            overlayAnchorY = anchorY
                                            popupFolderParent = app
                                        } else {
                                            viewModel.launchApp(app)
                                        }
                                    },
                                    onLongPress = { anchorY ->
                                        overlayAnchorY = anchorY
                                        actionSheetApp = app
                                    }
                                )
                            }
                        }
                    }

                    com.glasslauncher.data.model.HomeLayoutStyle.LIST -> {
                Column(
                    verticalArrangement = Arrangement.spacedBy(settings.appListSpacingDp.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val canReorder = !isLayoutEditMode && activeScrubLetter == null &&
                        !(settings.useMostUsedApps && mostUsedApps.isNotEmpty())
                    val spacingPx = with(density) { settings.appListSpacingDp.dp.toPx() }
                    displayedApps.forEach { app ->
                        val hasFolder = uiState.folderAppsByParent[app.componentKey]?.isNotEmpty() == true
                        val inlineNotif = if (settings.showNotificationPreviews) notifications[app.packageName] else null
                        val isDraggingThis = reorderKey == app.componentKey
                        Box(
                            modifier = Modifier
                                .onSizeChanged { reorderPitchPx = it.height + spacingPx }
                                .zIndex(if (isDraggingThis) 1f else 0f)
                                .graphicsLayer {
                                    if (isDraggingThis) {
                                        translationY = reorderOffsetY
                                        scaleX = 1.03f
                                        scaleY = 1.03f
                                    }
                                }
                        ) {
                        HomeAppRow(
                            app = app,
                            hasFolderItems = hasFolder,
                            inlineNotification = inlineNotif,
                            iconPackKey = settings.iconPackPackage,
                            iconFilter = settings.iconFilterStyle,
                            iconShape = settings.iconShape,
                            iconSizeDp = settings.iconSizeDp,
                            labelSizeSp = settings.appLabelSizeSp,
                            labelBold = settings.appLabelBold,
                            labelUppercase = settings.appLabelUppercase,
                            alignment = settings.homeAlignment,
                            showLabel = settings.showAppLabels,
                            hapticsEnabled = settings.hapticFeedbackEnabled,
                            cachedIconProvider = viewModel::getCachedIcon,
                            loadIcon = viewModel::loadIcon,
                            onLaunch = { anchorY ->
                                activeScrubLetter = null
                                if (app.componentKey.startsWith("folder:")) {
                                    overlayAnchorY = anchorY
                                    popupFolderParent = app
                                } else {
                                    viewModel.launchApp(app)
                                }
                            },
                            onLongPress = { anchorY ->
                                overlayAnchorY = anchorY
                                actionSheetApp = app
                            },
                            onOpenPopupFolder = { anchorY ->
                                overlayAnchorY = anchorY
                                popupFolderParent = app
                            },
                            onDismissNotification = { key -> viewModel.dismissNotification(key) },
                            onHomeSwipeLeft = settings.swipeLeftPackage?.let { pkg ->
                                { viewModel.launchPackage(pkg) }
                            },
                            onHomeSwipeRight = settings.swipeRightPackage?.let { pkg ->
                                { viewModel.launchPackage(pkg) }
                            },
                            reorderEnabled = canReorder,
                            onReorderMove = { dy ->
                                actionSheetApp = null
                                reorderKey = app.componentKey
                                reorderOffsetY = dy
                            },
                            onReorderEnd = {
                                val delta = reorderSteps(reorderOffsetY, reorderPitchPx)
                                if (delta != 0) viewModel.moveFavorite(app, delta)
                                reorderKey = null
                                reorderOffsetY = 0f
                            }
                        )
                        }
                    }
                }
                    }
                }
                    if (isLayoutEditMode) {
                        EditDragCaptureOverlay(
                            badgeText = stringResource(R.string.edit_drag_apps),
                            accent = editAccent,
                            active = draggingSection == "apps",
                            onDragStart = { draggingSection = "apps" },
                            onDragDeltaDp = { d -> liveAppsGapDp = (liveAppsGapDp + d).coerceIn(4f, 158f) },
                            onDragEnd = {
                                draggingSection = null
                                viewModel.setHomeTopSpacerDp((liveAppsGapDp - 18f).toInt().coerceIn(0, 140))
                            }
                        )
                    }
                }
            }

            // 3. Auto-Hiding Parabolic Alphabet Scrubber
            if (isHomeInteractive && !anyOverlayOpen && !isLayoutEditMode) {
                AlphabetScrubberOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    tiltXProvider = tiltXProvider,
                    tiltYProvider = tiltYProvider,
                    onActiveLetterChanged = { activeScrubLetter = it }
                )
            }

            // 4. Always-Warm Deeply Blurred & Opaque App Drawer — pure bottom-to-top 90Hz glide
            AppDrawerOverlay(
                hazeState = hazeState,
                settings = settings,
                isDrawerOpen = isDrawerFullyOpen,
                drawerProgressProvider = { drawerProgress.value },
                query = drawerQuery,
                instantAnswer = instantAnswer,
                matchingContacts = matchingContacts,
                isFlashlightOn = isFlashlightOn,
                ringerModeLabel = ringerModeLabel,
                googleSuggestions = googleSuggestions,
                recentApps = uiState.recentApps,
                allApps = uiState.allApps,
                hiddenApps = uiState.hiddenAppsList,
                favoriteKeys = uiState.favoriteKeys,
                tiltXProvider = tiltXProvider,
                tiltYProvider = tiltYProvider,
                cachedIconProvider = viewModel::getCachedIcon,
                loadIcon = viewModel::loadIcon,
                onQueryChanged = viewModel::onSearchQueryChanged,
                onLaunchApp = { app ->
                    viewModel.launchApp(app)
                    animateDrawerTo(0f)
                },
                onAppLongPress = { app, anchorY ->
                    overlayAnchorY = anchorY
                    actionSheetApp = app
                },
                onDialContact = { phone ->
                    viewModel.dialContact(phone)
                    animateDrawerTo(0f)
                },
                onWhatsAppContact = { phone ->
                    viewModel.openWhatsAppContact(phone)
                    animateDrawerTo(0f)
                },
                onToggleFlashlight = viewModel::toggleFlashlight,
                onCycleRingerMode = viewModel::cycleRingerMode,
                onGoogleSearch = { q ->
                    viewModel.openGoogleSearch(q)
                    animateDrawerTo(0f)
                },
                onPlayStoreSearch = { q ->
                    viewModel.openPlayStoreSearch(q)
                    animateDrawerTo(0f)
                },
                onOpenUrl = { url ->
                    viewModel.openUrl(url)
                    animateDrawerTo(0f)
                },
                onDragDelta = { dragY ->
                    val delta = -dragY / dragRangePx
                    val next = (drawerProgress.value + delta).coerceIn(0f, 1f)
                    scope.launch { drawerProgress.snapTo(next) }
                },
                onDragSettled = { velocityY ->
                    val shouldClose = velocityY > 450f || drawerProgress.value < 0.72f
                    animateDrawerTo(if (shouldClose) 0f else 1f)
                },
                onDismiss = { animateDrawerTo(0f) },
                modifier = Modifier
                    .blur(if (actionSheetApp != null) 14.dp else 0.dp)
                    .graphicsLayer {
                    val p = drawerProgress.value
                    alpha = (p * 3f).coerceIn(0f, 1f)
                    translationY = if (p <= 0.001f) screenHeightPx * 1.2f else (1f - p) * screenHeightPx
                }
            )

            // 5. Liquid Glass Calendar Pop-Up
            AnimatedVisibility(
                visible = isCalendarPopupOpen,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220)),
                exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.94f, animationSpec = tween(150))
            ) {
                CalendarPopupOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    events = uiState.upcomingEvents,
                    tiltXProvider = tiltXProvider,
                    tiltYProvider = tiltYProvider,
                    onRefreshCalendar = viewModel::refreshContextSignals,
                    onOpenEvent = viewModel::openCalendarEvent,
                    onOpenDay = viewModel::openCalendarDay,
                    onAddEvent = viewModel::openNewCalendarEvent,
                    onOpenFullCalendar = viewModel::openCalendarApp,
                    onDismiss = { isCalendarPopupOpen = false }
                )
            }

            // 5b. Liquid Glass Hourly Rain & Weather Pop-Up
            AnimatedVisibility(
                visible = isWeatherPopupOpen,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.92f, animationSpec = tween(220)),
                exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.94f, animationSpec = tween(150))
            ) {
                WeatherPopupOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    weather = weatherState,
                    locationLabel = when {
                        settings.weatherCityName != null -> stringResource(R.string.loc_fixed_city, settings.weatherCityName.orEmpty())
                        permissions.hasLocation -> stringResource(R.string.loc_approximate)
                        else -> stringResource(R.string.loc_guessed)
                    },
                    tiltXProvider = tiltXProvider,
                    tiltYProvider = tiltYProvider,
                    onRefresh = { viewModel.refreshWeather(force = true) },
                    onChangeLocation = { isWeatherLocationOpen = true },
                    onDismiss = { isWeatherPopupOpen = false }
                )
            }

            // 6. Liquid Glass Pop-Up Folder & App Shortcuts
            // Re-read from favorites so a rename shows right away
            val activeFolderApp = popupFolderParent?.let { p -> uiState.favorites.firstOrNull { it.componentKey == p.componentKey } ?: p }
            AnimatedVisibility(
                visible = activeFolderApp != null,
                enter = fadeIn(tween(170)) + scaleIn(initialScale = 0.92f, animationSpec = tween(210)),
                exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.94f, animationSpec = tween(140))
            ) {
                if (activeFolderApp != null) {
                    val shortcuts = remember(activeFolderApp.componentKey) {
                        viewModel.getAppShortcuts(activeFolderApp)
                    }
                    PopupFolderOverlay(
                        parentApp = activeFolderApp,
                        anchorYPx = overlayAnchorY,
                        inlineNotification = notifications[activeFolderApp.packageName],
                        folderApps = uiState.folderAppsByParent[activeFolderApp.componentKey]
                            ?: persistentListOf(),
                        shortcuts = shortcuts,
                        allApps = uiState.allApps,
                        hazeState = hazeState,
                        settings = settings,
                        tiltXProvider = tiltXProvider,
                        tiltYProvider = tiltYProvider,
                        cachedIconProvider = viewModel::getCachedIcon,
                        loadIcon = viewModel::loadIcon,
                        onLaunchApp = viewModel::launchApp,
                        onLaunchShortcut = viewModel::launchShortcut,
                        onDismissNotification = viewModel::dismissNotification,
                        onSendQuickReply = viewModel::sendQuickReply,
                        onAddAppToFolder = { child -> viewModel.addAppToFolder(activeFolderApp, child) },
                        onRemoveAppFromFolder = { child -> viewModel.removeAppFromFolder(activeFolderApp, child) },
                        onRename = { newName -> viewModel.renameFavorite(activeFolderApp, newName) },
                        onChangeIcon = {
                            iconPickTarget = activeFolderApp
                            iconPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onDismiss = { popupFolderParent = null }
                    )
                }
            }

            // 7. Liquid Glass App Long-Press Action Sheet (with direct Launcher Settings button)
            val sheetApp = actionSheetApp?.let { a -> uiState.favorites.firstOrNull { it.componentKey == a.componentKey } ?: a }
            AnimatedVisibility(
                visible = sheetApp != null,
                enter = fadeIn(tween(160)) + scaleIn(initialScale = 0.92f, animationSpec = tween(200)),
                exit = fadeOut(tween(130)) + scaleOut(targetScale = 0.94f, animationSpec = tween(130))
            ) {
                if (sheetApp != null) {
                    AppActionSheetOverlay(
                        app = sheetApp,
                        anchorYPx = overlayAnchorY,
                        isFavorite = sheetApp.componentKey in uiState.favoriteKeys,
                        hazeState = hazeState,
                        settings = settings,
                        tiltXProvider = tiltXProvider,
                        tiltYProvider = tiltYProvider,
                        cachedIconProvider = viewModel::getCachedIcon,
                        loadIcon = viewModel::loadIcon,
                        onOpenPopupFolder = {
                            animateDrawerTo(0f)
                            popupFolderParent = sheetApp
                        },
                        onToggleFavorite = { viewModel.toggleFavorite(sheetApp) },
                        onRename = { newName -> viewModel.renameFavorite(sheetApp, newName) },
                        onHide = { viewModel.hideApp(sheetApp) },
                        onAppInfo = { viewModel.openAppInfo(sheetApp) },
                        canUninstall = remember(sheetApp) { viewModel.canUninstall(sheetApp) },
                        onUninstall = { viewModel.uninstallApp(sheetApp) },
                        hasCustomIcon = remember(sheetApp, com.glasslauncher.system.CustomIconRevision.value) { viewModel.hasCustomIcon(sheetApp) },
                        onChangeIcon = {
                            iconPickTarget = sheetApp
                            iconPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        onResetIcon = { viewModel.resetCustomIcon(sheetApp) },
                        onOpenLauncherSettings = {
                            animateDrawerTo(0f)
                            isSettingsOpen = true
                        },
                        onDismiss = { actionSheetApp = null }
                    )
                }
            }

            // 8. Widget Stack Manager Sheet (layer third-party Android widgets + built-in cards)
            if (isWidgetManagerOpen) {
                val availableWidgets = remember { viewModel.listAvailableWidgets() }
                WidgetManagerSheet(
                    stackedWidgets = stackedWidgets,
                    availableWidgets = availableWidgets,
                    onMoveWidget = viewModel::moveWidget,
                    onRemoveWidget = viewModel::removeWidget,
                    onAddBuiltIn = viewModel::addBuiltInWidget,
                    tintColor = Color(settings.palette.tintArgb),
                    onPickAndroidWidget = { info ->
                        val widgetId = appWidgetHostManager.allocateWidgetId()
                        if (appWidgetHostManager.bindWidgetIfAllowed(widgetId, info.provider)) {
                            viewModel.addAppWidget(widgetId, info.provider, info.label)
                        } else {
                            pendingBindWidget = widgetId to info
                            widgetBindLauncher.launch(
                                appWidgetHostManager.createBindIntent(widgetId, info.provider)
                            )
                        }
                    },
                    onDismiss = { isWidgetManagerOpen = false }
                )
            }

            // 9. Liquid Glass Bottom-Docked Settings Sheet (slides up from bottom)
            AnimatedVisibility(
                visible = isSettingsOpen && studioTab == null,
                enter = slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it } + fadeIn(tween(180)),
                exit = slideOutVertically(tween(220, easing = FastOutSlowInEasing)) { it } + fadeOut(tween(150))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(if (forceShowWhatsNew || isWeatherLocationOpen) 14.dp else 0.dp)
                ) {
                LauncherSettingsSheet(
                    onMotion = viewModel::setMotion,
                    onTopWidget = viewModel::setTopWidget,
                    spaceContent = spaceContent,
                    hazeState = hazeState,
                    settings = settings,
                    favorites = uiState.favorites,
                    allApps = uiState.allApps,
                    installedIconPacks = uiState.installedIconPacks,
                    hiddenApps = uiState.hiddenAppsList,
                    savedThemes = savedThemes,
                    cachedIconProvider = viewModel::getCachedIcon,
                    loadIcon = viewModel::loadIcon,
                    updateInfo = updateInfo,
                    isCheckingUpdates = isCheckingUpdates,
                    tiltXProvider = tiltXProvider,
                    tiltYProvider = tiltYProvider,
                    wallpaperHistory = wallpaperHistory,
                    activeHomeWallpaperFile = activeHomeWallpaperFile,
                    onApplyWallpaperHistory = viewModel::applyWallpaperFromHistory,
                    onDeleteWallpaperHistory = viewModel::deleteWallpaperFromHistory,
                    onPickWallpaperPhoto = { home, lock ->
                        wallpaperTargetHome = home
                        wallpaperTargetLock = lock
                        wallpaperTargetPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onSaveTheme = viewModel::saveCurrentTheme,
                    onApplySavedTheme = applySaved,
                    onDeleteSavedTheme = viewModel::deleteSavedTheme,
                    onOpenLookPreviewAt = { index ->
                        lookPreviewStart = index
                        isLookPreviewOpen = true
                    },
                    onOpenLayoutEditMode = {
                        isSettingsOpen = false
                        isLayoutEditMode = true
                    },
                    onOpenWidgetManager = { isWidgetManagerOpen = true },
                    onRestoreFavorites = viewModel::restoreDefaultFavorites,
                    onShareTheme = viewModel::shareTheme,
                    onImportTheme = { importThemeLauncher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) },
                    onExportBackup = { exportBackupLauncher.launch("orvyn-backup.json") },
                    onImportBackup = { importBackupLauncher.launch(arrayOf("application/json")) },
                    onOpenAccessibilitySettings = viewModel::openAccessibilitySettings,
                    accessibilityOn = permissions.hasAccessibility,
                    onCheckUpdates = viewModel::checkForUpdates,
                    onDownloadUpdate = { _ -> viewModel.installAvailableUpdate() },
                    updateDownloadProgress = updateDownloadProgress,
                    onReplayIntro = { forceShowOnboarding = true },
                    onOpenWhatsNew = { forceShowWhatsNew = true },
                    onSetUseMostUsedApps = viewModel::setUseMostUsedApps,
                    onSetDoubleTapToLock = viewModel::setDoubleTapToLock,
                    onOpenUsageAccess = {
                        if (!permissions.hasUsageStats) viewModel.openUsageAccessSettings()
                    },
                    onUnhideApp = viewModel::unhideApp,
                    onApplyLookPreset = { b, t, s, d, f, flt -> viewModel.applyLookPreset(b, t, s, d, f, flt) },
                    onUpdateGlassStyle = viewModel::updateGlassStyle,
                    onSetParallax = viewModel::setParallaxEnabled,
                    onSetParallaxIntensity = viewModel::setParallaxIntensity,
                    onSetAccentColor = viewModel::setAccentColor,
                    onSetAutoWallpaperColors = viewModel::setAutoWallpaperColors,
                    onSetClockStyle = viewModel::setClockStyle,
                    onSetClockSizeScale = viewModel::setClockSizeScale,
                    onSetUse24HourClock = viewModel::setUse24HourClock,
                    onSetDepthClockEnabled = viewModel::setDepthClockEnabled,
                    onSetClockBold = viewModel::setClockBold,
                    onSetClockAlignment = viewModel::setClockAlignment,
                    onSetHomeLayoutStyle = viewModel::setHomeLayoutStyle,
                    onSetShowWeatherInHeader = viewModel::setShowWeatherInHeader,
                    onSetWeatherPosition = viewModel::setWeatherPosition,
                    onSetWeatherDetail = viewModel::setWeatherDetail,
                    onSetDateStyle = viewModel::setDateStyle,
                    onApplyBuiltInWallpaper = viewModel::applyBuiltInWallpaper,
                    onSetSwipeApp = viewModel::setSwipeApp,
                    onOpenWeatherLocation = { isWeatherLocationOpen = true },
                    onSetClockLaunchPackage = viewModel::setClockLaunchPackage,
                    onSetCalendarPillEnabled = viewModel::setCalendarPillEnabled,
                    onSetShowNextAlarm = viewModel::setShowNextAlarm,
                    onSetIconShape = viewModel::setIconShape,
                    onSetIconBgAlpha = viewModel::setIconBgAlpha,
                    onSetIconGlyphScale = viewModel::setIconGlyphScale,
                    onSetIconColorMode = viewModel::setIconColorMode,
                    onSetIconSizeDp = viewModel::setIconSizeDp,
                    onSetAppListSpacingDp = viewModel::setAppListSpacingDp,
                    onSetShowAppLabels = viewModel::setShowAppLabels,
                    onSetAppLabelBold = viewModel::setAppLabelBold,
                    onSetAppLabelUppercase = viewModel::setAppLabelUppercase,
                    onSetShowNotificationPreviews = viewModel::setShowNotificationPreviews,
                    onSetHideMediaWhenIdle = viewModel::setHideMediaWhenIdle,
                    onSetHapticFeedbackEnabled = viewModel::setHapticFeedbackEnabled,
                    onSetShowDateInHeader = viewModel::setShowDateInHeader,
                    onSetShowStatusBar = viewModel::setShowStatusBar,
                    onSetAppLabelSizeSp = viewModel::setAppLabelSizeSp,
                    onSetHomeAlignment = viewModel::setHomeAlignment,
                    onSetHomeTopSpacerDp = viewModel::setHomeTopSpacerDp,
                    onSetSwipeDownAction = viewModel::setSwipeDownAction,
                    onSetDrawerAutoKeyboard = viewModel::setDrawerAutoKeyboard,
                    onSetDrawerShowRecents = viewModel::setDrawerShowRecents,
                    onSetDrawerOnlineSearch = viewModel::setDrawerOnlineSearch,
                    onSetAutoHideAlphabet = viewModel::setAutoHideAlphabet,
                    onSelectFont = viewModel::setFont,
                    onSelectMediaStyle = viewModel::setMediaPlayerStyle,
                    onSetMediaCardBackground = viewModel::setMediaCardBackground,
                    onSelectIconPack = viewModel::selectIconPack,
                    onSelectIconFilter = viewModel::setIconFilterStyle,
                    onOpenStudio = { tab -> studioTab = tab },
                    onDismiss = { isSettingsOpen = false }
                )
                }
            }

            // 9b. Full-Screen Live Customize Studio mounted directly over the transparent live wallpaper!
            AnimatedVisibility(
                modifier = Modifier.graphicsLayer { alpha = if (expandedStudio) 0f else 1f },
                visible = studioTab != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(150))
            ) {
                studioTab?.let { startTab ->
                    com.glasslauncher.ui.settings.HomeStudioOverlay(
                        motionArt = motionArt.takeUnless { expandedStudio },
                        onMotion = viewModel::setMotion,
                        onTopWidget = viewModel::setTopWidget,
                        spaceContent = spaceContent,
                        stackedWidgets = stackedWidgets,
                        media = mediaState,
                        event = uiState.nextEvent,
                        onAddWidget = viewModel::addBuiltInWidget,
                        onMoveWidget = viewModel::moveWidget,
                        onRemoveWidget = viewModel::removeWidget,
                        onExpand = { expandedStudio = true },
                        onPreviewColor = { value, surface ->
                            livePalette = if (surface) persisted.palette.copy(tintArgb = value)
                                else persisted.palette.copy(accentArgb = value)
                        },
                        onStudioColor = viewModel::setStudioColor,
                        clockHeader = {
                            ClockAndCalendarHeader(
                                now = now,
                                nextAlarmLabel = if (settings.showNextAlarm) uiState.nextAlarmLabel else null,
                                nextEvent = uiState.nextEvent,
                                weather = weatherState,
                                hasCalendarPermission = uiState.hasCalendarPermission,
                                calendarPillEnabled = settings.calendarPillEnabled,
                                settings = settings,
                                onClockClick = {}, onWeatherClick = {}, onCalendarClick = {}
                            )
                        },
                        settings = settings,
                        favorites = if (settings.useMostUsedApps && mostUsedApps.isNotEmpty()) mostUsedApps else uiState.favorites,
                        currentWallpaperFile = activeHomeWallpaperFile,
                        installedIconPacks = uiState.installedIconPacks,
                        savedThemes = savedThemes,
                        cachedIconProvider = viewModel::getCachedIcon,
                        loadIcon = viewModel::loadIcon,
                        initialTab = startTab,
                        onApplyPreset = { preset, includeWallpaper, part ->
                            if (includeWallpaper) {
                                chooseTarget = { home, lock -> viewModel.applyLookPreset(preset, home, lock, part) }
                            } else viewModel.applyLookPreset(preset, false, false, part)
                        },
                        onApplySavedTheme = applySaved,
                        onSaveTheme = viewModel::saveCurrentTheme,
                        onSetHomeLayoutStyle = viewModel::setHomeLayoutStyle,
                        onSetHomeAlignment = viewModel::setHomeAlignment,
                        onSetIconSizeDp = viewModel::setIconSizeDp,
                        onSetAppLabelSizeSp = viewModel::setAppLabelSizeSp,
                        onSetAppLabelBold = viewModel::setAppLabelBold,
                        onSetAppLabelUppercase = viewModel::setAppLabelUppercase,
                        onSetAppListSpacingDp = viewModel::setAppListSpacingDp,
                        onSetClockTopPaddingDp = viewModel::setClockTopPaddingDp,
                        onSetWidgetGapDp = viewModel::setWidgetGapDp,
                        onSetHomeTopSpacerDp = viewModel::setHomeTopSpacerDp,
                        onResetLayoutSpacing = viewModel::resetLayoutSpacing,
                        onSetShowAppLabels = viewModel::setShowAppLabels,
                        onSetClockStyle = viewModel::setClockStyle,
                        onSetClockAlignment = viewModel::setClockAlignment,
                        onSetClockBold = viewModel::setClockBold,
                        onSetClockSizeScale = viewModel::setClockSizeScale,
                        onSetUse24HourClock = viewModel::setUse24HourClock,
                        onSetDateStyle = viewModel::setDateStyle,
                        onSetShowDateInHeader = viewModel::setShowDateInHeader,
                        onSetShowWeatherInHeader = viewModel::setShowWeatherInHeader,
                        onSetDepthClockEnabled = viewModel::setDepthClockEnabled,
                        onSetIconFilter = viewModel::setIconFilterStyle,
                        onSetIconShape = viewModel::setIconShape,
                        onSetIconBgAlpha = viewModel::setIconBgAlpha,
                        onSetIconGlyphScale = viewModel::setIconGlyphScale,
                        onSetIconColorMode = viewModel::setIconColorMode,
                        onSelectIconPack = viewModel::selectIconPack,
                        onSelectFont = viewModel::setFont,
                        onSetAccentColor = viewModel::setAccentColor,
                        onSetAutoWallpaperColors = viewModel::setAutoWallpaperColors,
                        onUpdateGlassStyle = viewModel::updateGlassStyle,
                        onSelectMediaStyle = viewModel::setMediaPlayerStyle,
                        onSetMediaCardBackground = viewModel::setMediaCardBackground,
                        onSetHideMediaWhenIdle = viewModel::setHideMediaWhenIdle,
                        onDismiss = { studioTab = null }
                    )
                }
            }

            if (expandedStudio) {
                androidx.activity.compose.BackHandler { expandedStudio = false }
                Box(Modifier.fillMaxSize().clickable(
                    interactionSource = remember { MutableInteractionSource() }, indication = null
                ) { expandedStudio = false })
            }

            // 10. Dedicated Look Presets Live Home Screen Preview Studio
            AnimatedVisibility(
                visible = isLookPreviewOpen,
                enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)),
                exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.96f, animationSpec = tween(160))
            ) {
                LookPresetsPreviewOverlay(
                    settings = settings,
                    favorites = uiState.favorites,
                    cachedIconProvider = viewModel::getCachedIcon,
                    loadIcon = viewModel::loadIcon,
                    onApplyPreset = { preset, includeWallpaper ->
                        val apply: (Boolean, Boolean) -> Unit = { home, lock ->
                            viewModel.applyLookPreset(preset, home, lock)
                            isLookPreviewOpen = false
                            isSettingsOpen = false
                        }
                        if (includeWallpaper) chooseTarget = apply else apply(false, false)
                    },
                    onDismiss = { isLookPreviewOpen = false },
                    startIndex = lookPreviewStart
                )
            }
            // 10b. Weather location picker (search field pinned to the top so the keyboard never covers it)
            AnimatedVisibility(
                visible = isWeatherLocationOpen,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                WeatherLocationPicker(
                    hazeState = hazeState,
                    settings = settings,
                    search = citySearch,
                    hasLocationPermission = permissions.hasLocation,
                    onQueryChanged = viewModel::onCitySearchChanged,
                    onSelectCity = { city ->
                        viewModel.selectWeatherCity(city)
                        isWeatherLocationOpen = false
                    },
                    onUseAutomatic = {
                        viewModel.useAutomaticWeatherLocation()
                        if (!permissions.hasLocation) {
                            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        }
                        isWeatherLocationOpen = false
                    },
                    onDismiss = {
                        viewModel.onCitySearchChanged("")
                        isWeatherLocationOpen = false
                    }
                )
            }

            // 10c. Wallpaper zoom & position editor (after picking a photo)
            pendingWallpaper?.let { pending ->
                com.glasslauncher.ui.wallpaper.WallpaperCropOverlay(
                    bitmap = pending.bitmap,
                    targetLabel = when {
                        pending.home && pending.lock -> stringResource(R.string.target_both)
                        pending.lock -> stringResource(R.string.target_lock)
                        else -> stringResource(R.string.target_home)
                    },
                    accent = Color(settings.palette.accentArgb),
                    onApply = { box, w, h -> viewModel.applyPendingWallpaper(box, w, h) },
                    onCancel = viewModel::cancelPendingWallpaper
                )
            }

            // 11. First-Run Intro & Permissions Guide
            val showOnboarding = uiState.settingsLoaded && (!settings.onboardingCompleted || forceShowOnboarding)
            AnimatedVisibility(
                visible = showOnboarding,
                enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.95f, animationSpec = tween(240)),
                exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(180))
            ) {
                OnboardingOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    allApps = uiState.allApps,
                    favoriteKeys = uiState.favoriteKeys,
                    hasCalendarPermission = uiState.hasCalendarPermission,
                    hasContactsPermission = permissions.hasContacts,
                    hasNotificationAccess = permissions.hasNotificationAccess,
                    hasAccessibilityEnabled = permissions.hasAccessibility,
                    hasUsageStatsPermission = permissions.hasUsageStats,
                    hasLocationPermission = permissions.hasLocation,
                    isDefaultLauncher = permissions.isDefaultLauncher,
                    tiltXProvider = tiltXProvider,
                    tiltYProvider = tiltYProvider,
                    cachedIconProvider = viewModel::getCachedIcon,
                    loadIcon = viewModel::loadIcon,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onSetUseMostUsedApps = viewModel::setUseMostUsedApps,
                    onSetDefaultLauncher = {
                        runCatching { defaultLauncherPicker.launch(viewModel.createDefaultLauncherIntent()) }
                    },
                    onPickWallpaper = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onRequestCalendar = {
                        calendarPermissionLauncher.launch(Manifest.permission.READ_CALENDAR)
                    },
                    onRequestContacts = {
                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                    },
                    onRequestLocation = {
                        locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                    onOpenNotificationAccess = viewModel::openNotificationAccessSettings,
                    onOpenAccessibility = viewModel::openAccessibilitySettings,
                    onOpenUsageAccess = viewModel::openUsageAccessSettings,
                    onRefreshPermissions = viewModel::refreshPermissions,
                    onFinish = {
                        forceShowOnboarding = false
                        viewModel.completeOnboarding()
                    }
                )
            }

            // 12. What's New / Changelog Dialog (auto-shown once after an update, or from Settings)
            val showWhatsNew = !showOnboarding && (
                forceShowWhatsNew ||
                    (settings.onboardingCompleted && settings.lastSeenVersionCode in 1 until BuildConfig.VERSION_CODE)
                )
            AnimatedVisibility(
                visible = showWhatsNew,
                enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.95f, animationSpec = tween(220)),
                exit = fadeOut(tween(160)) + scaleOut(targetScale = 0.96f, animationSpec = tween(160))
            ) {
                WhatsNewOverlay(
                    hazeState = hazeState,
                    settings = settings,
                    tiltXProvider = tiltXProvider,
                    tiltYProvider = tiltYProvider,
                    onDismiss = {
                        forceShowWhatsNew = false
                        viewModel.markWhatsNewSeen()
                    }
                )
            }
            // 13. Non-intrusive Update Prompt Pill & Default Launcher Banner on Home
            val showUpdatePrompt = uiState.settingsLoaded && !showOnboarding && !showWhatsNew && !anyOverlayOpen &&
                updateInfo?.isUpdateAvailable == true &&
                dismissedUpdateVersion != updateInfo?.latestVersion
            val showDefaultLauncherBanner = uiState.settingsLoaded && !showOnboarding && !showWhatsNew && !showUpdatePrompt &&
                !anyOverlayOpen && !isLayoutEditMode &&
                !permissions.isDefaultLauncher && !dismissedDefaultLauncherBanner
            AnimatedVisibility(
                visible = showDefaultLauncherBanner,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(160)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                val accent = Color(settings.palette.accentArgb)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(settings.palette.tintArgb).copy(alpha = 0.88f))
                        .border(1.dp, accent.copy(alpha = 0.50f), RoundedCornerShape(20.dp))
                        .clickable {
                            runCatching { defaultLauncherPicker.launch(viewModel.createDefaultLauncherIntent()) }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.default_banner_title),
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = stringResource(R.string.default_banner_hint),
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 11.5.sp
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.24f))
                                .border(1.dp, accent.copy(alpha = 0.65f), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(stringResource(R.string.action_set), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable { dismissedDefaultLauncherBanner = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("×", color = Color.White.copy(alpha = 0.78f), fontSize = 14.sp)
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showUpdatePrompt,
                enter = fadeIn(tween(220)),
                exit = fadeOut(tween(160)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                val info = updateInfo
                if (info != null) {
                    val accent = Color(settings.palette.accentArgb)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(settings.palette.tintArgb).copy(alpha = 0.88f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                            .clickable { viewModel.installAvailableUpdate() }
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.update_available, info.latestVersion),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (updateDownloadProgress != null) {
                                    stringResource(R.string.update_downloading, (updateDownloadProgress!! * 100).toInt())
                                } else {
                                    stringResource(R.string.update_tap_to_install)
                                },
                                color = accent.copy(alpha = 0.92f),
                                fontSize = 11.5.sp
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (updateDownloadProgress != null) stringResource(R.string.percent_value, (updateDownloadProgress!! * 100).toInt()) else stringResource(R.string.action_install),
                                color = Color(0xFF0A0C12),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(accent)
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                            Text(
                                text = "✕",
                                color = Color.White.copy(alpha = 0.60f),
                                fontSize = 13.sp,
                                modifier = Modifier
                                    .clickable { dismissedUpdateVersion = info.latestVersion }
                                    .padding(4.dp)
                            )
                        }
                    }
                }
            }
            // 14. Concept A Figma Live Canvas — Stationary Screen-Space Drag Overlay + Floating Control Bar
            var selectedEditZone by remember { mutableStateOf("clock") }
            if (isLayoutEditMode) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(selectedEditZone) {
                            detectVerticalDragGestures(
                                onDragStart = { startOffset ->
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val frac = startOffset.y / h
                                    selectedEditZone = when {
                                        frac < 0.28f -> "clock"
                                        frac < 0.44f -> "widget"
                                        else -> "apps"
                                    }
                                    draggingSection = selectedEditZone
                                },
                                onVerticalDrag = { change, dy ->
                                    change.consume()
                                    val dDp = dy / density.density
                                    when (selectedEditZone) {
                                        "clock" -> liveClockTopDp = (liveClockTopDp + dDp).coerceIn(0f, 140f)
                                        "widget" -> liveWidgetGapDp = (liveWidgetGapDp + dDp).coerceIn(0f, 96f)
                                        "apps" -> liveAppsGapDp = (liveAppsGapDp + dDp).coerceIn(0f, 158f)
                                    }
                                },
                                onDragEnd = {
                                    draggingSection = null
                                    viewModel.setClockTopPaddingDp(liveClockTopDp.toInt())
                                    viewModel.setWidgetGapDp(liveWidgetGapDp.toInt())
                                    viewModel.setHomeTopSpacerDp((liveAppsGapDp - 18f).toInt().coerceIn(-18, 140))
                                },
                                onDragCancel = { draggingSection = null }
                            )
                        }
                )
            }

            AnimatedVisibility(
                visible = isLayoutEditMode,
                enter = slideInVertically(tween(220)) { it } + fadeIn(tween(180)),
                exit = slideOutVertically(tween(180)) { it } + fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                val accent = Color(settings.palette.accentArgb)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(settings.palette.tintArgb).copy(alpha = 0.92f))
                        .border(1.dp, accent.copy(alpha = 0.50f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Zone selector chips (drag anywhere vertically to adjust active zone!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "clock" to stringResource(R.string.edit_bar_clock, liveClockTopDp.toInt()),
                            "widget" to stringResource(R.string.edit_bar_widget, liveWidgetGapDp.toInt()),
                            "apps" to stringResource(R.string.edit_bar_apps, liveAppsGapDp.toInt())
                        ).forEach { (key, text) ->
                            val active = selectedEditZone == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(if (active) accent.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.08f))
                                    .border(
                                        1.dp,
                                        if (active) accent else Color.Transparent,
                                        RoundedCornerShape(11.dp)
                                    )
                                    .clickable { selectedEditZone = key }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = text,
                                    color = if (active) Color.White else Color.White.copy(alpha = 0.70f),
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.action_reset),
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable { viewModel.resetLayoutSpacing() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(stringResource(R.string.edit_rows), color = Color.White.copy(alpha = 0.65f), fontSize = 11.5.sp)
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable { viewModel.setAppListSpacingDp((settings.appListSpacingDp - 2).coerceAtLeast(0)) },
                                contentAlignment = Alignment.Center
                            ) { Text("−", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                            Text(stringResource(R.string.dp_value, settings.appListSpacingDp), color = accent, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable { viewModel.setAppListSpacingDp((settings.appListSpacingDp + 2).coerceAtMost(18)) },
                                contentAlignment = Alignment.Center
                            ) { Text("+", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                        }
                        Text(
                            text = stringResource(R.string.action_done),
                            color = Color(0xFF0A0C12),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { isLayoutEditMode = false }
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
    }
    }
}

@Composable
private fun BoxScope.EditDragCaptureOverlay(
    badgeText: String,
    accent: Color,
    active: Boolean,
    onDragStart: () -> Unit,
    onDragDeltaDp: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val density = LocalDensity.current
    Box(
        modifier = Modifier
            .matchParentSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { onDragStart() },
                    onVerticalDrag = { change, dy ->
                        change.consume()
                        onDragDeltaDp(dy / density.density)
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragEnd
                )
            }
    ) {
        Text(
            text = badgeText,
            color = if (active) Color(0xFF07101C) else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else accent.copy(alpha = 0.85f))
                .padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun LayoutRulerGap(
    heightDp: Float,
    label: String,
    accent: Color,
    highlighted: Boolean,
    onDragDeltaDp: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val exactDp = heightDp.coerceAtLeast(0f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(exactDp.dp),
        contentAlignment = Alignment.Center
    ) {
        if (exactDp >= 4f) {
            Box(
                modifier = Modifier
                    .width(if (highlighted) 2.dp else 1.2.dp)
                    .fillMaxSize()
                    .background(accent.copy(alpha = if (highlighted) 0.95f else 0.55f))
            )
        }
        if (exactDp >= 14f) {
            Text(
                text = label,
                color = Color(0xFF07101C),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (highlighted) Color.White else accent)
                    .padding(horizontal = 7.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
private fun ClockAndCalendarHeader(
    now: LocalDateTime,
    nextAlarmLabel: String?,
    nextEvent: CalendarEventInfo?,
    weather: LiveWeatherInfo?,
    hasCalendarPermission: Boolean,
    calendarPillEnabled: Boolean,
    settings: LauncherSettings,
    depthForeground: ImageBitmap? = null,
    screenSize: IntSize = IntSize.Zero,
    onClockClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onCalendarClick: () -> Unit
) {
    val dateFormatter = remember(settings.dateStyle) { settings.dateStyle.formatterFor(Locale.getDefault()) }
    val accentColor = Color(settings.palette.accentArgb)

    val clockInteraction = remember { MutableInteractionSource() }
    val clockPressed by clockInteraction.collectIsPressedAsState()
    val clockScale by animateFloatAsState(
        targetValue = if (clockPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "clockScale"
    )

    // Alternate rain subtitle between "when it'll rain" and "how hard" every 4.5s
    var showRainIntensity by remember { mutableStateOf(false) }
    LaunchedEffect(weather?.rainTimeLabel, weather?.rainIntensityLabel) {
        val canAlternate = weather != null &&
            weather.rainTimeLabel.isNotBlank() &&
            weather.rainIntensityLabel.isNotBlank() &&
            weather.rainTimeLabel != weather.rainIntensityLabel &&
            (weather.isRaining || weather.maxRainChanceNext6h >= 20)
        if (!canAlternate) {
            showRainIntensity = false
            return@LaunchedEffect
        }
        while (true) {
            delay(4500L)
            showRainIntensity = !showRainIntensity
        }
    }

    val headerHorizAlign = when (settings.clockAlignment) {
        com.glasslauncher.data.model.HomeAlignment.LEFT -> Alignment.Start
        com.glasslauncher.data.model.HomeAlignment.CENTER -> Alignment.CenterHorizontally
        com.glasslauncher.data.model.HomeAlignment.RIGHT -> Alignment.End
    }
    val isCenteredHeader = settings.clockAlignment == com.glasslauncher.data.model.HomeAlignment.CENTER
    val isRightHeader = settings.clockAlignment == com.glasslauncher.data.model.HomeAlignment.RIGHT

    Column(
        horizontalAlignment = headerHorizAlign,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
    ) {
        // Split or Centered Header: Customizable Clock + Optional Live Weather
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isCenteredHeader) Arrangement.Center else Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            if (isRightHeader && settings.showWeatherInHeader && settings.weatherPosition == com.glasslauncher.data.model.WeatherPosition.RIGHT && weather != null && weather.tempC != null) {
                HeaderWeatherBlock(weather, settings, accentColor, showRainIntensity, Alignment.Start, onWeatherClick)
            }
            if (settings.clockStyle != com.glasslauncher.data.model.ClockStyle.HIDDEN) {
                val scale = settings.clockSizeScale.coerceIn(0.75f, 1.85f)
                val clockShadow = Shadow(
                    color = Color.Black.copy(alpha = 0.45f),
                    offset = Offset(0f, 3f),
                    blurRadius = 10f
                )
                var clockOriginInRoot by remember { mutableStateOf(Offset.Zero) }
                val wallpaperScale = remember { readSystemWallpaperMaxScale() }
                Box(
                    modifier = Modifier
                        .onGloballyPositioned { coords ->
                            clockOriginInRoot = coords.positionInRoot()
                        }
                        .graphicsLayer {
                            scaleX = clockScale
                            scaleY = clockScale
                            if (depthForeground != null) {
                                compositingStrategy = CompositingStrategy.Offscreen
                            }
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = clockInteraction,
                            indication = null,
                            onClick = onClockClick
                        )
                        .padding(vertical = 2.dp, horizontal = 2.dp)
                        .drawWithContent {
                            drawContent()
                            if (depthForeground != null && screenSize.width > 0 && screenSize.height > 0) {
                                val (bgOffset, bgSize) = computeDepthWallpaperPlacement(screenSize, wallpaperScale)
                                // Erase clock pixels wherever the foreground subject sits so the real
                                // dimmed Android wallpaper shows through seamlessly with zero seam.
                                drawImage(
                                    image = depthForeground,
                                    dstOffset = IntOffset(
                                        bgOffset.x - clockOriginInRoot.x.roundToInt(),
                                        bgOffset.y - clockOriginInRoot.y.roundToInt()
                                    ),
                                    dstSize = bgSize,
                                    blendMode = BlendMode.DstOut
                                )
                            }
                        }
                ) {
                    ClockFace(
                        style = settings.clockStyle,
                        hour = now.hour,
                        minute = now.minute,
                        use24h = settings.use24HourClock,
                        accent = accentColor,
                        fontFamily = settings.font.toFontFamily(),
                        baseSizeSp = 48f * scale,
                        shadow = clockShadow,
                        bold = settings.clockBold
                    )
                }
            } else {
                Spacer(Modifier.width(1.dp))
            }

            if (!isCenteredHeader && !isRightHeader && settings.showWeatherInHeader && settings.weatherPosition == com.glasslauncher.data.model.WeatherPosition.RIGHT && weather != null && weather.tempC != null) {
                HeaderWeatherBlock(weather, settings, accentColor, showRainIntensity, Alignment.End, onWeatherClick)
            }
        }

        // Date + subtle tiny meeting line -> tapping either opens the Upcoming Calendar pop-up
        Column(
            horizontalAlignment = headerHorizAlign,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onCalendarClick
                )
                .padding(horizontal = 2.dp, vertical = 3.dp)
        ) {
            val showInlineWeather = settings.showWeatherInHeader &&
                (settings.weatherPosition == com.glasslauncher.data.model.WeatherPosition.INLINE || isCenteredHeader) &&
                weather != null && weather.tempC != null
            if (settings.showDateInHeader || showInlineWeather || !nextAlarmLabel.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (settings.showDateInHeader) {
                        Text(
                            text = now.format(dateFormatter),
                            style = TextStyle(
                                color = Color.White.copy(alpha = 0.88f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.5f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 6f
                                )
                            )
                        )
                    }
                    if (showInlineWeather) {
                        val wIcon = when {
                            weather.weatherCode in listOf(95, 96, 99) -> Icons.Rounded.Thunderstorm
                            weather.isRaining -> Icons.Rounded.WaterDrop
                            weather.weatherCode in listOf(3, 45, 48) -> Icons.Rounded.Cloud
                            weather.isDay -> Icons.Rounded.WbSunny
                            else -> Icons.Rounded.NightsStay
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onWeatherClick
                                )
                                .padding(horizontal = 2.dp)
                        ) {
                            if (settings.showDateInHeader) {
                                Text("·", color = Color.White.copy(alpha = 0.45f), fontSize = 14.sp)
                            }
                            Icon(
                                imageVector = wIcon,
                                contentDescription = weather.condition,
                                tint = if (weather.isRaining) accentColor else Color.White.copy(alpha = 0.86f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${weather.tempC}°",
                                color = Color.White.copy(alpha = 0.90f),
                                fontSize = 13.5.sp
                            )
                            val custom = weatherExtraLabel(settings.weatherDetail, weather, stringResource(R.string.weather_feels_like_value), stringResource(R.string.weather_wind_value))
                            val sub = custom ?: if (showRainIntensity) weather.rainIntensityLabel else weather.rainTimeLabel
                            if (sub.isNotBlank() && (custom != null || weather.isRaining || weather.maxRainChanceNext6h >= 30)) {
                                Text(
                                    text = sub,
                                    color = accentColor.copy(alpha = 0.92f),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                if (!nextAlarmLabel.isNullOrBlank()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = nextAlarmLabel,
                            color = Color.White.copy(alpha = 0.72f),
                            fontSize = 12.sp
                        )
                    }
                }
                }
            }

            if (calendarPillEnabled && (nextEvent != null || !hasCalendarPermission)) {
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(Color(settings.palette.accentArgb).copy(alpha = 0.90f))
                    )
                    if (nextEvent != null) {
                        val cleanTitle = remember(nextEvent.title) { cleanCalendarTitle(nextEvent.title) }
                        Text(
                            text = "${nextEvent.timeLabel} $cleanTitle",
                            style = TextStyle(
                                color = Color.White.copy(alpha = 0.78f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.55f),
                                    offset = Offset(0f, 1.5f),
                                    blurRadius = 5f
                                )
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (!nextEvent.location.isNullOrBlank()) {
                            val shortLocation = remember(nextEvent.location) {
                                nextEvent.location.substringBefore(",").trim()
                            }
                            Text(
                                text = "·",
                                color = Color.White.copy(alpha = 0.42f),
                                fontSize = 12.sp
                            )
                            Text(
                                text = shortLocation,
                                style = TextStyle(
                                    color = Color.White.copy(alpha = 0.94f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    shadow = Shadow(
                                        color = Color.Black.copy(alpha = 0.55f),
                                        offset = Offset(0f, 1f),
                                        blurRadius = 4f
                                    )
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.widthIn(max = 104.dp)
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.connect_calendar),
                            style = TextStyle(
                                color = Color.White.copy(alpha = 0.72f),
                                fontSize = 11.5.sp,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.5f),
                                    offset = Offset(0f, 1f),
                                    blurRadius = 4f
                                )
                            )
                        )
                    }
                }
            }
        }
    }
}

internal fun cleanCalendarTitle(raw: String): String {
    var s = raw.trim()
    // Strip boilerplate prefix like "HZ+ : ", "CS101 - ", "[ICT] "
    s = s.replace(Regex("^\\[[^\\]]+\\]\\s*"), "")
    s = s.replace(Regex("^[A-Za-z0-9+]{2,8}\\s*:\\s*"), "")
    // Strip trailing parenthetical course codes like "(CU75078V1 - 2026 - ICT2-NL)"
    s = s.replace(Regex("\\s*\\([^)]*\\)\\s*$"), "")
    // If title has " - Theorieles" / " - Lecture" suffix and base is meaningful, keep crisp base
    val dashIdx = s.indexOf(" - ")
    if (dashIdx >= 4) {
        s = s.substring(0, dashIdx)
    }
    return s.trim().ifBlank { raw.trim() }
}

internal fun readSystemWallpaperMaxScale(): Float {
    val res = android.content.res.Resources.getSystem()
    val id = res.getIdentifier("config_wallpaperMaxScale", "dimen", "android")
    if (id == 0) return 1.10f
    return runCatching { res.getFloat(id) }.getOrDefault(1.10f).coerceIn(1.0f, 1.35f)
}

internal fun computeDepthWallpaperPlacement(
    screenSize: IntSize,
    wallpaperScale: Float
): Pair<IntOffset, IntSize> {
    val scale = wallpaperScale.coerceIn(1.0f, 1.35f)
    val scaledW = (screenSize.width * scale).roundToInt()
    val scaledH = (screenSize.height * scale).roundToInt()
    val offsetX = ((screenSize.width - scaledW) / 2f).roundToInt()
    val offsetY = ((screenSize.height - scaledH) / 2f).roundToInt()
    return IntOffset(offsetX, offsetY) to IntSize(scaledW, scaledH)
}

internal enum class RowHorizontalSwipeAction {
    OPEN_FOLDER,
    DISMISS_NOTIFICATION,
    HOME_SWIPE_LEFT,
    HOME_SWIPE_RIGHT,
    NONE
}

internal fun resolveHomeRowHorizontalSwipe(
    totalDx: Float,
    thresholdPx: Float,
    hasFolder: Boolean,
    hasInlineNotification: Boolean,
    hasHomeSwipeLeft: Boolean,
    hasHomeSwipeRight: Boolean
): RowHorizontalSwipeAction {
    if (totalDx > thresholdPx) {
        return when {
            hasFolder || hasInlineNotification -> RowHorizontalSwipeAction.OPEN_FOLDER
            hasHomeSwipeRight -> RowHorizontalSwipeAction.HOME_SWIPE_RIGHT
            else -> RowHorizontalSwipeAction.OPEN_FOLDER
        }
    }
    if (totalDx < -thresholdPx) {
        return when {
            hasInlineNotification -> RowHorizontalSwipeAction.DISMISS_NOTIFICATION
            hasHomeSwipeLeft -> RowHorizontalSwipeAction.HOME_SWIPE_LEFT
            else -> RowHorizontalSwipeAction.NONE
        }
    }
    return RowHorizontalSwipeAction.NONE
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeAppRow(
    app: AppInfo,
    hasFolderItems: Boolean,
    inlineNotification: InlineNotificationInfo?,
    iconPackKey: String?,
    iconFilter: IconFilterStyle,
    iconShape: com.glasslauncher.data.model.IconShapeStyle,
    iconSizeDp: Int,
    labelSizeSp: Int,
    labelBold: Boolean = false,
    labelUppercase: Boolean = false,
    alignment: com.glasslauncher.data.model.HomeAlignment,
    showLabel: Boolean,
    hapticsEnabled: Boolean,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onLaunch: (Float) -> Unit,
    onLongPress: (Float) -> Unit,
    onOpenPopupFolder: (Float) -> Unit,
    onDismissNotification: (String) -> Unit,
    onHomeSwipeLeft: (() -> Unit)? = null,
    onHomeSwipeRight: (() -> Unit)? = null,
    reorderEnabled: Boolean = false,
    onReorderMove: (Float) -> Unit = {},
    onReorderEnd: () -> Unit = {}
) {
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    var rowCenterY by remember { mutableFloatStateOf(0f) }
    // Set when a hold opened the menu, so letting go doesn't also count as a tap that opens the app
    var holdConsumed by remember { mutableStateOf(false) }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "homeRowScale"
    )
    val swipeOffsetX = remember { Animatable(0f) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { coords ->
                rowCenterY = coords.positionInRoot().y + coords.size.height * 0.5f
            }
            .pointerInput(
                app.componentKey,
                hasFolderItems,
                inlineNotification?.key,
                onHomeSwipeLeft != null,
                onHomeSwipeRight != null,
                hapticsEnabled
            ) {
                var totalDx = 0f
                val rowSwipeThreshold = 68f
                detectHorizontalDragGestures(
                    onDragStart = { totalDx = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        totalDx += dragAmount
                        val minSlide = if (inlineNotification != null) -90f else if (onHomeSwipeLeft != null) -18f else 0f
                        val maxSlide = if (hasFolderItems || inlineNotification != null || onHomeSwipeRight == null) 110f else 18f
                        val clamped = totalDx.coerceIn(minSlide, maxSlide)
                        scope.launch { swipeOffsetX.snapTo(clamped) }
                    },
                    onDragEnd = {
                        when (
                            resolveHomeRowHorizontalSwipe(
                                totalDx = totalDx,
                                thresholdPx = rowSwipeThreshold,
                                hasFolder = hasFolderItems,
                                hasInlineNotification = inlineNotification != null,
                                hasHomeSwipeLeft = onHomeSwipeLeft != null,
                                hasHomeSwipeRight = onHomeSwipeRight != null
                            )
                        ) {
                            RowHorizontalSwipeAction.OPEN_FOLDER -> {
                                if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onOpenPopupFolder(rowCenterY)
                            }
                            RowHorizontalSwipeAction.DISMISS_NOTIFICATION -> {
                                if (inlineNotification != null) {
                                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    onDismissNotification(inlineNotification.key)
                                }
                            }
                            RowHorizontalSwipeAction.HOME_SWIPE_LEFT -> {
                                if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onHomeSwipeLeft?.invoke()
                            }
                            RowHorizontalSwipeAction.HOME_SWIPE_RIGHT -> {
                                if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                onHomeSwipeRight?.invoke()
                            }
                            RowHorizontalSwipeAction.NONE -> Unit
                        }
                        scope.launch {
                            swipeOffsetX.animateTo(
                                0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        totalDx = 0f
                    },
                    onDragCancel = {
                        scope.launch { swipeOffsetX.animateTo(0f) }
                        totalDx = 0f
                    }
                )
            }
            // Hold opens the menu; keep holding and drag up/down to reorder (menu closes as you move)
            .then(
                if (reorderEnabled) {
                    Modifier.pointerInput(app.componentKey) {
                        var dy = 0f
                        var dragging = false
                        detectDragGesturesAfterLongPress(
                            onDragStart = {
                                dy = 0f
                                dragging = false
                                holdConsumed = true
                                if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                onLongPress(rowCenterY)
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                dy += amount.y
                                if (!dragging && kotlin.math.abs(dy) > 24f) dragging = true
                                if (dragging) onReorderMove(dy)
                            },
                            onDragEnd = {
                                if (dragging) onReorderEnd()
                                dy = 0f
                                dragging = false
                                holdConsumed = false
                            },
                            onDragCancel = {
                                if (dragging) onReorderEnd()
                                dy = 0f
                                dragging = false
                                holdConsumed = false
                            }
                        )
                    }
                } else Modifier
            )
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                translationX = swipeOffsetX.value * 0.45f
            }
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (holdConsumed) holdConsumed = false else onLaunch(rowCenterY)
                },
                onLongClick = if (reorderEnabled) null else {
                    {
                        if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        onLongPress(rowCenterY)
                    }
                }
            )
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = when (alignment) {
            com.glasslauncher.data.model.HomeAlignment.CENTER -> Arrangement.Center
            com.glasslauncher.data.model.HomeAlignment.RIGHT -> Arrangement.End
            com.glasslauncher.data.model.HomeAlignment.LEFT -> Arrangement.Start
        }
    ) {
        val isRight = alignment == com.glasslauncher.data.model.HomeAlignment.RIGHT
        val isCenter = alignment == com.glasslauncher.data.model.HomeAlignment.CENTER

        val iconBoundsModifier = Modifier.onGloballyPositioned { coords ->
            val b = coords.boundsInWindow()
            com.glasslauncher.system.GestureNavContractHandler.registerHomeIconBounds(
                app.packageName,
                android.graphics.RectF(b.left, b.top, b.right, b.bottom)
            )
        }

        if (!isRight) {
            Box(modifier = iconBoundsModifier) {
                SquircleAppIcon(
                    app = app,
                    iconPackKey = iconPackKey,
                    loadIcon = loadIcon,
                    size = iconSizeDp.dp,
                    iconFilter = iconFilter,
                    iconShape = iconShape,
                    cachedIconProvider = cachedIconProvider
                )
            }
        }
        if (showLabel || inlineNotification != null) {
            if (!isRight) Spacer(Modifier.width(14.dp))
            Column(
                modifier = if (isCenter) Modifier else Modifier.weight(1f),
                horizontalAlignment = when (alignment) {
                    com.glasslauncher.data.model.HomeAlignment.RIGHT -> Alignment.End
                    com.glasslauncher.data.model.HomeAlignment.CENTER -> Alignment.CenterHorizontally
                    com.glasslauncher.data.model.HomeAlignment.LEFT -> Alignment.Start
                }
            ) {
                if (showLabel) {
                    Text(
                        text = if (labelUppercase) app.label.uppercase() else app.label,
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.96f),
                            fontSize = labelSizeSp.sp,
                            fontWeight = if (labelBold) FontWeight.SemiBold else FontWeight.Normal,
                            letterSpacing = if (labelUppercase) 0.9.sp else 0.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.55f),
                                offset = Offset(0f, 2f),
                                blurRadius = 6f
                            )
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (inlineNotification != null) {
                    val snippet = buildString {
                        if (inlineNotification.title.isNotBlank()) append(inlineNotification.title)
                        if (inlineNotification.text.isNotBlank()) {
                            if (isNotEmpty()) append(" · ")
                            append(inlineNotification.text)
                        }
                    }
                    Text(
                        text = snippet,
                        style = TextStyle(
                            color = Color.White.copy(alpha = 0.68f),
                            fontSize = 12.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.6f),
                                offset = Offset(0f, 1f),
                                blurRadius = 4f
                            )
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isRight) Spacer(Modifier.width(14.dp))
        } else if (!isCenter) {
            Spacer(Modifier.weight(1f))
        }
        if (isRight) {
            Box(modifier = iconBoundsModifier) {
                SquircleAppIcon(
                    app = app,
                    iconPackKey = iconPackKey,
                    loadIcon = loadIcon,
                    size = iconSizeDp.dp,
                    iconFilter = iconFilter,
                    iconShape = iconShape,
                    cachedIconProvider = cachedIconProvider
                )
            }
        }
        if (hasFolderItems) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = stringResource(R.string.popup_folder),
                tint = Color.White.copy(alpha = 0.48f),
                modifier = Modifier
                    .size(18.dp)
                    .clickable { onOpenPopupFolder(rowCenterY) }
            )
        }
    }
}

/** Window blur behind pop-ups for a Glass Blur setting in dp. */
internal fun windowBlurRadiusPx(glassBlurDp: Float): Int = (glassBlurDp * 3.5f).toInt().coerceIn(12, 110)

/**
 * The small line next to the temperature for a chosen detail. Null means "use the rain line"
 * (which keeps its own when-and-how-hard logic); an empty string hides the line.
 */
internal fun weatherExtraLabel(
    detail: com.glasslauncher.data.model.WeatherDetail,
    weather: com.glasslauncher.data.repository.LiveWeatherInfo,
    feelsFormat: String = "Feels like %1${'$'}d°",
    windFormat: String = "Wind %1${'$'}d km/h"
): String? = when (detail) {
    com.glasslauncher.data.model.WeatherDetail.RAIN -> null
    com.glasslauncher.data.model.WeatherDetail.FEELS_LIKE -> weather.feelsLikeC?.let { String.format(java.util.Locale.getDefault(), feelsFormat, it) } ?: ""
    com.glasslauncher.data.model.WeatherDetail.WIND -> weather.windKmh?.let { String.format(java.util.Locale.getDefault(), windFormat, it) } ?: ""
    com.glasslauncher.data.model.WeatherDetail.NONE -> ""
}

/** How many rows a dragged app moves for a drag distance and row height (rounded to the nearest row). */
internal fun reorderSteps(offsetY: Float, rowPitchPx: Float): Int =
    if (rowPitchPx <= 0f) 0 else kotlin.math.round(offsetY / rowPitchPx).toInt()

@Composable
private fun HeaderWeatherBlock(
    weather: LiveWeatherInfo,
    settings: LauncherSettings,
    accentColor: Color,
    showRainIntensity: Boolean,
    alignment: Alignment.Horizontal,
    onWeatherClick: () -> Unit
) {
    val wIcon = when {
        weather.weatherCode in listOf(95, 96, 99) -> Icons.Rounded.Thunderstorm
        weather.isRaining -> Icons.Rounded.WaterDrop
        weather.weatherCode in listOf(3, 45, 48) -> Icons.Rounded.Cloud
        weather.isDay -> Icons.Rounded.WbSunny
        else -> Icons.Rounded.NightsStay
    }
    Column(
        horizontalAlignment = alignment,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onWeatherClick
            )
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = wIcon,
                contentDescription = weather.condition,
                tint = if (weather.isRaining) accentColor else Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "${weather.tempC}°",
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.95f),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Light,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.55f),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f
                    )
                )
            )
        }
        val subtitle = weatherExtraLabel(settings.weatherDetail, weather, stringResource(R.string.weather_feels_like_value), stringResource(R.string.weather_wind_value))
            ?: if (showRainIntensity) weather.rainIntensityLabel else weather.rainTimeLabel
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(1.dp))
            AnimatedContent(
                targetState = subtitle,
                transitionSpec = { fadeIn(tween(350)) togetherWith fadeOut(tween(250)) },
                label = "rainSubtitleCycle"
            ) { label ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WaterDrop,
                        contentDescription = null,
                        tint = if (weather.isRaining || weather.maxRainChanceNext6h >= 30) {
                            accentColor
                        } else {
                            Color.White.copy(alpha = 0.55f)
                        },
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = label,
                        style = TextStyle(
                            color = if (weather.isRaining || weather.maxRainChanceNext6h >= 30) {
                                accentColor.copy(alpha = 0.94f)
                            } else {
                                Color.White.copy(alpha = 0.72f)
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.6f),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 5f
                            )
                        )
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeTwoColumnTile(
    app: AppInfo,
    hasFolderItems: Boolean,
    hasNotification: Boolean,
    iconPackKey: String?,
    iconFilter: IconFilterStyle,
    iconShape: com.glasslauncher.data.model.IconShapeStyle,
    iconSizeDp: Int,
    labelSizeSp: Int,
    labelBold: Boolean = false,
    labelUppercase: Boolean = false,
    accentColor: Color,
    hapticsEnabled: Boolean,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onLaunch: (Float) -> Unit,
    onLongPress: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    var centerY by remember { mutableFloatStateOf(0f) }
    Row(
        modifier = modifier
            .onGloballyPositioned { centerY = it.positionInRoot().y + it.size.height * 0.5f }
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = { onLaunch(centerY) },
                onLongClick = {
                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    onLongPress(centerY)
                }
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SquircleAppIcon(
            app = app,
            iconPackKey = iconPackKey,
            loadIcon = loadIcon,
            size = iconSizeDp.dp,
            iconFilter = iconFilter,
            iconShape = iconShape,
            cachedIconProvider = cachedIconProvider,
            accent = accentColor
        )
        Text(
            text = if (labelUppercase) app.label.uppercase() else app.label,
            color = Color.White.copy(alpha = 0.94f),
            fontSize = labelSizeSp.sp,
            fontWeight = if (labelBold) FontWeight.Bold else FontWeight.Medium,
            letterSpacing = if (labelUppercase) 0.7.sp else 0.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (hasNotification) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
        } else if (hasFolderItems) {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.45f),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeIconDockCell(
    app: AppInfo,
    hasNotification: Boolean,
    iconPackKey: String?,
    iconFilter: IconFilterStyle,
    iconShape: com.glasslauncher.data.model.IconShapeStyle,
    iconSizeDp: Int,
    accentColor: Color,
    hapticsEnabled: Boolean,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onLaunch: (Float) -> Unit,
    onLongPress: (Float) -> Unit
) {
    val view = LocalView.current
    var centerY by remember { mutableFloatStateOf(0f) }
    Box(
        modifier = Modifier
            .onGloballyPositioned { centerY = it.positionInRoot().y + it.size.height * 0.5f }
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = { onLaunch(centerY) },
                onLongClick = {
                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    onLongPress(centerY)
                }
            )
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        SquircleAppIcon(
            app = app,
            iconPackKey = iconPackKey,
            loadIcon = loadIcon,
            size = iconSizeDp.dp,
            iconFilter = iconFilter,
            iconShape = iconShape,
            cachedIconProvider = cachedIconProvider,
            accent = accentColor
        )
        if (hasNotification) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
                    .border(1.dp, Color.Black.copy(alpha = 0.6f), CircleShape)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeTextOnlyRow(
    app: AppInfo,
    hasFolderItems: Boolean,
    inlineNotification: InlineNotificationInfo?,
    labelSizeSp: Int,
    labelBold: Boolean = false,
    labelUppercase: Boolean = false,
    alignment: com.glasslauncher.data.model.HomeAlignment,
    accentColor: Color,
    hapticsEnabled: Boolean,
    onLaunch: (Float) -> Unit,
    onLongPress: (Float) -> Unit
) {
    val view = LocalView.current
    var centerY by remember { mutableFloatStateOf(0f) }
    val colAlign = when (alignment) {
        com.glasslauncher.data.model.HomeAlignment.LEFT -> Alignment.Start
        com.glasslauncher.data.model.HomeAlignment.CENTER -> Alignment.CenterHorizontally
        com.glasslauncher.data.model.HomeAlignment.RIGHT -> Alignment.End
    }
    Column(
        horizontalAlignment = colAlign,
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { centerY = it.positionInRoot().y + it.size.height * 0.5f }
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = { onLaunch(centerY) },
                onLongClick = {
                    if (hapticsEnabled) view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    onLongPress(centerY)
                }
            )
            .padding(horizontal = 6.dp, vertical = 5.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (inlineNotification != null && alignment != com.glasslauncher.data.model.HomeAlignment.RIGHT) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(accentColor))
            }
            Text(
                text = if (labelUppercase) app.label.uppercase() else app.label,
                style = TextStyle(
                    color = Color.White.copy(alpha = 0.96f),
                    fontSize = labelSizeSp.sp,
                    fontWeight = if (labelBold) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = if (labelUppercase) 1.2.sp else (-0.3).sp,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.55f),
                        offset = Offset(0f, 2f),
                        blurRadius = 8f
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (inlineNotification != null && alignment == com.glasslauncher.data.model.HomeAlignment.RIGHT) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(accentColor))
            }
            if (hasFolderItems) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.45f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (inlineNotification != null) {
            Text(
                text = listOfNotNull(
                    inlineNotification.title.takeIf { it.isNotBlank() },
                    inlineNotification.text.takeIf { it.isNotBlank() }
                ).joinToString(" · "),
                color = Color.White.copy(alpha = 0.66f),
                fontSize = 11.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ThemeTargetDialog(onDismiss: () -> Unit, onSelect: (Boolean, Boolean) -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF171D27),
        titleContentColor = Color.White,
        title = { Text(stringResource(R.string.theme_target), fontSize = 19.sp) },
        text = {
            Column {
                listOf(
                    Triple(R.string.target_home, true, false),
                    Triple(R.string.target_lock, false, true),
                    Triple(R.string.target_both, true, true),
                    Triple(R.string.preview_keep_wallpaper, false, false)
                ).forEach { (label, home, lock) ->
                    Text(stringResource(label), color = Color.White, fontSize = 16.sp,
                        modifier = Modifier.fillMaxWidth().clickable { onSelect(home, lock) }.padding(vertical = 14.dp))
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel), color = Color.White)
            }
        }
    )
}
