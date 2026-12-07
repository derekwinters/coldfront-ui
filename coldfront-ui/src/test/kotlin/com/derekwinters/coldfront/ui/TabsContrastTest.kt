package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrast on a tab row in every palette and accent (docs/spec/components.md, COMP-265), with
 * [wcagContrast] as the oracle. A row has no fill of its own, so it sits on `bg` on a screen and on
 * `chip` in a card (COMP-260): its labels are held to 4.5:1 on both and its indicator to 3:1.
 */
class TabsContrastTest {

    private val surfaces = { colors: ColdfrontColors -> listOf("bg" to colors.bg, "chip" to colors.chip) }

    // COMP-265: every label is fg, selected or not.
    @Test
    fun theLabelsReachFourAndAHalfOnBgAndOnChip() {
        everyTheme.forEach { (name, colors) ->
            for ((what, surface) in surfaces(colors)) {
                val ratio = wcagContrast(colors.fg, surface)
                assertTrue("$name: fg on $what is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
            }
        }
    }

    // COMP-265: the indicator is the graphic that says which tab is selected (WCAG 1.4.11).
    @Test
    fun theIndicatorReachesThreeOnBgAndOnChip() {
        everyTheme.forEach { (name, colors) ->
            for ((what, surface) in surfaces(colors)) {
                val ratio = wcagContrast(colors.accent, surface)
                assertTrue("$name: accent on $what is ${"%.2f".format(ratio)}:1, below 3:1", ratio >= 3.0)
            }
        }
    }
}
