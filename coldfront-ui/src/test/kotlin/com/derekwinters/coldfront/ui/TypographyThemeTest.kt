package com.derekwinters.coldfront.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Typography in `ColdfrontTheme` (docs/spec/typography.md, TYPE-030 to TYPE-032). */
@RunWith(RobolectricTestRunner::class)
class TypographyThemeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val custom = ColdfrontTypography.Default.let {
        it.copy(body = it.body.copy(fontSize = 18.sp), numericLarge = it.numericLarge.copy(fontSize = 80.sp))
    }

    // TYPE-030
    @Test
    fun brandThemeProvidesTypography() {
        var read: ColdfrontTypography? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Water, darkTheme = true, typography = custom) { read = ColdfrontTheme.typography }
        }
        composeRule.waitForIdle()
        assertEquals(custom, read)
    }

    // TYPE-030
    @Test
    fun colorsThemeProvidesTypography() {
        var read: ColdfrontTypography? = null
        composeRule.setContent {
            ColdfrontTheme(colors = ColdfrontBrand.Chores.light, typography = custom) { read = ColdfrontTheme.typography }
        }
        composeRule.waitForIdle()
        assertEquals(custom, read)
    }

    // TYPE-030
    @Test
    fun typographyDefaultsToTheDefault() {
        var fromBrand: ColdfrontTypography? = null
        var fromColors: ColdfrontTypography? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Interval, darkTheme = false) { fromBrand = ColdfrontTheme.typography }
            ColdfrontTheme(colors = ColdfrontBrand.Interval.dark) { fromColors = ColdfrontTheme.typography }
        }
        composeRule.waitForIdle()
        assertEquals(ColdfrontTypography.Default, fromBrand)
        assertEquals(ColdfrontTypography.Default, fromColors)
    }

    // TYPE-030
    @Test
    fun aNestedThemeWins() {
        var outer: ColdfrontTypography? = null
        var inner: ColdfrontTypography? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Water, darkTheme = true) {
                outer = ColdfrontTheme.typography
                ColdfrontTheme(ColdfrontBrand.Water, darkTheme = true, typography = custom) { inner = ColdfrontTheme.typography }
            }
        }
        composeRule.waitForIdle()
        assertEquals(ColdfrontTypography.Default, outer)
        assertEquals(custom, inner)
    }

    // TYPE-031
    @Test
    fun outsideTheThemeTypographyIsTheDefault() {
        var read: ColdfrontTypography? = null
        composeRule.setContent { read = ColdfrontTheme.typography }
        composeRule.waitForIdle()
        assertEquals(ColdfrontTypography.Default, read)
    }

    // TYPE-032: every Material slot, read from MaterialTheme inside the theme, for a non-default
    // typography so the mapping is shown to follow what the theme was given.
    @Test
    fun materialTypographyIsTheRolesMapped() {
        var material: Typography? = null
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Stretch, darkTheme = false, typography = custom) { material = MaterialTheme.typography }
        }
        composeRule.waitForIdle()
        val m = material!!
        val t = custom
        assertEquals(t.numericLarge, m.displayLarge)
        assertEquals(t.numericLarge, m.displayMedium)
        assertEquals(t.numericLarge, m.displaySmall)
        assertEquals(t.title, m.headlineLarge)
        assertEquals(t.title, m.headlineMedium)
        assertEquals(t.title, m.headlineSmall)
        assertEquals(t.title, m.titleLarge)
        assertEquals(t.bodyStrong, m.titleMedium)
        assertEquals(t.bodyStrong, m.titleSmall)
        assertEquals(t.bodyStrong, m.labelLarge)
        assertEquals(t.body, m.bodyLarge)
        assertEquals(t.body, m.bodyMedium)
        assertEquals(t.meta, m.bodySmall)
        assertEquals(t.meta, m.labelMedium)
        assertEquals(t.meta, m.labelSmall)
    }
}
