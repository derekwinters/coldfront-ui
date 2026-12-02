package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/** WCAG contrast of every accent in every palette (docs/spec/color.md, COLOR-040 to COLOR-044). */
class ContrastTest {

    private fun assertEveryTheme(minimum: Double, what: String, pair: (ColdfrontColors) -> Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color>) {
        everyTheme.forEach { (name, colors) ->
            val (ink, fill) = pair(colors)
            val ratio = wcagContrast(ink, fill)
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below $minimum:1", ratio >= minimum)
        }
    }

    // COLOR-040
    @Test
    fun bodyTextReachesFourAndAHalf() = assertEveryTheme(4.5, "fg on bg") { it.fg to it.bg }

    // COLOR-041
    @Test
    fun primaryButtonTextReachesFourAndAHalf() =
        assertEveryTheme(4.5, "onAccent on accent") { it.onAccent to it.accent }

    // COLOR-042
    @Test
    fun secondaryTextReachesThree() = assertEveryTheme(3.0, "dim on bg") { it.dim to it.bg }

    // COLOR-043: DestructiveButton's ink is whichever of fg and bg contrasts more (COMP-006).
    @Test
    fun destructiveButtonTextReachesFourAndAHalf() = everyTheme.forEach { (name, colors) ->
        val ratio = maxOf(wcagContrast(colors.fg, colors.destructive), wcagContrast(colors.bg, colors.destructive))
        assertTrue("$name: the better of fg and bg on destructive is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
    }

    // COLOR-044: accent drawn as a shape (an indicator, a toggle's track, a progress arc) on both surfaces.
    @Test
    fun accentReachesThreeOnBgAndOnChip() {
        assertEveryTheme(3.0, "accent on bg") { it.accent to it.bg }
        assertEveryTheme(3.0, "accent on chip") { it.accent to it.chip }
    }
}
