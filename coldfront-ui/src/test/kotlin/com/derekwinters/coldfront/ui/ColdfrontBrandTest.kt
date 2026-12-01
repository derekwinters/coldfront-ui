package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** The brand presets (docs/spec/color.md, COLOR-012, COLOR-030, COLOR-031). Plain JVM. */
class ColdfrontBrandTest {

    // COLOR-030
    @Test
    fun hasTheFiveBrands() {
        assertEquals(
            listOf("Interval", "Water", "Stretch", "Chores", "Vocabulary"),
            ColdfrontBrand.entries.map { it.name },
        )
    }

    // COLOR-030
    @Test
    fun colorsPicksTheMode() {
        ColdfrontBrand.entries.forEach { brand ->
            assertSame(brand.dark, brand.colors(darkTheme = true))
            assertSame(brand.light, brand.colors(darkTheme = false))
            assertTrue("${brand.name}: dark and light are the same set", brand.dark != brand.light)
        }
    }

    // COLOR-012: a value each app ships, per brand, from the generated sets.
    @Test
    fun presetsCarryTheirAppsValues() {
        assertEquals(Color(0xFF2ECC71), ColdfrontBrand.Interval.dark.accent)
        assertEquals(Color(0xFF121212), ColdfrontBrand.Interval.dark.onAccent)
        assertEquals(Color(0xFF1361A7), ColdfrontBrand.Water.dark.accent)
        assertEquals(Color(0xFF818589), ColdfrontBrand.Water.dark.ideal)
        assertEquals(Color(0xFFF5F5F5), ColdfrontBrand.Water.dark.onAccent)
        assertEquals(Color(0xFF7FD8C1), ColdfrontBrand.Stretch.dark.accent)
        assertEquals(Color(0xFF2E7D6B), ColdfrontBrand.Stretch.light.accent)
        assertEquals(Color(0xFF8A5A2B), ColdfrontBrand.Stretch.light.recovery)
        assertEquals(Color(0xFF080C14), ColdfrontBrand.Chores.dark.bg)
        assertEquals(Color(0xFF3574B3), ColdfrontBrand.Chores.dark.accent)
        assertEquals(Color(0xFF8B6914), ColdfrontBrand.Chores.light.accent)
        assertEquals(Color(0xFFFFFFFF), ColdfrontBrand.Chores.light.onAccent)
        assertEquals(Color(0xFFC9A84C), ColdfrontBrand.Chores.light.points)
    }

    // COLOR-031
    @Test
    fun darkSetsAreDarkAndLightSetsAreLight() {
        ColdfrontBrand.entries.forEach { brand ->
            assertTrue("${brand.name} dark bg is not darker than fg", wcagLuminance(brand.dark.bg) < wcagLuminance(brand.dark.fg))
            assertTrue("${brand.name} light bg is not lighter than fg", wcagLuminance(brand.light.bg) > wcagLuminance(brand.light.fg))
        }
    }
}
