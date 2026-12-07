package com.derekwinters.coldfront.ui

import android.view.KeyEvent
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import kotlin.math.abs
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * `ScreenHeader` (docs/spec/components.md, COMP-100 to COMP-103), drawn 360dp wide inside a theme
 * of [TestColors] (COMP-024).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Robolectric's default window is 320dp wide: wide enough for the 360dp the tests draw at.
@Config(qualifiers = "w360dp-h720dp")
class ScreenHeaderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(layoutDirection: LayoutDirection = LayoutDirection.Ltr, content: @Composable () -> Unit) {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                ColdfrontTheme(colors = colors) {
                    Box(Modifier.width(HeaderWidth).background(colors.bg)) { content() }
                }
            }
        }
    }

    private fun header() = composeRule.onNodeWithTag(TAG)

    private fun button(description: String) =
        composeRule.onNode(hasContentDescription(description) and hasClickAction())

    // COMP-100
    @Test
    fun theTitleIsTitleFgAtThePaddingWithoutABackButton() {
        show { ScreenHeader("Presets", Modifier.testTag(TAG)) }
        val style = composeRule.textStyleOf("Presets")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.title.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.title.fontWeight, style.fontWeight)
        composeRule.onNodeWithText("Presets").assertLeftPositionInRootIsEqualTo(16.dp)
        assertEquals(0, composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
    }

    // COMP-100: 12 + 48 + 12, title alone or with both buttons.
    @Test
    fun theHeaderIsSeventyTwoHighWithOrWithoutAButton() {
        show { ScreenHeader("Presets", Modifier.testTag(TAG)) }
        header().assertHeightIsEqualTo(72.dp)
    }

    // COMP-100
    @Test
    fun theHeaderWithBothButtonsIsSeventyTwoHigh() {
        show {
            ScreenHeader(
                "Presets",
                Modifier.testTag(TAG),
                back = ScreenHeaderBack("Back", onClick = {}),
                action = ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {}),
            )
        }
        header().assertHeightIsEqualTo(72.dp)
    }

    // COMP-100, COMP-102: the action's 48dp target ends at the 16dp padding.
    @Test
    fun theActionSitsAtTheEndEdge() {
        show {
            ScreenHeader("Presets", Modifier.testTag(TAG), action = ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {}))
        }
        val bounds = button("Settings").getUnclippedBoundsInRoot()
        assertDpNear("action's end", HeaderWidth - 16.dp, bounds.right)
        assertDpNear("action's top", 12.dp, bounds.top)
        // The title takes the width the button leaves, less spacing.sm before it.
        val title = composeRule.onNodeWithText("Presets").getUnclippedBoundsInRoot()
        assertDpNear("title's end", HeaderWidth - 16.dp - 48.dp - 8.dp, title.right)
    }

    // COMP-101: 16 padding + 48 target + 8 gap.
    @Test
    fun theBackButtonComesBeforeTheTitleAndReportsATap() {
        var taps = 0
        show { ScreenHeader("Edit preset", back = ScreenHeaderBack("Back to presets", onClick = { taps++ })) }
        val back = button("Back to presets")
        back.assertLeftPositionInRootIsEqualTo(16.dp)
        assertEquals(Role.Button, back.fetchSemanticsNode().config[SemanticsProperties.Role])
        composeRule.onNodeWithText("Edit preset").assertLeftPositionInRootIsEqualTo(72.dp)
        back.performClick()
        assertEquals(1, taps)
    }

    // COMP-101: the arrow's head is in the start half of the icon; in RTL, the other half.
    @Test
    fun theBackArrowPointsToTheStart() {
        show { ScreenHeader("Edit", back = ScreenHeaderBack("Back", onClick = {})) }
        val (start, end) = inkAboveTheShaft()
        assertTrue("left-to-right: expected the head on the left, got $start left and $end right", start > end * 2)
    }

    // COMP-101
    @Test
    fun theBackArrowMirrorsRightToLeft() {
        show(LayoutDirection.Rtl) { ScreenHeader("Edit", back = ScreenHeaderBack("Back", onClick = {})) }
        val (left, right) = inkAboveTheShaft()
        assertTrue("right-to-left: expected the head on the right, got $left left and $right right", right > left * 2)
    }

    /**
     * The `fg` pixels in the left and right halves of the back button's 24dp icon, above its shaft
     * (the icon's top 10dp): the arrow's head is the only ink there.
     */
    private fun inkAboveTheShaft(): Pair<Int, Int> {
        val image = button("Back").captureNode()
        val pixels = image.toPixelMap()
        // The 24dp icon is centred in the 48dp target: it starts 12dp in.
        val iconLeft = (12 * density).toInt()
        val half = (12 * density).toInt()
        val rows = (12 * density).toInt() until (22 * density).toInt()
        fun count(columns: IntRange) = columns.sumOf { x -> rows.count { y -> isNear(pixels[x, y], colors.fg, 40) } }
        return count(iconLeft until iconLeft + half) to count(iconLeft + half until iconLeft + 2 * half)
    }

    // COMP-101
    @Test
    fun aBlankBackDescriptionFails() {
        composeRule.assertFailsToCompose("contentDescription") {
            ScreenHeader("Edit", back = ScreenHeaderBack(" ", onClick = {}))
        }
    }

    // COMP-102
    @Test
    fun anIconActionIsAStatusIconButtonThatReportsATap() {
        var taps = 0
        show { ScreenHeader("Presets", action = ScreenHeaderAction.Icon(SquareIcon, "Settings", onClick = { taps++ })) }
        val action = button("Settings")
        action.assertTouchTargetAtLeast(48.dp)
        val image = action.captureNode()
        assertColorNear("icon", colors.fg, image.centre())
        // Inside the 38dp circle, outside the 24dp icon: chip.
        assertColorNear("circle", colors.chip, image.pixelAt(24.dp, 8.dp, density))
        action.performClick()
        assertEquals(1, taps)
    }

    // COMP-102
    @Test
    fun aTextActionIsFgBodyStrongOnAChipFill() {
        var taps = 0
        show { ScreenHeader("Edit preset", action = ScreenHeaderAction.TextAction("Save", onClick = { taps++ })) }
        val style = composeRule.textStyleOf("Save")
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.bodyStrong.fontWeight, style.fontWeight)
        val action = composeRule.onNode(hasText("Save") and hasClickAction())
        action.assertTouchTargetAtLeast(48.dp)
        assertEquals(Role.Button, action.fetchSemanticsNode().config[SemanticsProperties.Role])
        val image = action.captureNode()
        // 8dp in from the left, halfway down: inside the 40dp drawn button, clear of the label.
        assertColorNear("fill", colors.chip, image.pixelAt(8.dp, (image.height / 2 / density).dp, density))
        assertTrue("the button is at least 58dp wide", image.width / density >= 58f - 0.5f)
        action.performClick()
        assertEquals(1, taps)
    }

    // COMP-102, COMP-023
    @Test
    fun aDisabledActionIgnoresTapsAndDrawsAtTheDisabledOpacity() {
        var taps = 0
        show {
            Box {
                ScreenHeader("A", action = ScreenHeaderAction.TextAction("Save", onClick = { taps++ }, enabled = false))
            }
        }
        val action = composeRule.onNode(hasText("Save") and hasClickAction())
        action.assertIsNotEnabled()
        action.performClick()
        assertEquals(0, taps)
        assertEquals(colors.fg.copy(alpha = 0.38f), composeRule.textStyleOf("Save").color)
        val image = action.captureNode()
        assertColorNear(
            "fill",
            disabled(colors.chip, behind = colors.bg),
            image.pixelAt(8.dp, (image.height / 2 / density).dp, density),
        )
    }

    // COMP-102
    @Test
    fun aDisabledIconActionIgnoresTaps() {
        var taps = 0
        show {
            ScreenHeader("A", action = ScreenHeaderAction.Icon(SquareIcon, "Settings", onClick = { taps++ }, enabled = false))
        }
        button("Settings").assertIsNotEnabled().performClick()
        assertEquals(0, taps)
    }

    // COMP-102
    @Test
    fun anEnabledTextActionReportsEnabled() {
        show { ScreenHeader("A", action = ScreenHeaderAction.TextAction("Save", onClick = {})) }
        composeRule.onNode(hasText("Save") and hasClickAction()).assertIsEnabled()
    }

    // COMP-102
    @Test
    fun aBlankIconActionDescriptionFails() {
        composeRule.assertFailsToCompose("contentDescription") {
            ScreenHeader("A", action = ScreenHeaderAction.Icon(SquareIcon, "", onClick = {}))
        }
    }

    // COMP-103
    @Test
    fun theTitleIsAHeading() {
        show { ScreenHeader("Presets", back = ScreenHeaderBack("Back", onClick = {})) }
        val heading = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        assertEquals(listOf("Presets"), heading.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text })
    }

    /** The layout the text node showing [text] was given: its lines and whether one was cut short. */
    private fun layoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        composeRule.onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }

    // COMP-100: a title wider than its space is one line, cut short, and the header stays 72dp.
    @Test
    fun aLongTitleIsOneLineCutShortWithAnEllipsis() {
        show {
            ScreenHeader(
                LONG_TITLE,
                Modifier.testTag(TAG),
                back = ScreenHeaderBack("Back", onClick = {}),
                actions = listOf(
                    ScreenHeaderAction.Icon(SquareIcon, "Refresh", onClick = {}),
                    ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {}),
                ),
            )
        }
        val layout = layoutOf(LONG_TITLE)
        assertEquals(1, layout.lineCount)
        assertTrue("the title is cut short", layout.isLineEllipsized(0))
        header().assertHeightIsEqualTo(72.dp)
    }

    // COMP-104: Meta in dim, directly above the title and starting where it starts.
    @Test
    fun theOverlineIsMetaDimDirectlyAboveTheTitle() {
        show {
            ScreenHeader("Journal", back = ScreenHeaderBack("Back", onClick = {}), overline = "On the road: Lake Tahoe")
        }
        val style = composeRule.textStyleOf("On the road: Lake Tahoe")
        assertEquals(colors.dim, style.color)
        assertEquals(ColdfrontTypography.Default.meta.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.meta.fontWeight, style.fontWeight)
        val overline = composeRule.onNodeWithText("On the road: Lake Tahoe").getUnclippedBoundsInRoot()
        val title = composeRule.onNodeWithText("Journal").getUnclippedBoundsInRoot()
        assertDpNear("overline's start", title.left, overline.left)
        assertDpNear("the title starts where the overline ends", overline.bottom, title.top)
    }

    // COMP-104: both lines fit the 48dp, centred in it: the header stays 72dp.
    @Test
    fun theOverlineAndTheTitleAreCentredInTheSeventyTwoHighHeader() {
        show {
            ScreenHeader(
                "Chores",
                Modifier.testTag(TAG),
                overline = "The Winters household",
                actions = listOf(ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {})),
            )
        }
        header().assertHeightIsEqualTo(72.dp)
        val overline = composeRule.onNodeWithText("The Winters household").getUnclippedBoundsInRoot()
        val title = composeRule.onNodeWithText("Chores").getUnclippedBoundsInRoot()
        // As much space above the overline as below the title, inside the 12dp padding, within
        // the half dp a centred odd height rounds by.
        val above = overline.top - 12.dp
        val below = 60.dp - title.bottom
        assertTrue("$above above the overline, $below below the title", abs((above - below).value) <= 1f)
    }

    // COMP-104: one line, cut short, like the title.
    @Test
    fun aLongOverlineIsOneLineCutShortWithAnEllipsis() {
        val overline = "On the road: $LONG_TITLE"
        show { ScreenHeader("Journal", overline = overline) }
        val layout = layoutOf(overline)
        assertEquals(1, layout.lineCount)
        assertTrue("the overline is cut short", layout.isLineEllipsized(0))
    }

    // COMP-104, COMP-103: read before the title, and only the title is a heading.
    @Test
    fun theOverlineIsReadBeforeTheTitleAndIsNotAHeading() {
        show { ScreenHeader("Journal", overline = "On the road: Lake Tahoe") }
        val heading = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        assertEquals(listOf("Journal"), heading.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text })
        val texts = composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
            .fetchSemanticsNodes()
            .flatMap { node -> node.config[SemanticsProperties.Text].map { it.text } }
        assertEquals(listOf("On the road: Lake Tahoe", "Journal"), texts)
    }

    // COMP-104
    @Test
    fun aBlankOverlineFails() {
        composeRule.assertFailsToCompose("overline") { ScreenHeader("Journal", overline = " ") }
    }

    // COMP-105: in order toward the end edge, 4dp between targets, 8dp after the title.
    @Test
    fun actionsAreDrawnInOrderTowardTheEndEdge() {
        show { ScreenHeader("Chores", actions = choresActions()) }
        val account = button("Account").getUnclippedBoundsInRoot()
        val bell = button("Notifications").getUnclippedBoundsInRoot()
        val add = button("Add chore").getUnclippedBoundsInRoot()
        assertDpNear("the last action's end", HeaderWidth - 16.dp, add.right)
        assertDpNear("between the bell and Add chore", add.left - 4.dp, bell.right)
        assertDpNear("between the account and the bell", bell.left - 4.dp, account.right)
        val title = composeRule.onNodeWithText("Chores").getUnclippedBoundsInRoot()
        assertDpNear("title's end", account.left - 8.dp, title.right)
    }

    // COMP-105: right to left, the last action is at the left edge.
    @Test
    fun actionsMirrorRightToLeft() {
        show(LayoutDirection.Rtl) { ScreenHeader("Chores", actions = choresActions()) }
        val account = button("Account").getUnclippedBoundsInRoot()
        val add = button("Add chore").getUnclippedBoundsInRoot()
        assertDpNear("the last action's left", 16.dp, add.left)
        assertTrue("the first action is right of the last", account.left > add.right)
    }

    // COMP-105: each action reports its own tap, once.
    @Test
    fun eachActionReportsItsOwnTap() {
        val taps = mutableListOf<String>()
        show { ScreenHeader("Chores", actions = choresActions { taps += it }) }
        button("Notifications").performClick()
        button("Add chore").performClick()
        button("Account").performClick()
        assertEquals(listOf("Notifications", "Add chore", "Account"), taps)
    }

    // COMP-105: `action = a` is `actions = listOf(a)`.
    @Test
    fun oneActionDrawsAsAListOfOne() {
        show { ScreenHeader("Presets", actions = listOf(ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {}))) }
        val bounds = button("Settings").getUnclippedBoundsInRoot()
        assertDpNear("action's end", HeaderWidth - 16.dp, bounds.right)
        val title = composeRule.onNodeWithText("Presets").getUnclippedBoundsInRoot()
        assertDpNear("title's end", HeaderWidth - 16.dp - 48.dp - 8.dp, title.right)
    }

    // COMP-105
    @Test
    fun aFourthActionFails() {
        composeRule.assertFailsToCompose("three") {
            ScreenHeader("Chores", actions = choresActions() + ScreenHeaderAction.TextAction("Save", onClick = {}))
        }
    }

    // COMP-105
    @Test
    fun anActionTogetherWithActionsFails() {
        composeRule.assertFailsToCompose("actions") {
            ScreenHeader(
                "Chores",
                action = ScreenHeaderAction.TextAction("Save", onClick = {}),
                actions = listOf(ScreenHeaderAction.Icon(BarsIcon, "Settings", onClick = {})),
            )
        }
    }

    // COMP-106: the badge is drawn on the button, and said after its description.
    @Test
    fun anIconActionsBadgeIsDrawnAndSaidAfterItsDescription() {
        show {
            ScreenHeader(
                "Chores",
                actions = listOf(
                    ScreenHeaderAction.Icon(BarsIcon, "Notifications", onClick = {}, badge = Badge.Count(3, "3 unread notifications")),
                ),
            )
        }
        val node = button("Notifications").fetchSemanticsNode()
        assertEquals(listOf("Notifications", "3 unread notifications"), node.config[SemanticsProperties.ContentDescription])
        // COMP-227: a count's pill starts at the icon's centre, the button's, and grows to the end.
        val count = composeRule.onNode(hasContentDescription("3 unread notifications"), useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        val action = button("Notifications").getUnclippedBoundsInRoot()
        assertDpNear("the count starts at the icon's centre", (action.left + action.right) / 2, count.left)
    }

    // COMP-107: a tap only reports; the caller's `expanded` is what opens the menu.
    @Test
    fun aMenuActionOpensNothingItselfAndTheCallersExpandedOpensIt() {
        var expanded by mutableStateOf(false)
        var taps = 0
        show {
            ScreenHeader(
                "Chores",
                actions = listOf(
                    ScreenHeaderAction.Icon(
                        SquareIcon,
                        "Account",
                        onClick = { taps++ },
                        menu = ScreenHeaderMenu(expanded, onDismissRequest = {}) {
                            DropdownMenuItem("Log out", onClick = {})
                        },
                    ),
                ),
            )
        }
        composeRule.onNode(isPopup()).assertDoesNotExist()
        button("Account").performClick()
        assertEquals(1, taps)
        composeRule.onNode(isPopup()).assertDoesNotExist()
        expanded = true
        composeRule.onNode(isPopup()).assertExists()
        composeRule.onNodeWithText("Log out").assertExists()
    }

    // COMP-107: at the end edge, the menu opens below the button with their end edges aligned.
    @Test
    fun aMenuOpensBelowItsActionWithTheirEndEdgesAligned() {
        var dismissals = 0
        show {
            ScreenHeader(
                "Chores",
                actions = listOf(
                    ScreenHeaderAction.Icon(
                        SquareIcon,
                        "Account",
                        onClick = {},
                        menu = ScreenHeaderMenu(expanded = true, onDismissRequest = { dismissals++ }) {
                            DropdownMenuItem("Log out", onClick = {})
                        },
                    ),
                ),
            )
        }
        val anchor = button("Account").fetchSemanticsNode().boundsInWindow
        val window = (composeRule.onNode(isPopup()).fetchSemanticsNode().root as ViewRootForTest).view.rootView
        val params = window.layoutParams as WindowManager.LayoutParams
        assertEquals("y", anchor.bottom.toInt(), params.y)
        val popupWidth = composeRule.onNode(isPopup()).fetchSemanticsNode().size.width
        assertTrue("end edges: ${params.x} + $popupWidth vs ${anchor.right}", abs(params.x + popupWidth - anchor.right.toInt()) <= 1)
        composeRule.onNodeWithText("Log out").assertExists()
        // COMP-203: the back gesture reaches the menu, which reports it.
        composeRule.runOnUiThread {
            window.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK))
            window.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BACK))
        }
        composeRule.waitForIdle()
        assertEquals(1, dismissals)
    }

    private fun choresActions(onTap: (String) -> Unit = {}) = listOf(
        ScreenHeaderAction.Icon(SquareIcon, "Account", onClick = { onTap("Account") }),
        ScreenHeaderAction.Icon(BarsIcon, "Notifications", onClick = { onTap("Notifications") }),
        ScreenHeaderAction.Icon(PlusIcon, "Add chore", onClick = { onTap("Add chore") }),
    )

    private companion object {
        const val TAG = "header"
        val HeaderWidth = 360.dp
        const val LONG_TITLE = "License plate bingo with the whole family in the car"
    }
}
