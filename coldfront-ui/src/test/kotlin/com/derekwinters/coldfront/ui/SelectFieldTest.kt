package com.derekwinters.coldfront.ui

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpRect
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
 * `SelectField` (docs/spec/components.md, COMP-208 to COMP-210) inside a theme of [TestColors]
 * (COMP-024), in a 300dp column on `bg`.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h720dp")
class SelectFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density
    private val hours = listOf("6:00 AM", "7:00 AM", "8:00 AM")

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.bg).padding(16.dp)) {
                    Box(Modifier.width(300.dp)) { content() }
                }
            }
        }
    }

    private fun showField(selectedIndex: Int = 1, onSelect: (Int) -> Unit = {}, enabled: Boolean = true) = show {
        SelectField(hours, selectedIndex, onSelect, DESCRIPTION, Modifier.testTag(FIELD), enabled = enabled)
    }

    private fun field() = composeRule.onNode(hasContentDescription(DESCRIPTION) and hasClickAction())

    private fun option(label: String) = composeRule.onNode(
        hasText(label) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton),
    )

    private fun bounds(tag: String): DpRect = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()

    // COMP-208: the resting fill with radius.field corners, a touch target high, as wide as allowed.
    @Test
    fun theFieldIsAChipFillAtLeastTheTouchTargetHighAndAsWideAsAllowed() {
        showField()
        val field = bounds(FIELD)
        assertDpNear("width", 300.dp, field.right - field.left)
        assertDpNear("height", 48.dp, field.bottom - field.top)
        val image = composeRule.onNodeWithTag(FIELD).captureNode()
        assertColorNear("outside the corner", colors.bg, image.pixelAt(0.dp, 0.dp, density))
        assertColorNear("the fill", colors.chip, image.pixelAt(6.dp, 6.dp, density))
    }

    // COMP-208: the selected option in Body fg at the padding; the dim arrow at the end.
    @Test
    fun theSelectedLabelIsBodyFgAndTheArrowDimAtTheEnd() {
        showField()
        val style = composeRule.textStyleOf("7:00 AM")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.body.fontSize, style.fontSize)
        val field = bounds(FIELD)
        val label = composeRule.onNodeWithText("7:00 AM", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("label start", field.left + 12.dp, label.left)
        val image = composeRule.onNodeWithTag(FIELD).captureNode()
        // The arrow's box is the last 24dp before the 12dp padding; its triangle covers the box's
        // centre and not its top.
        assertColorNear("the arrow", colors.dim, image.pixelAt(300.dp - 12.dp - 12.dp, 24.dp, density), tolerance = 8)
        assertColorNear("above the arrow", colors.chip, image.pixelAt(300.dp - 12.dp - 12.dp, 14.dp, density))
    }

    // COMP-208: a label wider than the field wraps, and the field grows.
    @Test
    fun aLongLabelWrapsAndTheFieldGrows() {
        val zones = listOf("(UTC-03:00) America/Argentina/ComodRivadavia, Buenos Aires and the rest of Argentina")
        show { SelectField(zones, 0, {}, DESCRIPTION, Modifier.testTag(FIELD)) }
        val field = bounds(FIELD)
        assertTrue("height ${field.bottom - field.top}", field.bottom - field.top > 48.dp)
    }

    // COMP-209: a tap opens the menu as wide as the field, the options in order, the selected one checked.
    @Test
    fun aTapOpensTheMenuAsWideAsTheFieldWithTheSelectedOptionChecked() {
        showField()
        composeRule.onNode(isPopup()).assertDoesNotExist()
        field().performClick()
        val popup = composeRule.onNode(isPopup()).getUnclippedBoundsInRoot()
        assertDpNear("menu width", 300.dp, popup.right - popup.left)
        option("6:00 AM").assertIsNotSelected()
        option("7:00 AM").assertIsSelected()
        option("8:00 AM").assertIsNotSelected()
        val first = option("6:00 AM").getUnclippedBoundsInRoot()
        val last = option("8:00 AM").getUnclippedBoundsInRoot()
        assertTrue("in order", first.top < last.top)
    }

    // COMP-209: a choice reports its index once and closes the menu.
    @Test
    fun choosingAnOptionReportsItsIndexOnceAndClosesTheMenu() {
        val chosen = mutableListOf<Int>()
        showField(onSelect = { chosen += it })
        field().performClick()
        option("8:00 AM").performClick()
        assertEquals(listOf(2), chosen)
        composeRule.onNode(isPopup()).assertDoesNotExist()
    }

    // COMP-209: the selected option is reported too.
    @Test
    fun choosingTheSelectedOptionReportsItToo() {
        val chosen = mutableListOf<Int>()
        showField(onSelect = { chosen += it })
        field().performClick()
        option("7:00 AM").performClick()
        assertEquals(listOf(1), chosen)
    }

    // COMP-209: the back gesture closes the menu and reports nothing.
    @Test
    fun theBackGestureClosesTheMenuWithoutReporting() {
        val chosen = mutableListOf<Int>()
        showField(onSelect = { chosen += it })
        field().performClick()
        val popup = (composeRule.onNode(isPopup()).fetchSemanticsNode().root as ViewRootForTest).view.rootView
        composeRule.runOnUiThread {
            popup.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK))
            popup.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK))
        }
        composeRule.waitForIdle()
        composeRule.onNode(isPopup()).assertDoesNotExist()
        assertEquals(emptyList<Int>(), chosen)
    }

    // COMP-209: the field draws selectedIndex only; a choice the caller ignores changes nothing,
    // and showing it reports nothing.
    @Test
    fun theFieldDrawsSelectedIndexAndNothingElse() {
        val chosen = mutableListOf<Int>()
        showField(onSelect = { chosen += it })
        assertEquals(emptyList<Int>(), chosen)
        field().performClick()
        option("8:00 AM").performClick()
        field().assert(hasText("7:00 AM"))
    }

    // COMP-209 and COMP-023
    @Test
    fun aDisabledFieldIgnoresTapsAndIsDimmed() {
        showField(enabled = false)
        field().assertIsNotEnabled().performClick()
        composeRule.onNode(isPopup()).assertDoesNotExist()
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("7:00 AM").color)
        val image = composeRule.onNodeWithTag(FIELD).captureNode()
        assertColorNear("the fill", disabled(colors.chip, colors.bg), image.pixelAt(6.dp, 6.dp, density))
        assertColorNear("the arrow", disabled(colors.dim, disabled(colors.chip, colors.bg)), image.pixelAt(300.dp - 24.dp, 24.dp, density), tolerance = 8)
    }

    // COMP-210: one DropdownList node with its description, its value as text, and a click.
    @Test
    fun theFieldIsOneDropdownListNodeWithItsDescriptionAndValue() {
        showField()
        field()
            .assertIsEnabled()
            .assert(hasText("7:00 AM"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.DropdownList))
    }

    // COMP-210: the open menu is a selectable group of radio buttons.
    @Test
    fun theOptionsAreASelectableGroupOfRadioButtons() {
        showField()
        field().performClick()
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertExists()
        hours.forEach { option(it).assertExists() }
    }

    // COMP-210
    @Test
    fun aBlankDescriptionFails() = composeRule.assertFailsToCompose("select field's contentDescription") {
        SelectField(hours, 0, {}, " ")
    }

    // COMP-210
    @Test
    fun noOptionsFail() = composeRule.assertFailsToCompose("at least one option") {
        SelectField(emptyList(), 0, {}, DESCRIPTION)
    }

    // COMP-210
    @Test
    fun aBlankOptionFails() = composeRule.assertFailsToCompose("select field's option") {
        SelectField(listOf("6:00 AM", ""), 0, {}, DESCRIPTION)
    }

    // COMP-210
    @Test
    fun aSelectedIndexOutsideTheOptionsFails() = composeRule.assertFailsToCompose("selectedIndex") {
        SelectField(hours, 3, {}, DESCRIPTION)
    }

    // COMP-208 (COMP-184): in a card the field rests on bg.
    @Test
    fun inACardTheFieldIsBg() {
        show { Card { SelectField(hours, 0, {}, DESCRIPTION, Modifier.testTag(FIELD)) } }
        val image = composeRule.onNodeWithTag(FIELD).captureNode()
        assertColorNear("the fill", colors.bg, image.pixelAt(6.dp, 6.dp, density))
        assertColorNear("outside the corner, the card", colors.chip, image.pixelAt(0.dp, 0.dp, density))
    }

    // COMP-208 (COMP-136): in a dialog the field rests on bg.
    @Test
    fun inADialogTheFieldIsBg() {
        show {
            DialogPanel("Due hour", "Save", {}, {}, content = { SelectField(hours, 0, {}, DESCRIPTION, Modifier.testTag(FIELD)) })
        }
        val image = composeRule.onNodeWithTag(FIELD).captureNode()
        assertColorNear("the fill", colors.bg, image.pixelAt(6.dp, 6.dp, density))
    }

    private companion object {
        const val FIELD = "field"
        const val DESCRIPTION = "Due time hour"
    }
}
