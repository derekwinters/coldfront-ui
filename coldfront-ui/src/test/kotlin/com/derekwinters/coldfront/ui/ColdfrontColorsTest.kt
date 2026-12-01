package com.derekwinters.coldfront.ui

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** The colour roles (docs/spec/color.md, COLOR-001). Plain JVM. */
class ColdfrontColorsTest {

    private fun grey(level: Int) = Color(level, level, level)

    private val sample = ColdfrontColors(
        bg = grey(1), fg = grey(2), dim = grey(3), line = grey(4), chip = grey(5),
        accent = grey(6), onAccent = grey(7), recovery = grey(8), neutral = grey(9),
        destructive = grey(10), ideal = grey(11), success = grey(12), warning = grey(13),
        points = grey(14),
    )

    // COLOR-001
    @Test
    fun holdsTheFourteenRolesInOrder() {
        val names = Regex("""(\w+)=""").findAll(sample.toString()).map { it.groupValues[1] }.toList()
        assertEquals(
            listOf(
                "bg", "fg", "dim", "line", "chip", "accent", "onAccent", "recovery", "neutral",
                "destructive", "ideal", "success", "warning", "points",
            ),
            names,
        )
        assertEquals(grey(7), sample.onAccent)
        assertEquals(grey(14), sample.points)
    }

    // COLOR-001
    @Test
    fun isAValue() {
        assertEquals(sample, sample.copy())
        assertEquals(sample.hashCode(), sample.copy().hashCode())
        val warmer = sample.copy(accent = Color.Red)
        assertNotEquals(sample, warmer)
        assertEquals(sample, warmer.copy(accent = grey(6)))
    }
}
