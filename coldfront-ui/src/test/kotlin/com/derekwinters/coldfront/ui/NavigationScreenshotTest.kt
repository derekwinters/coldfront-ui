package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
 * COMP-049 (docs/spec/components.md): the navigation sheet per brand and mode, compared with
 * docs/screenshots/components/navigation/<brand>-<mode>.png by `verifyRoborazziDebug` (BUILD-012).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1180dp-h720dp")
class NavigationScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(brand: ColdfrontBrand, darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        val name = brand.name.lowercase()
        composeRule.setContent {
            ColdfrontTheme(brand, darkTheme = darkTheme) { NavigationSheet("$name · $mode", Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/navigation/$name-$mode.png")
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
        const val TAG = "navigation-sheet"
    }
}

/** A 24dp icon from rectangles, each given as left, top, right, bottom on the 24 grid. */
private fun blocks(name: String, vararg rects: List<Float>): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .path(fill = SolidColor(Color.Black)) {
            rects.forEach { (l, t, r, b) -> moveTo(l, t); lineTo(r, t); lineTo(r, b); lineTo(l, b); close() }
        }
        .build()

/** An outline of a rectangle, 2 thick, on the 24 grid. */
private fun outline(name: String, l: Float, t: Float, r: Float, b: Float): ImageVector =
    blocks(name, listOf(l, t, r, t + 2), listOf(l, b - 2, r, b), listOf(l, t, l + 2, b), listOf(r - 2, t, r, b))

private val DashboardIcon = blocks("Dashboard", listOf(4f, 4f, 11f, 13f), listOf(13f, 4f, 20f, 9f), listOf(4f, 15f, 11f, 20f), listOf(13f, 11f, 20f, 20f))
private val ChoresIcon = blocks("Chores", listOf(4f, 5f, 7f, 8f), listOf(9f, 5f, 20f, 8f), listOf(4f, 11f, 7f, 14f), listOf(9f, 11f, 20f, 14f), listOf(4f, 17f, 7f, 20f), listOf(9f, 17f, 20f, 20f))
private val UsersIcon = blocks("Users", listOf(9f, 4f, 15f, 10f), listOf(5f, 13f, 19f, 20f))
private val LogIcon = blocks("Log", listOf(5f, 4f, 19f, 6f), listOf(5f, 9f, 16f, 11f), listOf(5f, 14f, 19f, 16f), listOf(5f, 19f, 13f, 21f))
private val SettingsIcon = blocks("Settings", listOf(4f, 6f, 20f, 8f), listOf(4f, 11f, 20f, 13f), listOf(4f, 16f, 20f, 18f), listOf(14f, 4f, 16f, 10f), listOf(7f, 14f, 9f, 20f))
private val HomeOutlined = outline("Home outlined", 5f, 9f, 19f, 20f)
private val HomeFilled = blocks("Home filled", listOf(5f, 9f, 19f, 20f))
private val CalendarOutlined = outline("Calendar outlined", 4f, 5f, 20f, 20f)
private val CalendarFilled = blocks("Calendar filled", listOf(4f, 5f, 20f, 20f))
private val GoalOutlined = outline("Goal outlined", 7f, 3f, 17f, 21f)
private val GoalFilled = blocks("Goal filled", listOf(7f, 3f, 17f, 21f))
private val TrendOutlined = outline("Trend outlined", 4f, 12f, 9f, 20f)
private val TrendFilled = blocks("Trend filled", listOf(4f, 12f, 9f, 20f), listOf(11f, 7f, 15f, 20f), listOf(17f, 4f, 21f, 20f))
private val GearOutlined = outline("Gear outlined", 5f, 5f, 19f, 19f)
private val GearFilled = blocks("Gear filled", listOf(5f, 5f, 19f, 19f))
private val BellIcon = blocks("Bell", listOf(8f, 5f, 16f, 16f), listOf(5f, 16f, 19f, 18f), listOf(11f, 19f, 13f, 21f))
private val FilterIcon = blocks("Filter", listOf(4f, 5f, 20f, 7f), listOf(7f, 11f, 17f, 13f), listOf(10f, 17f, 14f, 19f))

private fun choresItems(dueNow: Int) = listOf(
    NavigationBarItem("Dashboard", DashboardIcon),
    NavigationBarItem("Chores", ChoresIcon, badge = Badge.Count(dueNow, "$dueNow chores due now")),
    NavigationBarItem("Users", UsersIcon),
    NavigationBarItem("Activity", LogIcon),
    NavigationBarItem("Settings", SettingsIcon),
)

private val stretchItems = listOf(
    NavigationBarItem("Home", HomeOutlined, HomeFilled),
    NavigationBarItem("Schedules and reminders", CalendarOutlined, CalendarFilled),
    NavigationBarItem("Goals", GoalOutlined, GoalFilled),
    NavigationBarItem("Trends", TrendOutlined, TrendFilled),
    NavigationBarItem("Settings", GearOutlined, GearFilled),
)

/** One phone: a navigation bar layout holding a list screen. */
@Composable
private fun Phone(caption: String, title: String, items: List<NavigationBarItem>, selectedIndex: Int, rows: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(ColdfrontTheme.spacing.xs)) {
        AppText(caption, role = TextRole.Section)
        Column(Modifier.size(360.dp, 440.dp)) {
            NavigationBarLayout(items, selectedIndex, onSelect = {}) {
                ListLayout(title) {
                    rows.forEach { row -> item { StockListItem(row) } }
                }
            }
        }
    }
}

@Composable
private fun NavigationSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.xxl)) {
            Phone("CHORES, 3 DUE", "Dashboard", choresItems(dueNow = 3), 0, listOf("Alex", "Sam", "Robin"))
            Phone("CHORES SELECTED, 120 DUE", "Chores", choresItems(dueNow = 120), 1, listOf("Water the plants", "Take out the bins", "Vacuum the hall"))
            Phone("STRETCH", "Daily goals", stretchItems, 2, listOf("Hamstrings", "Shoulders", "Hips"))
        }
        AppText("BADGES ON STATUS ICON BUTTONS", role = TextRole.Section)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            StatusIconButton(BellIcon, "Notifications", onClick = {}, badge = Badge.Count(3, "3 unread notifications"))
            StatusIconButton(FilterIcon, "Filters", onClick = {}, badge = Badge.Dot("Filters set"))
            StatusIconButton(FilterIcon, "Filters", onClick = {}, enabled = false, badge = Badge.Dot("Filters set"))
        }
    }
}
