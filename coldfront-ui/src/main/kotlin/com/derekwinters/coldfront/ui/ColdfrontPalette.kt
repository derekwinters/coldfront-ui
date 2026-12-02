package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.luminance

/**
 * The curated palettes (COLOR-035 to COLOR-038, docs/spec/color.md): every colour role but the
 * accent, the same in every app. [System] follows the system between [Dark] and [Light], the
 * default; every other palette is dark or light of its own, and goes with every [ColdfrontAccent].
 *
 * The choice is the app's: an app that lets its user pick one lists [entries] by [displayName] (a
 * `RadioGroup` or a `SelectField`), saves the entry's `name` in its own settings, and passes the
 * entry to [ColdfrontTheme]. Each palette's values are generated from `tokens/theme/<palette>.json`
 * into `GeneratedThemeColors.kt`, and every one of them passes every pairing the components draw
 * with every accent (COLOR-040 to COLOR-044).
 */
public enum class ColdfrontPalette(
    /** An English name for a picker (COLOR-037). An app may show its own translation instead. */
    public val displayName: String,
) {
    /** Dark when the system is dark, Light otherwise. The default. */
    System("System default"),

    /** The neutral dark set the apps shared: `#121212` with `#262626` fills. */
    Dark("Dark"),

    /** The neutral light set: `#FAFAFA` with `#ECECEC` fills. */
    Light("Light"),

    /** Dark, from chores' frog: a near-black green with green fills. */
    Frog("Frog"),

    /** Dark, from chores' dark: navy. */
    Navy("Navy"),

    /** Light, from chores' paper: warm white with cream fills. */
    Paper("Paper"),

    /** Light, from chores' pink: white with pink fills. */
    Pink("Pink"),
    ;

    /**
     * True when this palette is dark (COLOR-038): [systemDark] for [System], and the palette's own
     * mode for every other entry.
     */
    public fun isDark(systemDark: Boolean): Boolean = colors(systemDark).isDark

    /** The palette's generated set, with the default accent in its mode (COLOR-032). */
    internal fun colors(systemDark: Boolean): ColdfrontColors =
        when (this) {
            System -> if (systemDark) ThemeDark else ThemeLight
            Dark -> ThemeDark
            Light -> ThemeLight
            Frog -> ThemeFrog
            Navy -> ThemeNavy
            Paper -> ThemePaper
            Pink -> ThemePink
        }

    public companion object {
        /** The palette an app gets when it chooses none (COLOR-036): it follows the system. */
        public val Default: ColdfrontPalette = System
    }
}

/** A set is dark when its `bg`'s relative luminance is below 0.5 (COLOR-016, COLOR-060). */
internal val ColdfrontColors.isDark: Boolean
    get() = bg.luminance() < 0.5f
