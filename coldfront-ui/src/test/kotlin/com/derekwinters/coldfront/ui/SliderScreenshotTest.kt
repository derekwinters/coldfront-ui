package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.LayoutDirection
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
 * COMP-286 (docs/spec/components.md): the slider sheet per mode, in the default accent, compared
 * with docs/screenshots/components/slider/<mode>.png by `verifyRoborazziDebug` (BUILD-012). The
 * phone is Road Trip's replay screen (`ReplayScreen`, ANDGAME-006) with its own text.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w900dp-h720dp")
class SliderScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { SliderSheet(mode, Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/slider/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "slider-sheet"
    }
}

@Composable
private fun SliderSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("REPLAY", role = TextRole.Section)
                Replay()
            }
            Column(Modifier.width(400.dp), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Labelled("FIRST, MIDDLE AND LAST") {
                    Slider(0, {}, 0..40, "Move")
                    Slider(20, {}, 0..40, "Move")
                    Slider(40, {}, 0..40, "Move")
                }
                Labelled("TWO VALUES") { Slider(1, {}, 0..1, "Move") }
                Labelled("RIGHT TO LEFT") {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Slider(12, {}, 0..40, "Move")
                    }
                }
                Labelled("IN A CARD") {
                    Card(Modifier.fillMaxWidth()) {
                        AppText("Chess vs Sam", role = TextRole.BodyStrong)
                        AppText("Move 30 of 40", role = TextRole.Meta)
                        Slider(30, {}, 0..40, "Move")
                    }
                }
            }
        }
    }
}

@Composable
private fun Labelled(label: String, content: @Composable () -> Unit) {
    AppText(label, role = TextRole.Section, modifier = Modifier.padding(top = ColdfrontTheme.spacing.sm))
    content()
}

@Composable
private fun Replay() {
    val spacing = ColdfrontTheme.spacing
    Box(Modifier.size(360.dp, 640.dp)) {
        FullBleedLayout {
            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                ScreenHeader("Chess replay", back = ScreenHeaderBack("Back") {})
                AppText("Move 12 of 40")
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(spacing.lg),
                    contentAlignment = Alignment.Center,
                ) {
                    // The board's place: Road Trip draws its own board here.
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(ColdfrontTheme.colors.chip, RoundedCornerShape(RADIUS_CARD.dp)),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    TransportIconButton(StepBackIcon, "Step back", onClick = {})
                    TransportIconButton(PlayIcon, "Play", onClick = {})
                    TransportIconButton(StepForwardIcon, "Step forward", onClick = {})
                }
                Slider(12, {}, 0..40, "Move", Modifier.padding(horizontal = spacing.lg, vertical = spacing.md))
            }
        }
    }
}

private val StepBackIcon: ImageVector = ImageVector.Builder("StepBack", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(6f, 6f); lineTo(8f, 6f); lineTo(8f, 18f); lineTo(6f, 18f); close()
        moveTo(9.5f, 12f); lineTo(18f, 6f); lineTo(18f, 18f); close()
    }
    .build()

private val StepForwardIcon: ImageVector = ImageVector.Builder("StepForward", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(6f, 6f); lineTo(14.5f, 12f); lineTo(6f, 18f); close()
        moveTo(16f, 6f); lineTo(18f, 6f); lineTo(18f, 18f); lineTo(16f, 18f); close()
    }
    .build()
