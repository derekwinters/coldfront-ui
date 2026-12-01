package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG contrast of the checkbox's and radio buttons' drawing in every preset and mode
 * (docs/spec/components.md, COMP-178), with [wcagContrast] as the oracle: the outline and the mark
 * are non-text graphics (3:1), the label is text (4.5:1).
 */
class SelectionContrastTest {

    private fun assertEveryPreset(what: String, minimum: Double, pair: (ColdfrontColors) -> Pair<Color, Color>) {
        everyPreset.forEach { (name, colors) ->
            val (ink, fill) = pair(colors)
            val ratio = wcagContrast(ink, fill)
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below $minimum:1", ratio >= minimum)
        }
    }

    // COMP-178: the outline sits on a resting fill inside and a surface outside, bg and chip either way.
    @Test
    fun theOutlineReachesThreeOnBgAndOnChip() {
        assertEveryPreset("the outline, dim on bg", 3.0) { it.dim to it.bg }
        assertEveryPreset("the outline, dim on chip", 3.0) { it.dim to it.chip }
    }

    // COMP-178
    @Test
    fun theMarkReachesThreeOnAccent() = assertEveryPreset("the check or dot, onAccent on accent", 3.0) { it.onAccent to it.accent }

    // COMP-178
    @Test
    fun theLabelReachesFourAndAHalfOnBgAndOnChip() {
        assertEveryPreset("a label, fg on bg", 4.5) { it.fg to it.bg }
        assertEveryPreset("a label, fg on chip", 4.5) { it.fg to it.chip }
    }
}
