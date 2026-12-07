package com.derekwinters.coldfront.ui

import android.graphics.Insets
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.view.WindowInsets.Builder as PlatformWindowInsetsBuilder
import android.view.WindowInsets.Type as PlatformWindowInsetsType

/**
 * COMP-120 (docs/spec/components.md): each layout lays its content out inside the window's
 * system-bar insets, consumes them, and fills `bg` behind the bars.
 *
 * Robolectric's window reports no system-bar insets, so this test supplies its own, the way
 * Interval Trainer's `ScreenLayoutInsetsTest` does: it dispatches a platform `WindowInsets` with
 * known bars on all four sides to the composition's own view ([LocalView]), which is what Compose's
 * insets listener watches. [ObserveSystemBarInsets] reads the insets back, and
 * [theDispatchedInsetsReachTheComposition] checks that read-back on its own, so a broken fixture
 * fails there rather than as a layout failure. It sees the insets it dispatches, at one density and
 * one window size; a device's real bars are not under test.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class ScreenLayoutInsetsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private var hostView: View? = null
    private var observed: List<Int> = emptyList()

    /** Reads `WindowInsets.systemBars`, which attaches Compose's listener, and records the values. */
    @Composable
    private fun ObserveSystemBarInsets() {
        val density = LocalDensity.current
        val direction = LocalLayoutDirection.current
        val bars = WindowInsets.systemBars
        observed = listOf(bars.getLeft(density, direction), bars.getTop(density), bars.getRight(density, direction), bars.getBottom(density))
    }

    /** Shows [content] with [Left], [Top], [Right] and [Bottom] dispatched as the system bars. */
    private fun showWithSystemBars(content: @Composable () -> Unit) {
        composeRule.setContent {
            hostView = LocalView.current
            ColdfrontTheme(colors = colors) {
                content()
                ObserveSystemBarInsets()
            }
        }
        composeRule.waitForIdle()
        val px = with(composeRule.density) { listOf(Left, Top, Right, Bottom).map { it.roundToPx() } }
        val view = requireNotNull(hostView) { "no composition view to dispatch the insets to" }
        composeRule.runOnUiThread {
            view.dispatchApplyWindowInsets(
                PlatformWindowInsetsBuilder()
                    .setInsets(PlatformWindowInsetsType.systemBars(), Insets.of(px[0], px[1], px[2], px[3]))
                    .setVisible(PlatformWindowInsetsType.systemBars(), true)
                    .build(),
            )
        }
        composeRule.waitForIdle()
    }

    private val root get() = composeRule.onRoot().getUnclippedBoundsInRoot()

    private fun boundsOf(tag: String) = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    /** A 24dp box: a probe of where a slot puts its content. */
    @Composable
    private fun Probe(tag: String, modifier: Modifier = Modifier) {
        Box(modifier.size(24.dp).testTag(tag))
    }

    /** The bars' four bands, halfway into each, are `bg`: the background is not inset. */
    private fun assertBgBehindTheBars(layout: String) {
        val image = composeRule.onRoot().captureNode()
        val width = root.right
        val height = root.bottom
        for ((where, point) in listOf(
            "status bar" to (width / 2 to Top / 2),
            "navigation bar" to (width / 2 to height - Bottom / 2),
            "left bar" to (Left / 2 to height / 2),
            "right bar" to (width - Right / 2 to height / 2),
        )) {
            assertColorNear("$layout, behind the $where", colors.bg, image.pixelAt(point.first, point.second, density))
        }
    }

    /** The fixture's own precondition, not COMP-120 itself. */
    @Test
    fun theDispatchedInsetsReachTheComposition() {
        showWithSystemBars { FullBleedLayout { } }
        val expected = with(composeRule.density) { listOf(Left, Top, Right, Bottom).map { it.roundToPx() } }
        assertEquals("the dispatched insets did not reach the composition: the fixture is broken", expected, observed)
    }

    // COMP-120, COMP-122: corners exactly at the insets; a nested systemBarsPadding adds nothing.
    @Test
    fun theFullBleedLayoutKeepsItsContentInsideTheInsets() {
        showWithSystemBars {
            FullBleedLayout {
                Probe("start", Modifier.align(Alignment.TopStart))
                Probe("end", Modifier.align(Alignment.BottomEnd))
                Box(Modifier.systemBarsPadding().align(Alignment.Center)) { Probe("nested") }
            }
        }
        val start = boundsOf("start")
        assertDpNear("left", Left, start.left)
        assertDpNear("top", Top, start.top)
        val end = boundsOf("end")
        assertDpNear("right", root.right - Right, end.right)
        assertDpNear("bottom", root.bottom - Bottom, end.bottom)
        val nested = boundsOf("nested")
        assertDpNear("consumed across", (Left + root.right - Right) / 2, (nested.left + nested.right) / 2)
        assertDpNear("consumed down", (Top + root.bottom - Bottom) / 2, (nested.top + nested.bottom) / 2)
        assertBgBehindTheBars("full-bleed")
    }

    // COMP-120, COMP-121: the header under the status bar, the list under the header, the FAB clear
    // of the navigation and right bars.
    @Test
    fun theListLayoutKeepsItsContentInsideTheInsets() {
        showWithSystemBars {
            ListLayout(
                "Presets",
                bottomSlot = { FabIconButton(PlusIcon, "New preset", onClick = {}) },
            ) {
                item { Box(Modifier.systemBarsPadding()) { Probe("first row") } }
            }
        }
        val title = composeRule.onNodeWithText("Presets").getUnclippedBoundsInRoot()
        assertDpNear("title's start", Left + 16.dp, title.left)
        assertEquals("title below the status bar", true, title.top >= Top + 12.dp)
        val first = boundsOf("first row")
        assertDpNear("first row under the header, insets consumed", Top + 72.dp, first.top)
        assertDpNear("first row's start, insets consumed", Left, first.left)
        val fab = composeRule.onNode(hasContentDescription("New preset") and hasClickAction()).getUnclippedBoundsInRoot()
        assertDpNear("FAB's end", root.right - Right - 16.dp, fab.right)
        assertDpNear("FAB's bottom", root.bottom - Bottom - 16.dp, fab.bottom)
        assertBgBehindTheBars("list")
    }

    // COMP-120, COMP-293: the refresh indicator rests under the header inside the insets, centred
    // between the side bars, and pads for no bar of its own.
    @Test
    fun theListLayoutsRefreshIndicatorIsInsideTheInsets() {
        showWithSystemBars {
            ListLayout("Games", refresh = ScreenRefresh(refreshing = true, onRefresh = {}, actionLabel = "Refresh games")) {
                item { Probe("first row") }
            }
        }
        val spinner = composeRule.onNode(
            SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo.Indeterminate),
        ).getUnclippedBoundsInRoot()
        assertDpNear("under the header, 36dp into the list", Top + 72.dp + 36.dp, spinner.top)
        assertDpNear("centred between the side bars", (Left + root.right - Right) / 2, (spinner.left + spinner.right) / 2)
    }

    // COMP-120, COMP-123
    @Test
    fun theFormLayoutKeepsItsContentInsideTheInsets() {
        showWithSystemBars {
            FormLayout(primaryActionText = "Get started", onPrimaryAction = {}, headerTitle = "Welcome") {
                Box(Modifier.systemBarsPadding()) { Probe("content") }
            }
        }
        val title = composeRule.onNodeWithText("Welcome").getUnclippedBoundsInRoot()
        assertDpNear("title's start", Left + 16.dp, title.left)
        assertEquals("title below the status bar", true, title.top >= Top + 12.dp)
        val action = composeRule.onNode(hasText("Get started") and hasClickAction()).getUnclippedBoundsInRoot()
        assertDpNear("action's bottom", root.bottom - Bottom - 16.dp, action.bottom)
        val middle = (Left + root.right - Right) / 2
        assertDpNear("action centred in the inset area", middle, (action.left + action.right) / 2)
        val content = boundsOf("content")
        assertDpNear("content centred across, insets consumed", middle, (content.left + content.right) / 2)
        assertDpNear("content centred down, insets consumed", (Top + 72.dp + action.top - 16.dp) / 2, (content.top + content.bottom) / 2)
        assertBgBehindTheBars("form")
    }

    // COMP-120, COMP-270: the header under the status bar, the grid's padding inside the insets,
    // and a cell's own system-bar padding consumed.
    @Test
    fun theGridLayoutKeepsItsContentInsideTheInsets() {
        showWithSystemBars {
            GridLayout("Bingo", minCellWidth = 72.dp) {
                item(span = { GridItemSpan(maxLineSpan) }) { Box(Modifier.systemBarsPadding()) { Probe("first row") } }
                item { Box(Modifier.fillMaxWidth().height(24.dp).testTag("cell")) }
            }
        }
        val title = composeRule.onNodeWithText("Bingo").getUnclippedBoundsInRoot()
        assertDpNear("title's start", Left + 16.dp, title.left)
        assertEquals("title below the status bar", true, title.top >= Top + 12.dp)
        val first = boundsOf("first row")
        assertDpNear("first row under the header and padding, insets consumed", Top + 72.dp + 16.dp, first.top)
        assertDpNear("first row's start, insets consumed", Left + 16.dp, first.left)
        val cell = boundsOf("cell")
        assertDpNear("cell's start", Left + 16.dp, cell.left)
        assertBgBehindTheBars("grid")
    }

    private companion object {
        /**
         * Larger than any padding the layouts already apply (the header's 12dp and 16dp, the
         * bottom slot's 16dp), so passing means the insets are applied, not cleared by chance.
         */
        val Left: Dp = 24.dp
        val Top: Dp = 64.dp
        val Right: Dp = 32.dp
        val Bottom: Dp = 96.dp
    }
}
