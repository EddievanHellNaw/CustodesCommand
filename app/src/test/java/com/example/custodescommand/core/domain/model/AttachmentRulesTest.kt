package com.example.custodescommand.core.domain.model

import org.junit.Assert.*
import org.junit.Test

class AttachmentRulesTest {
    private val captain = RosterUnit("captain-A", "shield-captain", 1)
    private val guard = RosterUnit("guard-A", "guard", 3)
    private val wardens = RosterUnit("wardens-A", "wardens", 3)
    private val centura = RosterUnit("centura-A", "knight-centura", 1)
    private val sisters = RosterUnit("sisters-A", "witchseeker", 4)
    private val roster = Roster("r1", "Test", 2000, listOf(captain, guard, wardens, centura, sisters))

    @Test fun captainCanLeadGuard() {
        assertTrue(CustodesAttachmentRules.validate(captain, guard, roster, emptyList()).isEmpty())
    }
    @Test fun captainCannotLeadSisters() {
        assertTrue(CustodesAttachmentRules.validate(captain, sisters, roster, emptyList()).isNotEmpty())
    }
    @Test fun centuraIsSupportNotLeader() {
        assertEquals(AttachmentRole.SUPPORT, CustodesAttachmentRules.options["knight-centura"]?.role)
        assertTrue(CustodesAttachmentRules.validate(centura, sisters, roster, emptyList()).isEmpty())
    }
    @Test fun cannotHaveTwoLeadersInOneBodyguard() {
        val first = RosterAttachment("r1", "captain-A", "guard-A", AttachmentRole.LEADER)
        val champion = RosterUnit("blade", "blade-champion", 1)
        val fullRoster = roster.copy(units = roster.units + champion)
        assertTrue(CustodesAttachmentRules.validate(champion, guard, fullRoster, listOf(first)).isNotEmpty())
    }
    @Test fun differentBodyguardsCanEachHaveLeader() {
        val first = RosterAttachment("r1", "captain-A", "guard-A", AttachmentRole.LEADER)
        val champion = RosterUnit("blade", "blade-champion", 1)
        val fullRoster = roster.copy(units = roster.units + champion)
        assertTrue(CustodesAttachmentRules.validate(champion, wardens, fullRoster, listOf(first)).isEmpty())
    }
    @Test fun attachedGroupIncludesBodyguardLeaderAndSupport() {
        val a = RosterAttachment("r1", "captain-A", "guard-A", AttachmentRole.LEADER)
        val b = RosterAttachment("r1", "support-A", "guard-A", AttachmentRole.SUPPORT)
        assertEquals(setOf("captain-A", "guard-A", "support-A"),
            CustodesAttachmentRules.groupMembers("support-A", listOf(a, b)))
    }
}
