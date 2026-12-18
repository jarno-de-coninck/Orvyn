package com.glasslauncher

import com.glasslauncher.data.model.*
import com.glasslauncher.data.repository.SpaceSnapshot
import com.glasslauncher.ui.settings.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class SpaceTests {
    @Test
    fun studioControlsAreGroupedExactlyOnce() {
        val tabs = StudioGroup.entries.flatMap { it.tabs }
        assertEquals(StudioTab.entries.toSet(), tabs.toSet())
        assertEquals(tabs.size, tabs.toSet().size)
    }

    @Test
    fun livingFilterAndBadgesAgree() {
        assertEquals(4, livingArt.size)
        assertEquals(livingArt, LOOK_PRESETS.map { it.artwork }.filter(StudioThemeFilter.LIVING::matches).toSet())
        val categories = StudioThemeFilter.entries - setOf(StudioThemeFilter.ALL, StudioThemeFilter.LIVING)
        for (art in PresetArtwork.entries) assertEquals(1, categories.count { it.matches(art) })
    }

    @Test
    fun spaceRoundTripKeepsDeviceSettingsAndRestoresHome() {
        val home = LauncherSettings(motionSpeed = 1.4f, motionDetail = 0.6f, livingEnabled = true,
            topWidget = WidgetType.BUILT_IN_WEEK, clockStyle = ClockStyle.FLIP, widgetGapDp = 52)
        val snapshot = SpaceSnapshot(home.toSnapshot(), listOf(FavoriteAppEntity("a", 0, "My app")),
            listOf("BUILT_IN_FOCUS"), "KOI_POND")
        val copy = Json.decodeFromString<SpaceSnapshot>(Json.encodeToString(snapshot))
        assertEquals(snapshot, copy)
        val current = LauncherSettings(swipeRightPackage = "keep", quickNote = "My note",
            weatherCityName = "Utrecht", onboardingCompleted = true)
        val result = copy.restore(current)
        assertEquals("keep", result.swipeRightPackage)
        assertEquals("My note", result.quickNote)
        assertEquals("Utrecht", result.weatherCityName)
        assertTrue(result.onboardingCompleted)
        assertEquals(home.clockStyle, result.clockStyle)
        assertEquals(home.widgetGapDp, result.widgetGapDp)
        assertEquals(home.topWidget, result.topWidget)
        assertEquals(home.motionSpeed, result.motionSpeed)
        assertEquals(home.motionDetail, result.motionDetail)
        assertTrue(result.livingEnabled)
    }

    @Test
    fun stackRestorationKeepsHostIdsAndIgnoresMissingCards() {
        val first = WidgetStackItemEntity(42, WidgetType.APP_WIDGET, 101, "provider", 0, "Weather")
        val second = first.copy(id = 43, appWidgetId = 123, position = 1)
        val saved = SpaceSnapshot(LauncherSettingsSnapshot(), emptyList(),
            listOf("BUILT_IN_WEEK", "APP_WIDGET", "UNKNOWN", "BUILT_IN_FOCUS"))
        val result = saved.stack(listOf(first, second)) { it.name }
        assertEquals(listOf(101, 123), result.mapNotNull { it.appWidgetId })
        assertEquals(listOf(0, 1, 2, 3), result.map { it.position })
        assertEquals(2, saved.stack(emptyList()) { it.name }.size)
    }

    @Test
    fun motionIsOptInAndOlderBackupsStayStill() {
        val settings = Json.decodeFromString<LauncherSettingsSnapshot>("{}").applyTo(LauncherSettings())
        assertFalse(settings.livingEnabled)
        assertNull(settings.topWidget)
        val limited = settings.toSnapshot().copy(motionSpeed = -2f, motionDetail = 9f, topWidget = "APP_WIDGET").applyTo(settings)
        assertEquals(0.25f, limited.motionSpeed)
        assertEquals(1f, limited.motionDetail)
        assertNull(limited.topWidget)
    }
}
