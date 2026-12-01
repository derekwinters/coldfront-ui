package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG contrast of the dialog's and the undo bar's text in every preset and mode
 * (docs/spec/components.md, COMP-135, COMP-137 and COMP-140), with [wcagContrast] as the oracle.
 */
class FeedbackContrastTest {

    private fun assertEveryPreset(what: String, pair: (ColdfrontColors) -> Pair<Color, Color>) {
        everyPreset.forEach { (name, colors) ->
            val (ink, fill) = pair(colors)
            val ratio = wcagContrast(ink, fill)
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
        }
    }

    // COMP-135
    @Test
    fun dialogTextReachesFourAndAHalf() {
        assertEveryPreset("the title, fg on chip") { it.fg to it.chip }
        assertEveryPreset("the body and cancel, dim on chip") { it.dim to it.chip }
        assertEveryPreset("the affirmative, onAccent on accent") { it.onAccent to it.accent }
    }

    // COMP-135: the destructive affirmative's ink is whichever of fg and bg contrasts more with
    // destructive (COMP-006, COLOR-043).
    @Test
    fun theDestructiveAffirmativeReachesFourAndAHalf() = everyPreset.forEach { (name, colors) ->
        val ratio = maxOf(wcagContrast(colors.fg, colors.destructive), wcagContrast(colors.bg, colors.destructive))
        assertTrue("$name: ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
    }

    // COMP-137: inside the dialog an input rests on bg (COMP-136), so its ink is read on bg.
    @Test
    fun anInputInTheDialogKeepsItsInkContrastOnBg() {
        assertEveryPreset("a field's value and an unselected chip's label, fg on bg") { it.fg to it.bg }
        assertEveryPreset("a field's suffix or placeholder, dim on bg") { it.dim to it.bg }
    }

    // COMP-140
    @Test
    fun undoBarTextReachesFourAndAHalf() = assertEveryPreset("the message and action, fg on chip") { it.fg to it.chip }
}
