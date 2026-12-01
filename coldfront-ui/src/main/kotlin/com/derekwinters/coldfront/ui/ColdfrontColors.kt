package com.derekwinters.coldfront.ui

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The shared colour roles (COLOR-001, docs/spec/color.md): every app gets the same fourteen, and a
 * brand gives them values. A component reads them from [ColdfrontTheme.colors], never a literal.
 *
 * There are no defaults: a preset comes from [ColdfrontBrand], generated from the brand's token
 * files, and an app's own colours name every role.
 */
@Immutable
public data class ColdfrontColors(
    /** The screen background. */
    public val bg: Color,
    /** Primary text and icons on [bg]. */
    public val fg: Color,
    /** Secondary text and icons: captions, hints, inactive labels. */
    public val dim: Color,
    /** Dividers, outlines and track strokes. */
    public val line: Color,
    /** Raised fills on [bg]: chips, fields, cards and steppers. */
    public val chip: Color,
    /** The brand colour: primary actions, selection and the active state. */
    public val accent: Color,
    /** Text and icons drawn on an [accent] fill, such as primary-button text. */
    public val onAccent: Color,
    /** A second emphasis beside [accent], such as a rest or recovery phase. */
    public val recovery: Color,
    /** A neutral state that is neither [accent] nor [recovery]. */
    public val neutral: Color,
    /** Destructive actions and errors. */
    public val destructive: Color,
    /** A target or ideal marker, such as the outer ring of a progress ring. */
    public val ideal: Color,
    /** A successful outcome. */
    public val success: Color,
    /** A caution that needs attention but is not an error. */
    public val warning: Color,
    /** Rewards and points. */
    public val points: Color,
) {
    /** Holds the builders of colours from elsewhere, such as [fromChoresPalette]. */
    public companion object
}
