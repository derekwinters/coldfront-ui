package com.derekwinters.coldfront.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

/** The roles mapped onto Material 3 (docs/spec/color.md, COLOR-060). Plain JVM. */
class ColorSchemeMappingTest {

    private fun assertMapped(colors: ColdfrontColors, scheme: ColorScheme) {
        assertEquals(colors.accent, scheme.primary)
        assertEquals(colors.onAccent, scheme.onPrimary)
        assertEquals(colors.bg, scheme.background)
        assertEquals(colors.bg, scheme.surface)
        assertEquals(colors.fg, scheme.onBackground)
        assertEquals(colors.fg, scheme.onSurface)
        assertEquals(colors.chip, scheme.surfaceVariant)
        assertEquals(colors.dim, scheme.onSurfaceVariant)
        assertEquals(colors.line, scheme.outline)
        assertEquals(colors.destructive, scheme.error)
    }

    // COLOR-060
    @Test
    fun everyThemeMapsItsRoles() {
        everyTheme.forEach { (_, colors) -> assertMapped(colors, coldfrontColorScheme(colors)) }
    }

    // COLOR-060: roles the mapping leaves alone come from the baseline of the set's own mode.
    @Test
    fun aDarkSetStartsFromMaterialsDarkBaseline() {
        val scheme = coldfrontColorScheme(themeColors(ColdfrontAccent.Default, darkTheme = true))
        assertEquals(darkColorScheme().secondary, scheme.secondary)
        assertEquals(darkColorScheme().inverseSurface, scheme.inverseSurface)
    }

    // COLOR-060
    @Test
    fun aLightSetStartsFromMaterialsLightBaseline() {
        val scheme = coldfrontColorScheme(themeColors(ColdfrontAccent.Default, darkTheme = false))
        assertEquals(lightColorScheme().secondary, scheme.secondary)
        assertEquals(lightColorScheme().inverseSurface, scheme.inverseSurface)
    }

    // COLOR-060: onError is whichever of fg and bg contrasts more with destructive.
    @Test
    fun onErrorIsTheMoreContrastingInk() {
        val water = themeColors(ColdfrontAccent.Default, darkTheme = true) // #E53D39: bg 4.5:1, fg 3.8:1
        assertEquals(water.bg, coldfrontColorScheme(water).onError)
        val deepRed = water.copy(destructive = Color(0xFF8B0000)) // fg far ahead of bg
        assertEquals(deepRed.fg, coldfrontColorScheme(deepRed).onError)
    }
}
