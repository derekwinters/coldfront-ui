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
import androidx.compose.foundation.lazy.LazyListScope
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
 * COMP-267 (docs/spec/components.md): the tabs sheet per mode, in the default accent, compared with
 * docs/screenshots/components/tabs/<mode>.png by `verifyRoborazziDebug` (BUILD-012). The two phones
 * are Road Trip's games lobby (`GamesScreen`, ANDGAME-021) with its own sections and text.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1220dp-h800dp")
class TabsScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { TabsSheet(mode, Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/tabs/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "tabs-sheet"
    }
}

@Composable
private fun TabsSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("ACTIVE", role = TextRole.Section)
                Lobby(selectedIndex = 0, banner = null) {
                    section("Family games")
                    item {
                        Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)) {
                            AppText("License plate bingo", role = TextRole.BodyStrong)
                            AppText("Spot all 50 states, DC and Canada — works offline", role = TextRole.Meta)
                        }
                    }
                    section("My games")
                    item { StockListItem("Chess vs Sam", supportingText = "Your turn") }
                    item { StockListItem("Your Hangman", supportingText = "Waiting…") }
                    section("Challenges for you")
                    item { StockListItem("Mom's Four in a Row", supportingText = "Challenge") }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("FINISHED, OFFLINE", role = TextRole.Section)
                Lobby(selectedIndex = 1, banner = ScreenBanner("Offline — games need a connection", BannerTone.Error)) {
                    section("Replays")
                    item { StockListItem("Chess vs Sam", supportingText = "Sam won · Tuesday") }
                    item { StockListItem("Tic-tac-toe vs Mom", supportingText = "Draw · Monday") }
                    item { StockListItem("Your Hangman", supportingText = "Solved · Sunday") }
                }
            }
            Column(Modifier.width(400.dp), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("THREE TABS", role = TextRole.Section)
                TabRow(listOf("Active", "Finished", "Open"), selectedIndex = 2, onSelect = {})
                AppText("FOUR, ONE CUT SHORT", role = TextRole.Section, modifier = Modifier.padding(top = spacing.md))
                Box(Modifier.width(360.dp)) {
                    TabRow(listOf("Mine", "Challenges", "Open to anyone", "Live"), selectedIndex = 0, onSelect = {})
                }
                AppText("IN A CARD", role = TextRole.Section, modifier = Modifier.padding(top = spacing.md))
                Card(Modifier.fillMaxWidth()) {
                    AppText("Leaderboard", role = TextRole.BodyStrong)
                    TabRow(listOf("This trip", "All time"), selectedIndex = 1, onSelect = {})
                    AppText("Sam · 12 wins", modifier = Modifier.padding(top = spacing.sm))
                }
            }
        }
    }
}

@Composable
private fun Lobby(selectedIndex: Int, banner: ScreenBanner?, content: LazyListScope.() -> Unit) {
    Box(Modifier.size(360.dp, 640.dp)) {
        ListLayout(
            "Games",
            overline = "On the road: Lake Tahoe",
            actions = listOf(
                ScreenHeaderAction.Icon(TabsRefreshIcon, "Refresh", onClick = {}),
                ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {}),
            ),
            banner = banner,
            tabs = ScreenTabs(listOf("Active", "Finished"), selectedIndex, onSelect = {}),
            bottomSlot = { FabIconButton(PlusIcon, "New game", onClick = {}) },
            content = content,
        )
    }
}

private fun LazyListScope.section(name: String) = item {
    AppText(name.uppercase(), role = TextRole.Section, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp))
}

private val TabsRefreshIcon: ImageVector = ImageVector.Builder("Refresh", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        for ((l, t, r, b) in listOf(
            listOf(5f, 5f, 19f, 7f), listOf(17f, 5f, 19f, 19f), listOf(5f, 17f, 19f, 19f),
            listOf(5f, 11f, 7f, 19f), listOf(3f, 9f, 9f, 11f),
        )) {
            moveTo(l, t); lineTo(r, t); lineTo(r, b); lineTo(l, b); close()
        }
    }
    .build()
