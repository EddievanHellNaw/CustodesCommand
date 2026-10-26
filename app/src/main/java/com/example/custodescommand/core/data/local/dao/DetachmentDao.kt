package com.example.custodescommand.core.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.custodescommand.core.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DetachmentDao {
    @Query("SELECT * FROM detachments ORDER BY name")
    fun observeDetachments(): Flow<List<DetachmentEntity>>

    @Query("SELECT * FROM detachments WHERE id = :id LIMIT 1")
    suspend fun findDetachment(id: String): DetachmentEntity?

    @Query("SELECT * FROM detachment_stratagems WHERE detachmentId = :id ORDER BY name")
    suspend fun findStratagems(id: String): List<DetachmentStratagemEntity>

    @Query("SELECT * FROM detachment_enhancements WHERE detachmentId = :id ORDER BY name")
    suspend fun findEnhancements(id: String): List<DetachmentEnhancementEntity>

    @Query("SELECT * FROM roster_detachments WHERE rosterId = :rosterId ORDER BY detachmentId")
    fun observeRosterSelections(rosterId: String): Flow<List<RosterDetachmentEntity>>

    @Upsert
    suspend fun upsertDetachments(rows: List<DetachmentEntity>)

    @Upsert
    suspend fun upsertStratagems(rows: List<DetachmentStratagemEntity>)

    @Upsert
    suspend fun upsertEnhancements(rows: List<DetachmentEnhancementEntity>)

    @Query("DELETE FROM detachment_stratagems")
    suspend fun clearStratagems()

    @Insert
    suspend fun insertStratagems(rows: List<DetachmentStratagemEntity>)

    @Query("DELETE FROM detachment_enhancements")
    suspend fun clearEnhancements()

    @Insert
    suspend fun insertEnhancements(rows: List<DetachmentEnhancementEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun selectForRoster(row: RosterDetachmentEntity)

    @Query("DELETE FROM roster_detachments WHERE rosterId = :rosterId AND detachmentId = :detachmentId")
    suspend fun deselectForRoster(rosterId: String, detachmentId: String)
    @Query("SELECT detachmentId FROM roster_detachments WHERE rosterId = :rosterId")
    suspend fun getSelectedIdsForRoster(rosterId: String): List<String>
    @androidx.room.Query("""UPDATE detachment_stratagems
        SET name = :displayName, whenText = :whenText,
            targetText = :targetText, effectText = :effectText, textStatus = :status
        WHERE detachmentId = :detachmentId AND stratagemId = :stratagemId""")
    suspend fun updateStratagemRule(
        detachmentId: String, stratagemId: String, displayName: String,
        whenText: String, targetText: String, effectText: String, status: String
    ): Int

    @androidx.room.Query("""UPDATE detachment_enhancements
        SET effectText = :effectText, eligibilityText = :eligibility,
            textStatus = :status
        WHERE detachmentId = :detachmentId AND enhancementId = :enhancementId""")
    suspend fun updateEnhancementRule(
        detachmentId: String, enhancementId: String,
        effectText: String, eligibility: String, status: String
    ): Int

    @Query("SELECT * FROM roster_detachments")
    fun observeAllRosterSelections(): Flow<List<RosterDetachmentEntity>>

}
