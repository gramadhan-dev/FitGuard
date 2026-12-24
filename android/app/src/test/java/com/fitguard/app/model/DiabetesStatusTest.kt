package com.fitguard.app.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DiabetesStatusTest {
    @Test
    fun storedValuesMapToStatuses() {
        assertEquals(DiabetesStatus.TYPE_1, DiabetesStatus.fromStoredValue("type1"))
        assertEquals(DiabetesStatus.TYPE_2, DiabetesStatus.fromStoredValue("type2"))
        assertEquals(DiabetesStatus.NONE, DiabetesStatus.fromStoredValue("none"))
        assertEquals(DiabetesStatus.UNKNOWN, DiabetesStatus.fromStoredValue("unknown"))
    }

    @Test
    fun missingOrUnexpectedValuesFallBackToUnknown() {
        assertEquals(DiabetesStatus.UNKNOWN, DiabetesStatus.fromStoredValue(null))
        assertEquals(DiabetesStatus.UNKNOWN, DiabetesStatus.fromStoredValue(""))
        assertEquals(DiabetesStatus.UNKNOWN, DiabetesStatus.fromStoredValue("prefer_not_to_say"))
        assertEquals(DiabetesStatus.UNKNOWN, DiabetesStatus.fromStoredValue("TYPE1"))
    }

    @Test
    fun predictionEntryIsShownOnlyWhenNotDiagnosed() {
        assertTrue(DiabetesStatus.NONE.showsPredictionEntry)
        assertFalse(DiabetesStatus.TYPE_1.showsPredictionEntry)
        assertFalse(DiabetesStatus.TYPE_2.showsPredictionEntry)
        assertFalse(DiabetesStatus.UNKNOWN.showsPredictionEntry)
    }

    @Test
    fun storedValuesAreUnique() {
        val values = DiabetesStatus.entries.map { it.storedValue }
        assertEquals(values.size, values.distinct().size)
    }
}
