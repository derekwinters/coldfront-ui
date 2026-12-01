package com.derekwinters.coldfront.ui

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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `Checkbox` and `CheckboxRow` (docs/spec/components.md, COMP-170 to COMP-174, and COMP-022 to
 * COMP-024), inside a theme of [TestColors]. The 18dp box sits centred in a 48dp square: it spans
 * x and y 15 to 33. Its check runs from (19, 24.4) to (22.6, 28) and on to (29, 20.8), so (25.8,
 * 24.4), halfway along the long stroke, is on the check, and the box's lower corners, (17, 31) and
 * (31, 31), are well off it.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CheckboxTest {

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

    private fun checkbox(description: String) = composeRule.onNode(hasContentDescription(description) and isToggleable())

    private fun row(label: String) = composeRule.onNode(hasText(label) and isToggleable())

    // COMP-170
    @Test
    fun aCheckedCheckboxIsAnAccentBoxWithAnOnAccentCheck() {
        show { Checkbox(checked = true, onCheckedChange = {}, contentDescription = "Morning") }
        val image = checkbox("Morning").captureNode()
        assertEquals("target width", 48f, image.width / density, 0.5f)
        assertEquals("target height", 48f, image.height / density, 0.5f)
        assertEquals("box width", 18f, image.drawnWidthPx(colors.bg) / density, 1.5f)
        assertEquals("box height", 18f, image.drawnHeightPx(17.dp, colors.bg, density) / density, 1.5f)
        assertColorNear("fill, lower start", colors.accent, image.pixelAt(17.dp, 31.dp, density))
        assertColorNear("fill, lower end", colors.accent, image.pixelAt(31.dp, 31.dp, density))
        assertColorNear("check", colors.onAccent, image.pixelAt(25.8.dp, 24.4.dp, density))
        assertColorNear("outside the box", colors.bg, image.pixelAt(13.dp, 24.dp, density))
    }

    // COMP-170
    @Test
    fun anUncheckedCheckboxIsAChipBoxWithADimOutlineAndNoCheck() {
        show { Checkbox(checked = false, onCheckedChange = {}, contentDescription = "Morning") }
        val image = checkbox("Morning").captureNode()
        assertEquals("box width", 18f, image.drawnWidthPx(colors.bg) / density, 1.5f)
        assertColorNear("outline, start", colors.dim, image.pixelAt(16.dp, 24.dp, density))
        assertColorNear("outline, top", colors.dim, image.pixelAt(24.dp, 16.dp, density))
        assertColorNear("outline, end", colors.dim, image.pixelAt(32.dp, 24.dp, density))
        assertColorNear("fill", colors.chip, image.pixelAt(20.dp, 20.dp, density))
        assertColorNear("no check", colors.chip, image.pixelAt(25.8.dp, 24.4.dp, density))
        assertColorNear("outside the box", colors.bg, image.pixelAt(13.dp, 24.dp, density))
    }

    // COMP-171
    @Test
    fun aTapReportsTheOppositeOfCheckedOnce() {
        val reports = mutableListOf<Boolean>()
        show {
            Checkbox(checked = false, onCheckedChange = { reports += it }, contentDescription = "Off one")
            Checkbox(checked = true, onCheckedChange = { reports += it }, contentDescription = "On one")
        }
        checkbox("Off one").performClick()
        checkbox("On one").performClick()
        assertEquals(listOf(true, false), reports)
    }

    // COMP-171: the checkbox draws `checked` and nothing else.
    @Test
    fun aTapTheCallerIgnoresChangesNothing() {
        show { Checkbox(checked = false, onCheckedChange = {}, contentDescription = "Morning") }
        checkbox("Morning").performClick()
        checkbox("Morning").assertIsOff()
        assertColorNear("no check", colors.chip, checkbox("Morning").captureNode().pixelAt(25.8.dp, 24.4.dp, density))
    }

    // COMP-171, and the invariant that a value control reports only what the user did.
    @Test
    fun aCallerThatKeepsTheValueFlipsItAndShowingItReportsNothing() {
        var checked by mutableStateOf(false)
        var reports = 0
        show { Checkbox(checked = checked, onCheckedChange = { reports++; checked = it }, contentDescription = "Morning") }
        assertEquals("showing the checkbox reported a change", 0, reports)
        checkbox("Morning").performClick()
        checkbox("Morning").assertIsOn()
        assertColorNear("check", colors.onAccent, checkbox("Morning").captureNode().pixelAt(25.8.dp, 24.4.dp, density))
        checkbox("Morning").performClick()
        checkbox("Morning").assertIsOff()
        assertEquals(2, reports)
    }

    // COMP-172
    @Test
    fun theCheckboxIsOneCheckboxNodeWithItsStateLabelAndEnabledState() {
        show {
            Checkbox(checked = true, onCheckedChange = {}, contentDescription = "Morning")
            Checkbox(checked = false, onCheckedChange = {}, contentDescription = "Evening", enabled = false)
        }
        val on = checkbox("Morning").fetchSemanticsNode().config
        assertEquals(Role.Checkbox, on[SemanticsProperties.Role])
        assertEquals(ToggleableState.On, on[SemanticsProperties.ToggleableState])
        assertEquals(listOf("Morning"), on[SemanticsProperties.ContentDescription])
        checkbox("Morning").assertIsEnabled()
        val off = checkbox("Evening").fetchSemanticsNode().config
        assertEquals(ToggleableState.Off, off[SemanticsProperties.ToggleableState])
        checkbox("Evening").assertIsNotEnabled()
    }

    // COMP-172
    @Test
    fun aBlankContentDescriptionFails() =
        composeRule.assertFailsToCompose("contentDescription") { Checkbox(checked = false, onCheckedChange = {}, contentDescription = " ") }

    // COMP-022, COMP-023: a disabled checkbox ignores taps and draws at the disabled opacity.
    @Test
    fun aDisabledCheckboxIgnoresTapsAndDrawsAtTheDisabledOpacity() {
        var reports = 0
        show {
            Checkbox(checked = true, onCheckedChange = { reports++ }, contentDescription = "On", enabled = false)
            Checkbox(checked = false, onCheckedChange = { reports++ }, contentDescription = "Off", enabled = false)
        }
        checkbox("On").performClick()
        checkbox("Off").performClick()
        assertEquals(0, reports)
        val on = checkbox("On").captureNode()
        val fill = disabled(colors.accent, colors.bg)
        assertColorNear("fill", fill, on.pixelAt(17.dp, 31.dp, density))
        assertColorNear("check", disabled(colors.onAccent, fill), on.pixelAt(25.8.dp, 24.4.dp, density))
        val off = checkbox("Off").captureNode()
        // The outline is drawn over the box's own fill, both at the disabled opacity.
        assertColorNear("outline", disabled(colors.dim, disabled(colors.chip, colors.bg)), off.pixelAt(16.dp, 24.dp, density))
    }

    // COMP-022: 48dp to touch, and a tap beside the 18dp box counts.
    @Test
    fun theCheckboxHasTheMinimumTouchTargetAndATapBesideTheBoxCounts() {
        var reports = 0
        show { Checkbox(checked = false, onCheckedChange = { reports++ }, contentDescription = "Morning") }
        checkbox("Morning").assertTouchTargetAtLeast(48.dp)
        checkbox("Morning").performTouchInput { click(Offset(3.dp.toPx(), 3.dp.toPx())) }
        assertEquals(1, reports)
    }

    // COMP-173, COMP-022: as wide as allowed, 48dp high, the box in a 48dp square at the start
    // and the label after it, Body in fg.
    @Test
    fun aCheckboxRowIsTheBoxThenABodyFgLabelAsWideAsAllowed() {
        show {
            Column(Modifier.width(240.dp)) {
                CheckboxRow(checked = true, onCheckedChange = {}, label = "Every other week")
            }
        }
        val node = row("Every other week")
        node.assertTouchTargetAtLeast(48.dp)
        val bounds = node.getUnclippedBoundsInRoot()
        assertEquals("width", 240f, (bounds.right - bounds.left).value, 0.5f)
        assertEquals("height", 48f, (bounds.bottom - bounds.top).value, 0.5f)
        val image = node.captureNode()
        assertColorNear("box", colors.accent, image.pixelAt(17.dp, 31.dp, density))
        assertColorNear("check", colors.onAccent, image.pixelAt(25.8.dp, 24.4.dp, density))
        assertColorNear("between the box and the label", colors.bg, image.pixelAt(40.dp, 24.dp, density))
        val text = composeRule.onNodeWithText("Every other week", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals("label start", 48f, (text.left - bounds.left).value, 0.5f)
        val style = composeRule.textStyleOf("Every other week")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, style.fontWeight)
        assertEquals(ColdfrontTypography.Default.body.fontSize, style.fontSize)
    }

    // COMP-173: a tap on the label, far from the box, reports the opposite of checked.
    @Test
    fun aTapOnACheckboxRowsLabelReportsTheOppositeOfChecked() {
        val reports = mutableListOf<Boolean>()
        show {
            Column(Modifier.width(240.dp)) {
                CheckboxRow(checked = false, onCheckedChange = { reports += it }, label = "Alex")
                CheckboxRow(checked = true, onCheckedChange = { reports += it }, label = "Sam")
            }
        }
        row("Alex").performTouchInput { click(Offset(200.dp.toPx(), 24.dp.toPx())) }
        composeRule.onNodeWithText("Sam", useUnmergedTree = true).performClick()
        assertEquals(listOf(true, false), reports)
    }

    // COMP-173: the row draws `checked` and nothing else; showing it reports nothing.
    @Test
    fun aCheckboxRowTheCallerIgnoresChangesNothing() {
        var reports = 0
        show { CheckboxRow(checked = false, onCheckedChange = { reports++ }, label = "Alex") }
        assertEquals("showing the row reported a change", 0, reports)
        row("Alex").performClick()
        assertEquals(1, reports)
        row("Alex").assertIsOff()
        assertColorNear("no check", colors.chip, row("Alex").captureNode().pixelAt(25.8.dp, 24.4.dp, density))
    }

    // COMP-173, COMP-023
    @Test
    fun aDisabledCheckboxRowIgnoresTapsAndDimsBoxAndLabel() {
        var reports = 0
        show { CheckboxRow(checked = false, onCheckedChange = { reports++ }, label = "Require sign-in", enabled = false) }
        row("Require sign-in").performClick()
        assertEquals(0, reports)
        row("Require sign-in").assertIsNotEnabled()
        val image = row("Require sign-in").captureNode()
        assertColorNear("outline", disabled(colors.dim, disabled(colors.chip, colors.bg)), image.pixelAt(16.dp, 24.dp, density))
        assertColorNear("fill", disabled(colors.chip, colors.bg), image.pixelAt(20.dp, 20.dp, density))
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("Require sign-in").color)
    }

    // COMP-174
    @Test
    fun aCheckboxRowIsOneCheckboxNodeWithItsLabelAsText() {
        show { CheckboxRow(checked = true, onCheckedChange = {}, label = "Alex") }
        val config = row("Alex").fetchSemanticsNode().config
        assertEquals(Role.Checkbox, config[SemanticsProperties.Role])
        assertEquals(ToggleableState.On, config[SemanticsProperties.ToggleableState])
        assertEquals(listOf(AnnotatedString("Alex")), config[SemanticsProperties.Text])
        assertTrue(config.contains(SemanticsActions.OnClick))
        row("Alex").assertIsEnabled()
    }

    // COMP-174
    @Test
    fun aBlankLabelFails() =
        composeRule.assertFailsToCompose("label") { CheckboxRow(checked = false, onCheckedChange = {}, label = "") }
}
