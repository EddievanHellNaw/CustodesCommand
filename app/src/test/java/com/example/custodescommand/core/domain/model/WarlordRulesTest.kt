package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class WarlordRulesTest {
    private val roster = Roster("r", "Test", 2000,
        listOf(RosterUnit("t", "trajann", 1), RosterUnit("s", "shield-captain", 1)))

    @Test fun nonCharacterCannotBeWarlord() {
        val a = WarlordRules.candidate("u", "allarus", "Allarus", 2,
            setOf("ADEPTUS CUSTODES", "INFANTRY"), emptySet())
        assertFalse(a.eligible)
    }

    @Test fun characterWithFactionKeywordEligible() {
        val a = WarlordRules.candidate("s", "shield-captain", "Shield-Captain", 1,
            setOf("CHARACTER", "ADEPTUS CUSTODES"), emptySet())
        assertTrue(a.eligible)
    }

    @Test fun trajannOverridesOtherWarlords() {
        val captain = WarlordRules.candidate("s", "shield-captain", "Shield-Captain", 1,
            setOf("CHARACTER", "ADEPTUS CUSTODES"), emptySet())
        assertTrue(WarlordRules.validate(roster, captain, 1).any { it.contains("Trajann") })
        val trajann = WarlordRules.candidate("t", "trajann", "Trajann", 1,
            setOf("CHARACTER", "ADEPTUS CUSTODES"), emptySet())
        assertTrue(WarlordRules.validate(roster, trajann, 1).isEmpty())
    }

    @Test fun nullMaidenExceptionForAnathemaCharacter() {
        val basic = WarlordRules.candidate("k", "knight-centura", "Knight-Centura", 1,
            setOf("CHARACTER", "ANATHEMA PSYKANA"), emptySet())
        val allowed = WarlordRules.candidate("k", "knight-centura", "Knight-Centura", 1,
            setOf("CHARACTER", "ANATHEMA PSYKANA"), setOf("null-maiden"))
        assertFalse(basic.eligible)
        assertTrue(allowed.eligible)
    }

    @Test fun modelIndexMustExist() {
        val captain = WarlordRules.candidate("s", "shield-captain", "Shield-Captain", 1,
            setOf("CHARACTER", "ADEPTUS CUSTODES"), emptySet())
        assertTrue(WarlordRules.validate(roster.copy(units = roster.units.drop(1)), captain, 2)
            .any { it.contains("Choose a model") })
    }
}
