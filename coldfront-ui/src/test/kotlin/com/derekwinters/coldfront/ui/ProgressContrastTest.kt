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

    // COMP-196: accent on chip and on bg, in every preset outside the known gap.
    @Test
    fun theIndicatorReachesThreeOnChipAndBgOutsideTheKnownGap() =
        everyPreset.filter { (name, _) -> name !in knownGaps }.forEach { (name, colors) ->
            surfaces.forEach { (surface, of) ->
                val ratio = wcagContrast(colors.accent, of(colors))
                assertTrue("$name: accent on $surface is ${"%.2f".format(ratio)}:1, below 3:1", ratio >= 3.0)
            }
        }

    // COMP-196: a gap that has been fixed must leave the list, so the list stays the truth.
    @Test
    fun theKnownGapIsStillBelowThree() {
        val presets = everyPreset.toMap()
        knownGaps.forEach { name ->
            val colors = presets.getValue(name)
            surfaces.forEach { (surface, of) ->
                val ratio = wcagContrast(colors.accent, of(colors))
                assertTrue("$name: accent on $surface is ${"%.2f".format(ratio)}:1, no longer a gap", ratio < 3.0)
            }
        }
    }

    private companion object {
        /** COMP-196's known gap: Simple Water's own blue, below 3:1 on both chip and bg. */
        val knownGaps = setOf("Water dark")
    }
}
