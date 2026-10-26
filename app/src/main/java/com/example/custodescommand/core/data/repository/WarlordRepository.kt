package com.example.custodescommand.core.data.repository

import androidx.room.withTransaction
import com.example.custodescommand.core.data.local.CustodesDatabase
import com.example.custodescommand.core.data.local.entity.RosterWarlordEntity
import com.example.custodescommand.core.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** One persistence and validation boundary for all Warlord assignments. */
class WarlordRepository(
    private val db: CustodesDatabase,
    private val details: UnitDetailRepository
) {
    fun observe(rosterId: String): Flow<RosterWarlord?> = db.warlordDao().observe(rosterId)
        .map { row -> row?.let { RosterWarlord(it.rosterId, it.rosterUnitInstanceId, it.modelIndex) } }

    suspend fun candidates(roster: Roster, selectedDetachments: Set<String>): List<WarlordCandidate> =
        roster.units.map { unit ->
            val definition = details.findUnit(unit.unitId)
            WarlordRules.candidate(
                unit.instanceId, unit.unitId, definition?.name ?: unit.unitId,
                unit.modelCount, definition?.keywords.orEmpty(), selectedDetachments,
                isSourceVerified = definition != null && definition.keywords.isNotEmpty()
            )
        }

    suspend fun set(rosterId: String, instanceId: String, modelIndex: Int) = db.withTransaction {
        val rosterRecord = requireNotNull(db.rosterDao().getRosterWithUnits(rosterId)) {
            "Roster not found."
        }
        val roster = Roster(
            rosterRecord.roster.id, rosterRecord.roster.name, rosterRecord.roster.pointsLimit,
            rosterRecord.units.map { RosterUnit(it.instanceId, it.unitId, it.modelCount) }
        )
        val selectedIds = db.detachmentDao().getSelectedIdsForRoster(rosterId).toSet()
        val candidate = candidates(roster, selectedIds).singleOrNull { it.instanceId == instanceId }
            ?: throw IllegalArgumentException("Warlord unit is not in this roster.")
        val issues = WarlordRules.validate(roster, candidate, modelIndex)
        require(issues.isEmpty()) { issues.joinToString(" ") }
        db.warlordDao().upsert(RosterWarlordEntity(rosterId, instanceId, modelIndex))
    }

    suspend fun clear(rosterId: String) = db.warlordDao().clear(rosterId)
}
