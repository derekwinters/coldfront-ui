package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/** WCAG contrast of every preset in both modes (docs/spec/color.md, COLOR-040 to COLOR-043). */
class ContrastTest {

    private fun assertEveryPreset(minimum: Double, what: String, pair: (ColdfrontColors) -> Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color>) {
        everyPreset.forEach { (name, colors) ->
            val (ink, fill) = pair(colors)
            val ratio = wcagContrast(ink, fill)
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below $minimum:1", ratio >= minimum)
        }
    }

    // COLOR-040
    @Test
    fun bodyTextReachesFourAndAHalf() = assertEveryPreset(4.5, "fg on bg") { it.fg to it.bg }

    // COLOR-041
    @Test
    fun primaryButtonTextReachesFourAndAHalf() =
        assertEveryPreset(4.5, "onAccent on accent") { it.onAccent to it.accent }

    // COLOR-042
    @Test
    fun secondaryTextReachesThree() = assertEveryPreset(3.0, "dim on bg") { it.dim to it.bg }

    // COLOR-043: DestructiveButton's ink is whichever of fg and bg contrasts more (COMP-006).
    @Test
    fun destructiveButtonTextReachesFourAndAHalf() = everyPreset.forEach { (name, colors) ->
        val ratio = maxOf(wcagContrast(colors.fg, colors.destructive), wcagContrast(colors.bg, colors.destructive))
        assertTrue("$name: the better of fg and bg on destructive is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
    }
}
