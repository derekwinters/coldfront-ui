package com.derekwinters.coldfront.ui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * The roles mapped onto Material 3 (COLOR-060), as Simple Water's and Interval Trainer's
 * `ColorSchemeMapping.kt` do (their DS-051), so a stock Material component inside
 * [ColdfrontTheme] reads the brand rather than Material's baseline purple. The roles not mapped
 * come from Material's dark baseline when [ColdfrontColors.bg] is dark and its light one otherwise.
 */
internal fun coldfrontColorScheme(colors: ColdfrontColors): ColorScheme {
    val baseline = if (colors.bg.luminance() < 0.5f) darkColorScheme() else lightColorScheme()
    return baseline.copy(
        primary = colors.accent,
        onPrimary = colors.onAccent,
        background = colors.bg,
        onBackground = colors.fg,
        surface = colors.bg,
        onSurface = colors.fg,
        surfaceVariant = colors.chip,
        onSurfaceVariant = colors.dim,
        outline = colors.line,
        error = colors.destructive,
        onError = moreContrasting(colors.fg, colors.bg, against = colors.destructive),
    )
}

/** Whichever of [a] and [b] has the higher WCAG contrast ratio with [against] (COLOR-060, COMP-006). */
internal fun moreContrasting(a: Color, b: Color, against: Color): Color =
    if (contrast(a, against) > contrast(b, against)) a else b

private fun contrast(a: Color, b: Color): Float {
    val (la, lb) = a.luminance() to b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}
