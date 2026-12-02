package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.roborazziSystemPropertyOutputDirectory
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * COMP-041 (docs/spec/components.md): the inputs sheet per mode, in the default accent, compared with
 * docs/screenshots/components/inputs/<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1280dp")
class InputsScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { InputsSheet("$mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/inputs/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "inputs-sheet"
    }
}

@Composable
private fun InputsSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.width(360.dp).background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        for (enabled in listOf(true, false)) {
            AppText(if (enabled) "ENABLED" else "DISABLED", role = TextRole.Section)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Toggle(checked = true, onCheckedChange = {}, contentDescription = "On", enabled = enabled)
                Toggle(checked = false, onCheckedChange = {}, contentDescription = "Off", enabled = enabled)
                CountStepper(4, {}, "Fewer", "More", enabled = enabled)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                ValueStepper("08:30", {}, {}, "Earlier", "Later", decrementEnabled = enabled, incrementEnabled = false)
                CountStepper(1, {}, "Fewer", "More", enabled = enabled)
            }
            ChoiceChips(
                options = listOf("Sedentary", "Light", "Active", "Very active"),
                isSelected = { it == 1 },
                onToggle = {},
                columns = 2,
                enabled = enabled,
            )
            ChoiceChips(
                options = listOf("M", "T", "W", "T", "F", "S", "S"),
                isSelected = { it in setOf(0, 2, 4) },
                onToggle = {},
                multiSelect = true,
                columns = 7,
                descriptions = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"),
                enabled = enabled,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    NumberField(value = "70", onValueChange = {}, contentDescription = "Weight", suffix = "kg", enabled = enabled)
                    NumberField(value = "", onValueChange = {}, contentDescription = "Glass", enabled = enabled)
                }
                DurationScrollPicker(1, 30, { _, _ -> }, "Minutes", "Seconds", enabled = enabled)
            }
            TextField(value = "Morning stretch", onValueChange = {}, contentDescription = "Name", enabled = enabled)
            TextField(
                value = "",
                onValueChange = {},
                contentDescription = "Instructions",
                placeholder = "Instructions (optional)",
                enabled = enabled,
                singleLine = false,
                minLines = 2,
            )
        }
    }
}
