package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * `ChoiceChips` (docs/spec/components.md, COMP-070 to COMP-074, and COMP-022 to COMP-024), inside
 * a theme of [TestColors]. The chips are laid out 208dp wide, two to a row: with `spacing.sm`
 * between them each is 100dp wide.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChoiceChipsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private val levels = listOf("Low", "Some", "Active", "Very", "Max")

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.background(colors.bg).padding(16.dp)) { content() }
            }
        }
    }

    private fun chip(text: String) = composeRule.onNode(hasText(text) and hasClickAction())

    private fun showLevels(
        selected: Set<Int> = emptySet(),
        onToggle: (Int) -> Unit = {},
        multiSelect: Boolean = false,
        enabled: Boolean = true,
    ) = show {
        ChoiceChips(
            options = levels,
            isSelected = { it in selected },
            onToggle = onToggle,
            modifier = Modifier.width(208.dp).testTag("chips"),
            multiSelect = multiSelect,
            columns = 2,
            enabled = enabled,
        )
    }

    // COMP-070: equal widths, spacing.sm across and down, a short last row keeps the width.
    @Test
    fun chipsAreLaidOutInEqualColumnsSpacedBySmall() {
        showLevels()
        val origin = composeRule.onNodeWithTag("chips").fetchSemanticsNode().boundsInRoot
        val bounds = levels.map { chip(it).fetchSemanticsNode().boundsInRoot.translate(-origin.left, -origin.top) }
        for ((index, rect) in bounds.withIndex()) {
            assertEquals("${levels[index]} width", 100f, rect.width / density, 1f)
            assertEquals("${levels[index]} height", 48f, rect.height / density, 1f)
            assertEquals("${levels[index]} left", if (index % 2 == 0) 0f else 108f, rect.left / density, 1f)
            assertEquals("${levels[index]} top", (index / 2) * 56f, rect.top / density, 1f)
        }
    }

    // COMP-070, COMP-071: a selected chip fills its 48dp target with accent and rounded corners;
    // its label is BodyStrong in onAccent.
    @Test
    fun aSelectedChipIsAccentWithAnOnAccentBodyStrongLabel() {
        showLevels(selected = setOf(1))
        val image = chip("Some").captureNode()
        assertColorNear("fill", colors.accent, image.pixelAt(3.dp, 24.dp, density))
        assertEquals("drawn height", 48f, image.drawnHeightPx(6.dp, colors.bg, density) / density, 1.5f)
        assertColorNear("rounded corner", colors.bg, image.pixelAt(0.dp, 0.dp, density))
        val style = composeRule.textStyleOf("Some")
        assertEquals(colors.onAccent, style.color)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontWeight, style.fontWeight)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontSize, style.fontSize)
    }

    // COMP-071
    @Test
    fun anUnselectedChipIsChipWithAnFgBodyLabel() {
        showLevels(selected = setOf(1))
        assertColorNear("fill", colors.chip, chip("Low").captureNode().pixelAt(3.dp, 24.dp, density))
        val style = composeRule.textStyleOf("Low")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, style.fontWeight)
    }

    // COMP-072: a tap reports the index once, and the chips draw only isSelected.
    @Test
    fun aTapReportsTheIndexOnceAndChangesNothingItself() {
        val taps = mutableListOf<Int>()
        showLevels(selected = setOf(0), onToggle = { taps += it })
        chip("Active").performClick()
        chip("Low").performClick()
        assertEquals(listOf(2, 0), taps)
        chip("Low").assertIsSelected()
        chip("Active").assertIsNotSelected()
    }

    // COMP-072, and the invariant that a value control reports only what the user did.
    @Test
    fun aCallerThatKeepsTheSelectionMovesItAndShowingItReportsNothing() {
        val selected = mutableStateListOf(0)
        val taps = mutableListOf<Int>()
        show {
            ChoiceChips(
                options = levels,
                isSelected = { it in selected },
                onToggle = { taps += it; selected.clear(); selected += it },
            )
        }
        assertEquals("showing the chips reported a tap", emptyList<Int>(), taps)
        chip("Very").performClick()
        chip("Very").assertIsSelected()
        chip("Low").assertIsNotSelected()
    }

    // COMP-072, COMP-023
    @Test
    fun aDisabledGroupIgnoresTapsAndDrawsAtTheDisabledOpacity() {
        val taps = mutableListOf<Int>()
        showLevels(selected = setOf(0), onToggle = { taps += it }, enabled = false)
        chip("Low").performClick()
        chip("Some").performClick()
        assertEquals(emptyList<Int>(), taps)
        chip("Low").assertIsNotEnabled()
        assertColorNear("selected", disabled(colors.accent, colors.bg), chip("Low").captureNode().pixelAt(3.dp, 24.dp, density))
        assertColorNear("unselected", disabled(colors.chip, colors.bg), chip("Some").captureNode().pixelAt(3.dp, 24.dp, density))
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("Some").color)
    }

    // COMP-073: single choice is a selectable group of radio buttons.
    @Test
    fun singleChoiceChipsAreRadioButtonsInASelectableGroup() {
        showLevels(selected = setOf(2))
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertExists()
        for ((index, text) in levels.withIndex()) {
            val config = chip(text).fetchSemanticsNode().config
            assertEquals(text, Role.RadioButton, config[SemanticsProperties.Role])
            assertEquals(text, index == 2, config[SemanticsProperties.Selected])
        }
    }

    // COMP-073: several choices are checkboxes with their toggleable state.
    @Test
    fun multiChoiceChipsAreCheckboxes() {
        showLevels(selected = setOf(0, 3), multiSelect = true)
        composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup)).assertDoesNotExist()
        for ((index, text) in levels.withIndex()) {
            val config = chip(text).fetchSemanticsNode().config
            assertEquals(text, Role.Checkbox, config[SemanticsProperties.Role])
            val expected = if (index == 0 || index == 3) ToggleableState.On else ToggleableState.Off
            assertEquals(text, expected, config[SemanticsProperties.ToggleableState])
        }
    }

    // COMP-073: a checkbox chip reports its index too.
    @Test
    fun aMultiChoiceTapReportsTheIndex() {
        val taps = mutableListOf<Int>()
        showLevels(selected = setOf(0), onToggle = { taps += it }, multiSelect = true)
        chip("Low").performClick()
        chip("Max").performClick()
        assertEquals(listOf(0, 4), taps)
    }

    // COMP-074: a description replaces the label for accessibility.
    @Test
    fun descriptionsReplaceTheLabels() {
        val days = listOf("M", "T", "W")
        show {
            ChoiceChips(
                options = days,
                isSelected = { false },
                onToggle = {},
                multiSelect = true,
                descriptions = listOf("Monday", "Tuesday", "Wednesday"),
            )
        }
        for (name in listOf("Monday", "Tuesday", "Wednesday")) {
            val config = composeRule.onNode(hasContentDescription(name) and hasClickAction()).fetchSemanticsNode().config
            assertEquals(listOf(name), config[SemanticsProperties.ContentDescription])
            assertNull("$name also reads its short label", config.getOrNull(SemanticsProperties.Text))
        }
    }

    // COMP-074
    @Test
    fun noOptionsFails() = composeRule.assertFailsToCompose("options") {
        ChoiceChips(options = emptyList(), isSelected = { false }, onToggle = {})
    }

    // COMP-074
    @Test
    fun noColumnsFails() = composeRule.assertFailsToCompose("columns") {
        ChoiceChips(options = levels, isSelected = { false }, onToggle = {}, columns = 0)
    }

    // COMP-074
    @Test
    fun descriptionsOfAnotherLengthFail() = composeRule.assertFailsToCompose("descriptions") {
        ChoiceChips(options = levels, isSelected = { false }, onToggle = {}, descriptions = listOf("One"))
    }

    // COMP-022, COMP-070: four to a 240dp row leaves each chip 54dp wide; every one is 48dp high.
    @Test
    fun everyChipHasTheMinimumTouchTarget() {
        show {
            ChoiceChips(
                options = listOf("A", "B", "C", "D", "E", "F", "G"),
                isSelected = { it == 0 },
                onToggle = {},
                modifier = Modifier.width(240.dp),
                columns = 4,
            )
        }
        for (text in listOf("A", "B", "C", "D", "E", "F", "G")) chip(text).assertTouchTargetAtLeast(48.dp)
    }
}
