package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

/** The text and numeric roles and their values (docs/spec/typography.md, TYPE-020 to TYPE-024). */
class ColdfrontTypographyTest {

    private val type = ColdfrontTypography.Default

    private val textStyles = listOf(type.title, type.body, type.bodyStrong, type.meta, type.section)
    private val numericStyles = listOf(type.numericLarge, type.numericStat, type.numericInline)

    private fun assertStyle(name: String, style: TextStyle, size: Int, lineHeight: Int, weight: Int, letterSpacing: Int) {
        assertEquals("$name size", size.sp, style.fontSize)
        assertEquals("$name line height", lineHeight.sp, style.lineHeight)
        assertEquals("$name weight", FontWeight(weight), style.fontWeight)
        assertEquals("$name letter spacing", letterSpacing.sp, style.letterSpacing)
    }

    // TYPE-020
    @Test
    fun hasTheFiveTextRolesAndThreeNumericRoles() {
        assertEquals(listOf("Title", "Body", "BodyStrong", "Meta", "Section"), TextRole.entries.map { it.name })
        assertEquals(listOf("Large", "Stat", "Inline"), NumericRole.entries.map { it.name })
    }

    // TYPE-021: the table of docs/spec/typography.md §1, in the platform's sans.
    @Test
    fun textRolesHaveTheirValues() {
        assertStyle("title", type.title, size = 20, lineHeight = 28, weight = 700, letterSpacing = 0)
        assertStyle("body", type.body, size = 16, lineHeight = 24, weight = 400, letterSpacing = 0)
        assertStyle("bodyStrong", type.bodyStrong, size = 16, lineHeight = 24, weight = 700, letterSpacing = 0)
        assertStyle("meta", type.meta, size = 13, lineHeight = 18, weight = 400, letterSpacing = 0)
        assertStyle("section", type.section, size = 13, lineHeight = 18, weight = 700, letterSpacing = 1)
        textStyles.forEach { assertNull(it.fontFamily) }
    }

    // TYPE-021: the numeric roles, in the bundled JetBrains Mono.
    @Test
    fun numericRolesHaveTheirValues() {
        assertStyle("numericLarge", type.numericLarge, size = 64, lineHeight = 72, weight = 400, letterSpacing = 0)
        assertStyle("numericStat", type.numericStat, size = 20, lineHeight = 28, weight = 400, letterSpacing = 0)
        assertStyle("numericInline", type.numericInline, size = 16, lineHeight = 24, weight = 400, letterSpacing = 0)
        numericStyles.forEach { assertEquals(JetBrainsMono, it.fontFamily) }
    }

    // TYPE-022
    @Test
    fun numericRolesUseTabularFigures() {
        numericStyles.forEach { assertEquals("tnum", it.fontFeatureSettings) }
        textStyles.forEach { assertNull(it.fontFeatureSettings) }
    }

    // TYPE-023
    @Test
    fun stylesCarryNoColour() {
        (textStyles + numericStyles).forEach { assertEquals(Color.Unspecified, it.color) }
    }

    // TYPE-024
    @Test
    fun isAValue() {
        assertEquals(ColdfrontTypography.Default, ColdfrontTypography())
        val bigger = type.copy(title = type.title.copy(fontSize = 24.sp))
        assertNotEquals(type, bigger)
        assertEquals(24.sp, bigger.title.fontSize)
        assertEquals(type.copy(title = bigger.title), bigger)
        assertEquals(type.body, bigger.body)
        assertEquals(type.numericLarge, bigger.numericLarge)
    }

    // TYPE-040, TYPE-041: what AppText and NumericText look a role up by.
    @Test
    fun styleLooksUpEachRole() {
        assertSame(type.title, type.style(TextRole.Title))
        assertSame(type.body, type.style(TextRole.Body))
        assertSame(type.bodyStrong, type.style(TextRole.BodyStrong))
        assertSame(type.meta, type.style(TextRole.Meta))
        assertSame(type.section, type.style(TextRole.Section))
        assertSame(type.numericLarge, type.style(NumericRole.Large))
        assertSame(type.numericStat, type.style(NumericRole.Stat))
        assertSame(type.numericInline, type.style(NumericRole.Inline))
    }
}
