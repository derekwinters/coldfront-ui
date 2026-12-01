package com.derekwinters.coldfront.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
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
import kotlin.math.hypot

/**
 * `Badge` on a navigation bar item and on a `StatusIconButton` (docs/spec/components.md, COMP-227
 * to COMP-229), inside a theme of [TestColors], in a 360 by 720dp window. An item's icon is the 24dp
 * square whose centre is its label's horizontal centre and 20dp above the label's top (the
 * indicator ends 4dp above the label and is 32dp tall). A badge is found by its description in the
 * unmerged tree, where it is its own node.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h720dp")
class BadgeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val colors = TestColors
    private val density get() = composeRule.density.density

    private val labels = listOf("Dashboard", "Chores", "Users")

    /** A bar of [labels] whose item "Chores" carries [badge]; [selectedIndex] is selected. */
    private fun showBar(badge: Badge, selectedIndex: Int = 0, direction: LayoutDirection = LayoutDirection.Ltr) {
        composeRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                ColdfrontTheme(colors = colors) {
                    NavigationBarLayout(
                        items = labels.map { NavigationBarItem(it, SquareIcon, badge = if (it == "Chores") badge else null) },
                        selectedIndex = selectedIndex,
                        onSelect = {},
                    ) {}
                }
            }
        }
    }

    /** The centre of the "Chores" item's icon. */
    private fun choresIconCentre(): Pair<Dp, Dp> {
        val label = composeRule.onNodeWithText("Chores", useUnmergedTree = true).getUnclippedBoundsInRoot()
        return (label.left + label.right) / 2 to (label.top - 20.dp)
    }

    private fun badgeBounds(description: String) =
        composeRule.onNode(hasContentDescription(description), useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun pixel(x: Dp, y: Dp) = composeRule.onRoot().captureNode().pixelAt(x, y, density)

    // COMP-227: 6dp, destructive, its top end corner on the icon's.
    @Test
    fun aDotIsADestructiveCircleAtTheIconsTopEndCorner() {
        showBar(Badge.Dot("Filters set"))
        val (x, y) = choresIconCentre()
        val dot = badgeBounds("Filters set")
        assertDpNear("dot's end", x + 12.dp, dot.right)
        assertDpNear("dot's top", y - 12.dp, dot.top)
        assertDpNear("dot's width", 6.dp, dot.right - dot.left)
        assertDpNear("dot's height", 6.dp, dot.bottom - dot.top)
        assertColorNear("the dot's centre", colors.destructive, pixel(x + 9.dp, y - 9.dp))
    }

    // COMP-227: from the icon's centre across, 4dp above its top, at least 18dp, destructive, ringed.
    @Test
    fun aCountIsItsNumberOnADestructivePillFromTheIconsCentre() {
        showBar(Badge.Count(3, "3 chores due now"))
        val (x, y) = choresIconCentre()
        val badge = badgeBounds("3 chores due now")
        assertDpNear("start at the icon's centre", x, badge.left)
        assertDpNear("top 4dp above the icon", y - 16.dp, badge.top)
        assertDpNear("height", 18.dp, badge.bottom - badge.top)
        assertDpNear("width, one digit", 18.dp, badge.right - badge.left)
        assertColorNear("the fill, beside the digit", colors.destructive, pixel(x + 2.dp, y - 7.dp))
        // Over the dim icon, just outside the badge's start edge: the chip ring, not the icon.
        assertColorNear("the ring over the icon", colors.chip, pixel(x - 1.dp, y - 7.dp))
        assertColorNear("past the ring, the icon", colors.dim, pixel(x - 4.dp, y - 7.dp))
    }

    // COMP-227: drawn side by side on four buttons, 99+ for anything above 99.
    @Test
    fun aCountAboveNinetyNineShowsNinetyNinePlus() {
        val counts = listOf(9, 99, 100, 5000)
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                androidx.compose.foundation.layout.Row(Modifier.background(colors.bg).padding(16.dp)) {
                    counts.forEach { count ->
                        StatusIconButton(SquareIcon, "Count $count", onClick = {}, badge = Badge.Count(count, "badge $count"))
                    }
                }
            }
        }
        val widths = counts.map { badgeBounds("badge $it").let { b -> b.right - b.left } }
        assertTrue("two digits are wider than one: $widths", widths[1] > widths[0])
        assertTrue("99+ is wider than 99: $widths", widths[2] > widths[1])
        assertDpNear("5000 is drawn as 99+, as 100 is", widths[2], widths[3])
    }

    // COMP-227: the count's ink is bg here, which contrasts more with TestColors' magenta than fg.
    @Test
    fun aCountsTextIsMetaInTheMoreContrastingOfFgAndBg() {
        showBar(Badge.Count(88, "88 due"))
        val bounds = badgeBounds("88 due")
        val image = composeRule.onRoot().captureNode()
        val xs = (bounds.left.value.toInt() + 4)..(bounds.right.value.toInt() - 4)
        val ys = (bounds.top.value.toInt() + 3)..(bounds.bottom.value.toInt() - 3)
        assertTrue("the digits are drawn in bg", image.anyPixelNear(colors.bg, xs, ys, density, tolerance = 40))
        assertFalse("nothing is drawn in fg", image.anyPixelNear(colors.fg, xs, ys, density, tolerance = 40))
    }

    // COMP-227: on the selected item the badge sits on the accent indicator; its ring parts them.
    @Test
    fun aBadgeOnTheSelectedIndicatorKeepsItsChipRing() {
        showBar(Badge.Dot("Filters set"), selectedIndex = 1)
        val (x, y) = choresIconCentre()
        // The dot's centre is (x + 9, y - 9) with a 3dp radius; the ring reaches 5dp from it.
        assertColorNear("the dot", colors.destructive, pixel(x + 9.dp, y - 9.dp))
        assertColorNear("the ring, above the dot", colors.chip, pixel(x + 9.dp, y - 13.dp))
        assertColorNear("past the ring, the indicator", colors.accent, pixel(x + 9.dp, y - 15.dp))
    }

    // COMP-227: right to left, the count's start edge is still the icon's centre, now its right edge.
    @Test
    fun aCountGrowsTowardTheStartInARightToLeftLayout() {
        showBar(Badge.Count(3, "3 chores due now"), direction = LayoutDirection.Rtl)
        val (x, _) = choresIconCentre()
        val badge = badgeBounds("3 chores due now")
        assertDpNear("its right edge at the icon's centre", x, badge.right)
    }

    // COMP-228: the item says its label and the badge's description; the number is not a node.
    @Test
    fun anItemSaysItsBadgesDescriptionAndNotItsNumber() {
        showBar(Badge.Count(3, "3 chores due now"))
        val isTab = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab)
        val item = composeRule.onNode(hasText("Chores") and isTab).fetchSemanticsNode()
        assertEquals(listOf("3 chores due now"), item.config[SemanticsProperties.ContentDescription])
        assertEquals(0, composeRule.onAllNodesWithText("3", useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    // COMP-228
    @Test
    fun aBlankDotDescriptionFails() = assertFails("contentDescription") { Badge.Dot("") }

    // COMP-228
    @Test
    fun aBlankCountDescriptionFails() = assertFails("contentDescription") { Badge.Count(2, "  ") }

    // COMP-228
    @Test
    fun aCountBelowOneFails() = assertFails("count") { Badge.Count(0, "0 due") }

    private fun assertFails(mentioning: String, block: () -> Unit) {
        val thrown = runCatching(block).exceptionOrNull()
        assertTrue("expected an IllegalArgumentException, got $thrown", thrown is IllegalArgumentException)
        assertTrue(thrown!!.message.orEmpty(), thrown.message.orEmpty().contains(mentioning))
    }

    /** A status icon button at (16, 16): its circle is centred at (40, 40), 19dp in radius. */
    private fun showButton(badge: Badge, enabled: Boolean = true) {
        composeRule.setContent {
            ColdfrontTheme(colors = colors) {
                Box(Modifier.background(colors.bg).padding(16.dp)) {
                    StatusIconButton(SquareIcon, "Notifications", onClick = {}, enabled = enabled, badge = badge)
                }
            }
        }
    }

    /** A point near the badge's top end, inside the badge and outside the button's circle. */
    private fun outsideTheCircle(description: String): Pair<Dp, Dp> {
        val badge = badgeBounds(description)
        val x = badge.right - 9.dp
        val y = badge.top + 2.dp
        assertTrue("the point must be outside the circle", hypot((x - 40.dp).value, (y - 40.dp).value) > 19.5f)
        return x to y
    }

    // COMP-229: placed as on an item, and not clipped by the circle.
    @Test
    fun aStatusIconButtonDrawsItsBadgeOutsideItsCircle() {
        showButton(Badge.Count(88, "88 unread notifications"))
        val badge = badgeBounds("88 unread notifications")
        assertDpNear("start at the icon's centre", 40.dp, badge.left)
        assertDpNear("top 4dp above the icon", 24.dp, badge.top)
        val (x, y) = outsideTheCircle("88 unread notifications")
        assertColorNear("the badge past the circle's edge", colors.destructive, pixel(x, y))
    }

    // COMP-229
    @Test
    fun aStatusIconButtonSaysItsDescriptionThenTheBadges() {
        showButton(Badge.Dot("Filters set"))
        val node = composeRule.onNode(hasClickAction()).fetchSemanticsNode()
        assertEquals(listOf("Notifications", "Filters set"), node.config[SemanticsProperties.ContentDescription])
    }

    // COMP-229, COMP-023
    @Test
    fun aDisabledStatusIconButtonDimsItsBadge() {
        showButton(Badge.Count(88, "88 unread notifications"), enabled = false)
        val (x, y) = outsideTheCircle("88 unread notifications")
        val expected = disabled(colors.destructive, disabled(colors.chip, colors.bg))
        assertColorNear("the badge at the disabled opacity", expected, pixel(x, y), tolerance = 8)
    }
}
