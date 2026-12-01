package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.roborazziSystemPropertyOutputDirectory
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/**
 * TOK-020 (docs/spec/tokens.md): the spacing scale specimen, compared with
 * docs/screenshots/tokens/spacing-scale.png by `verifyRoborazziDebug` (BUILD-012).
 *
 * The specimen reads the scale from [LocalSpacing], as a component would, and draws in fixed
 * neutral colours: colour roles and themes arrive with ColdfrontTheme (#5), and a spacing bar
 * looks the same in every theme.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SpacingScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    @Test
    fun spacingScale() {
        composeRule.setContent { SpacingScaleSpecimen(Modifier.testTag(TAG)) }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/tokens/spacing-scale.png")
    }

    private companion object {
        const val TAG = "spacing-scale"
    }
}

/** One row per step: its name, a bar as wide as the step, and its value. */
@Composable
private fun SpacingScaleSpecimen(modifier: Modifier = Modifier) {
    val spacing = LocalSpacing.current
    val steps = listOf(
        "xs" to spacing.xs,
        "sm" to spacing.sm,
        "md" to spacing.md,
        "lg" to spacing.lg,
        "xl" to spacing.xl,
        "xxl" to spacing.xxl,
    )
    Column(
        modifier = modifier.background(Paper).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        steps.forEach { (name, step) -> SpecimenRow(name, step) }
    }
}

@Composable
private fun SpecimenRow(name: String, step: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BasicText(name, Modifier.width(48.dp), style = Label)
        // The bar is drawn four times the step's width so the 4dp differences are legible; its
        // height is the step itself, at true size.
        Box(Modifier.width(48.dp)) {
            Box(Modifier.width(step).height(step).background(Ink))
        }
        Box(Modifier.width(step * 4).height(12.dp).background(Ink))
        BasicText("${step.value.toInt()}dp", Modifier.padding(start = LocalSpacing.current.sm), style = Label)
    }
}

private val Paper = Color(0xFFFFFFFF)
private val Ink = Color(0xFF1F2933)
private val Label = TextStyle(color = Ink, fontSize = 14.sp)
