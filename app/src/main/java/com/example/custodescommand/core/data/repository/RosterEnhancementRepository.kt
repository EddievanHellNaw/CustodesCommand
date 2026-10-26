package com.example.custodescommand.core.data.repository

import androidx.room.withTransaction
import com.example.custodescommand.core.data.local.CustodesDatabase
import com.example.custodescommand.core.data.local.entity.RosterEnhancementEntity
import com.example.custodescommand.core.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Lesson 18 replacement for the older enhancement repository; same public methods. */
class RosterEnhancementRepository(
    private val db: CustodesDatabase,
    private val details: UnitDetailRepository
) {
    private val dao = db.rosterEnhancementDao()

    fun observeAvailable(rosterId: String): Flow<List<AvailableEnhancement>> =
        dao.observeAvailable(rosterId).map { rows -> rows.map { e ->
            AvailableEnhancement(e.detachmentId, e.enhancementId, e.name,
                e.points, e.textStatus, e.eligibilityText)
        } }

    fun observeAssignments(rosterId: String): Flow<List<AssignedEnhancement>> =
        dao.observeAssignments(rosterId).map { rows -> rows.map { a ->
            AssignedEnhancement(a.detachmentId, a.enhancementId, a.rosterUnitInstanceId,
                a.unitId, a.name, a.points, a.textStatus, a.eligibilityText, a.sourcePage)
        } }

    suspend fun assign(
        rosterId: String,
        detachmentId: String,
        enhancementId: String,
        rosterUnitInstanceId: String
    ) = db.withTransaction {
        val roster = requireNotNull(db.rosterDao().getRosterWithUnits(rosterId)) { "Roster not found" }
        val target = requireNotNull(roster.units.singleOrNull { it.instanceId == rosterUnitInstanceId }) {
            "This squad does not belong to this roster."
        }
        require(dao.countSelectedDetachment(rosterId, detachmentId) == 1) {
            "Select the detachment before assigning one of its enhancements."
        }
        val enhancement = requireNotNull(dao.findEnhancement(detachmentId, enhancementId)) {
            "This enhancement is not in the selected detachment."
        }
        val spec = EnhancementTargetRules.lookup(enhancement.detachmentId, enhancement.name)
        val profile = details.findUnit(target.unitId)
        val keywords = CustodesKeywordResolver.forUnit(
            target.unitId,
            profile?.keywords.orEmpty()
        )
        val linked = db.attachmentDao().getForRoster(rosterId).map { row ->
            RosterAttachment(row.rosterId, row.sourceInstanceId,
                row.bodyguardInstanceId, AttachmentRole.valueOf(row.role))
        }
        val members = CustodesAttachmentRules.groupMembers(rosterUnitInstanceId, linked)
        val occupied = dao.enhancedTargets(rosterId).toSet()
        val evaluation = EnhancementTargetRules.evaluate(spec, target.unitId, keywords,
            currentlyAttached = members, occupiedInstances = occupied, targetInstanceId = rosterUnitInstanceId)
        require(evaluation.verdict == TargetVerdict.ELIGIBLE) { evaluation.reason }
        // The current v7 assignment schema supports one instance of each enhancement.
        // Upgrades with >1 possible copy require a future table-key migration.
        require(dao.countForUnit(rosterUnitInstanceId) == 0) { "This unit already has an enhancement." }
        dao.insert(RosterEnhancementEntity(rosterId, detachmentId, enhancementId, rosterUnitInstanceId))
    }

    suspend fun unassign(rosterId: String, detachmentId: String, enhancementId: String) {
        require(dao.delete(rosterId, detachmentId, enhancementId) == 1) { "Enhancement assignment not found." }
    }

    suspend fun countAssignedInDetachment(rosterId: String, detachmentId: String): Int =
        dao.countForDetachment(rosterId, detachmentId)
}
