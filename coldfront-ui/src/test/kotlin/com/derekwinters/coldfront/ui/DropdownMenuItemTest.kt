package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `DropdownMenuItem` (docs/spec/components.md, COMP-205 to COMP-207) inside a theme of
 * [TestColors] (COMP-024), drawn in a 200dp column on `chip`, as the menu's panel holds it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h720dp")
class DropdownMenuItemTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(item: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.bg).padding(16.dp)) {
                    Box(Modifier.width(200.dp).background(colors.chip)) { item() }
                }
            }
        }
    }

    private fun bounds(tag: String): DpRect = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun textBounds(text: String): DpRect =
        composeRule.onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()

    // COMP-205: as wide as the menu, a touch target high, the text at the padding with no slot.
    @Test
    fun anItemIsAsWideAsTheMenuATouchTargetHighWithItsTextAtThePadding() {
        show { DropdownMenuItem("Log out", onClick = {}, modifier = Modifier.testTag(ITEM)) }
        val item = bounds(ITEM)
        assertDpNear("width", 200.dp, item.right - item.left)
        assertDpNear("height", 48.dp, item.bottom - item.top)
        assertDpNear("text start", item.left + 12.dp, textBounds("Log out").left)
    }

    // COMP-205
    @Test
    fun theTextIsBodyFg() {
        show { DropdownMenuItem("Log out", onClick = {}) }
        val style = composeRule.textStyleOf("Log out")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.body.fontSize, style.fontSize)
    }

    // COMP-205: the icon in a size.icon slot at the padding, tinted fg; the text spacing.md after it.
    @Test
    fun aLeadingIconIsFgInTheSlotBeforeTheText() {
        show { DropdownMenuItem("Log out", onClick = {}, modifier = Modifier.testTag(ITEM), leadingIcon = SquareIcon) }
        val item = bounds(ITEM)
        assertDpNear("text start", item.left + 12.dp + 24.dp + 12.dp, textBounds("Log out").left)
        val image = composeRule.onNodeWithTag(ITEM).captureNode()
        assertColorNear("the icon", colors.fg, image.pixelAt(24.dp, 24.dp, density))
        assertColorNear("before the slot", colors.chip, image.pixelAt(6.dp, 24.dp, density))
    }

    // COMP-205: checked, the slot holds Checkbox's check in fg: the path passes 42% across, 72% down.
    @Test
    fun aCheckedItemDrawsAnFgCheckInTheSlot() {
        show { DropdownMenuItem("Alex", onClick = {}, modifier = Modifier.testTag(ITEM), checked = true) }
        val image = composeRule.onNodeWithTag(ITEM).captureNode()
        assertTrue("the check in fg", image.anyPixelNear(colors.fg, CHECK_X, CHECK_Y, density, tolerance = 8))
        assertColorNear("off the check", colors.chip, image.pixelAt((12 + 24 * 0.8f).dp, (12 + 24 * 0.8f).dp, density))
        assertDpNear("text start", bounds(ITEM).left + 48.dp, textBounds("Alex").left)
    }

    // COMP-205: unchecked, the slot is kept and empty, so the labels line up.
    @Test
    fun anUncheckedItemKeepsTheSlotEmpty() {
        show { DropdownMenuItem("Sam", onClick = {}, modifier = Modifier.testTag(ITEM), checked = false) }
        val image = composeRule.onNodeWithTag(ITEM).captureNode()
        assertFalse("no check", image.anyPixelNear(colors.fg, CHECK_X, CHECK_Y, density, tolerance = 64))
        assertDpNear("text start", bounds(ITEM).left + 48.dp, textBounds("Sam").left)
    }

    // COMP-205
    @Test
    fun anIconAndACheckTogetherFail() = composeRule.assertFailsToCompose("leadingIcon or checked") {
        DropdownMenuItem("Alex", onClick = {}, leadingIcon = SquareIcon, checked = true)
    }

    // COMP-205
    @Test
    fun aBlankTextFails() = composeRule.assertFailsToCompose("menu item's text") {
        DropdownMenuItem(" ", onClick = {})
    }

    // COMP-206
    @Test
    fun aTapCallsOnClickOnce() {
        var clicks = 0
        show { DropdownMenuItem("Log out", onClick = { clicks++ }) }
        composeRule.onNode(hasText("Log out") and hasClickAction()).performClick()
        assertEquals(1, clicks)
    }

    // COMP-206: a checkable item reports a tap the same way; the caller flips it.
    @Test
    fun aTapOnACheckableItemCallsOnClickOnce() {
        var clicks = 0
        show { DropdownMenuItem("Alex", onClick = { clicks++ }, checked = false) }
        composeRule.onNode(hasText("Alex") and hasClickAction()).performClick()
        assertEquals(1, clicks)
    }

    // COMP-206 and COMP-023
    @Test
    fun aDisabledItemIgnoresTapsAndDrawsAtTheDisabledOpacity() {
        var clicks = 0
        show { DropdownMenuItem("No assignees", onClick = { clicks++ }, modifier = Modifier.testTag(ITEM), checked = true, enabled = false) }
        composeRule.onNodeWithTag(ITEM).assertIsNotEnabled().performClick()
        assertEquals(0, clicks)
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("No assignees").color)
        val image = composeRule.onNodeWithTag(ITEM).captureNode()
        assertTrue("the check, dimmed", image.anyPixelNear(disabled(colors.fg, colors.chip), CHECK_X, CHECK_Y, density, tolerance = 8))
        assertFalse("not at full fg", image.anyPixelNear(colors.fg, CHECK_X, CHECK_Y, density, tolerance = 8))
    }

    // COMP-207: an action is one Button node with its text and enabled state.
    @Test
    fun anActionItemIsOneButtonNode() {
        show { DropdownMenuItem("Log out", onClick = {}, modifier = Modifier.testTag(ITEM), leadingIcon = SquareIcon) }
        composeRule.onNodeWithTag(ITEM)
            .assertIsEnabled()
            .assert(hasText("Log out"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ToggleableState))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
    }

    // COMP-207: a checkable item is a Checkbox node with its state.
    @Test
    fun aCheckableItemIsACheckboxNodeWithItsState() {
        show {
            Box {
                DropdownMenuItem("Alex", onClick = {}, modifier = Modifier.testTag(ITEM), checked = true)
            }
        }
        composeRule.onNodeWithTag(ITEM)
            .assert(hasText("Alex"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On))
    }

    // COMP-207
    @Test
    fun anUncheckedItemIsOff() {
        show { DropdownMenuItem("Sam", onClick = {}, modifier = Modifier.testTag(ITEM), checked = false) }
        composeRule.onNodeWithTag(ITEM)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Off))
    }

    private companion object {
        const val ITEM = "item"

        /** Around the check's lowest vertex, 42% across and 72% down the slot at 12dp, 12dp. */
        val CHECK_X = 21..23
        val CHECK_Y = 28..30
    }
}
