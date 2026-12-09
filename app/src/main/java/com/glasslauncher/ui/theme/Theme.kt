package com.glasslauncher.ui.theme

import androidx.annotation.FontRes
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.glasslauncher.R
import com.glasslauncher.data.model.LauncherFont

private val AmoledColorScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF06131C),
    secondary = Color(0xFFA1A1AA),
    background = Color.Black,
    surface = Color(0xFF0A0C10),
    onBackground = Color(0xFFF4F4F5),
    onSurface = Color(0xFFF4F4F5),
    surfaceVariant = Color(0xFF141820),
    onSurfaceVariant = Color(0xFFA1A1AA)
)

@OptIn(ExperimentalTextApi::class)
private fun variableFontFamily(@FontRes resId: Int): FontFamily = FontFamily(
    Font(resId, FontWeight.ExtraLight, variationSettings = FontVariation.Settings(FontVariation.weight(200))),
    Font(resId, FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300))),
    Font(resId, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(resId, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(resId, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(resId, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)

private val InterFamily by lazy { variableFontFamily(R.font.inter) }
private val OutfitFamily by lazy { variableFontFamily(R.font.outfit) }
private val SpaceGroteskFamily by lazy { variableFontFamily(R.font.space_grotesk) }
private val PlusJakartaFamily by lazy { variableFontFamily(R.font.plus_jakarta_sans) }
private val SoraFamily by lazy { variableFontFamily(R.font.sora) }
private val JetBrainsMonoFamily by lazy { variableFontFamily(R.font.jetbrains_mono) }

fun LauncherFont.toFontFamily(): FontFamily = when (this) {
    LauncherFont.INTER -> InterFamily
    LauncherFont.OUTFIT -> OutfitFamily
    LauncherFont.SPACE_GROTESK -> SpaceGroteskFamily
    LauncherFont.PLUS_JAKARTA -> PlusJakartaFamily
    LauncherFont.SORA -> SoraFamily
    LauncherFont.JETBRAINS_MONO -> JetBrainsMonoFamily
    LauncherFont.SYSTEM -> FontFamily.Default
}

@Composable
fun GlassLauncherTheme(
    font: LauncherFont = LauncherFont.OUTFIT,
    content: @Composable () -> Unit
) {
    val fontFamily = remember(font) { font.toFontFamily() }
    val typography = remember(fontFamily) {
        val base = Typography()
        Typography(
            displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
            displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
            displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
            headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
            headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
            headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
            titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
            titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
            titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
            bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
            bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
            bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
            labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
            labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
            labelSmall = base.labelSmall.copy(fontFamily = fontFamily)
        )
    }

    MaterialTheme(
        colorScheme = AmoledColorScheme,
        typography = typography
    ) {
        CompositionLocalProvider(
            LocalTextStyle provides LocalTextStyle.current.copy(fontFamily = fontFamily),
            content = content
        )
    }
}
