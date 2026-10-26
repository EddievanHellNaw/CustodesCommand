package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class RosterPreflightTest {
    private val roster = Roster("r", "Test", 1000, listOf(RosterUnit("c", "shield-captain", 1)))
    private val warlord = RosterWarlord("r", "c", 1)
    private val quota = listOf(UnitQuotaInfo("shield-captain", setOf("CHARACTER")))

    @Test fun requiredWarlordAndPoints() {
        val issues = RosterPreflight.check(roster, 1005, null, listOf(1), 0, quota, 1)
        assertTrue(issues.any { it.message.contains("Warlord") })
        assertTrue(issues.any { it.message.contains("points limit") })
    }

    @Test fun incursionSingleThreeDpDetachmentException() {
        val issues = RosterPreflight.check(roster, 800, warlord, listOf(3), 0, quota, 1)
        assertFalse(issues.any { it.message.contains("DP;") })
    }

    @Test fun incursionTwoThreeDpDetachmentsInvalid() {
        val issues = RosterPreflight.check(roster, 800, warlord, listOf(3,1), 0, quota, 2)
        assertTrue(issues.any { it.message.contains("DP;") })
    }

    @Test fun invalidWarlordAfterDetachmentChangeIsReported() {
        val issues = RosterPreflight.check(roster, 850, warlord, listOf(1),0,quota,1,
            warlordEligible = false)
        assertTrue(issues.any { it.message.contains("no longer eligible") })
    }

    @Test fun nonBattlelineCapIsTwoInIncursion() {
        val crowded = roster.copy(units = listOf(
            RosterUnit("c", "shield-captain", 1),
            RosterUnit("d", "shield-captain", 1),
            RosterUnit("e", "shield-captain", 1)))
        val issues = RosterPreflight.check(crowded, 900, warlord, listOf(1), 0, quota, 1)
        assertTrue(issues.any { it.message.contains("unit limit") })
    }
}
