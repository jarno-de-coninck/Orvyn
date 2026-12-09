package com.glasslauncher.ui.settings

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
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
import com.glasslauncher.ui.wallpaper.getCachedBlurredWallpaperBitmap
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
    val font: LauncherFont
)

val LOOK_PRESETS = listOf(
    LookPreset("Niagara Clean", "Balanced clarity · Inter", 11f, 0.11f, 0.50f, 0.14f, LauncherFont.INTER),
    LookPreset("Crystal Clear", "Ultra-sharp glass · Outfit", 7f, 0.07f, 0.64f, 0.08f, LauncherFont.OUTFIT),
    LookPreset("Frosted Frost", "Soft iOS diffusion · Jakarta", 18f, 0.18f, 0.48f, 0.18f, LauncherFont.PLUS_JAKARTA),
    LookPreset("Midnight AMOLED", "Stealth dark glass · Space", 12f, 0.28f, 0.34f, 0.34f, LauncherFont.SPACE_GROTESK),
    LookPreset("Cyber Mono", "Crisp rim · JetBrains Mono", 6f, 0.14f, 0.72f, 0.22f, LauncherFont.JETBRAINS_MONO),
    LookPreset("Dreamy Haze", "Heavy mist · Sora", 24f, 0.14f, 0.42f, 0.14f, LauncherFont.SORA)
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

    val sharpWallpaper = remember { getCachedWallpaperBitmap() }
    val blurredWallpaper = remember { getCachedBlurredWallpaperBitmap() }
    val previewApps = remember(favorites) { favorites.take(6) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xE80A0C12))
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
                            imageVector = Icons.Rounded.ArrowBack,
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
                            text = "Swipe to preview on your home screen",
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

            Spacer(Modifier.height(18.dp))

            // Swipeable Live Mini-Phone Previews
            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = 56.dp),
                pageSpacing = 18.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val preset = LOOK_PRESETS[page]
                val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    .let { abs(it).coerceIn(0f, 1f) }
                val cardScale = lerp(1f, 0.91f, pageOffset)
                val cardAlpha = lerp(1f, 0.60f, pageOffset)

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
                        sharpWallpaper = sharpWallpaper,
                        blurredWallpaper = blurredWallpaper,
                        previewApps = previewApps,
                        cachedIconProvider = cachedIconProvider,
                        loadIcon = loadIcon
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Page indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(LOOK_PRESETS.size) { idx ->
                    val active = idx == pagerState.currentPage
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = if (active) 0.92f else 0.28f))
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Preset info + specs
            Text(
                text = activePreset.name,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = activePreset.font.toFontFamily()
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${activePreset.tagline} · Blur ${activePreset.blurDp.roundToInt()}dp · Dim ${(activePreset.dimAlpha * 100).roundToInt()}%",
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 12.sp
            )

            Spacer(Modifier.height(16.dp))

            // Apply CTA Button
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
                            tint = Color(0xFF7DD3FC),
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
    sharpWallpaper: ImageBitmap?,
    blurredWallpaper: ImageBitmap?,
    previewApps: List<AppInfo>,
    cachedIconProvider: (AppInfo) -> LoadedAppIcon?,
    loadIcon: suspend (AppInfo) -> LoadedAppIcon?
) {
    val fontFamily = preset.font.toFontFamily()
    val tintColor = Color(settings.palette.tintArgb)
    val accentColor = Color(settings.palette.accentArgb)
    val blurFraction = ((preset.blurDp - 4f) / 22f).coerceIn(0.15f, 1f)

    Box(
        modifier = Modifier
            .aspectRatio(9f / 19.2f)
            .clip(RoundedCornerShape(30.dp))
            .background(Color(0xFF10131A))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.38f),
                        Color.White.copy(alpha = 0.08f),
                        Color.White.copy(alpha = 0.22f)
                    )
                ),
                shape = RoundedCornerShape(30.dp)
            )
    ) {
        // Real user wallpaper
        if (sharpWallpaper != null) {
            Image(
                bitmap = sharpWallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        // Preset wallpaper dim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = preset.dimAlpha))
        )

        // Mini Home Layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            // Mini status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("23:24", color = Color.White.copy(alpha = 0.8f), fontSize = 8.sp, fontFamily = fontFamily)
                Text("5G · 82%", color = Color.White.copy(alpha = 0.7f), fontSize = 8.sp, fontFamily = fontFamily)
            }

            Spacer(Modifier.height(14.dp))

            // Clock + Date in preset's font
            Text(
                text = "23:24",
                color = Color.White.copy(alpha = 0.98f),
                fontSize = 30.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = fontFamily,
                letterSpacing = (-0.8).sp
            )
            Text(
                text = "Wed, 9 Dec",
                color = Color.White.copy(alpha = 0.82f),
                fontSize = 9.5.sp,
                fontFamily = fontFamily
            )

            Spacer(Modifier.height(7.dp))

            // Mini Calendar Pill with preset glass
            PreviewGlassCard(
                blurredWallpaper = blurredWallpaper,
                blurFraction = blurFraction,
                tintColor = tintColor,
                tintAlpha = preset.tintAlpha,
                specularAlpha = preset.specularAlpha,
                cornerRadius = 12.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                    Text(
                        text = "10:00 · Design Review",
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 8.sp,
                        fontFamily = fontFamily,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(9.dp))

            // Mini Vinyl Strip Media Widget with preset glass
            PreviewGlassCard(
                blurredWallpaper = blurredWallpaper,
                blurFraction = blurFraction,
                tintColor = tintColor,
                tintAlpha = preset.tintAlpha,
                specularAlpha = preset.specularAlpha,
                cornerRadius = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 9.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Mini vinyl disc
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(accentColor.copy(alpha = 0.85f), Color(0xFF151822))
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF0A0C12))
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Midnight City",
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = fontFamily,
                            maxLines = 1
                        )
                        Text(
                            text = "M83",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 7.5.sp,
                            fontFamily = fontFamily,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.SkipPrevious, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(11.dp))
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(10.dp))
                            }
                            Icon(Icons.Rounded.SkipNext, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(11.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // User's real favorite apps in preset's font
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                previewApps.forEach { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        SquircleAppIcon(
                            app = app,
                            iconPackKey = settings.iconPackPackage,
                            loadIcon = loadIcon,
                            size = 20.dp,
                            cachedIconProvider = cachedIconProvider
                        )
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

@Composable
private fun PreviewGlassCard(
    blurredWallpaper: ImageBitmap?,
    blurFraction: Float,
    tintColor: Color,
    tintAlpha: Float,
    specularAlpha: Float,
    cornerRadius: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .clip(shape)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = specularAlpha.coerceIn(0.15f, 0.9f)),
                        Color.White.copy(alpha = (specularAlpha * 0.2f).coerceIn(0.04f, 0.25f)),
                        Color.White.copy(alpha = (specularAlpha * 0.55f).coerceIn(0.1f, 0.6f))
                    )
                ),
                shape = shape
            )
    ) {
        if (blurredWallpaper != null) {
            Image(
                bitmap = blurredWallpaper,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = blurFraction,
                modifier = Modifier.matchParentSize()
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(tintColor.copy(alpha = (tintAlpha + 0.10f).coerceIn(0.10f, 0.55f)))
        )
        content()
    }
}
