package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

/** chores' nine-slot runtime palette (docs/spec/color.md, COLOR-070). Plain JVM. */
class ChoresPaletteTest {

    // tokens/brand/chores/themes/dark.json
    private val dark = ColdfrontColors.fromChoresPalette(
        background = Color(0xFF080C14),
        surface = Color(0xFF16202E),
        surface2 = Color(0xFF1E2D40),
        primary = Color(0xFF3574B3),
        secondary = Color(0xFF4A5568),
        accent = Color(0xFF73B1DD),
        success = Color(0xFF3DB87A),
        warning = Color(0xFFE8A930),
        error = Color(0xFFE05C6A),
    )

    // COLOR-070: chores' own dark palette is exactly the chores dark preset.
    @Test
    fun choresDarkPaletteIsTheDarkPreset() {
        assertEquals(ColdfrontBrand.Chores.dark, dark)
    }

    // COLOR-070: chores' paper palette (themes/paper.json) is exactly the chores light preset: its
    // error carries the adjusted #CD2B2B (COLOR-014), made in chores' tree (TOK-066).
    @Test
    fun choresPaperPaletteIsTheLightPreset() {
        val paper = ColdfrontColors.fromChoresPalette(
            background = Color(0xFFF0EDE6),
            surface = Color(0xFFFAF8F3),
            surface2 = Color(0xFFF5F0E9),
            primary = Color(0xFF8B6914),
            secondary = Color(0xFF7A7A6A),
            accent = Color(0xFFB8860B),
            success = Color(0xFF558B2F),
            warning = Color(0xFFE0860B),
            error = Color(0xFFCD2B2B),
        )
        assertEquals(ColdfrontBrand.Chores.light, paper)
    }

    // COLOR-070: each slot reaches its role, and the text roles follow the background.
    @Test
    fun aLightPaletteMapsItsSlotsAndTakesTheLightText() {
        // An invented palette on a light background, every slot distinct from chores' own.
        val palette = ColdfrontColors.fromChoresPalette(
            background = Color(0xFFFFF0F5),
            surface = Color(0xFFFFFFFF),
            surface2 = Color(0xFFFFE4EC),
            primary = Color(0xFFC2185B),
            secondary = Color(0xFF8E6C7A),
            accent = Color(0xFFE91E63),
            success = Color(0xFF2E7D32),
            warning = Color(0xFFEF6C00),
            error = Color(0xFFB71C1C),
        )
        val light = ColdfrontBrand.Chores.light
        assertEquals(
            light.copy(
                bg = Color(0xFFFFF0F5),
                chip = Color(0xFFFFFFFF),
                line = Color(0xFFFFE4EC),
                accent = Color(0xFFC2185B),
                neutral = Color(0xFF8E6C7A),
                recovery = Color(0xFFE91E63),
                success = Color(0xFF2E7D32),
                warning = Color(0xFFEF6C00),
                destructive = Color(0xFFB71C1C),
            ),
            palette,
        )
    }

    // COLOR-070: a dark background that is not chores' own still takes the dark text.
    @Test
    fun aDarkPaletteTakesTheDarkText() {
        val charcoal = dark.let {
            ColdfrontColors.fromChoresPalette(
                background = Color(0xFF2B2B2B), surface = it.chip, surface2 = it.line,
                primary = it.accent, secondary = it.neutral, accent = it.recovery,
                success = it.success, warning = it.warning, error = it.destructive,
            )
        }
        assertEquals(ColdfrontBrand.Chores.dark.copy(bg = Color(0xFF2B2B2B)), charcoal)
    }
}
