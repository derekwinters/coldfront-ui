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
 * COMP-287 (docs/spec/components.md): the slider palettes sheet — every palette but `System`, a slider
 * on `bg` and one in a card, on `chip` — and the slider accents sheet per mode, the same two sliders
 * in every accent, which colours the thumb and the track up to it. Compared with
 * docs/screenshots/components/slider/palettes.png and accents-<mode>.png.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1000dp-h900dp")
class SliderPaletteScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(name: String, content: @Composable (Modifier) -> Unit) {
        composeRule.setContent { content(Modifier.testTag(TAG)) }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/slider/$name.png")
    }

    @Test
    fun palettes() = capture("palettes") { modifier ->
        ColdfrontTheme(darkTheme = true) {
            SheetColumn("slider in every palette", modifier.width(900.dp)) {
                ColdfrontPalette.entries.filter { it != ColdfrontPalette.System }.forEach { palette ->
                    ColdfrontTheme(palette = palette) { SheetRow(palette.displayName) { TwoSliders() } }
                }
            }
        }
    }

    @Test fun accentsDark() = accents(darkTheme = true)

    @Test fun accentsLight() = accents(darkTheme = false)

    private fun accents(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        capture("accents-$mode") { modifier ->
            ColdfrontTheme(darkTheme = darkTheme) {
                SheetColumn("slider in every accent, $mode", modifier.width(900.dp)) {
                    ColdfrontAccent.entries.forEach { accent ->
                        ColdfrontTheme(accent = accent, darkTheme = darkTheme) {
                            val name = if (accent == ColdfrontAccent.Default) "${accent.name} (default)" else accent.name
                            SheetRow(name) { TwoSliders() }
                        }
                    }
                }
            }
        }
    }

    private companion object {
        const val TAG = "slider-palette-sheet"
    }
}

@Composable
private fun TwoSliders() {
    Slider(value = 12, onValueChange = {}, range = 0..40, contentDescription = "Move", modifier = Modifier.width(300.dp))
    Card(Modifier.width(300.dp)) {
        Slider(value = 30, onValueChange = {}, range = 0..40, contentDescription = "Move")
    }
}

@Composable
private fun SheetColumn(title: String, modifier: Modifier, content: @Composable () -> Unit) {
    val spacing = ColdfrontTheme.spacing
    Column(modifier.background(ColdfrontTheme.colors.bg).padding(vertical = spacing.lg)) {
        AppText(title, role = TextRole.Title, modifier = Modifier.padding(horizontal = spacing.lg))
        content()
    }
}

@Composable
private fun SheetRow(name: String, content: @Composable () -> Unit) {
    val spacing = ColdfrontTheme.spacing
    Row(
        modifier = Modifier.fillMaxWidth().background(ColdfrontTheme.colors.bg).padding(horizontal = spacing.lg, vertical = spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(spacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppText(name, role = TextRole.BodyStrong, modifier = Modifier.width(140.dp))
        content()
    }
}
