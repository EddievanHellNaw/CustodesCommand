package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class EnhancementTargetRulesTest {
    private val dreadnought = setOf("ADEPTUS CUSTODES", "VEHICLE", "DREADNOUGHT", "WALKER")
    private val guard = setOf("ADEPTUS CUSTODES", "INFANTRY", "BATTLELINE")
    private val captain = setOf("ADEPTUS CUSTODES", "CHARACTER", "INFANTRY", "SHIELD-CAPTAIN")
    private fun verdict(detachment: String, name: String, id: String, keys: Set<String>) =
        EnhancementTargetRules.evaluate(EnhancementTargetRules.lookup(detachment, name), id, keys).verdict

    @Test fun everyCodexEnhancementHasRule() { assertEquals(29, EnhancementTargetRules.all.size) }
    @Test fun auguryUplinkOnlyDreadnought() {
        assertEquals(TargetVerdict.ELIGIBLE, verdict("moritoi", "Augury Uplink (one per army) (Upgrade)", "telemon", dreadnought))
        assertEquals(TargetVerdict.INELIGIBLE, verdict("moritoi", "Augury Uplink", "guard", guard))
        assertEquals(TargetVerdict.INELIGIBLE, verdict("moritoi", "Augury Uplink", "shield-captain", captain))
    }
    @Test fun ordinaryEnhancementNeedsCharacter() {
        assertEquals(TargetVerdict.ELIGIBLE, verdict("dread-host", "Flawless Bladework", "shield-captain", captain))
        assertEquals(TargetVerdict.INELIGIBLE, verdict("dread-host", "Flawless Bladework", "guard", guard))
    }
    @Test fun epicHeroCannotReceiveStandardEnhancement() {
        assertEquals(TargetVerdict.INELIGIBLE, verdict("dread-host", "Flawless Bladework", "trajann", captain + "EPIC HERO"))
    }
    @Test fun solarEagleExcludesTerminators() {
        assertEquals(TargetVerdict.INELIGIBLE, verdict("solar-watch", "Auric Eagle (Upgrade)", "allarus", guard + "TERMINATOR"))
        assertEquals(TargetVerdict.ELIGIBLE, verdict("solar-watch", "Auric Eagle (Upgrade)", "guard", guard))
    }
    @Test fun invalidKeywordsAreNotAssumedEligible() {
        assertEquals(TargetVerdict.UNVERIFIED, verdict("moritoi", "Augury Uplink", "telemon", emptySet()))
    }
    @Test fun attachedUnitWithAssignedEnhancementIsIneligible() {
        val spec = EnhancementTargetRules.lookup("moritoi", "Augury Uplink")
        val result = EnhancementTargetRules.evaluate(spec, "telemon", dreadnought,
            currentlyAttached = setOf("target", "captain"), occupiedInstances = setOf("captain"),
            targetInstanceId = "target")
        assertEquals(TargetVerdict.INELIGIBLE, result.verdict)
    }
}
