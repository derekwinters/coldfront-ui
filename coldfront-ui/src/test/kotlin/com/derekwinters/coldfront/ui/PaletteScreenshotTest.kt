package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
 * COLOR-082 (docs/spec/color.md): the palettes sheet, compared with
 * docs/screenshots/color/palettes.png by `verifyRoborazziDebug` (BUILD-012). One row per palette but
 * `System`, each drawn inside its own `ColdfrontTheme(palette = …)` in the default accent on its own
 * `bg`: its name and `bg`, and the components that show its surfaces, inks and accent — a primary and
 * a secondary button, a toggle, a checkbox, a selected and an unselected chip, a progress bar and a
 * card of `fg` and `dim` text.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h720dp")
class PaletteScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun palettes() {
        composeRule.setContent {
            ColdfrontTheme(darkTheme = true) { PalettesSheet(Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/color/palettes.png")
    }

    private companion object {
        const val TAG = "palettes-sheet"
    }
}

@Composable
private fun PalettesSheet(modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(modifier = modifier.width(900.dp).background(ColdfrontTheme.colors.bg).padding(vertical = spacing.lg)) {
        AppText("palettes", role = TextRole.Title, modifier = Modifier.padding(horizontal = spacing.lg))
        ColdfrontPalette.entries.filter { it != ColdfrontPalette.System }.forEach { palette ->
            ColdfrontTheme(palette = palette) { PaletteRow(palette) }
        }
    }
}

@Composable
private fun PaletteRow(palette: ColdfrontPalette) {
    val spacing = ColdfrontTheme.spacing
    val colors = ColdfrontTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth().background(colors.bg).padding(horizontal = spacing.lg, vertical = spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.width(88.dp)) {
            AppText(palette.displayName, role = TextRole.BodyStrong)
            AppText("#%06X".format(colors.bg.toArgb() and 0xFFFFFF), role = TextRole.Meta)
        }
        PrimaryButton("Start", onClick = {})
        SecondaryButton("Skip", onClick = {})
        Toggle(checked = true, onCheckedChange = {}, contentDescription = "On")
        Checkbox(checked = true, onCheckedChange = {}, contentDescription = "Done")
        ChoiceChips(listOf("On", "Off"), isSelected = { it == 0 }, onToggle = {}, modifier = Modifier.width(120.dp))
        ProgressBar(0.6f, Modifier.width(72.dp))
        Card(Modifier.width(132.dp)) {
            AppText("Card", role = TextRole.Body)
            AppText("Secondary", role = TextRole.Meta)
        }
    }
}
