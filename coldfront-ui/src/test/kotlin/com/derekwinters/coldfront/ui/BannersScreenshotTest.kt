package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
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
 * COMP-255 (docs/spec/components.md): the banners sheet per mode, in the default accent, compared
 * with docs/screenshots/components/banners/<mode>.png by `verifyRoborazziDebug` (BUILD-012). Every
 * banner and selected card here is a call site it replaces, with that call site's text.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1180dp-h1000dp")
class BannersScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { BannersSheet(mode, Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/banners/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "banners-sheet"
    }
}

@Composable
private fun BannersSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Column(Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("BANNERS", role = TextRole.Section)
                // Road Trip's OfflineBanner.
                Banner("Offline — showing the saved journal; new posts will sync later", tone = BannerTone.Error)
                // Simple Stretch's two WarningCards on Home.
                Banner(
                    "Notifications are off, so reminders can't be shown.",
                    tone = BannerTone.Warning,
                    action = BannerAction("Enable") {},
                )
                Banner(
                    "Exact alarms aren't allowed, so reminders may arrive a few minutes late.",
                    tone = BannerTone.Warning,
                    action = BannerAction("Allow") {},
                )
                // chores' SettingsBanner after a save.
                Banner("Settings saved", tone = BannerTone.Success)
                // Road Trip's TripStrip, a parent's New trip link.
                Banner("No active road trip.", action = BannerAction("New trip") {})
                // chores' import result inside a card rests on bg (COMP-251).
                Card(Modifier.fillMaxWidth()) {
                    AppText("Import", role = TextRole.BodyStrong)
                    Banner("Import failed: the file is not a chores export", Modifier.padding(top = spacing.sm), tone = BannerTone.Error)
                }
            }
            Column(Modifier.width(360.dp), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("THE LAYOUT'S BANNER", role = TextRole.Section)
                // Road Trip's Checklist offline: the banner under the header, the list under it.
                Box(Modifier.size(360.dp, 420.dp)) {
                    ListLayout(
                        "Checklist",
                        overline = "On the road: Lake Tahoe",
                        banner = ScreenBanner("Offline — showing the saved checklist", BannerTone.Error),
                    ) {
                        for ((stop, done) in listOf("Gas in Reno" to "Done", "Lunch at Truckee" to "Next", "Check in" to "Later")) {
                            item { StockListItem(stop, supportingText = done) }
                            item { HorizontalDivider() }
                        }
                    }
                }
            }
            Column(Modifier.width(380.dp), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("SELECTED CARDS", role = TextRole.Section)
                // Road Trip's LegCards, the leg under way selected.
                Card(Modifier.fillMaxWidth()) {
                    AppText("Leg 1: Sacramento", role = TextRole.BodyStrong)
                    AppText("arrived · 112 mi", role = TextRole.Meta)
                }
                Card(Modifier.fillMaxWidth(), selected = true) {
                    AppText("Leg 2: Reno", role = TextRole.BodyStrong)
                    AppText("en route · 2 stops", role = TextRole.Meta)
                }
                // A row of Road Trip's bingo cells, two spotted.
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    for ((state, by) in listOf("CA" to "Mom", "NV" to "", "OR" to "Sam", "AZ" to "")) {
                        Card(Modifier.weight(1f), onClick = {}, selected = by.isNotEmpty()) {
                            AppText(state, role = TextRole.BodyStrong)
                            AppText(by.ifEmpty { " " }, role = TextRole.Meta)
                        }
                    }
                }
                // chores' theme options, one chosen.
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                    for (palette in listOf(ColdfrontPalette.Navy, ColdfrontPalette.Paper, ColdfrontPalette.Frog)) {
                        Card(Modifier.weight(1f), onClick = {}, selected = palette == ColdfrontPalette.Paper) {
                            AppText(palette.displayName, role = TextRole.Meta)
                        }
                    }
                }
                // chores' notification log, the unread one selected.
                Card(Modifier.fillMaxWidth(), selected = true) {
                    AppText("Dishes are overdue", role = TextRole.BodyStrong)
                    AppText("Alex hasn't done the dishes since Tuesday.", role = TextRole.Body)
                    AppText("2 hours ago", role = TextRole.Meta)
                    TextButton("Mark as read", onClick = {})
                }
                Card(Modifier.fillMaxWidth()) {
                    AppText("Laundry done", role = TextRole.BodyStrong)
                    AppText("Sam finished the laundry.", role = TextRole.Body)
                    AppText("Yesterday", role = TextRole.Meta)
                }
            }
        }
    }
}
