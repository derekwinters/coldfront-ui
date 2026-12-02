package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The contrast of the progress bar's and the loading spinner's `accent` indicator against `chip`
 * and `bg`, its track and its surroundings (docs/spec/components.md, COMP-196), with
 * [wcagContrast] as the oracle.
 */
class ProgressContrastTest {

    private val surfaces = listOf<Pair<String, (ColdfrontColors) -> androidx.compose.ui.graphics.Color>>(
        "chip" to { it.chip },
        "bg" to { it.bg },
    )

    // COMP-196: accent on chip and on bg, in every palette and accent, with no known gap.
    @Test
    fun theIndicatorReachesThreeOnChipAndBg() =
        everyTheme.forEach { (name, colors) ->
            surfaces.forEach { (surface, of) ->
                val ratio = wcagContrast(colors.accent, of(colors))
                assertTrue("$name: accent on $surface is ${"%.2f".format(ratio)}:1, below 3:1", ratio >= 3.0)
            }
        }
}
