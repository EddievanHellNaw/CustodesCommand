package com.example.custodescommand.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ShieldHostIdentityTest {
    @Test fun noShieldHostUsesDefault() {
        assertNull(ShieldHostIdentity.forSelections(emptyList()))
        assertNull(ShieldHostIdentity.forSelections(listOf("lions", "moritoi")))
    }

    @Test fun oneShieldHostIsDetectedEvenWithOtherDetachments() {
        assertEquals(
            "shadowkeepers",
            ShieldHostIdentity.forSelections(listOf("shadowkeepers", "lions", "auric-champions"))
        )
        assertEquals(
            "emperors-chosen",
            ShieldHostIdentity.forSelections(listOf("emperors-chosen", "grav-assault"))
        )
    }

    @Test fun twoShieldHostsAreAmbiguousAndUseDefault() {
        assertNull(ShieldHostIdentity.forSelections(listOf("shadowkeepers", "solar-watch")))
    }

    @Test fun eachRosterHasIndependentHeraldry() {
        val result = ShieldHostIdentity.forRosters(
            mapOf(
                "roster-a" to listOf("dread-host", "moritoi"),
                "roster-b" to listOf("solar-watch"),
                "roster-c" to listOf("lions"),
                "roster-d" to listOf("emissaries-imperatus", "aquilan-shield")
            )
        )
        assertEquals(mapOf("roster-a" to "dread-host", "roster-b" to "solar-watch"), result)
    }
}
