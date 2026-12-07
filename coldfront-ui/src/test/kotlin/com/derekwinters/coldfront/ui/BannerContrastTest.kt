package com.derekwinters.coldfront.ui

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Contrast on a banner in every palette and accent (docs/spec/components.md, COMP-254), with
 * [wcagContrast] as the oracle. A banner rests on `chip` on a screen and on `bg` in a card or a
 * dialog (COMP-251), so each tone's icon is held to 3:1 on both and its text to 4.5:1 on both.
 */
class BannerContrastTest {

    // COMP-254: the icon is the graphic that tells the tones apart (WCAG 1.4.11).
    @Test
    fun everyToneReachesThreeOnChipAndOnBg() {
        everyTheme.forEach { (name, colors) ->
            val tones = listOf(
                "Info (accent)" to colors.accent,
                "Success (success)" to colors.success,
                "Warning (warning)" to colors.warning,
                "Error (destructive)" to colors.destructive,
            )
            for ((tone, ink) in tones) {
                for ((what, surface) in listOf("chip" to colors.chip, "bg" to colors.bg)) {
                    val ratio = wcagContrast(ink, surface)
                    assertTrue("$name: $tone on $what is ${"%.2f".format(ratio)}:1, below 3:1", ratio >= 3.0)
                }
            }
        }
    }

    // COMP-254: the text is fg, on either fill.
    @Test
    fun theTextReachesFourAndAHalfOnChipAndOnBg() {
        everyTheme.forEach { (name, colors) ->
            for ((what, surface) in listOf("chip" to colors.chip, "bg" to colors.bg)) {
                val ratio = wcagContrast(colors.fg, surface)
                assertTrue("$name: fg on $what is ${"%.2f".format(ratio)}:1, below 4.5:1", ratio >= 4.5)
            }
        }
    }
}
