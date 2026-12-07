package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `ListLayout`, `FullBleedLayout` and `FormLayout`'s slots (docs/spec/components.md, COMP-120 to
 * COMP-123), with no system-bar insets: `ScreenLayoutInsetsTest` dispatches those.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class ScreenLayoutsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent { ColdfrontTheme(colors = colors) { content() } }
    }

    private val root get() = composeRule.onRoot().getUnclippedBoundsInRoot()

    private val heading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)

    // COMP-120: each layout, given a 110 by 200dp box on recovery, fills all of it with bg.
    @Test
    fun everyLayoutFillsItsSpaceWithBg() {
        show {
            Row(Modifier.background(colors.recovery)) {
                Box(Modifier.size(110.dp, 200.dp).testTag("list")) { ListLayout("List") { item { AppText("Row") } } }
                Box(Modifier.size(110.dp, 200.dp).testTag("bleed")) { FullBleedLayout { } }
                Box(Modifier.size(110.dp, 200.dp).testTag("form")) {
                    FormLayout(primaryActionText = "Go", onPrimaryAction = {}) { AppText("Body") }
                }
            }
        }
        for (tag in listOf("list", "bleed", "form")) {
            val image = composeRule.onNodeWithTag(tag).captureNode()
            for ((x, y) in listOf(1.dp to 1.dp, 109.dp to 1.dp, 1.dp to 199.dp, 109.dp to 199.dp)) {
                assertColorNear("$tag at $x, $y", colors.bg, image.pixelAt(x, y, density))
            }
        }
    }

    // COMP-121: the 72dp header, then the list, which scrolls.
    @Test
    fun theListLayoutPutsItsHeaderAboveAScrollingList() {
        show {
            ListLayout("Presets") {
                items((0 until 40).toList()) { AppText("Row $it", Modifier.testTag("row $it")) }
            }
        }
        assertEquals(
            listOf("Presets"),
            composeRule.onNode(heading).fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text },
        )
        assertDpNear("the first row starts under the header", 72.dp, composeRule.onNodeWithTag("row 0").getUnclippedBoundsInRoot().top)
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Row 39"))
        composeRule.onNodeWithText("Row 39").assertExists()
    }

    // COMP-121
    @Test
    fun theListLayoutPassesBackAndActionToItsHeader() {
        val taps = mutableListOf<String>()
        show {
            ListLayout(
                "Presets",
                back = ScreenHeaderBack("Back", onClick = { taps += "back" }),
                action = ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = { taps += "settings" }),
            ) { item { AppText("Row") } }
        }
        composeRule.onNode(hasContentDescription("Back") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("Settings") and hasClickAction()).performClick()
        assertEquals(listOf("back", "settings"), taps)
    }

    // COMP-121: the overline and the actions reach the header.
    @Test
    fun theListLayoutPassesOverlineAndActionsToItsHeader() {
        val taps = mutableListOf<String>()
        show {
            ListLayout(
                "Journal",
                overline = "On the road: Lake Tahoe",
                actions = listOf(
                    ScreenHeaderAction.Icon(SquareIcon, "Refresh", onClick = { taps += "refresh" }),
                    ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = { taps += "settings" }),
                ),
            ) { item { AppText("Row") } }
        }
        composeRule.onNodeWithText("On the road: Lake Tahoe").assertExists()
        composeRule.onNode(hasContentDescription("Refresh") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("Settings") and hasClickAction()).performClick()
        assertEquals(listOf("refresh", "settings"), taps)
    }

    // COMP-121: a 56dp FAB, spacing.lg from the right and bottom edges, over the list.
    @Test
    fun theBottomSlotSitsInTheBottomEndCorner() {
        var taps = 0
        show {
            ListLayout("Presets", bottomSlot = { FabIconButton(PlusIcon, "New preset", onClick = { taps++ }) }) {
                items((0 until 40).toList()) { AppText("Row $it") }
            }
        }
        val fab = composeRule.onNode(hasContentDescription("New preset") and hasClickAction())
        val bounds = fab.getUnclippedBoundsInRoot()
        assertDpNear("FAB's end", root.right - 16.dp, bounds.right)
        assertDpNear("FAB's bottom", root.bottom - 16.dp, bounds.bottom)
        fab.performClick()
        assertEquals(1, taps)
    }

    // COMP-122
    @Test
    fun theFullBleedContentPlacesItselfInTheWholeArea() {
        show {
            FullBleedLayout {
                Box(Modifier.size(24.dp).align(Alignment.TopStart).testTag("start"))
                Box(Modifier.size(24.dp).align(Alignment.Center).testTag("centre"))
                Box(Modifier.size(24.dp).align(Alignment.BottomEnd).testTag("end"))
            }
        }
        val start = composeRule.onNodeWithTag("start").getUnclippedBoundsInRoot()
        assertDpNear("top start x", 0.dp, start.left)
        assertDpNear("top start y", 0.dp, start.top)
        val centre = composeRule.onNodeWithTag("centre").getUnclippedBoundsInRoot()
        assertDpNear("centre x", root.right / 2, (centre.left + centre.right) / 2)
        assertDpNear("centre y", root.bottom / 2, (centre.top + centre.bottom) / 2)
        val end = composeRule.onNodeWithTag("end").getUnclippedBoundsInRoot()
        assertDpNear("bottom end x", root.right, end.right)
        assertDpNear("bottom end y", root.bottom, end.bottom)
    }

    // COMP-123: the content is centred between the 72dp header and the action's spacing.lg
    // padding; the action is centred, spacing.lg above the bottom.
    @Test
    fun theFormLayoutCentresItsContentAboveTheOnePrimaryAction() {
        show {
            FormLayout(primaryActionText = "Get started", onPrimaryAction = {}, headerTitle = "Welcome") {
                Box(Modifier.size(100.dp, 40.dp).testTag("content"))
            }
        }
        composeRule.onNode(heading).assertExists()
        val action = composeRule.onNode(hasText("Get started") and hasClickAction()).getUnclippedBoundsInRoot()
        assertDpNear("action's bottom", root.bottom - 16.dp, action.bottom)
        assertDpNear("action centred", root.right / 2, (action.left + action.right) / 2)
        val content = composeRule.onNodeWithTag("content").getUnclippedBoundsInRoot()
        assertDpNear("content centred across", root.right / 2, (content.left + content.right) / 2)
        assertDpNear("content centred down", (72.dp + action.top - 16.dp) / 2, (content.top + content.bottom) / 2)
    }

    // COMP-123
    @Test
    fun theFormLayoutHasNoHeaderWithoutATitle() {
        show {
            FormLayout(primaryActionText = "Get started", onPrimaryAction = {}) {
                Box(Modifier.size(100.dp, 40.dp).testTag("content"))
            }
        }
        composeRule.onNode(heading).assertDoesNotExist()
        val action = composeRule.onNode(hasText("Get started") and hasClickAction()).getUnclippedBoundsInRoot()
        val content = composeRule.onNodeWithTag("content").getUnclippedBoundsInRoot()
        assertDpNear("content centred down", (action.top - 16.dp) / 2, (content.top + content.bottom) / 2)
    }

    // COMP-123
    @Test
    fun thePrimaryActionReportsATapAndCanBeDisabled() {
        var taps = 0
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Row {
                    Box(Modifier.size(180.dp, 300.dp)) {
                        FormLayout(primaryActionText = "Go", onPrimaryAction = { taps++ }) { }
                    }
                    Box(Modifier.size(180.dp, 300.dp)) {
                        FormLayout(primaryActionText = "Wait", onPrimaryAction = { taps += 10 }, primaryActionEnabled = false) { }
                    }
                }
            }
        }
        composeRule.onNode(hasText("Go") and hasClickAction()).performClick()
        composeRule.onNode(hasText("Wait") and hasClickAction()).assertIsNotEnabled().performClick()
        assertEquals(1, taps)
    }

    // COMP-123
    @Test
    fun theFormLayoutPassesBackAndActionToItsHeader() {
        val taps = mutableListOf<String>()
        show {
            FormLayout(
                primaryActionText = "Delete",
                onPrimaryAction = {},
                headerTitle = "Confirm",
                headerBack = ScreenHeaderBack("Back", onClick = { taps += "back" }),
                headerAction = ScreenHeaderAction.TextAction("Help", onClick = { taps += "help" }),
            ) { AppText("Delete this preset?") }
        }
        composeRule.onNode(hasContentDescription("Back") and hasClickAction()).performClick()
        composeRule.onNode(hasText("Help") and hasClickAction()).performClick()
        assertEquals(listOf("back", "help"), taps)
    }

    // COMP-123
    @Test
    fun aHeaderBackWithoutATitleFails() {
        composeRule.assertFailsToCompose("headerTitle") {
            FormLayout(primaryActionText = "Go", onPrimaryAction = {}, headerBack = ScreenHeaderBack("Back", onClick = {})) { }
        }
    }

    // COMP-123
    @Test
    fun aHeaderActionWithoutATitleFails() {
        composeRule.assertFailsToCompose("headerTitle") {
            FormLayout(
                primaryActionText = "Go",
                onPrimaryAction = {},
                headerAction = ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {}),
            ) { }
        }
    }

    // COMP-123: the overline and the actions reach the header.
    @Test
    fun theFormLayoutPassesOverlineAndActionsToItsHeader() {
        val taps = mutableListOf<String>()
        show {
            FormLayout(
                primaryActionText = "Join",
                onPrimaryAction = {},
                headerTitle = "Game",
                headerOverline = "On the road: Lake Tahoe",
                headerActions = listOf(
                    ScreenHeaderAction.TextAction("Help", onClick = { taps += "help" }),
                    ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = { taps += "settings" }),
                ),
            ) { AppText("Join this game?") }
        }
        composeRule.onNodeWithText("On the road: Lake Tahoe").assertExists()
        composeRule.onNode(hasText("Help") and hasClickAction()).performClick()
        composeRule.onNode(hasContentDescription("Settings") and hasClickAction()).performClick()
        assertEquals(listOf("help", "settings"), taps)
    }

    // COMP-123
    @Test
    fun aHeaderOverlineWithoutATitleFails() {
        composeRule.assertFailsToCompose("headerTitle") {
            FormLayout(primaryActionText = "Go", onPrimaryAction = {}, headerOverline = "On the road") { }
        }
    }

    // COMP-123
    @Test
    fun headerActionsWithoutATitleFail() {
        composeRule.assertFailsToCompose("headerTitle") {
            FormLayout(
                primaryActionText = "Go",
                onPrimaryAction = {},
                headerActions = listOf(ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {})),
            ) { }
        }
    }

    // COMP-124: the banner's text is 48dp (spacing.md, the icon, spacing.md) into a banner padded
    // spacing.lg from the layout's edges and spacing.sm under the 72dp header, centred in the 48dp a
    // one-line banner is tall; the list starts spacing.sm under it.
    @Test
    fun theListLayoutDrawsItsBannerUnderTheHeaderAboveTheList() {
        show {
            ListLayout("Journal", banner = ScreenBanner("Offline", BannerTone.Error)) {
                item { AppText("Row 0", Modifier.testTag("row 0")) }
            }
        }
        val text = composeRule.onNodeWithText("Offline", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("banner start + padding + icon + gap", 16.dp + 48.dp, text.left)
        assertDpNear("banner end - padding", root.right - 16.dp - 12.dp, text.right)
        assertDpNear("centred in the banner", 72.dp + 8.dp + 24.dp, (text.top + text.bottom) / 2)
        assertDpNear("the list starts under the banner", 72.dp + 8.dp + 48.dp + 8.dp, composeRule.onNodeWithTag("row 0").getUnclippedBoundsInRoot().top)
    }

    // COMP-124: the banner is not part of the list, so scrolling to the end leaves it where it was.
    @Test
    fun theListScrollsUnderTheBannerWithoutMovingIt() {
        show {
            ListLayout("Checklist", banner = ScreenBanner("Offline — showing the saved checklist", BannerTone.Error)) {
                items((0 until 40).toList()) { AppText("Row $it") }
            }
        }
        val before = composeRule.onNodeWithText("Offline", substring = true, useUnmergedTree = true).getUnclippedBoundsInRoot()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Row 39"))
        composeRule.onNodeWithText("Row 39").assertExists()
        val after = composeRule.onNodeWithText("Offline", substring = true, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("the banner did not move", before.top, after.top)
    }

    // COMP-124
    @Test
    fun theFormLayoutDrawsItsBannerUnderTheHeader() {
        show {
            FormLayout(
                primaryActionText = "Save",
                onPrimaryAction = {},
                headerTitle = "Server",
                banner = ScreenBanner("Could not reach the server", BannerTone.Error),
            ) { AppText("Address") }
        }
        val text = composeRule.onNodeWithText("Could not reach the server", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("start", 16.dp + 48.dp, text.left)
        assertDpNear("centred in the banner", 72.dp + 8.dp + 24.dp, (text.top + text.bottom) / 2)
    }

    // COMP-124
    @Test
    fun theFormLayoutDrawsItsBannerAtTheTopWithoutAHeader() {
        show {
            FormLayout(primaryActionText = "Save", onPrimaryAction = {}, banner = ScreenBanner("Saved", BannerTone.Success)) {
                AppText("Address")
            }
        }
        composeRule.onNode(heading).assertDoesNotExist()
        val text = composeRule.onNodeWithText("Saved", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("start", 16.dp + 48.dp, text.left)
        assertDpNear("centred in the banner", 8.dp + 24.dp, (text.top + text.bottom) / 2)
    }

    // COMP-124, COMP-253: the layout's banner is a Banner: a polite live region, with its action.
    @Test
    fun aLayoutsBannerIsAnnouncedAndTakesItsAction() {
        var taps = 0
        show {
            ListLayout(
                "Journal",
                banner = ScreenBanner("No active road trip.", action = BannerAction("New trip") { taps++ }),
            ) { item { AppText("Row") } }
        }
        val text = composeRule.onNodeWithText("No active road trip.").fetchSemanticsNode().config
        assertEquals(LiveRegionMode.Polite, text[SemanticsProperties.LiveRegion])
        composeRule.onNode(hasText("New trip") and hasClickAction()).performClick()
        assertEquals(1, taps)
    }

    private val isTab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)

    private fun tab(label: String) = composeRule.onNode(hasText(label) and isTab)

    // COMP-266: header 72dp, banner 8 + 48 + 8, then the 48dp row across the whole width, then the list.
    @Test
    fun theListLayoutDrawsItsTabsUnderTheBannerAboveTheList() {
        show {
            ListLayout(
                "Games",
                banner = ScreenBanner("Offline", BannerTone.Error),
                tabs = ScreenTabs(listOf("Active", "Finished"), selectedIndex = 0, onSelect = {}),
            ) { item { AppText("Row 0", Modifier.testTag("row 0")) } }
        }
        val active = tab("Active").getUnclippedBoundsInRoot()
        val finished = tab("Finished").getUnclippedBoundsInRoot()
        val top = 72.dp + 8.dp + 48.dp + 8.dp
        assertDpNear("the row starts under the banner", top, active.top)
        assertDpNear("the row is 48dp", top + 48.dp, active.bottom)
        assertDpNear("from the layout's start", 0.dp, active.left)
        assertDpNear("to its end", root.right, finished.right)
        tab("Active").assertIsSelected()
        assertDpNear("the list starts under the row", top + 48.dp, composeRule.onNodeWithTag("row 0").getUnclippedBoundsInRoot().top)
    }

    // COMP-266: without a banner the row is right under the header.
    @Test
    fun withoutABannerTheTabsAreUnderTheHeader() {
        show {
            ListLayout("Games", tabs = ScreenTabs(listOf("Active", "Finished"), 1, {})) { item { AppText("Row") } }
        }
        assertDpNear("under the header", 72.dp, tab("Finished").getUnclippedBoundsInRoot().top)
    }

    // COMP-266: the row is not part of the list.
    @Test
    fun theListScrollsUnderTheTabsWithoutMovingThem() {
        show {
            ListLayout("Games", tabs = ScreenTabs(listOf("Active", "Finished"), 0, {})) {
                items((0 until 40).toList()) { AppText("Row $it") }
            }
        }
        val before = tab("Active").getUnclippedBoundsInRoot()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Row 39"))
        composeRule.onNodeWithText("Row 39").assertExists()
        assertDpNear("the row did not move", before.top, tab("Active").getUnclippedBoundsInRoot().top)
    }

    // COMP-266: the layout's row is a TabRow, reporting to the ScreenTabs' onSelect.
    @Test
    fun theListLayoutsTabsReportATap() {
        val reported = mutableListOf<Int>()
        show {
            ListLayout("Games", tabs = ScreenTabs(listOf("Active", "Finished"), 0) { reported += it }) { item { AppText("Row") } }
        }
        tab("Finished").performClick()
        assertEquals(listOf(1), reported)
    }

    // COMP-266: a list scrolled to its end in one tab starts at its top in the next.
    @Test
    fun aNewTabShowsTheListFromItsTop() {
        var selected by mutableIntStateOf(0)
        show {
            ListLayout("Games", tabs = ScreenTabs(listOf("Active", "Finished"), selected) { selected = it }) {
                val prefix = if (selected == 0) "Active" else "Finished"
                items((0 until 40).toList()) { AppText("$prefix row $it") }
            }
        }
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Active row 39"))
        tab("Finished").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Finished row 0").assertIsDisplayed()
    }
}
