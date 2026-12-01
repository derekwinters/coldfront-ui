package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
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
 * COMP-046 (docs/spec/components.md): the surfaces sheet per brand and mode, compared with
 * docs/screenshots/components/surfaces/<brand>-<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w760dp-h1000dp")
class SurfacesScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(brand: ColdfrontBrand, darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        val name = brand.name.lowercase()
        composeRule.setContent {
            ColdfrontTheme(brand, darkTheme = darkTheme) { SurfacesSheet("$name · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/surfaces/$name-$mode.png")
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
        const val TAG = "surfaces-sheet"
    }
}

@Composable
private fun SurfacesSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            // Simple Stretch's settings and goals lists: a divider under each row.
            Column(Modifier.width(340.dp)) {
                AppText("DIVIDERS", role = TextRole.Section)
                StockListItem("My stretches", supportingText = "Add, rename or remove stretches")
                HorizontalDivider()
                StockListItem("Neck roll", trailingContent = { NumericText("0:30", role = NumericRole.Inline) })
                HorizontalDivider()
                StockListItem("Hamstring", trailingContent = { NumericText("1:00", role = NumericRole.Inline) })
                HorizontalDivider()
                // chores' settings sections: the caller pads the divider.
                HorizontalDivider(Modifier.padding(vertical = spacing.lg))
                AppText("Timezone", role = TextRole.BodyStrong, modifier = Modifier.padding(horizontal = spacing.lg))
            }
            Column(Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("CARDS", role = TextRole.Section)
                // Stretch's trends stats, side by side.
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    for ((label, value, detail) in listOf(
                        Triple("Today", "80%", "4 of 5 stretches"),
                        Triple("Streak", "12 days", "all goals met"),
                    )) {
                        Card(Modifier.weight(1f)) {
                            AppText(label, role = TextRole.Meta)
                            NumericText(value, role = NumericRole.Stat)
                            AppText(detail, role = TextRole.Meta)
                        }
                    }
                }
                // chores' dashboard: a person, the whole card opens their detail.
                Card(Modifier.fillMaxWidth(), onClick = {}) {
                    AppText("Alex", role = TextRole.BodyStrong)
                    AppText("3 due · 1 overdue", role = TextRole.Meta)
                }
                // chores' expanded chore row: a divider above the details.
                Card(Modifier.fillMaxWidth()) {
                    AppText("Water the plants", role = TextRole.BodyStrong)
                    HorizontalDivider(Modifier.padding(vertical = spacing.sm))
                    AppText("Status: due · Every 3 days", role = TextRole.Meta)
                }
                // Inputs in a card rest on bg (COMP-184).
                Card(Modifier.fillMaxWidth()) {
                    StockListItem("Reminders", trailingContent = {
                        Toggle(checked = false, onCheckedChange = {}, contentDescription = "Reminders")
                    })
                    CountStepper(3, onCountChange = {}, decrementDescription = "Fewer", incrementDescription = "More")
                }
            }
        }
    }
}
