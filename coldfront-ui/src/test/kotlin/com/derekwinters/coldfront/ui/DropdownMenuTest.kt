package com.derekwinters.coldfront.ui

import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `DropdownMenu` (docs/spec/components.md, COMP-200 to COMP-204) inside a theme of [TestColors]
 * (COMP-024). The popup, its callbacks and its placement are tested on the menu itself; the drawing
 * on its panel drawn in place ([MenuPanel], what the popup holds), so a pixel can be read against a
 * known `bg` behind it, as the dialog's are.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h720dp")
class DropdownMenuTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    /** The panel drawn in place on `bg`, 16dp in from the window's corner. */
    private fun showPanel(panel: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.bg).padding(16.dp)) { panel() }
            }
        }
    }

    /** A 48dp trigger at 40dp across and 100dp down, with the menu anchored to it. */
    private fun showMenu(
        expanded: () -> Boolean = { true },
        onDismissRequest: () -> Unit = {},
        items: @Composable () -> Unit = { DropdownMenuItem("Log out", onClick = {}) },
    ) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.padding(start = 40.dp, top = 100.dp)) {
                    Box(Modifier.size(48.dp).testTag(ANCHOR))
                    DropdownMenu(expanded = expanded(), onDismissRequest = onDismissRequest, modifier = Modifier.testTag(PANEL)) {
                        items()
                    }
                }
            }
        }
    }

    private fun bounds(tag: String): DpRect = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    /** The popup's own window: the view Compose UI's `Popup` adds to the window manager. */
    private fun popupWindow(): View {
        val root = composeRule.onNode(isPopup()).fetchSemanticsNode().root as ViewRootForTest
        return root.view.rootView
    }

    // COMP-200: collapsed, the menu draws nothing and adds no node.
    @Test
    fun aCollapsedMenuShowsNothing() {
        showMenu(expanded = { false })
        composeRule.onNode(isPopup()).assertDoesNotExist()
        composeRule.onNodeWithText("Log out").assertDoesNotExist()
    }

    // COMP-200: expanded, it is a popup holding its items.
    @Test
    fun anExpandedMenuIsAPopupHoldingItsItems() {
        showMenu()
        composeRule.onNode(isPopup()).assertExists()
        composeRule.onNode(hasText("Log out") and hasClickAction()).assertIsDisplayed()
    }

    // COMP-200: radius.menu is 4dp, so the corner pixel is outside the curve; the 1dp edge is the
    // dim outline, and inside it, above the first item, the chip fill.
    @Test
    fun thePanelIsAChipFillWithMenuCornersAndADimOutline() {
        showPanel { MenuPanel(Modifier.testTag(PANEL)) { DropdownMenuItem("Log out", onClick = {}) } }
        val image = composeRule.onNodeWithTag(PANEL).captureNode()
        val middle = (image.height / 2 / density).dp
        assertColorNear("outside the corner", colors.bg, image.pixelAt(0.dp, 0.dp, density))
        assertColorNear("the outline at the start edge", colors.dim, image.pixelAt(0.dp, middle, density))
        assertColorNear("the outline at the top edge", colors.dim, image.pixelAt(40.dp, 0.dp, density))
        assertColorNear("the fill inside the outline", colors.chip, image.pixelAt(40.dp, 4.dp, density))
    }

    // COMP-200: spacing.sm above the first item and below the last.
    @Test
    fun thePanelIsPaddedSmallAboveTheFirstItemAndBelowTheLast() {
        showPanel {
            MenuPanel(Modifier.testTag(PANEL)) {
                DropdownMenuItem("Log out", onClick = {}, modifier = Modifier.testTag(FIRST))
                DropdownMenuItem("Settings", onClick = {}, modifier = Modifier.testTag(LAST))
            }
        }
        val panel = bounds(PANEL)
        assertDpNear("first item's top", panel.top + 8.dp, bounds(FIRST).top)
        assertDpNear("last item's bottom", panel.bottom - 8.dp, bounds(LAST).bottom)
    }

    // COMP-200: a short label leaves the panel at its minimum width.
    @Test
    fun aNarrowMenuIsTheMinimumWidth() {
        showPanel { MenuPanel(Modifier.testTag(PANEL)) { DropdownMenuItem("Due", onClick = {}) } }
        val panel = bounds(PANEL)
        assertDpNear("width", 112.dp, panel.right - panel.left)
    }

    // COMP-200: a label wider than the minimum widens the panel to it, and every item to the panel.
    @Test
    fun thePanelIsAsWideAsItsWidestItem() {
        showPanel {
            MenuPanel(Modifier.testTag(PANEL)) {
                DropdownMenuItem("Due", onClick = {}, modifier = Modifier.testTag(FIRST))
                DropdownMenuItem("Next 30 days", onClick = {}, modifier = Modifier.testTag(LAST))
            }
        }
        val panel = bounds(PANEL)
        val width = panel.right - panel.left
        assertTrue("$width is not wider than the minimum", width > 112.dp + 1.dp)
        assertTrue("$width is wider than the maximum", width < 280.dp)
        val label = composeRule.onNodeWithText("Next 30 days", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("the widest label ends at the padding", panel.right - 12.dp, label.right)
        assertDpNear("the short item is as wide", width, bounds(FIRST).right - bounds(FIRST).left)
    }

    // COMP-200: a very long label stops the panel at its maximum width and wraps.
    @Test
    fun aWideMenuIsTheMaximumWidth() {
        // Long enough for three or more lines of Body at 256dp: two (24dp each, less Compose's trim
        // above the first and below the last) would fit the 48dp row.
        val long = "Every assignee on the household's account, sorted by name, then by the date they joined the household"
        showPanel { MenuPanel(Modifier.testTag(PANEL)) { DropdownMenuItem(long, onClick = {}, modifier = Modifier.testTag(FIRST)) } }
        val panel = bounds(PANEL)
        assertDpNear("width", 280.dp, panel.right - panel.left)
        val label = composeRule.onNodeWithText(long, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("the label wraps: ${label.bottom - label.top}", label.bottom - label.top > 48.dp)
        val item = bounds(FIRST)
        assertTrue("the row grows with it: ${item.bottom - item.top}", item.bottom - item.top > 48.dp)
    }

    // COMP-201: the popup's window is placed below its anchor, at its start edge.
    @Test
    fun theMenuOpensBelowItsAnchor() {
        showMenu()
        val anchor = composeRule.onNodeWithTag(ANCHOR).fetchSemanticsNode().boundsInWindow
        val params = popupWindow().layoutParams as WindowManager.LayoutParams
        assertEquals("x", anchor.left.toInt(), params.x)
        assertEquals("y", anchor.bottom.toInt(), params.y)
    }

    // COMP-202: thirty items are taller than the 720dp window; the panel stops at the margin
    // above and below and scrolls to the last.
    @Test
    fun aTallMenuStopsAtTheWindowMarginAndScrolls() {
        showMenu(items = { (1..30).forEach { DropdownMenuItem("Item $it", onClick = {}) } })
        val panel = bounds(PANEL)
        val height = panel.bottom - panel.top
        assertTrue("$height is taller than the window less its margins", height <= 720.dp - 96.dp + 0.5.dp)
        composeRule.onNodeWithTag(PANEL).assert(SemanticsMatcher.keyIsDefined(SemanticsActions.ScrollBy))
        composeRule.onNodeWithText("Item 30").performScrollTo().assertIsDisplayed()
    }

    // COMP-203: an item's tap is the item's, and does not dismiss.
    @Test
    fun aTapOnAnItemCallsItsOnClickAndNothingElse() {
        var clicks = 0
        var dismisses = 0
        showMenu(onDismissRequest = { dismisses++ }, items = { DropdownMenuItem("Log out", onClick = { clicks++ }) })
        composeRule.onNode(hasText("Log out") and hasClickAction()).performClick()
        assertEquals(1, clicks)
        assertEquals(0, dismisses)
        composeRule.onNode(isPopup()).assertExists()
    }

    // COMP-203: the back gesture reaches the popup and reports once.
    @Test
    fun theBackGestureCallsOnDismissRequestOnce() {
        var dismisses = 0
        showMenu(onDismissRequest = { dismisses++ })
        val popup = popupWindow()
        composeRule.runOnUiThread {
            popup.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK))
            popup.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK))
        }
        composeRule.waitForIdle()
        assertEquals(1, dismisses)
    }

    // COMP-203: the platform reports a touch outside a popup's window as ACTION_OUTSIDE.
    @Test
    fun aTapOutsideCallsOnDismissRequestOnce() {
        var dismisses = 0
        showMenu(onDismissRequest = { dismisses++ })
        val popup = popupWindow()
        composeRule.runOnUiThread {
            val outside = MotionEvent.obtain(0L, 0L, MotionEvent.ACTION_OUTSIDE, 0f, 0f, 0)
            popup.onTouchEvent(outside)
            outside.recycle()
        }
        composeRule.waitForIdle()
        assertEquals(1, dismisses)
    }

    // COMP-203 and the invariant on overlays: dismissal reports, and only the caller hides it.
    @Test
    fun nothingClosesTheMenuButTheCaller() {
        var expanded by mutableStateOf(true)
        var reports = 0
        showMenu(expanded = { expanded }, onDismissRequest = { reports++ })
        val popup = popupWindow()
        composeRule.runOnUiThread {
            popup.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK))
            popup.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK))
        }
        composeRule.waitForIdle()
        assertEquals(1, reports)
        composeRule.onNode(isPopup()).assertExists()
        expanded = false
        composeRule.waitForIdle()
        composeRule.onNode(isPopup()).assertDoesNotExist()
    }

    // COMP-204: the popup's window takes focus.
    @Test
    fun theMenuIsAFocusablePopup() {
        showMenu()
        val params = popupWindow().layoutParams as WindowManager.LayoutParams
        assertEquals("FLAG_NOT_FOCUSABLE", 0, params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE)
    }

    private companion object {
        const val PANEL = "panel"
        const val ANCHOR = "anchor"
        const val FIRST = "first"
        const val LAST = "last"
    }
}
