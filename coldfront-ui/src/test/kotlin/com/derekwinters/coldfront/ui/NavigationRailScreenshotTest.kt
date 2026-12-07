package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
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
 * COMP-235 (docs/spec/components.md): the navigation rail sheet per mode, in the default accent,
 * compared with docs/screenshots/components/navigation/rail-<mode>.png by `verifyRoborazziDebug`
 * (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1500dp-h1100dp")
class NavigationRailScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { RailSheet("$mode, wide", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/navigation/rail-$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "navigation-rail-sheet"
    }
}

/** A 24dp icon from rectangles, each given as left, top, right, bottom on the 24 grid. */
private fun railIcon(name: String, vararg rects: List<Float>): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .path(fill = SolidColor(Color.Black)) {
            rects.forEach { (l, t, r, b) -> moveTo(l, t); lineTo(r, t); lineTo(r, b); lineTo(l, b); close() }
        }
        .build()

/** An outline of a rectangle, 2 thick, on the 24 grid. */
private fun railOutline(name: String, l: Float, t: Float, r: Float, b: Float): ImageVector =
    railIcon(name, listOf(l, t, r, t + 2), listOf(l, b - 2, r, b), listOf(l, t, l + 2, b), listOf(r - 2, t, r, b))

private val roadTripItems = listOf(
    NavigationBarItem("Journal", railIcon("Journal", listOf(5f, 4f, 19f, 6f), listOf(5f, 9f, 19f, 11f), listOf(5f, 14f, 19f, 16f), listOf(5f, 19f, 13f, 21f))),
    NavigationBarItem("Map", railIcon("Map", listOf(4f, 5f, 9f, 19f), listOf(10f, 3f, 14f, 17f), listOf(15f, 5f, 20f, 19f))),
    NavigationBarItem("Games", railIcon("Games", listOf(3f, 8f, 21f, 17f))),
    NavigationBarItem("Checklist", railIcon("Checklist", listOf(4f, 5f, 7f, 8f), listOf(9f, 5f, 20f, 8f), listOf(4f, 11f, 7f, 14f), listOf(9f, 11f, 20f, 14f), listOf(4f, 17f, 7f, 20f), listOf(9f, 17f, 20f, 20f))),
    NavigationBarItem("Trip", railIcon("Trip", listOf(5f, 3f, 7f, 21f), listOf(7f, 4f, 19f, 12f))),
)

private val choresRailItems = listOf(
    NavigationBarItem("Dashboard", railIcon("Dashboard", listOf(4f, 4f, 11f, 13f), listOf(13f, 4f, 20f, 9f), listOf(4f, 15f, 11f, 20f), listOf(13f, 11f, 20f, 20f))),
    NavigationBarItem("Chores", railIcon("Chores", listOf(4f, 5f, 7f, 8f), listOf(9f, 5f, 20f, 8f), listOf(4f, 11f, 7f, 14f), listOf(9f, 11f, 20f, 14f)), badge = Badge.Count(120, "120 chores due now")),
    NavigationBarItem("Users", railIcon("Users", listOf(9f, 4f, 15f, 10f), listOf(5f, 13f, 19f, 20f))),
    NavigationBarItem("Activity", railIcon("Activity", listOf(5f, 4f, 19f, 6f), listOf(5f, 9f, 16f, 11f), listOf(5f, 14f, 19f, 16f))),
    NavigationBarItem("Settings", railIcon("Settings", listOf(4f, 6f, 20f, 8f), listOf(4f, 11f, 20f, 13f), listOf(4f, 16f, 20f, 18f))),
)

private val stretchRailItems = listOf(
    NavigationBarItem("Home", railOutline("Home outlined", 5f, 9f, 19f, 20f), railIcon("Home filled", listOf(5f, 9f, 19f, 20f))),
    NavigationBarItem("Schedules and reminders", railOutline("Calendar outlined", 4f, 5f, 20f, 20f), railIcon("Calendar filled", listOf(4f, 5f, 20f, 20f))),
    NavigationBarItem("Goals", railOutline("Goal outlined", 7f, 3f, 17f, 21f), railIcon("Goal filled", listOf(7f, 3f, 17f, 21f))),
    NavigationBarItem("Trends", railOutline("Trend outlined", 4f, 12f, 9f, 20f), railIcon("Trend filled", listOf(4f, 12f, 9f, 20f), listOf(11f, 7f, 15f, 20f), listOf(17f, 4f, 21f, 20f))),
    NavigationBarItem("Settings", railOutline("Gear outlined", 5f, 5f, 19f, 19f), railIcon("Gear filled", listOf(5f, 5f, 19f, 19f))),
)

/** One window: a navigation bar layout, wide enough to be a rail, holding a list screen. */
@Composable
private fun Wide(
    caption: String,
    width: Dp,
    height: Dp,
    title: String,
    items: List<NavigationBarItem>,
    selectedIndex: Int,
    rows: List<String>,
    direction: LayoutDirection = LayoutDirection.Ltr,
) {
    Column(verticalArrangement = Arrangement.spacedBy(ColdfrontTheme.spacing.xs)) {
        AppText(caption, role = TextRole.Section)
        CompositionLocalProvider(LocalLayoutDirection provides direction) {
            Box(Modifier.size(width, height)) {
                NavigationBarLayout(items, selectedIndex, onSelect = {}) {
                    ListLayout(title) {
                        rows.forEach { row -> item { StockListItem(row) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun RailSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Wide(
            "ROAD TRIP, A TABLET 840DP WIDE", 840.dp, 480.dp, "Journal", roadTripItems, 0,
            listOf("Crossed into Utah", "Lunch at the diner", "Saw a bison"),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xxl)) {
            Wide(
                "CHORES, A PHONE ON ITS SIDE, 120 DUE", 720.dp, 360.dp, "Chores", choresRailItems, 1,
                listOf("Water the plants", "Take out the bins", "Vacuum the hall"),
            )
            Wide(
                "STRETCH, RIGHT TO LEFT", 640.dp, 360.dp, "Daily goals", stretchRailItems, 2,
                listOf("Hamstrings", "Shoulders", "Hips"), direction = LayoutDirection.Rtl,
            )
        }
    }
}
