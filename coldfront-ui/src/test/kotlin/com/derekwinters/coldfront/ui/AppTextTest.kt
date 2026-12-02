package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * `AppText` and `NumericText` (docs/spec/typography.md, TYPE-040 and TYPE-041). Each test reads
 * back the style the text was laid out in, from its semantics.
 */
@RunWith(RobolectricTestRunner::class)
class AppTextTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = themeColors(ColdfrontAccent.Default, darkTheme = true)
    private val type = ColdfrontTypography.Default

    private fun styleOf(text: String): TextStyle {
        val results = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single().layoutInput.style
    }

    private fun assertDrawnIn(text: String, expected: TextStyle, color: Color) {
        val style = styleOf(text)
        assertEquals("$text size", expected.fontSize, style.fontSize)
        assertEquals("$text line height", expected.lineHeight, style.lineHeight)
        assertEquals("$text weight", expected.fontWeight, style.fontWeight)
        assertEquals("$text letter spacing", expected.letterSpacing, style.letterSpacing)
        assertEquals("$text family", expected.fontFamily, style.fontFamily)
        assertEquals("$text features", expected.fontFeatureSettings, style.fontFeatureSettings)
        assertEquals("$text colour", color, style.color)
    }

    // TYPE-040: fg for Title, Body and BodyStrong; dim for Meta and Section.
    @Test
    fun appTextDrawsEachRoleInItsStyleAndColour() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column { TextRole.entries.forEach { AppText(it.name, role = it) } }
            }
        }
        assertDrawnIn("Title", type.title, colors.fg)
        assertDrawnIn("Body", type.body, colors.fg)
        assertDrawnIn("BodyStrong", type.bodyStrong, colors.fg)
        assertDrawnIn("Meta", type.meta, colors.dim)
        assertDrawnIn("Section", type.section, colors.dim)
    }

    // TYPE-040
    @Test
    fun appTextDefaultsToBodyUnaligned() {
        composeRule.setContent { ColdfrontTheme(colors = colors) { AppText("hello") } }
        assertDrawnIn("hello", type.body, colors.fg)
        assertEquals(TextAlign.Unspecified, styleOf("hello").textAlign)
    }

    // TYPE-040
    @Test
    fun appTextColourReplacesTheRolesAndAlignIsApplied() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                AppText("Goal met", role = TextRole.Meta, color = colors.accent, textAlign = TextAlign.Center)
            }
        }
        assertDrawnIn("Goal met", type.meta, colors.accent)
        assertEquals(TextAlign.Center, styleOf("Goal met").textAlign)
    }

    // TYPE-040: the style comes from the theme's typography, not the default.
    @Test
    fun appTextReadsTheThemesTypography() {
        val custom = type.copy(body = type.body.copy(fontSize = 30.sp))
        composeRule.setContent { ColdfrontTheme(colors = colors, typography = custom) { AppText("big") } }
        assertDrawnIn("big", custom.body, colors.fg)
    }

    // TYPE-041
    @Test
    fun numericTextDrawsEachRoleInFg() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column {
                    NumericText("1,470", NumericRole.Large)
                    NumericText("250", NumericRole.Stat)
                    NumericText("00:45", NumericRole.Inline)
                }
            }
        }
        assertDrawnIn("1,470", type.numericLarge, colors.fg)
        assertDrawnIn("250", type.numericStat, colors.fg)
        assertDrawnIn("00:45", type.numericInline, colors.fg)
        assertEquals(TextAlign.Unspecified, styleOf("250").textAlign)
    }

    // TYPE-041
    @Test
    fun numericTextColourAndAlignAreApplied() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                NumericText("12", NumericRole.Stat, color = colors.recovery, textAlign = TextAlign.End)
            }
        }
        assertDrawnIn("12", type.numericStat, colors.recovery)
        assertEquals(TextAlign.End, styleOf("12").textAlign)
    }

    // TYPE-041
    @Test
    fun numericTextReadsTheThemesTypography() {
        val custom = type.copy(numericStat = type.numericStat.copy(fontSize = 26.sp))
        composeRule.setContent {
            ColdfrontTheme(colors = colors, typography = custom) { NumericText("7", NumericRole.Stat) }
        }
        assertDrawnIn("7", custom.numericStat, colors.fg)
    }
}
