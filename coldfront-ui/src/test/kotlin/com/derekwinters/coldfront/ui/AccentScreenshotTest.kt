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
import androidx.compose.ui.graphics.toArgb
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
 * COLOR-081 (docs/spec/color.md): the accents sheet per mode, compared with
 * docs/screenshots/color/accents-<mode>.png by `verifyRoborazziDebug` (BUILD-012). One row per
 * accent, each drawn inside its own `ColdfrontTheme(accent, darkTheme)`: its name and value, and
 * the components that draw `accent` — a primary button, a FAB, a toggle, a checkbox, a selected
 * chip and a progress bar — so every accent is seen in every place it fills.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w600dp-h720dp")
class AccentScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { AccentsSheet("accents · $mode", darkTheme, Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/color/accents-$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "accents-sheet"
    }
}

@Composable
private fun AccentsSheet(title: String, darkTheme: Boolean, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.width(600.dp).background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        ColdfrontAccent.entries.forEach { accent ->
            ColdfrontTheme(accent, darkTheme = darkTheme) { AccentRow(accent) }
        }
    }
}

@Composable
private fun AccentRow(accent: ColdfrontAccent) {
    val spacing = ColdfrontTheme.spacing
    Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.width(88.dp)) {
            val default = if (accent == ColdfrontAccent.Default) " ·" else ""
            AppText(accent.name + default, role = TextRole.BodyStrong)
            AppText("#%06X".format(ColdfrontTheme.colors.accent.toArgb() and 0xFFFFFF), role = TextRole.Meta)
        }
        PrimaryButton("Start", onClick = {})
        FabIconButton(PlusIcon, "Add", onClick = {})
        Toggle(checked = true, onCheckedChange = {}, contentDescription = "On")
        Checkbox(checked = true, onCheckedChange = {}, contentDescription = "Done")
        ChoiceChips(listOf("On"), isSelected = { true }, onToggle = {}, modifier = Modifier.width(64.dp))
        ProgressBar(0.6f, Modifier.width(72.dp))
    }
}
