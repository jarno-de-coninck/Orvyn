package com.glasslauncher.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.home.SquircleAppIcon
import com.glasslauncher.ui.theme.toFontFamily
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class PresetArtwork {
    CRYSTAL_MIST,
    SYNTHWAVE_SUN,
    CRIMSON_MOON,
    NORTHERN_AURORA,
    TOPO_CONTOURS,
    CYBER_MATRIX,
    GOLDEN_DUNES,
    SWISS_BAUHAUS,
    ORBITAL_PLANET,
    SAKURA_WAVES,
    OLED_ECLIPSE,
    MONOLITH_NOIR,
    BLUEPRINT_CAD,
    SOLAR_FLARE,
    MATCHA_ZEN,
    MIDNIGHT_RAIN
}

data class LookPreset(
    val name: String,
    val tagline: String,
    val blurDp: Float,
    val tintAlpha: Float,
    val specularAlpha: Float,
    val dimAlpha: Float,
    val font: LauncherFont,
    val clockStyle: ClockStyle,
    val accentColor: Color,
    val surfaceTintColor: Color,
    val artwork: PresetArtwork,
    val iconFilter: IconFilterStyle,
    val iconShape: IconShapeStyle,
    val showAppLabels: Boolean = true
)

val LOOK_PRESETS = listOf(
    LookPreset(
        name = "Crystal Pebble",
        tagline = "Clear droplet glass · Minimal clock",
        blurDp = 12f, tintAlpha = 0.09f, specularAlpha = 0.56f, dimAlpha = 0.10f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFF7DD3FC), surfaceTintColor = Color(0xFF0E1B2B),
        artwork = PresetArtwork.CRYSTAL_MIST,
        iconFilter = IconFilterStyle.GLASS, iconShape = IconShapeStyle.PEBBLE
    ),
    LookPreset(
        name = "Synthwave 84",
        tagline = "Retro neon grid · Cyber Neon tiles",
        blurDp = 12f, tintAlpha = 0.18f, specularAlpha = 0.68f, dimAlpha = 0.10f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFFFF4D94), surfaceTintColor = Color(0xFF1A092B),
        artwork = PresetArtwork.SYNTHWAVE_SUN,
        iconFilter = IconFilterStyle.CYBER_NEON, iconShape = IconShapeStyle.ROUNDED_SQUARE
    ),
    LookPreset(
        name = "Crimson Kyoto",
        tagline = "Stacked clock · Monochrome circles",
        blurDp = 10f, tintAlpha = 0.16f, specularAlpha = 0.50f, dimAlpha = 0.12f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.STACKED_VERTICAL,
        accentColor = Color(0xFFEF4444), surfaceTintColor = Color(0xFF1F0A0F),
        artwork = PresetArtwork.CRIMSON_MOON,
        iconFilter = IconFilterStyle.MONOCHROME, iconShape = IconShapeStyle.CIRCLE
    ),
    LookPreset(
        name = "Arctic Aurora",
        tagline = "Northern lights · Pebble glass",
        blurDp = 18f, tintAlpha = 0.12f, specularAlpha = 0.60f, dimAlpha = 0.08f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFF34D399), surfaceTintColor = Color(0xFF061B20),
        artwork = PresetArtwork.NORTHERN_AURORA,
        iconFilter = IconFilterStyle.GLASS, iconShape = IconShapeStyle.PEBBLE
    ),
    LookPreset(
        name = "Topo Matte",
        tagline = "Contour map · Tactile Keycaps",
        blurDp = 11f, tintAlpha = 0.14f, specularAlpha = 0.48f, dimAlpha = 0.12f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFF7DD3FC), surfaceTintColor = Color(0xFF101C28),
        artwork = PresetArtwork.TOPO_CONTOURS,
        iconFilter = IconFilterStyle.KEYCAP, iconShape = IconShapeStyle.ROUNDED_SQUARE
    ),
    LookPreset(
        name = "Cyber Terminal",
        tagline = "Mono clock · Phosphor CRT squares",
        blurDp = 6f, tintAlpha = 0.22f, specularAlpha = 0.72f, dimAlpha = 0.18f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MONO_TECH,
        accentColor = Color(0xFF4ADE80), surfaceTintColor = Color(0xFF04140B),
        artwork = PresetArtwork.CYBER_MATRIX,
        iconFilter = IconFilterStyle.PHOSPHOR_CRT, iconShape = IconShapeStyle.SHARP_SQUARE
    ),
    LookPreset(
        name = "Sahara Dusk",
        tagline = "Editorial serif · Teardrop original icons",
        blurDp = 14f, tintAlpha = 0.16f, specularAlpha = 0.48f, dimAlpha = 0.12f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFFBBF24), surfaceTintColor = Color(0xFF26140C),
        artwork = PresetArtwork.GOLDEN_DUNES,
        iconFilter = IconFilterStyle.ORIGINAL, iconShape = IconShapeStyle.TEARDROP
    ),
    LookPreset(
        name = "Swiss Bauhaus",
        tagline = "Modernist blocks · Square Keycaps",
        blurDp = 8f, tintAlpha = 0.16f, specularAlpha = 0.58f, dimAlpha = 0.14f,
        font = LauncherFont.SPACE_GROTESK, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFFF97316), surfaceTintColor = Color(0xFF18181D),
        artwork = PresetArtwork.SWISS_BAUHAUS,
        iconFilter = IconFilterStyle.KEYCAP, iconShape = IconShapeStyle.SHARP_SQUARE
    ),
    LookPreset(
        name = "Deep Orbit",
        tagline = "Stacked clock · Circular Neon icons",
        blurDp = 18f, tintAlpha = 0.20f, specularAlpha = 0.54f, dimAlpha = 0.14f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.STACKED_VERTICAL,
        accentColor = Color(0xFFA78BFA), surfaceTintColor = Color(0xFF110B28),
        artwork = PresetArtwork.ORBITAL_PLANET,
        iconFilter = IconFilterStyle.CYBER_NEON, iconShape = IconShapeStyle.CIRCLE
    ),
    LookPreset(
        name = "Sakura Drift",
        tagline = "Pastel rose waves · Teardrop icons",
        blurDp = 22f, tintAlpha = 0.16f, specularAlpha = 0.46f, dimAlpha = 0.10f,
        font = LauncherFont.PLUS_JAKARTA, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFFF472B6), surfaceTintColor = Color(0xFF281224),
        artwork = PresetArtwork.SAKURA_WAVES,
        iconFilter = IconFilterStyle.ORIGINAL, iconShape = IconShapeStyle.TEARDROP
    ),
    LookPreset(
        name = "Game Boy DMG",
        tagline = "Olive LCD grid · Retro pixel squares",
        blurDp = 8f, tintAlpha = 0.26f, specularAlpha = 0.40f, dimAlpha = 0.14f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MONO_TECH,
        accentColor = Color(0xFF9BBC0F), surfaceTintColor = Color(0xFF16240F),
        artwork = PresetArtwork.OLED_ECLIPSE,
        iconFilter = IconFilterStyle.GAMEBOY_LCD, iconShape = IconShapeStyle.SHARP_SQUARE
    ),
    LookPreset(
        name = "Monolith Noir",
        tagline = "True OLED black · Label-free circles",
        blurDp = 10f, tintAlpha = 0.22f, specularAlpha = 0.38f, dimAlpha = 0.16f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.STACKED_VERTICAL,
        accentColor = Color(0xFFFFFFFF), surfaceTintColor = Color(0xFF08080B),
        artwork = PresetArtwork.MONOLITH_NOIR,
        iconFilter = IconFilterStyle.MONOCHROME, iconShape = IconShapeStyle.CIRCLE,
        showAppLabels = false
    ),
    LookPreset(
        name = "Blueprint CAD",
        tagline = "Cobalt drafting grid · Sharp glass",
        blurDp = 8f, tintAlpha = 0.16f, specularAlpha = 0.64f, dimAlpha = 0.10f,
        font = LauncherFont.JETBRAINS_MONO, clockStyle = ClockStyle.MONO_TECH,
        accentColor = Color(0xFF38BDF8), surfaceTintColor = Color(0xFF0A2044),
        artwork = PresetArtwork.BLUEPRINT_CAD,
        iconFilter = IconFilterStyle.GLASS, iconShape = IconShapeStyle.SHARP_SQUARE
    ),
    LookPreset(
        name = "Solar Flare",
        tagline = "Molten horizon · Bold clock & Pebble",
        blurDp = 14f, tintAlpha = 0.16f, specularAlpha = 0.54f, dimAlpha = 0.12f,
        font = LauncherFont.OUTFIT, clockStyle = ClockStyle.BOLD_MODERN,
        accentColor = Color(0xFFFB923C), surfaceTintColor = Color(0xFF240E08),
        artwork = PresetArtwork.SOLAR_FLARE,
        iconFilter = IconFilterStyle.ORIGINAL, iconShape = IconShapeStyle.PEBBLE
    ),
    LookPreset(
        name = "Matcha Zen",
        tagline = "Calm sage ripples · Round Keycaps",
        blurDp = 16f, tintAlpha = 0.14f, specularAlpha = 0.44f, dimAlpha = 0.10f,
        font = LauncherFont.SORA, clockStyle = ClockStyle.CLASSIC_SERIF,
        accentColor = Color(0xFF86EFAC), surfaceTintColor = Color(0xFF132119),
        artwork = PresetArtwork.MATCHA_ZEN,
        iconFilter = IconFilterStyle.KEYCAP, iconShape = IconShapeStyle.CIRCLE
    ),
    LookPreset(
        name = "Midnight Rain",
        tagline = "Moody indigo streaks · Clear Pebble glass",
        blurDp = 14f, tintAlpha = 0.14f, specularAlpha = 0.56f, dimAlpha = 0.12f,
        font = LauncherFont.INTER, clockStyle = ClockStyle.MINIMAL_LIGHT,
        accentColor = Color(0xFF60A5FA), surfaceTintColor = Color(0xFF0B1426),
        artwork = PresetArtwork.MIDNIGHT_RAIN,
        iconFilter = IconFilterStyle.GLASS, iconShape = IconShapeStyle.PEBBLE
    )
)

@Composable
fun LookPresetsPreviewOverlay(
    settings: LauncherSettings,
    favorites: ImmutableList<AppInfo>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onApplyPreset: (
        Float, Float, Float, Float,
        LauncherFont, IconFilterStyle, PresetArtwork?, Long?, Long?,
        IconShapeStyle, ClockStyle, Boolean
    ) -> Unit,
    onDismiss: () -> Unit,
    startIndex: Int? = null
) {
    BackHandler(onBack = onDismiss)

    var includeWallpaper by remember { mutableStateOf(true) }

    val initialIndex = remember(settings.wallpaperFilePath, settings.iconFilterStyle, settings.clockStyle) {
        val byWallpaper = settings.wallpaperFilePath
            ?.takeIf { it.startsWith("__THEME__:") }
            ?.removePrefix("__THEME__:")
            ?.let { artName -> LOOK_PRESETS.indexOfFirst { it.artwork.name == artName } }
            ?: -1
        if (startIndex != null) startIndex.coerceIn(0, LOOK_PRESETS.lastIndex)
        else if (byWallpaper >= 0) byWallpaper
        else LOOK_PRESETS.indexOfFirst {
            it.iconFilter == settings.iconFilterStyle && it.clockStyle == settings.clockStyle
        }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { LOOK_PRESETS.size })
    val activePreset = LOOK_PRESETS[pagerState.currentPage]
    val expectedThemePath = "__THEME__:${activePreset.artwork.name}"
    val isCurrentlyActive = settings.font == activePreset.font &&
        settings.iconFilterStyle == activePreset.iconFilter &&
        settings.iconShape == activePreset.iconShape &&
        settings.clockStyle == activePreset.clockStyle &&
        (!includeWallpaper || settings.wallpaperFilePath == expectedThemePath)

    val previewApps = remember(favorites) { favorites.take(6) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEE080A10))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Themes Studio",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "16 unique looks · Swipe to explore",
                            color = Color.White.copy(alpha = 0.56f),
                            fontSize = 11.5.sp
                        )
                    }
                }
                Text(
                    text = "${pagerState.currentPage + 1} / ${LOOK_PRESETS.size}",
                    color = activePreset.accentColor,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(14.dp))

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 54.dp),
                pageSpacing = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val preset = LOOK_PRESETS[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .let { abs(it).coerceIn(0f, 1f) }
                val cardScale = lerp(1f, 0.90f, pageOffset)
                val cardAlpha = lerp(1f, 0.56f, pageOffset)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                            alpha = cardAlpha
                        },
                    contentAlignment = Alignment.Center
                ) {
                    MiniHomeScreenPreview(
                        preset = preset,
                        previewApps = previewApps,
                        cachedIconProvider = cachedIconProvider,
                        loadIcon = loadIcon
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Compact page indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(LOOK_PRESETS.size) { idx ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(4.dp)
                            .width(if (active) 16.dp else 4.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) activePreset.accentColor
                                else Color.White.copy(alpha = 0.24f)
                            )
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = activePreset.name,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = activePreset.font.toFontFamily()
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = activePreset.tagline,
                color = Color.White.copy(alpha = 0.64f),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(
                        0.8.dp,
                        if (includeWallpaper) activePreset.accentColor.copy(alpha = 0.55f)
                        else Color.White.copy(alpha = 0.16f),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { includeWallpaper = !includeWallpaper }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(
                            if (includeWallpaper) activePreset.accentColor
                            else Color.White.copy(alpha = 0.20f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (includeWallpaper) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = Color(0xFF0A0C12),
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
                Text(
                    text = if (includeWallpaper) "Include full-screen theme wallpaper" else "Keep my current wallpaper",
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (isCurrentlyActive) Color.White.copy(alpha = 0.14f)
                        else Color.White.copy(alpha = 0.94f)
                    )
                    .clickable {
                        onApplyPreset(
                            activePreset.blurDp,
                            activePreset.tintAlpha,
                            activePreset.specularAlpha,
                            activePreset.dimAlpha,
                            activePreset.font,
                            activePreset.iconFilter,
                            if (includeWallpaper) activePreset.artwork else null,
                            activePreset.accentColor.toArgb().toLong() and 0xFFFFFFFFL,
                            activePreset.surfaceTintColor.toArgb().toLong() and 0xFFFFFFFFL,
                            activePreset.iconShape,
                            activePreset.clockStyle,
                            activePreset.showAppLabels
                        )
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isCurrentlyActive) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = activePreset.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = if (isCurrentlyActive) "Active Theme" else "Apply ${activePreset.name}",
                        color = if (isCurrentlyActive) Color.White else Color(0xFF0A0C12),
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniHomeScreenPreview(
    preset: LookPreset,
    previewApps: List<AppInfo>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?
) {
    val fontFamily = preset.font.toFontFamily()
    val accentColor = preset.accentColor

    Box(
        modifier = Modifier
            .aspectRatio(9f / 19.2f)
            .clip(RoundedCornerShape(30.dp))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = preset.specularAlpha.coerceIn(0.22f, 0.85f)),
                        Color.White.copy(alpha = 0.08f),
                        accentColor.copy(alpha = 0.45f)
                    )
                ),
                shape = RoundedCornerShape(30.dp)
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPresetWallpaper(preset.artwork, accentColor)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("01:15", color = Color.White.copy(alpha = 0.80f), fontSize = 8.sp, fontFamily = fontFamily)
                Text("5G · 88%", color = Color.White.copy(alpha = 0.70f), fontSize = 8.sp, fontFamily = fontFamily)
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                // Live accurate preview of the preset's ClockStyle!
                when (preset.clockStyle) {
                    ClockStyle.STACKED_VERTICAL -> {
                        Column(verticalArrangement = Arrangement.spacedBy((-4).dp)) {
                            Text("01", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily, lineHeight = 24.sp)
                            Text("15", color = accentColor, fontSize = 24.sp, fontWeight = FontWeight.Light, fontFamily = fontFamily, lineHeight = 24.sp)
                        }
                    }
                    ClockStyle.BOLD_MODERN -> {
                        Text("01:15", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily, letterSpacing = (-1.2).sp)
                    }
                    ClockStyle.MONO_TECH -> {
                        Text("01:15", color = accentColor, fontSize = 25.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
                    }
                    ClockStyle.CLASSIC_SERIF -> {
                        Text("01:15", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Light, fontFamily = FontFamily.Serif)
                    }
                    else -> {
                        Text("01:15", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Light, fontFamily = fontFamily, letterSpacing = (-0.8).sp)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Cloud, null, tint = Color.White.copy(alpha = 0.90f), modifier = Modifier.size(11.dp))
                        Text("10°", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Light, fontFamily = fontFamily)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Rounded.WaterDrop, null, tint = accentColor, modifier = Modifier.size(8.dp))
                        Text("Rain ~04:00", color = accentColor, fontSize = 7.5.sp, fontFamily = fontFamily)
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text("Thu, 10 Dec", color = Color.White.copy(alpha = 0.86f), fontSize = 9.5.sp, fontFamily = fontFamily)
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(4.dp).clip(CircleShape).background(accentColor))
                Text(
                    text = "13:00 · Design Studio · Room 201",
                    color = Color.White.copy(alpha = 0.76f),
                    fontSize = 7.5.sp,
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(10.dp))

            // Floating Vinyl Media Player
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.22f),
                            startAngle = -90f, sweepAngle = 360f, useCenter = false,
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = -90f, sweepAngle = 165f, useCenter = false,
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(accentColor.copy(alpha = 0.88f), Color(0xFF151822)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF0A0C12)))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Midnight City", color = Color.White, fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = fontFamily, maxLines = 1)
                    Text("M83 · 1:42", color = Color.White.copy(alpha = 0.72f), fontSize = 7.5.sp, fontFamily = fontFamily, maxLines = 1)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(11.dp))
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.20f))
                            .border(0.8.dp, Color.White.copy(alpha = preset.specularAlpha * 0.65f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(11.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                previewApps.forEach { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        SquircleAppIcon(
                            app = app,
                            iconPackKey = null,
                            loadIcon = loadIcon,
                            size = 22.dp,
                            iconFilter = preset.iconFilter,
                            iconShape = preset.iconShape,
                            cachedIconProvider = cachedIconProvider
                        )
                        if (preset.showAppLabels) {
                            Text(
                                text = app.label,
                                color = Color.White.copy(alpha = 0.96f),
                                fontSize = 10.sp,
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

fun DrawScope.drawPresetWallpaper(artwork: PresetArtwork, accent: Color = Color(0xFF7DD3FC)) {
    val w = size.width
    val h = size.height
    when (artwork) {
        PresetArtwork.CRYSTAL_MIST -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0C1826), Color(0xFF1A314A), Color(0xFF0E1722))))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF7DD3FC).copy(alpha = 0.36f), Color.Transparent), center = Offset(w * 0.78f, h * 0.28f), radius = w * 0.58f),
                radius = w * 0.58f, center = Offset(w * 0.78f, h * 0.28f)
            )
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.24f), Color.Transparent), center = Offset(w * 0.25f, h * 0.76f), radius = w * 0.55f),
                radius = w * 0.55f, center = Offset(w * 0.25f, h * 0.76f)
            )
        }

        PresetArtwork.SYNTHWAVE_SUN -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF120624), Color(0xFF3B0D48), Color(0xFF140726))))
            val sunCenter = Offset(w * 0.68f, h * 0.56f)
            val sunR = w * 0.34f
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFD166), Color(0xFFFF4D94), Color(0xFF9333EA))),
                radius = sunR, center = sunCenter
            )
            for (i in 0..4) {
                val stripeY = sunCenter.y + sunR * (0.12f + i * 0.18f)
                drawRect(Color(0xFF1A0830), topLeft = Offset(sunCenter.x - sunR, stripeY), size = Size(sunR * 2f, 3.dp.toPx()))
            }
            val horizonY = h * 0.68f
            drawRect(Color(0xFF0E0520), topLeft = Offset(0f, horizonY), size = Size(w, h - horizonY))
            for (i in 0..6) {
                val y = horizonY + (h - horizonY) * (i / 6f) * (i / 6f)
                drawLine(Color(0xFF22D3EE).copy(alpha = 0.35f), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
            }
            for (i in -3..3) {
                drawLine(
                    Color(0xFFFF4D94).copy(alpha = 0.32f),
                    Offset(w * 0.5f + i * w * 0.14f, horizonY),
                    Offset(w * 0.5f + i * w * 0.52f, h),
                    strokeWidth = 1f
                )
            }
        }

        PresetArtwork.CRIMSON_MOON -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF140A0D), Color(0xFF2B1016), Color(0xFF0B070A))))
            drawCircle(Color(0xFFDC2626).copy(alpha = 0.85f), radius = w * 0.28f, center = Offset(w * 0.72f, h * 0.36f))
            val m1 = Path().apply {
                moveTo(0f, h * 0.74f); lineTo(w * 0.32f, h * 0.56f); lineTo(w * 0.68f, h * 0.70f)
                lineTo(w, h * 0.54f); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(m1, Color(0xFF1A0D12))
            val m2 = Path().apply {
                moveTo(0f, h * 0.84f); lineTo(w * 0.45f, h * 0.68f); lineTo(w * 0.85f, h * 0.80f)
                lineTo(w, h * 0.74f); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(m2, Color(0xFF090608))
        }

        PresetArtwork.NORTHERN_AURORA -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF040D14), Color(0xFF071F26), Color(0xFF050A10))))
            for (i in 0..3) {
                val p = Path().apply {
                    moveTo(-w * 0.1f, h * (0.28f + i * 0.12f))
                    cubicTo(w * 0.3f, h * (0.12f + i * 0.10f), w * 0.65f, h * (0.48f + i * 0.08f), w * 1.1f, h * (0.22f + i * 0.14f))
                }
                drawPath(
                    p,
                    brush = Brush.horizontalGradient(listOf(Color(0xFF10B981).copy(alpha = 0.35f), Color(0xFF38BDF8).copy(alpha = 0.28f), Color(0xFF818CF8).copy(alpha = 0.30f))),
                    style = Stroke(width = 36f - i * 5f, cap = StrokeCap.Round)
                )
            }
        }

        PresetArtwork.TOPO_CONTOURS -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0C141D), Color(0xFF14212E), Color(0xFF0A1018))))
            val cx = w * 0.76f
            val cy = h * 0.62f
            for (r in 1..10) {
                val path = Path()
                val baseR = r * w * 0.095f
                for (deg in 0..360 step 12) {
                    val rad = deg * PI / 180.0
                    val wobble = 1.0 + 0.14 * sin(rad * 3.0 + r) + 0.08 * cos(rad * 5.0)
                    val px = cx + (baseR * wobble * cos(rad)).toFloat()
                    val py = cy + (baseR * wobble * sin(rad) * 1.3f).toFloat()
                    if (deg == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                path.close()
                drawPath(path, Color(0xFF7DD3FC).copy(alpha = 0.14f), style = Stroke(width = 1.2f))
            }
        }

        PresetArtwork.CYBER_MATRIX -> {
            drawRect(Color(0xFF040D09))
            val step = 18.dp.toPx()
            var y = step
            while (y < h) {
                var x = step
                while (x < w) {
                    val dist = abs(x - w * 0.72f) + abs(y - h * 0.52f)
                    val a = (0.36f - dist / (w * 1.8f)).coerceIn(0.05f, 0.36f)
                    drawCircle(Color(0xFF4ADE80).copy(alpha = a), radius = 1.6f, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }

        PresetArtwork.GOLDEN_DUNES -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF23131A), Color(0xFF7C3221), Color(0xFFD97706))))
            drawCircle(Color(0xFFFEF08A).copy(alpha = 0.85f), radius = w * 0.16f, center = Offset(w * 0.74f, h * 0.42f))
            val d1 = Path().apply {
                moveTo(0f, h * 0.62f); cubicTo(w * 0.35f, h * 0.54f, w * 0.65f, h * 0.72f, w, h * 0.60f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(d1, Color(0xFF92400E).copy(alpha = 0.85f))
            val d2 = Path().apply {
                moveTo(0f, h * 0.78f); cubicTo(w * 0.40f, h * 0.70f, w * 0.75f, h * 0.88f, w, h * 0.76f)
                lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(d2, Color(0xFF451A03))
        }

        PresetArtwork.SWISS_BAUHAUS -> {
            drawRect(Color(0xFF141418))
            drawCircle(Color(0xFFF97316).copy(alpha = 0.85f), radius = w * 0.36f, center = Offset(w * 0.84f, h * 0.54f))
            drawRect(Color(0xFF2563EB).copy(alpha = 0.70f), topLeft = Offset(w * 0.54f, h * 0.68f), size = Size(w * 0.5f, h * 0.35f))
            drawCircle(Color(0xFFFACC15).copy(alpha = 0.75f), radius = w * 0.14f, center = Offset(w * 0.64f, h * 0.30f))
        }

        PresetArtwork.ORBITAL_PLANET -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF070614), Color(0xFF171036), Color(0xFF06060E))))
            val pc = Offset(w * 0.78f, h * 0.56f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFC4B5FD), Color(0xFF6D28D9), Color(0xFF1E1B4B))),
                radius = w * 0.28f, center = pc
            )
            drawOval(
                color = Color(0xFFE9D5FF).copy(alpha = 0.55f),
                topLeft = Offset(pc.x - w * 0.52f, pc.y - w * 0.10f),
                size = Size(w * 1.04f, w * 0.20f),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        PresetArtwork.SAKURA_WAVES -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF201124), Color(0xFF582246), Color(0xFF1B1022))))
            for (i in 0..3) {
                val wave = Path().apply {
                    val y0 = h * (0.56f + i * 0.11f)
                    moveTo(0f, y0)
                    cubicTo(w * 0.35f, y0 - 26f, w * 0.68f, y0 + 26f, w, y0 - 10f)
                    lineTo(w, h); lineTo(0f, h); close()
                }
                drawPath(wave, Color(0xFFF472B6).copy(alpha = 0.14f + i * 0.08f))
            }
        }

        PresetArtwork.OLED_ECLIPSE -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1A2914), Color(0xFF283D1B), Color(0xFF13200E))))
            val pixelStep = 14.dp.toPx()
            var py = pixelStep
            while (py < h) {
                drawLine(Color(0xFF9BBC0F).copy(alpha = 0.07f), Offset(0f, py), Offset(w, py), strokeWidth = 1f)
                py += pixelStep
            }
            var px = pixelStep
            while (px < w) {
                drawLine(Color(0xFF9BBC0F).copy(alpha = 0.05f), Offset(px, 0f), Offset(px, h), strokeWidth = 1f)
                px += pixelStep
            }
            drawRect(Color(0xFF8BAC0F).copy(alpha = 0.32f), topLeft = Offset(w * 0.68f, h * 0.34f), size = Size(w * 0.16f, w * 0.16f))
            val hill1 = Path().apply {
                moveTo(0f, h * 0.72f); lineTo(w * 0.25f, h * 0.64f); lineTo(w * 0.55f, h * 0.70f)
                lineTo(w * 0.80f, h * 0.60f); lineTo(w, h * 0.66f); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(hill1, Color(0xFF306230).copy(alpha = 0.52f))
            val hill2 = Path().apply {
                moveTo(0f, h * 0.82f); lineTo(w * 0.40f, h * 0.76f); lineTo(w * 0.75f, h * 0.84f)
                lineTo(w, h * 0.78f); lineTo(w, h); lineTo(0f, h); close()
            }
            drawPath(hill2, Color(0xFF0F380F).copy(alpha = 0.80f))
        }

        PresetArtwork.MONOLITH_NOIR -> {
            drawRect(Color(0xFF020204))
            val ec = Offset(w * 0.74f, h * 0.52f)
            drawCircle(
                brush = Brush.radialGradient(listOf(Color.White.copy(alpha = 0.34f), Color.Transparent), center = ec, radius = w * 0.42f),
                radius = w * 0.42f, center = ec
            )
            drawCircle(Color(0xFF020204), radius = w * 0.25f, center = ec)
            drawCircle(Color.White.copy(alpha = 0.52f), radius = w * 0.25f, center = ec, style = Stroke(width = 1.4f))
        }

        PresetArtwork.BLUEPRINT_CAD -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF0A224A), Color(0xFF0E326B), Color(0xFF071A3A))))
            val grid = 22.dp.toPx()
            var gx = grid
            while (gx < w) {
                drawLine(Color(0xFF38BDF8).copy(alpha = 0.14f), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
                gx += grid
            }
            var gy = grid
            while (gy < h) {
                drawLine(Color(0xFF38BDF8).copy(alpha = 0.14f), Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
                gy += grid
            }
            val cx = w * 0.72f
            val cy = h * 0.56f
            drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.35f), radius = w * 0.30f, center = Offset(cx, cy), style = Stroke(1.5f))
            drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.22f), radius = w * 0.18f, center = Offset(cx, cy), style = Stroke(1.2f))
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.32f), Offset(cx - w * 0.38f, cy), Offset(cx + w * 0.38f, cy), strokeWidth = 1f)
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.32f), Offset(cx, cy - w * 0.38f), Offset(cx, cy + w * 0.38f), strokeWidth = 1f)
        }

        PresetArtwork.SOLAR_FLARE -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF120708), Color(0xFF3A120A), Color(0xFF0D0506))))
            drawCircle(
                brush = Brush.radialGradient(listOf(Color(0xFFFDE047).copy(alpha = 0.80f), Color(0xFFEA580C).copy(alpha = 0.45f), Color.Transparent), center = Offset(w * 0.76f, h * 0.68f), radius = w * 0.65f),
                radius = w * 0.65f, center = Offset(w * 0.76f, h * 0.68f)
            )
            drawCircle(Color(0xFF0A0405), radius = w * 0.32f, center = Offset(w * 0.80f, h * 0.74f))
        }

        PresetArtwork.MATCHA_ZEN -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF14211A), Color(0xFF1E3327), Color(0xFF0F1A14))))
            val rc = Offset(w * 0.78f, h * 0.64f)
            for (i in 1..7) {
                drawCircle(
                    color = Color(0xFF86EFAC).copy(alpha = (0.24f - i * 0.024f).coerceAtLeast(0.05f)),
                    radius = w * (0.12f * i),
                    center = rc,
                    style = Stroke(width = 1.6f)
                )
            }
        }

        PresetArtwork.MIDNIGHT_RAIN -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF080E1C), Color(0xFF11203B), Color(0xFF060B15))))
            for (i in 0..22) {
                val rx = ((i * 73) % 100) / 100f * w
                val ry = ((i * 41) % 100) / 100f * h
                val len = h * (0.05f + (i % 4) * 0.025f)
                drawLine(
                    color = Color(0xFF60A5FA).copy(alpha = 0.14f + (i % 3) * 0.07f),
                    start = Offset(rx, ry),
                    end = Offset(rx - len * 0.16f, ry + len),
                    strokeWidth = 1.3f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
    drawRect(Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.36f), Color.Transparent)))
}
