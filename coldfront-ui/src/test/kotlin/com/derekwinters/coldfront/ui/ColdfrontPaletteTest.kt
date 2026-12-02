package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The curated palettes (docs/spec/color.md, COLOR-015, COLOR-016, COLOR-032 and COLOR-035 to
 * COLOR-038). Plain JVM.
 */
class ColdfrontPaletteTest {

    private val named = ColdfrontPalette.entries.filter { it != ColdfrontPalette.System }

    // COLOR-035
    @Test
    fun hasSystemDarkLightThenTheOthersInNameOrder() {
        assertEquals(
            listOf("System", "Dark", "Light", "Frog", "Navy", "Paper", "Pink"),
            ColdfrontPalette.entries.map { it.name },
        )
    }

    // COLOR-035, COLOR-032: System is Dark when the system is dark and Light otherwise.
    @Test
    fun systemFollowsTheSystem() {
        ColdfrontAccent.entries.forEach { accent ->
            assertEquals(accent.theme(true, ColdfrontPalette.Dark), accent.theme(true, ColdfrontPalette.System))
            assertEquals(accent.theme(false, ColdfrontPalette.Light), accent.theme(false, ColdfrontPalette.System))
        }
    }

    // COLOR-036
    @Test
    fun theDefaultIsSystem() {
        assertSame(ColdfrontPalette.System, ColdfrontPalette.Default)
    }

    // COLOR-037
    @Test
    fun everyPaletteHasADisplayName() {
        assertEquals(
            listOf("System default", "Dark", "Light", "Frog", "Navy", "Paper", "Pink"),
            ColdfrontPalette.entries.map { it.displayName },
        )
        val names = ColdfrontPalette.entries.map { it.displayName }
        assertEquals("display names repeat: $names", names.size, names.toSet().size)
        names.forEach { assertTrue("a blank display name", it.isNotBlank()) }
    }

    // COLOR-038
    @Test
    fun isDarkFollowsTheSystemOnlyForSystem() {
        assertTrue(ColdfrontPalette.System.isDark(systemDark = true))
        assertFalse(ColdfrontPalette.System.isDark(systemDark = false))
        val modes = mapOf(
            ColdfrontPalette.Dark to true,
            ColdfrontPalette.Light to false,
            ColdfrontPalette.Frog to true,
            ColdfrontPalette.Navy to true,
            ColdfrontPalette.Paper to false,
            ColdfrontPalette.Pink to false,
        )
        assertEquals(named.toSet(), modes.keys)
        modes.forEach { (palette, dark) ->
            assertEquals("${palette.name}, system dark", dark, palette.isDark(systemDark = true))
            assertEquals("${palette.name}, system light", dark, palette.isDark(systemDark = false))
        }
    }

    // COLOR-016: an accent draws its dark value in a dark palette and its light one in a light one,
    // and a palette other than System draws the same whatever the system is.
    @Test
    fun anAccentDrawsThePalettesMode() {
        named.forEach { palette ->
            ColdfrontAccent.entries.forEach { accent ->
                val colors = accent.theme(darkTheme = false, palette = palette)
                assertEquals("${palette.name} ${accent.name}", accent.color(palette.isDark(false)), colors.accent)
                assertEquals("${palette.name} ${accent.name}", colors, accent.theme(darkTheme = true, palette = palette))
                assertEquals(palette.isDark(false), wcagLuminance(colors.bg) < 0.5)
            }
        }
    }

    // COLOR-032: the colours are the palette's generated set with only the accent replaced.
    @Test
    fun themeTakesThePalette() {
        val sets = mapOf(
            ColdfrontPalette.Dark to ThemeDark,
            ColdfrontPalette.Light to ThemeLight,
            ColdfrontPalette.Frog to ThemeFrog,
            ColdfrontPalette.Navy to ThemeNavy,
            ColdfrontPalette.Paper to ThemePaper,
            ColdfrontPalette.Pink to ThemePink,
        )
        sets.forEach { (palette, set) ->
            ColdfrontAccent.entries.forEach { accent ->
                val colors = accent.theme(darkTheme = false, palette = palette)
                assertEquals(set.copy(accent = accent.color(palette.isDark(false))), colors)
                assertEquals(colors, themeColors(accent, darkTheme = false, palette = palette))
            }
        }
        ColdfrontAccent.entries.forEach { accent ->
            assertEquals(accent.theme(true, ColdfrontPalette.Default), accent.theme(true))
            assertEquals(accent.theme(false, ColdfrontPalette.Default), accent.theme(false))
        }
    }

    // COLOR-015: the palettes made from chores' differ from Dark or Light only in their surfaces.
    @Test
    fun palettesCarryTheirSurfaces() {
        val surfaces = mapOf(
            ColdfrontPalette.Frog to Triple(0xFF07140C, 0xFF183A22, 0xFF3D8B52),
            ColdfrontPalette.Navy to Triple(0xFF080C14, 0xFF16202E, 0xFF1E2D40),
            ColdfrontPalette.Paper to Triple(0xFFFBF9F5, 0xFFF5F0E9, 0xFFF0EDE6),
            ColdfrontPalette.Pink to Triple(0xFFFFFFFF, 0xFFFFF0F5, 0xFFFFE0EA),
        )
        surfaces.forEach { (palette, values) ->
            val colors = ColdfrontAccent.Default.theme(darkTheme = false, palette = palette)
            val mode = if (palette.isDark(false)) ColdfrontPalette.Dark else ColdfrontPalette.Light
            val own = ColdfrontAccent.Default.theme(darkTheme = false, palette = mode)
            val (bg, chip, line) = values
            assertEquals(
                palette.name,
                own.copy(bg = Color(bg), chip = Color(chip), line = Color(line), onAccent = Color(bg)),
                colors,
            )
        }
    }
}
