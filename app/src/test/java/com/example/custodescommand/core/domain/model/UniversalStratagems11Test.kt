package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class UniversalStratagems11Test {
    @Test fun hasTenUniqueCoreStratagems() {
        assertEquals(10, UniversalStratagems11.all.size)
        assertEquals(10, UniversalStratagems11.all.map { it.rule.id }.distinct().size)
        assertTrue(UniversalStratagems11.all.all { it.detachmentId == "universal" })
    }

    @Test fun doesNotIncludeMissionPackNewOrders() {
        assertFalse(UniversalStratagems11.all.any { it.rule.name == "New Orders" })
    }

    @Test fun filtersMovementAndAnyPhase() {
        val matches = UniversalStratagems11.all.filter {
            GamePhaseFilter.matches(it.rule.phase, GamePhase.MOVEMENT)
        }.map { it.rule.name }
        assertTrue(matches.contains("Command Re-roll"))
        assertTrue(matches.contains("Rapid Ingress"))
        assertTrue(matches.contains("Fire Overwatch"))
        assertFalse(matches.contains("Counteroffensive"))
    }
}
