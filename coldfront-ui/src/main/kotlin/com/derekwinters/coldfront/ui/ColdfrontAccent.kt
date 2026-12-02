package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color

/**
 * The curated accents (COLOR-030, docs/spec/color.md): the colour that fills primary actions and
 * selection. Every other role is the [ColdfrontPalette]'s, the same in every app, and every accent
 * goes with every palette. Each accent's dark and light values are generated from
 * `tokens/accent/<name>.json` into `GeneratedThemeColors.kt`, and every one of them passes every
 * pairing the components draw in every palette (COLOR-044), so no choice makes a control unreadable.
 */
public enum class ColdfrontAccent(
    /** The accent in a dark palette. */
    public val dark: Color,
    /** The accent in a light palette. */
    public val light: Color,
) {
    /** The launcher icons' blue: `#1361A7`, and their night `#5B9FE0` in dark. The default. */
    Blue(AccentBlueDark, AccentBlueLight),

    /** chores' gold. */
    Gold(AccentGoldDark, AccentGoldLight),

    /** Interval Trainer's green. */
    Green(AccentGreenDark, AccentGreenLight),

    /** chores' pink. */
    Pink(AccentPinkDark, AccentPinkLight),

    /** Simple Stretch's teal. */
    Teal(AccentTealDark, AccentTealLight),

    /** Vocabulary's violet. */
    Violet(AccentVioletDark, AccentVioletLight),
    ;

    /** [dark] when [darkTheme] is true, [light] otherwise. */
    public fun color(darkTheme: Boolean): Color = if (darkTheme) dark else light

    /**
     * [palette] in this accent (COLOR-032): the palette's set (for [ColdfrontPalette.System], Dark
     * when [darkTheme] is true and Light otherwise) with `accent` replaced by this accent in the
     * palette's mode, as a plain value for code that draws outside composition, such as an app widget.
     */
    public fun theme(darkTheme: Boolean, palette: ColdfrontPalette = ColdfrontPalette.Default): ColdfrontColors =
        palette.colors(darkTheme).let { set -> set.copy(accent = color(set.isDark)) }

    public companion object {
        /** The accent an app gets when it chooses none (COLOR-031), named by one token alias. */
        public val Default: ColdfrontAccent = ColdfrontAccent.valueOf(DEFAULT_ACCENT)
    }
}

/** The colours [ColdfrontTheme] provides for [accent], [palette] and [darkTheme] (COLOR-032). */
internal fun themeColors(
    accent: ColdfrontAccent,
    darkTheme: Boolean,
    palette: ColdfrontPalette = ColdfrontPalette.Default,
): ColdfrontColors = accent.theme(darkTheme, palette)
