package com.example.custodescommand.core.data.repository

import androidx.room.withTransaction
import com.example.custodescommand.core.data.local.CustodesDatabase
import com.example.custodescommand.core.data.local.entity.RosterAttachmentEntity
import com.example.custodescommand.core.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AttachmentRepository(private val db: CustodesDatabase) {
    private val dao = db.attachmentDao()

    fun observe(rosterId: String): Flow<List<RosterAttachment>> = dao.observe(rosterId)
        .map { rows -> rows.map { it.toDomain() } }

    suspend fun getForRoster(rosterId: String): List<RosterAttachment> =
        dao.getForRoster(rosterId).map { it.toDomain() }

    suspend fun attach(rosterId: String, sourceId: String, bodyguardId: String) = db.withTransaction {
        val record = requireNotNull(db.rosterDao().getRosterWithUnits(rosterId)) { "Roster no longer exists" }
        val roster = Roster(record.roster.id, record.roster.name, record.roster.pointsLimit,
            record.units.map { RosterUnit(it.instanceId, it.unitId, it.modelCount) })
        val source = requireNotNull(roster.units.find { it.instanceId == sourceId }) { "Leader/Support not in roster" }
        val bodyguard = requireNotNull(roster.units.find { it.instanceId == bodyguardId }) { "Bodyguard not in roster" }
        val current = dao.getForRoster(rosterId).map { it.toDomain() }
        val errors = CustodesAttachmentRules.validate(source, bodyguard, roster, current)
        require(errors.isEmpty()) { errors.joinToString(" ") }

        // An attached unit cannot contain more than one enhancement across its component squads.
        val candidates = CustodesAttachmentRules.groupMembers(bodyguardId, current) + sourceId
        val enhanced = db.rosterEnhancementDao().enhancedTargets(rosterId).toSet()
        require(candidates.count { it in enhanced } <= 1) {
            "Remove the extra enhancement before attaching these squads; an attached unit may have only one."
        }
        val role = requireNotNull(CustodesAttachmentRules.options[source.unitId]).role
        dao.insert(RosterAttachmentEntity(rosterId, sourceId, bodyguardId, role.name))
    }

    suspend fun detach(rosterId: String, sourceId: String) {
        require(dao.remove(rosterId, sourceId) == 1) { "Attachment not found" }
    }
}

private fun RosterAttachmentEntity.toDomain() = RosterAttachment(
    rosterId, sourceInstanceId, bodyguardInstanceId, AttachmentRole.valueOf(role)
)
