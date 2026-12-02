package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.unit.Dp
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
 * COMP-044 (docs/spec/components.md): the progress-ring arcs sheet per mode, in the default accent — one ring
 * for each `ArcRole` (COMP-154), as Interval Trainer's running screen shows its phases — compared
 * with docs/screenshots/components/progress-ring/<mode>.png by `verifyRoborazziDebug`
 * (BUILD-012); and, for interval, the same sheet with each ring at Interval Trainer's 176dp
 * (COMP-156), as interval-176-<mode>.png.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w760dp-h400dp")
class ProgressRingScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean, ringSize: Dp? = null) {
        val mode = if (darkTheme) "dark" else "light"
        val file = ringSize?.let { "${it.value.toInt()}-$mode" } ?: mode
        val title = mode + (ringSize?.let { " · ${it.value.toInt()}dp" }.orEmpty())
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { ArcsSheet(title, ringSize, Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/progress-ring/$file.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    @Test fun dark176() = capture(darkTheme = true, ringSize = 176.dp)

    @Test fun light176() = capture(darkTheme = false, ringSize = 176.dp)

    private companion object {
        const val TAG = "progress-ring-sheet"
    }
}

@Composable
private fun ArcsSheet(title: String, ringSize: Dp?, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            val ring = ringSize?.let { Modifier.size(it) } ?: Modifier
            Phase(ArcRole.Accent, 0.7f, "Work", "0:32", "0:45", ring)
            Phase(ArcRole.Recovery, 0.45f, "Recovery", "0:41", "1:30", ring)
            Phase(ArcRole.Neutral, 0.2f, "Cool-down", "1:00", "5:00", ring)
        }
    }
}

@Composable
private fun Phase(arcRole: ArcRole, fraction: Float, phase: String, remaining: String, of: String, modifier: Modifier) {
    ProgressRing(fraction = fraction, modifier = modifier, arcRole = arcRole) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppText(phase, role = TextRole.BodyStrong)
            NumericText(remaining, NumericRole.Stat)
            AppText("of $of", role = TextRole.Meta)
        }
    }
}
