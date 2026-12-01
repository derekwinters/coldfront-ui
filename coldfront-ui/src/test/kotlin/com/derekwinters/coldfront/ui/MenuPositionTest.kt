package com.derekwinters.coldfront.ui

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Where a menu opens against its anchor (docs/spec/components.md, COMP-201), as [menuPosition]
 * places it in the popup's window, in pixels: a 400 by 800 window with a 48px margin.
 */
class MenuPositionTest {

    private val window = IntSize(400, 800)
    private val menu = IntSize(160, 200)

    private fun place(anchor: IntRect, size: IntSize = menu, direction: LayoutDirection = LayoutDirection.Ltr) =
        menuPosition(anchor, window, direction, size, margin = MARGIN)

    // COMP-201: below the anchor, start edges aligned.
    @Test
    fun theMenuOpensBelowTheAnchorAtItsStartEdge() {
        assertEquals(IntOffset(40, 148), place(IntRect(40, 100, 88, 148)))
    }

    // COMP-201: in a right-to-left layout the start edge is the right.
    @Test
    fun inARightToLeftLayoutTheMenuAlignsTheAnchorsRightEdge() {
        assertEquals(IntOffset(300 - 160, 148), place(IntRect(252, 100, 300, 148), direction = LayoutDirection.Rtl))
    }

    // COMP-201: an anchor at the window's end (an overflow button at the top right) ends the menu there.
    @Test
    fun aMenuThatWouldPassTheWindowsEndAlignsTheAnchorsEndEdge() {
        assertEquals(IntOffset(392 - 160, 56), place(IntRect(344, 8, 392, 56)))
    }

    // COMP-201: and the same in a right-to-left layout, against the left of the window.
    @Test
    fun inARightToLeftLayoutAMenuThatWouldPassTheLeftAlignsTheAnchorsLeftEdge() {
        assertEquals(IntOffset(8, 56), place(IntRect(8, 8, 56, 56), direction = LayoutDirection.Rtl))
    }

    // COMP-201: neither alignment fits, so the menu moves just far enough to lie inside the window.
    @Test
    fun aMenuThatFitsNeitherWayIsMovedInsideTheWindow() {
        val wide = IntSize(380, 200)
        assertEquals(IntOffset(400 - 380, 148), place(IntRect(100, 100, 148, 148), size = wide))
        assertEquals(IntOffset(0, 148), place(IntRect(100, 100, 148, 148), size = wide, direction = LayoutDirection.Rtl))
    }

    // COMP-201: a menu wider than the window starts at its start.
    @Test
    fun aMenuWiderThanTheWindowStartsAtTheWindowsLeft() {
        assertEquals(IntOffset(0, 148), place(IntRect(100, 100, 148, 148), size = IntSize(500, 200)))
    }

    // COMP-201: below would come within the margin of the bottom, so it opens above.
    @Test
    fun aMenuWithNoRoomBelowOpensAbove() {
        assertEquals(IntOffset(40, 600 - 200), place(IntRect(40, 600, 88, 648)))
    }

    // COMP-201: exactly at the margin still fits below.
    @Test
    fun aMenuThatReachesTheMarginExactlyStillOpensBelow() {
        assertEquals(IntOffset(40, 552), place(IntRect(40, 504, 88, 552), size = IntSize(160, 800 - 48 - 552)))
    }

    // COMP-201: no room either way, so its top is the margin.
    @Test
    fun aMenuWithNoRoomEitherWayKeepsTheMarginAtTheTop() {
        val tall = IntSize(160, 600)
        assertEquals(IntOffset(40, MARGIN), place(IntRect(40, 300, 88, 348), size = tall))
    }

    // COMP-201: the provider Compose UI's Popup calls is the same rule at the margin it was given.
    @Test
    fun thePositionProviderPlacesByTheRule() {
        val anchor = IntRect(40, 100, 88, 148)
        val provider = MenuPositionProvider(MARGIN)
        assertEquals(place(anchor), provider.calculatePosition(anchor, window, LayoutDirection.Ltr, menu))
    }

    private companion object {
        const val MARGIN = 48
    }
}
