package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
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
 * COMP-275 (docs/spec/components.md): the grid sheet per mode, in the default accent, compared with
 * docs/screenshots/components/grid/<mode>.png by `verifyRoborazziDebug` (BUILD-012). The screens
 * are Road Trip's bingo card (`BingoScreen`, ANDBNG-001) and profile picker (`ProfilePickerScreen`,
 * AND-001), with their own text: two phones 360dp wide, and the bingo card again 760dp wide
 * beside the navigation rail.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w1600dp-h760dp")
class GridScreenshotTest {

    @get:Rule
    val composeRule = createComposeRule()

    @OptIn(ExperimentalRoborazziApi::class)
    private fun capture(darkTheme: Boolean) {
        val mode = if (darkTheme) "dark" else "light"
        composeRule.setContent {
            ColdfrontTheme(darkTheme = darkTheme) { GridSheet(mode, Modifier.testTag(TAG)) }
        }
        composeRule.onNodeWithTag(TAG)
            .captureRoboImage("${roborazziSystemPropertyOutputDirectory()}/components/grid/$mode.png")
    }

    @Test fun dark() = capture(darkTheme = true)

    @Test fun light() = capture(darkTheme = false)

    private companion object {
        const val TAG = "grid-sheet"
    }
}

@Composable
private fun GridSheet(title: String, modifier: Modifier = Modifier) {
    val spacing = ColdfrontTheme.spacing
    Column(
        modifier = modifier.background(ColdfrontTheme.colors.bg).padding(spacing.lg),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        AppText(title, role = TextRole.Title)
        Row(horizontalArrangement = Arrangement.spacedBy(spacing.lg)) {
            Screen("BINGO, A PHONE", 360.dp) { Bingo(offline = true) }
            Screen("PROFILE PICKER, A PHONE", 360.dp) { ProfilePicker() }
            Screen("BINGO, 760DP BESIDE THE RAIL", 760.dp) {
                NavigationBarLayout(
                    items = listOf("Journal" to BarsIcon, "Map" to PlayIcon, "Games" to SquareIcon, "Checklist" to PlusIcon, "Trip" to PlayIcon)
                        .map { (label, icon) -> NavigationBarItem(label, icon) },
                    selectedIndex = 2,
                    onSelect = {},
                ) { Bingo(offline = false) }
            }
        }
    }
}

@Composable
private fun Screen(label: String, width: Dp, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(ColdfrontTheme.spacing.sm)) {
        AppText(label, role = TextRole.Section)
        Box(Modifier.size(width, 640.dp)) { content() }
    }
}

private class Plate(val code: String, val spottedBy: String? = null)

private val UnitedStates = listOf(
    Plate("AL"), Plate("AK"), Plate("AZ", "Sam"), Plate("AR"), Plate("CA", "Mom"), Plate("CO"),
    Plate("CT"), Plate("DE"), Plate("DC"), Plate("FL"), Plate("GA"), Plate("HI"), Plate("ID"),
    Plate("IL"), Plate("IN"), Plate("IA"), Plate("KS"), Plate("KY"), Plate("LA"), Plate("ME"),
    Plate("MD"), Plate("MA"), Plate("MI"), Plate("MN"), Plate("MS"), Plate("MO"), Plate("MT"),
    Plate("NE"), Plate("NV", "Sam"), Plate("NH"), Plate("NJ"), Plate("NM"),
)

@Composable
private fun Bingo(offline: Boolean) {
    GridLayout(
        "Bingo",
        minCellWidth = 72.dp,
        back = ScreenHeaderBack("Back", onClick = {}),
        overline = "On the road: Lake Tahoe",
        banner = if (offline) ScreenBanner("Offline — showing the saved card", BannerTone.Error) else null,
    ) {
        fullRow {
            Column {
                AppText("3 of 64 spotted", role = TextRole.BodyStrong)
                AppText("Sam 2 · Mom 1", role = TextRole.Meta)
            }
        }
        fullRow { AppText("UNITED STATES", role = TextRole.Section, modifier = Modifier.padding(top = ColdfrontTheme.spacing.sm)) }
        items(UnitedStates) { plate ->
            Card(Modifier.aspectRatio(1f), onClick = {}, selected = plate.spottedBy != null) {
                AppText(plate.code, Modifier.fillMaxWidth(), role = TextRole.BodyStrong, textAlign = TextAlign.Center)
                AppText(plate.spottedBy ?: "", Modifier.fillMaxWidth(), role = TextRole.Meta, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun ProfilePicker() {
    GridLayout(
        "Who are you?",
        minCellWidth = 140.dp,
        actions = listOf(ScreenHeaderAction.Icon(BarsIcon, "Server address", onClick = {})),
    ) {
        items(listOf("Mom" to "Parent", "Dad" to "Parent", "Sam" to "Kid", "Alex" to "Kid")) { (name, role) ->
            Card(Modifier.fillMaxWidth(), onClick = {}) {
                AppText(name, Modifier.fillMaxWidth(), role = TextRole.BodyStrong, textAlign = TextAlign.Center)
                AppText(role, Modifier.fillMaxWidth(), role = TextRole.Meta, textAlign = TextAlign.Center)
            }
        }
        fullRow {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { TextButton("Add family member", onClick = {}) }
        }
    }
}

private fun LazyGridScope.fullRow(content: @Composable () -> Unit) = item(span = { GridItemSpan(maxLineSpan) }) { content() }
