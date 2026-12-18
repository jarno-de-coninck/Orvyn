package com.glasslauncher.ui.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.R
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.saveable.rememberSaveable
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.WidgetType
import com.glasslauncher.data.repository.HomeSpace
import com.glasslauncher.ui.widgets.widgetNames

internal enum class StudioThemeFilter(@StringRes val labelRes: Int) {
    ALL(R.string.studio_filter_all),
    LIVING(R.string.living),
    ILLUSTRATED(R.string.illustrated),
    REALISTIC(R.string.studio_filter_realistic),
    SIGNATURE(R.string.studio_filter_signature),
    CLASSIC(R.string.studio_filter_classic)
}

private val ILLUSTRATIONS = setOf(
    PresetArtwork.KOI_POND,
    PresetArtwork.ORBITAL_DAWN,
    PresetArtwork.SAKURA_TRAM,
    PresetArtwork.SIGNAL_PEAK,
    PresetArtwork.DECO_NOCTURNE,
    PresetArtwork.CITRUS_PRESS
)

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

internal fun StudioThemeFilter.matches(art: PresetArtwork): Boolean = when (this) {
    StudioThemeFilter.ALL -> true
    StudioThemeFilter.LIVING -> art in livingArt
    StudioThemeFilter.ILLUSTRATED -> art in ILLUSTRATIONS
    StudioThemeFilter.REALISTIC -> art in REALISTIC_ARTWORKS
    StudioThemeFilter.SIGNATURE -> art in SIGNATURE_ARTWORKS
    StudioThemeFilter.CLASSIC -> art !in ILLUSTRATIONS && art !in REALISTIC_ARTWORKS && art !in SIGNATURE_ARTWORKS
}

@Composable
internal fun ThemeMenu(selected: StudioThemeFilter, accent: Color, onClick: (StudioThemeFilter) -> Unit) {
    ChoiceMenu(StudioThemeFilter.entries, selected, accent, { it.labelRes }, onClick)
}

@Composable
internal fun PartMenu(selected: ThemePart, accent: Color, onClick: (ThemePart) -> Unit) {
    ChoiceMenu(ThemePart.entries, selected, accent, { it.labelRes }, onClick)
}

@Composable
private fun <T> ChoiceMenu(
    choices: List<T>, selected: T, accent: Color, label: (T) -> Int, onClick: (T) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        StudioPill(stringResource(label(selected)) + " ▾", true, accent) { open = true }
        DropdownMenu(
            expanded = open, onDismissRequest = { open = false }, containerColor = Color(0xFF1E2430)
        ) {
            choices.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(label(option)),
                        color = if (option == selected) accent else Color.White) },
                    onClick = { open = false; onClick(option) }
                )
            }
        }
    }
}

@Composable
internal fun ThemeSearch(query: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = query, onValueChange = { onChange(it.take(50)) }, singleLine = true,
        cursorBrush = SolidColor(Color.White), textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        decorationBox = { content ->
            Box {
                if (query.isEmpty()) Text(stringResource(R.string.search_theme),
                    color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                content()
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TopWidgetPicker(settings: LauncherSettings,
    onPick: (WidgetType?) -> Unit) {
    val accent = Color(settings.palette.accentArgb)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        StudioPill(stringResource(R.string.widget_off), settings.topWidget == null, accent) { onPick(null) }
        widgetNames.forEach { (type, res) ->
            if (type != WidgetType.BUILT_IN_MEDIA) {
                StudioPill(stringResource(res), settings.topWidget == type, accent) { onPick(type) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SpacePanel(active: HomeSpace, accent: Color,
    onSwitch: (HomeSpace, Boolean) -> Unit) {
    var artwork by rememberSaveable { mutableStateOf(false) }
    StudioGlassCard(stringResource(R.string.spaces)) {
        Text(stringResource(R.string.space_hint),
            color = Color.White.copy(alpha = 0.78f), fontSize = 13.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HomeSpace.entries.forEach { space ->
                val res = when (space) {
                    HomeSpace.PERSONAL -> R.string.space_personal
                    HomeSpace.WORK -> R.string.space_work
                    HomeSpace.PLAY -> R.string.space_play
                    HomeSpace.SLEEP -> R.string.space_sleep
                }
                StudioPill(stringResource(res), space == active, accent) { onSwitch(space, artwork) }
            }
        }
        StudioSwitch(stringResource(R.string.space_art), artwork, accent) { artwork = it }
    }
}
