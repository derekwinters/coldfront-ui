package com.derekwinters.coldfront.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The root theme (docs/spec/color.md, COLOR-050 to COLOR-054 and COLOR-060). */
@RunWith(RobolectricTestRunner::class)
class ColdfrontThemeTest {

    @get:Rule
    val composeRule = createComposeRule()

    // COLOR-050
    @Test
    fun providesTheBrandsColorsAndSpacing() {
        val spacing = Spacing.Default.copy(lg = 40.dp)
        var colors: ColdfrontColors? = null
        var readSpacing: Spacing? = null
        var local: Spacing? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Water, darkTheme = true, spacing = spacing) {
                colors = ColdfrontTheme.colors
                readSpacing = ColdfrontTheme.spacing
                local = LocalSpacing.current
            }
        }
        composeRule.waitForIdle()
        assertEquals(ColdfrontBrand.Water.dark, colors)
        assertEquals(spacing, readSpacing)
        assertEquals(spacing, local)
    }

    // COLOR-050: spacing defaults to the default scale.
    @Test
    fun spacingDefaultsToTheDefaultScale() {
        var readSpacing: Spacing? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Interval, darkTheme = false) { readSpacing = ColdfrontTheme.spacing }
        }
        composeRule.waitForIdle()
        assertEquals(Spacing.Default, readSpacing)
    }

    // COLOR-051: Robolectric's default configuration is not night mode.
    @Test
    fun followsTheSystemLightSetting() {
        var colors: ColdfrontColors? = null
        composeRule.setContent { ColdfrontTheme(ColdfrontBrand.Chores) { colors = ColdfrontTheme.colors } }
        composeRule.waitForIdle()
        assertEquals(ColdfrontBrand.Chores.light, colors)
    }

    // COLOR-051
    @Test
    @Config(qualifiers = "night")
    fun followsTheSystemDarkSetting() {
        var colors: ColdfrontColors? = null
        composeRule.setContent { ColdfrontTheme(ColdfrontBrand.Chores) { colors = ColdfrontTheme.colors } }
        composeRule.waitForIdle()
        assertEquals(ColdfrontBrand.Chores.dark, colors)
    }

    // COLOR-052
    @Test
    fun providesAppColorsUnchanged() {
        val own = ColdfrontBrand.Stretch.light.copy(accent = Color(0xFF123456))
        var colors: ColdfrontColors? = null
        var readSpacing: Spacing? = null
        composeRule.setContent {
            ColdfrontTheme(colors = own) {
                colors = ColdfrontTheme.colors
                readSpacing = ColdfrontTheme.spacing
            }
        }
        composeRule.waitForIdle()
        assertEquals(own, colors)
        assertEquals(Spacing.Default, readSpacing)
    }

    // COLOR-053
    @Test
    fun colorsOutsideTheThemeFail() {
        val error = assertThrows(IllegalStateException::class.java) {
            composeRule.setContent { ColdfrontTheme.colors }
            composeRule.waitForIdle()
        }
        assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("ColdfrontTheme"))
    }

    // COLOR-054
    @Test
    fun aNestedThemeWins() {
        var outer: ColdfrontColors? = null
        var inner: ColdfrontColors? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Water, darkTheme = true) {
                outer = ColdfrontTheme.colors
                ColdfrontTheme(ColdfrontBrand.Vocabulary, darkTheme = false) { inner = ColdfrontTheme.colors }
            }
        }
        composeRule.waitForIdle()
        assertEquals(ColdfrontBrand.Water.dark, outer)
        assertEquals(ColdfrontBrand.Vocabulary.light, inner)
    }

    // COLOR-060
    @Test
    fun providesTheMappedMaterialScheme() {
        var primary: Color? = null
        var surfaceVariant: Color? = null
        var onError: Color? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Stretch, darkTheme = true) {
                primary = MaterialTheme.colorScheme.primary
                surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
                onError = MaterialTheme.colorScheme.onError
            }
        }
        composeRule.waitForIdle()
        val expected = coldfrontColorScheme(ColdfrontBrand.Stretch.dark)
        assertEquals(expected.primary, primary)
        assertEquals(expected.surfaceVariant, surfaceVariant)
        assertEquals(expected.onError, onError)
    }
}
