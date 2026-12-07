package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrast on the pull-to-refresh indicator in every palette and accent (docs/spec/components.md,
 * COMP-296), with [wcagContrast] as the oracle. The arc is `accent` on a `bg` track inside a `chip`
 * disc; the disc's `dim` outline parts it from a list on `bg` and from the list's `chip` cards.
 */
class PullToRefreshContrastTest {

    private fun assertAtLeastThree(what: String, ink: (ColdfrontColors) -> Color, on: (ColdfrontColors) -> Color) =
        everyTheme.forEach { (name, colors) ->
            val ratio = wcagContrast(ink(colors), on(colors))
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below 3:1", ratio >= 3.0)
        }

    // COMP-296: the arc against its track and against the disc.
    @Test
    fun theArcReachesThreeOnItsTrackAndTheDisc() {
        assertAtLeastThree("accent on bg", { it.accent }, { it.bg })
        assertAtLeastThree("accent on chip", { it.accent }, { it.chip })
    }

    // COMP-296: the outline against what the disc is drawn over, and against the disc itself.
    @Test
    fun theOutlineReachesThreeOnBgAndChip() {
        assertAtLeastThree("dim on bg", { it.dim }, { it.bg })
        assertAtLeastThree("dim on chip", { it.dim }, { it.chip })
    }
}
