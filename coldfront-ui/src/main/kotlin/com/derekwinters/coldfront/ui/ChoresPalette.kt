package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * chores' runtime palette (COLOR-070, docs/spec/color.md): the nine colours the backend's `/theme`
 * API returns, as colours for [ColdfrontTheme]. The slots reach the roles exactly as the chores
 * preset maps chores' tokens (COLOR-013). The palette carries no text colours, so `fg`, `dim`,
 * `onAccent`, `ideal` and `points` come from the chores light preset on a light [background]
 * (relative luminance above 0.5) and the dark preset otherwise, the rule chores already uses.
 */
public fun ColdfrontColors.Companion.fromChoresPalette(
    background: Color,
    surface: Color,
    surface2: Color,
    primary: Color,
    secondary: Color,
    accent: Color,
    success: Color,
    warning: Color,
    error: Color,
): ColdfrontColors {
    val text = ColdfrontBrand.Chores.colors(darkTheme = background.luminance() <= 0.5f)
    return text.copy(
        bg = background,
        chip = surface,
        line = surface2,
        accent = primary,
        neutral = secondary,
        recovery = accent,
        success = success,
        warning = warning,
        destructive = error,
    )
}
