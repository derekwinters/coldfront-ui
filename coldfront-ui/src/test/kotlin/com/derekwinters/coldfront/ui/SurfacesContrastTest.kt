package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrast on and around a card and a divider in every palette and accent (docs/spec/components.md,
 * COMP-186), with [wcagContrast] as the oracle. The text a card holds is held to 4.5:1; the card's
 * edge (`chip` on `bg`) and the divider (`line` on `bg`) only have to be there, not reach 3:1.
 */
class SurfacesContrastTest {

    // COMP-186
    @Test
    fun textReachesFourAndAHalfOnACard() {
        everyTheme.forEach { (name, colors) ->
            for ((what, ink) in listOf("fg" to colors.fg, "dim" to colors.dim)) {
                val ratio = wcagContrast(ink, colors.chip)
                assertTrue("$name: $what on chip is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
            }
        }
    }

    // COMP-186: a card and a divider are drawn in a colour that is not the screen's.
    @Test
    fun chipAndLineDifferFromBg() {
        everyTheme.forEach { (name, colors) ->
            for ((what, surface) in listOf("chip" to colors.chip, "line" to colors.line)) {
                val ratio = wcagContrast(surface, colors.bg)
                assertTrue("$name: $what on bg is ${"%.2f".format(ratio)}:1, no different from bg", ratio > 1.0)
            }
        }
    }
}
