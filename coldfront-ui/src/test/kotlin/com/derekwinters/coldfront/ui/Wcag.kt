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

/**
 * The theme with every accent in both modes (docs/spec/color.md, COLOR-032), named
 * `<accent> <mode>` for failure messages: every set of colours an app can be given.
 */
internal val everyTheme: List<Pair<String, ColdfrontColors>> =
    ColdfrontAccent.entries.flatMap { accent ->
        listOf(true, false).map { dark -> "${accent.name} ${if (dark) "dark" else "light"}" to themeColors(accent, dark) }
    }
