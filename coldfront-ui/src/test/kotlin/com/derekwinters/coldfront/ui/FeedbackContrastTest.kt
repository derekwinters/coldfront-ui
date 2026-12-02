package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG contrast of the dialog's and the undo bar's text in every palette and accent
 * (docs/spec/components.md, COMP-135, COMP-137 and COMP-140), and of the progress ring's arc on its
 * track (COMP-155), with [wcagContrast] as the oracle.
 */
class FeedbackContrastTest {

    private fun assertEveryTheme(what: String, pair: (ColdfrontColors) -> Pair<Color, Color>) {
        everyTheme.forEach { (name, colors) ->
            val (ink, fill) = pair(colors)
            val ratio = wcagContrast(ink, fill)
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
        }
    }

    // COMP-135
    @Test
    fun dialogTextReachesFourAndAHalf() {
        assertEveryTheme("the title, fg on chip") { it.fg to it.chip }
        assertEveryTheme("the body and cancel, dim on chip") { it.dim to it.chip }
        assertEveryTheme("the affirmative, onAccent on accent") { it.onAccent to it.accent }
    }

    // COMP-135: the destructive affirmative's ink is whichever of fg and bg contrasts more with
    // destructive (COMP-006, COLOR-043).
    @Test
    fun theDestructiveAffirmativeReachesFourAndAHalf() = everyTheme.forEach { (name, colors) ->
        val ratio = maxOf(wcagContrast(colors.fg, colors.destructive), wcagContrast(colors.bg, colors.destructive))
        assertTrue("$name: ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
    }

    // COMP-137: inside the dialog an input rests on bg (COMP-136), so its ink is read on bg.
    @Test
    fun anInputInTheDialogKeepsItsInkContrastOnBg() {
        assertEveryTheme("a field's value and an unselected chip's label, fg on bg") { it.fg to it.bg }
        assertEveryTheme("a field's suffix or placeholder, dim on bg") { it.dim to it.bg }
    }

    // COMP-140
    @Test
    fun undoBarTextReachesFourAndAHalf() = assertEveryTheme("the message and action, fg on chip") { it.fg to it.chip }

    // COMP-155: every arc role on the chip track. There are no known gaps.
    @Test
    fun aRingArcReachesThreeOnItsTrack() = everyTheme.forEach { (name, colors) ->
        ArcRole.entries.forEach { role ->
            val ratio = wcagContrast(role.color(colors), colors.chip)
            assertTrue("$name: the $role arc on chip is ${"%.2f".format(ratio)}:1, below 3:1", ratio >= 3.0)
        }
    }
}
