package com.glasslauncher.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.BuildConfig
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.ui.glass.GlassDialogCloseButton
import com.glasslauncher.ui.glass.GlassDialogTokens
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState

internal data class ChangelogEntry(
    val version: String,
    /** English text; older versions are shown in English as history. */
    val highlights: List<String>,
    /** Translated lines for the latest version (a string array), shown instead when set. */
    @androidx.annotation.ArrayRes val highlightsRes: Int? = null
)

internal val CHANGELOG_ENTRIES = listOf(
    ChangelogEntry(
        version = "v1.4.9",
        highlightsRes = com.glasslauncher.R.array.whats_new_latest,
        highlights = listOf(
            "Live Studio: customize layout, spacing, clock, icons, font, glass, media, and themes with a true 1:1 preview over your live wallpaper",
            "40 built-in themes with 15 new realistic atmospheric and signature looks, 4 Home app layouts, and independent clock alignment",
            "3 new music player styles (6 total): Cassette Deck with album-art label, Minimal Wave with draggable equalizer timeline, and Floating Pill",
            "3 new built-in Liquid Glass widgets (Battery, Quick Note, Focus Timer) in the Widget Stack",
            "26 icon styles including Lux Dark, Colored Line, White Line, Soft Pastel, sharper Colorful Glass, and live symbol color, size, opacity, and label styling",
            "Fixed Lock Screen wallpaper setting on Android 14 and removed stale orb backdrops from Settings previews when using a live wallpaper"
        )
    ),
    ChangelogEntry(
        version = "v1.4.8",
        highlights = listOf(
            "Depth-effect clock behind your wallpaper subject and a Bold clock toggle for every clock style",
            "Day-grouped upcoming calendar popup with tappable day headers, live Now highlights, and quick-add (+)",
            "Calmer weather popup with a cleaner hero layout, inline stats, and manual refresh",
            "Full Backup & Restore v2 sharing one atomic settings engine with Saved Themes",
            "Reliable Home swipe left/right around apps, frameless folder styling, drawer auto-scroll, tap-to-copy answers, and exact-name hidden app search"
        )
    ),
    ChangelogEntry(
        version = "v1.4.7",
        highlights = listOf(
            "Orvyn speaks Dutch, French and German, and follows your phone's language",
            "Settings grouped into Look, Home and System, and every visual choice shown as a mini Home preview",
            "9 new themes and wallpapers (25 each), and set any built-in wallpaper on Home, Lock or both",
            "New clock styles: Split, Neon, Outline and Words, plus date formats",
            "Sticker icons, accent-colored icon styles, and new shapes (Hexagon, Diamond, Leaf, Flower)"
        )
    ),
    ChangelogEntry(
        version = "v1.4.6",
        highlights = listOf(
            "Uninstall apps by long-pressing them on the Home screen or in the App Drawer",
            "Long-press in the App Drawer now opens the full app menu instead of toggling Favorite",
            "Orvyn always shows your Android wallpaper. Themes and photos you pick are set as your Android wallpaper",
            "Weather uses your approximate location, so it stays correct on a VPN",
            "New weather location picker: search any city or postcode, or keep using your approximate location",
            "Drawer search keeps typing on your phone while it matches an app, and ranks names that start with your text first",
            "Slightly bigger music disc",
            "Compact long-press menu with one row of round buttons",
            "Matching glass cards for all widgets, and see-through pop-ups again",
            "Rename apps and folders in place by tapping their name",
            "Custom icons for apps and folders, and hold-and-drag to reorder",
            "Colors that follow your wallpaper, a new Themes page and weather line options",
            "Swipe down opens notifications without Accessibility, plus optional swipe left and right",
            "Zoom and place wallpaper photos, with a one-tap wallpaper history",
            "Clearing a notification preview clears that app from the shade, and tidier gesture settings",
            "Swipe through live music player previews in Settings"
        )
    ),
    ChangelogEntry(
        version = "v1.4.5",
        highlights = listOf(
            "Implemented Android GestureNavContract (gesture_nav_contract_v1) with live Home icon bounds for smoother app-close animations across Android 13 to 16+",
            "Deferred widget binding past Frame 0 and removed conflicting transition override for snappier return to Home"
        )
    ),
    ChangelogEntry(
        version = "v1.4.4",
        highlights = listOf(
            "Fixed dragging the App Drawer down to close smoothly while keeping accidental scroll-on-open locked",
            "OTA updater now prefers Orvyn-*.apk release assets"
        )
    ),
    ChangelogEntry(
        version = "v1.4.3",
        highlights = listOf(
            "Smoother home-return spring settle when closing apps across Android 13, 14, 15, and 16+",
            "Added smooth scale/fade app launch transitions and Android 14+ native predictive back support"
        )
    ),
    ChangelogEntry(
        version = "v1.4.2",
        highlights = listOf(
            "Fixed App Drawer accidentally scrolling down while swiping up to open (locks list scroll until settled and always starts cleanly at the top)",
            "Added StatusBarManager fallback for swipe-down notification shade when Accessibility Service is inactive",
            "Added 1-tap Set as Default Launcher prompt in onboarding and a dismissible Home banner when Orvyn isn't default"
        )
    ),
    ChangelogEntry(
        version = "v1.4.1",
        highlights = listOf(
            "Updated the Orvyn adaptive and monochrome app icon to the obsidian-blue orbital-ring design",
            "Pointed the in-app OTA updater to the renamed Orvyn GitHub repository"
        )
    ),
    ChangelogEntry(
        version = "v1.4.0",
        highlights = listOf(
            "Rebranded to Orvyn Launcher with bespoke orbital-ring adaptive & monochrome icons",
            "Live Figma-style Spacing Editor (↕ Spacing) with exact 0dp rulers & smooth screen-space dragging",
            "Reorganized 7-category Settings hub with live mini home preview & real-icon style cards",
            "Smart-shortened calendar header, configurable Weather position, and custom Clock tap app picker",
            "Automatic 30-minute background OTA update check with a floating glass update pill"
        )
    ),
    ChangelogEntry(
        version = "v1.3.0",
        highlights = listOf(
            "16 full-screen themes that apply native Android wallpapers, matching glass tints, clocks & icon styles",
            "My Saved Themes: snapshot and restore custom wallpaper photos + full launcher setups in 1 tap",
            "Studio Icon Engine: 6 icon shapes (including organic Pebble), 7 built-in filters, and third-party Icon Packs",
            "Fixed 3D gyroscope parallax (wallpaper-only motion, steady icons) & swipe-to-dismiss inline notifications"
        )
    ),
    ChangelogEntry(
        version = "v1.2.0",
        highlights = listOf(
            "Restored frosted glass blur on pop-ups over live Android system wallpapers",
            "Fixed hold-and-drag velocity scrubbing on the floating vinyl player",
            "Fixed Previous Track skipping reliably on Spotify & YT Music",
            "Upgraded Look Presets studio to 10 distinct themes with custom backdrops & clock styles"
        )
    ),
    ChangelogEntry(
        version = "v1.1.0",
        highlights = listOf(
            "Interactive intro with live permission checkmarks & home app picker",
            "Most Used Apps mode (dynamically surfaces your top weekly apps)",
            "Double-tap empty wallpaper space to lock screen",
            "Hold & drag left/right on the floating vinyl player to seek",
            "Split weather header with alternating rain timing & intensity + 6h rain chart",
            "Inline Quick-Reply in swipe-right pop-ups, Quick Contacts, and Flashlight/Sound toggles"
        )
    ),
    ChangelogEntry(
        version = "v1.0.0",
        highlights = listOf(
            "Frosted glass UI with Haze blur, gyroscope parallax, and AGSL specular borders",
            "Floating spinning vinyl player with AGSL burn-dissolve transitions",
            "App Drawer with instant math, units, currency, and Wikipedia/DuckDuckGo cards",
            "Live-synced calendar locations, Look Presets studio, and JSON backup/restore"
        )
    )
)

@Composable
fun WhatsNewOverlay(
    hazeState: HazeState,
    settings: LauncherSettings,
    tiltXProvider: () -> Float,
    tiltYProvider: () -> Float,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = GlassDialogTokens.ScrimAlpha))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = GlassDialogTokens.HorizontalMargin),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = GlassDialogTokens.CornerRadius,
            blurRadius = GlassDialogTokens.blurRadius(settings),
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = (settings.glassTintAlpha + 0.32f).coerceIn(0.36f, 0.62f),
            specularAlpha = settings.specularBorderAlpha,
            tiltXProvider = tiltXProvider,
            tiltYProvider = tiltYProvider,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(GlassDialogTokens.ContentPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(settings.palette.accentArgb),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = androidx.compose.ui.res.stringResource(com.glasslauncher.R.string.whats_new_title, BuildConfig.VERSION_NAME),
                            color = Color.White,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    GlassDialogCloseButton(
                        onClick = onDismiss,
                        contentDescription = androidx.compose.ui.res.stringResource(com.glasslauncher.R.string.action_close)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CHANGELOG_ENTRIES.forEach { entry ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.07f))
                                .padding(horizontal = 13.dp, vertical = 11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = entry.version,
                                color = Color(0xFF7DD3FC),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            val lines = entry.highlightsRes?.let { androidx.compose.ui.res.stringArrayResource(it).toList() } ?: entry.highlights
                            lines.forEach { line ->
                                Text(
                                    text = "• $line",
                                    color = Color.White.copy(alpha = 0.86f),
                                    fontSize = 12.5.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.94f))
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = androidx.compose.ui.res.stringResource(com.glasslauncher.R.string.action_got_it),
                        color = Color(0xFF0A0C12),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
