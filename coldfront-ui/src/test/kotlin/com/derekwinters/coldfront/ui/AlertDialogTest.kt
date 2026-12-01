package com.derekwinters.coldfront.ui

import android.view.MotionEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

/**
 * `AlertDialog` (docs/spec/components.md, COMP-130 to COMP-134) inside a theme of [TestColors]
 * (COMP-024). The window, the callbacks and the semantics are tested on the dialog itself; the
 * drawing and the layout on its panel drawn in place ([DialogPanel], what the dialog's window
 * holds), so a pixel can be read against a known `bg` behind it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Wider than the panel's 560dp maximum, so the maximum is the panel's and not the window's.
@Config(qualifiers = "w700dp-h720dp")
class AlertDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    /** The panel drawn in place on `bg`, 16dp in from the window's corner. */
    private fun showPanel(
        layoutDirection: LayoutDirection = LayoutDirection.Ltr,
        container: Modifier = Modifier,
        panel: @Composable () -> Unit,
    ) {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                ColdfrontTheme(colors = colors) {
                    Box(Modifier.background(colors.bg).padding(16.dp).then(container)) { panel() }
                }
            }
        }
    }

    @Composable
    private fun Panel(
        text: String? = "This can't be undone.",
        content: (@Composable () -> Unit)? = null,
        cancelText: String? = "Cancel",
        isConfirmDestructive: Boolean = false,
        confirmEnabled: Boolean = true,
    ) {
        DialogPanel(
            title = "Delete preset?",
            confirmText = "Delete",
            onConfirm = {},
            onCancel = {},
            modifier = Modifier.testTag(PANEL),
            text = text,
            content = content,
            cancelText = cancelText,
            isConfirmDestructive = isConfirmDestructive,
            confirmEnabled = confirmEnabled,
        )
    }

    private fun showDialog(
        onConfirm: () -> Unit = {},
        onDismissRequest: () -> Unit = {},
        onCancel: (() -> Unit)? = null,
        confirmEnabled: Boolean = true,
    ) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.size(100.dp).testTag(SCREEN))
                AlertDialog(
                    title = "Delete preset?",
                    confirmText = "Delete",
                    onConfirm = onConfirm,
                    onDismissRequest = onDismissRequest,
                    modifier = Modifier.testTag(PANEL),
                    text = "This can't be undone.",
                    cancelText = "Cancel",
                    onCancel = onCancel,
                    isConfirmDestructive = true,
                    confirmEnabled = confirmEnabled,
                )
            }
        }
    }

    private fun button(text: String) = composeRule.onNode(hasText(text) and hasClickAction())

    private fun bounds(tag: String): DpRect = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private fun buttonBounds(text: String): DpRect = button(text).getUnclippedBoundsInRoot()

    private fun textBounds(text: String): DpRect =
        composeRule.onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()

    /** A button's fill: 8dp in from its start edge and halfway down, clear of its corners and text. */
    private fun fillOf(text: String): Color {
        val image = button(text).captureNode()
        return image.pixelAt(8.dp, (image.height / 2 / density).dp, density)
    }

    // COMP-130: radius.dialog is 28dp, so 3dp in from the corner is outside the curve, and 14dp in
    // is inside it (a radius of 8dp would fill both).
    @Test
    fun thePanelIsAChipFillWithDialogCornersAndPadding() {
        showPanel { Panel() }
        val image = composeRule.onNodeWithTag(PANEL).captureNode()
        assertColorNear("outside the corner", colors.bg, image.pixelAt(3.dp, 3.dp, density))
        assertColorNear("inside the corner", colors.chip, image.pixelAt(14.dp, 14.dp, density))
        assertColorNear("the top padding", colors.chip, image.pixelAt((image.width / 2 / density).dp, 12.dp, density))
        val panel = bounds(PANEL)
        val title = textBounds("Delete preset?")
        assertDpNear("title start", panel.left + 24.dp, title.left)
        assertDpNear("title top", panel.top + 24.dp, title.top)
        val confirm = buttonBounds("Delete")
        assertDpNear("affirmative end", panel.right - 24.dp, confirm.right)
        assertDpNear("actions bottom", panel.bottom - 24.dp, confirm.bottom)
    }

    // COMP-130
    @Test
    fun theTitleIsTitleFgAndTheBodyIsBelowIt() {
        showPanel { Panel() }
        val style = composeRule.textStyleOf("Delete preset?")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.title.fontSize, style.fontSize)
        val panel = bounds(PANEL)
        val title = textBounds("Delete preset?")
        val body = textBounds("This can't be undone.")
        assertDpNear("body below the title", title.bottom + 16.dp, body.top)
        assertDpNear("body start", panel.left + 24.dp, body.left)
        assertDpNear("actions below the body", body.bottom + 24.dp, buttonBounds("Delete").top)
    }

    // COMP-130
    @Test
    fun thePanelIsAtLeastTheMinimumWidth() {
        showPanel { DialogPanel("Hi?", "OK", {}, {}, Modifier.testTag(PANEL), text = "Yes.") }
        val panel = bounds(PANEL)
        assertDpNear("width", 280.dp, panel.right - panel.left)
    }

    // COMP-130
    @Test
    fun thePanelIsAtMostTheMaximumWidth() {
        val long = "A sentence long enough to need more than one line at the dialog's widest, ".repeat(3)
        showPanel { Panel(text = long) }
        val panel = bounds(PANEL)
        assertDpNear("width", 560.dp, panel.right - panel.left)
    }

    // COMP-131
    @Test
    fun aSentenceBodyIsBodyDim() {
        showPanel { Panel() }
        val style = composeRule.textStyleOf("This can't be undone.")
        assertEquals(colors.dim, style.color)
        assertEquals(ColdfrontTypography.Default.body.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, style.fontWeight)
    }

    // COMP-131
    @Test
    fun contentReplacesTheSentence() {
        showPanel { Panel(text = null, content = { Box(Modifier.size(120.dp, 40.dp).testTag(CONTENT)) }) }
        val panel = bounds(PANEL)
        val title = textBounds("Delete preset?")
        val content = bounds(CONTENT)
        assertDpNear("content below the title", title.bottom + 16.dp, content.top)
        assertDpNear("content start", panel.left + 24.dp, content.left)
        assertDpNear("actions below the content", content.bottom + 24.dp, buttonBounds("Delete").top)
    }

    // COMP-131: content taller than the space the panel has is cut, and the actions stay inside it.
    @Test
    fun tallContentLeavesTheActionsInThePanel() {
        showPanel(container = Modifier.height(400.dp)) {
            Panel(text = null, content = { Box(Modifier.size(120.dp, 1000.dp).testTag(CONTENT)) })
        }
        val panel = bounds(PANEL)
        assertTrue("panel bottom ${panel.bottom}", panel.bottom <= 16.dp + 400.dp + 0.5.dp)
        val confirm = buttonBounds("Delete")
        assertDpNear("actions bottom", panel.bottom - 24.dp, confirm.bottom)
        assertDpNear("actions below the body", bounds(CONTENT).bottom + 24.dp, confirm.top)
    }

    // COMP-131
    @Test
    fun neitherTextNorContentFails() = composeRule.assertFailsToCompose("exactly one of text and content") {
        AlertDialog(title = "Delete?", confirmText = "Delete", onConfirm = {}, onDismissRequest = {})
    }

    // COMP-131
    @Test
    fun bothTextAndContentFail() = composeRule.assertFailsToCompose("exactly one of text and content") {
        AlertDialog(
            title = "Delete?",
            confirmText = "Delete",
            onConfirm = {},
            onDismissRequest = {},
            text = "Sure?",
            content = { AppText("Sure?") },
        )
    }

    // COMP-132: the touch targets are spacing.sm apart, the affirmative's at the end padding.
    @Test
    fun cancelIsBeforeTheAffirmativeAtTheEndEdge() {
        showDialog()
        val panel = bounds(PANEL)
        val cancel = buttonBounds("Cancel")
        val confirm = buttonBounds("Delete")
        assertDpNear("affirmative end", panel.right - 24.dp, confirm.right)
        assertDpNear("cancel before the affirmative", confirm.left - 8.dp, cancel.right)
        assertDpNear("same row", confirm.top, cancel.top)
    }

    // COMP-132
    @Test
    fun theOrderMirrorsRightToLeft() {
        showPanel(LayoutDirection.Rtl) { Panel() }
        val panel = bounds(PANEL)
        val cancel = buttonBounds("Cancel")
        val confirm = buttonBounds("Delete")
        assertDpNear("affirmative at the left", panel.left + 24.dp, confirm.left)
        assertDpNear("cancel to its right", confirm.right + 8.dp, cancel.left)
    }

    // COMP-132
    @Test
    fun theAffirmativeIsAPrimaryButton() {
        showPanel { Panel() }
        assertColorNear("fill", colors.accent, fillOf("Delete"))
        val style = composeRule.textStyleOf("Delete")
        assertEquals(colors.onAccent, style.color)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontWeight, style.fontWeight)
    }

    // COMP-132: TestColors' destructive contrasts more with bg than with fg (COMP-006).
    @Test
    fun aDestructiveAffirmativeIsADestructiveButton() {
        showPanel { Panel(isConfirmDestructive = true) }
        assertColorNear("fill", colors.destructive, fillOf("Delete"))
        assertEquals(colors.bg, composeRule.textStyleOf("Delete").color)
    }

    // COMP-132: no dashed outline either, so the top edge of the drawn button (4dp into its 48dp
    // target) is chip all along.
    @Test
    fun cancelIsDimBodyStrongOnThePanel() {
        showPanel { Panel() }
        val style = composeRule.textStyleOf("Cancel")
        assertEquals(colors.dim, style.color)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontWeight, style.fontWeight)
        assertColorNear("fill", colors.chip, fillOf("Cancel"))
        val image = button("Cancel").captureNode()
        assertColorNear("top edge", colors.chip, image.pixelAt((image.width / 2 / density).dp, 5.dp, density))
        val cancel = buttonBounds("Cancel")
        assertTrue("at least the button minimum wide", cancel.right - cancel.left >= 58.dp - 0.5.dp)
    }

    // COMP-132
    @Test
    fun withoutCancelTextTheAffirmativeIsAlone() {
        showPanel { Panel(cancelText = null) }
        composeRule.onAllNodes(hasClickAction()).assertCountEquals(1)
        button("Delete").assertIsEnabled()
    }

    // COMP-132, COMP-133
    @Test
    fun aDisabledAffirmativeIgnoresTapsAndIsDimmed() {
        var confirms = 0
        showDialog(onConfirm = { confirms++ }, confirmEnabled = false)
        button("Delete").assertIsNotEnabled().performClick()
        assertEquals(0, confirms)
        assertEquals(colors.bg.copy(alpha = 0.38f), composeRule.textStyleOf("Delete").color)
    }

    // COMP-133
    @Test
    fun theAffirmativeCallsOnConfirmOnce() {
        var confirms = 0
        var dismisses = 0
        showDialog(onConfirm = { confirms++ }, onDismissRequest = { dismisses++ })
        button("Delete").performClick()
        assertEquals(1, confirms)
        assertEquals(0, dismisses)
    }

    // COMP-133
    @Test
    fun cancelCallsOnCancelOnce() {
        var cancels = 0
        var dismisses = 0
        showDialog(onCancel = { cancels++ }, onDismissRequest = { dismisses++ })
        button("Cancel").performClick()
        assertEquals(1, cancels)
        assertEquals(0, dismisses)
    }

    // COMP-133
    @Test
    fun cancelWithoutOnCancelCallsOnDismissRequest() {
        var dismisses = 0
        showDialog(onDismissRequest = { dismisses++ })
        button("Cancel").performClick()
        assertEquals(1, dismisses)
    }

    // COMP-133
    @Test
    fun backCallsOnDismissRequest() {
        var dismisses = 0
        showDialog(onDismissRequest = { dismisses++ })
        composeRule.runOnUiThread {
            @Suppress("DEPRECATION")
            ShadowDialog.getLatestDialog().onBackPressed()
        }
        composeRule.waitForIdle()
        assertEquals(1, dismisses)
    }

    // COMP-133: the platform reports a touch outside a dialog's window as ACTION_OUTSIDE.
    @Test
    fun aTapOutsideCallsOnDismissRequest() {
        var dismisses = 0
        showDialog(onDismissRequest = { dismisses++ })
        composeRule.runOnUiThread {
            val outside = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_OUTSIDE, 0f, 0f, 0)
            ShadowDialog.getLatestDialog().onTouchEvent(outside)
            outside.recycle()
        }
        composeRule.waitForIdle()
        assertEquals(1, dismisses)
    }

    // COMP-133 and the invariant: every action reports, none hides; the caller's state does.
    @Test
    fun nothingClosesTheDialogButTheCaller() {
        var shown by mutableStateOf(true)
        var reports = 0
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                if (shown) {
                    AlertDialog(
                        title = "Delete preset?",
                        confirmText = "Delete",
                        onConfirm = { reports++ },
                        onDismissRequest = { reports++ },
                        text = "This can't be undone.",
                        cancelText = "Cancel",
                    )
                }
            }
        }
        button("Delete").performClick()
        button("Cancel").performClick()
        composeRule.runOnUiThread {
            @Suppress("DEPRECATION")
            ShadowDialog.getLatestDialog().onBackPressed()
        }
        composeRule.waitForIdle()
        assertEquals(3, reports)
        composeRule.onNode(isDialog()).assertExists()
        shown = false
        composeRule.waitForIdle()
        composeRule.onNode(isDialog()).assertDoesNotExist()
        composeRule.onAllNodesWithText("Delete preset?").assertCountEquals(0)
    }

    // COMP-130, COMP-134: the panel is in the dialog's own window, not the screen's.
    @Test
    fun theDialogIsShownInAWindowOfItsOwn() {
        showDialog()
        composeRule.onNode(isDialog()).assertExists()
        val screenRoot = composeRule.onNodeWithTag(SCREEN).fetchSemanticsNode().root
        val panelRoot = composeRule.onNodeWithTag(PANEL).fetchSemanticsNode().root
        assertNotSame(screenRoot, panelRoot)
        val panel = bounds(PANEL)
        assertTrue("the panel is at least the minimum width", panel.right - panel.left >= 280.dp - 0.5.dp)
    }

    // COMP-134
    @Test
    fun theTitleIsAHeadingAndEachActionAButton() {
        showDialog(confirmEnabled = false)
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading) and hasText("Delete preset?"))
            .assertExists()
        for (text in listOf("Cancel", "Delete")) {
            assertEquals(text, Role.Button, button(text).fetchSemanticsNode().config[SemanticsProperties.Role])
        }
        button("Cancel").assertIsEnabled()
        button("Delete").assertIsNotEnabled()
    }

    // COMP-134
    @Test
    fun aBlankTitleFails() = composeRule.assertFailsToCompose("title") {
        AlertDialog(title = " ", confirmText = "Delete", onConfirm = {}, onDismissRequest = {}, text = "Sure?")
    }

    // COMP-134
    @Test
    fun aBlankConfirmTextFails() = composeRule.assertFailsToCompose("affirmative") {
        AlertDialog(title = "Delete?", confirmText = "", onConfirm = {}, onDismissRequest = {}, text = "Sure?")
    }

    // COMP-134
    @Test
    fun aBlankCancelTextFails() = composeRule.assertFailsToCompose("cancel") {
        AlertDialog(
            title = "Delete?",
            confirmText = "Delete",
            onConfirm = {},
            onDismissRequest = {},
            text = "Sure?",
            cancelText = "",
        )
    }

    /** The input described [description] in the panel: a field, a stepper button or a toggle. */
    private fun input(description: String) = composeRule.onNode(hasContentDescription(description))

    // COMP-136: a field in the panel draws its box in bg; outside its rounded corner is the panel.
    @Test
    fun aNumberFieldInThePanelRestsOnBg() {
        showPanel { Panel(text = null, content = { NumberField("70", onValueChange = {}, contentDescription = "Weight", suffix = "kg") }) }
        val image = input("Weight").captureNode()
        assertColorNear("fill", colors.bg, image.pixelAt(2.dp, 24.dp, density))
        assertColorNear("outside the rounded corner, the panel", colors.chip, image.pixelAt(0.dp, 0.dp, density))
    }

    // COMP-136: a text field in the panel draws its box in bg, its placeholder still dim on it.
    @Test
    fun aTextFieldInThePanelRestsOnBg() {
        showPanel {
            Panel(
                text = null,
                content = { TextField("", onValueChange = {}, contentDescription = "Name", placeholder = "e.g. Workday") },
            )
        }
        val image = input("Name").captureNode()
        assertColorNear("fill", colors.bg, image.pixelAt(2.dp, 24.dp, density))
        assertColorNear("outside the rounded corner, the panel", colors.chip, image.pixelAt(0.dp, 0.dp, density))
        assertEquals(colors.dim, composeRule.textStyleOf("e.g. Workday").color)
    }

    // COMP-136: an unselected chip rests on bg; a selected one keeps accent.
    @Test
    fun anUnselectedChipInThePanelRestsOnBgAndASelectedOneOnAccent() {
        showPanel {
            Panel(
                text = null,
                content = { ChoiceChips(listOf("kg", "lb"), isSelected = { it == 0 }, onToggle = {}, modifier = Modifier.width(208.dp)) },
            )
        }
        assertColorNear("unselected", colors.bg, button("lb").captureNode().pixelAt(3.dp, 24.dp, density))
        assertColorNear("selected", colors.accent, button("kg").captureNode().pixelAt(3.dp, 24.dp, density))
    }

    // COMP-136: a stepper button's circle rests on bg, its glyph still fg.
    @Test
    fun aStepperButtonInThePanelRestsOnBg() {
        showPanel {
            Panel(text = null, content = { CountStepper(5, onCountChange = {}, decrementDescription = "Fewer", incrementDescription = "More") })
        }
        for (description in listOf("Fewer", "More")) {
            val image = input(description).captureNode()
            assertColorNear("$description fill", colors.bg, image.pixelAt(16.dp, 18.dp, density))
            assertColorNear("$description outside the circle, the panel", colors.chip, image.pixelAt(12.dp, 12.dp, density))
            assertTrue(
                "$description: no fg glyph near the circle's centre",
                image.anyPixelNear(colors.fg, 18..30, 18..30, density, tolerance = 60),
            )
        }
    }

    // COMP-136: an unchecked toggle's track rests on bg; a checked one keeps accent.
    @Test
    fun anUncheckedToggleInThePanelRestsOnBgAndACheckedOneOnAccent() {
        showPanel {
            Panel(
                text = null,
                content = {
                    Column {
                        Toggle(checked = false, onCheckedChange = {}, contentDescription = "Off")
                        Toggle(checked = true, onCheckedChange = {}, contentDescription = "On")
                    }
                },
            )
        }
        val off = input("Off").captureNode()
        assertColorNear("unchecked track", colors.bg, off.pixelAt(42.dp, 24.dp, density))
        assertColorNear("unchecked knob", colors.fg, off.pixelAt(14.dp, 24.dp, density))
        assertColorNear("checked track", colors.accent, input("On").captureNode().pixelAt(8.dp, 24.dp, density))
    }

    // COMP-136: an unchecked checkbox's box rests on bg inside its dim outline; a checked one keeps accent.
    @Test
    fun anUncheckedCheckboxInThePanelRestsOnBgAndACheckedOneOnAccent() {
        showPanel {
            Panel(
                text = null,
                content = {
                    Column {
                        Checkbox(checked = false, onCheckedChange = {}, contentDescription = "Off")
                        Checkbox(checked = true, onCheckedChange = {}, contentDescription = "On")
                    }
                },
            )
        }
        val off = input("Off").captureNode()
        assertColorNear("unchecked box", colors.bg, off.pixelAt(20.dp, 20.dp, density))
        assertColorNear("unchecked outline", colors.dim, off.pixelAt(16.dp, 24.dp, density))
        assertColorNear("outside the box, the panel", colors.chip, off.pixelAt(13.dp, 24.dp, density))
        assertColorNear("checked box", colors.accent, input("On").captureNode().pixelAt(17.dp, 31.dp, density))
    }

    // COMP-136: an unselected radio button's circle rests on bg; the selected one keeps accent.
    @Test
    fun anUnselectedRadioButtonInThePanelRestsOnBgAndTheSelectedOneOnAccent() {
        showPanel {
            Panel(text = null, content = { RadioGroup(listOf("Alex", "Sam"), selectedIndex = 1, onSelect = {}) })
        }
        val alex = button("Alex").captureNode()
        assertColorNear("unselected circle", colors.bg, alex.pixelAt(19.dp, 24.dp, density))
        assertColorNear("outline", colors.dim, alex.pixelAt(15.dp, 24.dp, density))
        assertColorNear("selected circle", colors.accent, button("Sam").captureNode().pixelAt(16.5.dp, 24.dp, density))
    }

    // COMP-136, COMP-023: a disabled input in the panel is bg at the disabled opacity over the panel.
    @Test
    fun aDisabledInputInThePanelIsBgAtTheDisabledOpacityOverChip() {
        showPanel {
            Panel(text = null, content = { NumberField("70", onValueChange = {}, contentDescription = "Weight", enabled = false) })
        }
        assertColorNear("fill", disabled(colors.bg, colors.chip), input("Weight").captureNode().pixelAt(2.dp, 24.dp, density))
    }

    private companion object {
        const val PANEL = "panel"
        const val CONTENT = "content"
        const val SCREEN = "screen"
    }
}
