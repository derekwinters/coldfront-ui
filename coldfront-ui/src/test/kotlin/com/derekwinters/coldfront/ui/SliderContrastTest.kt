package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrast on a slider in every palette and accent (docs/spec/components.md, COMP-285), with
 * [wcagContrast] as the oracle. The thumb and the track up to it are `accent`; the slider sits on
 * `bg` with the rest of its track `chip` on a screen, and the other way round in a card or a dialog.
 */
class SliderContrastTest {

    // COMP-285: the thumb is the graphic that shows the value (WCAG 1.4.11).
    @Test
    fun theThumbAndTrackReachThreeOnBgAndOnChip() {
        everyTheme.forEach { (name, colors) ->
            for ((what, surface) in listOf("bg" to colors.bg, "chip" to colors.chip)) {
                val ratio = wcagContrast(colors.accent, surface)
                assertTrue("$name: accent on $what is ${"%.2f".format(ratio)}:1, below 3:1", ratio >= 3.0)
            }
        }
    }
}
