package com.derekwinters.coldfront.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * The colour roles in composition. There is no default: read outside a [ColdfrontTheme], it fails
 * (COLOR-053) rather than quietly rendering some brand's colours.
 */
internal val LocalColdfrontColors: ProvidableCompositionLocal<ColdfrontColors> = staticCompositionLocalOf {
    error("ColdfrontTheme.colors was read outside a ColdfrontTheme: wrap the content in ColdfrontTheme { }")
}

/**
 * The root theme (COLOR-050 to COLOR-060, docs/spec/color.md). Wrap an app, or a screen, in
 * `ColdfrontTheme(brand) { … }` and read [colors] and [spacing] inside it, the way
 * `MaterialTheme.colorScheme` is read. It also maps the roles onto Material 3 underneath, which
 * stays an implementation detail (decision 9 in #1).
 */
public object ColdfrontTheme {

    /** The colour roles provided by the nearest enclosing theme. */
    public val colors: ColdfrontColors
        @Composable @ReadOnlyComposable
        get() = LocalColdfrontColors.current

    /** The spacing scale provided by the nearest enclosing theme ([LocalSpacing]). */
    public val spacing: Spacing
        @Composable @ReadOnlyComposable
        get() = LocalSpacing.current

    /**
     * A brand preset: its dark set when [darkTheme] is true, which by default follows the system's
     * dark-mode setting (COLOR-051), and its light set otherwise.
     */
    @Composable
    public operator fun invoke(
        brand: ColdfrontBrand,
        darkTheme: Boolean = isSystemInDarkTheme(),
        spacing: Spacing = Spacing.Default,
        content: @Composable () -> Unit,
    ) {
        invoke(colors = brand.colors(darkTheme), spacing = spacing, content = content)
    }

    /** The given colours, unchanged: an app's own, or chores' runtime palette (COLOR-052). */
    @Composable
    public operator fun invoke(
        colors: ColdfrontColors,
        spacing: Spacing = Spacing.Default,
        content: @Composable () -> Unit,
    ) {
        CompositionLocalProvider(LocalColdfrontColors provides colors, LocalSpacing provides spacing) {
            MaterialTheme(colorScheme = coldfrontColorScheme(colors), content = content)
        }
    }
}
