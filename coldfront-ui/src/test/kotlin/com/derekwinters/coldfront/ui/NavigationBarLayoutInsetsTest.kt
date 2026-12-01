package com.derekwinters.coldfront.ui

import android.graphics.Insets
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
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
 * COMP-221 and COMP-222 (docs/spec/components.md): the bar's row inside the bottom and side
 * system-bar insets with its `chip` behind the navigation bar, and the bottom inset consumed for the
 * screens inside. The insets are dispatched to the composition's own view, as
 * `ScreenLayoutInsetsTest` does (COMP-120): 24dp left, 64dp top, 32dp right and 96dp bottom in a
 * 360dp-wide window. So the bar's row ends 96dp above the composition's bottom, and its five items
 * share the 304dp between the side bars, 54.4dp each with 8dp between them, within a dp (the
 * layout rounds each share to whole pixels).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class NavigationBarLayoutInsetsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private var hostView: View? = null
    private var observed: List<Int> = emptyList()

    private val labels = listOf("Dashboard", "Chores", "Users", "Activity", "Settings")

    @Composable
    private fun ObserveSystemBarInsets() {
        val density = LocalDensity.current
        val direction = LocalLayoutDirection.current
        val bars = WindowInsets.systemBars
        observed = listOf(bars.getLeft(density, direction), bars.getTop(density), bars.getRight(density, direction), bars.getBottom(density))
    }

    private fun showWithSystemBars(barVisible: Boolean = true, screen: @Composable () -> Unit) {
        composeRule.setContent {
            hostView = LocalView.current
            ColdfrontTheme(colors = colors) {
                NavigationBarLayout(
                    items = labels.map { NavigationBarItem(it, SquareIcon) },
                    selectedIndex = 0,
                    onSelect = {},
                    barVisible = barVisible,
                    content = screen,
                )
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

    @Composable
    private fun Probe(tag: String, modifier: Modifier = Modifier) {
        Box(modifier.size(24.dp).testTag(tag))
    }

    /** A screen layout with probes in its top start and bottom end corners. */
    @Composable
    private fun Screen() {
        FullBleedLayout(Modifier.testTag("screen")) {
            Probe("start", Modifier.align(Alignment.TopStart))
            Probe("end", Modifier.align(Alignment.BottomEnd))
        }
    }

    private fun assertWithinADp(message: String, expected: Dp, actual: Dp) =
        org.junit.Assert.assertTrue("$message: expected $expected, got $actual", kotlin.math.abs(expected.value - actual.value) <= 1f)

    private val isTab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    /** The fixture's own precondition, not COMP-221 itself. */
    @Test
    fun theDispatchedInsetsReachTheComposition() {
        showWithSystemBars { Box(Modifier.fillMaxSize()) }
        val expected = with(composeRule.density) { listOf(Left, Top, Right, Bottom).map { it.roundToPx() } }
        assertEquals("the dispatched insets did not reach the composition: the fixture is broken", expected, observed)
    }

    // COMP-221: the row is inside the bottom and side insets; chip runs behind the navigation bar.
    @Test
    fun theBarsItemsSitInsideTheInsetsWithChipBehindTheNavigationBar() {
        showWithSystemBars { Screen() }
        val width = (root.right - Left - Right - Gap * 4) / 5
        val all = labels.map { composeRule.onNode(hasText(it) and isTab).getUnclippedBoundsInRoot() }
        assertDpNear("the first item starts inside the left bar", Left, all.first().left)
        assertDpNear("the last item ends inside the right bar", root.right - Right, all.last().right)
        all.forEachIndexed { index, item ->
            val label = labels[index]
            assertWithinADp("$label width", width, item.right - item.left)
            if (index > 0) assertDpNear("the gap before $label", Gap, item.left - all[index - 1].right)
            assertDpNear("$label top", root.bottom - Bottom - 80.dp, item.top)
            assertDpNear("$label bottom", root.bottom - Bottom, item.bottom)
        }
        val image = composeRule.onRoot().captureNode()
        assertColorNear("behind the navigation bar", colors.chip, image.pixelAt(root.right / 2, root.bottom - Bottom / 2, density))
        assertColorNear("at the window's bottom edge", colors.chip, image.pixelAt(root.right / 2, root.bottom - 1.dp, density))
        assertColorNear("beside the row, over the left bar", colors.chip, image.pixelAt(Left / 2, root.bottom - Bottom - 40.dp, density))
        assertColorNear("beside the row, over the right bar", colors.chip, image.pixelAt(root.right - Right / 2, root.bottom - Bottom - 40.dp, density))
        assertColorNear("behind the status bar", colors.bg, image.pixelAt(root.right / 2, Top / 2, density))
    }

    // COMP-221: the screen layout insets its top and sides, and nothing at the bottom: it ends at the bar.
    @Test
    fun aScreenLayoutInsideEndsFlushWithTheBar() {
        showWithSystemBars { Screen() }
        val barTop = root.bottom - Bottom - 80.dp
        assertDpNear("the screen ends at the bar", barTop, boundsOf("screen").bottom)
        val start = boundsOf("start")
        assertDpNear("top, inset", Top, start.top)
        assertDpNear("left, inset", Left, start.left)
        val end = boundsOf("end")
        assertDpNear("bottom, flush with the bar", barTop, end.bottom)
        assertDpNear("right, inset", root.right - Right, end.right)
    }

    // COMP-222: with no bar nothing is consumed, so the screen layout insets its bottom itself.
    @Test
    fun withTheBarHiddenAScreenLayoutInsetsItsOwnBottom() {
        showWithSystemBars(barVisible = false) { Screen() }
        assertDpNear("the screen fills the window", root.bottom, boundsOf("screen").bottom)
        assertDpNear("bottom, inset", root.bottom - Bottom, boundsOf("end").bottom)
        val image = composeRule.onRoot().captureNode()
        assertColorNear("behind the navigation bar", colors.bg, image.pixelAt(root.right / 2, root.bottom - Bottom / 2, density))
    }

    private companion object {
        val Left: Dp = 24.dp
        val Top: Dp = 64.dp
        val Right: Dp = 32.dp
        val Bottom: Dp = 96.dp
        val Gap: Dp = 8.dp
    }
}
