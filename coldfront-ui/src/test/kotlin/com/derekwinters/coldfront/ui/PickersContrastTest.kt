package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The pickers' one ink in every palette and accent (docs/spec/components.md, COMP-247), with
 * [wcagContrast] as the oracle. The date and time pickers have no fill, so they draw on a screen's
 * `bg` or a dialog's or card's `chip`, and their rows and written date are `fg` on either.
 */
class PickersContrastTest {

    // COMP-247
    @Test
    fun fgReachesFourAndAHalfOnBgAndOnChip() {
        everyTheme.forEach { (name, colors) ->
            for ((what, surface) in listOf("bg" to colors.bg, "chip" to colors.chip)) {
                val ratio = wcagContrast(colors.fg, surface)
                assertTrue("$name: fg on $what is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
            }
        }
    }
}
