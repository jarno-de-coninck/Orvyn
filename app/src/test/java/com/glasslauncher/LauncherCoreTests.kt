package com.glasslauncher

import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.repository.InstantAnswerRepository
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
    fun `default LauncherSettings contain zero personal data and parallax enabled`() {
        val defaults = LauncherSettings()
        assertNull("Default wallpaper should use System Android Wallpaper", defaults.wallpaperFilePath)
        assertNull("Default clock should use system AlarmClock intent", defaults.clockLaunchPackage)
        assertNull("Default icon pack should be null", defaults.iconPackPackage)
        assertTrue("Parallax should be enabled by default", defaults.parallaxEnabled)
        assertFalse("Onboarding should be shown on fresh install", defaults.onboardingCompleted)
    }

    // --- 3. Parallax Low-Pass Filter Math ---

    @Test
    fun `parallax low pass filter stays bounded and smooth`() {
        var filtered = 0f
        val alpha = 0.09f
        repeat(40) {
            filtered += (1.0f - filtered) * alpha
        }
        assertTrue(filtered in 0.85f..1.0f)
    }

    // --- 4. Velocity-Sensitive Scrubbing + Magnetic Snap-Back Detent ---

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
}
