package com.glasslauncher.data.repository

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

internal const val MAX_THEME_BYTES = 16 * 1024

@Serializable
private data class OrvynThemeFile(val orvynThemeVersion: Int, val theme: SavedTheme)

internal fun SavedTheme.shareJson(): String {
    val portable = copy(
        id = "", createdAt = 0L, name = name.take(80),
        wallpaperPath = null, iconPackPackage = null
    )
    return Json.encodeToString(OrvynThemeFile(1, portable))
}

internal fun parseSharedTheme(raw: String): SavedTheme {
    require(raw.length <= MAX_THEME_BYTES)
    val file = Json.decodeFromString<OrvynThemeFile>(raw)
    require(file.orvynThemeVersion == 1)
    return with(file.theme) {
        require(wallpaperPath == null && iconPackPackage == null)
        require(name.isNotBlank() && name.length <= 80 && name.none { it.isISOControl() })
        require(wallpaperDimAlpha in 0f..1f && parallaxIntensity in 0f..2f)
        require(glassBlurRadiusDp in 0f..48f && glassTintAlpha in 0f..1f && specularBorderAlpha in 0f..1f)
        require(clockSizeScale in 0.5f..2f && iconSizeDp in 16..80 && appLabelSizeSp in 8..32)
        require(appListSpacingDp in 0..40 && iconBgAlpha in 0f..1f && iconGlyphScale in 0.5f..1.5f)
        require(listOfNotNull(clockTopPaddingDp, widgetGapDp).all { it in 0..240 })
        require(homeTopSpacerDp == null || homeTopSpacerDp in -18..140)
        require(widgetStackHeightDp == null || widgetStackHeightDp in 40..500)
        copy(id = "theme_${UUID.randomUUID()}", createdAt = System.currentTimeMillis())
    }
}
