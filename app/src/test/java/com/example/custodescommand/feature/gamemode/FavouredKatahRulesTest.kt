package com.example.custodescommand.feature.gamemode

import com.example.custodescommand.core.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class FavouredKatahRulesTest {
    private fun detachment(
        id: String,
        shieldHost: Boolean,
        favoured: String? = null,
        effect: String? = null
    ): DetachmentDetail = DetachmentDetail(
        summary = DetachmentSummary(id, id, 1, emptyList(), shieldHost),
        ruleTitle = "", ruleText = "", ruleTextStatus = "SUMMARY_CHECK_SCAN",
        favouredKatah = favoured, favouredKatahEffect = effect,
        stratagems = emptyList(), enhancements = emptyList(), sourcePages = emptyList()
    )

    @Test fun mapsAllSixShieldHosts() {
        val expected = mapOf(
            "shadowkeepers" to MartialKatah.KAPTARIS,
            "solar-watch" to MartialKatah.CALISTUS,
            "aquilan-shield" to MartialKatah.SALVUS,
            "dread-host" to MartialKatah.DACATARAI,
            "emissaries-imperatus" to MartialKatah.CONSERVAI,
            "emperors-chosen" to MartialKatah.RENDAX
        )
        expected.forEach { (id, katah) ->
            val bonus = FavouredKatahRules.forDetachments(listOf(detachment(id, true))).single()
            assertEquals(katah, bonus.katah)
            assertTrue(bonus.additionalEffect.isNotBlank())
        }
    }

    @Test fun ignoresNonShieldHostDetachments() {
        assertTrue(FavouredKatahRules.forDetachments(
            listOf(detachment("lions", false), detachment("moritoi", false))
        ).isEmpty())
    }

    @Test fun usesCurrentCatalogueValuesWhenAvailable() {
        val bonus = FavouredKatahRules.forDetachments(listOf(
            detachment("solar-watch", true, favoured = "CALISTUS", effect = "Catalogue effect")
        )).single()
        assertEquals(MartialKatah.CALISTUS, bonus.katah)
        assertEquals("Catalogue effect", bonus.additionalEffect)
    }

    @Test fun onlyReturnsBonusesForSelectedDetachments() {
        val bonus = FavouredKatahRules.forDetachments(listOf(
            detachment("dread-host", true), detachment("lions", false)
        ))
        assertEquals(1, bonus.size)
        assertEquals("dread-host", bonus.single().detachmentId)
    }
}
