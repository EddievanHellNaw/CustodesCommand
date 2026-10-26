package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class BattleMission31Test {
    @Test fun dispositionMatrixIsComplete() {
        val d = ChapterApprovedMissions31.dispositions
        assertEquals(5, d.size)
        for (own in d) for (opponent in d) {
            assertFalse(ChapterApprovedMissions31.primaryFor(own, opponent).isNullOrBlank())
        }
        assertEquals("Meatgrinder", ChapterApprovedMissions31.primaryFor("Purge the Foe", "Purge the Foe"))
    }
    @Test fun selectingDispositionsChangesPrimary() {
        val state = BattleTracker30(primaryMission = "Old mission")
            .setDispositions("Purge the Foe", "Purge the Foe")
        assertEquals("Meatgrinder", state.primaryMission)
    }
    @Test fun tacticalDrawsTwoNewCardsPerRoundAndKeepsOldOnes() {
        var state = BattleTracker30().drawTactical(Random(7))
        assertEquals(2, state.activeSecondaries.size)
        assertEquals(1, state.tacticalLastDrawRound)
        assertEquals(state, state.drawTactical(Random(17)))
        state = state.changeRound(1).drawTactical(Random(7))
        assertEquals(4, state.activeSecondaries.size)
        assertEquals(4, state.activeSecondaries.distinct().size)
        assertEquals(14, state.secondaryDeck.size)
    }
    @Test fun tacticalArchiveDoesNotReappear() {
        var state = BattleTracker30().drawTactical(Random(7))
        val first = state.activeSecondaries.first()
        state = state.archiveTacticalSecondary(first)
        assertFalse(first in state.activeSecondaries)
        repeat(4) { state = state.changeRound(1).drawTactical(Random(7)) }
        assertFalse(first in state.activeSecondaries)
        assertTrue(first in state.discardedSecondaries)
    }
    @Test fun fixedModeAcceptsOnlyTwoOfFourEligibleMissions() {
        var state = BattleTracker30().setSecondaryMode("Fixed")
        state = state.toggleFixedSecondary("Cleanse")
        assertTrue(state.activeSecondaries.isEmpty())
        state = state.toggleFixedSecondary("Assassination").toggleFixedSecondary("Bring It Down")
        assertEquals(2, state.activeSecondaries.size)
        assertEquals(state, state.toggleFixedSecondary("A Grievous Blow"))
    }
    @Test fun cpSpendingDoesNotGoNegative() {
        val state = BattleTracker30(cp = 2)
        assertEquals(state, state.spendCp(3))
        assertEquals(1, state.spendCp(1).cp)
        assertEquals(2, state.cp)
    }
    @Test fun oldStateDefaultsDontDeleteScores() {
        val state = BattleTracker30(cp = 3, primary = listOf(4, 3, 0, 0, 0))
        assertEquals(7, state.primaryVp)
        assertTrue(state.secondaryDeck.isEmpty())
    }
}
