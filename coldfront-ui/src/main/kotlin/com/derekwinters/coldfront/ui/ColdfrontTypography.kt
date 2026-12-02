package com.derekwinters.coldfront.ui

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The five roles every piece of text that is not a value is drawn in (TYPE-020,
 * docs/spec/typography.md): Simple Water's `TextRole`, the sizes Interval Trainer's screens wrote
 * inline. `Title`, `Body` and `BodyStrong` are drawn in `fg`; `Meta` and `Section` in `dim`.
 */
public enum class TextRole {
    Title,
    Body,
    BodyStrong,
    Meta,
    Section,
}

/**
 * The three roles a value (a volume, a weight, a count, a time) is drawn in, and the only ones
 * (TYPE-020): JetBrains Mono with tabular figures. Interval Trainer's `timer.large`, `timer.stat`
 * and `timer.inline`, Simple Water's `numeric.*`.
 */
public enum class NumericRole {
    /** The one big value on a screen: a countdown, today's total. */
    Large,

    /** Goals, stepper and field values, totals. */
    Stat,

    /** A value inside a list row. */
    Inline,
}

/**
 * JetBrains Mono Regular, bundled as a resource font rather than fetched (TYPE-010); its SIL Open
 * Font License ships beside it as `res/raw/coldfront_jetbrains_mono_ofl.txt` (TYPE-011).
 */
internal val JetBrainsMono: FontFamily = FontFamily(Font(R.font.coldfront_jetbrains_mono_regular, FontWeight.Normal))

/** "tnum": the OpenType feature tag for tabular (fixed-width) figures (TYPE-022). */
private const val TABULAR_FIGURES = "tnum"

private fun roleStyle(size: Int, lineHeight: Int, weight: Int, letterSpacing: Int) = TextStyle(
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = letterSpacing.sp,
)

private fun numericStyle(size: Int, lineHeight: Int, weight: Int, letterSpacing: Int) =
    roleStyle(size, lineHeight, weight, letterSpacing).copy(fontFamily = JetBrainsMono, fontFeatureSettings = TABULAR_FIGURES)

/**
 * The styles of the text and numeric roles (TYPE-021 to TYPE-024), read as
 * `ColdfrontTheme.typography`. No style carries a colour: `AppText` and `NumericText` take it from
 * `ColdfrontTheme.colors`, so one typography serves every palette and accent.
 *
 * The defaults are the shared `typography` tokens (`tokens/shared/typography.json`), generated into
 * `GeneratedTokens.kt` (TOK-050): change the token, not these lines.
 */
@Immutable
public data class ColdfrontTypography(
    public val title: TextStyle = roleStyle(
        TYPOGRAPHY_TITLE_SIZE, TYPOGRAPHY_TITLE_LINE_HEIGHT, TYPOGRAPHY_TITLE_WEIGHT, TYPOGRAPHY_TITLE_LETTER_SPACING,
    ),
    public val body: TextStyle = roleStyle(
        TYPOGRAPHY_BODY_SIZE, TYPOGRAPHY_BODY_LINE_HEIGHT, TYPOGRAPHY_BODY_WEIGHT, TYPOGRAPHY_BODY_LETTER_SPACING,
    ),
    public val bodyStrong: TextStyle = roleStyle(
        TYPOGRAPHY_BODY_STRONG_SIZE, TYPOGRAPHY_BODY_STRONG_LINE_HEIGHT,
        TYPOGRAPHY_BODY_STRONG_WEIGHT, TYPOGRAPHY_BODY_STRONG_LETTER_SPACING,
    ),
    public val meta: TextStyle = roleStyle(
        TYPOGRAPHY_META_SIZE, TYPOGRAPHY_META_LINE_HEIGHT, TYPOGRAPHY_META_WEIGHT, TYPOGRAPHY_META_LETTER_SPACING,
    ),
    public val section: TextStyle = roleStyle(
        TYPOGRAPHY_SECTION_SIZE, TYPOGRAPHY_SECTION_LINE_HEIGHT,
        TYPOGRAPHY_SECTION_WEIGHT, TYPOGRAPHY_SECTION_LETTER_SPACING,
    ),
    public val numericLarge: TextStyle = numericStyle(
        TYPOGRAPHY_NUMERIC_LARGE_SIZE, TYPOGRAPHY_NUMERIC_LARGE_LINE_HEIGHT,
        TYPOGRAPHY_NUMERIC_LARGE_WEIGHT, TYPOGRAPHY_NUMERIC_LARGE_LETTER_SPACING,
    ),
    public val numericStat: TextStyle = numericStyle(
        TYPOGRAPHY_NUMERIC_STAT_SIZE, TYPOGRAPHY_NUMERIC_STAT_LINE_HEIGHT,
        TYPOGRAPHY_NUMERIC_STAT_WEIGHT, TYPOGRAPHY_NUMERIC_STAT_LETTER_SPACING,
    ),
    public val numericInline: TextStyle = numericStyle(
        TYPOGRAPHY_NUMERIC_INLINE_SIZE, TYPOGRAPHY_NUMERIC_INLINE_LINE_HEIGHT,
        TYPOGRAPHY_NUMERIC_INLINE_WEIGHT, TYPOGRAPHY_NUMERIC_INLINE_LETTER_SPACING,
    ),
) {
    /** The style [role] is drawn in. */
    internal fun style(role: TextRole): TextStyle = when (role) {
        TextRole.Title -> title
        TextRole.Body -> body
        TextRole.BodyStrong -> bodyStrong
        TextRole.Meta -> meta
        TextRole.Section -> section
    }

    /** The style [role] is drawn in. */
    internal fun style(role: NumericRole): TextStyle = when (role) {
        NumericRole.Large -> numericLarge
        NumericRole.Stat -> numericStat
        NumericRole.Inline -> numericInline
    }

    public companion object {
        /** The token values (TYPE-021). */
        public val Default: ColdfrontTypography = ColdfrontTypography()
    }
}

/**
 * The typography in composition. Unlike the colours it has a default (TYPE-031): it is the same for
 * every app, so reading it outside a theme cannot paint another app.
 */
internal val LocalColdfrontTypography: ProvidableCompositionLocal<ColdfrontTypography> =
    staticCompositionLocalOf { ColdfrontTypography.Default }
