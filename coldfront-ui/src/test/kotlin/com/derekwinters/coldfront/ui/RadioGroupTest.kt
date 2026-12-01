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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `RadioGroup` (docs/spec/components.md, COMP-175 to COMP-177, and COMP-022 to COMP-024), inside a
 * theme of [TestColors], 240dp wide. Each option's 20dp circle sits centred in a 48dp square at its start: it
 * spans x and y 14 to 34, its 2dp outline 14 to 16, and the selected option's 8dp dot 20 to 28.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RadioGroupTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private val states = listOf("All", "Due", "Complete", "Overdue", "Skipped")

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.background(colors.bg).padding(16.dp)) { content() }
            }
        }
    }

    private fun option(text: String) = composeRule.onNode(hasText(text) and hasClickAction())

    private fun showStates(
        selectedIndex: Int? = 0,
        onSelect: (Int) -> Unit = {},
        columns: Int = 1,
        enabled: Boolean = true,
    ) = show {
        RadioGroup(
            options = states,
            selectedIndex = selectedIndex,
            onSelect = onSelect,
            modifier = Modifier.width(240.dp).testTag("group"),
            columns = columns,
            enabled = enabled,
        )
    }

    // COMP-175
    @Test
    fun theSelectedOptionIsAnAccentCircleWithAnOnAccentDot() {
        showStates(selectedIndex = 1)
        val image = option("Due").captureNode()
        assertColorNear("circle", colors.accent, image.pixelAt(16.5.dp, 24.dp, density))
        assertColorNear("circle, top", colors.accent, image.pixelAt(24.dp, 17.dp, density))
        assertColorNear("dot", colors.onAccent, image.pixelAt(24.dp, 24.dp, density))
        assertColorNear("outside the circle", colors.bg, image.pixelAt(12.dp, 24.dp, density))
        assertColorNear("a circle, not a square", colors.bg, image.pixelAt(15.dp, 15.dp, density))
        assertEquals("circle height", 20f, image.drawnHeightPx(24.dp, colors.bg, density) / density, 1.5f)
        val style = composeRule.textStyleOf("Due")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, style.fontWeight)
        assertEquals(ColdfrontTypography.Default.body.fontSize, style.fontSize)
    }

    // COMP-175
    @Test
    fun anUnselectedOptionIsAChipCircleWithADimOutline() {
        showStates(selectedIndex = 1)
        val image = option("All").captureNode()
        assertColorNear("outline, start", colors.dim, image.pixelAt(15.dp, 24.dp, density))
        assertColorNear("outline, end", colors.dim, image.pixelAt(32.dp, 24.dp, density))
        assertColorNear("fill", colors.chip, image.pixelAt(19.dp, 24.dp, density))
        assertColorNear("no dot", colors.chip, image.pixelAt(24.dp, 24.dp, density))
    }

    // COMP-175, COMP-022: equal widths, no gap, a short last row keeps the width, label after
    // the 48dp square.
    @Test
    fun optionsAreLaidOutInEqualColumnsWithNoGap() {
        showStates(columns = 2)
        val origin = composeRule.onNodeWithTag("group").getUnclippedBoundsInRoot()
        for ((index, text) in states.withIndex()) {
            val rect = option(text).getUnclippedBoundsInRoot()
            assertEquals("$text width", 120f, (rect.right - rect.left).value, 0.5f)
            assertEquals("$text height", 48f, (rect.bottom - rect.top).value, 0.5f)
            assertEquals("$text left", if (index % 2 == 0) 0f else 120f, (rect.left - origin.left).value, 0.5f)
            assertEquals("$text top", (index / 2) * 48f, (rect.top - origin.top).value, 0.5f)
            val label = composeRule.onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertEquals("$text label start", 48f, (label.left - rect.left).value, 0.5f)
        }
    }

    // COMP-175: no selectedIndex selects none.
    @Test
    fun noSelectedIndexSelectsNone() {
        showStates(selectedIndex = null)
        for (text in states) option(text).assertIsNotSelected()
        assertColorNear("no dot", colors.chip, option("All").captureNode().pixelAt(24.dp, 24.dp, density))
    }

    // COMP-022: one column is as wide as allowed and each option 48dp high.
    @Test
    fun everyOptionHasTheMinimumTouchTarget() {
        showStates()
        for (text in states) {
            option(text).assertTouchTargetAtLeast(48.dp)
            val rect = option(text).getUnclippedBoundsInRoot()
            assertEquals("$text width", 240f, (rect.right - rect.left).value, 0.5f)
        }
    }

    // COMP-176: a tap anywhere on an option, its label included, reports its index once; the
    // group draws only selectedIndex.
    @Test
    fun aTapOnAnOptionsLabelReportsItsIndexOnce() {
        val taps = mutableListOf<Int>()
        showStates(selectedIndex = 0, onSelect = { taps += it })
        composeRule.onNodeWithText("Complete", useUnmergedTree = true).performClick()
        option("Overdue").performTouchInput { click(Offset(220.dp.toPx(), 24.dp.toPx())) }
        assertEquals(listOf(2, 3), taps)
        option("All").assertIsSelected()
        option("Complete").assertIsNotSelected()
    }

    // COMP-176: the selected option reports its tap too, so a caller may clear the choice.
    @Test
    fun aTapOnTheSelectedOptionIsReported() {
        val taps = mutableListOf<Int>()
        showStates(selectedIndex = 1, onSelect = { taps += it })
        option("Due").performClick()
        assertEquals(listOf(1), taps)
    }

    // COMP-176, and the invariant that a value control reports only what the user did.
    @Test
    fun aCallerThatKeepsTheSelectionMovesItAndShowingItReportsNothing() {
        var selected by mutableStateOf<Int?>(0)
        val taps = mutableListOf<Int>()
        show { RadioGroup(states, selectedIndex = selected, onSelect = { taps += it; selected = it }) }
        assertEquals("showing the group reported a tap", emptyList<Int>(), taps)
        option("Skipped").performClick()
        option("Skipped").assertIsSelected()
        option("All").assertIsNotSelected()
        assertColorNear("dot", colors.onAccent, option("Skipped").captureNode().pixelAt(24.dp, 24.dp, density))
    }

    // COMP-176, COMP-023
    @Test
    fun aDisabledGroupIgnoresTapsAndDrawsAtTheDisabledOpacity() {
        val taps = mutableListOf<Int>()
        showStates(selectedIndex = 0, onSelect = { taps += it }, enabled = false)
        option("All").performClick()
        option("Due").performClick()
        assertEquals(emptyList<Int>(), taps)
        option("All").assertIsNotEnabled()
        val selected = option("All").captureNode()
        val fill = disabled(colors.accent, colors.bg)
        assertColorNear("selected circle", fill, selected.pixelAt(16.5.dp, 24.dp, density))
        assertColorNear("dot", disabled(colors.onAccent, fill), selected.pixelAt(24.dp, 24.dp, density))
        val unselected = option("Due").captureNode()
        // The outline is drawn over the circle's own fill, both at the disabled opacity.
        assertColorNear("outline", disabled(colors.dim, disabled(colors.chip, colors.bg)), unselected.pixelAt(15.dp, 24.dp, density))
        assertColorNear("fill", disabled(colors.chip, colors.bg), unselected.pixelAt(19.dp, 24.dp, density))
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("Due").color)
    }

    // COMP-177
    @Test
    fun theOptionsAreRadioButtonsInASelectableGroup() {
        showStates(selectedIndex = 2)
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertExists()
        for ((index, text) in states.withIndex()) {
            val config = option(text).fetchSemanticsNode().config
            assertEquals(text, Role.RadioButton, config[SemanticsProperties.Role])
            assertEquals(text, index == 2, config[SemanticsProperties.Selected])
            assertEquals(text, listOf(AnnotatedString(text)), config[SemanticsProperties.Text])
            option(text).assertIsEnabled()
        }
    }

    // COMP-177
    @Test
    fun noOptionsFails() = composeRule.assertFailsToCompose("options") {
        RadioGroup(options = emptyList(), selectedIndex = null, onSelect = {})
    }

    // COMP-177
    @Test
    fun aBlankOptionFails() = composeRule.assertFailsToCompose("option") {
        RadioGroup(options = listOf("All", " "), selectedIndex = null, onSelect = {})
    }

    // COMP-177
    @Test
    fun noColumnsFails() = composeRule.assertFailsToCompose("columns") {
        RadioGroup(options = states, selectedIndex = null, onSelect = {}, columns = 0)
    }

    // COMP-177
    @Test
    fun aSelectedIndexOutsideTheOptionsFails() = composeRule.assertFailsToCompose("selectedIndex") {
        RadioGroup(options = states, selectedIndex = states.size, onSelect = {})
    }
}
