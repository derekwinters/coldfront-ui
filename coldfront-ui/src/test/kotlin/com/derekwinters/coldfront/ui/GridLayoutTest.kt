package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `GridLayout` (docs/spec/components.md §26, COMP-270 to COMP-274), with no system-bar insets:
 * `ScreenLayoutInsetsTest` dispatches those. The window is 800dp wide; a test that wants a phone
 * gives the layout 360dp. The header is 72dp, the grid is padded 16dp (`spacing.lg`) on every side
 * and its cells are 8dp (`spacing.sm`) apart, so a 360dp layout's grid is 328dp across.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h720dp")
class GridLayoutTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(width: Dp = 360.dp, content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) { Box(Modifier.width(width).fillMaxHeight()) { content() } }
        }
    }

    private val root get() = composeRule.onRoot().getUnclippedBoundsInRoot()

    private fun bounds(tag: String) = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    private val heading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)

    /** [count] cells, each as wide as the grid gives it and 40dp tall, tagged and labelled `cell <i>`. */
    private fun LazyGridScope.cells(count: Int) {
        items((0 until count).toList()) { i ->
            Box(Modifier.fillMaxWidth().height(40.dp).testTag("cell $i")) { AppText("Cell $i") }
        }
    }

    /** The cell tagged `cell <i>` is in [column] of [row], each [cellWidth] wide, from a grid starting at [left] and [top]. */
    private fun assertCellAt(i: Int, row: Int, column: Int, cellWidth: Dp, left: Dp = 16.dp, top: Dp = 72.dp + 16.dp) {
        val cell = bounds("cell $i")
        assertDpNear("cell $i's start", left + (cellWidth + 8.dp) * column, cell.left)
        assertDpNear("cell $i's width", cellWidth, cell.right - cell.left)
        assertDpNear("cell $i's top", top + (40.dp + 8.dp) * row, cell.top)
    }

    // COMP-270: given a 110 by 200dp box on recovery, the layout fills all of it with bg.
    @Test
    fun theGridLayoutFillsItsSpaceWithBg() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.recovery)) {
                    Box(Modifier.size(110.dp, 200.dp).testTag("grid")) { GridLayout("Grid", minCellWidth = 48.dp) { cells(1) } }
                }
            }
        }
        val image = composeRule.onNodeWithTag("grid").captureNode()
        for ((x, y) in listOf(1.dp to 1.dp, 109.dp to 1.dp, 1.dp to 199.dp, 109.dp to 199.dp)) {
            assertColorNear("grid at $x, $y", colors.bg, image.pixelAt(x, y, density))
        }
    }

    // COMP-270: the 72dp header, then the grid, which scrolls.
    @Test
    fun theGridLayoutPutsItsHeaderAboveAScrollingGrid() {
        show { GridLayout("Bingo", minCellWidth = 72.dp) { cells(160) } }
        assertEquals(
            listOf("Bingo"),
            composeRule.onNode(heading).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text },
        )
        assertDpNear("the first cell starts under the header and the padding", 72.dp + 16.dp, bounds("cell 0").top)
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Cell 159"))
        composeRule.onNodeWithText("Cell 159").assertExists()
    }

    // COMP-270: back, overline and actions reach the header.
    @Test
    fun theGridLayoutPassesBackOverlineAndActionsToItsHeader() {
        val taps = mutableListOf<String>()
        show {
            GridLayout(
                "Bingo",
                minCellWidth = 72.dp,
                back = ScreenHeaderBack("Back", onClick = { taps += "back" }),
                overline = "On the road: Lake Tahoe",
                actions = listOf(
                    ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = { taps += "settings" }),
                    ScreenHeaderAction.Icon(PlusIcon, "Add", onClick = { taps += "add" }),
                ),
            ) { cells(4) }
        }
        composeRule.onNodeWithText("On the road: Lake Tahoe").assertExists()
        composeRule.onNode(hasContentDescription("Back") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("Settings") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("Add") and hasClickAction()).performClick()
        assertEquals(listOf("back", "settings", "add"), taps)
    }

    // COMP-270, COMP-124: the banner under the header, the grid under the banner.
    @Test
    fun theGridLayoutDrawsItsBannerUnderTheHeaderAboveTheGrid() {
        show {
            GridLayout("Bingo", minCellWidth = 72.dp, banner = ScreenBanner("Offline", BannerTone.Error)) { cells(4) }
        }
        val text = composeRule.onNodeWithText("Offline", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("banner start + padding + icon + gap", 16.dp + 48.dp, text.left)
        assertDpNear("centred in the banner", 72.dp + 8.dp + 24.dp, (text.top + text.bottom) / 2)
        assertDpNear("the grid starts under the banner and the padding", 72.dp + 8.dp + 48.dp + 8.dp + 16.dp, bounds("cell 0").top)
    }

    // COMP-270: the banner is not part of the grid, so scrolling to the end leaves it where it was.
    @Test
    fun theGridScrollsUnderTheBannerWithoutMovingIt() {
        show {
            GridLayout("Bingo", minCellWidth = 72.dp, banner = ScreenBanner("Offline — showing the saved card", BannerTone.Error)) {
                cells(160)
            }
        }
        val before = composeRule.onNodeWithText("Offline", substring = true, useUnmergedTree = true).getUnclippedBoundsInRoot()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Cell 159"))
        composeRule.onNodeWithText("Cell 159").assertExists()
        val after = composeRule.onNodeWithText("Offline", substring = true, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("the banner did not move", before.top, after.top)
    }

    // COMP-271, COMP-272: Road Trip's bingo card on a 360dp phone: (328 + 8) / (72 + 8) is four
    // columns of (328 - 3 × 8) / 4 = 76dp, padded 16dp and 8dp apart across and down.
    @Test
    fun aPhoneFitsFourSeventyTwoDpColumns() {
        show { GridLayout("Bingo", minCellWidth = 72.dp) { cells(8) } }
        for (i in 0 until 8) assertCellAt(i, row = i / 4, column = i % 4, cellWidth = 76.dp)
        assertDpNear("the last column ends at the padding", 360.dp - 16.dp, bounds("cell 3").right)
    }

    // COMP-271: 200dp wide is two columns of 80dp; made 360dp wide, the same grid recounts to four.
    @Test
    fun theCountFollowsTheLayoutsOwnWidth() {
        var width by mutableStateOf(200.dp)
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.width(width).fillMaxHeight()) { GridLayout("Bingo", minCellWidth = 72.dp) { cells(4) } }
            }
        }
        for (i in 0 until 4) assertCellAt(i, row = i / 2, column = i % 2, cellWidth = 80.dp)
        width = 360.dp
        composeRule.waitForIdle()
        for (i in 0 until 4) assertCellAt(i, row = 0, column = i, cellWidth = 76.dp)
    }

    // COMP-271: 100dp wide leaves 68dp, less than one 72dp cell: one column, as wide as there is.
    @Test
    fun aGridNarrowerThanOneCellHasOneColumn() {
        show(width = 100.dp) { GridLayout("Bingo", minCellWidth = 72.dp) { cells(2) } }
        assertCellAt(0, row = 0, column = 0, cellWidth = 68.dp)
        assertCellAt(1, row = 1, column = 0, cellWidth = 68.dp)
    }

    // COMP-271: in a 600dp NavigationBarLayout, drawn as the rail, the grid is the 520dp beside the
    // 80dp rail: (488 + 8) / 80 is six columns, where the 600dp window would have held seven.
    @Test
    fun besideTheRailTheGridCountsTheWidthLeft() {
        show(width = 600.dp) {
            NavigationBarLayout(
                items = listOf("Journal", "Map", "Games", "Checklist", "Trip").map { NavigationBarItem(it, SquareIcon) },
                selectedIndex = 2,
                onSelect = {},
            ) {
                GridLayout("Bingo", minCellWidth = 72.dp) { cells(7) }
            }
        }
        val cellWidth = (488.dp - 8.dp * 5) / 6
        for (i in 0 until 6) assertCellAt(i, row = 0, column = i, cellWidth = cellWidth, left = 80.dp + 16.dp)
        assertCellAt(6, row = 1, column = 0, cellWidth = cellWidth, left = 80.dp + 16.dp)
    }

    // COMP-272: scrolled to its end, the last row ends 16dp above the layout's bottom.
    @Test
    fun theLastRowEndsAPaddingAboveTheBottom() {
        show { GridLayout("Bingo", minCellWidth = 72.dp) { cells(160) } }
        composeRule.onNode(hasScrollAction()).performScrollToIndex(159)
        assertDpNear("the last row's bottom", root.bottom - 16.dp, bounds("cell 159").bottom)
    }

    // COMP-273: a full-row item is the grid's whole width, and the cells start on the row after it.
    @Test
    fun aFullRowItemIsAsWideAsTheGrid() {
        show {
            GridLayout("Bingo", minCellWidth = 72.dp) {
                item(span = { GridItemSpan(maxLineSpan) }) { Box(Modifier.fillMaxWidth().height(24.dp).testTag("heading")) }
                cells(4)
            }
        }
        val fullRow = bounds("heading")
        assertDpNear("the row's start", 16.dp, fullRow.left)
        assertDpNear("the row's end", 344.dp, fullRow.right)
        for (i in 0 until 4) assertCellAt(i, row = 0, column = i, cellWidth = 76.dp, top = 72.dp + 16.dp + 24.dp + 8.dp)
    }

    // COMP-273: the layout draws nothing behind, around or between the cells, and adds no click.
    @Test
    fun theLayoutDrawsNothingAroundACell() {
        show { GridLayout("Bingo", minCellWidth = 72.dp) { items(4) { Box(Modifier.fillMaxWidth().height(40.dp).testTag("empty")) } } }
        val image = composeRule.onRoot().captureNode()
        val top = 72.dp + 16.dp
        for ((where, point) in listOf(
            "inside the first cell" to (16.dp + 38.dp to top + 20.dp),
            "at the first cell's corner" to (16.dp + 1.dp to top + 1.dp),
            "between two cells" to (16.dp + 76.dp + 4.dp to top + 20.dp),
            "under a cell" to (16.dp + 38.dp to top + 40.dp + 4.dp),
            "in the padding" to (8.dp to top + 20.dp),
        )) {
            assertColorNear(where, colors.bg, image.pixelAt(point.first, point.second, density))
        }
        assertEquals("the cells are not controls", 0, composeRule.onAllNodesWithTag("empty").fetchSemanticsNodes().count { hasClickAction().matches(it) })
    }

    // COMP-273: a cell the user picks is a selected card, which says so to a screen reader.
    @Test
    fun aCardCellIsSelectableToAScreenReader() {
        val taps = mutableListOf<String>()
        show {
            GridLayout("Bingo", minCellWidth = 72.dp) {
                items(listOf("CA", "NV")) { code ->
                    Card(onClick = { taps += code }, selected = code == "CA") { AppText(code) }
                }
            }
        }
        composeRule.onNode(hasText("CA") and hasClickAction()).assertIsSelected()
        composeRule.onNode(hasText("NV") and hasClickAction()).performClick()
        assertEquals(listOf("NV"), taps)
    }

    // COMP-274
    @Test
    fun aMinCellWidthNarrowerThanATouchTargetFails() {
        composeRule.assertFailsToCompose("minCellWidth") { GridLayout("Bingo", minCellWidth = 47.dp) { cells(1) } }
    }

    // COMP-274
    @Test
    fun aMinCellWidthOfATouchTargetIsAllowed() {
        show { GridLayout("Bingo", minCellWidth = 48.dp) { cells(1) } }
        composeRule.onNodeWithTag("cell 0").assertExists()
    }
}
