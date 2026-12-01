package com.derekwinters.coldfront.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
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
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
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
 * `NavigationBarLayout` and `NavigationBarItem` (docs/spec/components.md, COMP-220 to COMP-226),
 * in a 360dp-wide window with no system bars, inside a theme of [TestColors]. The bar's row is the
 * composition's last 80dp; five items share it with 8dp between them, each 65.6dp wide within a dp
 * (the layout rounds each share to whole pixels). An item's indicator ends 4dp above its label,
 * which is centred in the item, so the indicator's and the icon's centre is the label's horizontal
 * centre, 20dp above the label's top.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class NavigationBarLayoutTest {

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
        content: @Composable () -> Unit = { Box(Modifier.fillMaxSize().testTag(CONTENT)) },
    ) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                NavigationBarLayout(items, selectedIndex, onSelect, barVisible = barVisible, content = content)
            }
        }
    }

    private val isTab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun item(label: String) = composeRule.onNode(hasText(label) and isTab)

    private fun labelBounds(label: String) = composeRule.onNodeWithText(label, useUnmergedTree = true).getUnclippedBoundsInRoot()

    /** The centre of the item's indicator and icon, in dp from the window's top left. */
    private fun iconCentre(index: Int): Pair<Dp, Dp> {
        val label = labelBounds(labels[index])
        return (label.left + label.right) / 2 to (label.top - 20.dp)
    }

    private fun window() = composeRule.onRoot().captureNode()

    /** The composition's height: the window less Robolectric's own decor. */
    private val bottom get() = composeRule.onRoot().getUnclippedBoundsInRoot().bottom

    private val barTop get() = bottom - 80.dp

    /** Within a dp: each item's share is rounded to whole pixels. */
    private fun assertNearDp(message: String, expected: Dp, actual: Dp) =
        assertTrue("$message: expected $expected, got $actual", kotlin.math.abs(expected.value - actual.value) <= 1f)

    private fun pixel(x: Dp, y: Dp) = window().pixelAt(x, y, density)

    // COMP-220: the content fills the space above the bar; the bar is the last 80dp, filled chip.
    @Test
    fun theBarIsAChipRowAtTheBottomAndTheContentFillsTheRest() {
        show()
        val content = composeRule.onNodeWithTag(CONTENT).getUnclippedBoundsInRoot()
        assertDpNear("content top", 0.dp, content.top)
        assertDpNear("content bottom", barTop, content.bottom)
        assertDpNear("content width", 360.dp, content.right)
        assertColorNear("the bar, above the items' drawing", colors.chip, pixel(180.dp, barTop + 2.dp))
        assertColorNear("the bar, at its bottom edge", colors.chip, pixel(180.dp, bottom - 2.dp))
        assertColorNear("the bar, at its start edge", colors.chip, pixel(1.dp, barTop + 40.dp))
    }

    // COMP-220
    @Test
    fun theItemsShareTheRowEquallyWithSmallGaps() {
        show()
        val all = labels.map { item(it).getUnclippedBoundsInRoot() }
        assertDpNear("the first item starts at the start", 0.dp, all.first().left)
        assertDpNear("the last item ends at the end", 360.dp, all.last().right)
        all.forEachIndexed { index, bounds ->
            val label = labels[index]
            assertNearDp("$label width", ITEM_WIDTH, bounds.right - bounds.left)
            assertDpNear("$label top", barTop, bounds.top)
            assertDpNear("$label bottom", bottom, bounds.bottom)
            if (index > 0) assertDpNear("the gap before $label", GAP, bounds.left - all[index - 1].right)
        }
    }

    // COMP-220
    @Test
    fun theLayoutFillsItsSpaceWithBg() {
        show()
        assertColorNear("above the bar", colors.bg, pixel(180.dp, 320.dp))
        assertColorNear("at the top", colors.bg, pixel(2.dp, 2.dp))
    }

    // COMP-222: no bar, no tab nodes; the content takes the whole window.
    @Test
    fun aHiddenBarDrawsNothingAndTheContentFillsTheSpace() {
        show(barVisible = false)
        val content = composeRule.onNodeWithTag(CONTENT).getUnclippedBoundsInRoot()
        assertDpNear("content bottom", bottom, content.bottom)
        assertEquals(0, composeRule.onAllNodes(isTab).fetchSemanticsNodes().size)
        assertColorNear("where the bar was", colors.bg, pixel(180.dp, bottom - 20.dp))
    }

    // COMP-222: the content's own remembered state survives the bar going and coming back.
    @Test
    fun theContentKeepsItsStateWhenTheBarIsHiddenAndShown() {
        var barVisible by mutableStateOf(true)
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                NavigationBarLayout(items(), 0, {}, barVisible = barVisible) {
                    var taps by remember { mutableIntStateOf(0) }
                    AppText("Taps $taps", Modifier.testTag(CONTENT).clickable { taps++ })
                }
            }
        }
        composeRule.onNodeWithTag(CONTENT).performClick()
        composeRule.onNodeWithText("Taps 1").assertExists()
        barVisible = false
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Taps 1").assertExists()
        barVisible = true
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Taps 1").assertExists()
    }

    // COMP-223
    @Test
    fun fewerThanThreeItemsFail() = composeRule.assertFailsToCompose("three to five") {
        NavigationBarLayout(items().take(2), 0, {}) {}
    }

    // COMP-223
    @Test
    fun moreThanFiveItemsFail() = composeRule.assertFailsToCompose("three to five") {
        NavigationBarLayout(items() + NavigationBarItem("More", SquareIcon), 0, {}) {}
    }

    // COMP-223
    @Test
    fun aSelectedIndexOutsideTheItemsFails() = composeRule.assertFailsToCompose("selectedIndex") {
        NavigationBarLayout(items(), 5, {}) {}
    }

    // COMP-223
    @Test
    fun aBlankLabelFails() {
        val thrown = runCatching { NavigationBarItem(" ", SquareIcon) }.exceptionOrNull()
        assertTrue("expected an IllegalArgumentException, got $thrown", thrown is IllegalArgumentException)
        assertTrue(thrown!!.message.orEmpty(), thrown.message.orEmpty().contains("label"))
    }

    // COMP-223: selectedIcon defaults to icon, so the selected item still shows its icon.
    @Test
    fun anItemWithoutASelectedIconShowsItsIconWhenSelected() {
        show(items = labels.map { NavigationBarItem(it, SquareIcon) }, selectedIndex = 1)
        val (x, y) = iconCentre(1)
        assertColorNear("the icon's centre", colors.onAccent, pixel(x, y))
    }

    // COMP-224: the indicator is accent around the icon; the selected icon is drawn, in onAccent.
    @Test
    fun theSelectedItemIsAnAccentIndicatorWithItsSelectedIconInOnAccent() {
        show(items = items(icon = CornerIcon, selectedIcon = SquareIcon), selectedIndex = 2)
        val (x, y) = iconCentre(2)
        assertColorNear("the selected icon's centre", colors.onAccent, pixel(x, y))
        // The indicator is 64 by 32: 20dp beside the icon and 2dp inside its top and bottom edges.
        assertColorNear("the indicator, start", colors.accent, pixel(x - 28.dp, y))
        assertColorNear("the indicator, end", colors.accent, pixel(x + 28.dp, y))
        assertColorNear("the indicator, top", colors.accent, pixel(x, y - 14.dp))
        assertColorNear("the indicator, bottom", colors.accent, pixel(x, y + 14.dp))
        assertColorNear("past the indicator's end", colors.chip, pixel(x + 33.dp, y))
        assertColorNear("above the indicator", colors.chip, pixel(x, y - 18.dp))
        assertColorNear("a rounded end's corner", colors.chip, pixel(x - 31.dp, y - 15.dp))
    }

    // COMP-224: no indicator, the plain icon in dim.
    @Test
    fun anUnselectedItemHasNoIndicatorAndADimIcon() {
        show(items = items(icon = SquareIcon, selectedIcon = CornerIcon), selectedIndex = 0)
        val (x, y) = iconCentre(3)
        assertColorNear("the icon's centre", colors.dim, pixel(x, y))
        assertColorNear("where an indicator would be", colors.chip, pixel(x - 28.dp, y))
    }

    // COMP-224: Meta, fg, centred in the share, 4dp under the indicator.
    @Test
    fun theLabelIsMetaFgUnderTheIndicator() {
        show(selectedIndex = 0)
        labels.forEach { label ->
            val style = composeRule.textStyleOf(label)
            assertEquals("$label colour", colors.fg, style.color)
            assertEquals("$label size", ColdfrontTypography.Default.meta.fontSize, style.fontSize)
            val bounds = labelBounds(label)
            val item = item(label).getUnclippedBoundsInRoot()
            assertDpNear("$label centred in its item", (item.left + item.right) / 2, (bounds.left + bounds.right) / 2)
        }
        // The column of indicator, gap and label is centred in the 80dp row.
        val label = labelBounds("Dashboard")
        val top = label.top - 36.dp
        assertNearDp("centred down the row", bottom - label.bottom, top - barTop)
    }

    // COMP-224: one line, cut with an ellipsis.
    @Test
    fun aLongLabelStaysOnOneLine() {
        val long = "Notifications and reminders"
        show(items = listOf(long, "Chores", "Users").map { NavigationBarItem(it, SquareIcon) })
        val layout = textLayoutOf(long)
        assertEquals("lines", 1, layout.lineCount)
        assertTrue("cut short with an ellipsis", layout.isLineEllipsized(0))
    }

    // COMP-225
    @Test
    fun aTapReportsTheItemsIndexOnce() {
        val reported = mutableListOf<Int>()
        show(selectedIndex = 0, onSelect = { reported += it })
        item("Activity").performClick()
        assertEquals(listOf(3), reported)
    }

    // COMP-225
    @Test
    fun aTapOnTheSelectedItemIsReportedToo() {
        val reported = mutableListOf<Int>()
        show(selectedIndex = 1, onSelect = { reported += it })
        item("Chores").performClick()
        assertEquals(listOf(1), reported)
    }

    // COMP-225: controlled; the tap changes nothing on screen until the caller passes it back.
    @Test
    fun theBarDrawsSelectedIndexAndNothingElse() {
        show(selectedIndex = 0)
        item("Users").performClick()
        item("Dashboard").assertIsSelected()
        item("Users").assertIsNotSelected()
    }

    // COMP-225
    @Test
    fun showingTheBarReportsNothing() {
        val reported = mutableListOf<Int>()
        show(selectedIndex = 2, onSelect = { reported += it })
        composeRule.waitForIdle()
        assertEquals(emptyList<Int>(), reported)
    }

    // COMP-225
    @Test
    fun aNullSelectedIndexSelectsNoItem() {
        show(selectedIndex = null)
        labels.forEach { item(it).assertIsNotSelected() }
        val (x, y) = iconCentre(0)
        assertColorNear("no indicator", colors.chip, pixel(x - 28.dp, y))
    }

    // COMP-226
    @Test
    fun theBarIsASelectableGroupOfTabs() {
        show()
        val group = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
        val children = group.fetchSemanticsNode().children
        assertEquals(labels.size, children.size)
        children.forEach { assertEquals(Role.Tab, it.config.getOrNull(SemanticsProperties.Role)) }
    }

    // COMP-226: one node per item, its label as text, its state, a click; the icon adds nothing.
    @Test
    fun eachItemIsOneTabNodeNamedByItsLabel() {
        show(selectedIndex = 1)
        labels.forEachIndexed { index, label ->
            val node = item(label).fetchSemanticsNode()
            assertEquals("$label text", label, node.config[SemanticsProperties.Text].joinToString())
            assertEquals("$label selected", index == 1, node.config[SemanticsProperties.Selected])
            assertTrue("$label click", node.config.contains(SemanticsActions.OnClick))
            assertEquals("$label description", null, node.config.getOrNull(SemanticsProperties.ContentDescription))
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
        val GAP = 8.dp
        val ITEM_WIDTH = (360.dp - GAP * 4) / 5
    }
}

/** A 24dp icon drawn only in its top start corner, so its centre shows what is behind it. */
internal val CornerIcon: ImageVector = ImageVector.Builder("Corner", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(0f, 0f); lineTo(4f, 0f); lineTo(4f, 4f); lineTo(0f, 4f); close()
    }
    .build()
