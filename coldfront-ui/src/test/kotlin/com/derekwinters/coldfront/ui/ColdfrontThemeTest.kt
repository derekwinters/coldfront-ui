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
    fun providesTheAccentsThemeAndSpacing() {
        val spacing = Spacing.Default.copy(lg = 40.dp)
        var colors: ColdfrontColors? = null
        var readSpacing: Spacing? = null
        var local: Spacing? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontAccent.Teal, darkTheme = true, spacing = spacing) {
                colors = ColdfrontTheme.colors
                readSpacing = ColdfrontTheme.spacing
                local = LocalSpacing.current
            }
        }
        composeRule.waitForIdle()
        assertEquals(themeColors(ColdfrontAccent.Teal, darkTheme = true), colors)
        assertEquals(spacing, readSpacing)
        assertEquals(spacing, local)
    }

    // COLOR-050: spacing defaults to the default scale.
    @Test
    fun spacingDefaultsToTheDefaultScale() {
        var readSpacing: Spacing? = null
        composeRule.setContent {
            ColdfrontTheme(darkTheme = false) { readSpacing = ColdfrontTheme.spacing }
        }
        composeRule.waitForIdle()
        assertEquals(Spacing.Default, readSpacing)
    }

    // COLOR-050: with no accent the theme is the default accent's.
    @Test
    fun theAccentDefaultsToTheDefault() {
        var colors: ColdfrontColors? = null
        composeRule.setContent { ColdfrontTheme(darkTheme = true) { colors = ColdfrontTheme.colors } }
        composeRule.waitForIdle()
        assertEquals(themeColors(ColdfrontAccent.Default, darkTheme = true), colors)
    }

    // COLOR-050
    @Test
    fun providesThePalette() {
        var colors: ColdfrontColors? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontAccent.Teal, darkTheme = false, palette = ColdfrontPalette.Frog) {
                colors = ColdfrontTheme.colors
            }
        }
        composeRule.waitForIdle()
        assertEquals(themeColors(ColdfrontAccent.Teal, darkTheme = false, palette = ColdfrontPalette.Frog), colors)
        assertEquals(ColdfrontAccent.Teal.dark, colors?.accent)
    }

    // COLOR-050: with no palette the theme follows the system between Dark and Light.
    @Test
    fun thePaletteDefaultsToSystem() {
        var dark: ColdfrontColors? = null
        var light: ColdfrontColors? = null
        composeRule.setContent {
            ColdfrontTheme(darkTheme = true) { dark = ColdfrontTheme.colors }
            ColdfrontTheme(darkTheme = false) { light = ColdfrontTheme.colors }
        }
        composeRule.waitForIdle()
        assertEquals(themeColors(ColdfrontAccent.Default, darkTheme = true, palette = ColdfrontPalette.Dark), dark)
        assertEquals(themeColors(ColdfrontAccent.Default, darkTheme = false, palette = ColdfrontPalette.Light), light)
    }

    // COLOR-051: darkTheme chooses only for System; Paper is light whatever it says.
    @Test
    fun aPaletteOtherThanSystemIgnoresDarkTheme() {
        var colors: ColdfrontColors? = null
        composeRule.setContent {
            ColdfrontTheme(darkTheme = true, palette = ColdfrontPalette.Paper) { colors = ColdfrontTheme.colors }
        }
        composeRule.waitForIdle()
        assertEquals(themeColors(ColdfrontAccent.Default, darkTheme = false, palette = ColdfrontPalette.Paper), colors)
    }

    // COLOR-051: Robolectric's default configuration is not night mode.
    @Test
    fun followsTheSystemLightSetting() {
        var colors: ColdfrontColors? = null
        composeRule.setContent { ColdfrontTheme(ColdfrontAccent.Pink) { colors = ColdfrontTheme.colors } }
        composeRule.waitForIdle()
        assertEquals(themeColors(ColdfrontAccent.Pink, darkTheme = false), colors)
    }

    // COLOR-051
    @Test
    @Config(qualifiers = "night")
    fun followsTheSystemDarkSetting() {
        var colors: ColdfrontColors? = null
        composeRule.setContent { ColdfrontTheme(ColdfrontAccent.Pink) { colors = ColdfrontTheme.colors } }
        composeRule.waitForIdle()
        assertEquals(themeColors(ColdfrontAccent.Pink, darkTheme = true), colors)
    }

    // COLOR-052: the internal entry the tests draw with gives its colours unchanged.
    @Test
    fun providesAppColorsUnchanged() {
        val own = TestColors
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

    // COLOR-052: an app chooses an accent and a palette; no public entry takes its own colours.
    @Test
    fun noPublicEntryTakesColours() {
        val entries = ColdfrontTheme::class.java.declaredMethods
            .filter { it.name == "invoke" && java.lang.reflect.Modifier.isPublic(it.modifiers) }
        assertTrue("no public ColdfrontTheme { } entry found", entries.isNotEmpty())
        entries.forEach { method ->
            assertTrue(method.toString(), method.parameterTypes.none { it == ColdfrontColors::class.java })
            assertTrue(method.toString(), method.parameterTypes.contains(ColdfrontAccent::class.java))
            assertTrue(method.toString(), method.parameterTypes.contains(ColdfrontPalette::class.java))
        }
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
            ColdfrontTheme(ColdfrontAccent.Gold, darkTheme = true) {
                outer = ColdfrontTheme.colors
                ColdfrontTheme(ColdfrontAccent.Violet, darkTheme = false) { inner = ColdfrontTheme.colors }
            }
        }
        composeRule.waitForIdle()
        assertEquals(themeColors(ColdfrontAccent.Gold, darkTheme = true), outer)
        assertEquals(themeColors(ColdfrontAccent.Violet, darkTheme = false), inner)
    }

    // COLOR-060
    @Test
    fun providesTheMappedMaterialScheme() {
        var primary: Color? = null
        var surfaceVariant: Color? = null
        var onError: Color? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontAccent.Teal, darkTheme = true) {
                primary = MaterialTheme.colorScheme.primary
                surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
                onError = MaterialTheme.colorScheme.onError
            }
        }
        composeRule.waitForIdle()
        val expected = coldfrontColorScheme(themeColors(ColdfrontAccent.Teal, darkTheme = true))
        assertEquals(expected.primary, primary)
        assertEquals(expected.surfaceVariant, surfaceVariant)
        assertEquals(expected.onError, onError)
    }
}
