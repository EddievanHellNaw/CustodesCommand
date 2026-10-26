package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class CustodesKeywordsL21Test {
    @Test fun achillusEligibleForAuguryUplink() {
        val keywords = CustodesKeywordResolver.forUnit("achillus", emptyList())
        assertTrue("DREADNOUGHT" in keywords)
        assertTrue("ADEPTUS CUSTODES" in keywords)
        val spec = EnhancementTargetRules.lookup("moritoi", "Augury Uplink (one per army) (Upgrade)")
        assertNotNull(spec)
        val result = EnhancementTargetRules.evaluate(spec,"achillus",keywords)
        assertEquals(TargetVerdict.ELIGIBLE,result.verdict)
    }

    @Test fun galatusTelemonEligibleButCaladiusNot() {
        for (id in listOf("galatus", "telemon")) {
            assertEquals(TargetVerdict.ELIGIBLE, EnhancementTargetRules.evaluate(
                EnhancementTargetRules.lookup("moritoi", "Augury Uplink"),
                id, CustodesKeywordResolver.forUnit(id, emptyList())
            ).verdict)
        }
        assertEquals(TargetVerdict.INELIGIBLE, EnhancementTargetRules.evaluate(
            EnhancementTargetRules.lookup("moritoi", "Augury Uplink"),
            "caladius-annihilator", CustodesKeywordResolver.forUnit("caladius-annihilator", emptyList())
        ).verdict)
    }

    @Test fun sistersDontInheritCustodesFactionOrCharacter() {
        val knight = CustodesKeywordResolver.forUnit("knight-centura", emptyList())
        assertTrue("ANATHEMA PSYKANA" in knight)
        assertTrue("CHARACTER" in knight)
        assertFalse("ADEPTUS CUSTODES" in knight)
        val vigilators = CustodesKeywordResolver.forUnit("vigilator", emptyList())
        assertFalse("CHARACTER" in vigilators)
    }

    @Test fun enhancementEntriesContainTimingAndEffects() {
        val augury = EnhancementQuickEffects.entry("moritoi","Augury Uplink (one per army) (Upgrade)")
        assertNotNull(augury)
        assertTrue(augury!!.eligibility.contains("DREADNOUGHT"))
        assertTrue(augury.effect.contains("Feel No Pain 5+"))
    }
}
