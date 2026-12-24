package com.fitguard.app.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreComponentsLogicTest {
    @Test
    fun clampProgressHandlesNormalAndOutOfRangeValues() {
        assertEquals(0f, clampProgress(0f), 0f)
        assertEquals(0.5f, clampProgress(0.5f), 0f)
        assertEquals(1f, clampProgress(1f), 0f)
        assertEquals(1f, clampProgress(1.4f), 0f)
        assertEquals(0f, clampProgress(-0.2f), 0f)
        assertEquals(0f, clampProgress(Float.NaN), 0f)
        assertEquals(0f, clampProgress(Float.POSITIVE_INFINITY), 0f)
    }

    @Test
    fun goalPercentRoundsAndKeepsOverTargetPercentVisible() {
        assertEquals(0, goalPercent(0f))
        assertEquals(65, goalPercent(0.65f))
        assertEquals(66, goalPercent(0.655f))
        assertEquals(100, goalPercent(1f))
        assertEquals(125, goalPercent(1.25f))
        assertEquals(0, goalPercent(-0.3f))
        assertEquals(0, goalPercent(Float.NaN))
        assertEquals(0, goalPercent(Float.POSITIVE_INFINITY))
    }

    @Test
    fun motionDurationStaysWithinDesignSystemRange() {
        assertTrue(FitGuardMotionDurationMs in 150..250)
    }
}
