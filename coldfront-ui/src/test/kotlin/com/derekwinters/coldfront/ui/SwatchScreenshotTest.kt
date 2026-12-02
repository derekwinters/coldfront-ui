package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
 * COLOR-080 (docs/spec/color.md): a swatch sheet of the theme per mode, in the default accent,
 * compared with docs/screenshots/color/<mode>.png by `verifyRoborazziDebug` (BUILD-012). The sheet
 * is drawn inside `ColdfrontTheme(darkTheme = …)` and reads every colour from
 * `ColdfrontTheme.colors`, as a component would. Each swatch is outlined in `dim`, so a swatch the
 * colour of the background still shows.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Robolectric's default window is 470dp high, shorter than a sheet of fourteen roles.
@Config(qualifiers = "w360dp-h720dp")
class SwatchScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { SwatchSheet("theme · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG).captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/color/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "swatch-sheet"
    }
}

/** The sheet: a title, a primary-button sample, and one row per role. */
@Composable
private fun SwatchSheet(title: String, modifier: Modifier = Modifier) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    val roles = listOf(
        "bg" to colors.bg, "fg" to colors.fg, "dim" to colors.dim, "line" to colors.line,
        "chip" to colors.chip, "accent" to colors.accent, "onAccent" to colors.onAccent,
        "recovery" to colors.recovery, "neutral" to colors.neutral,
        "destructive" to colors.destructive, "ideal" to colors.ideal, "success" to colors.success,
        "warning" to colors.warning, "points" to colors.points,
    )
    Column(
        modifier = modifier.width(360.dp).background(colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        BasicText(title, style = TextStyle(color = colors.fg, fontSize = 18.sp, fontWeight = FontWeight.Bold))
        Box(
            Modifier.background(colors.accent, RoundedCornerShape(spacing.sm))
                .padding(horizontal = spacing.lg, vertical = spacing.md),
        ) {
            BasicText("Primary action", style = TextStyle(color = colors.onAccent, fontSize = 16.sp, fontWeight = FontWeight.Bold))
        }
        roles.forEach { (name, color) -> SwatchRow(name, color, colors) }
    }
}

@Composable
private fun SwatchRow(name: String, color: Color, colors: ColdfrontColors) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(28.dp)
                .background(color, RoundedCornerShape(6.dp))
                .border(1.dp, colors.dim, RoundedCornerShape(6.dp)),
        )
        BasicText(
            name,
            Modifier.padding(start = ColdfrontTheme.spacing.md).width(120.dp),
            style = TextStyle(color = colors.fg, fontSize = 14.sp),
        )
        BasicText(
            "#%06X".format(color.toArgb() and 0xFFFFFF),
            style = TextStyle(color = colors.dim, fontSize = 14.sp),
        )
    }
}
