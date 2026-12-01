package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
 * TYPE-050 (docs/spec/typography.md): the type specimen in dark and light, compared with
 * docs/screenshots/typography/specimen-<mode>.png by `verifyRoborazziDebug` (BUILD-012). One brand
 * (Interval): typography takes only `fg` and `dim` from the brand, and every brand's are on its
 * swatch sheet (COLOR-080).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class TypeSpecimenScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(ColdfrontBrand.Interval, darkTheme = darkTheme) { TypeSpecimen(Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/typography/specimen-$mode.png")
    }

    @Test fun specimenDark() = capture(darkTheme = true)

    @Test fun specimenLight() = capture(darkTheme = false)

    private companion object {
        const val TAG = "type-specimen"
    }
}

@Composable
private fun TypeSpecimen(modifier: Modifier = Modifier) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.width(360.dp).background(colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText("Title · 20/28 bold", role = TextRole.Title)
        AppText("Body · 16/24", role = TextRole.Body)
        AppText("BodyStrong · 16/24 bold", role = TextRole.BodyStrong)
        AppText("Meta · 13/18", role = TextRole.Meta)
        AppText("SECTION · 13/18 BOLD, SPACED", role = TextRole.Section)
        Numeric("1,470", NumericRole.Large, "Large · 64/72")
        Numeric("12:45", NumericRole.Stat, "Stat · 20/28")
        Numeric("250 ml", NumericRole.Inline, "Inline · 16/24")
        AppText("Tabular figures", role = TextRole.Section)
        Column(horizontalAlignment = Alignment.End) {
            NumericText("111.1", NumericRole.Stat)
            NumericText("888.8", NumericRole.Stat)
        }
        AppText("Material", role = TextRole.Section)
        AppText("AppText Body", role = TextRole.Body)
        Text("Material Text, bodyLarge", color = MaterialTheme.colorScheme.onBackground)
    }
}

@Composable
private fun Numeric(value: String, role: NumericRole, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        NumericText(value, role, Modifier.padding(end = ColdfrontTheme.spacing.md))
        AppText(label, role = TextRole.Meta)
    }
}
