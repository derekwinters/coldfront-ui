package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The contrast of the menu and the select field in every preset (docs/spec/components.md,
 * COMP-211), with [wcagContrast] as the oracle.
 */
class MenuContrastTest {

    private fun assertAtLeast(min: Double, what: String, ink: (ColdfrontColors) -> Color, on: (ColdfrontColors) -> Color) =
        everyPreset.forEach { (name, colors) ->
            val ratio = wcagContrast(ink(colors), on(colors))
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below $min:1", ratio >= min)
        }

    // COMP-211: an item's text, icon and check, fg on the chip panel.
    @Test
    fun anItemsInkReachesFourAndAHalfOnThePanel() =
        assertAtLeast(4.5, "fg on chip", { it.fg }, { it.chip })

    // COMP-211: the field's text, fg on its resting fill, chip on a screen and bg in a card or dialog.
    @Test
    fun theFieldsTextReachesFourAndAHalfOnBothRestingFills() {
        assertAtLeast(4.5, "fg on chip", { it.fg }, { it.chip })
        assertAtLeast(4.5, "fg on bg", { it.fg }, { it.bg })
    }

    // COMP-211: the dim outline against the panel and against what a menu opens over; the arrow
    // against both resting fills.
    @Test
    fun theOutlineAndTheArrowReachThreeOnChipAndBg() {
        assertAtLeast(3.0, "dim on chip", { it.dim }, { it.chip })
        assertAtLeast(3.0, "dim on bg", { it.dim }, { it.bg })
    }
}
