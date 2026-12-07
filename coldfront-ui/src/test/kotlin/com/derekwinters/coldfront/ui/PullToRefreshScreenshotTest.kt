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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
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
 * COMP-297 (docs/spec/components.md): the pull-to-refresh sheet per mode, in the default accent,
 * compared with docs/screenshots/components/pull-refresh/<mode>.png by `verifyRoborazziDebug`
 * (BUILD-012). The two phones are Road Trip's games lobby (`GamesScreen`, ANDGAME-010 and
 * ANDGAME-021): one refreshing, one held mid-pull by a finger that is still down, 130dp past the
 * touch slop, a 65dp pull of the 80dp threshold.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1220dp-h800dp")
class PullToRefreshScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { PullRefreshSheet(mode, Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(PULLED).performTouchInput {
            down(Offset(centerX, 300.dp.toPx()))
            moveBy(Offset(0f, viewConfiguration.touchSlop + 2f))
            moveBy(Offset(0f, 130.dp.toPx()))
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/pull-refresh/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "pull-refresh-sheet"
    }
}

private const val PULLED = "pulled-lobby"

@Composable
private fun PullRefreshSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("REFRESHING", role = TextRole.Section)
                Lobby(refreshing = true, Modifier)
            }
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("PULLED, FINGER DOWN", role = TextRole.Section)
                Lobby(refreshing = false, Modifier.testTag(PULLED))
            }
            Column(Modifier.width(400.dp), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                AppText("A QUARTER, A HALF, A FULL PULL, REFRESHING", role = TextRole.Section)
                IndicatorRow()
                AppText("OVER A CARD", role = TextRole.Section, modifier = Modifier.padding(top = spacing.md))
                IndicatorRow(overCard = true)
            }
        }
    }
}

/** The indicator at a quarter, a half and a full pull, and refreshing, on `bg` or each over a card. */
@Composable
internal fun IndicatorRow(overCard: Boolean = false, pulls: List<Float?> = listOf(0.25f, 0.5f, 1f, null)) {
    Row(horizontalArrangement = Arrangement.spacedBy(ColdfrontTheme.spacing.md), verticalAlignment = Alignment.CenterVertically) {
        pulls.forEach { pull ->
            Box(Modifier.size(84.dp, 72.dp), contentAlignment = Alignment.Center) {
                if (overCard) {
                    Card(Modifier.fillMaxWidth()) { AppText("Chess vs Sam"); AppText("Your turn", role = TextRole.Meta) }
                }
                RefreshIndicator(progress = pull ?: 1f, refreshing = pull == null)
            }
        }
    }
}

@Composable
private fun Lobby(refreshing: Boolean, modifier: Modifier) {
    Box(modifier.size(360.dp, 640.dp)) {
        ListLayout(
            "Games",
            overline = "On the road: Lake Tahoe",
            actions = listOf(
                ScreenHeaderAction.Icon(PullRefreshIcon, "Refresh", onClick = {}, enabled = !refreshing),
                ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {}),
            ),
            tabs = ScreenTabs(listOf("Active", "Finished"), 0, onSelect = {}),
            refresh = ScreenRefresh(refreshing, onRefresh = {}, actionLabel = "Refresh games"),
            bottomSlot = { FabIconButton(PlusIcon, "New game", onClick = {}) },
        ) { lobbyRows() }
    }
}

private fun LazyListScope.lobbyRows() {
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
    section("Open games")
    item { StockListItem("Dad's Tic-tac-toe", supportingText = "Open to anyone") }
}

private fun LazyListScope.section(name: String) = item {
    AppText(name.uppercase(), role = TextRole.Section, modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp))
}

private val PullRefreshIcon: ImageVector = ImageVector.Builder("Refresh", 24.dp, 24.dp, 24f, 24f)
    .path(fill = SolidColor(Color.Black)) {
        for ((l, t, r, b) in listOf(
            listOf(5f, 5f, 19f, 7f), listOf(17f, 5f, 19f, 19f), listOf(5f, 17f, 19f, 19f),
            listOf(5f, 11f, 7f, 19f), listOf(3f, 9f, 9f, 11f),
        )) {
            moveTo(l, t); lineTo(r, t); lineTo(r, b); lineTo(l, b); close()
        }
    }
    .build()
