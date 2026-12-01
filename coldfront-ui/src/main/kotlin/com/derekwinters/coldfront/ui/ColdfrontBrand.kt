package com.derekwinters.coldfront.ui

/**
 * The brand presets (COLOR-030, docs/spec/color.md): each app's colour roles, dark and light. The
 * values are generated from `tokens/brand/<brand>/dark.json` and `light.json` into
 * `GeneratedBrandColors.kt`; the page lists every value and where it came from.
 */
public enum class ColdfrontBrand(
    /** The dark set, the default (decision 8 in #1). */
    public val dark: ColdfrontColors,
    /** The light set. */
    public val light: ColdfrontColors,
) {
    /** Interval Trainer. */
    Interval(IntervalDark, IntervalLight),

    /** Simple Water. */
    Water(WaterDark, WaterLight),

    /** Simple Stretch. */
    Stretch(StretchDark, StretchLight),

    /** chores, from its semantic tokens. */
    Chores(ChoresDark, ChoresLight),

    /** Vocabulary: a placeholder until that app has a brand of its own (decision 10 in #1). */
    Vocabulary(VocabularyDark, VocabularyLight),
    ;

    /** [dark] when [darkTheme] is true, [light] otherwise. */
    public fun colors(darkTheme: Boolean): ColdfrontColors = if (darkTheme) dark else light
}
