package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** `UndoBar` (docs/spec/components.md, COMP-140 to COMP-142), inside a theme of [TestColors] (COMP-024). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class UndoBarTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.width(BarWidth).background(colors.bg)) { content() }
            }
        }
    }

    @Composable
    private fun Bar(message: String = "Removed 250 ml", onAction: () -> Unit = {}) {
        UndoBar(message = message, actionLabel = "Undo", onAction = onAction, modifier = Modifier.testTag(BAR))
    }

    private fun action() = composeRule.onNode(hasText("Undo") and hasClickAction())

    // COMP-140: radius.undo-bar is 8dp, so the corner pixel is bg; the start padding is chip.
    @Test
    fun theBarIsAChipFillWithItsCornersAndPadding() {
        show { Bar() }
        val image = composeRule.onNodeWithTag(BAR).captureNode()
        assertColorNear("outside the corner", colors.bg, image.pixelAt(1.dp, 1.dp, density))
        assertColorNear("the start padding", colors.chip, image.pixelAt(8.dp, 24.dp, density))
        val bar = composeRule.onNodeWithTag(BAR).getUnclippedBoundsInRoot()
        assertDpNear("full width", BarWidth, bar.right - bar.left)
        val message = composeRule.onNodeWithText("Removed 250 ml", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("message start", bar.left + 16.dp, message.left)
        assertDpNear("message centred", (bar.top + bar.bottom) / 2, (message.top + message.bottom) / 2)
        val undo = action().getUnclippedBoundsInRoot()
        assertDpNear("action end", bar.right - 4.dp, undo.right)
        assertDpNear("action centred", (bar.top + bar.bottom) / 2, (undo.top + undo.bottom) / 2)
    }

    // COMP-140
    @Test
    fun theMessageIsBodyFgAndTheActionBodyStrongFgAtTheEnd() {
        show { Bar() }
        val message = composeRule.textStyleOf("Removed 250 ml")
        assertEquals(colors.fg, message.color)
        assertEquals(ColdfrontTypography.Default.body.fontSize, message.fontSize)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, message.fontWeight)
        val label = composeRule.textStyleOf("Undo")
        assertEquals(colors.fg, label.color)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontSize, label.fontSize)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontWeight, label.fontWeight)
        val image = action().captureNode()
        assertColorNear("action fill", colors.chip, image.pixelAt(8.dp, (image.height / 2 / density).dp, density))
        assertColorNear("no outline", colors.chip, image.pixelAt((image.width / 2 / density).dp, 5.dp, density))
        val undo = action().getUnclippedBoundsInRoot()
        assertTrue("at least the button minimum wide", undo.right - undo.left >= 58.dp - 0.5.dp)
    }

    // COMP-140
    @Test
    fun theBarIsAtLeastTheTouchTargetHigh() {
        show { Bar() }
        composeRule.onNodeWithTag(BAR).assertHeightIsEqualTo(48.dp)
        action().assertTouchTargetAtLeast(48.dp)
    }

    // COMP-140: the bottom slot is spacing.lg from the window's end and bottom; the bar fills it
    // across, spacing.lg from the start too.
    @Test
    fun theBarFillsTheListLayoutsBottomSlot() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                ListLayout(title = "Today", modifier = Modifier.testTag(ROOT), bottomSlot = { Bar() }) {
                    item { StockListItem("250 ml") }
                }
            }
        }
        val root = composeRule.onNodeWithTag(ROOT).getUnclippedBoundsInRoot()
        val bar = composeRule.onNodeWithTag(BAR).getUnclippedBoundsInRoot()
        assertDpNear("start", root.left + 16.dp, bar.left)
        assertDpNear("end", root.right - 16.dp, bar.right)
        assertDpNear("bottom", root.bottom - 16.dp, bar.bottom)
    }

    // COMP-141
    @Test
    fun aTapOnTheActionCallsOnActionOnce() {
        var taps = 0
        show { Bar(onAction = { taps++ }) }
        action().performClick()
        assertEquals(1, taps)
    }

    // COMP-141: a tap the caller ignores leaves the bar; a new message replaces the old.
    @Test
    fun theBarStaysUntilTheCallerRemovesIt() {
        var message by mutableStateOf("Removed 250 ml")
        show { Bar(message = message) }
        action().performClick()
        composeRule.onNodeWithTag(BAR).assertExists()
        message = "Removed 500 ml"
        composeRule.onNodeWithText("Removed 500 ml").assertExists()
        composeRule.onNodeWithText("Removed 250 ml").assertDoesNotExist()
    }

    // COMP-142
    @Test
    fun theMessageIsAPoliteLiveRegionAndTheActionAButton() {
        show { Bar() }
        val message = composeRule.onNodeWithText("Removed 250 ml").fetchSemanticsNode().config
        assertEquals(LiveRegionMode.Polite, message[SemanticsProperties.LiveRegion])
        assertEquals(Role.Button, action().fetchSemanticsNode().config[SemanticsProperties.Role])
    }

    // COMP-142
    @Test
    fun aBlankMessageFails() = composeRule.assertFailsToCompose("message") {
        UndoBar(message = "", actionLabel = "Undo", onAction = {})
    }

    // COMP-142
    @Test
    fun aBlankActionLabelFails() = composeRule.assertFailsToCompose("action label") {
        UndoBar(message = "Removed 250 ml", actionLabel = " ", onAction = {})
    }

    private companion object {
        const val BAR = "bar"
        const val ROOT = "root"
        val BarWidth = 360.dp
    }
}
