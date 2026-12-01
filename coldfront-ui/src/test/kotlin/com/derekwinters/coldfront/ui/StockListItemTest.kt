package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `StockListItem` (docs/spec/components.md, COMP-110 and COMP-111), 360dp wide inside a theme of
 * [TestColors] (COMP-024).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Robolectric's default window is 320dp wide: wide enough for the 360dp the tests draw at.
@Config(qualifiers = "w360dp-h720dp")
class StockListItemTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.width(RowWidth).background(colors.bg)) { content() }
            }
        }
    }

    // COMP-110
    @Test
    fun theHeadlineIsBodyFgAndTheSupportingTextMetaDim() {
        show { StockListItem("Morning run", supportingText = "4 rounds · 15:30") }
        val headline = composeRule.textStyleOf("Morning run")
        assertEquals(colors.fg, headline.color)
        assertEquals(ColdfrontTypography.Default.body.fontSize, headline.fontSize)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, headline.fontWeight)
        val supporting = composeRule.textStyleOf("4 rounds · 15:30")
        assertEquals(colors.dim, supporting.color)
        assertEquals(ColdfrontTypography.Default.meta.fontSize, supporting.fontSize)
        composeRule.onNodeWithText("Morning run", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(16.dp)
        val headlineBounds = composeRule.onNodeWithText("Morning run", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val supportingBounds = composeRule.onNodeWithText("4 rounds · 15:30", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("supporting text under the headline", headlineBounds.bottom, supportingBounds.top)
        assertDpNear("supporting text's start", 16.dp, supportingBounds.left)
    }

    // COMP-110
    @Test
    fun aOneLineRowIsFiftySixHighAndATwoLineRowSeventyTwo() {
        show {
            StockListItem("Sound", Modifier.testTag("one"))
            StockListItem("Sound", Modifier.testTag("two"), supportingText = "On")
        }
        composeRule.onNodeWithTag("one").assertHeightIsEqualTo(56.dp)
        composeRule.onNodeWithTag("two").assertHeightIsEqualTo(72.dp)
    }

    // COMP-110: a 24dp box ends at the 16dp padding, centred in the 56dp row; the headline stops
    // spacing.lg before it.
    @Test
    fun theTrailingContentSitsAtTheEndEdgeCentredVertically() {
        val long = "A headline long enough to need every bit of the width it is given and then more"
        show {
            StockListItem(long, Modifier.testTag("row"), trailingContent = { Box(Modifier.size(24.dp).testTag("trailing")) })
        }
        val trailing = composeRule.onNodeWithTag("trailing").getUnclippedBoundsInRoot()
        assertDpNear("trailing end", RowWidth - 16.dp, trailing.right)
        val row = composeRule.onNodeWithTag("row").getUnclippedBoundsInRoot()
        assertDpNear("trailing centred", (row.top + row.bottom) / 2, (trailing.top + trailing.bottom) / 2)
        // The merged text node is the text's whole column: it ends spacing.lg before the trailing box.
        val text = composeRule.onNodeWithText(long).getUnclippedBoundsInRoot()
        assertDpNear("text end", RowWidth - 16.dp - 24.dp - 16.dp, text.right)
    }

    // COMP-110: drawn on recovery, the row shows recovery in its padding.
    @Test
    fun theRowHasNoFillOfItsOwn() {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.width(RowWidth).background(colors.recovery)) {
                    StockListItem("Sound", Modifier.testTag("row"))
                }
            }
        }
        val image = composeRule.onNodeWithTag("row").captureNode()
        assertColorNear("padding", colors.recovery, image.pixelAt(4.dp, 4.dp, density))
        assertColorNear("beside the text", colors.recovery, image.pixelAt(RowWidth - 8.dp, 28.dp, density))
    }

    // COMP-111
    @Test
    fun theHeadlineAndSupportingTextAreOneNodeAndTheTrailingToggleKeepsItsOwn() {
        val reported = mutableListOf<Boolean>()
        show {
            StockListItem(
                "Mute by default",
                supportingText = "No sounds during a workout",
                trailingContent = { Toggle(checked = false, onCheckedChange = { reported += it }, contentDescription = "Mute") },
            )
        }
        val text = composeRule.onNode(hasText("Mute by default") and hasText("No sounds during a workout"))
        assertEquals(
            listOf("Mute by default", "No sounds during a workout"),
            text.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text },
        )
        composeRule.onNode(hasContentDescription("Mute") and isToggleable()).performClick()
        assertEquals(listOf(true), reported)
    }

    private companion object {
        val RowWidth = 360.dp
    }
}
