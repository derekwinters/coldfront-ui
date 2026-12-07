package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** `Banner` (docs/spec/components.md §24, COMP-250 to COMP-253), inside a theme of [TestColors]. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class BannerTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private fun show(content: @Composable () -> Unit) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Column(Modifier.width(Width).background(colors.bg)) { content() }
            }
        }
    }

    private fun banner() = composeRule.onNodeWithTag(BANNER)

    private fun bounds(tag: String) = composeRule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

    // COMP-250: a chip row as wide as the column, radius.card corners: 2dp in from a corner is the
    // screen's bg, 5dp in is chip, and the edges are chip right up to the edge, with no outline.
    @Test
    fun theBannerIsARowWithCardCornersAsWideAsAllowed() {
        show { Banner("Offline", Modifier.testTag(BANNER)) }
        val box = banner().getUnclippedBoundsInRoot()
        assertDpNear("as wide as allowed", Width, box.right - box.left)
        val image = banner().captureNode()
        assertColorNear("outside the corner", colors.bg, image.pixelAt(2.dp, 2.dp, density))
        assertColorNear("inside the corner", colors.chip, image.pixelAt(5.dp, 5.dp, density))
        assertColorNear("the top edge, no outline", colors.chip, image.pixelAt(200.dp, 0.dp, density))
        assertColorNear("the end edge, no outline", colors.chip, image.pixelAt(Width - 1.dp, 24.dp, density))
    }

    // COMP-250: spacing.md, the 24dp icon, spacing.md, the text filling the row, then the action
    // spacing.xs from the end; all three centred vertically.
    @Test
    fun theIconTextAndActionAreLaidOutInOrder() {
        show {
            Banner(
                "Notifications are off",
                Modifier.testTag(BANNER),
                tone = BannerTone.Warning,
                action = BannerAction("Enable") {},
            )
        }
        val box = banner().getUnclippedBoundsInRoot()
        val text = composeRule.onNodeWithText("Notifications are off", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val action = composeRule.onNode(hasText("Enable") and hasClickAction()).getUnclippedBoundsInRoot()
        assertDpNear("the text starts after the padding, the icon and the gap", box.left + 12.dp + 24.dp + 12.dp, text.left)
        assertDpNear("the action ends spacing.xs from the end", box.right - 4.dp, action.right)
        assertTrue("the text ends before the action", text.right <= action.left + 0.5.dp)
        assertDpNear("the action is centred", centre(box.top, box.bottom), centre(action.top, action.bottom))
        assertDpNear("the text is centred", centre(box.top, box.bottom), centre(text.top, text.bottom))
        // The icon: 12dp in from the start and centred, so its middle is the warning colour.
        val image = banner().captureNode()
        val middle = (box.bottom - box.top) / 2
        assertColorNear("the icon, centred, after spacing.md", colors.warning, image.pixelAt(12.dp + 6.dp, middle + 7.dp, density))
        assertColorNear("no icon before spacing.md", colors.chip, image.pixelAt(6.dp, middle, density))
    }

    // COMP-250: without an action the text ends spacing.md from the end.
    @Test
    fun withoutAnActionTheTextIsPaddedMediumAtTheEnd() {
        show {
            Banner("Offline — showing the saved journal; new posts will sync later", Modifier.testTag(BANNER), tone = BannerTone.Error)
        }
        val box = banner().getUnclippedBoundsInRoot()
        val text = composeRule.onNodeWithText("Offline", substring = true, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertDpNear("the text fills the row to spacing.md from the end", box.right - 12.dp, text.right)
    }

    // COMP-250: Body in fg, and a long text wraps rather than being cut, padded spacing.md above and below.
    @Test
    fun theTextIsBodyInFgAndWraps() {
        val long = "Exact alarms aren't allowed, so reminders may arrive a few minutes late."
        show { Banner(long, Modifier.testTag(BANNER), tone = BannerTone.Warning, action = BannerAction("Allow") {}) }
        val style = composeRule.textStyleOf(long)
        assertEquals(colors.fg, style.color)
        assertEquals(ColdfrontTypography.Default.body.fontSize, style.fontSize)
        assertEquals(ColdfrontTypography.Default.body.fontWeight, style.fontWeight)
        val box = banner().getUnclippedBoundsInRoot()
        val text = composeRule.onNodeWithText(long, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("more than one line of Body: ${text.bottom - text.top}", text.bottom - text.top > 30.dp)
        assertDpNear("spacing.md above", box.top + 12.dp, text.top)
        assertDpNear("spacing.md below", box.bottom - 12.dp, text.bottom)
    }

    // COMP-250: one line of Body and its padding is 48dp; nothing is shorter than the touch target.
    @Test
    fun aOneLineBannerIsATouchTargetTall() {
        show {
            Banner("Saved", Modifier.testTag(BANNER), tone = BannerTone.Success)
            Banner("No active road trip.", Modifier.testTag(SECOND), action = BannerAction("New trip") {})
        }
        for (tag in listOf(BANNER, SECOND)) {
            val box = composeRule.onNodeWithTag(tag).getUnclippedBoundsInRoot()
            assertDpNear("$tag height", 48.dp, box.bottom - box.top)
        }
    }

    // COMP-251
    @Test
    fun onAScreenTheBannerRestsOnChip() {
        show { Banner("Offline", Modifier.testTag(BANNER)) }
        assertColorNear("fill", colors.chip, banner().captureNode().pixelAt(Width / 2, 2.dp, density))
    }

    // COMP-251: in a card the banner is bg, and around it is the card's chip.
    @Test
    fun inACardTheBannerRestsOnBg() {
        show { Card { Banner("Offline", Modifier.testTag(BANNER)) } }
        val image = banner().captureNode()
        assertColorNear("fill", colors.bg, image.pixelAt(100.dp, 2.dp, density))
        assertColorNear("outside its corner, the card", colors.chip, image.pixelAt(1.dp, 1.dp, density))
    }

    // COMP-251
    @Test
    fun inADialogTheBannerRestsOnBg() {
        show {
            DialogPanel(
                title = "Import",
                confirmText = "Close",
                onConfirm = {},
                onCancel = {},
                text = null,
                content = { Banner("Import failed", Modifier.testTag(BANNER), tone = BannerTone.Error) },
            )
        }
        assertColorNear("fill", colors.bg, banner().captureNode().pixelAt(100.dp, 2.dp, density))
    }

    // COMP-252
    @Test
    fun theTonesAreInfoSuccessWarningAndError() {
        assertEquals(listOf("Info", "Success", "Warning", "Error"), BannerTone.entries.map { it.name })
    }

    // COMP-252: (6, 19) on the icon's 24-unit grid is inside the circle and the triangle alike, and
    // clear of every mark.
    @Test
    fun eachToneDrawsItsIconInItsRole() {
        val expected = mapOf(
            BannerTone.Info to colors.accent,
            BannerTone.Success to colors.success,
            BannerTone.Warning to colors.warning,
            BannerTone.Error to colors.destructive,
        )
        show { for (tone in BannerTone.entries) Banner(tone.name, Modifier.testTag(tone.name), tone = tone) }
        for ((tone, color) in expected) {
            val image = composeRule.onNodeWithTag(tone.name).captureNode()
            assertColorNear("$tone icon", color, image.pixelAt(IconStart + 6.dp, IconTop + 19.dp, density))
        }
    }

    // COMP-252: the mark is cut out: the i's stem, the check's stroke, the exclamation's bar.
    @Test
    fun theMarkInEachIconShowsTheFillBehindIt() {
        val marks = mapOf(
            BannerTone.Info to (12.dp to 14.dp),
            BannerTone.Success to (10.dp to 15.5.dp),
            BannerTone.Warning to (12.dp to 12.dp),
            BannerTone.Error to (12.dp to 10.dp),
        )
        show { for (tone in BannerTone.entries) Banner(tone.name, Modifier.testTag(tone.name), tone = tone) }
        for ((tone, point) in marks) {
            val image = composeRule.onNodeWithTag(tone.name).captureNode()
            assertColorNear("$tone mark", colors.chip, image.pixelAt(IconStart + point.first, IconTop + point.second, density), tolerance = 40)
        }
    }

    // COMP-252
    @Test
    fun theDefaultToneIsInfo() {
        show { Banner("No active road trip.", Modifier.testTag(BANNER)) }
        val image = banner().captureNode()
        assertColorNear("icon", colors.accent, image.pixelAt(IconStart + 6.dp, IconTop + 19.dp, density))
    }

    // COMP-253: one text node, a polite live region; nothing for the icon; no click on the banner.
    @Test
    fun theTextIsOnePoliteLiveRegionAndTheIconAddsNoNode() {
        show { Banner("Offline", Modifier.testTag(BANNER), tone = BannerTone.Error) }
        val text = composeRule.onNodeWithText("Offline").fetchSemanticsNode().config
        assertEquals(LiveRegionMode.Polite, text[SemanticsProperties.LiveRegion])
        composeRule.onAllNodesWithText("Offline").assertCountEquals(1)
        val all = composeRule.onNodeWithTag(BANNER, useUnmergedTree = true).fetchSemanticsNode()
        assertFalse(
            "no node carries a content description",
            generateSequence(listOf(all)) { level -> level.flatMap { it.children }.takeIf { it.isNotEmpty() } }
                .flatten()
                .any { SemanticsProperties.ContentDescription in it.config },
        )
        composeRule.onAllNodes(hasClickAction()).assertCountEquals(0)
    }

    // COMP-253: the action is a Button of its own, the only click there is, and a tap calls it once.
    @Test
    fun theActionIsAButtonAndTheOnlyThingThatTakesATap() {
        var taps = 0
        show { Banner("Notifications are off", tone = BannerTone.Warning, action = BannerAction("Enable") { taps++ }) }
        composeRule.onAllNodes(hasClickAction()).assertCountEquals(1)
        val action = composeRule.onNode(hasClickAction())
        assertEquals(Role.Button, action.fetchSemanticsNode().config[SemanticsProperties.Role])
        assertEquals(listOf("Enable"), action.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text })
        action.performClick()
        assertEquals(1, taps)
    }

    // COMP-253
    @Test
    fun aBlankTextFails() = composeRule.assertFailsToCompose("banner's text") { Banner(" ") }

    // COMP-253
    @Test
    fun aBlankActionLabelFails() = composeRule.assertFailsToCompose("banner's action label") {
        Banner("Offline", action = BannerAction("") {})
    }

    private fun centre(top: Dp, bottom: Dp): Dp = (top + bottom) / 2

    private companion object {
        const val BANNER = "banner"
        const val SECOND = "second"
        val Width = 360.dp

        // A one-line banner is 48dp tall, so its 24dp icon starts 12dp in from the start and the top.
        val IconStart = 12.dp
        val IconTop = 12.dp
    }
}
