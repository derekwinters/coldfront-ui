package com.derekwinters.coldfront.ui

import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `NumberField` (docs/spec/components.md, COMP-080 to COMP-083, and COMP-022 to COMP-024), inside a
 * theme of [TestColors].
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NumberFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.background(colors.bg).padding(16.dp)) { content() }
            }
        }
    }

    private fun field(description: String) = composeRule.onNode(hasContentDescription(description) and hasSetTextAction())

    /** A field whose caller keeps every reported value, recording each. */
    private class Host(value: String) {
        var value by mutableStateOf(value)
        val reports = mutableListOf<String>()
    }

    private fun showHost(host: Host, suffix: String? = null) = show {
        NumberField(
            value = host.value,
            onValueChange = { host.reports += it; host.value = it },
            contentDescription = "Weight",
            suffix = suffix,
        )
    }

    // COMP-080: a chip fill with rounded corners, at least 48dp high, the value area 96dp wide
    // between spacing.md either side, whatever the value.
    @Test
    fun theFieldIsAChipFillAtLeastTheTouchTargetHighAndTheValueAreaWide() {
        show { NumberField(value = "1", onValueChange = {}, contentDescription = "Weight") }
        val image = field("Weight").captureNode()
        assertEquals("height", 48f, image.height / density, 0.5f)
        assertEquals("width: 12 + 96 + 12", 120f, image.width / density, 1f)
        assertColorNear("fill", colors.chip, image.pixelAt(2.dp, 24.dp, density))
        assertColorNear("rounded corner", colors.bg, image.pixelAt(0.dp, 0.dp, density))
        field("Weight").assertTouchTargetAtLeast(48.dp)
    }

    // COMP-080: the value in NumericRole.Stat and fg, the suffix in Meta and dim.
    @Test
    fun theValueIsNumericStatAndTheSuffixIsMeta() {
        show { NumberField(value = "70", onValueChange = {}, contentDescription = "Weight", suffix = "kg") }
        val value = composeRule.textStyleOf("70")
        assertEquals(ColdfrontTypography.Default.numericStat.fontSize, value.fontSize)
        assertEquals(ColdfrontTypography.Default.numericStat.fontFamily, value.fontFamily)
        assertEquals(colors.fg, value.color)
        val suffix = composeRule.textStyleOf("kg")
        assertEquals(ColdfrontTypography.Default.meta.fontSize, suffix.fontSize)
        assertEquals(colors.dim, suffix.color)
        val image = field("Weight").captureNode()
        assertEquals("width: 12 + 96 + 8 + kg + 12", true, image.width / density > 128f)
    }

    // COMP-080, COMP-023: a disabled field draws dimmed and cannot be focused or edited.
    @Test
    fun aDisabledFieldIsDimmedAndCannotBeFocusedOrEdited() {
        val reports = mutableListOf<String>()
        show { NumberField(value = "70", onValueChange = { reports += it }, contentDescription = "Weight", enabled = false) }
        // A disabled field has no set-text action, so it is found by its description alone.
        val field = composeRule.onNode(hasContentDescription("Weight"))
        field.assertIsNotEnabled()
        field.performClick()
        assertEquals("focused", false, field.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Focused) ?: false)
        assertColorNear("fill", disabled(colors.chip, colors.bg), field.captureNode().pixelAt(2.dp, 24.dp, density))
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("70").color)
        assertEquals(emptyList<String>(), reports)
    }

    // COMP-081: typed text is filtered to its digits.
    @Test
    fun onlyDigitsAreKept() {
        val host = Host("")
        showHost(host)
        field("Weight").performTextInput("1a2.3-")
        assertEquals("123", host.value)
        assertEquals(listOf("123"), host.reports)
    }

    // COMP-081: at most five digits, from pasted text too.
    @Test
    fun atMostFiveDigitsAreKept() {
        val host = Host("")
        showHost(host)
        field("Weight").performTextReplacement("1,234,567")
        assertEquals("12345", host.value)
        field("Weight").performTextInput("8")
        assertEquals(listOf("12345"), host.reports)
    }

    // COMP-081, and the invariant that a value control reports only what the user did.
    @Test
    fun aChangeThatFiltersToTheSameValueReportsNothingAndNeitherDoesShowingIt() {
        val host = Host("70")
        showHost(host, suffix = "kg")
        assertEquals("showing the field reported a change", emptyList<String>(), host.reports)
        field("Weight").performTextReplacement("7x0")
        assertEquals(emptyList<String>(), host.reports)
        field("Weight").performTextReplacement("75")
        assertEquals(listOf("75"), host.reports)
    }

    // COMP-082: the number keyboard and Done, as the editor asks the input method for them.
    @Test
    fun theFieldAsksForTheNumberKeyboardAndDone() {
        show { NumberField(value = "70", onValueChange = {}, contentDescription = "Weight") }
        field("Weight").performClick()
        field("Weight").assertIsFocused()
        assertEquals(ImeAction.Done, field("Weight").fetchSemanticsNode().config[SemanticsProperties.ImeAction])
        val view = (field("Weight").fetchSemanticsNode().root as ViewRootForTest).view
        val info = EditorInfo()
        val connection = composeRule.runOnIdle { view.onCreateInputConnection(info) }
        assertNotNull("no input connection for the focused field", connection)
        assertEquals(InputType.TYPE_CLASS_NUMBER, info.inputType and InputType.TYPE_MASK_CLASS)
        assertEquals(EditorInfo.IME_ACTION_DONE, info.imeOptions and EditorInfo.IME_MASK_ACTION)
    }

    // COMP-082: the action key calls onImeAction.
    @Test
    fun theActionKeyCallsOnImeAction() {
        var actions = 0
        show { NumberField(value = "70", onValueChange = {}, contentDescription = "Weight", onImeAction = { actions++ }) }
        field("Weight").performClick()
        field("Weight").performImeAction()
        assertEquals(1, actions)
    }

    // COMP-082: Next calls onImeAction and then moves focus to the next field.
    @Test
    fun nextMovesFocusToTheNextField() {
        var actions = 0
        show {
            NumberField(value = "70", onValueChange = {}, contentDescription = "Weight", imeAction = ImeAction.Next, onImeAction = { actions++ })
            NumberField(value = "180", onValueChange = {}, contentDescription = "Height")
        }
        assertEquals(ImeAction.Next, field("Weight").fetchSemanticsNode().config[SemanticsProperties.ImeAction])
        field("Weight").performClick()
        field("Weight").performImeAction()
        field("Height").assertIsFocused()
        assertEquals(1, actions)
    }

    // COMP-082: without an onImeAction the action key still does the platform's part.
    @Test
    fun nextWithoutACallbackStillMovesFocus() {
        show {
            NumberField(value = "70", onValueChange = {}, contentDescription = "Weight", imeAction = ImeAction.Next)
            NumberField(value = "180", onValueChange = {}, contentDescription = "Height")
        }
        field("Weight").performClick()
        field("Weight").performImeAction()
        field("Height").assertIsFocused()
    }

    // COMP-083: one editable node labelled by its description.
    @Test
    fun theFieldIsOneEditableNodeLabelledByItsDescription() {
        show { NumberField(value = "70", onValueChange = {}, contentDescription = "Weight", suffix = "kg") }
        val config = field("Weight").fetchSemanticsNode().config
        assertEquals(listOf("Weight"), config[SemanticsProperties.ContentDescription])
        assertEquals("70", config[SemanticsProperties.EditableText].text)
    }

    // COMP-083
    @Test
    fun aBlankContentDescriptionFails() =
        composeRule.assertFailsToCompose("contentDescription") { NumberField(value = "", onValueChange = {}, contentDescription = "") }

    // COMP-083: a tap on the suffix, at the far end of the drawn field, focuses it.
    @Test
    fun aTapAnywhereOnTheFieldFocusesIt() {
        show { NumberField(value = "70", onValueChange = {}, contentDescription = "Weight", suffix = "kg") }
        field("Weight").performTouchInput { click(Offset(width - 14.dp.toPx(), height / 2f)) }
        field("Weight").assertIsFocused()
    }
}
