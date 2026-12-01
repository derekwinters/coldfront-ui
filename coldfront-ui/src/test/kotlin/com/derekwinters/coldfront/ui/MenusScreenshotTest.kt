package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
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
 * COMP-048 (docs/spec/components.md): the menus sheet per brand and mode, compared with
 * docs/screenshots/components/menus/<brand>-<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 * The menu panels are drawn in the sheet under what opens them ([MenuPanel], what the popup
 * holds), as the dialog's panels are (COMP-043).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1000dp-h800dp")
class MenusScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(brand: ColdfrontBrand, darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        val name = brand.name.lowercase()
        composeRule.setContent {
            ColdfrontTheme(brand, darkTheme = darkTheme) { MenusSheet("$name · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/menus/$name-$mode.png")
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
        const val TAG = "menus-sheet"
    }
}

/** A head and shoulders, for the avatar and the assignee filter. */
private val PersonIcon: ImageVector = ImageVector.Builder("Person", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(9f, 4f); lineTo(15f, 4f); lineTo(15f, 11f); lineTo(9f, 11f); close()
        moveTo(5f, 14f); lineTo(19f, 14f); lineTo(19f, 20f); lineTo(5f, 20f); close()
    }
    .build()

/** An arrow leaving a bracket, for Log out. */
private val LogoutIcon: ImageVector = ImageVector.Builder("Logout", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(4f, 4f); lineTo(12f, 4f); lineTo(12f, 6f); lineTo(6f, 6f); lineTo(6f, 18f); lineTo(12f, 18f)
        lineTo(12f, 20f); lineTo(4f, 20f); close()
        moveTo(9f, 11f); lineTo(16f, 11f); lineTo(16f, 7f); lineTo(21f, 12f); lineTo(16f, 17f); lineTo(16f, 13f)
        lineTo(9f, 13f); close()
    }
    .build()

/** A clock face's hands in a square, for the due-within filter. */
private val ClockIcon: ImageVector = ImageVector.Builder("Clock", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        moveTo(11f, 5f); lineTo(13f, 5f); lineTo(13f, 11f); lineTo(17f, 11f); lineTo(17f, 13f); lineTo(11f, 13f); close()
    }
    .build()

@Composable
private fun MenusSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xxl)) {
            // chores' user menu, under the avatar in the top bar.
            Column(Modifier.width(200.dp)) {
                AppText("OVERFLOW MENU", role = TextRole.Section)
                StatusIconButton(PersonIcon, contentDescription = "Account", onClick = {})
                MenuPanel {
                    AppText(
                        "Signed in as alex",
                        role = TextRole.Meta,
                        modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm),
                    )
                    HorizontalDivider()
                    DropdownMenuItem("Log out", onClick = {}, leadingIcon = LogoutIcon)
                }
            }
            // chores' chore-list filters, under their icon buttons.
            Column(Modifier.width(360.dp)) {
                AppText("FILTER MENUS", role = TextRole.Section)
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
                    Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                        Column {
                            StatusIconButton(PersonIcon, contentDescription = "Assignee", onClick = {})
                            MenuPanel {
                                DropdownMenuItem("Alex", onClick = {}, checked = true)
                                DropdownMenuItem("Sam", onClick = {}, checked = false)
                                DropdownMenuItem("Robin", onClick = {}, checked = true)
                            }
                        }
                        // The assignee menu with no assignees yet.
                        MenuPanel { DropdownMenuItem("No assignees", onClick = {}, enabled = false) }
                    }
                    Column {
                        StatusIconButton(ClockIcon, contentDescription = "Due within", onClick = {})
                        MenuPanel {
                            DropdownMenuItem("All", onClick = {}, checked = false)
                            DropdownMenuItem("Today", onClick = {}, checked = true)
                            DropdownMenuItem("Next 3 days", onClick = {}, checked = false)
                            DropdownMenuItem("Next 7 days", onClick = {}, checked = false)
                            DropdownMenuItem("Next 30 days", onClick = {}, checked = false)
                        }
                    }
                }
            }
            // chores' settings: the fields that choose a value.
            Column(Modifier.width(300.dp), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("SELECT FIELD", role = TextRole.Section)
                AppText("Timezone", role = TextRole.BodyStrong)
                SelectField(listOf("(UTC-06:00) America/Chicago"), 0, {}, "Timezone")
                AppText("Due time hour", role = TextRole.BodyStrong)
                Column {
                    SelectField(listOf("6:00 AM", "7:00 AM", "8:00 AM", "9:00 AM"), 1, {}, "Due time hour")
                    MenuPanel(width = 300.dp) {
                        SelectOptions(listOf("6:00 AM", "7:00 AM", "8:00 AM", "9:00 AM"), 1, onSelect = {})
                    }
                }
                AppText("Disabled while saving", role = TextRole.BodyStrong)
                SelectField(listOf("1 hour"), 0, {}, "Poll interval", enabled = false)
                Card(Modifier.fillMaxWidth()) {
                    AppText("Poll interval", role = TextRole.BodyStrong)
                    SelectField(listOf("15 minutes", "1 hour"), 1, {}, "Poll interval", Modifier.padding(top = spacing.sm))
                }
            }
        }
    }
}
