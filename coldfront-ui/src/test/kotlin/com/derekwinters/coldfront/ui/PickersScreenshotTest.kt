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
import java.time.LocalDate
import java.time.LocalTime

/**
 * COMP-248 (docs/spec/components.md): the pickers sheet per brand and mode — date and time pickers
 * on `bg`, enabled and disabled, and Simple Stretch's two picker dialogs drawn as panels — compared
 * with docs/screenshots/components/pickers/<brand>-<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rUS-w720dp-h1000dp")
class PickersScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(brand: ColdfrontBrand, darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        val name = brand.name.lowercase()
        composeRule.setContent {
            ColdfrontTheme(brand, darkTheme = darkTheme) { PickersSheet("$name · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/pickers/$name-$mode.png")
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
        const val TAG = "pickers-sheet"
    }
}

private val SheetDate: LocalDate = LocalDate.of(2026, 12, 8)

@Composable
private fun PickersSheet(title: String, modifier: Modifier = Modifier) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Column(
                Modifier.width(300.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.lg),
            ) {
                for (enabled in listOf(true, false)) {
                    DatePicker(SheetDate, {}, "Day", "Month", "Year", enabled = enabled)
                    TimePicker(LocalTime.of(19, 30), {}, "Hour", "Minute", "AM or PM", is24Hour = false, enabled = enabled)
                    TimePicker(LocalTime.of(7, 5), {}, "Hour", "Minute", "AM or PM", is24Hour = true, enabled = enabled)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
                // SkipDaysScreen: today and later only.
                DialogPanel(
                    title = "Skip a day",
                    confirmText = "Skip",
                    onConfirm = {},
                    onCancel = {},
                    cancelText = "Cancel",
                    content = {
                        DatePicker(
                            SheetDate, {}, "Day", "Month", "Year",
                            range = SheetDate..LocalDate.of(2100, 12, 31),
                        )
                    },
                )
                // ScheduleEditScreen's reminder time.
                DialogPanel(
                    title = "Reminder time",
                    confirmText = "OK",
                    onConfirm = {},
                    onCancel = {},
                    cancelText = "Cancel",
                    content = { TimePicker(LocalTime.of(10, 0), {}, "Hour", "Minute", "AM or PM", is24Hour = false) },
                )
            }
        }
    }
}
