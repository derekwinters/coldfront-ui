package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.style.TextAlign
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
 * COMP-042 (docs/spec/components.md): the structure sheet per brand and mode — a list layout, a
 * full-bleed layout and a form layout side by side — compared with docs/screenshots/components/structure/<brand>-<mode>.png by
 * `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1020dp-h720dp")
class StructureScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(brand: ColdfrontBrand, darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        val name = brand.name.lowercase()
        composeRule.setContent {
            ColdfrontTheme(brand, darkTheme = darkTheme) { StructureSheet("$name · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/structure/$name-$mode.png")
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
        const val TAG = "structure-sheet"
    }
}

@Composable
private fun StructureSheet(title: String, modifier: Modifier = Modifier) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Phone { ListScreen() }
            Phone { FullBleedScreen() }
            Phone { FormScreen() }
        }
    }
}

/** A 300 by 560dp screen, outlined in `line` so the layout's own `bg` shows where it ends. */
@Composable
private fun Phone(content: @Composable () -> Unit) {
    Box(Modifier.border(1.dp, ColdfrontTheme.colors.line).padding(1.dp).size(300.dp, 560.dp)) { content() }
}

@Composable
private fun ListScreen() {
    ListLayout(
        title = "Presets",
        back = ScreenHeaderBack("Back", onClick = {}),
        action = ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {}),
        bottomSlot = { FabIconButton(PlusIcon, "New preset", onClick = {}) },
    ) {
        item { StockListItem("Morning run", supportingText = "4 rounds · 15:30") }
        item { StockListItem("Hill sprints", supportingText = "8 rounds · 12:00") }
        item {
            StockListItem(
                "Sound",
                supportingText = "Beep at each change",
                trailingContent = { Toggle(checked = true, onCheckedChange = {}, contentDescription = "Sound") },
            )
        }
        item {
            StockListItem("Vibrate", trailingContent = { Toggle(checked = false, onCheckedChange = {}, contentDescription = "Vibrate") })
        }
        item { StockListItem("Weekly goal", trailingContent = { NumericText("3", NumericRole.Stat) }) }
        item { StockListItem("About") }
    }
}

/** A running countdown: one focal ring, a caption above it and the transport control below. */
@Composable
private fun FullBleedScreen() {
    val spacing = ColdfrontTheme.spacing
    FullBleedLayout {
        AppText("Round 2 of 4", Modifier.align(Alignment.TopCenter).padding(top = spacing.xxl), role = TextRole.Section)
        ProgressRing(fraction = 0.25f, modifier = Modifier.align(Alignment.Center)) {
            NumericText("0:45", NumericRole.Large)
        }
        TransportIconButton(
            PlayIcon,
            "Resume",
            onClick = {},
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = spacing.xxl),
        )
    }
}

@Composable
private fun FormScreen() {
    FormLayout(
        primaryActionText = "Get started",
        onPrimaryAction = {},
        headerTitle = "Welcome",
        headerAction = ScreenHeaderAction.TextAction("Skip", onClick = {}),
    ) {
        AppText("How many rounds?", role = TextRole.Title, textAlign = TextAlign.Center)
        AppText(
            "Pick a starting point. You can change it later.",
            modifier = Modifier.padding(vertical = ColdfrontTheme.spacing.sm),
            textAlign = TextAlign.Center,
        )
        CountStepper(4, onCountChange = {}, decrementDescription = "Fewer rounds", incrementDescription = "More rounds")
    }
}
