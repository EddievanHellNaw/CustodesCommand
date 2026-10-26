package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class WarlordAndLoadoutTest {
    @Test fun charactersCanBeChosenEvenIfOldKeywordImportWasIncomplete() {
        val captain = WarlordRules.candidate("a", "shield-captain", "Captain", 1,
            emptyList(), emptySet(), isSourceVerified = false)
        assertTrue(captain.eligible)
        val allar = WarlordRules.candidate("b", "allarus", "Allarus", 3,
            listOf("INFANTRY"), emptySet())
        assertFalse(allar.eligible)
    }
    @Test fun knightCenturaRequiresNullMaidenVigil() {
        val denied = WarlordRules.candidate("k", "knight-centura", "Knight-Centura", 1,
            listOf("CHARACTER", "ANATHEMA PSYKANA"), emptySet())
        val allowed = WarlordRules.candidate("k", "knight-centura", "Knight-Centura", 1,
            listOf("CHARACTER", "ANATHEMA PSYKANA"), setOf("null-maiden"))
        assertFalse(denied.eligible)
        assertTrue(allowed.eligible)
    }
    @Test fun trajannRequiredIfInRoster() {
        val roster = Roster("x", "test", 2000,
            listOf(RosterUnit("c", "shield-captain", 1), RosterUnit("t", "trajann", 1)))
        val captain = WarlordRules.candidate("c", "shield-captain", "Captain", 1,
            listOf("CHARACTER", "ADEPTUS CUSTODES"), emptySet())
        assertTrue(WarlordRules.validate(roster, captain, 1).isNotEmpty())
    }
    private fun wp(name:String, type: WeaponType): WeaponProfile = WeaponProfile(
        id = name, name = name, type = type, range = if (type == WeaponType.RANGED) "24\"" else "Melee",
        attacks = "2", skill = "2+", strength = "8", armourPenetration = -2,
        damage = "2", abilities = emptyList()
    )
    private fun unit() = DetailedUnit(
        id = "shield-captain", name = "Shield-Captain", category = "Infantry",
        playStatus = "CURRENT", profileStatus = "VERIFIED", allowedModelCounts = setOf(1),
        characteristics = null, keywords = listOf("CHARACTER"),
        weapons = listOf(
            wp("Pyrithite Spear (ranged)", WeaponType.RANGED),
            wp("Pyrithite Spear (melee)", WeaponType.MELEE),
            wp("Eternity-pattern Paragon Blade", WeaponType.MELEE),
            wp("Castellan Axe (ranged)", WeaponType.RANGED),
            wp("Castellan Axe (melee)", WeaponType.MELEE),
            wp("Guardian Spear (ranged)", WeaponType.RANGED),
            wp("Guardian Spear (melee)", WeaponType.MELEE)
        ), abilities = emptyList(), wargearOptions = emptyList(), eligibleBodyguardNames = emptyList(),
        pointTiers = emptyList(), extraWargearCosts = emptyList(), sourcePage = 16,
        codexSections = listOf(CodexSection("DEFAULT_EQUIPMENT", "1 Praesidium Shield; 1 Pyrithite Spear",16,"SOURCE_READ"))
    )
    private fun selected(optionId:String): List<WargearSelection> = listOf(
        WargearSelection("x","shield-captain",optionId,1,optionId,25,"SOURCE_CROSSCHECKED"))
    @Test fun captainHasOnlyChosenLoadoutProfiles() {
        val paragon = ConfiguredWeaponResolver.resolve(unit(), 1, selected("captain-paragon-shield"))
        assertTrue(paragon.complete)
        assertEquals(listOf("Eternity-pattern Paragon Blade"), paragon.weapons.map { it.name })
        val guardian = ConfiguredWeaponResolver.resolve(unit(), 1, selected("captain-guardian-spear"))
        assertTrue(guardian.complete)
        assertEquals(setOf("Guardian Spear (ranged)", "Guardian Spear (melee)"),
            guardian.weapons.map { it.name }.toSet())
    }
    @Test fun captainRequiresOneCompleteLoadoutForVerifiedPoints() {
        val result = ConfiguredWeaponResolver.resolve(unit(), 1, emptyList())
        assertFalse(result.complete)
    }
}
