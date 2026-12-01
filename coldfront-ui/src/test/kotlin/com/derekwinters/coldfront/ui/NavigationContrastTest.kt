package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG contrast of the navigation bar's and the badge's drawing in every preset and mode
 * (docs/spec/components.md, COMP-230), with [wcagContrast] as the oracle: labels and a count's
 * digits are text (4.5:1); icons, the indicator and the badge are non-text graphics (3:1).
 */
class NavigationContrastTest {

    private fun assertEveryPreset(what: String, minimum: Double, except: Set<String> = emptySet(), pair: (ColdfrontColors) -> Pair<Color, Color>) {
        everyPreset.filter { (name, _) -> name !in except }.forEach { (name, colors) ->
            val (ink, fill) = pair(colors)
            val ratio = wcagContrast(ink, fill)
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below $minimum:1", ratio >= minimum)
        }
    }

    // COMP-230
    @Test
    fun theLabelReachesFourAndAHalfOnChip() = assertEveryPreset("a label, fg on chip", 4.5) { it.fg to it.chip }

    // COMP-230
    @Test
    fun theIconsReachThree() {
        assertEveryPreset("an unselected icon, dim on chip", 3.0) { it.dim to it.chip }
        assertEveryPreset("the selected icon, onAccent on accent", 3.0) { it.onAccent to it.accent }
    }

    // COMP-230
    @Test
    fun theIndicatorReachesThreeOnChipOutsideTheKnownGap() =
        assertEveryPreset("the indicator, accent on chip", 3.0, except = knownGaps) { it.accent to it.chip }

    // COMP-230: a gap that has been fixed must leave the list, so the list stays the truth.
    @Test
    fun theKnownGapIsStillBelowThree() {
        val presets = everyPreset.toMap()
        knownGaps.forEach { name ->
            val colors = presets.getValue(name)
            val ratio = wcagContrast(colors.accent, colors.chip)
            assertTrue("$name: accent on chip is ${"%.2f".format(ratio)}:1, no longer a gap", ratio < 3.0)
        }
    }

    // COMP-230: the badge on its chip ring, and on bg beyond a status button's circle.
    @Test
    fun aBadgeReachesThreeOnItsRingAndOnBg() {
        assertEveryPreset("a badge, destructive on chip", 3.0) { it.destructive to it.chip }
        assertEveryPreset("a badge, destructive on bg", 3.0) { it.destructive to it.bg }
    }

    // COMP-230
    @Test
    fun aCountsTextReachesFourAndAHalf() = assertEveryPreset("a count's digits on destructive", 4.5) {
        moreContrasting(it.fg, it.bg, against = it.destructive) to it.destructive
    }

    private companion object {
        /** COMP-230's known gap, COMP-196's: Simple Water's own blue on chip. */
        val knownGaps = setOf("Water dark")
    }
}
