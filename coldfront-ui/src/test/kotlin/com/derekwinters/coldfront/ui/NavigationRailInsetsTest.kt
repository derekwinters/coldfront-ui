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
 * COMP-233 (docs/spec/components.md): the rail's items inside the top, bottom and start system-bar
 * insets with its `chip` behind those bars at its edge, and the start inset consumed for the
 * screens beside it. The insets are dispatched to the composition's own view, as
 * `NavigationBarLayoutInsetsTest` does (COMP-221): 24dp left, 32dp top, 40dp right and 48dp bottom
 * in an 800dp-wide window. So the rail is 24 + 80dp wide, its first item 32 + 4dp from the top,
 * and the screen beside it starts at the rail's end with no start inset of its own.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h600dp")
class NavigationRailInsetsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private var hostView: View? = null
    private var observed: List<Int> = emptyList()

    private val labels = listOf("Journal", "Map", "Games", "Checklist", "Trip")

    @Composable
    private fun ObserveSystemBarInsets() {
        val density = LocalDensity.current
        val direction = LocalLayoutDirection.current
        val bars = WindowInsets.systemBars
        observed = listOf(bars.getLeft(density, direction), bars.getTop(density), bars.getRight(density, direction), bars.getBottom(density))
    }

    private fun showWithSystemBars(screen: @Composable () -> Unit) {
        composeRule.setContent {
            hostView = LocalView.current
            ColdfrontTheme(colors = colors) {
                NavigationBarLayout(
                    items = labels.map { NavigationBarItem(it, SquareIcon) },
                    selectedIndex = 0,
                    onSelect = {},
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

    private val isTab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    /** The fixture's own precondition, not COMP-233 itself. */
    @Test
    fun theDispatchedInsetsReachTheComposition() {
        showWithSystemBars { Box(Modifier.fillMaxSize()) }
        val expected = with(composeRule.density) { listOf(Left, Top, Right, Bottom).map { it.roundToPx() } }
        assertEquals("the dispatched insets did not reach the composition: the fixture is broken", expected, observed)
    }

    // COMP-233: the items are inside the top and start insets; chip runs behind the bars at the rail's edge.
    @Test
    fun theRailsItemsSitInsideTheInsetsWithChipBehindTheBarsAtItsEdge() {
        showWithSystemBars { Screen() }
        labels.forEachIndexed { index, label ->
            val item = composeRule.onNode(hasText(label) and isTab).getUnclippedBoundsInRoot()
            assertDpNear("$label start, inside the left bar", Left, item.left)
            assertDpNear("$label end", Left + RailWidth, item.right)
            assertDpNear("$label top, under the status bar", Top + Gap + (ItemHeight + Gap) * index, item.top)
        }
        val image = composeRule.onRoot().captureNode()
        val railMiddle = Left + RailWidth / 2
        assertColorNear("behind the status bar, over the rail", colors.chip, image.pixelAt(railMiddle, Top / 2, density))
        assertColorNear("at the window's top edge, over the rail", colors.chip, image.pixelAt(railMiddle, 1.dp, density))
        assertColorNear("behind the navigation bar, under the rail", colors.chip, image.pixelAt(railMiddle, root.bottom - Bottom / 2, density))
        assertColorNear("at the window's bottom edge, under the rail", colors.chip, image.pixelAt(railMiddle, root.bottom - 1.dp, density))
        assertColorNear("behind the left bar", colors.chip, image.pixelAt(Left / 2, root.bottom / 2, density))
        assertColorNear("behind the status bar, beside the rail", colors.bg, image.pixelAt(400.dp, Top / 2, density))
        assertColorNear("behind the navigation bar, beside the rail", colors.bg, image.pixelAt(400.dp, root.bottom - Bottom / 2, density))
        assertColorNear("behind the right bar", colors.bg, image.pixelAt(root.right - Right / 2, root.bottom / 2, density))
    }

    // COMP-233: the screen layout insets its top, end and bottom, and nothing at the start.
    @Test
    fun aScreenLayoutBesideTheRailBeginsFlushWithIt() {
        showWithSystemBars { Screen() }
        val railEnd = Left + RailWidth
        val screen = boundsOf("screen")
        assertDpNear("the screen begins at the rail's end", railEnd, screen.left)
        assertDpNear("the screen reaches the window's top", 0.dp, screen.top)
        assertDpNear("the screen reaches the window's bottom", root.bottom, screen.bottom)
        val start = boundsOf("start")
        assertDpNear("left, flush with the rail", railEnd, start.left)
        assertDpNear("top, inset", Top, start.top)
        val end = boundsOf("end")
        assertDpNear("right, inset", root.right - Right, end.right)
        assertDpNear("bottom, inset", root.bottom - Bottom, end.bottom)
    }

    private companion object {
        val Left: Dp = 24.dp
        val Top: Dp = 32.dp
        val Right: Dp = 40.dp
        val Bottom: Dp = 48.dp
        val RailWidth: Dp = 80.dp
        val ItemHeight: Dp = 64.dp
        val Gap: Dp = 4.dp
    }
}
