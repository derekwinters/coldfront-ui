package com.derekwinters.coldfront.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The spacing scale's values (docs/spec/tokens.md, TOK-001 to TOK-003). Plain JVM, no Android. */
class SpacingTest {

    // TOK-001
    @Test
    fun defaultStepsAreTheFourDpScale() {
        val spacing = Spacing()
        assertEquals(4.dp, spacing.xs)
        assertEquals(8.dp, spacing.sm)
        assertEquals(12.dp, spacing.md)
        assertEquals(16.dp, spacing.lg)
        assertEquals(20.dp, spacing.xl)
        assertEquals(24.dp, spacing.xxl)
        assertEquals(spacing, Spacing.Default)
    }

    // TOK-002
    @Test
    fun defaultStepsArePositiveMultiplesOfFourAndStrictlyIncrease() {
        val d = Spacing.Default
        val steps = listOf(d.xs, d.sm, d.md, d.lg, d.xl, d.xxl)
        steps.forEach { step ->
            assertTrue("$step is not positive", step.value > 0f)
            assertEquals("$step is not a multiple of 4dp", 0f, step.value % 4f)
        }
        steps.zipWithNext().forEach { (smaller, larger) ->
            assertTrue("$smaller is not below $larger", smaller < larger)
        }
    }

    // TOK-003
    @Test
    fun scalesWithTheSameStepsAreEqual() {
        val custom = Spacing(xs = 2.dp, sm = 6.dp, md = 10.dp, lg = 14.dp, xl = 18.dp, xxl = 22.dp)
        assertEquals(custom, Spacing(xs = 2.dp, sm = 6.dp, md = 10.dp, lg = 14.dp, xl = 18.dp, xxl = 22.dp))
        assertEquals(custom.hashCode(), Spacing(2.dp, 6.dp, 10.dp, 14.dp, 18.dp, 22.dp).hashCode())
        assertNotEquals(custom, Spacing.Default)
    }

    // TOK-003
    @Test
    fun copyChangesOnlyTheNamedStep() {
        val wider = Spacing.Default.copy(lg = 32.dp)
        assertEquals(Spacing(xs = 4.dp, sm = 8.dp, md = 12.dp, lg = 32.dp, xl = 20.dp, xxl = 24.dp), wider)
    }
}
