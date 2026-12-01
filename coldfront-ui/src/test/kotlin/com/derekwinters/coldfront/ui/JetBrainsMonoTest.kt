package com.derekwinters.coldfront.ui

import android.graphics.Typeface
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.rememberTextMeasurer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

/** The bundled font and its licence (docs/spec/typography.md, TYPE-010 and TYPE-011). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class JetBrainsMonoTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val resources get() = RuntimeEnvironment.getApplication().resources

    // TYPE-010: the resource is JetBrains Mono (its name table names it, in UTF-16BE) and loads.
    @Test
    fun fontResolvesFromTheBundledResource() {
        val bytes = resources.openRawResource(R.font.coldfront_jetbrains_mono_regular).use { it.readBytes() }
        val name = String("JetBrains Mono".toByteArray(Charsets.UTF_16BE), Charsets.ISO_8859_1)
        assertTrue("the font's name table names JetBrains Mono", String(bytes, Charsets.ISO_8859_1).contains(name))
        assertNotNull(resources.getFont(R.font.coldfront_jetbrains_mono_regular))

        var resolved: Any? = null
        composeRule.setContent { resolved = LocalFontFamilyResolver.current.resolve(JetBrainsMono).value }
        composeRule.waitForIdle()
        assertTrue("resolved to $resolved", resolved is Typeface)
    }

    // TYPE-010: drawn in the numeric roles, a run of i is as wide as a run of W. The body role (the
    // platform's proportional sans) is the control: there, W is wider.
    @Test
    fun numericRolesAreMonospaced() {
        val widths = mutableMapOf<String, Int>()
        composeRule.setContent {
            val measurer = rememberTextMeasurer()
            val type = ColdfrontTypography.Default
            listOf(
                "large" to type.numericLarge,
                "stat" to type.numericStat,
                "inline" to type.numericInline,
                "body" to type.body,
            ).forEach { (name, style) ->
                widths["$name-i"] = measurer.measure("iiiiiiii", style).size.width
                widths["$name-W"] = measurer.measure("WWWWWWWW", style).size.width
            }
        }
        composeRule.waitForIdle()
        assertTrue("body: $widths", widths.getValue("body-W") > widths.getValue("body-i"))
        for (role in listOf("large", "stat", "inline")) {
            assertTrue("$role: $widths", widths.getValue("$role-i") > 0)
            assertEquals("$role: $widths", widths.getValue("$role-i"), widths.getValue("$role-W"))
        }
    }

    // TYPE-011
    @Test
    fun licenceShipsAsARawResource() {
        val text = resources.openRawResource(R.raw.coldfront_jetbrains_mono_ofl).bufferedReader().use { it.readText() }
        assertTrue(text.contains("Copyright 2020 The JetBrains Mono Project Authors"))
        assertTrue(text.contains("SIL OPEN FONT LICENSE Version 1.1"))
    }
}
