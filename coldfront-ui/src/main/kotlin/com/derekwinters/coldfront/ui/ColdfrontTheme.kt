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
 * (COLOR-053) rather than quietly rendering some colours.
 */
internal val LocalColdfrontColors: ProvidableCompositionLocal<ColdfrontColors> = staticCompositionLocalOf {
    error("ColdfrontTheme.colors was read outside a ColdfrontTheme: wrap the content in ColdfrontTheme { }")
}

/**
 * The root theme (COLOR-050 to COLOR-060, docs/spec/color.md; TYPE-030 to TYPE-032,
 * docs/spec/typography.md). Wrap an app, or a screen, in `ColdfrontTheme { … }` and read
 * [colors], [spacing] and [typography] inside it, the way `MaterialTheme.colorScheme` is read. It
 * also maps the roles and the type styles onto Material 3 underneath, which stays an
 * implementation detail (decision 9 in #1).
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

    /** The text and numeric styles provided by the nearest enclosing theme (TYPE-030, TYPE-031). */
    public val typography: ColdfrontTypography
        @Composable @ReadOnlyComposable
        get() = LocalColdfrontTypography.current

    /**
     * [palette] in [accent] (COLOR-050), each the same in every app. With the default palette,
     * [ColdfrontPalette.System], it is Dark when [darkTheme] is true, which by default follows the
     * system's dark-mode setting (COLOR-051), and Light otherwise; any other palette has its own mode
     * and draws the same whatever [darkTheme] is. The palette and the accent are the only colours an
     * app chooses, and the choice is the app's to hold and save: the theme draws what it is given.
     */
    @Composable
    public operator fun invoke(
        accent: ColdfrontAccent = ColdfrontAccent.Default,
        darkTheme: Boolean = isSystemInDarkTheme(),
        spacing: Spacing = Spacing.Default,
        typography: ColdfrontTypography = ColdfrontTypography.Default,
        palette: ColdfrontPalette = ColdfrontPalette.Default,
        content: @Composable () -> Unit,
    ) {
        invoke(
            colors = themeColors(accent, darkTheme, palette),
            spacing = spacing,
            typography = typography,
            content = content,
        )
    }

    /**
     * The given colours, unchanged (COLOR-052). Internal: an app chooses a palette and an accent,
     * never its own colours; the library's tests draw with colours no accent uses.
     */
    @Composable
    internal operator fun invoke(
        colors: ColdfrontColors,
        spacing: Spacing = Spacing.Default,
        typography: ColdfrontTypography = ColdfrontTypography.Default,
        content: @Composable () -> Unit,
    ) {
        CompositionLocalProvider(
            LocalColdfrontColors provides colors,
            LocalSpacing provides spacing,
            LocalColdfrontTypography provides typography,
        ) {
            MaterialTheme(
                colorScheme = coldfrontColorScheme(colors),
                typography = coldfrontMaterialTypography(typography),
                content = content,
            )
        }
    }
}
