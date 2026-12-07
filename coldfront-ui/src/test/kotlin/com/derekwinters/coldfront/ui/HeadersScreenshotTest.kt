package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
 * COMP-109 (docs/spec/components.md): the headers sheet per mode, in the default accent, compared
 * with docs/screenshots/components/headers/<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w420dp-h900dp")
class HeadersScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { HeadersSheet(mode, Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/headers/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "headers-sheet"
    }
}

/** A 24dp icon from rectangles, each given as left, top, right, bottom on the 24 grid. */
private fun shapes(name: String, vararg rects: List<Float>): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .path(fill = SolidColor(Color.Black)) {
            rects.forEach { (l, t, r, b) -> moveTo(l, t); lineTo(r, t); lineTo(r, b); lineTo(l, b); close() }
        }
        .build()

private val RefreshIcon = shapes("Refresh", listOf(5f, 5f, 19f, 7f), listOf(17f, 5f, 19f, 19f), listOf(5f, 17f, 19f, 19f), listOf(5f, 11f, 7f, 19f), listOf(3f, 9f, 9f, 11f))
private val SettingsIcon = shapes("Settings", listOf(4f, 6f, 20f, 8f), listOf(4f, 11f, 20f, 13f), listOf(4f, 16f, 20f, 18f), listOf(14f, 4f, 16f, 10f), listOf(7f, 14f, 9f, 20f))
private val PersonIcon = shapes("Person", listOf(9f, 4f, 15f, 10f), listOf(5f, 13f, 19f, 20f))
private val BellIcon = shapes("Bell", listOf(8f, 5f, 16f, 16f), listOf(5f, 16f, 19f, 18f), listOf(11f, 19f, 13f, 21f))
private val AddIcon = shapes("Add", listOf(11f, 5f, 13f, 19f), listOf(5f, 11f, 19f, 13f))
private val DeleteIcon = shapes("Delete", listOf(6f, 6f, 18f, 8f), listOf(7f, 9f, 17f, 20f), listOf(10f, 4f, 14f, 6f))

/** One header 360dp wide, a phone's width, under a caption. */
@Composable
private fun Phone(caption: String, header: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ColdfrontTheme.spacing.xs)) {
        AppText(caption, role = TextRole.Section)
        Column(Modifier.width(360.dp)) { header() }
    }
}

private fun choresActions(unread: Int) = listOf(
    ScreenHeaderAction.Icon(PersonIcon, "Account", onClick = {}, menu = ScreenHeaderMenu(expanded = false, onDismissRequest = {}) {}),
    ScreenHeaderAction.Icon(BellIcon, "Notifications", onClick = {}, badge = Badge.Count(unread, "$unread unread notifications")),
    ScreenHeaderAction.Icon(AddIcon, "Add chore", onClick = {}),
)

/** COMP-109: the apps' top bars as headers, 360dp wide, on `bg`. */
@Composable
private fun HeadersSheet(mode: String, modifier: Modifier = Modifier) {
    val colors = ColdfrontTheme.colors
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.lg),
    ) {
        AppText("Headers, $mode", role = TextRole.Title)
        Phone("Road Trip's journal during a trip") {
            ScreenHeader(
                "Journal",
                overline = "On the road: Lake Tahoe and back",
                actions = listOf(
                    ScreenHeaderAction.Icon(RefreshIcon, "Refresh", onClick = {}),
                    ScreenHeaderAction.Icon(SettingsIcon, "Settings", onClick = {}),
                ),
            )
        }
        Phone("A title too long for its space") {
            ScreenHeader(
                "License plate bingo with the whole family",
                back = ScreenHeaderBack("Back", onClick = {}),
                overline = "On the road: Lake Tahoe and back",
                actions = listOf(
                    ScreenHeaderAction.Icon(RefreshIcon, "Refresh", onClick = {}),
                    ScreenHeaderAction.Icon(SettingsIcon, "Settings", onClick = {}),
                ),
            )
        }
        Phone("chores' chore list") {
            ScreenHeader("Chores", overline = "The Winters household", actions = choresActions(unread = 3))
        }
        Phone("chores' notification log, more than 99 unread") {
            ScreenHeader("Notifications", overline = "The Winters household", actions = choresActions(unread = 120))
        }
        Phone("An edit form") {
            ScreenHeader(
                "Edit preset",
                back = ScreenHeaderBack("Back", onClick = {}),
                actions = listOf(
                    ScreenHeaderAction.Icon(DeleteIcon, "Delete preset", onClick = {}),
                    ScreenHeaderAction.TextAction("Save", onClick = {}),
                ),
            )
        }
        Phone("The same, disabled") {
            ScreenHeader(
                "Edit preset",
                back = ScreenHeaderBack("Back", onClick = {}),
                actions = listOf(
                    ScreenHeaderAction.Icon(DeleteIcon, "Delete preset", onClick = {}, enabled = false),
                    ScreenHeaderAction.TextAction("Save", onClick = {}, enabled = false),
                ),
            )
        }
    }
}
