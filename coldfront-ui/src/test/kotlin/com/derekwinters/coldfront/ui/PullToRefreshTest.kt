package com.derekwinters.coldfront.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.Dp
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
 * Pull to refresh on `ListLayout` (docs/spec/components.md §28, COMP-290 to COMP-295), with no
 * system-bar insets: `ScreenLayoutInsetsTest` dispatches those.
 *
 * A pull is driven as a finger: down in the list, a move of exactly the touch slop, then a move of
 * the travel under test, whose whole length the list hands on as one scroll (what passes the slop
 * is all that counts). Half of it is the pull (COMP-291), so the indicator's
 * place is known to the pixel. The header is 72dp, so the list's top is 72dp down the window
 * unless a banner or tabs are shown; the window is 360dp wide, so the disc is centred at 180dp.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class PullToRefreshTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private var reported = 0
    private var refreshing by mutableStateOf(false)

    /** A `ListLayout` titled Games with [rows] rows 48dp tall, [refresh] given unless [pullable] is false. */
    private fun show(
        rows: Int = 3,
        pullable: Boolean = true,
        banner: ScreenBanner? = null,
        tabs: ScreenTabs? = null,
        actionLabel: String = "Refresh games",
    ) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                ListLayout(
                    "Games",
                    banner = banner,
                    tabs = tabs,
                    refresh = if (pullable) ScreenRefresh(refreshing, onRefresh = { reported++ }, actionLabel = actionLabel) else null,
                ) {
                    items((0 until rows).toList()) { Row(it) }
                }
            }
        }
    }

    @Composable
    private fun Row(index: Int) {
        Box(Modifier.height(48.dp)) { AppText("Row $index") }
    }

    /** Down in the list at [startY] dp, past the touch slop, then [finger] further down; lifted if [lift]. */
    private fun drag(finger: Dp, lift: Boolean = true, startY: Dp = 300.dp, then: TouchInjectionScope.() -> Unit = {}) {
        composeRule.onRoot().performTouchInput {
            down(Offset(centerX, startY.toPx()))
            moveBy(Offset(0f, viewConfiguration.touchSlop))
            moveBy(Offset(0f, finger.toPx()))
            then()
            if (lift) up()
        }
        composeRule.waitForIdle()
    }

    private val isIndeterminate =
        SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo.Indeterminate)

    private fun hasProgress() = SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo)

    private fun window() = composeRule.onRoot().captureNode()

    private fun assertPixel(what: String, expected: Color, x: Dp, y: Dp) =
        assertColorNear(what, expected, window().pixelAt(x, y, density))

    /** The 1dp `dim` outline crosses the disc's middle column within a dp of [edge] dp down the window. */
    private fun assertOutlineAt(what: String, edge: Int) = assertTrue(
        "the dim outline at $what, ${edge}dp",
        window().anyPixelNear(colors.dim, 179..181, (edge - 2)..(edge + 1), density, tolerance = 16),
    )

    /** The ring's centre line is 18dp from the disc's centre: a 40dp ring inset 4dp, stroked 4dp. */
    private val ring = 18.dp

    // COMP-292: a pull to the threshold (half of 160dp is 80dp) reports once, as the finger lifts.
    @Test
    fun aPullToTheThresholdReportsOnceWhenTheFingerLifts() {
        show()
        drag(200.dp, lift = false)
        assertEquals("nothing while the finger is down", 0, reported)
        composeRule.onRoot().performTouchInput { up() }
        composeRule.waitForIdle()
        assertEquals(1, reported)
    }

    // COMP-292: 150dp of travel is a 75dp pull, short of the 80dp threshold.
    @Test
    fun aShorterPullReportsNothing() {
        show()
        drag(150.dp)
        assertEquals(0, reported)
    }

    // COMP-291: back up 100dp from the 80dp cap leaves 30dp, so lifting reports nothing.
    @Test
    fun draggingBackUpShortensThePull() {
        show()
        drag(200.dp) { moveBy(Offset(0f, -100.dp.toPx())) }
        assertEquals(0, reported)
    }

    // COMP-291: a list scrolled down scrolls back before anything pulls.
    @Test
    fun aListScrolledDownScrollsBeforeItPulls() {
        show(rows = 40)
        composeRule.onNode(hasScrollAction()).performScrollToIndex(39)
        val before = composeRule.onNodeWithText("Row 30").getUnclippedBoundsInRoot().top
        drag(200.dp, lift = false)
        val after = composeRule.onNodeWithText("Row 30").getUnclippedBoundsInRoot().top
        assertTrue("the list scrolled: Row 30 moved from $before to $after", after > before + 100.dp)
        composeRule.onRoot().performTouchInput { up() }
        composeRule.waitForIdle()
        assertEquals("nothing pulled", 0, reported)
    }

    // COMP-291: 96dp of the drag scrolls the list to its top, the rest pulls, and it reports.
    @Test
    fun aDragFromLowerDownScrollsToTheTopAndThenPulls() {
        show(rows = 40)
        composeRule.onNode(hasScrollAction()).performScrollToIndex(2)
        drag(400.dp, startY = 120.dp)
        composeRule.onNodeWithText("Row 0").assertIsDisplayed()
        assertEquals(1, reported)
    }

    // COMP-291: a fling that carries the list to its top stops there.
    @Test
    fun aFlingToTheTopDoesNotPull() {
        show(rows = 40)
        composeRule.onNode(hasScrollAction()).performScrollToIndex(39)
        composeRule.onRoot().performTouchInput { swipeDown(startY = 200.dp.toPx(), endY = 500.dp.toPx(), durationMillis = 60) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Row 0").assertIsDisplayed()
        assertEquals(0, reported)
    }

    // COMP-291, COMP-292: while refreshing nothing pulls and nothing is reported.
    @Test
    fun nothingPullsWhileRefreshing() {
        refreshing = true
        show()
        val resting = composeRule.onNode(isIndeterminate).getUnclippedBoundsInRoot()
        drag(200.dp, lift = false)
        assertEquals("the spinner stays where it rests", resting, composeRule.onNode(isIndeterminate).getUnclippedBoundsInRoot())
        composeRule.onRoot().performTouchInput { up() }
        composeRule.waitForIdle()
        assertEquals(0, reported)
    }

    // COMP-292: showing the layout and changing refreshing report nothing.
    @Test
    fun showingTheLayoutOrChangingRefreshingReportsNothing() {
        show()
        refreshing = true
        composeRule.waitForIdle()
        refreshing = false
        composeRule.waitForIdle()
        assertEquals(0, reported)
    }

    // COMP-291, COMP-293: the list stays put under a pull.
    @Test
    fun theListDoesNotMoveDuringAPull() {
        show()
        drag(200.dp, lift = false)
        assertDpNear("Row 0 is still under the header", 72.dp, composeRule.onNodeWithText("Row 0").getUnclippedBoundsInRoot().top)
    }

    // COMP-293: a 50dp pull puts the disc's bottom 50dp below the list's top, its centre at 26dp,
    // and draws 50 / 80 of the ring from 12 o'clock: past 6 o'clock, short of 9.
    @Test
    fun aPulledIndicatorComesDownWithTheFingerAndFillsWithThePull() {
        show()
        drag(100.dp, lift = false)
        val centreY = 72.dp + 26.dp
        assertPixel("the disc's fill at its centre", colors.chip, 180.dp, centreY)
        assertPixel("the arc at 12 o'clock", colors.accent, 180.dp, centreY - ring)
        assertPixel("the arc at 3 o'clock", colors.accent, 180.dp + ring, centreY)
        assertPixel("the arc at 6 o'clock", colors.accent, 180.dp, centreY + ring)
        assertPixel("the track at 9 o'clock", colors.bg, 180.dp - ring, centreY)
        assertOutlineAt("the disc's bottom edge", 72 + 50)
        assertPixel("the list below the disc", colors.bg, 180.dp, 72.dp + 53.dp)
    }

    // COMP-293: at the threshold the whole ring is drawn, and the disc goes no lower.
    @Test
    fun aFullPullDrawsTheWholeRing() {
        show()
        drag(300.dp, lift = false)
        val centreY = 72.dp + 56.dp
        assertPixel("the arc at 9 o'clock", colors.accent, 180.dp - ring, centreY)
        assertOutlineAt("the disc's bottom edge", 72 + 80)
        assertPixel("the list below the disc", colors.bg, 180.dp, 72.dp + 83.dp)
    }

    // COMP-293: a 30dp pull puts the disc's top 18dp above the list, where the tabs are: it is
    // clipped there, so the tab row shows above the list's top.
    @Test
    fun theIndicatorNeverDrawsOverTheTabs() {
        show(tabs = ScreenTabs(listOf("Active", "Finished"), 0, {}))
        val listTop = 72.dp + 48.dp
        drag(60.dp, lift = false)
        assertPixel("the disc inside the list", colors.chip, 180.dp, listTop + 6.dp)
        assertPixel("nothing over the tabs", colors.bg, 180.dp, listTop - 10.dp)
    }

    // COMP-294: a reported pull leaves nothing drawn until the caller refreshes; then the spinner shows.
    @Test
    fun afterAPullNothingIsDrawnUntilTheCallerRefreshes() {
        show()
        drag(200.dp)
        assertEquals(1, reported)
        assertPixel("no disc where a full pull put it", colors.bg, 180.dp, 72.dp + 56.dp)
        composeRule.onNode(isIndeterminate).assertDoesNotExist()
        refreshing = true
        composeRule.waitForIdle()
        composeRule.onNode(isIndeterminate).assertExists()
    }

    // COMP-293: refreshing, the disc rests 32 to 80dp below the list's top (under the banner and
    // tabs), the 40dp spinner inside it 4dp in, centred across.
    @Test
    fun whileRefreshingTheSpinnerRestsWhereAFullPullLeavesIt() {
        refreshing = true
        show(banner = ScreenBanner("Offline", BannerTone.Error), tabs = ScreenTabs(listOf("Active", "Finished"), 0, {}))
        val listTop = 72.dp + 8.dp + 48.dp + 8.dp + 48.dp
        val spinner = composeRule.onNode(isIndeterminate).getUnclippedBoundsInRoot()
        assertDpNear("top", listTop + 36.dp, spinner.top)
        assertDpNear("bottom", listTop + 76.dp, spinner.bottom)
        assertDpNear("left", 160.dp, spinner.left)
        assertDpNear("right", 200.dp, spinner.right)
        assertOutlineAt("the disc's top edge", 72 + 8 + 48 + 8 + 48 + 32)
        assertPixel("the spinner's track is bg on the disc", colors.bg, 180.dp - ring, listTop + 56.dp)
        assertPixel("its arc starts at 12 o'clock", colors.accent, 180.dp + 13.dp, listTop + 56.dp - 13.dp)
    }

    // COMP-294: when refreshing ends the spinner is gone at once.
    @Test
    fun whenRefreshingEndsTheSpinnerIsGone() {
        refreshing = true
        show()
        composeRule.onNode(isIndeterminate).assertExists()
        refreshing = false
        composeRule.waitForIdle()
        composeRule.onNode(isIndeterminate).assertDoesNotExist()
        assertPixel("no disc", colors.bg, 180.dp, 72.dp + 56.dp)
    }

    // COMP-290: without refresh nothing pulls, nothing is drawn and no action is offered.
    @Test
    fun withoutRefreshNothingPullsOrIsOffered() {
        show(pullable = false)
        drag(200.dp, lift = false)
        assertPixel("no disc", colors.bg, 180.dp, 72.dp + 56.dp)
        val title = composeRule.onNode(hasText("Games") and isHeading()).fetchSemanticsNode().config
        assertFalse(SemanticsActions.CustomActions in title)
    }

    // COMP-295: the title offers the refresh, labelled, and taking it reports once.
    @Test
    fun theTitleOffersTheRefreshToAScreenReader() {
        show()
        val title = composeRule.onNode(hasText("Games") and isHeading()).fetchSemanticsNode().config
        val action = title[SemanticsActions.CustomActions].single()
        assertEquals("Refresh games", action.label)
        composeRule.runOnUiThread { assertTrue(action.action()) }
        assertEquals(1, reported)
    }

    // COMP-295: while refreshing the title offers nothing.
    @Test
    fun whileRefreshingTheTitleOffersNoRefresh() {
        refreshing = true
        show()
        val title = composeRule.onNode(hasText("Games") and isHeading()).fetchSemanticsNode().config
        assertFalse(SemanticsActions.CustomActions in title)
    }

    // COMP-295: the spinner is one indeterminate node; a pull's indicator is no node at all.
    @Test
    fun onlyTheSpinnerIsANode() {
        show()
        drag(200.dp, lift = false)
        composeRule.onNode(hasProgress()).assertDoesNotExist()
        composeRule.onRoot().performTouchInput { up() }
        refreshing = true
        composeRule.waitForIdle()
        composeRule.onNode(hasProgress()).assert(isIndeterminate)
    }

    // COMP-290
    @Test
    fun aBlankActionLabelFails() {
        composeRule.assertFailsToCompose("actionLabel") {
            ListLayout("Games", refresh = ScreenRefresh(refreshing = false, onRefresh = {}, actionLabel = " ")) { item { AppText("Row") } }
        }
    }
}
