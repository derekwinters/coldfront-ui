package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `PrimaryButton`, `SecondaryButton`, `DestructiveButton` and `TextButton` (docs/spec/components.md,
 * COMP-004 to COMP-007 and COMP-020 to COMP-024). Colours are read back from pixels and from the text's laid-out
 * style, inside a theme of [TestColors], which no brand uses (COMP-024).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ButtonsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(spacing: Spacing = Spacing.Default, content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors, spacing = spacing) {
                Column(Modifier.background(colors.bg).padding(16.dp)) { content() }
            }
        }
    }

    private fun button(text: String) = composeRule.onNode(hasText(text) and hasClickAction())

    private fun textStyleOf(text: String): TextStyle {
        val results = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single().layoutInput.style
    }

    /** The fill, 8dp in from the left edge and halfway down: clear of the corners, outline and text. */
    private fun fillOf(text: String): Color {
        val image = button(text).captureNode()
        return image.pixelAt(8.dp, (image.height / 2 / density).dp, density)
    }

    // COMP-004
    @Test
    fun primaryButtonDrawsOnAccentTextOnAnAccentFill() {
        show { PrimaryButton("Save", onClick = {}) }
        assertColorNear("fill", colors.accent, fillOf("Save"))
        val style = textStyleOf("Save")
        assertEquals(colors.onAccent, style.color)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontWeight, style.fontWeight)
    }

    // COMP-005: the outline's dashes run along the top edge, inside the button, in `line`.
    @Test
    fun secondaryButtonDrawsDimTextOnChipWithADashedLineOutline() {
        show { SecondaryButton("Skip", onClick = {}) }
        assertColorNear("fill", colors.chip, fillOf("Skip"))
        assertEquals(colors.dim, textStyleOf("Skip").color)
        val image = button("Skip").captureNode()
        val pixels = image.toPixelMap()
        // The drawn button is spacing.sm + 24sp + spacing.sm = 40dp high in a 48dp target: its top
        // edge is 4dp down. The outline's top stroke is the 2dp below that.
        val row = ((4 + 1) * density).toInt()
        val strip = (((16) * density).toInt() until ((image.width / density - 16) * density).toInt())
            .map { pixels[it, row] }
        val dashes = strip.count { isNear(it, colors.line, tolerance = 40) }
        val gaps = strip.count { isNear(it, colors.chip, tolerance = 40) }
        assert(dashes > strip.size / 3) { "expected the line colour along the top edge, got $dashes of ${strip.size}" }
        assert(gaps > strip.size / 8) { "expected chip between the dashes, got $gaps of ${strip.size}" }
    }

    // COMP-006: TestColors' magenta destructive contrasts more with bg than with fg.
    @Test
    fun destructiveButtonDrawsTheMoreContrastingInkOnADestructiveFill() {
        show { DestructiveButton("Delete", onClick = {}) }
        assertColorNear("fill", colors.destructive, fillOf("Delete"))
        assertEquals(colors.bg, textStyleOf("Delete").color)
    }

    // COMP-006: with a dark destructive, the light fg wins.
    @Test
    fun destructiveButtonInkFollowsContrastNotAFixedRole() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors.copy(destructive = Color(0xFF400000))) {
                DestructiveButton("Delete", onClick = {})
            }
        }
        assertEquals(colors.fg, textStyleOf("Delete").color)
    }

    // COMP-020
    @Test
    fun aClickCallsOnClickOnce() {
        val clicks = mutableListOf<String>()
        show {
            PrimaryButton("Save", onClick = { clicks += "primary" })
            SecondaryButton("Skip", onClick = { clicks += "secondary" })
            DestructiveButton("Delete", onClick = { clicks += "destructive" })
            TextButton("Retry", onClick = { clicks += "text" })
        }
        button("Save").performClick()
        button("Skip").performClick()
        button("Delete").performClick()
        button("Retry").performClick()
        assertEquals(listOf("primary", "secondary", "destructive", "text"), clicks)
    }

    // COMP-020
    @Test
    fun aDisabledButtonIgnoresClicks() {
        var clicks = 0
        show {
            PrimaryButton("Save", onClick = { clicks++ }, enabled = false)
            SecondaryButton("Skip", onClick = { clicks++ }, enabled = false)
            DestructiveButton("Delete", onClick = { clicks++ }, enabled = false)
            TextButton("Retry", onClick = { clicks++ }, enabled = false)
        }
        listOf("Save", "Skip", "Delete", "Retry").forEach { button(it).performClick() }
        assertEquals(0, clicks)
    }

    // COMP-021
    @Test
    fun eachButtonIsOneButtonNodeWithItsEnabledState() {
        show {
            PrimaryButton("Save", onClick = {})
            SecondaryButton("Skip", onClick = {}, enabled = false)
            DestructiveButton("Delete", onClick = {})
            TextButton("Retry", onClick = {}, enabled = false)
            TextButton("Next", onClick = {})
        }
        for (text in listOf("Save", "Skip", "Delete", "Retry", "Next")) {
            val node = button(text).fetchSemanticsNode()
            assertEquals(text, Role.Button, node.config[SemanticsProperties.Role])
        }
        button("Save").assertIsEnabled()
        button("Skip").assertIsNotEnabled()
        button("Delete").assertIsEnabled()
        button("Retry").assertIsNotEnabled()
        button("Next").assertIsEnabled()
    }

    // COMP-022
    @Test
    fun everyButtonHasTheMinimumTouchTarget() {
        show {
            PrimaryButton("A", onClick = {})
            SecondaryButton("B", onClick = {})
            DestructiveButton("C", onClick = {}, enabled = false)
            TextButton("D", onClick = {})
        }
        for (text in listOf("A", "B", "C", "D")) button(text).assertTouchTargetAtLeast(48.dp)
    }

    // COMP-023
    @Test
    fun aDisabledButtonDrawsFillAndInkAtTheDisabledOpacity() {
        show {
            PrimaryButton("Save", onClick = {}, enabled = false)
            SecondaryButton("Skip", onClick = {}, enabled = false)
            DestructiveButton("Delete", onClick = {}, enabled = false)
            TextButton("Retry", onClick = {}, enabled = false)
        }
        assertColorNear("primary fill", disabled(colors.accent, colors.bg), fillOf("Save"))
        assertColorNear("secondary fill", disabled(colors.chip, colors.bg), fillOf("Skip"))
        assertColorNear("destructive fill", disabled(colors.destructive, colors.bg), fillOf("Delete"))
        assertEquals(colors.onAccent.copy(alpha = 0.38f), textStyleOf("Save").color)
        assertEquals(colors.dim.copy(alpha = 0.38f), textStyleOf("Skip").color)
        assertEquals(colors.bg.copy(alpha = 0.38f), textStyleOf("Delete").color)
        assertEquals(colors.fg.copy(alpha = 0.38f), textStyleOf("Retry").color)
    }

    // COMP-004, COMP-024: the vertical padding is ColdfrontTheme.spacing.sm. Two buttons, one in a
    // theme with sm at 16dp and one at 20dp (both tall enough to pass the 40dp minimum), differ in
    // drawn height by twice the 4dp difference.
    @Test
    fun paddingComesFromTheThemesSpacing() {
        composeRule.setContent {
            Column(Modifier.background(colors.bg).padding(16.dp)) {
                ColdfrontTheme(colors = colors, spacing = Spacing.Default.copy(sm = 16.dp)) { PrimaryButton("A", onClick = {}) }
                ColdfrontTheme(colors = colors, spacing = Spacing.Default.copy(sm = 20.dp)) { PrimaryButton("B", onClick = {}) }
            }
        }
        val a = button("A").captureNode().drawnHeightPx(8.dp, colors.bg, density) / density
        val b = button("B").captureNode().drawnHeightPx(8.dp, colors.bg, density) / density
        assertEquals(8f, b - a, 1.5f)
    }

    // COMP-004: a short label is drawn at the minimum size, 58 by 40dp, inside its 48dp-high target.
    @Test
    fun aShortButtonIsDrawnAtTheMinimumSize() {
        show { PrimaryButton("A", onClick = {}) }
        val image = button("A").captureNode()
        assertEquals(40f, image.drawnHeightPx(8.dp, colors.bg, density) / density, 1.5f)
        assertEquals(58f, image.drawnWidthPx(colors.bg) / density, 1.5f)
        assertEquals(48f, image.height / density, 0.5f)
    }

    // COMP-007: the label is fg in BodyStrong, and where a filled button shows its fill the screen's
    // bg shows through.
    @Test
    fun textButtonDrawsFgBodyStrongTextWithNoFillOfItsOwn() {
        show { TextButton("Clear filters", onClick = {}) }
        assertColorNear("behind the label", colors.bg, fillOf("Clear filters"))
        val style = textStyleOf("Clear filters")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontWeight, style.fontWeight)
    }

    // COMP-007: on a chip panel, as in a dialog's content, the panel shows through.
    @Test
    fun textButtonOnAChipPanelShowsThePanelBehindIt() {
        show {
            Box(Modifier.background(colors.chip).padding(16.dp)) { TextButton("Delete stretch", onClick = {}) }
        }
        assertColorNear("behind the label", colors.chip, fillOf("Delete stretch"))
        assertEquals(colors.fg, textStyleOf("Delete stretch").color)
    }

    // COMP-007: a short label is laid out at the text buttons' minimum width, 58dp, and the 48dp
    // touch target's height, though nothing is drawn around it.
    @Test
    fun aShortTextButtonIsLaidOutAtTheMinimumWidth() {
        show { TextButton("A", onClick = {}) }
        val image = button("A").captureNode()
        assertEquals(58f, image.width / density, 1.5f)
        assertEquals(48f, image.height / density, 0.5f)
    }

    // COMP-007, COMP-023: disabled, the label is dimmed and there is still no fill: the opacity
    // scales a transparent fill's alpha, so it does not turn into a dark veil.
    @Test
    fun aDisabledTextButtonStillHasNoFill() {
        show {
            TextButton("Retry", onClick = {}, enabled = false)
            Box(Modifier.background(colors.chip).padding(16.dp)) { TextButton("Next", onClick = {}, enabled = false) }
        }
        assertColorNear("on bg", colors.bg, fillOf("Retry"))
        assertColorNear("on chip", colors.chip, fillOf("Next"))
    }
}
