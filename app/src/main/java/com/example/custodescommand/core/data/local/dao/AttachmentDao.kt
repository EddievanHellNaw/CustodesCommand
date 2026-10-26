package com.example.custodescommand.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.example.custodescommand.core.data.local.entity.RosterAttachmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttachmentDao {
    @Query("SELECT * FROM roster_attachments WHERE rosterId = :rosterId ORDER BY bodyguardInstanceId, role")
    fun observe(rosterId: String): Flow<List<RosterAttachmentEntity>>

    @Query("SELECT * FROM roster_attachments WHERE rosterId = :rosterId ORDER BY bodyguardInstanceId, role")
    suspend fun getForRoster(rosterId: String): List<RosterAttachmentEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(record: RosterAttachmentEntity)

    @Query("DELETE FROM roster_attachments WHERE rosterId = :rosterId AND sourceInstanceId = :sourceId")
    suspend fun remove(rosterId: String, sourceId: String): Int
}
