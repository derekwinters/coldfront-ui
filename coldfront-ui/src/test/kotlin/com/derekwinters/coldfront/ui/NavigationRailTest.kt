package com.derekwinters.coldfront.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
 * `NavigationBarLayout` as a rail (docs/spec/components.md, COMP-231 to COMP-234), in an 800dp-wide
 * window with no system bars, inside a theme of [TestColors]. The rail is the composition's first
 * 80dp; its five items are 80 by 64dp, stacked from 4dp below its top with 4dp between them. An
 * item's indicator ends 4dp above its label, as in the bar, so the indicator's and the icon's centre
 * is the label's horizontal centre, 20dp above the label's top.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h600dp")
class NavigationRailTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private val labels = listOf("Dashboard", "Chores", "Users", "Activity", "Settings")

    private fun items(icon: ImageVector = SquareIcon, selectedIcon: ImageVector = icon) =
        labels.map { NavigationBarItem(label = it, icon = icon, selectedIcon = selectedIcon) }

    private fun show(
        items: List<NavigationBarItem> = items(),
        selectedIndex: Int? = 0,
        onSelect: (Int) -> Unit = {},
        barVisible: Boolean = true,
        width: Dp? = null,
        direction: LayoutDirection = LayoutDirection.Ltr,
        content: @Composable () -> Unit = { Box(Modifier.fillMaxSize().testTag(CONTENT)) },
    ) {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                ColdfrontTheme(colors = colors) {
                    Box(if (width == null) Modifier.fillMaxSize() else Modifier.width(width).fillMaxHeight()) {
                        NavigationBarLayout(items, selectedIndex, onSelect, barVisible = barVisible, content = content)
                    }
                }
            }
        }
    }

    private val isTab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun item(label: String) = composeRule.onNode(hasText(label) and isTab)

    private fun itemBounds(label: String) = item(label).getUnclippedBoundsInRoot()

    private fun labelBounds(label: String) = composeRule.onNodeWithText(label, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun contentBounds() = composeRule.onNodeWithTag(CONTENT).getUnclippedBoundsInRoot()

    /** The centre of the item's indicator and icon, in dp from the window's top left. */
    private fun iconCentre(label: String): Pair<Dp, Dp> {
        val bounds = labelBounds(label)
        return (bounds.left + bounds.right) / 2 to (bounds.top - 20.dp)
    }

    private fun pixel(x: Dp, y: Dp) = composeRule.onRoot().captureNode().pixelAt(x, y, density)

    /** The composition's height: the window less Robolectric's own decor. */
    private val bottom get() = composeRule.onRoot().getUnclippedBoundsInRoot().bottom

    /** The top of item [index] in the rail: 4dp from the top, then 64dp items 4dp apart. */
    private fun itemTop(index: Int): Dp = GAP + (ITEM_HEIGHT + GAP) * index

    // COMP-231: 599dp is below the breakpoint, so the items are a bar along the bottom.
    @Test
    fun belowTheBreakpointTheLayoutIsABar() {
        show(width = 599.dp)
        labels.forEach { label ->
            val bounds = itemBounds(label)
            assertDpNear("$label bottom, at the layout's bottom", bottom, bounds.bottom)
            assertDpNear("$label top, 80dp above it", bottom - 80.dp, bounds.top)
        }
        assertDpNear("the content starts at the layout's start", 0.dp, contentBounds().left)
    }

    // COMP-231: from 600dp the items are a rail down the start edge.
    @Test
    fun atTheBreakpointTheLayoutIsARail() {
        show(width = 600.dp)
        labels.forEachIndexed { index, label ->
            val bounds = itemBounds(label)
            assertDpNear("$label start", 0.dp, bounds.left)
            assertDpNear("$label end", RAIL_WIDTH, bounds.right)
            assertDpNear("$label top", itemTop(index), bounds.top)
        }
        val content = contentBounds()
        assertDpNear("the content starts at the rail's end", RAIL_WIDTH, content.left)
        assertDpNear("the content ends at the layout's end", 600.dp, content.right)
    }

    // COMP-231: the width is the layout's own, not the 800dp window's.
    @Test
    fun theFormFollowsTheLayoutsOwnWidthNotTheWindows() {
        show(width = 400.dp)
        assertDpNear("an item sits at the bottom, in a bar", bottom, itemBounds("Dashboard").bottom)
        assertDpNear("the content fills the layout's width", 400.dp, contentBounds().right)
    }

    // COMP-231: the content's own remembered state survives the switch from rail to bar and back.
    @Test
    fun theContentKeepsItsStateWhenTheFormChanges() {
        var width by mutableStateOf(800.dp)
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.width(width).fillMaxHeight()) {
                    NavigationBarLayout(items(), 0, {}) {
                        var taps by remember { mutableIntStateOf(0) }
                        AppText("Taps $taps", Modifier.testTag(CONTENT).clickable { taps++ })
                    }
                }
            }
        }
        composeRule.onNodeWithTag(CONTENT).performClick()
        composeRule.onNodeWithText("Taps 1").assertExists()
        assertDpNear("a rail first", itemTop(0), itemBounds("Dashboard").top)
        width = 360.dp
        composeRule.waitForIdle()
        assertDpNear("a bar now", bottom, itemBounds("Dashboard").bottom)
        composeRule.onNodeWithText("Taps 1").assertExists()
        width = 800.dp
        composeRule.waitForIdle()
        assertDpNear("a rail again", itemTop(0), itemBounds("Dashboard").top)
        composeRule.onNodeWithText("Taps 1").assertExists()
    }

    // COMP-222, COMP-231: barVisible false hides the rail too, and the content takes the whole layout.
    @Test
    fun aHiddenRailDrawsNothingAndTheContentFillsTheSpace() {
        show(barVisible = false)
        val content = contentBounds()
        assertDpNear("content start", 0.dp, content.left)
        assertDpNear("content end", 800.dp, content.right)
        assertEquals(0, composeRule.onAllNodes(isTab).fetchSemanticsNodes().size)
        assertColorNear("where the rail was", colors.bg, pixel(40.dp, 300.dp))
    }

    // COMP-231 (COMP-225 in the rail): a tap reports its index once; the selection is the caller's.
    @Test
    fun theRailReportsTapsAndDrawsSelectedIndexAsTheBarDoes() {
        val reported = mutableListOf<Int>()
        show(selectedIndex = 0, onSelect = { reported += it })
        composeRule.waitForIdle()
        assertEquals("showing the rail reports nothing", emptyList<Int>(), reported)
        item("Activity").performClick()
        item("Dashboard").performClick()
        assertEquals(listOf(3, 0), reported)
        item("Dashboard").assertIsSelected()
        item("Activity").assertIsNotSelected()
    }

    // COMP-232: chip from the top of the layout to its bottom, the content bg beside it.
    @Test
    fun theRailIsAChipColumnAtTheStartAndTheContentFillsTheRest() {
        show()
        val content = contentBounds()
        assertDpNear("content top", 0.dp, content.top)
        assertDpNear("content bottom", bottom, content.bottom)
        assertDpNear("content start", RAIL_WIDTH, content.left)
        assertDpNear("content end", 800.dp, content.right)
        assertColorNear("the rail, above its first item's drawing", colors.chip, pixel(40.dp, 1.dp))
        assertColorNear("the rail, under its items", colors.chip, pixel(40.dp, bottom - 2.dp))
        assertColorNear("the rail, at its start edge", colors.chip, pixel(1.dp, bottom / 2))
        assertColorNear("the rail, at its end edge", colors.chip, pixel(RAIL_WIDTH - 1.dp, bottom - 2.dp))
        assertColorNear("beside the rail", colors.bg, pixel(RAIL_WIDTH + 2.dp, bottom - 2.dp))
        assertColorNear("the content", colors.bg, pixel(400.dp, 300.dp))
    }

    // COMP-232: 80 by 64dp items at the top, 4dp apart, each label centred under its indicator.
    @Test
    fun theItemsStackAtTheTopOfTheRail() {
        show()
        labels.forEachIndexed { index, label ->
            val bounds = itemBounds(label)
            assertDpNear("$label start", 0.dp, bounds.left)
            assertDpNear("$label width", RAIL_WIDTH, bounds.right - bounds.left)
            assertDpNear("$label top", itemTop(index), bounds.top)
            assertDpNear("$label height", ITEM_HEIGHT, bounds.bottom - bounds.top)
            val text = labelBounds(label)
            assertDpNear("$label centred across the rail", RAIL_WIDTH / 2, (text.left + text.right) / 2)
            // The column of indicator, gap and label is centred down the item.
            val top = text.top - 36.dp
            assertTrue(
                "$label centred down its item: ${top - bounds.top} above, ${bounds.bottom - text.bottom} below",
                kotlin.math.abs(((top - bounds.top) - (bounds.bottom - text.bottom)).value) <= 1f,
            )
        }
    }

    // COMP-232: at the start edge, which is the right in a right-to-left layout.
    @Test
    fun inARightToLeftLayoutTheRailIsAtTheRight() {
        show(direction = LayoutDirection.Rtl)
        labels.forEachIndexed { index, label ->
            val bounds = itemBounds(label)
            assertDpNear("$label start, at the right", 800.dp, bounds.right)
            assertDpNear("$label end", 800.dp - RAIL_WIDTH, bounds.left)
            assertDpNear("$label top", itemTop(index), bounds.top)
        }
        val content = contentBounds()
        assertDpNear("content at the left", 0.dp, content.left)
        assertDpNear("content ends at the rail", 800.dp - RAIL_WIDTH, content.right)
        assertColorNear("the rail", colors.chip, pixel(800.dp - 2.dp, bottom - 2.dp))
    }

    // COMP-232 (COMP-224 in the rail): the bar's indicator and icons, unchanged.
    @Test
    fun theSelectedItemIsDrawnAsInTheBar() {
        show(items = items(icon = CornerIcon, selectedIcon = SquareIcon), selectedIndex = 2)
        val (x, y) = iconCentre("Users")
        assertColorNear("the selected icon's centre", colors.onAccent, pixel(x, y))
        assertColorNear("the indicator, start", colors.accent, pixel(x - 28.dp, y))
        assertColorNear("the indicator, end", colors.accent, pixel(x + 28.dp, y))
        assertColorNear("the indicator, top", colors.accent, pixel(x, y - 14.dp))
        assertColorNear("past the indicator's end", colors.chip, pixel(x + 34.dp, y))
        assertColorNear("a rounded end's corner", colors.chip, pixel(x - 31.dp, y - 15.dp))
    }

    // COMP-232 (COMP-224 in the rail): no indicator, the plain icon in dim.
    @Test
    fun anUnselectedItemHasNoIndicatorAndADimIcon() {
        show(items = items(icon = SquareIcon, selectedIcon = CornerIcon), selectedIndex = 0)
        val (x, y) = iconCentre("Activity")
        assertColorNear("the icon's centre", colors.dim, pixel(x, y))
        assertColorNear("where an indicator would be", colors.chip, pixel(x - 28.dp, y))
    }

    // COMP-232: one line, cut with an ellipsis at the rail's width.
    @Test
    fun aLongLabelIsCutShortAtTheRailsWidth() {
        val long = "Schedules and reminders"
        show(items = listOf(long, "Goals", "Settings").map { NavigationBarItem(it, SquareIcon) })
        val layout = textLayoutOf(long)
        assertEquals("lines", 1, layout.lineCount)
        assertTrue("cut short with an ellipsis", layout.isLineEllipsized(0))
        assertTrue("within the rail", labelBounds(long).right <= RAIL_WIDTH + 0.5.dp)
    }

    // COMP-232: in a window too short for five items, the rail scrolls to the last one.
    @Test
    @Config(qualifiers = "w800dp-h240dp")
    fun aShortRailScrollsToItsLastItem() {
        val reported = mutableListOf<Int>()
        show(onSelect = { reported += it })
        assertTrue("the last item starts below the window", itemBounds("Settings").bottom > bottom)
        item("Settings").performScrollTo()
        assertTrue("scrolled into the window", itemBounds("Settings").bottom <= bottom + 0.5.dp)
        item("Settings").performClick()
        assertEquals(listOf(4), reported)
    }

    // COMP-234
    @Test
    fun theRailIsASelectableGroupOfTabsEachATouchTarget() {
        show(selectedIndex = 1)
        val group = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
        val children = group.fetchSemanticsNode().children
        assertEquals(labels.size, children.size)
        children.forEach { assertEquals(Role.Tab, it.config.getOrNull(SemanticsProperties.Role)) }
        labels.forEachIndexed { index, label ->
            val node = item(label).fetchSemanticsNode()
            assertEquals("$label text", label, node.config[SemanticsProperties.Text].joinToString())
            assertEquals("$label selected", index == 1, node.config[SemanticsProperties.Selected])
            assertTrue("$label click", node.config.contains(SemanticsActions.OnClick))
            item(label).assertTouchTargetAtLeast(48.dp)
        }
    }

    private fun textLayoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }

    private companion object {
        const val CONTENT = "content"
        val RAIL_WIDTH = 80.dp
        val ITEM_HEIGHT = 64.dp
        val GAP = 4.dp
    }
}
