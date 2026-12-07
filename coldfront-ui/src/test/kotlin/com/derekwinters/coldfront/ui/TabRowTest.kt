package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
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
 * `TabRow` (docs/spec/components.md, COMP-260 to COMP-264) in a 360dp-wide window with no system
 * bars, inside a theme of [TestColors], on a `recovery` box so the row's lack of a fill shows. The
 * row is the top 48dp; its divider is the bottom 1dp and the selected tab's indicator the bottom
 * 3dp, over it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class TabRowTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private val lobby = listOf("Active", "Finished", "Spectate")

    private fun show(tabs: List<String> = lobby, selectedIndex: Int = 0, onSelect: (Int) -> Unit = {}) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.recovery)) {
                    TabRow(tabs, selectedIndex, onSelect, Modifier.testTag(ROW))
                }
            }
        }
    }

    private val isTab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun tab(label: String) = composeRule.onNode(hasText(label) and isTab)

    private fun labelBounds(label: String) = composeRule.onNodeWithText(label, useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun pixel(x: Dp, y: Dp) = composeRule.onNodeWithTag(ROW).captureNode().pixelAt(x, y, density)

    // COMP-260: 48dp high, as wide as allowed, nothing painted but the divider and the indicator.
    @Test
    fun theRowIsATouchTargetHighWithNoFillAndADividerAlongItsBottom() {
        show()
        val row = composeRule.onNodeWithTag(ROW).getUnclippedBoundsInRoot()
        assertDpNear("row height", 48.dp, row.bottom - row.top)
        assertDpNear("row width", 360.dp, row.right - row.left)
        assertColorNear("no fill, at the top start", colors.recovery, pixel(2.dp, 2.dp))
        assertColorNear("no fill, above the divider", colors.recovery, pixel(300.dp, 45.dp))
        assertColorNear("the divider, at the start", colors.line, pixel(1.dp, 47.5.dp))
        assertColorNear("the divider, under an unselected tab", colors.line, pixel(300.dp, 47.5.dp))
        assertColorNear("the divider, at the end", colors.line, pixel(359.dp, 47.5.dp))
    }

    // COMP-260
    @Test
    fun theTabsShareTheRowEquallyWithNoGap() {
        show()
        val all = lobby.map { tab(it).getUnclippedBoundsInRoot() }
        all.forEachIndexed { index, bounds ->
            assertDpNear("${lobby[index]} left", 120.dp * index, bounds.left)
            assertDpNear("${lobby[index]} width", 120.dp, bounds.right - bounds.left)
            assertDpNear("${lobby[index]} top", 0.dp, bounds.top)
            assertDpNear("${lobby[index]} height", 48.dp, bounds.bottom - bounds.top)
        }
    }

    // COMP-260: fg on every tab, centred both ways in its share.
    @Test
    fun eachLabelIsFgCentredInItsShare() {
        show(selectedIndex = 1)
        lobby.forEach { label ->
            assertEquals("$label colour", colors.fg, composeRule.textStyleOf(label).color)
            val text = labelBounds(label)
            val share = tab(label).getUnclippedBoundsInRoot()
            assertDpNear("$label centred across", (share.left + share.right) / 2, (text.left + text.right) / 2)
            assertDpNear("$label centred down", 24.dp, (text.top + text.bottom) / 2)
        }
    }

    // COMP-260: one line with an ellipsis, inside the share less spacing.sm at each side.
    @Test
    fun aLongLabelStaysOnOneLine() {
        val long = "Finished games and their replays"
        show(tabs = listOf("Active", long, "Open", "Watch"), selectedIndex = 1)
        val layout = textLayoutOf(long)
        assertEquals("lines", 1, layout.lineCount)
        assertTrue("cut short with an ellipsis", layout.isLineEllipsized(0))
        val text = labelBounds(long)
        assertTrue("within the share's padding: ${text.left}", text.left >= 90.dp + 8.dp - 0.5.dp)
        assertTrue("within the share's padding: ${text.right}", text.right <= 180.dp - 8.dp + 0.5.dp)
    }

    // COMP-261
    @Test
    fun theSelectedLabelIsBodyStrongAndTheOthersBody() {
        show(selectedIndex = 1)
        val strong = composeRule.textStyleOf("Finished")
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontWeight, strong.fontWeight)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontSize, strong.fontSize)
        for (label in listOf("Active", "Spectate")) {
            val style = composeRule.textStyleOf(label)
            assertEquals("$label weight", ColdfrontTypography.Default.body.fontWeight, style.fontWeight)
            assertEquals("$label size", ColdfrontTypography.Default.body.fontSize, style.fontSize)
        }
    }

    // COMP-261: an accent bar 3dp high at the bottom, over the divider, as wide as the label.
    @Test
    fun theSelectedTabDrawsAnAccentIndicatorAsWideAsItsLabel() {
        show(selectedIndex = 1)
        val text = labelBounds("Finished")
        val centre = (text.left + text.right) / 2
        assertColorNear("the indicator's middle", colors.accent, pixel(centre, 46.5.dp))
        assertColorNear("the indicator over the divider", colors.accent, pixel(centre, 47.5.dp))
        assertColorNear("the indicator's top", colors.accent, pixel(centre, 45.2.dp))
        assertColorNear("above the indicator", colors.recovery, pixel(centre, 44.5.dp))
        assertColorNear("near the label's start", colors.accent, pixel(text.left + 2.dp, 46.5.dp))
        assertColorNear("near the label's end", colors.accent, pixel(text.right - 2.dp, 46.5.dp))
        assertColorNear("past the label's start", colors.recovery, pixel(text.left - 2.dp, 46.dp))
        assertColorNear("past the label's end", colors.recovery, pixel(text.right + 2.dp, 46.dp))
        assertColorNear("the divider past the indicator", colors.line, pixel(text.right + 2.dp, 47.5.dp))
    }

    // COMP-261: a label narrower than 24dp gets a 24dp indicator, centred under it.
    @Test
    fun aShortLabelsIndicatorIsTheMinimumWidth() {
        show(tabs = listOf("1", "2"), selectedIndex = 0)
        val text = labelBounds("1")
        val centre = (text.left + text.right) / 2
        assertTrue("the label is narrower than 24dp", text.right - text.left < 20.dp)
        assertColorNear("11dp before the centre", colors.accent, pixel(centre - 10.dp, 46.5.dp))
        assertColorNear("11dp after the centre", colors.accent, pixel(centre + 10.dp, 46.5.dp))
        assertColorNear("13dp before the centre", colors.recovery, pixel(centre - 13.dp, 46.dp))
        assertColorNear("13dp after the centre", colors.recovery, pixel(centre + 13.dp, 46.dp))
    }

    // COMP-261
    @Test
    fun anUnselectedTabDrawsNoIndicator() {
        show(selectedIndex = 0)
        for (label in listOf("Finished", "Spectate")) {
            val text = labelBounds(label)
            val centre = (text.left + text.right) / 2
            assertColorNear("$label, where an indicator would be", colors.recovery, pixel(centre, 46.dp))
            assertColorNear("$label, the divider", colors.line, pixel(centre, 47.5.dp))
        }
    }

    // COMP-262
    @Test
    fun fewerThanTwoTabsFail() = composeRule.assertFailsToCompose("two to four") {
        TabRow(listOf("Active"), 0, {})
    }

    // COMP-262
    @Test
    fun moreThanFourTabsFail() = composeRule.assertFailsToCompose("two to four") {
        TabRow(listOf("A", "B", "C", "D", "E"), 0, {})
    }

    // COMP-262
    @Test
    fun aBlankLabelFails() = composeRule.assertFailsToCompose("tab's label") {
        TabRow(listOf("Active", " "), 0, {})
    }

    // COMP-262
    @Test
    fun aSelectedIndexOutsideTheTabsFails() = composeRule.assertFailsToCompose("selectedIndex") {
        TabRow(listOf("Active", "Finished"), 2, {})
    }

    // COMP-263: anywhere in the share, not only on the label.
    @Test
    fun aTapReportsTheTabsIndexOnce() {
        val reported = mutableListOf<Int>()
        show(selectedIndex = 0, onSelect = { reported += it })
        tab("Spectate").performClick()
        assertEquals(listOf(2), reported)
    }

    // COMP-263
    @Test
    fun aTapOnTheSelectedTabIsReportedToo() {
        val reported = mutableListOf<Int>()
        show(selectedIndex = 1, onSelect = { reported += it })
        tab("Finished").performClick()
        assertEquals(listOf(1), reported)
    }

    // COMP-263: controlled; the tap changes nothing on screen until the caller passes it back.
    @Test
    fun theRowDrawsSelectedIndexAndNothingElse() {
        show(selectedIndex = 0)
        tab("Finished").performClick()
        tab("Active").assertIsSelected()
        tab("Finished").assertIsNotSelected()
        val text = labelBounds("Finished")
        assertColorNear("no indicator under the tapped tab", colors.recovery, pixel((text.left + text.right) / 2, 46.dp))
    }

    // COMP-263
    @Test
    fun showingTheRowReportsNothing() {
        val reported = mutableListOf<Int>()
        show(selectedIndex = 2, onSelect = { reported += it })
        composeRule.waitForIdle()
        assertEquals(emptyList<Int>(), reported)
    }

    // COMP-264
    @Test
    fun theRowIsASelectableGroupOfTabs() {
        show()
        val group = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
        val children = group.fetchSemanticsNode().children
        assertEquals(lobby.size, children.size)
        children.forEach { assertEquals(Role.Tab, it.config.getOrNull(SemanticsProperties.Role)) }
    }

    // COMP-264: one node per tab, its label as text, its state, a click, a full target.
    @Test
    fun eachTabIsOneTabNodeNamedByItsLabel() {
        show(selectedIndex = 1)
        lobby.forEachIndexed { index, label ->
            val node = tab(label).fetchSemanticsNode()
            assertEquals("$label text", label, node.config[SemanticsProperties.Text].joinToString())
            assertEquals("$label selected", index == 1, node.config[SemanticsProperties.Selected])
            assertTrue("$label click", node.config.contains(SemanticsActions.OnClick))
            tab(label).assertTouchTargetAtLeast(48.dp)
        }
    }

    private fun textLayoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }

    private companion object {
        const val ROW = "row"
    }
}
