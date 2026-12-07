package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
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

/** `Card` (docs/spec/components.md, COMP-182 to COMP-185), inside a theme of [TestColors] (COMP-024). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class CardTest {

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

    private fun input(description: String) = composeRule.onNode(hasContentDescription(description))

    // COMP-182: radius.card is 12dp, so 2dp in from the corner is still bg and 5dp in is chip; the
    // top and start edges are chip right up to the edge, with no outline.
    @Test
    fun theCardIsAChipFillWithCardCornersAndNoOutline() {
        show { Card(Modifier.width(200.dp).testTag(CARD)) { AppText("Streak") } }
        val image = composeRule.onNodeWithTag(CARD).captureNode()
        assertColorNear("outside the corner", colors.bg, image.pixelAt(2.dp, 2.dp, density))
        assertColorNear("inside the corner", colors.chip, image.pixelAt(5.dp, 5.dp, density))
        assertColorNear("the top edge", colors.chip, image.pixelAt(100.dp, 0.dp, density))
        assertColorNear("the start edge", colors.chip, image.pixelAt(0.dp, 24.dp, density))
        assertColorNear("the padding", colors.chip, image.pixelAt(196.dp, 24.dp, density))
    }

    // COMP-182: spacing.md (12dp) on every side, the content one line under another from the top start.
    @Test
    fun theContentIsAColumnPaddedMediumFromTheTopStart() {
        show {
            Card(Modifier.testTag(CARD)) {
                AppText("Streak", Modifier.testTag(FIRST))
                AppText("12 days, all goals met", Modifier.testTag(SECOND))
            }
        }
        val card = composeRule.onNodeWithTag(CARD).getUnclippedBoundsInRoot()
        val first = composeRule.onNodeWithTag(FIRST).getUnclippedBoundsInRoot()
        val second = composeRule.onNodeWithTag(SECOND).getUnclippedBoundsInRoot()
        assertDpNear("start", card.left + 12.dp, first.left)
        assertDpNear("top", card.top + 12.dp, first.top)
        assertDpNear("second line start", card.left + 12.dp, second.left)
        assertDpNear("one under the other", first.bottom, second.top)
        assertDpNear("bottom", second.bottom + 12.dp, card.bottom)
        assertDpNear("as wide as the longer line", maxOf(first.right, second.right) + 12.dp, card.right)
    }

    // COMP-182: Stretch's stat cards share a row by weight; a fillMaxWidth card is as wide as allowed.
    @Test
    fun theCardWrapsItsContentUnlessTheModifierSizesIt() {
        show {
            Row(Modifier.width(300.dp)) {
                Card(Modifier.weight(1f).testTag(FIRST)) { AppText("Today") }
                Card(Modifier.weight(1f).testTag(SECOND)) { AppText("Streak") }
            }
            Card(Modifier.fillMaxWidth().testTag(CARD)) { AppText("Daily score") }
        }
        for (tag in listOf(FIRST, SECOND)) {
            val bounds = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()
            assertDpNear("$tag: half the row", 150.dp, bounds.right - bounds.left)
        }
        val card = composeRule.onNodeWithTag(CARD).getUnclippedBoundsInRoot()
        assertDpNear("full width", Width, card.right - card.left)
    }

    // COMP-183: no click action, no role, and each line of text its own node.
    @Test
    fun aCardWithoutOnClickHasNoClickActionAndKeepsItsContentsNodes() {
        show {
            Card(Modifier.testTag(CARD)) {
                AppText("Streak")
                AppText("12 days")
            }
        }
        composeRule.onAllNodes(hasClickAction()).assertCountEquals(0)
        assertFalse(SemanticsProperties.Role in composeRule.onNodeWithTag(CARD).fetchSemanticsNode().config)
        composeRule.onNode(hasText("Streak") and hasText("12 days")).assertDoesNotExist()
        composeRule.onNodeWithText("Streak").assertExists()
        composeRule.onNodeWithText("12 days").assertExists()
    }

    // COMP-184: an unchecked toggle's track rests on bg in a card; a checked one keeps accent.
    @Test
    fun anUncheckedToggleInACardRestsOnBgAndACheckedOneOnAccent() {
        show {
            Card {
                Toggle(checked = false, onCheckedChange = {}, contentDescription = "Off")
                Toggle(checked = true, onCheckedChange = {}, contentDescription = "On")
            }
        }
        val off = input("Off").captureNode()
        assertColorNear("unchecked track", colors.bg, off.pixelAt(42.dp, 24.dp, density))
        assertColorNear("unchecked knob", colors.fg, off.pixelAt(14.dp, 24.dp, density))
        assertColorNear("checked track", colors.accent, input("On").captureNode().pixelAt(8.dp, 24.dp, density))
    }

    // COMP-184: a field's box and a stepper button's circle are bg; around them is the card's chip.
    @Test
    fun aFieldAndAStepperButtonInACardRestOnBg() {
        show {
            Card {
                NumberField("70", onValueChange = {}, contentDescription = "Weight", suffix = "kg")
                CountStepper(5, onCountChange = {}, decrementDescription = "Fewer", incrementDescription = "More")
            }
        }
        val field = input("Weight").captureNode()
        assertColorNear("field fill", colors.bg, field.pixelAt(2.dp, 24.dp, density))
        assertColorNear("outside the field's corner, the card", colors.chip, field.pixelAt(0.dp, 0.dp, density))
        for (description in listOf("Fewer", "More")) {
            val image = input(description).captureNode()
            assertColorNear("$description fill", colors.bg, image.pixelAt(16.dp, 18.dp, density))
            assertColorNear("$description outside the circle, the card", colors.chip, image.pixelAt(12.dp, 12.dp, density))
        }
    }

    // COMP-185: a tap in the card's padding, away from its text, still counts.
    @Test
    fun aTapAnywhereOnAClickableCardCallsOnClickOnce() {
        var taps = 0
        show { Card(Modifier.fillMaxWidth().testTag(CARD), onClick = { taps++ }) { AppText("Alex") } }
        composeRule.onNodeWithTag(CARD).performTouchInput { click(Offset(width - 20f, height - 4f)) }
        assertEquals(1, taps)
    }

    // COMP-185: one Button node whose text is the content's, read together.
    @Test
    fun aClickableCardIsOneButtonNodeReadingItsContent() {
        show {
            Card(onClick = {}) {
                AppText("Alex")
                AppText("3 due")
            }
        }
        val card = composeRule.onNode(hasClickAction()).fetchSemanticsNode().config
        assertEquals(Role.Button, card[SemanticsProperties.Role])
        assertEquals(listOf("Alex", "3 due"), card[SemanticsProperties.Text].map { it.text })
        composeRule.onAllNodesWithText("Alex").assertCountEquals(1)
    }

    // COMP-185, COMP-022: a card with almost nothing in it still lays out the touch target.
    @Test
    fun aClickableCardHasTheMinimumTouchTarget() {
        show { Box { Card(Modifier.testTag(CARD), onClick = {}) {} } }
        composeRule.onNodeWithTag(CARD).assertTouchTargetAtLeast(48.dp)
    }

    // COMP-185: chores' user row holds a button beside its clickable area; a tap on it is the button's.
    @Test
    fun aControlInAClickableCardKeepsItsOwnNodeAndTap() {
        var cardTaps = 0
        var editTaps = 0
        show {
            Card(onClick = { cardTaps++ }) {
                AppText("Alex")
                TextButton("Edit", onClick = { editTaps++ })
            }
        }
        composeRule.onNode(hasText("Edit") and hasClickAction()).performClick()
        assertEquals(1, editTaps)
        assertEquals(0, cardTaps)
        val card = composeRule.onNode(hasText("Alex") and hasClickAction()).fetchSemanticsNode().config
        assertEquals(listOf("Alex"), card[SemanticsProperties.Text].map { it.text })
        assertTrue(composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes().size == 2)
    }

    // COMP-187: a 2dp accent outline inside the edge: 1dp in is accent, 3dp in is chip, and the
    // rounded corner still shows bg outside it.
    @Test
    fun aSelectedCardDrawsAnAccentOutlineInsideItsEdge() {
        show { Card(Modifier.width(200.dp).testTag(CARD), selected = true) { AppText("Paper") } }
        val image = composeRule.onNodeWithTag(CARD).captureNode()
        assertColorNear("outside the corner", colors.bg, image.pixelAt(1.dp, 1.dp, density))
        assertColorNear("the top edge", colors.accent, image.pixelAt(100.dp, 1.dp, density))
        assertColorNear("the start edge", colors.accent, image.pixelAt(1.dp, 24.dp, density))
        assertColorNear("the end edge", colors.accent, image.pixelAt(198.5.dp, 24.dp, density))
        assertColorNear("the bottom edge", colors.accent, image.pixelAt(100.dp, (image.height / density - 1).dp, density))
        assertColorNear("inside the outline", colors.chip, image.pixelAt(100.dp, 3.dp, density))
    }

    // COMP-187: false and null both draw no outline.
    @Test
    fun aCardThatIsNotSelectedHasNoOutline() {
        show {
            Card(Modifier.width(200.dp).testTag(FIRST), selected = false) { AppText("Dark") }
            Card(Modifier.width(200.dp).testTag(SECOND), onClick = {}, selected = false) { AppText("Light") }
        }
        for (tag in listOf(FIRST, SECOND)) {
            val image = composeRule.onNodeWithTag(tag).captureNode()
            assertColorNear("$tag top edge", colors.chip, image.pixelAt(100.dp, 1.dp, density))
            assertColorNear("$tag start edge", colors.chip, image.pixelAt(1.dp, 24.dp, density))
        }
    }

    // COMP-187: the content sits spacing.md from the edge whether the card is selected or not.
    @Test
    fun selectingACardDoesNotMoveItsContent() {
        show {
            Card(Modifier.testTag(FIRST), selected = true) { AppText("Leg 2", Modifier.testTag("a")) }
            Card(Modifier.testTag(SECOND)) { AppText("Leg 2", Modifier.testTag("b")) }
        }
        for ((card, text) in listOf(FIRST to "a", SECOND to "b")) {
            val box = composeRule.onNodeWithTag(card).getUnclippedBoundsInRoot()
            val inner = composeRule.onNodeWithTag(text, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertDpNear("$card start", box.left + 12.dp, inner.left)
            assertDpNear("$card top", box.top + 12.dp, inner.top)
            assertDpNear("$card end", inner.right + 12.dp, box.right)
        }
    }

    // COMP-187, COMP-184
    @Test
    fun anInputInASelectedCardStillRestsOnBg() {
        show { Card(selected = true) { Toggle(checked = false, onCheckedChange = {}, contentDescription = "Off") } }
        assertColorNear("unchecked track", colors.bg, input("Off").captureNode().pixelAt(42.dp, 24.dp, density))
    }

    // COMP-188: selected true and false are both reported, on the one Button node.
    @Test
    fun aSelectableClickableCardCarriesItsSelectedState() {
        show {
            Card(onClick = {}, selected = true) { AppText("Paper") }
            Card(onClick = {}, selected = false) { AppText("Pink") }
        }
        val paper = composeRule.onNode(hasText("Paper") and hasClickAction()).fetchSemanticsNode().config
        val pink = composeRule.onNode(hasText("Pink") and hasClickAction()).fetchSemanticsNode().config
        assertEquals(Role.Button, paper[SemanticsProperties.Role])
        assertEquals(true, paper[SemanticsProperties.Selected])
        assertEquals(false, pink[SemanticsProperties.Selected])
        composeRule.onAllNodesWithText("Paper").assertCountEquals(1)
    }

    // COMP-188: a tap reports; the outline stays where the caller put it.
    @Test
    fun aTapOnASelectableCardOnlyReportsIt() {
        var taps = 0
        show { Card(Modifier.width(200.dp).testTag(CARD), onClick = { taps++ }, selected = false) { AppText("Pink") } }
        composeRule.onNodeWithTag(CARD).performClick()
        assertEquals(1, taps)
        assertEquals(false, composeRule.onNodeWithTag(CARD).fetchSemanticsNode().config[SemanticsProperties.Selected])
        assertColorNear("still no outline", colors.chip, composeRule.onNodeWithTag(CARD).captureNode().pixelAt(100.dp, 1.dp, density))
    }

    // COMP-188: an ordinary clickable card says nothing about selection.
    @Test
    fun aClickableCardWithoutSelectedCarriesNoSelectedState() {
        show { Card(onClick = {}) { AppText("Alex") } }
        assertFalse(SemanticsProperties.Selected in composeRule.onNode(hasClickAction()).fetchSemanticsNode().config)
    }

    // COMP-188, COMP-183: the outline is for the eye only on a card that takes no tap.
    @Test
    fun aSelectedCardWithoutOnClickAddsNoNode() {
        show {
            Card(Modifier.testTag(CARD), selected = true) {
                AppText("Leg 2: Reno")
                AppText("en route")
            }
        }
        composeRule.onAllNodes(hasClickAction()).assertCountEquals(0)
        val card = composeRule.onNodeWithTag(CARD).fetchSemanticsNode().config
        assertFalse(SemanticsProperties.Selected in card)
        assertFalse(SemanticsProperties.Role in card)
        composeRule.onNodeWithText("Leg 2: Reno").assertExists()
        composeRule.onNodeWithText("en route").assertExists()
    }

    private companion object {
        const val CARD = "card"
        const val FIRST = "first"
        const val SECOND = "second"
        val Width = 360.dp
    }
}
