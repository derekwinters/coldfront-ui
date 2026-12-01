package com.derekwinters.coldfront.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Reading the spacing scale from composition (docs/spec/tokens.md, TOK-010 and TOK-011). */
@RunWith(RobolectricTestRunner::class)
class LocalSpacingTest {

    @get:Rule
    val composeRule = createComposeRule()

    // TOK-010
    @Test
    fun withoutAProviderTheDefaultScaleIsRead() {
        var read: Spacing? = null
        composeRule.setContent { read = LocalSpacing.current }
        composeRule.waitForIdle()
        assertEquals(Spacing.Default, read)
    }

    // TOK-011
    @Test
    fun aProvidedScaleIsReadBelowItsProvider() {
        val provided = Spacing.Default.copy(md = 40.dp)
        var read: Spacing? = null
        composeRule.setContent {
            CompositionLocalProvider(LocalSpacing provides provided) { read = LocalSpacing.current }
        }
        composeRule.waitForIdle()
        assertEquals(provided, read)
    }
}
