package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG contrast of `TextButton`'s label in every preset and mode (docs/spec/components.md,
 * COMP-008), with [wcagContrast] as the oracle. The button has no fill, so its label is read on
 * both surfaces it is put on: a screen's `bg` and a `chip` panel such as a dialog's.
 */
class ButtonsContrastTest {

    // COMP-008
    @Test
    fun textButtonTextReachesFourAndAHalfOnBgAndOnChip() = everyPreset.forEach { (name, colors) ->
        listOf("bg" to colors.bg, "chip" to colors.chip).forEach { (surface, fill) ->
            val ratio = wcagContrast(colors.fg, fill)
            assertTrue("$name: fg on $surface is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
        }
    }
}
