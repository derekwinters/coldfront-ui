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
 * COMP-043 (docs/spec/components.md): the feedback sheet per brand and mode — three dialog panels,
 * the third holding a field, chips and a stepper (COMP-136), an undo bar and two progress rings — compared with
 * docs/screenshots/components/feedback/<brand>-<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w720dp-h1000dp")
class FeedbackScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(brand: ColdfrontBrand, darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        val name = brand.name.lowercase()
        composeRule.setContent {
            ColdfrontTheme(brand, darkTheme = darkTheme) { FeedbackSheet("$name · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/feedback/$name-$mode.png")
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
        const val TAG = "feedback-sheet"
    }
}

@Composable
private fun FeedbackSheet(title: String, modifier: Modifier = Modifier) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Column(Modifier.width(340.dp), verticalArrangement = Arrangement.spacedBy(spacing.lg)) {
                DialogPanel(
                    title = "Reset goal?",
                    confirmText = "Reset",
                    onConfirm = {},
                    onCancel = {},
                    text = "Your daily goal goes back to the recommended amount.",
                    cancelText = "Cancel",
                )
                DialogPanel(
                    title = "Delete preset?",
                    confirmText = "Delete",
                    onConfirm = {},
                    onCancel = {},
                    text = "This can't be undone.",
                    cancelText = "Cancel",
                    isConfirmDestructive = true,
                )
                DialogPanel(
                    title = "Custom amount",
                    confirmText = "Add",
                    onConfirm = {},
                    onCancel = {},
                    // Over the 5,000 ml the app allows, so Add is disabled. Every input in it rests
                    // on bg, not on the panel's chip (COMP-136).
                    content = {
                        Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            TextField("Evening glass", onValueChange = {}, contentDescription = "Label")
                            NumberField("9999", onValueChange = {}, contentDescription = "Amount", suffix = "ml")
                            ChoiceChips(listOf("ml", "oz"), isSelected = { it == 0 }, onToggle = {})
                            CountStepper(
                                count = 2,
                                onCountChange = {},
                                decrementDescription = "Fewer servings",
                                incrementDescription = "More servings",
                            )
                        }
                    },
                    cancelText = "Cancel",
                    confirmEnabled = false,
                )
            }
            Column(
                Modifier.width(300.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(spacing.lg),
            ) {
                UndoBar(message = "Removed 250 ml", actionLabel = "Undo", onAction = {})
                ProgressRing(fraction = 0.6f) { RingContent() }
                ProgressRing(fraction = 0.6f, outerFraction = 4f / 12, outerTicks = List(12) { it / 12f }) {
                    RingContent()
                }
            }
        }
    }
}

@Composable
private fun RingContent() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        NumericText("1,470", NumericRole.Stat)
        AppText("of 2,450 ml", role = TextRole.Meta)
    }
}
