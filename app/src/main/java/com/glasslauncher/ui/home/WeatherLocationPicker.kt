package com.glasslauncher.ui.home

import com.glasslauncher.R
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.repository.WeatherCity
import com.glasslauncher.ui.glass.LiquidGlassSurface
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs

/**
 * Full-height weather location picker. The search field sits at the top of the screen so the
 * keyboard never covers it, and results show region + country so same-named towns are easy to
 * tell apart.
 */
@Composable
fun WeatherLocationPicker(
    hazeState: HazeState,
    settings: LauncherSettings,
    search: CitySearchState,
    hasLocationPermission: Boolean,
    onQueryChanged: (String) -> Unit,
    onSelectCity: (WeatherCity) -> Unit,
    onUseAutomatic: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val accent = Color(settings.palette.accentArgb)
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focusRequester.requestFocus() } }
    val isAutomatic = settings.weatherCityLat == null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .statusBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        LiquidGlassSurface(
            hazeState = hazeState,
            cornerRadius = 26.dp,
            blurRadius = (settings.glassBlurRadiusDp + 8f).coerceAtMost(24f).dp,
            tintColor = Color(settings.palette.tintArgb),
            tintAlpha = (settings.glassTintAlpha + 0.20f).coerceAtMost(0.50f),
            specularAlpha = settings.specularBorderAlpha,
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
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = stringResource(R.string.loc_title),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.10f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Close, stringResource(R.string.action_close), tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(16.dp))
                    }
                }

                // Search field
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.30f))
                        .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Search, null, tint = Color.White.copy(alpha = 0.70f), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (search.query.isEmpty()) {
                            Text(stringResource(R.string.loc_search_hint), fontSize = 14.sp, color = Color.White.copy(alpha = 0.42f), maxLines = 1)
                        }
                        BasicTextField(
                            value = search.query,
                            onValueChange = onQueryChanged,
                            singleLine = true,
                            textStyle = TextStyle(color = Color.White, fontSize = 14.5.sp),
                            cursorBrush = SolidColor(accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                        )
                    }
                    if (search.query.isNotEmpty()) {
                        Icon(
                            Icons.Rounded.Close,
                            stringResource(R.string.action_clear),
                            tint = Color.White.copy(alpha = 0.60f),
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .clickable { onQueryChanged("") }
                        )
                    }
                }

                LocationOptionRow(
                    icon = Icons.Rounded.MyLocation,
                    title = stringResource(R.string.loc_use_approx),
                    subtitle = if (hasLocationPermission) stringResource(R.string.loc_rounded) else stringResource(R.string.loc_rounded_ask),
                    selected = isAutomatic,
                    accent = accent,
                    onClick = onUseAutomatic
                )
                if (!isAutomatic && settings.weatherCityName != null && search.query.isBlank()) {
                    LocationOptionRow(
                        icon = Icons.Rounded.LocationCity,
                        title = settings.weatherCityName,
                        subtitle = stringResource(R.string.loc_fixed_hint),
                        selected = true,
                        accent = accent,
                        onClick = onDismiss
                    )
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.10f))

                val status = when {
                    search.query.trim().length < 2 -> stringResource(R.string.loc_min_letters)
                    search.isSearching -> stringResource(R.string.loc_searching)
                    search.failed -> stringResource(R.string.loc_offline)
                    search.results.isEmpty() -> stringResource(R.string.loc_no_match, search.query.trim())
                    else -> null
                }
                if (status != null) {
                    Text(status, fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.60f), modifier = Modifier.padding(vertical = 4.dp))
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(search.results, key = { "${it.latitude},${it.longitude},${it.name}" }) { city ->
                            val isCurrent = !isAutomatic &&
                                abs((settings.weatherCityLat ?: 0.0) - city.latitude) < 0.001 &&
                                abs((settings.weatherCityLon ?: 0.0) - city.longitude) < 0.001
                            LocationOptionRow(
                                icon = Icons.Rounded.LocationCity,
                                title = city.name,
                                subtitle = city.detail,
                                selected = isCurrent,
                                accent = accent,
                                onClick = { onSelectCity(city) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LocationOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (selected) accent else Color.White.copy(alpha = 0.75f), modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = Color.White.copy(alpha = 0.58f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (selected) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Rounded.Check, stringResource(R.string.state_selected), tint = accent, modifier = Modifier.size(18.dp))
        }
    }
}
