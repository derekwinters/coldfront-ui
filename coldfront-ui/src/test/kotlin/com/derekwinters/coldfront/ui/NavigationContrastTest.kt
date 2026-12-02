package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * WCAG contrast of the navigation bar's and the badge's drawing in every palette and accent
 * (docs/spec/components.md, COMP-230), with [wcagContrast] as the oracle: labels and a count's
 * digits are text (4.5:1); icons, the indicator and the badge are non-text graphics (3:1).
 */
class NavigationContrastTest {

    private fun assertEveryTheme(what: String, minimum: Double, pair: (ColdfrontColors) -> Pair<Color, Color>) {
        everyTheme.forEach { (name, colors) ->
            val (ink, fill) = pair(colors)
            val ratio = wcagContrast(ink, fill)
            assertTrue("$name: $what is ${"%.2f".format(ratio)}:1, below $minimum:1", ratio >= minimum)
        }
    }

    // COMP-230
    @Test
    fun theLabelReachesFourAndAHalfOnChip() = assertEveryTheme("a label, fg on chip", 4.5) { it.fg to it.chip }

    // COMP-230
    @Test
    fun theIconsReachThree() {
        assertEveryTheme("an unselected icon, dim on chip", 3.0) { it.dim to it.chip }
        assertEveryTheme("the selected icon, onAccent on accent", 3.0) { it.onAccent to it.accent }
    }

    // COMP-230: the indicator, accent on chip, with no known gap.
    @Test
    fun theIndicatorReachesThreeOnChip() =
        assertEveryTheme("the indicator, accent on chip", 3.0) { it.accent to it.chip }

    // COMP-230: the badge on its chip ring, and on bg beyond a status button's circle.
    @Test
    fun aBadgeReachesThreeOnItsRingAndOnBg() {
        assertEveryTheme("a badge, destructive on chip", 3.0) { it.destructive to it.chip }
        assertEveryTheme("a badge, destructive on bg", 3.0) { it.destructive to it.bg }
    }

    // COMP-230
    @Test
    fun aCountsTextReachesFourAndAHalf() = assertEveryTheme("a count's digits on destructive", 4.5) {
        moreContrasting(it.fg, it.bg, against = it.destructive) to it.destructive
    }
}
