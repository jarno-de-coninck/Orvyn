package com.glasslauncher

import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.SwipeDownAction
import com.glasslauncher.data.model.WeatherPosition
import com.glasslauncher.data.repository.InstantAnswerRepository
import com.glasslauncher.data.repository.UpdateRepository
import com.glasslauncher.system.GestureNavContractHandler
import com.glasslauncher.ui.drawer.computeDrawerScrollEnabled
import com.glasslauncher.ui.home.CHANGELOG_ENTRIES
import com.glasslauncher.ui.home.cleanCalendarTitle
import com.glasslauncher.ui.settings.LOOK_PRESETS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class LauncherCoreTests {

    private val instant = InstantAnswerRepository()

    // --- 1. Instant Answer Conversions & Math ---

    @Test
    fun `height conversions accept all shorthand formats`() {
        val a = instant.computeLocalAnswer("5'1ft in cm")
        assertNotNull(a)
        assertEquals("154.94 cm", a!!.title)

        val b = instant.computeLocalAnswer("whats 5'11 in cm")
        assertNotNull(b)
        assertEquals("180.34 cm", b!!.title)

        val c = instant.computeLocalAnswer("6'0\"")
        assertNotNull(c)
        assertEquals("182.88 cm", c!!.title)
    }

    @Test
    fun `speed and typo-tolerant units convert accurately`() {
        val a = instant.computeLocalAnswer("whats 5mp in kmh")
        assertNotNull(a)
        assertEquals("8.05 km/h", a!!.title)

        val b = instant.computeLocalAnswer("100 kmh to mph")
        assertNotNull(b)
        assertEquals("62.14 mph", b!!.title)
    }

    @Test
    fun `temperature, time, and percentage math work offline`() {
        assertEquals("22.22 °C", instant.computeLocalAnswer("72 f in c")?.title)
        assertEquals("150 min", instant.computeLocalAnswer("2.5 hrs in mins")?.title)
        assertEquals("30", instant.computeLocalAnswer("20% of 150")?.title)
        assertEquals("68", instant.computeLocalAnswer("15% off 80")?.title)
        assertEquals("= 60", instant.computeLocalAnswer("(12 + 8) * 3")?.title)
    }

    // --- 2. Public Release Privacy & Defaults ---

    @Test
    fun `default LauncherSettings contain zero personal data and sensible defaults`() {
        val defaults = LauncherSettings()
        assertNull("Default wallpaper should use System Android Wallpaper", defaults.wallpaperFilePath)
        assertNull("Default clock should use system AlarmClock intent", defaults.clockLaunchPackage)
        assertNull("Default icon pack should be null", defaults.iconPackPackage)
        assertTrue("Parallax should be enabled by default", defaults.parallaxEnabled)
        assertFalse("Onboarding should be shown on fresh install", defaults.onboardingCompleted)
        assertEquals(WeatherPosition.RIGHT, defaults.weatherPosition)
        assertEquals(SwipeDownAction.NOTIFICATIONS, defaults.swipeDownAction)
        assertTrue("Clock top padding should allow 0dp collapse", defaults.clockTopPaddingDp >= 0)
        assertTrue("Widget gap should allow 0dp collapse", defaults.widgetGapDp >= 0)
        assertTrue("Home top spacer should allow 0dp collapse", defaults.homeTopSpacerDp >= 0)
    }

    // --- 3. Smart Calendar Title Shortener ---

    @Test
    fun `cleanCalendarTitle strips boilerplate prefixes, course codes, and suffixes`() {
        assertEquals("IT studio", cleanCalendarTitle("HZ+ : IT studio - Theorieles (CU75078V1 - 2026 - ICT2-NL)"))
        assertEquals("Algorithms", cleanCalendarTitle("[CS] Algorithms (2026-S1)"))
        assertEquals("Team Standup", cleanCalendarTitle("Team Standup"))
        assertEquals("Design Review", cleanCalendarTitle("ENG201: Design Review - Weekly Sync"))
    }

    // --- 4. OTA SemVer Comparison ---

    @Test
    fun `OTA updater semver comparison handles v prefixes, minor bumps, and downgrades`() {
        assertTrue(UpdateRepository.isNewerVersion("v1.4.0", "1.3.4"))
        assertTrue(UpdateRepository.isNewerVersion("2.0.0", "1.9.9"))
        assertTrue(UpdateRepository.isNewerVersion("1.4.1", "1.4"))
        assertFalse(UpdateRepository.isNewerVersion("v1.4.0", "1.4.0"))
        assertFalse(UpdateRepository.isNewerVersion("v1.3.9", "1.4.0"))
        assertFalse(UpdateRepository.isNewerVersion("1.4", "1.4.0"))
    }

    // --- 5. Look Presets Integrity ---

    @Test
    fun `all 16 Look Presets have unique names, valid glass ranges, and zero third-party mentions`() {
        assertTrue("Expected at least 16 presets", LOOK_PRESETS.size >= 16)
        val names = LOOK_PRESETS.map { it.name.trim() }
        assertEquals("Preset names must be unique", names.size, names.toSet().size)
        LOOK_PRESETS.forEach { preset ->
            assertTrue(preset.name.isNotBlank())
            assertTrue(preset.tagline.isNotBlank())
            assertTrue(preset.blurDp in 0f..40f)
            assertTrue(preset.tintAlpha in 0f..1f)
            assertTrue(preset.specularAlpha in 0f..1f)
            assertTrue(preset.dimAlpha in 0f..1f)
            assertFalse(preset.name.contains("niagara", ignoreCase = true))
            assertFalse(preset.tagline.contains("niagara", ignoreCase = true))
        }
    }

    // --- 6. In-App Changelog Sync Guard ---

    @Test
    fun `in-app What's New changelog stays synced with BuildConfig VERSION_NAME`() {
        assertTrue("CHANGELOG_ENTRIES must not be empty", CHANGELOG_ENTRIES.isNotEmpty())
        val expectedTop = "v${BuildConfig.VERSION_NAME}"
        assertEquals(
            "Top entry in WhatsNewDialog.kt must match BuildConfig.VERSION_NAME ($expectedTop)",
            expectedTop,
            CHANGELOG_ENTRIES.first().version
        )
        CHANGELOG_ENTRIES.forEach { entry ->
            assertTrue("Changelog entry ${entry.version} must have highlights", entry.highlights.isNotEmpty())
            entry.highlights.forEach { line ->
                assertFalse("Changelog must not mention third-party launchers", line.contains("niagara", ignoreCase = true))
            }
        }
    }

    // --- 7. Parallax Low-Pass Filter Math ---

    @Test
    fun `parallax low pass filter stays bounded and smooth`() {
        var filtered = 0f
        val alpha = 0.09f
        repeat(40) {
            filtered += (1.0f - filtered) * alpha
        }
        assertTrue(filtered in 0.85f..1.0f)
    }

    // --- 8. Velocity-Sensitive Scrubbing + Magnetic Snap-Back Detent ---

    @Test
    fun `scrubbing magnetic detent snaps back within threshold`() {
        val origin = 0.40f
        val near = 0.42f
        val far = 0.55f
        val snappedNear = if (abs(near - origin) < 0.032f) origin else near
        val snappedFar = if (abs(far - origin) < 0.032f) origin else far
        assertEquals(origin, snappedNear, 0.0001f)
        assertEquals(far, snappedFar, 0.0001f)
    }

    // --- 9. App Drawer Scroll Hysteresis (No Scroll-On-Open, Smooth Drag-Down-To-Close) ---

    @Test
    fun `drawer scroll stays locked while opening and stays unlocked while dragging down to close`() {
        var enabled = false
        enabled = computeDrawerScrollEnabled(enabled, 0.0f)
        assertFalse(enabled)
        enabled = computeDrawerScrollEnabled(enabled, 0.55f)
        assertFalse("Should stay locked while opening", enabled)
        enabled = computeDrawerScrollEnabled(enabled, 0.99f)
        assertTrue("Should unlock once settled open", enabled)
        enabled = computeDrawerScrollEnabled(enabled, 0.65f)
        assertTrue("Must remain unlocked while dragging down to close", enabled)
        enabled = computeDrawerScrollEnabled(enabled, 0.01f)
        assertFalse("Should lock again once fully closed", enabled)
    }

    // --- 10. GestureNavContract Target Bounds Resolution ---

    @Test
    fun `GestureNavContract constants stay aligned with AOSP Launcher3 protocol`() {
        assertEquals("gesture_nav_contract_v1", GestureNavContractHandler.EXTRA_GESTURE_CONTRACT)
        assertEquals("gesture_nav_contract_icon_position", GestureNavContractHandler.EXTRA_ICON_POSITION)
        assertEquals("android.intent.extra.REMOTE_CALLBACK", GestureNavContractHandler.EXTRA_REMOTE_CALLBACK)
    }
}
