package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
 * COMP-047 (docs/spec/components.md): the progress sheet per brand and mode, compared with
 * docs/screenshots/components/progress/<brand>-<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 * The clock is paused, so every spinner is drawn at its start, from 12 to 3 o'clock (COMP-194),
 * and the image is the same on every run.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w760dp-h560dp")
class ProgressScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(brand: ColdfrontBrand, darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        val name = brand.name.lowercase()
        composeRule.mainClock.autoAdvance = false
        composeRule.setContent {
            ColdfrontTheme(brand, darkTheme = darkTheme) { ProgressSheet("$name · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.mainClock.advanceTimeByFrame()
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/progress/$name-$mode.png")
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
        const val TAG = "progress-sheet"
    }
}

@Composable
private fun ProgressSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Column(Modifier.width(340.dp), verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                AppText("PROGRESS BAR", role = TextRole.Section)
                // Simple Stretch's goals for a day: met, partly met, not started.
                for ((goal, done, target) in listOf(
                    Triple("Neck roll", 2, 2),
                    Triple("Hamstring", 1, 3),
                    Triple("Calf raise", 0, 2),
                )) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AppText(goal, modifier = Modifier.weight(1f))
                            NumericText("$done/$target", role = NumericRole.Inline)
                        }
                        ProgressBar(done.toFloat() / target)
                    }
                }
                // chores' dashboard: a person's points towards their goals, in a card (COMP-192).
                Card(Modifier.fillMaxWidth()) {
                    AppText("Alex", role = TextRole.BodyStrong)
                    Row(Modifier.padding(top = spacing.sm), horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
                        for ((label, value, goal) in listOf(Triple("7 days", 42, 60), Triple("30 days", 120, 250))) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                AppText(label, role = TextRole.Meta)
                                NumericText("$value pts", role = NumericRole.Inline)
                                ProgressBar(value.toFloat() / goal)
                                AppText("Goal $goal", role = TextRole.Meta)
                            }
                        }
                    }
                }
            }
            Column(Modifier.width(340.dp), verticalArrangement = Arrangement.spacedBy(spacing.md)) {
                AppText("LOADING SPINNER", role = TextRole.Section)
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    // A screen's content area while it loads.
                    Box(Modifier.weight(1f).height(120.dp), contentAlignment = Alignment.Center) { LoadingSpinner() }
                    // The database gate: the spinner over a caption.
                    Column(
                        Modifier.weight(1f).height(120.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        LoadingSpinner()
                        AppText("Preparing the database…", role = TextRole.Meta, modifier = Modifier.padding(top = spacing.lg))
                    }
                }
                // An expanded chore row while an action runs: the spinner in place of its buttons.
                Card(Modifier.fillMaxWidth()) {
                    AppText("Water the plants", role = TextRole.BodyStrong)
                    AppText("Due today · Every 3 days", role = TextRole.Meta)
                    Row(Modifier.padding(top = spacing.sm)) { LoadingSpinner() }
                }
                // A form while it saves: the button disabled, the spinner beside it.
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    PrimaryButton("Save", onClick = {}, enabled = false)
                    LoadingSpinner()
                }
            }
        }
    }
}
