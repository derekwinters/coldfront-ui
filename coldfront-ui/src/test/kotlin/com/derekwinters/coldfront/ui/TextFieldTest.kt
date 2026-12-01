package com.derekwinters.coldfront.ui

import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `TextField` (docs/spec/components.md, COMP-160 to COMP-165, and COMP-022 to COMP-024), inside a
 * theme of [TestColors], in a column that allows it exactly 268dp of width (300dp, inside the
 * default 320dp-wide window, less 16dp padding either side).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TextFieldTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.width(300.dp).background(colors.bg).padding(16.dp)) { content() }
            }
        }
    }

    private fun field(description: String) = composeRule.onNode(hasContentDescription(description) and hasSetTextAction())

    private fun heightOf(node: SemanticsNodeInteraction): Float = node.fetchSemanticsNode().size.height / density

    /** What the focused field asks the input method for. */
    private fun editorInfoOf(node: SemanticsNodeInteraction): EditorInfo {
        node.performClick()
        node.assertIsFocused()
        val view = (node.fetchSemanticsNode().root as ViewRootForTest).view
        val info = EditorInfo()
        val connection = composeRule.runOnIdle { view.onCreateInputConnection(info) }
        assertNotNull("no input connection for the focused field", connection)
        return info
    }

    /** A field whose caller keeps every reported value, recording each. */
    private class Host(value: String) {
        var value by mutableStateOf(value)
        val reports = mutableListOf<String>()
    }

    private fun showHost(host: Host, placeholder: String? = null) = show {
        TextField(
            value = host.value,
            onValueChange = { host.reports += it; host.value = it },
            contentDescription = "Name",
            placeholder = placeholder,
        )
    }

    // COMP-160, COMP-022, COMP-136 (outside a dialog): a chip fill with rounded corners, 48dp high
    // for one line, and as wide as it is allowed.
    @Test
    fun theFieldIsAChipFillAtLeastTheTouchTargetHighAndAsWideAsAllowed() {
        show { TextField(value = "Leg swings", onValueChange = {}, contentDescription = "Name") }
        val image = field("Name").captureNode()
        assertEquals("height", 48f, image.height / density, 0.5f)
        assertEquals("width", 268f, image.width / density, 0.5f)
        assertColorNear("fill", colors.chip, image.pixelAt(2.dp, 24.dp, density))
        assertColorNear("fill at the end", colors.chip, image.pixelAt(265.dp, 24.dp, density))
        assertColorNear("rounded corner", colors.bg, image.pixelAt(0.dp, 0.dp, density))
        field("Name").assertTouchTargetAtLeast(48.dp)
    }

    // COMP-160: the value in TextRole.Body and fg, from the start edge after spacing.md.
    @Test
    fun theValueIsBodyFgFromTheStartEdge() {
        show { TextField(value = "MMMM", onValueChange = {}, contentDescription = "Name") }
        val value = composeRule.textStyleOf("MMMM")
        assertEquals(ColdfrontTypography.Default.body.fontSize, value.fontSize)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, value.fontWeight)
        assertEquals(ColdfrontTypography.Default.body.lineHeight, value.lineHeight)
        assertEquals(colors.fg, value.color)
        val image = field("Name").captureNode()
        assertColorNear("the padding before the text", colors.chip, image.pixelAt(8.dp, 24.dp, density))
        assertTrue("no fg ink just after the padding", image.anyPixelNear(colors.fg, 12..22, 16..32, density, tolerance = 40))
        assertColorNear("the far end is empty", colors.chip, image.pixelAt(240.dp, 24.dp, density))
    }

    // COMP-160, COMP-023: a disabled field draws dimmed and cannot be focused or edited.
    @Test
    fun aDisabledFieldIsDimmedAndCannotBeFocusedOrEdited() {
        val reports = mutableListOf<String>()
        show { TextField(value = "Leg swings", onValueChange = { reports += it }, contentDescription = "Name", enabled = false) }
        // A disabled field has no set-text action, so it is found by its description alone.
        val field = composeRule.onNode(hasContentDescription("Name"))
        field.assertIsNotEnabled()
        field.performClick()
        assertEquals("focused", false, field.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Focused) ?: false)
        assertColorNear("fill", disabled(colors.chip, colors.bg), field.captureNode().pixelAt(2.dp, 24.dp, density))
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("Leg swings").color)
        assertEquals(emptyList<String>(), reports)
    }

    // COMP-161: the placeholder is Body and dim while the value is empty, gone once it is not, never
    // reported and never the field's name.
    @Test
    fun thePlaceholderShowsOnlyWhileTheValueIsEmpty() {
        val host = Host("")
        showHost(host, placeholder = "e.g. Workday")
        val placeholder = composeRule.textStyleOf("e.g. Workday")
        assertEquals(ColdfrontTypography.Default.body.fontSize, placeholder.fontSize)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, placeholder.fontWeight)
        assertEquals(colors.dim, placeholder.color)
        assertEquals(listOf("Name"), field("Name").fetchSemanticsNode().config[SemanticsProperties.ContentDescription])
        assertEquals("", field("Name").fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
        assertEquals("showing the field reported a change", emptyList<String>(), host.reports)
        field("Name").performTextInput("W")
        composeRule.onAllNodesWithText("e.g. Workday", useUnmergedTree = true).assertCountEquals(0)
        assertEquals(listOf("W"), host.reports)
        field("Name").performTextReplacement("")
        composeRule.onAllNodesWithText("e.g. Workday", useUnmergedTree = true).assertCountEquals(1)
        assertEquals(listOf("W", ""), host.reports)
    }

    // COMP-161: a disabled placeholder is dimmed like the rest of the field.
    @Test
    fun aDisabledPlaceholderIsDimmed() {
        show { TextField(value = "", onValueChange = {}, contentDescription = "Name", placeholder = "e.g. Workday", enabled = false) }
        assertEquals(colors.dim.copy(alpha = 0.38f), composeRule.textStyleOf("e.g. Workday").color)
    }

    // COMP-162: typed and pasted text is reported as it is, unfiltered.
    @Test
    fun typedTextIsReportedAsItIs() {
        val host = Host("")
        showHost(host)
        field("Name").performTextInput("Hip 2, left!")
        assertEquals("Hip 2, left!", host.value)
        field("Name").performTextReplacement("  https://chores.example  ")
        assertEquals(listOf("Hip 2, left!", "  https://chores.example  "), host.reports)
    }

    // COMP-162, and the invariants that a value control is controlled and reports only what the
    // user did: a change the caller ignores leaves the field as it was.
    @Test
    fun aChangeTheCallerIgnoresChangesNothingAndShowingItReportsNothing() {
        val reports = mutableListOf<String>()
        show { TextField(value = "Leg", onValueChange = { reports += it }, contentDescription = "Name") }
        assertEquals("showing the field reported a change", emptyList<String>(), reports)
        field("Name").performTextReplacement("Legs")
        assertEquals(listOf("Legs"), reports)
        assertEquals("Leg", field("Name").fetchSemanticsNode().config[SemanticsProperties.EditableText].text)
    }

    // COMP-162: moving the cursor, selecting, or replacing the text with itself reports nothing.
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun selectingOrReplacingWithTheSameTextReportsNothing() {
        val host = Host("Leg swings")
        showHost(host)
        field("Name").performTextInputSelection(TextRange(0, 3))
        field("Name").performTextInputSelection(TextRange(5))
        field("Name").performTextReplacement("Leg swings")
        assertEquals(emptyList<String>(), host.reports)
    }

    // COMP-163: a single-line field stays one line however long the text, and asks for no line break.
    @Test
    fun aSingleLineFieldStaysOneLine() {
        show {
            TextField(
                value = "Hold each side for thirty seconds and breathe out as you lean into it",
                onValueChange = {},
                contentDescription = "Name",
            )
        }
        assertEquals("height", 48f, heightOf(field("Name")), 0.5f)
        val info = editorInfoOf(field("Name"))
        assertEquals("multi-line flag", 0, info.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE)
    }

    // COMP-163: a multi-line field is never shorter than minLines lines, grows with its text, and
    // asks for a line break on the action key.
    @Test
    fun aMultiLineFieldWrapsAndGrowsFromMinLines() {
        show {
            TextField(value = "", onValueChange = {}, contentDescription = "Empty", singleLine = false, minLines = 2)
            TextField(value = "One\nTwo", onValueChange = {}, contentDescription = "Two", singleLine = false)
            TextField(
                value = "Hold each side for thirty seconds and breathe out as you lean into it, then swap sides and repeat",
                onValueChange = {},
                contentDescription = "Long",
                singleLine = false,
                minLines = 2,
            )
        }
        val empty = heightOf(field("Empty"))
        assertTrue("two lines are taller than the touch target: $empty", empty > 48f)
        assertEquals("minLines = 2 is two lines tall", heightOf(field("Two")), empty, 0.5f)
        assertTrue("wrapped text grows the field", heightOf(field("Long")) > empty + 1f)
        assertEquals(ImeAction.Default, field("Empty").fetchSemanticsNode().config[SemanticsProperties.ImeAction])
        val info = editorInfoOf(field("Empty"))
        assertEquals("multi-line flag", InputType.TYPE_TEXT_FLAG_MULTI_LINE, info.inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE)
    }

    // COMP-163
    @Test
    fun minLinesBelowOneFails() = composeRule.assertFailsToCompose("minLines") {
        TextField(value = "", onValueChange = {}, contentDescription = "Name", singleLine = false, minLines = 0)
    }

    // COMP-163
    @Test
    fun minLinesAboveOneOnASingleLineFails() = composeRule.assertFailsToCompose("minLines") {
        TextField(value = "", onValueChange = {}, contentDescription = "Name", minLines = 2)
    }

    // COMP-164: the text keyboard and Done, as the editor asks the input method for them.
    @Test
    fun theFieldAsksForTheTextKeyboardAndDone() {
        show { TextField(value = "Leg swings", onValueChange = {}, contentDescription = "Name") }
        assertEquals(ImeAction.Done, field("Name").fetchSemanticsNode().config[SemanticsProperties.ImeAction])
        val info = editorInfoOf(field("Name"))
        assertEquals(InputType.TYPE_CLASS_TEXT, info.inputType and InputType.TYPE_MASK_CLASS)
        assertEquals(InputType.TYPE_TEXT_VARIATION_NORMAL, info.inputType and InputType.TYPE_MASK_VARIATION)
        assertEquals(EditorInfo.IME_ACTION_DONE, info.imeOptions and EditorInfo.IME_MASK_ACTION)
    }

    // COMP-164: the caller's keyboard, here an address's.
    @Test
    fun theFieldAsksForTheCallersKeyboard() {
        show { TextField(value = "", onValueChange = {}, contentDescription = "Server", keyboardType = KeyboardType.Uri) }
        val info = editorInfoOf(field("Server"))
        assertEquals(InputType.TYPE_CLASS_TEXT, info.inputType and InputType.TYPE_MASK_CLASS)
        assertEquals(InputType.TYPE_TEXT_VARIATION_URI, info.inputType and InputType.TYPE_MASK_VARIATION)
    }

    // COMP-164: the action key calls onImeAction.
    @Test
    fun theActionKeyCallsOnImeAction() {
        var actions = 0
        show { TextField(value = "Leg swings", onValueChange = {}, contentDescription = "Name", onImeAction = { actions++ }) }
        field("Name").performClick()
        field("Name").performImeAction()
        assertEquals(1, actions)
    }

    // COMP-164: Next calls onImeAction and then moves focus to the next field, from a multi-line
    // field too, once the caller asks for Next instead of a line break.
    @Test
    fun nextMovesFocusToTheNextField() {
        var actions = 0
        show {
            TextField(
                value = "Hold",
                onValueChange = {},
                contentDescription = "Instructions",
                singleLine = false,
                imeAction = ImeAction.Next,
                onImeAction = { actions++ },
            )
            TextField(value = "Leg swings", onValueChange = {}, contentDescription = "Name")
        }
        assertEquals(ImeAction.Next, field("Instructions").fetchSemanticsNode().config[SemanticsProperties.ImeAction])
        field("Instructions").performClick()
        field("Instructions").performImeAction()
        field("Name").assertIsFocused()
        assertEquals(1, actions)
    }

    // COMP-164 and the invariant that a text field never draws a password in clear.
    @Test
    fun aPasswordKeyboardFails() = composeRule.assertFailsToCompose("password") {
        TextField(value = "", onValueChange = {}, contentDescription = "Password", keyboardType = KeyboardType.Password)
    }

    // COMP-164
    @Test
    fun aNumberPasswordKeyboardFails() = composeRule.assertFailsToCompose("password") {
        TextField(value = "", onValueChange = {}, contentDescription = "PIN", keyboardType = KeyboardType.NumberPassword)
    }

    // COMP-165: one editable node labelled by its description.
    @Test
    fun theFieldIsOneEditableNodeLabelledByItsDescription() {
        show { TextField(value = "Leg swings", onValueChange = {}, contentDescription = "Name", placeholder = "e.g. Workday") }
        val config = field("Name").fetchSemanticsNode().config
        assertEquals(listOf("Name"), config[SemanticsProperties.ContentDescription])
        assertEquals("Leg swings", config[SemanticsProperties.EditableText].text)
        composeRule.onAllNodesWithText("Leg swings").assertCountEquals(1)
    }

    // COMP-165
    @Test
    fun aBlankContentDescriptionFails() =
        composeRule.assertFailsToCompose("contentDescription") { TextField(value = "", onValueChange = {}, contentDescription = " ") }

    // COMP-165: a tap at the far end of the drawn field, past a short value, focuses it.
    @Test
    fun aTapAnywhereOnTheFieldFocusesIt() {
        show { TextField(value = "Leg", onValueChange = {}, contentDescription = "Name") }
        field("Name").performTouchInput { click(Offset(width - 4.dp.toPx(), height - 4.dp.toPx())) }
        field("Name").assertIsFocused()
    }
}
