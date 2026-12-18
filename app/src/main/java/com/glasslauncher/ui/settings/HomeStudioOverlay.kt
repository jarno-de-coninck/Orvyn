package com.glasslauncher.ui.settings

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.R
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.DateStyle
import com.glasslauncher.data.model.HomeAlignment
import com.glasslauncher.data.model.HomeLayoutStyle
import com.glasslauncher.data.model.IconColorMode
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconPackInfo
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.applyTo
import com.glasslauncher.data.repository.SavedTheme
import com.glasslauncher.data.repository.toVisualSnapshot
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.home.ClockFace
import com.glasslauncher.ui.home.SquircleAppIcon
import com.glasslauncher.ui.i18n.label
import com.glasslauncher.ui.theme.toFontFamily
import com.glasslauncher.ui.widgets.MediaStylePreview
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.min
import kotlin.math.roundToInt

enum class StudioTab(@StringRes val labelRes: Int, val icon: ImageVector) {
    LAYOUT(R.string.studio_tab_layout, Icons.Rounded.DashboardCustomize),
    CLOCK(R.string.studio_tab_clock, Icons.Rounded.Schedule),
    ICONS(R.string.studio_tab_icons, Icons.Rounded.Apps),
    FONT(R.string.studio_tab_font, Icons.Rounded.TextFields),
    GLASS(R.string.studio_tab_glass, Icons.Rounded.Palette),
    MEDIA(R.string.studio_tab_media, Icons.Rounded.MusicNote),
    THEMES(R.string.studio_tab_themes, Icons.Rounded.AutoAwesome)
}

private enum class StudioThemeFilter(@StringRes val labelRes: Int) {
    ALL(R.string.studio_filter_all),
    REALISTIC(R.string.studio_filter_realistic),
    SIGNATURE(R.string.studio_filter_signature),
    CLASSIC(R.string.studio_filter_classic)
}

private val REALISTIC_ARTWORKS = setOf(
    PresetArtwork.ALPINE_TWILIGHT,
    PresetArtwork.TOKYO_RAIN_BOKEH,
    PresetArtwork.GOLDEN_HOUR_COAST,
    PresetArtwork.MISTY_PINE_FOREST,
    PresetArtwork.VELVET_NORTHERN_SKY,
    PresetArtwork.SUNLIT_TRAVERTINE
)

private val SIGNATURE_ARTWORKS = setOf(
    PresetArtwork.FRUTIGER_AERO,
    PresetArtwork.LIQUID_MERCURY,
    PresetArtwork.HIGH_VOLTAGE,
    PresetArtwork.GALLERY_IMPASTO,
    PresetArtwork.SOFT_CLAY,
    PresetArtwork.SOLAR_DRIFT,
    PresetArtwork.JADE_CONTOURS,
    PresetArtwork.LUNAR_TIDE,
    PresetArtwork.CATHEDRAL_PRISM
)

private val STUDIO_ACCENT_SWATCHES = listOf(
    0xFF7DD3FCL,
    0xFF38BDF8L,
    0xFF60A5FAL,
    0xFFA78BFAL,
    0xFFF472B6L,
    0xFFFF4D94L,
    0xFFEF4444L,
    0xFFFB923CL,
    0xFFFBBF24L,
    0xFF9BBC0FL,
    0xFF34D399L,
    0xFFFFFFFFL
)

/**
 * Draws the user's real current Home wallpaper inside any preview tile:
 * instant override -> built-in art -> current wallpaper history file -> translucent backdrop.
 */
@Composable
fun BoxScope.LiveWallpaperBackdrop(
    settings: LauncherSettings,
    currentWallpaperFile: File? = null,
    artworkOverride: PresetArtwork? = null
) {
    val accent = Color(settings.palette.accentArgb)
    val path = settings.wallpaperFilePath
    val builtInArt = remember(path, artworkOverride) {
        artworkOverride ?: path?.takeIf { it.startsWith("__THEME__:") }
            ?.removePrefix("__THEME__:")
            ?.let { artName -> runCatching { PresetArtwork.valueOf(artName) }.getOrNull() }
    }
    if (builtInArt != null) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawPresetWallpaper(builtInArt, accent)
        }
    } else {
        val fileKey = currentWallpaperFile?.let { "${it.absolutePath}:${it.lastModified()}" } ?: path
        val photoState = remember(fileKey) { androidx.compose.runtime.mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
        val photo by photoState
        androidx.compose.runtime.LaunchedEffect(fileKey) {
            photoState.value = withContext(Dispatchers.IO) {
                val candidatePath = currentWallpaperFile?.takeIf { it.exists() }?.absolutePath
                    ?: path?.takeIf { !it.startsWith("__THEME__:") }
                candidatePath?.let { p ->
                    runCatching {
                        val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
                        BitmapFactory.decodeFile(p, opts)?.asImageBitmap()
                    }.getOrNull()
                }
            }
        }
        if (photo != null) {
            Image(
                bitmap = photo!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
        } else {
            // Sleek translucent dark glass so the user's real live wallpaper breathes through
            // behind Settings without fake circular orb gradients
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.24f),
                                Color.Black.copy(alpha = 0.42f)
                            )
                        )
                    )
            )
        }
    }
    if (settings.wallpaperDimAlpha > 0.005f) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color.Black.copy(alpha = settings.wallpaperDimAlpha.coerceIn(0f, 0.72f)))
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeStudioOverlay(
    settings: LauncherSettings,
    favorites: List<AppInfo>,
    currentWallpaperFile: File?,
    installedIconPacks: ImmutableList<IconPackInfo>,
    savedThemes: ImmutableList<SavedTheme>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    initialTab: StudioTab = StudioTab.LAYOUT,
    onApplyPreset: (LookPreset, Boolean) -> Unit,
    onApplySavedTheme: (SavedTheme) -> Unit,
    onSaveTheme: (String) -> Unit,
    onSetHomeLayoutStyle: (HomeLayoutStyle) -> Unit,
    onSetHomeAlignment: (HomeAlignment) -> Unit,
    onSetIconSizeDp: (Int) -> Unit,
    onSetAppLabelSizeSp: (Int) -> Unit,
    onSetAppLabelBold: (Boolean) -> Unit,
    onSetAppLabelUppercase: (Boolean) -> Unit,
    onSetAppListSpacingDp: (Int) -> Unit,
    onSetClockTopPaddingDp: (Int) -> Unit,
    onSetWidgetGapDp: (Int) -> Unit,
    onSetHomeTopSpacerDp: (Int) -> Unit,
    onResetLayoutSpacing: () -> Unit,
    onSetShowAppLabels: (Boolean) -> Unit,
    onSetClockStyle: (ClockStyle) -> Unit,
    onSetClockAlignment: (HomeAlignment) -> Unit,
    onSetClockBold: (Boolean) -> Unit,
    onSetClockSizeScale: (Float) -> Unit,
    onSetUse24HourClock: (Boolean) -> Unit,
    onSetDateStyle: (DateStyle) -> Unit,
    onSetShowDateInHeader: (Boolean) -> Unit,
    onSetShowWeatherInHeader: (Boolean) -> Unit,
    onSetDepthClockEnabled: (Boolean) -> Unit,
    onSetIconFilter: (IconFilterStyle) -> Unit,
    onSetIconShape: (IconShapeStyle) -> Unit,
    onSetIconBgAlpha: (Float) -> Unit,
    onSetIconGlyphScale: (Float) -> Unit,
    onSetIconColorMode: (IconColorMode) -> Unit,
    onSelectIconPack: (String?) -> Unit,
    onSelectFont: (LauncherFont) -> Unit,
    onSetAccentColor: (Long) -> Unit,
    onSetAutoWallpaperColors: (Boolean) -> Unit,
    onUpdateGlassStyle: (Float?, Float?, Float?, Float?, Int?) -> Unit,
    onSelectMediaStyle: (MediaPlayerStyle) -> Unit,
    onSetMediaCardBackground: (Boolean) -> Unit,
    onSetHideMediaWhenIdle: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var includeWallpaper by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }
    var themeFilter by remember { mutableStateOf(StudioThemeFilter.ALL) }
    var isSavingTheme by remember { mutableStateOf(false) }
    var saveThemeName by remember { mutableStateOf("") }
    var saveConfirmed by remember { mutableStateOf(false) }
    var instantArtwork by remember { mutableStateOf<PresetArtwork?>(null) }
    var rootOriginInWindow by remember { mutableStateOf(Offset.Zero) }
    var previewCutoutRect by remember { mutableStateOf<Rect?>(null) }

    LaunchedEffect(currentWallpaperFile?.absolutePath, currentWallpaperFile?.lastModified()) {
        instantArtwork = null
    }

    val accent = Color(settings.palette.accentArgb)
    val tint = Color(settings.palette.tintArgb)
    val sampleApp = favorites.firstOrNull()
    val glassSheetColor = lerp(Color(0xFF0E121B), tint, 0.36f)
        .copy(alpha = (settings.glassTintAlpha + 0.56f).coerceIn(0.64f, 0.84f))
    val glassRimBrush = Brush.linearGradient(
        listOf(
            Color.White.copy(alpha = (settings.specularBorderAlpha * 0.68f).coerceIn(0.20f, 0.65f)),
            Color.White.copy(alpha = 0.08f),
            accent.copy(alpha = 0.28f)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { coords ->
                rootOriginInWindow = coords.positionInRoot()
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        // Translucent themed Orvyn scrim with a true transparent BlendMode.Clear cutout over the phone preview
        // so the user's REAL live Android wallpaper (animated or static) shines right through!
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            drawRect(lerp(Color(0xFF090C14), tint, 0.26f).copy(alpha = 0.74f))
            val cutout = previewCutoutRect
            if (cutout != null && instantArtwork == null) {
                val corner = 26.dp.toPx()
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = cutout.topLeft,
                    size = cutout.size,
                    cornerRadius = CornerRadius(corner, corner),
                    blendMode = BlendMode.Clear
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Header Bar - left block uses weight(1f) + ellipsis so Save & Done ALWAYS fit cleanly on 360dp!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(0.7.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.studio_title),
                            color = Color.White,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.studio_subtitle),
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isSavingTheme) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.12f))
                            .border(0.8.dp, if (isSavingTheme) accent else Color.White.copy(alpha = 0.16f), CircleShape)
                            .clickable {
                                isSavingTheme = !isSavingTheme
                                saveConfirmed = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (saveConfirmed) Icons.Rounded.Check else Icons.Rounded.BookmarkAdd,
                            contentDescription = stringResource(R.string.themes_save_current),
                            tint = if (saveConfirmed || isSavingTheme) accent else Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.92f))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 13.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.action_done),
                            color = Color(0xFF0A0C12),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Inline Save-As-Theme glass pill bar
            AnimatedVisibility(visible = isSavingTheme) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(glassSheetColor)
                        .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (saveThemeName.isEmpty()) {
                            Text(
                                text = stringResource(R.string.themes_name_hint),
                                color = Color.White.copy(alpha = 0.48f),
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = saveThemeName,
                            onValueChange = { saveThemeName = it },
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                            cursorBrush = SolidColor(accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Text(
                        text = stringResource(R.string.action_save),
                        color = Color(0xFF0A0C12),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        softWrap = false,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(accent)
                            .clickable {
                                val trimmed = saveThemeName.trim()
                                if (trimmed.isNotEmpty()) {
                                    onSaveTheme(trimmed)
                                    saveThemeName = ""
                                    isSavingTheme = false
                                    saveConfirmed = true
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            // Pinned Interactive 1:1 True-Scale Live Home Preview (Top ~46% - slightly smaller on Themes tab so the 2-column theme grid breathes!)
            val previewWeight = if (activeTab == StudioTab.THEMES) 0.39f else 0.47f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(previewWeight)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                TrueScaleLivePhonePreview(
                    settings = settings,
                    favorites = favorites,
                    artworkOverride = instantArtwork,
                    activeTab = activeTab,
                    cachedIconProvider = cachedIconProvider,
                    loadIcon = loadIcon,
                    onBoundsInRoot = { topLeftInRoot, sizePx ->
                        val localTopLeft = Offset(
                            topLeftInRoot.x - rootOriginInWindow.x,
                            topLeftInRoot.y - rootOriginInWindow.y
                        )
                        previewCutoutRect = Rect(localTopLeft, sizePx)
                    },
                    onTapZone = { tab -> activeTab = tab }
                )
            }

            // Bottom Orvyn Liquid Glass Sheet (matches LauncherSettingsSheet & WidgetManagerSheet!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - previewWeight)
                    .padding(start = 10.dp, end = 10.dp, top = 4.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(glassSheetColor)
                    .border(1.dp, glassRimBrush, RoundedCornerShape(28.dp))
            ) {
                // Horizontal Category Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StudioTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.07f))
                                .border(
                                    0.9.dp,
                                    if (selected) accent.copy(alpha = 0.80f) else Color.White.copy(alpha = 0.11f),
                                    CircleShape
                                )
                                .clickable { activeTab = tab }
                                .padding(horizontal = 11.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) accent else Color.White.copy(alpha = 0.72f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(tab.labelRes),
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                fontSize = 11.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                // Active Tab Controls inside Orvyn-style translucent section cards
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.fillMaxSize(),
                    label = "studioTabContent"
                ) { tab ->
                    if (tab == StudioTab.THEMES) {
                        val filteredPresets = remember(themeFilter) {
                            when (themeFilter) {
                                StudioThemeFilter.ALL -> LOOK_PRESETS
                                StudioThemeFilter.REALISTIC -> LOOK_PRESETS.filter { it.artwork in REALISTIC_ARTWORKS }
                                StudioThemeFilter.SIGNATURE -> LOOK_PRESETS.filter { it.artwork in SIGNATURE_ARTWORKS }
                                StudioThemeFilter.CLASSIC -> LOOK_PRESETS.filter { it.artwork !in REALISTIC_ARTWORKS && it.artwork !in SIGNATURE_ARTWORKS }
                            }
                        }
                        val presetRows = remember(filteredPresets) { filteredPresets.chunked(2) }
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 0.dp, bottom = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item(key = "theme_filters") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StudioThemeFilter.entries.forEach { filter ->
                                        val selected = themeFilter == filter
                                        Text(
                                            text = stringResource(filter.labelRes),
                                            color = if (selected) Color(0xFF0A0C12) else Color.White.copy(alpha = 0.82f),
                                            fontSize = 11.5.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            softWrap = false,
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (selected) accent else Color.White.copy(alpha = 0.08f))
                                                .clickable { themeFilter = filter }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                            if (themeFilter == StudioThemeFilter.ALL) {
                                item(key = "saved_themes_card") {
                                    StudioGlassCard(stringResource(R.string.themes_yours)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(13.dp))
                                                .background(accent.copy(alpha = 0.16f))
                                                .border(0.9.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(13.dp))
                                                .clickable {
                                                    isSavingTheme = true
                                                    saveConfirmed = false
                                                }
                                                .padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.BookmarkAdd,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(7.dp))
                                            Text(
                                                text = stringResource(R.string.themes_save_current),
                                                color = Color.White,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (savedThemes.isNotEmpty()) {
                                            LazyRow(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                contentPadding = PaddingValues(end = 4.dp)
                                            ) {
                                                items(savedThemes, key = { it.id }) { saved ->
                                                    val savedAccent = Color(saved.paletteAccentArgb)
                                                    val savedPreviewSettings = remember(settings, saved) {
                                                        saved.toVisualSnapshot().applyTo(settings, visualOnly = true)
                                                    }
                                                    val savedArt = remember(saved.wallpaperPath) {
                                                        saved.wallpaperPath?.takeIf { it.startsWith("__THEME__:") }
                                                            ?.removePrefix("__THEME__:")
                                                            ?.let { artName -> runCatching { PresetArtwork.valueOf(artName) }.getOrNull() }
                                                    }
                                                    val savedFile = remember(saved.wallpaperPath) {
                                                        saved.wallpaperPath?.takeIf { !it.startsWith("__THEME__:") }?.let { File(it) }
                                                    }
                                                    Column(
                                                        modifier = Modifier
                                                            .width(126.dp)
                                                            .clip(RoundedCornerShape(15.dp))
                                                            .background(Color.White.copy(alpha = 0.06f))
                                                            .border(0.9.dp, savedAccent.copy(alpha = 0.48f), RoundedCornerShape(15.dp))
                                                            .clickable {
                                                                instantArtwork = savedArt
                                                                onApplySavedTheme(saved)
                                                            }
                                                            .padding(7.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(100.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                        ) {
                                                            ScaledToFit(designWidth = 360.dp, modifier = Modifier.fillMaxWidth()) {
                                                                MiniHome(
                                                                    settings = savedPreviewSettings,
                                                                    previewApps = favorites.take(4),
                                                                    loadIcon = loadIcon,
                                                                    cachedIconProvider = cachedIconProvider,
                                                                    parts = MiniHomeParts(media = false),
                                                                    maxApps = 3,
                                                                    background = {
                                                                        LiveWallpaperBackdrop(
                                                                            settings = savedPreviewSettings,
                                                                            currentWallpaperFile = savedFile,
                                                                            artworkOverride = savedArt
                                                                        )
                                                                    }
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = saved.name,
                                                            color = Color.White,
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            item(key = "builtin_wallpaper") {
                                StudioSwitch(stringResource(R.string.preview_include_wallpaper), includeWallpaper, accent) {
                                    includeWallpaper = it
                                }
                            }
                            items(presetRows, key = { it.first().name }) { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { preset ->
                                        val previewSettings = remember(settings, preset) { preset.applyTo(settings) }
                                        val active = instantArtwork?.let { it == preset.artwork }
                                            ?: (settings == previewSettings)
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(if (active) preset.accentColor.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f))
                                                .border(
                                                    if (active) 1.4.dp else 0.7.dp,
                                                    if (active) preset.accentColor else Color.White.copy(alpha = 0.12f),
                                                    RoundedCornerShape(16.dp)
                                                )
                                                .clickable {
                                                    instantArtwork = preset.artwork.takeIf { includeWallpaper }
                                                    onApplyPreset(preset, includeWallpaper)
                                                }
                                                .padding(7.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(106.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                            ) {
                                                ScaledToFit(designWidth = 360.dp, modifier = Modifier.fillMaxWidth()) {
                                                    MiniHome(
                                                        settings = previewSettings,
                                                        previewApps = favorites.take(4),
                                                        loadIcon = loadIcon,
                                                        cachedIconProvider = cachedIconProvider,
                                                        parts = MiniHomeParts(media = false),
                                                        maxApps = 3,
                                                        background = {
                                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                                drawPresetWallpaper(preset.artwork, preset.accentColor)
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.padding(horizontal = 2.dp)) {
                                                Text(
                                                    text = preset.name,
                                                    color = Color.White,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = stringResource(preset.taglineRes),
                                                    color = Color.White.copy(alpha = 0.58f),
                                                    fontSize = 10.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 12.dp, end = 12.dp, top = 0.dp, bottom = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        when (tab) {
                            StudioTab.LAYOUT -> {
                                StudioGlassCard(stringResource(R.string.layout_style_title)) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(end = 4.dp)
                                    ) {
                                        items(HomeLayoutStyle.entries) { style ->
                                            StudioLayoutStyleTile(
                                                style = style,
                                                selected = settings.homeLayoutStyle == style,
                                                accent = accent,
                                                onClick = { onSetHomeLayoutStyle(style) }
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HomeAlignment.entries.forEach { align ->
                                            StudioSegmentButton(
                                                label = align.label,
                                                selected = settings.homeAlignment == align,
                                                accent = accent,
                                                onClick = { onSetHomeAlignment(align) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                                StudioGlassCard(stringResource(R.string.layout_spacing)) {
                                    StudioSlider(
                                        label = stringResource(R.string.studio_clock_top_pad),
                                        valueText = stringResource(R.string.dp_value, settings.clockTopPaddingDp),
                                        value = settings.clockTopPaddingDp.toFloat(),
                                        range = 0f..140f,
                                        accent = accent,
                                        onValueChange = { onSetClockTopPaddingDp(it.roundToInt()) }
                                    )
                                    StudioSlider(
                                        label = stringResource(R.string.studio_widget_gap),
                                        valueText = stringResource(R.string.dp_value, settings.widgetGapDp),
                                        value = settings.widgetGapDp.toFloat(),
                                        range = 0f..96f,
                                        accent = accent,
                                        onValueChange = { onSetWidgetGapDp(it.roundToInt()) }
                                    )
                                    StudioSlider(
                                        label = stringResource(R.string.studio_apps_gap),
                                        valueText = stringResource(R.string.dp_plus_value, settings.homeTopSpacerDp),
                                        value = settings.homeTopSpacerDp.toFloat(),
                                        range = 0f..140f,
                                        accent = accent,
                                        onValueChange = { onSetHomeTopSpacerDp(it.roundToInt()) }
                                    )
                                    StudioSlider(
                                        label = stringResource(R.string.layout_row_spacing),
                                        valueText = stringResource(R.string.dp_value, settings.appListSpacingDp),
                                        value = settings.appListSpacingDp.toFloat(),
                                        range = 0f..14f,
                                        accent = accent,
                                        onValueChange = { onSetAppListSpacingDp(it.roundToInt()) }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .border(0.7.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(11.dp))
                                            .clickable(onClick = onResetLayoutSpacing)
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = stringResource(R.string.studio_reset_spacing),
                                            color = Color.White.copy(alpha = 0.86f),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                                StudioGlassCard(stringResource(R.string.layout_app_list)) {
                                    StudioSlider(
                                        label = stringResource(R.string.layout_icon_size),
                                        valueText = stringResource(R.string.dp_value, settings.iconSizeDp),
                                        value = settings.iconSizeDp.toFloat(),
                                        range = 28f..48f,
                                        accent = accent,
                                        onValueChange = { onSetIconSizeDp(it.roundToInt()) }
                                    )
                                    StudioSlider(
                                        label = stringResource(R.string.layout_name_size),
                                        valueText = stringResource(R.string.sp_value, settings.appLabelSizeSp),
                                        value = settings.appLabelSizeSp.toFloat(),
                                        range = 12f..20f,
                                        accent = accent,
                                        onValueChange = { onSetAppLabelSizeSp(it.roundToInt()) }
                                    )
                                    StudioSwitch(stringResource(R.string.layout_app_names), settings.showAppLabels, accent, onSetShowAppLabels)
                                    if (settings.showAppLabels || settings.homeLayoutStyle == HomeLayoutStyle.TEXT_ONLY) {
                                        StudioSwitch(stringResource(R.string.layout_label_bold), settings.appLabelBold, accent, onSetAppLabelBold)
                                        StudioSwitch(stringResource(R.string.layout_label_caps), settings.appLabelUppercase, accent, onSetAppLabelUppercase)
                                    }
                                }
                            }

                            StudioTab.CLOCK -> {
                                StudioGlassCard(stringResource(R.string.clock_style_title)) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(end = 4.dp)
                                    ) {
                                        items(ClockStyle.entries) { style ->
                                            val selected = settings.clockStyle == style
                                            Column(
                                                modifier = Modifier
                                                    .width(100.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                                                    .border(
                                                        if (selected) 1.3.dp else 0.7.dp,
                                                        if (selected) accent else Color.White.copy(alpha = 0.12f),
                                                        RoundedCornerShape(14.dp)
                                                    )
                                                    .clickable { onSetClockStyle(style) }
                                                    .padding(vertical = 9.dp, horizontal = 8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Box(modifier = Modifier.height(32.dp), contentAlignment = Alignment.Center) {
                                                    if (style == ClockStyle.HIDDEN) {
                                                        Text("-", color = Color.White.copy(alpha = 0.45f), fontSize = 18.sp)
                                                    } else {
                                                        ClockFace(
                                                            style = style,
                                                            hour = 9,
                                                            minute = 41,
                                                            use24h = settings.use24HourClock,
                                                            accent = accent,
                                                            fontFamily = settings.font.toFontFamily(),
                                                            baseSizeSp = if (style == ClockStyle.WORDS) 12.5f else if (style == ClockStyle.STACKED_VERTICAL) 13.5f else 19f,
                                                            bold = settings.clockBold
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = style.label,
                                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.76f),
                                                    fontSize = 10.5.sp,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HomeAlignment.entries.forEach { align ->
                                            StudioSegmentButton(
                                                label = align.label,
                                                selected = settings.clockAlignment == align,
                                                accent = accent,
                                                onClick = { onSetClockAlignment(align) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    StudioSlider(
                                        label = stringResource(R.string.clock_size),
                                        valueText = stringResource(R.string.percent_value, (settings.clockSizeScale * 100).roundToInt()),
                                        value = settings.clockSizeScale,
                                        range = 0.75f..1.85f,
                                        accent = accent,
                                        onValueChange = onSetClockSizeScale
                                    )
                                }
                                StudioGlassCard(stringResource(R.string.date_title)) {
                                    StudioSwitch(stringResource(R.string.clock_bold), settings.clockBold, accent, onSetClockBold)
                                    StudioSwitch(stringResource(R.string.clock_24h), settings.use24HourClock, accent, onSetUse24HourClock)
                                    StudioSwitch(stringResource(R.string.clock_depth), settings.depthClockEnabled, accent, onSetDepthClockEnabled)
                                    StudioSwitch(stringResource(R.string.date_show), settings.showDateInHeader, accent, onSetShowDateInHeader)
                                    StudioSwitch(stringResource(R.string.weather_show), settings.showWeatherInHeader, accent, onSetShowWeatherInHeader)
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        DateStyle.entries.forEach { dateStyle ->
                                            val selected = settings.dateStyle == dateStyle
                                            Text(
                                                text = dateStyle.label,
                                                color = if (selected) Color(0xFF0A0C12) else Color.White.copy(alpha = 0.84f),
                                                fontSize = 11.5.sp,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(if (selected) accent else Color.White.copy(alpha = 0.08f))
                                                    .clickable { onSetDateStyle(dateStyle) }
                                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            StudioTab.ICONS -> {
                                StudioGlassCard(stringResource(R.string.icons_style)) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(end = 4.dp)
                                    ) {
                                        items(IconFilterStyle.entries) { filter ->
                                            val selected = settings.iconFilterStyle == filter && settings.iconPackPackage == null
                                            Column(
                                                modifier = Modifier
                                                    .width(96.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                                                    .border(
                                                        if (selected) 1.3.dp else 0.7.dp,
                                                        if (selected) accent else Color.White.copy(alpha = 0.12f),
                                                        RoundedCornerShape(14.dp)
                                                    )
                                                    .clickable {
                                                        onSelectIconPack(null)
                                                        onSetIconFilter(filter)
                                                    }
                                                    .padding(vertical = 9.dp, horizontal = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (sampleApp != null) {
                                                    SquircleAppIcon(
                                                        app = sampleApp,
                                                        iconPackKey = null,
                                                        loadIcon = loadIcon,
                                                        size = 38.dp,
                                                        iconFilter = filter,
                                                        iconShape = settings.iconShape,
                                                        cachedIconProvider = cachedIconProvider,
                                                        accent = accent,
                                                        bgAlpha = settings.iconBgAlpha,
                                                        glyphScale = settings.iconGlyphScale,
                                                        colorMode = settings.iconColorMode
                                                    )
                                                }
                                                Text(
                                                    text = filter.label,
                                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                                    fontSize = 10.sp,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        contentPadding = PaddingValues(end = 4.dp)
                                    ) {
                                        items(IconShapeStyle.entries) { shape ->
                                            val selected = settings.iconShape == shape
                                            Column(
                                                modifier = Modifier
                                                    .width(80.dp)
                                                    .clip(RoundedCornerShape(13.dp))
                                                    .background(if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                                                    .border(
                                                        if (selected) 1.3.dp else 0.7.dp,
                                                        if (selected) accent else Color.White.copy(alpha = 0.12f),
                                                        RoundedCornerShape(13.dp)
                                                    )
                                                    .clickable { onSetIconShape(shape) }
                                                    .padding(vertical = 8.dp, horizontal = 5.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                if (sampleApp != null) {
                                                    SquircleAppIcon(
                                                        app = sampleApp,
                                                        iconPackKey = settings.iconPackPackage,
                                                        loadIcon = loadIcon,
                                                        size = 32.dp,
                                                        iconFilter = settings.iconFilterStyle,
                                                        iconShape = shape,
                                                        cachedIconProvider = cachedIconProvider,
                                                        accent = accent
                                                    )
                                                }
                                                Text(
                                                    text = shape.label,
                                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
                                                    fontSize = 9.5.sp,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                StudioGlassCard(stringResource(R.string.icons_fine_tune)) {
                                    Text(
                                        text = stringResource(R.string.icons_symbol_color),
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 11.5.sp
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        IconColorMode.entries.forEach { mode ->
                                            StudioSegmentButton(
                                                label = mode.label,
                                                selected = settings.iconColorMode == mode,
                                                accent = accent,
                                                onClick = { onSetIconColorMode(mode) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                    StudioSlider(
                                        label = stringResource(R.string.icons_tile_opacity),
                                        valueText = stringResource(R.string.percent_value, (settings.iconBgAlpha * 100).roundToInt()),
                                        value = settings.iconBgAlpha,
                                        range = 0.20f..1.0f,
                                        accent = accent,
                                        onValueChange = onSetIconBgAlpha
                                    )
                                    StudioSlider(
                                        label = stringResource(R.string.icons_symbol_size),
                                        valueText = stringResource(R.string.percent_value, (settings.iconGlyphScale * 100).roundToInt()),
                                        value = settings.iconGlyphScale,
                                        range = 0.70f..1.25f,
                                        accent = accent,
                                        onValueChange = onSetIconGlyphScale
                                    )
                                }

                                if (installedIconPacks.isNotEmpty()) {
                                    StudioGlassCard(stringResource(R.string.summary_icon_pack)) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            val builtInSelected = settings.iconPackPackage == null
                                            Text(
                                                text = stringResource(R.string.icons_pack_none),
                                                color = if (builtInSelected) Color(0xFF0A0C12) else Color.White.copy(alpha = 0.85f),
                                                fontSize = 11.5.sp,
                                                fontWeight = if (builtInSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(if (builtInSelected) accent else Color.White.copy(alpha = 0.08f))
                                                    .clickable { onSelectIconPack(null) }
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                            installedIconPacks.forEach { pack ->
                                                val selected = settings.iconPackPackage == pack.packageName
                                                Text(
                                                    text = pack.label,
                                                    color = if (selected) Color(0xFF0A0C12) else Color.White.copy(alpha = 0.85f),
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    modifier = Modifier
                                                        .clip(CircleShape)
                                                        .background(if (selected) accent else Color.White.copy(alpha = 0.08f))
                                                        .clickable { onSelectIconPack(pack.packageName) }
                                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            StudioTab.FONT -> {
                                StudioGlassCard(stringResource(R.string.icons_font)) {
                                    LauncherFont.entries.chunked(2).forEach { pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            pair.forEach { fontOption ->
                                                val selected = settings.font == fontOption
                                                Column(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                                                        .border(
                                                            if (selected) 1.3.dp else 0.7.dp,
                                                            if (selected) accent else Color.White.copy(alpha = 0.12f),
                                                            RoundedCornerShape(14.dp)
                                                        )
                                                        .clickable { onSelectFont(fontOption) }
                                                        .padding(vertical = 11.dp, horizontal = 8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = "09:41 · Aa",
                                                        fontFamily = fontOption.toFontFamily(),
                                                        fontSize = 17.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = Color.White,
                                                        maxLines = 1
                                                    )
                                                    Text(
                                                        text = fontOption.label,
                                                        fontSize = 11.sp,
                                                        color = if (selected) accent else Color.White.copy(alpha = 0.70f),
                                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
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

                            StudioTab.GLASS -> {
                                StudioGlassCard(stringResource(R.string.glass_accent)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        STUDIO_ACCENT_SWATCHES.forEach { argb ->
                                            val selected = !settings.autoWallpaperColors && settings.palette.accentArgb == argb
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(argb))
                                                    .border(
                                                        width = if (selected) 2.5.dp else 1.dp,
                                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.25f),
                                                        shape = CircleShape
                                                    )
                                                    .clickable {
                                                        onSetAutoWallpaperColors(false)
                                                        onSetAccentColor(argb)
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (selected) {
                                                    Icon(Icons.Rounded.Check, null, tint = Color(0xFF0A0C12), modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    }
                                    StudioSwitch(stringResource(R.string.glass_match_wallpaper), settings.autoWallpaperColors, accent, onSetAutoWallpaperColors)
                                }
                                StudioGlassCard(stringResource(R.string.glass_glass)) {
                                    StudioSlider(
                                        label = stringResource(R.string.wall_dim),
                                        valueText = stringResource(R.string.percent_value, (settings.wallpaperDimAlpha * 100).roundToInt()),
                                        value = settings.wallpaperDimAlpha,
                                        range = 0f..0.72f,
                                        accent = accent,
                                        onValueChange = { onUpdateGlassStyle(null, null, null, it, null) }
                                    )
                                    StudioSlider(
                                        label = stringResource(R.string.glass_blur),
                                        valueText = stringResource(R.string.dp_value, settings.glassBlurRadiusDp.roundToInt()),
                                        value = settings.glassBlurRadiusDp,
                                        range = 0f..28f,
                                        accent = accent,
                                        onValueChange = { onUpdateGlassStyle(it, null, null, null, null) }
                                    )
                                    StudioSlider(
                                        label = stringResource(R.string.glass_tint),
                                        valueText = stringResource(R.string.percent_value, (settings.glassTintAlpha * 100).roundToInt()),
                                        value = settings.glassTintAlpha,
                                        range = 0.02f..0.36f,
                                        accent = accent,
                                        onValueChange = { onUpdateGlassStyle(null, it, null, null, null) }
                                    )
                                    StudioSlider(
                                        label = stringResource(R.string.glass_rim),
                                        valueText = stringResource(R.string.percent_value, (settings.specularBorderAlpha * 100).roundToInt()),
                                        value = settings.specularBorderAlpha,
                                        range = 0.08f..0.95f,
                                        accent = accent,
                                        onValueChange = { onUpdateGlassStyle(null, null, it, null, null) }
                                    )
                                }
                            }

                            StudioTab.MEDIA -> {
                                StudioGlassCard(stringResource(R.string.widgets_music_player)) {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        contentPadding = PaddingValues(end = 4.dp)
                                    ) {
                                        items(MediaPlayerStyle.entries) { style ->
                                            val selected = settings.mediaPlayerStyle == style
                                            Column(
                                                modifier = Modifier
                                                    .width(168.dp)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                                                    .border(
                                                        if (selected) 1.3.dp else 0.7.dp,
                                                        if (selected) accent else Color.White.copy(alpha = 0.12f),
                                                        RoundedCornerShape(16.dp)
                                                    )
                                                    .clickable { onSelectMediaStyle(style) }
                                                    .padding(9.dp),
                                                verticalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                ScaledToFit(designWidth = 360.dp, modifier = Modifier.fillMaxWidth()) {
                                                    MiniHome(
                                                        settings = settings.copy(mediaPlayerStyle = style),
                                                        previewApps = favorites.take(4),
                                                        loadIcon = loadIcon,
                                                        cachedIconProvider = cachedIconProvider,
                                                        parts = MiniHomeParts(clock = false, apps = false),
                                                        background = { LiveWallpaperBackdrop(settings, currentWallpaperFile, instantArtwork) }
                                                    )
                                                }
                                                Text(
                                                    text = style.label,
                                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.80f),
                                                    fontSize = 11.sp,
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    StudioSwitch(stringResource(R.string.widgets_glass_card), settings.mediaCardBackground, accent, onSetMediaCardBackground)
                                    StudioSwitch(stringResource(R.string.widgets_hide_idle), settings.hideMediaWhenIdle, accent, onSetHideMediaWhenIdle)
                                }
                            }

                            StudioTab.THEMES -> Unit
                        }
                    }
                    }
                }
            }
        }
    }
}

/**
 * Renders an exact 1:1 logical-resolution replica of the user's actual phone Home screen
 * directly over the live transparent wallpaper cutout.
 */
@Composable
private fun TrueScaleLivePhonePreview(
    settings: LauncherSettings,
    favorites: List<AppInfo>,
    artworkOverride: PresetArtwork?,
    activeTab: StudioTab,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onBoundsInRoot: (Offset, Size) -> Unit,
    onTapZone: (StudioTab) -> Unit
) {
    val config = LocalConfiguration.current
    val density = LocalDensity.current
    val fullWidthDp = config.screenWidthDp.coerceAtLeast(360).dp
    val fullHeightDp = config.screenHeightDp.coerceAtLeast(760).dp
    val phoneAspect = (fullWidthDp.value / fullHeightDp.value).coerceIn(0.42f, 0.56f)

    val accent = Color(settings.palette.accentArgb)
    val tint = Color(settings.palette.tintArgb)
    val fontFamily = settings.font.toFontFamily()
    val shadow = Shadow(Color.Black.copy(alpha = 0.50f), Offset(0f, 3f), 10f)
    val labelWeight = if (settings.appLabelBold) FontWeight.SemiBold else FontWeight.Normal

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxHeight()
            .aspectRatio(phoneAspect)
            .onGloballyPositioned { coords ->
                onBoundsInRoot(
                    coords.positionInRoot(),
                    Size(coords.size.width.toFloat(), coords.size.height.toFloat())
                )
            }
            .clip(RoundedCornerShape(26.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = settings.specularBorderAlpha.coerceIn(0.24f, 0.85f)),
                        Color.White.copy(alpha = 0.10f),
                        accent.copy(alpha = 0.55f)
                    )
                ),
                shape = RoundedCornerShape(26.dp)
            )
    ) {
        val fullWidthPx = with(density) { fullWidthDp.roundToPx() }
        val fullHeightPx = with(density) { fullHeightDp.roundToPx() }
        val boxWidthPx = constraints.maxWidth.coerceAtLeast(1)
        val boxHeightPx = constraints.maxHeight.coerceAtLeast(1)
        val scale = min(boxWidthPx.toFloat() / fullWidthPx, boxHeightPx.toFloat() / fullHeightPx)

        if (artworkOverride != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawPresetWallpaper(artworkOverride, accent)
            }
        }

        Layout(
            modifier = Modifier.fillMaxSize(),
            content = {
                val clockAlign = when (settings.clockAlignment) {
                    HomeAlignment.LEFT -> Alignment.Start
                    HomeAlignment.CENTER -> Alignment.CenterHorizontally
                    HomeAlignment.RIGHT -> Alignment.End
                }
                val appAlign = when (settings.homeAlignment) {
                    HomeAlignment.LEFT -> Alignment.Start
                    HomeAlignment.CENTER -> Alignment.CenterHorizontally
                    HomeAlignment.RIGHT -> Alignment.End
                }
                val clockScale = settings.clockSizeScale.coerceIn(0.75f, 1.85f)
                fun formatLabel(raw: String): String = if (settings.appLabelUppercase) raw.uppercase() else raw

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp, end = 34.dp, top = 14.dp, bottom = 24.dp)
                ) {
                    if (settings.showStatusBar) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("09:41", color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp, fontFamily = fontFamily)
                            Text("5G · 92%", color = Color.White.copy(alpha = 0.74f), fontSize = 13.sp, fontFamily = fontFamily)
                        }
                    } else {
                        Spacer(Modifier.height(14.dp))
                    }

                    Spacer(Modifier.height(settings.clockTopPaddingDp.coerceAtLeast(0).dp))

                    val clockFocused = activeTab == StudioTab.CLOCK
                    Column(
                        horizontalAlignment = clockAlign,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (clockFocused) 2.5.dp else 0.dp,
                                color = if (clockFocused) accent.copy(alpha = 0.78f) else Color.Transparent,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { onTapZone(StudioTab.CLOCK) }
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    ) {
                        if (settings.clockAlignment == HomeAlignment.LEFT && settings.showWeatherInHeader) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                if (settings.clockStyle != ClockStyle.HIDDEN) {
                                    ClockFace(
                                        style = settings.clockStyle,
                                        hour = 9,
                                        minute = 41,
                                        use24h = settings.use24HourClock,
                                        accent = accent,
                                        fontFamily = fontFamily,
                                        baseSizeSp = 48f * clockScale,
                                        shadow = shadow,
                                        bold = settings.clockBold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(Icons.Rounded.Cloud, null, tint = Color.White.copy(alpha = 0.90f), modifier = Modifier.size(18.dp))
                                        Text("14°", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Light, fontFamily = fontFamily)
                                    }
                                    Text(stringResource(R.string.rain_at, "15:00"), color = accent, fontSize = 12.sp, fontFamily = fontFamily)
                                }
                            }
                            if (settings.showDateInHeader) {
                                Spacer(Modifier.height(4.dp))
                                Text(settings.dateStyle.label, color = Color.White.copy(alpha = 0.88f), fontSize = 14.sp, fontFamily = fontFamily)
                            }
                        } else {
                            if (settings.clockStyle != ClockStyle.HIDDEN) {
                                ClockFace(
                                    style = settings.clockStyle,
                                    hour = 9,
                                    minute = 41,
                                    use24h = settings.use24HourClock,
                                    accent = accent,
                                    fontFamily = fontFamily,
                                    baseSizeSp = 48f * clockScale,
                                    shadow = shadow,
                                    bold = settings.clockBold
                                )
                            }
                            if (settings.showDateInHeader || settings.showWeatherInHeader) {
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (settings.showDateInHeader) {
                                        Text(settings.dateStyle.label, color = Color.White.copy(alpha = 0.88f), fontSize = 14.sp, fontFamily = fontFamily)
                                    }
                                    if (settings.showWeatherInHeader) {
                                        Icon(Icons.Rounded.Cloud, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(15.dp))
                                        Text("14°", color = Color.White.copy(alpha = 0.92f), fontSize = 15.sp, fontFamily = fontFamily)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(settings.widgetGapDp.coerceAtLeast(8).dp))

                    val mediaFocused = activeTab == StudioTab.MEDIA
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .border(
                                width = if (mediaFocused) 2.5.dp else 0.dp,
                                color = if (mediaFocused) accent.copy(alpha = 0.78f) else Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { onTapZone(StudioTab.MEDIA) }
                            .padding(2.dp)
                    ) {
                        MediaStylePreview(
                            style = settings.mediaPlayerStyle,
                            showCard = settings.mediaCardBackground,
                            accentColor = accent,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(Modifier.height((18 + settings.homeTopSpacerDp).dp))

                    val appsFocused = activeTab == StudioTab.LAYOUT || activeTab == StudioTab.ICONS
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (appsFocused) 2.5.dp else 0.dp,
                                color = if (appsFocused) accent.copy(alpha = 0.75f) else Color.Transparent,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable {
                                onTapZone(if (activeTab == StudioTab.LAYOUT) StudioTab.ICONS else StudioTab.LAYOUT)
                            }
                            .padding(4.dp)
                    ) {
                        when (settings.homeLayoutStyle) {
                            HomeLayoutStyle.TWO_COLUMN -> {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy((settings.appListSpacingDp + 4).dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    favorites.chunked(2).forEach { pair ->
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            pair.forEach { app ->
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .background(tint.copy(alpha = (settings.glassTintAlpha + 0.12f).coerceAtMost(0.45f)))
                                                        .border(0.8.dp, Color.White.copy(alpha = settings.specularBorderAlpha * 0.42f), RoundedCornerShape(16.dp))
                                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                                ) {
                                                    SquircleAppIcon(
                                                        app = app,
                                                        iconPackKey = settings.iconPackPackage,
                                                        loadIcon = loadIcon,
                                                        size = (settings.iconSizeDp - 2).coerceIn(28, 44).dp,
                                                        iconFilter = settings.iconFilterStyle,
                                                        iconShape = settings.iconShape,
                                                        cachedIconProvider = cachedIconProvider,
                                                        accent = accent,
                                                        bgAlpha = settings.iconBgAlpha,
                                                        glyphScale = settings.iconGlyphScale,
                                                        colorMode = settings.iconColorMode
                                                    )
                                                    if (settings.showAppLabels) {
                                                        Text(
                                                            text = formatLabel(app.label),
                                                            color = Color.White.copy(alpha = 0.94f),
                                                            fontSize = (settings.appLabelSizeSp - 1).coerceIn(12, 18).sp,
                                                            fontWeight = if (settings.appLabelBold) FontWeight.Bold else FontWeight.Medium,
                                                            fontFamily = fontFamily,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }

                            HomeLayoutStyle.ICON_DOCK -> {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy((settings.appListSpacingDp + 10).dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    favorites.chunked(4).forEach { rowApps ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            rowApps.forEach { app ->
                                                SquircleAppIcon(
                                                    app = app,
                                                    iconPackKey = settings.iconPackPackage,
                                                    loadIcon = loadIcon,
                                                    size = (settings.iconSizeDp + 8).coerceIn(40, 58).dp,
                                                    iconFilter = settings.iconFilterStyle,
                                                    iconShape = settings.iconShape,
                                                    cachedIconProvider = cachedIconProvider,
                                                    accent = accent,
                                                    bgAlpha = settings.iconBgAlpha,
                                                    glyphScale = settings.iconGlyphScale,
                                                    colorMode = settings.iconColorMode
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HomeLayoutStyle.TEXT_ONLY -> {
                                Column(
                                    horizontalAlignment = appAlign,
                                    verticalArrangement = Arrangement.spacedBy((settings.appListSpacingDp + 4).dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    favorites.forEach { app ->
                                        Text(
                                            text = formatLabel(app.label),
                                            color = Color.White.copy(alpha = 0.96f),
                                            fontSize = (settings.appLabelSizeSp + 4).coerceIn(16, 26).sp,
                                            fontWeight = if (settings.appLabelBold) FontWeight.Bold else FontWeight.Medium,
                                            letterSpacing = if (settings.appLabelUppercase) 1.2.sp else (-0.3).sp,
                                            fontFamily = fontFamily,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            HomeLayoutStyle.LIST -> {
                                Column(
                                    horizontalAlignment = appAlign,
                                    verticalArrangement = Arrangement.spacedBy(settings.appListSpacingDp.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    favorites.forEach { app ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        ) {
                                            if (settings.homeAlignment == HomeAlignment.RIGHT && settings.showAppLabels) {
                                                Text(
                                                    text = formatLabel(app.label),
                                                    color = Color.White.copy(alpha = 0.95f),
                                                    fontSize = settings.appLabelSizeSp.sp,
                                                    fontWeight = labelWeight,
                                                    letterSpacing = if (settings.appLabelUppercase) 0.9.sp else 0.sp,
                                                    fontFamily = fontFamily,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            SquircleAppIcon(
                                                app = app,
                                                iconPackKey = settings.iconPackPackage,
                                                loadIcon = loadIcon,
                                                size = settings.iconSizeDp.dp,
                                                iconFilter = settings.iconFilterStyle,
                                                iconShape = settings.iconShape,
                                                cachedIconProvider = cachedIconProvider,
                                                accent = accent,
                                                bgAlpha = settings.iconBgAlpha,
                                                glyphScale = settings.iconGlyphScale,
                                                colorMode = settings.iconColorMode
                                            )
                                            if (settings.homeAlignment != HomeAlignment.RIGHT && settings.showAppLabels) {
                                                Text(
                                                    text = formatLabel(app.label),
                                                    color = Color.White.copy(alpha = 0.95f),
                                                    fontSize = settings.appLabelSizeSp.sp,
                                                    fontWeight = labelWeight,
                                                    letterSpacing = if (settings.appLabelUppercase) 0.9.sp else 0.sp,
                                                    fontFamily = fontFamily,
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
        ) { measurables, _ ->
            val placeable = measurables.first().measure(Constraints.fixed(fullWidthPx, fullHeightPx))
            layout(boxWidthPx, boxHeightPx) {
                placeable.placeWithLayer(0, 0) {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
            }
        }
    }
}

@Composable
private fun StudioGlassCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.8.dp, Color.White.copy(alpha = 0.11f), RoundedCornerShape(18.dp))
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title.uppercase(),
            color = Color.White.copy(alpha = 0.56f),
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.1.sp
        )
        content()
    }
}

@Composable
private fun StudioLayoutStyleTile(
    style: HomeLayoutStyle,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val barColor = if (selected) accent.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.45f)
    val dimColor = if (selected) accent.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.22f)
    Column(
        modifier = Modifier
            .width(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
            .border(
                if (selected) 1.3.dp else 0.7.dp,
                if (selected) accent else Color.White.copy(alpha = 0.12f),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(9.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.28f))
                .padding(6.dp)
        ) {
            when (style) {
                HomeLayoutStyle.LIST -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(3) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(Modifier.size(7.dp).clip(CircleShape).background(barColor))
                                Box(Modifier.height(4.dp).fillMaxWidth(0.75f).clip(CircleShape).background(dimColor))
                            }
                        }
                    }
                }
                HomeLayoutStyle.TWO_COLUMN -> {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(3) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(2) {
                                    Box(Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(3.dp)).background(dimColor))
                                }
                            }
                        }
                    }
                }
                HomeLayoutStyle.ICON_DOCK -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        repeat(4) {
                            Box(Modifier.size(10.dp).clip(RoundedCornerShape(4.dp)).background(barColor))
                        }
                    }
                }
                HomeLayoutStyle.TEXT_ONLY -> {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(0.85f, 0.62f, 0.76f).forEach { wFrac ->
                            Box(Modifier.height(4.5.dp).fillMaxWidth(wFrac).clip(CircleShape).background(barColor))
                        }
                    }
                }
            }
        }
        Text(
            text = style.label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.78f),
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StudioSegmentButton(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f))
            .border(
                if (selected) 1.dp else 0.6.dp,
                if (selected) accent else Color.White.copy(alpha = 0.11f),
                RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.76f),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StudioSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    accent: Color,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color.White.copy(alpha = 0.90f), fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Text(valueText, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Medium, softWrap = false)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
            ),
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
private fun StudioSwitch(
    label: String,
    checked: Boolean,
    accent: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White.copy(alpha = 0.90f), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF0A0C12),
                checkedTrackColor = accent,
                uncheckedThumbColor = Color.White.copy(alpha = 0.72f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.15f)
            )
        )
    }
}
