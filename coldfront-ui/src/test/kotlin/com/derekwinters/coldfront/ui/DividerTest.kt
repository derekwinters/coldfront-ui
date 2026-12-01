package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** `HorizontalDivider` (docs/spec/components.md, COMP-180 and COMP-181), inside a theme of [TestColors]. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class DividerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.width(Width).background(colors.bg)) { content() }
            }
        }
    }

    // COMP-180: border.divider.width is 1dp; the rule is line from start to end.
    @Test
    fun theDividerIsALineRuleOneThickAsWideAsAllowed() {
        show { HorizontalDivider(Modifier.testTag(DIVIDER)) }
        val bounds = composeRule.onNodeWithTag(DIVIDER).getUnclippedBoundsInRoot()
        assertDpNear("width", Width, bounds.right - bounds.left)
        assertDpNear("height", 1.dp, bounds.bottom - bounds.top)
        val image = composeRule.onNodeWithTag(DIVIDER).captureNode()
        assertColorNear("start", colors.line, image.pixelAt(0.dp, 0.dp, density))
        assertColorNear("middle", colors.line, image.pixelAt(Width / 2, 0.dp, density))
        assertColorNear("end", colors.line, image.pixelAt(Width - 1.dp, 0.dp, density))
    }

    // COMP-180: the row below starts 1dp under the row above, with nothing more between them.
    @Test
    fun theDividerAddsNoSpaceOfItsOwn() {
        show {
            Box(Modifier.height(10.dp).testTag(ABOVE))
            HorizontalDivider()
            Box(Modifier.height(10.dp).testTag(BELOW))
        }
        val above = composeRule.onNodeWithTag(ABOVE).getUnclippedBoundsInRoot()
        val below = composeRule.onNodeWithTag(BELOW).getUnclippedBoundsInRoot()
        assertDpNear("the gap is the rule", above.bottom + 1.dp, below.top)
    }

    // COMP-180: chores pads its dividers above and below; that space shows what is behind.
    @Test
    fun theCallersPaddingIsTheSpaceAroundIt() {
        show { HorizontalDivider(Modifier.testTag(DIVIDER).padding(vertical = 16.dp)) }
        val bounds = composeRule.onNodeWithTag(DIVIDER).getUnclippedBoundsInRoot()
        assertDpNear("padding and rule", 33.dp, bounds.bottom - bounds.top)
        val image = composeRule.onNodeWithTag(DIVIDER).captureNode()
        assertColorNear("above the rule", colors.bg, image.pixelAt(Width / 2, 8.dp, density))
        assertColorNear("the rule", colors.line, image.pixelAt(Width / 2, 16.5.dp, density))
        assertColorNear("below the rule", colors.bg, image.pixelAt(Width / 2, 25.dp, density))
    }

    // COMP-181: between two lines of text the divider adds no node of its own.
    @Test
    fun theDividerAddsNoAccessibilityNode() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.testTag(LIST).semantics {}) {
                    AppText("Above")
                    HorizontalDivider()
                    AppText("Below")
                }
            }
        }
        composeRule.onNodeWithTag(LIST, useUnmergedTree = true).onChildren().assertCountEquals(2)
    }

    private companion object {
        const val DIVIDER = "divider"
        const val ABOVE = "above"
        const val BELOW = "below"
        const val LIST = "list"
        val Width = 200.dp
    }
}
