package com.example.custodescommand.core.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class EnhancementKeywordResolverTest {
    @Test fun shieldCaptainIsEligibleForGenalchemic() {
        val keywords = CustodesKeywordResolver.forUnit("shield-captain", listOf("INFANTRY", "CHARACTER", "IMPERIUM"))
        val spec = EnhancementTargetRules.lookup("shadowkeepers", "Genalchemic Warding")
        assertEquals(TargetVerdict.ELIGIBLE,
            EnhancementTargetRules.evaluate(spec, "shield-captain", keywords).verdict)
    }
    @Test fun ordinaryGuardCannotReceiveCharacterEnhancement() {
        val keywords = CustodesKeywordResolver.forUnit("guard", listOf("INFANTRY", "IMPERIUM"))
        val spec = EnhancementTargetRules.lookup("shadowkeepers", "Genalchemic Warding")
        assertEquals(TargetVerdict.INELIGIBLE,
            EnhancementTargetRules.evaluate(spec, "guard", keywords).verdict)
    }
    @Test fun missingFactionKeywordIsAddedOnlyInTheCustodesCatalogue() {
        val keywords = CustodesKeywordResolver.forUnit("allarus", listOf("INFANTRY", "TERMINATOR"))
        assertEquals(true, "ADEPTUS CUSTODES" in keywords)
        assertEquals(false, "CHARACTER" in keywords)
    }
}
