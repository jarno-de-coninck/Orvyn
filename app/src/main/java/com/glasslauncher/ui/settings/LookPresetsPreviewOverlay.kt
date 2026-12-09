package com.glasslauncher.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.system.LoadedAppIcon
import com.glasslauncher.ui.home.SquircleAppIcon
import com.glasslauncher.ui.theme.toFontFamily
import com.glasslauncher.ui.wallpaper.getCachedWallpaperBitmap
import kotlinx.collections.immutable.ImmutableList
import kotlin.math.abs
import kotlin.math.roundToInt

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
    val bgColors: List<Color>,
    val iconCornerDp: Int,
    val iconRimAlpha: Float
)

val LOOK_PRESETS = listOf(
    LookPreset(
        name = "Niagara Clean",
        tagline = "Balanced clarity · Inter · Split clock",
        blurDp = 11f, tintAlpha = 0.11f, specularAlpha = 0.50f, dimAlpha = 0.14f,
        font = LauncherFont.INTER, clockWeight = FontWeight.Normal, clockSizeSp = 30f,
        accentColor = Color(0xFF7DD3FC),
        bgColors = listOf(Color(0xFF0A1628), Color(0xFF16324F), Color(0xFF0A0F1A)),
        iconCornerDp = 7, iconRimAlpha = 0.30f
    ),
    LookPreset(
        name = "Crystal Clear",
        tagline = "Ultra-sharp glass · Outfit · Light clock",
        blurDp = 7f, tintAlpha = 0.07f, specularAlpha = 0.64f, dimAlpha = 0.08f,
        font = LauncherFont.OUTFIT, clockWeight = FontWeight.Light, clockSizeSp = 33f,
        accentColor = Color(0xFF93C5FD),
        bgColors = listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)),
        iconCornerDp = 8, iconRimAlpha = 0.45f
    ),
    LookPreset(
        name = "Midnight AMOLED",
        tagline = "Stealth OLED · Space Grotesk · Bold",
        blurDp = 12f, tintAlpha = 0.28f, specularAlpha = 0.34f, dimAlpha = 0.34f,
        font = LauncherFont.SPACE_GROTESK, clockWeight = FontWeight.SemiBold, clockSizeSp = 31f,
        accentColor = Color(0xFFA78BFA),
        bgColors = listOf(Color(0xFF050508), Color(0xFF141126), Color(0xFF040406)),
        iconCornerDp = 7, iconRimAlpha = 0.22f
    ),
    LookPreset(
        name = "Cyber Terminal",
        tagline = "Crisp rim · JetBrains Mono · Matrix",
        blurDp = 6f, tintAlpha = 0.14f, specularAlpha = 0.72f, dimAlpha = 0.22f,
        font = LauncherFont.JETBRAINS_MONO, clockWeight = FontWeight.Medium, clockSizeSp = 27f,
        accentColor = Color(0xFF34D399),
        bgColors = listOf(Color(0xFF041410), Color(0xFF0B2E24), Color(0xFF050B0A)),
        iconCornerDp = 5, iconRimAlpha = 0.55f
    ),
    LookPreset(
        name = "Frosted Frost",
        tagline = "Soft iOS diffusion · Plus Jakarta",
        blurDp = 18f, tintAlpha = 0.18f, specularAlpha = 0.48f, dimAlpha = 0.18f,
        font = LauncherFont.PLUS_JAKARTA, clockWeight = FontWeight.Normal, clockSizeSp = 30f,
        accentColor = Color(0xFFBAE6FD),
        bgColors = listOf(Color(0xFF1A2238), Color(0xFF31446C), Color(0xFF13192B)),
        iconCornerDp = 9, iconRimAlpha = 0.38f
    ),
    LookPreset(
        name = "Amber Dusk",
        tagline = "Warm sunset glass · Sora · Editorial",
        blurDp = 14f, tintAlpha = 0.15f, specularAlpha = 0.52f, dimAlpha = 0.16f,
        font = LauncherFont.SORA, clockWeight = FontWeight.Light, clockSizeSp = 32f,
        accentColor = Color(0xFFFBBF24),
        bgColors = listOf(Color(0xFF1E1210), Color(0xFF5C2C1D), Color(0xFF140D12)),
        iconCornerDp = 8, iconRimAlpha = 0.34f
    ),
    LookPreset(
        name = "Monochrome Film",
        tagline = "High-contrast B&W · Space Grotesk",
        blurDp = 10f, tintAlpha = 0.16f, specularAlpha = 0.58f, dimAlpha = 0.20f,
        font = LauncherFont.SPACE_GROTESK, clockWeight = FontWeight.ExtraLight, clockSizeSp = 34f,
        accentColor = Color(0xFFE5E7EB),
        bgColors = listOf(Color(0xFF0D0D0F), Color(0xFF2B2D32), Color(0xFF0A0A0C)),
        iconCornerDp = 10, iconRimAlpha = 0.42f
    ),
    LookPreset(
        name = "Sakura Mist",
        tagline = "Soft rose dusk · Plus Jakarta",
        blurDp = 20f, tintAlpha = 0.14f, specularAlpha = 0.46f, dimAlpha = 0.14f,
        font = LauncherFont.PLUS_JAKARTA, clockWeight = FontWeight.Light, clockSizeSp = 31f,
        accentColor = Color(0xFFF472B6),
        bgColors = listOf(Color(0xFF1E1020), Color(0xFF4A2040), Color(0xFF120C18)),
        iconCornerDp = 10, iconRimAlpha = 0.36f
    ),
    LookPreset(
        name = "Dreamy Haze",
        tagline = "Heavy mist · Sora · Soft glow",
        blurDp = 24f, tintAlpha = 0.14f, specularAlpha = 0.42f, dimAlpha = 0.14f,
        font = LauncherFont.SORA, clockWeight = FontWeight.Normal, clockSizeSp = 29f,
        accentColor = Color(0xFF818CF8),
        bgColors = listOf(Color(0xFF111329), Color(0xFF2D2F6B), Color(0xFF0C0E1E)),
        iconCornerDp = 8, iconRimAlpha = 0.30f
    ),
    LookPreset(
        name = "Stock Minimal",
        tagline = "Native Android sans · Zero noise",
        blurDp = 9f, tintAlpha = 0.10f, specularAlpha = 0.36f, dimAlpha = 0.12f,
        font = LauncherFont.SYSTEM, clockWeight = FontWeight.Normal, clockSizeSp = 30f,
        accentColor = Color(0xFF60A5FA),
        bgColors = listOf(Color(0xFF10151C), Color(0xFF1E293B), Color(0xFF0B0F15)),
        iconCornerDp = 7, iconRimAlpha = 0.25f
    )
)

@Composable
fun LookPresetsPreviewOverlay(
    settings: LauncherSettings,
    favorites: ImmutableList<AppInfo>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?,
    onApplyPreset: (Float, Float, Float, Float, LauncherFont) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val initialIndex = remember(settings.font, settings.glassBlurRadiusDp) {
        LOOK_PRESETS.indexOfFirst {
            it.font == settings.font && abs(it.blurDp - settings.glassBlurRadiusDp) < 2f
        }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { LOOK_PRESETS.size })
    val activePreset = LOOK_PRESETS[pagerState.currentPage]
    val isCurrentlyActive = settings.font == activePreset.font &&
        abs(settings.glassBlurRadiusDp - activePreset.blurDp) < 1.5f

    val userWallpaper = remember { getCachedWallpaperBitmap() }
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
            // Top bar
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
                            text = "10 curated styles · Swipe to preview",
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
                        userWallpaper = userWallpaper,
                        previewApps = previewApps,
                        cachedIconProvider = cachedIconProvider,
                        loadIcon = loadIcon
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Page dots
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

            Spacer(Modifier.height(14.dp))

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
                            activePreset.font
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
    userWallpaper: ImageBitmap?,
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
            .background(Brush.linearGradient(preset.bgColors))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = preset.specularAlpha.coerceIn(0.20f, 0.85f)),
                        Color.White.copy(alpha = 0.08f),
                        accentColor.copy(alpha = 0.35f)
                    )
                ),
                shape = RoundedCornerShape(30.dp)
            )
    ) {
        // Custom per-preset atmospheric backdrop (or user wallpaper tinted cleanly by preset)
        if (userWallpaper != null) {
            Image(
                bitmap = userWallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.45f,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Soft ambient radial glow unique to each preset
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent),
                    center = Offset(size.width * 0.82f, size.height * 0.22f),
                    radius = size.width * 0.78f
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(preset.bgColors[1].copy(alpha = 0.55f), Color.Transparent),
                    center = Offset(size.width * 0.20f, size.height * 0.75f),
                    radius = size.width * 0.85f
                )
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = preset.dimAlpha * 0.8f))
        )

        // Mini Home Layout (matching live Concept A + Concept #02 Split Header!)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("00:36", color = Color.White.copy(alpha = 0.78f), fontSize = 8.sp, fontFamily = fontFamily)
                Text("5G · 88%", color = Color.White.copy(alpha = 0.68f), fontSize = 8.sp, fontFamily = fontFamily)
            }

            Spacer(Modifier.height(14.dp))

            // Split Header: Clock (preset font & weight) + Weather/Rain right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "00:36",
                    color = Color.White.copy(alpha = 0.98f),
                    fontSize = preset.clockSizeSp.sp,
                    fontWeight = preset.clockWeight,
                    fontFamily = fontFamily,
                    letterSpacing = (-0.8).sp
                )
                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Cloud, null, tint = Color.White.copy(alpha = 0.88f), modifier = Modifier.size(11.dp))
                        Text("10°", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Light, fontFamily = fontFamily)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Rounded.WaterDrop, null, tint = accentColor, modifier = Modifier.size(8.dp))
                        Text("Light · 0.4mm", color = accentColor, fontSize = 7.5.sp, fontFamily = fontFamily)
                    }
                }
            }

            Text(
                text = "Thu, 10 Dec",
                color = Color.White.copy(alpha = 0.84f),
                fontSize = 9.5.sp,
                fontFamily = fontFamily
            )
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.size(4.dp).clip(CircleShape).background(accentColor))
                Text(
                    text = "13:00 · Design Studio · Room 201",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 7.5.sp,
                    fontFamily = fontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(12.dp))

            // Floating Concept A Vinyl Media Player with Rim Progress Ring
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.size(34.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            color = Color.White.copy(alpha = 0.18f),
                            startAngle = -90f, sweepAngle = 360f, useCenter = false,
                            style = Stroke(width = 1.6.dp.toPx())
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = -90f, sweepAngle = 155f, useCenter = false,
                            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(accentColor.copy(alpha = 0.85f), Color(0xFF151822)))),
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
                        color = Color.White.copy(alpha = 0.68f),
                        fontSize = 7.5.sp,
                        fontFamily = fontFamily,
                        maxLines = 1
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(11.dp))
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(0.8.dp, Color.White.copy(alpha = preset.specularAlpha * 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(11.dp))
                    }
                    Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(11.dp))
                }
            }

            Spacer(Modifier.height(14.dp))

            // User's favorite apps styled with preset's icon rim & font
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
                                cachedIconProvider = cachedIconProvider
                            )
                        }
                        Text(
                            text = app.label,
                            color = Color.White.copy(alpha = 0.94f),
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
