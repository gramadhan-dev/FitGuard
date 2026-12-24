package com.fitguard.app.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FitGuardDestinationTest {
    @Test
    fun bottomNavigation_hasExactlyFourDestinationsInDocumentedOrder() {
        assertEquals(
            listOf("HOME", "LOG", "MEDICATION", "PROFILE"),
            FitGuardDestination.entries.map { it.name },
        )
    }

    @Test
    fun bottomNavigation_usesDistinctLabelsAndIcons() {
        val destinations = FitGuardDestination.entries
        assertEquals(4, destinations.size)
        assertEquals(4, destinations.map { it.labelRes }.toSet().size)
        assertEquals(4, destinations.map { it.iconRes }.toSet().size)
        assertTrue(destinations.all { it.labelRes != 0 && it.iconRes != 0 })
    }
}
