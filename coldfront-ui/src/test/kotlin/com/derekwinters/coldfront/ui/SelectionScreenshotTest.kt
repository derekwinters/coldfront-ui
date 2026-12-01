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
 * COMP-045 (docs/spec/components.md): the selection sheet per brand and mode, compared with
 * docs/screenshots/components/selection/<brand>-<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w760dp-h1000dp")
class SelectionScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(brand: ColdfrontBrand, darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        val name = brand.name.lowercase()
        composeRule.setContent {
            ColdfrontTheme(brand, darkTheme = darkTheme) { SelectionSheet("$name · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/selection/$name-$mode.png")
    }

    @Test fun intervalDark() = capture(ColdfrontBrand.Interval, darkTheme = true)

    @Test fun intervalLight() = capture(ColdfrontBrand.Interval, darkTheme = false)

    @Test fun waterDark() = capture(ColdfrontBrand.Water, darkTheme = true)

    @Test fun waterLight() = capture(ColdfrontBrand.Water, darkTheme = false)

    @Test fun stretchDark() = capture(ColdfrontBrand.Stretch, darkTheme = true)

    @Test fun stretchLight() = capture(ColdfrontBrand.Stretch, darkTheme = false)

    @Test fun choresDark() = capture(ColdfrontBrand.Chores, darkTheme = true)

    @Test fun choresLight() = capture(ColdfrontBrand.Chores, darkTheme = false)

    @Test fun vocabularyDark() = capture(ColdfrontBrand.Vocabulary, darkTheme = true)

    @Test fun vocabularyLight() = capture(ColdfrontBrand.Vocabulary, darkTheme = false)

    private companion object {
        const val TAG = "selection-sheet"
    }
}

@Composable
private fun SelectionSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Column(Modifier.width(380.dp), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                for (enabled in listOf(true, false)) {
                    AppText(if (enabled) "ENABLED" else "DISABLED", role = TextRole.Section)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = true, onCheckedChange = {}, contentDescription = "Checked", enabled = enabled)
                        Checkbox(checked = false, onCheckedChange = {}, contentDescription = "Unchecked", enabled = enabled)
                    }
                    CheckboxRow(checked = true, onCheckedChange = {}, label = "Every other week", enabled = enabled)
                    CheckboxRow(
                        checked = false,
                        onCheckedChange = {},
                        label = "Require authentication for every device on this network",
                        enabled = enabled,
                    )
                    RadioGroup(
                        options = listOf("Rotating", "Fixed", "Open", "Weekly", "Interval"),
                        selectedIndex = 1,
                        onSelect = {},
                        columns = 3,
                        enabled = enabled,
                    )
                    RadioGroup(options = listOf("Skip", "Delay"), selectedIndex = null, onSelect = {}, columns = 2, enabled = enabled)
                }
            }
            DialogPanel(
                title = "Filters",
                confirmText = "Apply",
                onConfirm = {},
                onCancel = {},
                modifier = Modifier.width(320.dp),
                // Every input in it rests on bg, not on the panel's chip (COMP-136).
                content = {
                    Column {
                        AppText("Assignee", role = TextRole.Section)
                        CheckboxRow(checked = true, onCheckedChange = {}, label = "Alex")
                        CheckboxRow(checked = false, onCheckedChange = {}, label = "Sam")
                        AppText("Due within", role = TextRole.Section)
                        RadioGroup(
                            options = listOf("Any time", "Today", "The next 3 days", "The next 7 days"),
                            selectedIndex = 2,
                            onSelect = {},
                        )
                    }
                },
                cancelText = "Clear filters",
            )
        }
    }
}
