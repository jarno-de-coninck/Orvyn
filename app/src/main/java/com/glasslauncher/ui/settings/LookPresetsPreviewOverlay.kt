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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.home.SquircleAppIcon
import com.glasslauncher.ui.theme.toFontFamily
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class PresetArtwork {
    SYNTHWAVE_SUN,
    TOPO_CONTOURS,
    CRIMSON_MOON,
    NORTHERN_AURORA,
    SWISS_BAUHAUS,
    CYBER_MATRIX,
    GOLDEN_DUNES,
    ORBITAL_PLANET,
    SAKURA_WAVES,
    OLED_ECLIPSE
}

data class LookPreset(
    val name: String,
    val tagline: String,
    val blurDp: Float,
    val tintAlpha: Float,
    val specularAlpha: Float,
    val dimAlpha: Float,
    val font: LauncherFont,
    val clockWeight: FontWeight,
    val clockSizeSp: Float,
    val accentColor: Color,
    val artwork: PresetArtwork,
    val iconFilter: IconFilterStyle,
    val iconCornerDp: Int,
    val iconRimAlpha: Float
)

val LOOK_PRESETS = listOf(
    LookPreset(
        name = "Synthwave 84",
        tagline = "Retro neon horizon · Cyber Neon icons",
        blurDp = 12f, tintAlpha = 0.16f, specularAlpha = 0.65f, dimAlpha = 0.12f,
        font = LauncherFont.SPACE_GROTESK, clockWeight = FontWeight.Bold, clockSizeSp = 32f,
        accentColor = Color(0xFFFF4D94), artwork = PresetArtwork.SYNTHWAVE_SUN,
        iconFilter = IconFilterStyle.CYBER_NEON, iconCornerDp = 6, iconRimAlpha = 0.55f
    ),
    LookPreset(
        name = "Crimson Kyoto",
        tagline = "Blood moon & ink · Monochrome circles",
        blurDp = 10f, tintAlpha = 0.14f, specularAlpha = 0.52f, dimAlpha = 0.14f,
        font = LauncherFont.SORA, clockWeight = FontWeight.Light, clockSizeSp = 34f,
        accentColor = Color(0xFFEF4444), artwork = PresetArtwork.CRIMSON_MOON,
        iconFilter = IconFilterStyle.MONOCHROME, iconCornerDp = 10, iconRimAlpha = 0.42f
    ),
    LookPreset(
        name = "Arctic Aurora",
        tagline = "Emerald northern lights · Liquid Glass",
        blurDp = 16f, tintAlpha = 0.12f, specularAlpha = 0.60f, dimAlpha = 0.10f,
        font = LauncherFont.OUTFIT, clockWeight = FontWeight.Light, clockSizeSp = 33f,
        accentColor = Color(0xFF34D399), artwork = PresetArtwork.NORTHERN_AURORA,
        iconFilter = IconFilterStyle.GLASS, iconCornerDp = 8, iconRimAlpha = 0.46f
    ),
    LookPreset(
        name = "Topo Matte",
        tagline = "Topographic lines · Hardware Keycaps",
        blurDp = 11f, tintAlpha = 0.11f, specularAlpha = 0.48f, dimAlpha = 0.14f,
        font = LauncherFont.INTER, clockWeight = FontWeight.Normal, clockSizeSp = 30f,
        accentColor = Color(0xFF7DD3FC), artwork = PresetArtwork.TOPO_CONTOURS,
        iconFilter = IconFilterStyle.KEYCAP, iconCornerDp = 7, iconRimAlpha = 0.34f
    ),
    LookPreset(
        name = "Cyber Terminal",
        tagline = "Phosphor dot-matrix · CRT Green icons",
        blurDp = 6f, tintAlpha = 0.16f, specularAlpha = 0.72f, dimAlpha = 0.22f,
        font = LauncherFont.JETBRAINS_MONO, clockWeight = FontWeight.Medium, clockSizeSp = 26f,
        accentColor = Color(0xFF4ADE80), artwork = PresetArtwork.CYBER_MATRIX,
        iconFilter = IconFilterStyle.PHOSPHOR_CRT, iconCornerDp = 4, iconRimAlpha = 0.60f
    ),
    LookPreset(
        name = "Sahara Dusk",
        tagline = "Golden desert dunes · Original Color",
        blurDp = 14f, tintAlpha = 0.15f, specularAlpha = 0.50f, dimAlpha = 0.14f,
        font = LauncherFont.PLUS_JAKARTA, clockWeight = FontWeight.Normal, clockSizeSp = 31f,
        accentColor = Color(0xFFFBBF24), artwork = PresetArtwork.GOLDEN_DUNES,
        iconFilter = IconFilterStyle.ORIGINAL, iconCornerDp = 9, iconRimAlpha = 0.38f
    ),
    LookPreset(
        name = "Swiss Bauhaus",
        tagline = "Bold modernist · Hardware Keycaps",
        blurDp = 8f, tintAlpha = 0.14f, specularAlpha = 0.58f, dimAlpha = 0.16f,
        font = LauncherFont.SPACE_GROTESK, clockWeight = FontWeight.SemiBold, clockSizeSp = 33f,
        accentColor = Color(0xFFF97316), artwork = PresetArtwork.SWISS_BAUHAUS,
        iconFilter = IconFilterStyle.KEYCAP, iconCornerDp = 5, iconRimAlpha = 0.48f
    ),
    LookPreset(
        name = "Deep Orbit",
        tagline = "Ringed gas giant · Cyber Neon icons",
        blurDp = 18f, tintAlpha = 0.18f, specularAlpha = 0.54f, dimAlpha = 0.18f,
        font = LauncherFont.OUTFIT, clockWeight = FontWeight.ExtraLight, clockSizeSp = 35f,
        accentColor = Color(0xFFA78BFA), artwork = PresetArtwork.ORBITAL_PLANET,
        iconFilter = IconFilterStyle.CYBER_NEON, iconCornerDp = 10, iconRimAlpha = 0.40f
    ),
    LookPreset(
        name = "Sakura Drift",
        tagline = "Pastel rose sunset · Original Color",
        blurDp = 22f, tintAlpha = 0.15f, specularAlpha = 0.46f, dimAlpha = 0.12f,
        font = LauncherFont.PLUS_JAKARTA, clockWeight = FontWeight.Light, clockSizeSp = 31f,
        accentColor = Color(0xFFF472B6), artwork = PresetArtwork.SAKURA_WAVES,
        iconFilter = IconFilterStyle.ORIGINAL, iconCornerDp = 10, iconRimAlpha = 0.42f
    ),
    LookPreset(
        name = "Game Boy DMG",
        tagline = "Retro 4-shade olive · Game Boy LCD icons",
        blurDp = 10f, tintAlpha = 0.28f, specularAlpha = 0.36f, dimAlpha = 0.24f,
        font = LauncherFont.JETBRAINS_MONO, clockWeight = FontWeight.Bold, clockSizeSp = 28f,
        accentColor = Color(0xFF9BBC0F), artwork = PresetArtwork.OLED_ECLIPSE,
        iconFilter = IconFilterStyle.GAMEBOY_LCD, iconCornerDp = 4, iconRimAlpha = 0.28f
    )
)

@Composable
fun LookPresetsPreviewOverlay(
    settings: LauncherSettings,
    favorites: ImmutableList<AppInfo>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onApplyPreset: (Float, Float, Float, Float, LauncherFont, IconFilterStyle, PresetArtwork?, Long?) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    var includeWallpaper by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }

    val initialIndex = remember(settings.font, settings.glassBlurRadiusDp, settings.wallpaperFilePath) {
        val byWallpaper = settings.wallpaperFilePath
            ?.takeIf { it.startsWith("__THEME__:") }
            ?.removePrefix("__THEME__:")
            ?.let { artName -> LOOK_PRESETS.indexOfFirst { it.artwork.name == artName } }
            ?: -1
        if (byWallpaper >= 0) byWallpaper
        else LOOK_PRESETS.indexOfFirst {
            it.font == settings.font && abs(it.blurDp - settings.glassBlurRadiusDp) < 2f
        }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { LOOK_PRESETS.size })
    val activePreset = LOOK_PRESETS[pagerState.currentPage]
    val expectedThemePath = "__THEME__:${activePreset.artwork.name}"
    val isCurrentlyActive = settings.font == activePreset.font &&
        settings.iconFilterStyle == activePreset.iconFilter &&
        abs(settings.glassBlurRadiusDp - activePreset.blurDp) < 1.5f &&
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
                            text = "Look Presets",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "10 distinct styles · Swipe to preview",
                            color = Color.White.copy(alpha = 0.56f),
                            fontSize = 11.5.sp
                        )
                    }
                }
                Text(
                    text = "${pagerState.currentPage + 1} / ${LOOK_PRESETS.size}",
                    color = Color.White.copy(alpha = 0.62f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(16.dp))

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
                val cardAlpha = lerp(1f, 0.58f, pageOffset)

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
                        settings = settings,
                        previewApps = previewApps,
                        cachedIconProvider = cachedIconProvider,
                        loadIcon = loadIcon
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(LOOK_PRESETS.size) { idx ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(5.dp)
                            .width(if (active) 18.dp else 5.dp)
                            .clip(CircleShape)
                            .background(
                                if (active) activePreset.accentColor
                                else Color.White.copy(alpha = 0.25f)
                            )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = activePreset.name,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = activePreset.font.toFontFamily()
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${activePreset.tagline} · Blur ${activePreset.blurDp.roundToInt()}dp",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(10.dp))

            // Toggle to apply full-screen theme artwork or keep current wallpaper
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
                            activePreset.accentColor.toArgb().toLong() and 0xFFFFFFFFL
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
                        text = if (isCurrentlyActive) "Active Preset" else "Apply ${activePreset.name}",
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
    settings: LauncherSettings,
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
        // 100% original procedural artwork unique to each preset
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPresetWallpaper(preset.artwork, accentColor)
        }

        // Mini Home Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("00:38", color = Color.White.copy(alpha = 0.80f), fontSize = 8.sp, fontFamily = fontFamily)
                Text("5G · 88%", color = Color.White.copy(alpha = 0.70f), fontSize = 8.sp, fontFamily = fontFamily)
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "00:38",
                    color = Color.White.copy(alpha = 0.98f),
                    fontSize = preset.clockSizeSp.sp,
                    fontWeight = preset.clockWeight,
                    fontFamily = fontFamily,
                    letterSpacing = (-0.8).sp
                )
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

            Text(
                text = "Thu, 10 Dec",
                color = Color.White.copy(alpha = 0.86f),
                fontSize = 9.5.sp,
                fontFamily = fontFamily
            )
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

            Spacer(Modifier.height(12.dp))

            // Floating Concept A Vinyl Media Player
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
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
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(accentColor.copy(alpha = 0.88f), Color(0xFF151822)))),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF0A0C12)))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Midnight City",
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = fontFamily,
                        maxLines = 1
                    )
                    Text(
                        text = "M83 · 1:42",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 7.5.sp,
                        fontFamily = fontFamily,
                        maxLines = 1
                    )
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

            Spacer(Modifier.height(14.dp))

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                previewApps.forEach { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(preset.iconCornerDp.dp))
                                .background(Color.Black.copy(alpha = 0.22f))
                                .border(
                                    0.7.dp,
                                    Color.White.copy(alpha = preset.iconRimAlpha),
                                    RoundedCornerShape(preset.iconCornerDp.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            SquircleAppIcon(
                                app = app,
                                iconPackKey = settings.iconPackPackage,
                                loadIcon = loadIcon,
                                size = 20.dp,
                                iconFilter = preset.iconFilter,
                                cachedIconProvider = cachedIconProvider
                            )
                        }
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

fun DrawScope.drawPresetWallpaper(artwork: PresetArtwork, accent: Color = Color(0xFF7DD3FC)) {
    val w = size.width
    val h = size.height
    when (artwork) {
        PresetArtwork.SYNTHWAVE_SUN -> {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF120624), Color(0xFF3B0D48), Color(0xFF140726))))
            // Retro striped neon sun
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
            // Perspective neon floor grid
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
            // Layered ink mountain silhouettes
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
            // Game Boy DMG 4-shade retro olive dot-matrix LCD canvas
            drawRect(Brush.verticalGradient(listOf(Color(0xFF1A2914), Color(0xFF283D1B), Color(0xFF13200E))))
            val pixelStep = 14.dp.toPx()
            var py = pixelStep
            while (py < h) {
                drawLine(
                    color = Color(0xFF9BBC0F).copy(alpha = 0.07f),
                    start = Offset(0f, py),
                    end = Offset(w, py),
                    strokeWidth = 1f
                )
                py += pixelStep
            }
            var px = pixelStep
            while (px < w) {
                drawLine(
                    color = Color(0xFF9BBC0F).copy(alpha = 0.05f),
                    start = Offset(px, 0f),
                    end = Offset(px, h),
                    strokeWidth = 1f
                )
                px += pixelStep
            }
            // Retro stepped pixel hills & sun
            drawRect(
                color = Color(0xFF8BAC0F).copy(alpha = 0.32f),
                topLeft = Offset(w * 0.68f, h * 0.34f),
                size = Size(w * 0.16f, w * 0.16f)
            )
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
    }
    // Subtle readability scrim on the left where apps sit
    drawRect(
        Brush.horizontalGradient(listOf(Color.Black.copy(alpha = 0.42f), Color.Transparent))
    )
}
