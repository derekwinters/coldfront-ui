package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
 * COMP-040 (docs/spec/components.md): the buttons sheet per mode, in the default accent, compared with
 * docs/screenshots/components/buttons/<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class ButtonsScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { ButtonsSheet("$mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/buttons/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "buttons-sheet"
    }
}

@Composable
private fun ButtonsSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.width(360.dp).background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        for (enabled in listOf(true, false)) {
            AppText(if (enabled) "ENABLED" else "DISABLED", role = TextRole.Section)
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                PrimaryButton("Start", onClick = {}, enabled = enabled)
                SecondaryButton("+ Add", onClick = {}, enabled = enabled)
                DestructiveButton("Delete", onClick = {}, enabled = enabled)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton("Clear filters", onClick = {}, enabled = enabled)
                Box(Modifier.clip(RoundedCornerShape(RADIUS_DIALOG.dp)).background(ColdfrontTheme.colors.chip).padding(spacing.sm)) {
                    TextButton("View log", onClick = {}, enabled = enabled)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatusIconButton(BarsIcon, "Settings", onClick = {}, enabled = enabled)
                TransportIconButton(PlayIcon, "Resume", onClick = {}, enabled = enabled)
                FabIconButton(PlusIcon, "Add", onClick = {}, enabled = enabled)
            }
        }
    }
}
