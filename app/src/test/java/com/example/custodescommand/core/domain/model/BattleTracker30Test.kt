package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class BattleTracker30Test {
    @Test fun capsPrimaryAndSecondarySeparately() {
        val initial = BattleTracker30()
        val scored = initial.score(true, 50).score(false, 19)
        assertEquals(15, scored.primaryVp)
        assertEquals(15, scored.secondaryVp)
    }

    @Test fun perRoundAndTotalCaps() {
        var b = BattleTracker30()
        repeat(5) {
            b = b.score(true, 15).score(false, 15).changeRound(1)
        }
        assertEquals(45, b.primaryVp)
        assertEquals(45, b.secondaryVp)
        assertEquals(90, b.totalVp)
        assertEquals(100, b.copy(battleReady = true).totalVp)
    }

    @Test fun finalScoringNotLimitedToFifteen() {
        val b = BattleTracker30().score(true, 27, atBattleEnd = true)
        assertEquals(27, b.endBattlePrimary)
        assertEquals(27, b.primaryVp)
    }

    @Test fun cpIsGainedTwicePerRoundButBonusOnce() {
        var b = BattleTracker30()
        repeat(3) { b = b.gainCoreCp() }
        repeat(3) { b = b.gainBonusCp() }
        assertEquals(3, b.cp)
        assertEquals(2, b.coreCpGained[0])
        assertEquals(1, b.bonusCpGained[0])
        b = b.changeRound(1).gainCoreCp()
        assertEquals(4, b.cp)
    }

    @Test fun separateRostersAndMissionSelections() {
        val a = BattleTracker30().toggleSecondary("Assassination")
        val b = BattleTracker30()
        assertEquals(1, a.activeSecondaries.size)
        assertEquals(0, b.activeSecondaries.size)
    }
}
