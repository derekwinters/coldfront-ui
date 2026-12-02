package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The accents and the theme they colour (docs/spec/color.md, COLOR-012, COLOR-013, COLOR-030 to
 * COLOR-033). Plain JVM.
 */
class ColdfrontAccentTest {

    // COLOR-030
    @Test
    fun hasTheSixAccentsInNameOrder() {
        assertEquals(
            listOf("Blue", "Gold", "Green", "Pink", "Teal", "Violet"),
            ColdfrontAccent.entries.map { it.name },
        )
    }

    // COLOR-030
    @Test
    fun colorPicksTheMode() {
        ColdfrontAccent.entries.forEach { accent ->
            assertEquals(accent.dark, accent.color(darkTheme = true))
            assertEquals(accent.light, accent.color(darkTheme = false))
            assertTrue("${accent.name}: dark and light are the same colour", accent.dark != accent.light)
        }
    }

    // COLOR-013: the curated values, from the generated Kotlin.
    @Test
    fun accentsCarryTheirValues() {
        val expected = mapOf(
            ColdfrontAccent.Blue to (0xFF5B9FE0 to 0xFF1361A7),
            ColdfrontAccent.Gold to (0xFF9D7717 to 0xFF8B6914),
            ColdfrontAccent.Green to (0xFF2ECC71 to 0xFF1B7F44),
            ColdfrontAccent.Pink to (0xFFE9208D to 0xFFDB1581),
            ColdfrontAccent.Teal to (0xFF7FD8C1 to 0xFF2E7D6B),
            ColdfrontAccent.Violet to (0xFF9B8AFB to 0xFF5B3FD0),
        )
        expected.forEach { (accent, values) ->
            assertEquals("${accent.name} dark", Color(values.first), accent.dark)
            assertEquals("${accent.name} light", Color(values.second), accent.light)
        }
    }

    // COLOR-031: the default is the launcher-icon blue, named by tokens/theme/default-accent.json.
    @Test
    fun theDefaultIsBlue() {
        assertSame(ColdfrontAccent.Blue, ColdfrontAccent.Default)
    }

    // COLOR-032: the accent changes the accent and nothing else.
    @Test
    fun anAccentChangesOnlyTheAccent() {
        listOf(true, false).forEach { dark ->
            val base = if (dark) ThemeDark else ThemeLight
            ColdfrontAccent.entries.forEach { accent ->
                val colors = themeColors(accent, dark)
                assertEquals(accent.color(dark), colors.accent)
                assertEquals(base.copy(accent = accent.color(dark)), colors)
                assertEquals(colors, accent.theme(dark))
            }
        }
    }

    // COLOR-012: the shared neutral sets, as the dark-only apps ship them and their light mirror.
    @Test
    fun theThemeIsTheSharedNeutralSet() {
        val dark = themeColors(ColdfrontAccent.Default, darkTheme = true)
        assertEquals(Color(0xFF121212), dark.bg)
        assertEquals(Color(0xFFF5F5F5), dark.fg)
        assertEquals(Color(0xFF262626), dark.chip)
        assertEquals(Color(0xFF121212), dark.onAccent)
        assertEquals(Color(0xFFF5C518), dark.recovery)
        assertEquals(Color(0xFFE53D39), dark.destructive)
        val light = themeColors(ColdfrontAccent.Default, darkTheme = false)
        assertEquals(Color(0xFFFAFAFA), light.bg)
        assertEquals(Color(0xFF121212), light.fg)
        assertEquals(Color(0xFFECECEC), light.chip)
        assertEquals(Color(0xFFFAFAFA), light.onAccent)
        assertEquals(Color(0xFFA78300), light.recovery)
        assertEquals(Color(0xFF8B6914), light.points)
    }

    // COLOR-033
    @Test
    fun theDarkThemeIsDarkAndTheLightThemeIsLight() {
        assertTrue("dark bg is not darker than fg", wcagLuminance(ThemeDark.bg) < wcagLuminance(ThemeDark.fg))
        assertTrue("light bg is not lighter than fg", wcagLuminance(ThemeLight.bg) > wcagLuminance(ThemeLight.fg))
    }
}
