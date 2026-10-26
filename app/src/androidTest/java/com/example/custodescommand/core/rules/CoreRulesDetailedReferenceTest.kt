package com.example.custodescommand.core.rules

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CoreRulesDetailedReferenceTest {
    private val rules by lazy {
        CoreRuleRepository(InstrumentationRegistry.getInstrumentation().targetContext)
    }

    @Test fun everyRuleHasUsefulOfflineReference() {
        assertEquals(81, rules.entries.size)
        assertEquals(81, rules.entries.map { it.id }.distinct().size)
        assertTrue(rules.entries.all {
            it.whenToUse.isNotBlank() && it.effect.isNotBlank() && it.important.isNotBlank()
        })
    }

    @Test fun weaponAbilitiesUseSameDetailedPopupData() {
        assertEquals("Blast", rules.forAbility("BLAST 2")?.title)
        assertTrue(rules.forAbility("BLAST 2")!!.example.contains("12"))
        assertEquals("Anti", rules.forAbility("ANTI-VEHICLE 4+")?.title)
        assertEquals("Lethal Hits", rules.forAbility("[LETHAL HITS]")?.title)
        assertEquals("Feel No Pain", rules.forAbility("FEEL NO PAIN 5+")?.title)
        assertEquals("Sustained Hits", rules.forAbility("SUSTAINED HITS 1")?.title)
    }

    @Test fun changedEditionRulesAndFullTextSearch() {
        assertTrue(rules.find("core-03-04")?.effect?.contains("2 inches") == true)
        assertTrue(rules.forAbility("Deep Strike")!!.important.contains("8-inch"))
        assertTrue(rules.search("attacker’s BS").any { it.title == "Benefit of Cover" })
        assertTrue(rules.search("more than 3 inches").any { it.title == "Heavy" })
    }
}
