package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class GameModeGroupingAndKatahTest {
    private fun unit(instance: String, type: String) = GameUnit(
        rosterUnit = RosterUnit(instance, type, 1), name = type,
        basePoints = 100, wargearPoints = 0,
        selectedWargear = emptyList(), enhancements = emptyList(),
        configuredWeapons = null, sourcePage = null,
        profileStatus = null, playStatus = null
    )

    @Test fun leaderBodyguardSupportAreOneGroup() {
        val all = listOf(unit("guard-1", "guard"), unit("leader-1", "shield-captain"),
            unit("other-1", "allarus"), unit("support-1", "knight-centura"))
        val links = listOf(
            RosterAttachment("r", "leader-1", "guard-1", AttachmentRole.LEADER),
            RosterAttachment("r", "support-1", "guard-1", AttachmentRole.SUPPORT)
        )
        val groups = GameCombatGroupBuilder.group(all, links)
        assertEquals(2, groups.size)
        val attached = groups.first { it.key == "guard-1" }
        assertEquals("leader-1", attached.leader?.rosterUnit?.instanceId)
        assertEquals("support-1", attached.support?.rosterUnit?.instanceId)
        assertEquals("guard-1", attached.bodyguard.rosterUnit.instanceId)
        assertEquals(4, groups.flatMap { it.members }.map { it.rosterUnit.instanceId }.distinct().size)
    }

    @Test fun missingAttachmentDoesNotHideRosterUnits() {
        val all = listOf(unit("a", "guard"), unit("b", "allarus"))
        val stale = listOf(RosterAttachment("r", "deleted", "a", AttachmentRole.LEADER))
        val groups = GameCombatGroupBuilder.group(all, stale)
        assertEquals(2, groups.size)
        assertTrue(groups.all { !it.isAttached })
    }

    @Test fun katahMustBeReadiedAndBecomesSpent() {
        val empty = KatahSession()
        assertFalse(empty.readied)
        val ready = empty.ready()
        val spent = ready.use(MartialKatah.RENDAX)
        assertFalse(spent.readied)
        assertEquals(listOf(MartialKatah.RENDAX), spent.used)
        val again = spent.ready().use(MartialKatah.KAPTARIS)
        assertEquals(2, again.used.size)
        assertEquals(again, KatahSessionCodec.decode(KatahSessionCodec.encode(again)))
        assertEquals(KatahSession(readied = true), again.newCommandPhase())
    }
}
