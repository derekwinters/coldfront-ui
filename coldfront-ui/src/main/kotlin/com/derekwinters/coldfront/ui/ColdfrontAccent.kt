package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color

/**
 * The curated accents (COLOR-030, docs/spec/color.md): the one colour an app may choose. Every other
 * role is the shared theme's, the same in every app. Each accent's dark and light values are
 * generated from `tokens/accent/<name>.json` into `GeneratedThemeColors.kt`, and every one of them
 * passes every pairing the components draw (COLOR-044), so no choice makes a control unreadable.
 */
public enum class ColdfrontAccent(
    /** The accent in the dark theme. */
    public val dark: Color,
    /** The accent in the light theme. */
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
     * The shared theme in this accent (COLOR-032): the theme's set for the mode with `accent`
     * replaced, as a plain value for code that draws outside composition, such as an app widget.
     */
    public fun theme(darkTheme: Boolean): ColdfrontColors =
        (if (darkTheme) ThemeDark else ThemeLight).copy(accent = color(darkTheme))

    public companion object {
        /** The accent an app gets when it chooses none (COLOR-031), named by one token alias. */
        public val Default: ColdfrontAccent = ColdfrontAccent.valueOf(DEFAULT_ACCENT)
    }
}

/** The colours [ColdfrontTheme] provides for [accent] and [darkTheme] (COLOR-032). */
internal fun themeColors(accent: ColdfrontAccent, darkTheme: Boolean): ColdfrontColors = accent.theme(darkTheme)
