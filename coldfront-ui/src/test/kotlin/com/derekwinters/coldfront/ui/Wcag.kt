package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import kotlin.math.pow

/**
 * WCAG 2 relative luminance and contrast ratio, written out here as the tests' own oracle rather
 * than read from Compose's `luminance()`, so the contrast tests do not trust the code they test.
 */
internal fun wcagLuminance(color: Color): Double {
    fun channel(c: Float): Double = if (c <= 0.03928f) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    return 0.2126 * channel(color.red) + 0.7152 * channel(color.green) + 0.0722 * channel(color.blue)
}

internal fun wcagContrast(a: Color, b: Color): Double {
    val (hi, lo) = listOf(wcagLuminance(a), wcagLuminance(b)).sortedDescending()
    return (hi + 0.05) / (lo + 0.05)
}

/** Every preset in both modes, named `<brand> <mode>` for failure messages. */
internal val everyPreset: List<Pair<String, ColdfrontColors>> =
    ColdfrontBrand.entries.flatMap { listOf("${it.name} dark" to it.dark, "${it.name} light" to it.light) }
