package com.derekwinters.coldfront.ui.chores

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * chores' Kotlin constants as chores-web-android reads them (docs/spec/tokens.md §8, TOK-083).
 * Plain JVM, no Android. Each constant is passed to a parameter of design-tokens' type, so a
 * constant whose type changed fails to compile rather than to assert.
 */
class ChoresTokensTest {

    private fun int(expected: Int, actual: Int) = assertEquals(expected, actual)

    private fun float(expected: Float, actual: Float) = assertEquals(expected, actual)

    // TOK-083: the 56 constants chores-web-android reads (ui/theme/Tokens.kt, ui/ChoresApp.kt and
    // its tests), at design-tokens 0.4.0's values.
    @Test
    fun theConstantsChoresWebAndroidReadsKeepDesignTokensValues() {
        with(ChoresTokens.Space) {
            int(0, NONE); int(2, XXS); int(4, XS); int(8, SM); int(12, MD)
            int(16, LG); int(24, XL); int(32, XXL); int(40, XXXL)
        }
        with(ChoresTokens.Radius) { int(4, XS); int(8, SM); int(12, MD) }
        with(ChoresTokens.Stroke) { int(2, EMPHASIS); int(4, ACCENT_BAR) }
        with(ChoresTokens.Elevation) {
            int(0, ELEVATION_0); int(4, ELEVATION_1); int(8, ELEVATION_2)
            int(12, ELEVATION_3); int(16, ELEVATION_4)
        }
        with(ChoresTokens.Motion) { int(300, DURATION_LG); float(0.92f, SCALE_IN_START) }
        with(ChoresTokens.Size) { int(400, FORM_MAX); int(64, TOPBAR) }
        with(ChoresTokens.Icon) { int(16, SM); int(24, MD); int(40, LG) }
        with(ChoresTokens.Avatar) { int(32, MD); int(40, LG) }
        with(ChoresTokens.Alpha) { float(0.15f, TINT); float(0.7f, MUTED) }
        with(ChoresTokens.Typography) {
            float(20.8f, BRAND_TITLE_SIZE); float(-0.5f, BRAND_TITLE_LETTER_SPACING)
        }
        with(ChoresTokens.Component) {
            int(9999, PILL_BADGE_RADIUS); int(10, PILL_BADGE_PADDING_X); int(4, PILL_BADGE_PADDING_Y)
            float(0.15f, PILL_BADGE_FILL_ALPHA)
            int(16, CHORE_ROW_PADDING_OUTER_X); int(8, CHORE_ROW_PADDING_OUTER_Y)
            int(16, CHORE_ROW_PADDING_INNER); int(20, CHORE_ROW_PADDING_INNER_WITH_BAR)
            int(4, CHORE_ROW_ACCENT_BAR_WIDTH); int(4, CHORE_ROW_ACTION_GAP)
            int(0, CARD_ELEVATION_RESTING); int(2, CARD_ELEVATION_STAT); int(3, CARD_ELEVATION_SELECTED)
            int(64, TOP_BAR_HEIGHT); int(32, TOP_BAR_AVATAR_SIZE)
            int(16, NOTIFICATION_BADGE_SIZE); int(9999, NOTIFICATION_BADGE_RADIUS)
            int(4, NOTIFICATION_BADGE_PADDING_X); int(3, NOTIFICATION_BANNER_ELEVATION)
            int(16, NOTIFICATION_LOG_ROW_PADDING_X); int(8, NOTIFICATION_LOG_ROW_PADDING_Y)
            int(12, NOTIFICATION_LOG_ROW_RADIUS); int(4, NOTIFICATION_LOG_ROW_UNREAD_BAR_WIDTH)
            float(0.1f, NOTIFICATION_LOG_ROW_UNREAD_FILL_ALPHA)
        }
    }

    // TOK-083: the objects are reachable as values under design-tokens' names (chores-web-android
    // refers to `DesignTokens.Elevation` and `DesignTokens.Component` themselves in its KDoc), and
    // they are exactly the eleven of TOK-080.
    @Test
    fun everyObjectIsDesignTokensObject() {
        val objects: List<Any> = listOf(
            ChoresTokens.Space, ChoresTokens.Radius, ChoresTokens.Stroke, ChoresTokens.Elevation,
            ChoresTokens.Motion, ChoresTokens.Size, ChoresTokens.Icon, ChoresTokens.Avatar,
            ChoresTokens.Alpha, ChoresTokens.Typography, ChoresTokens.Component,
        )
        assertEquals(
            listOf(
                "Space", "Radius", "Stroke", "Elevation", "Motion", "Size", "Icon", "Avatar",
                "Alpha", "Typography", "Component",
            ),
            objects.map { it.javaClass.simpleName },
        )
        assertEquals(
            objects.map { it.javaClass.simpleName }.sorted(),
            ChoresTokens.javaClass.declaredClasses.map { it.simpleName }.sorted(),
        )
        objects.forEach { assertSame(ChoresTokens.javaClass, it.javaClass.enclosingClass) }
    }
}
