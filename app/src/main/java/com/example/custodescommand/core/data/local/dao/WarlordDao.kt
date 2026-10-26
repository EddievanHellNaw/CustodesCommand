package com.example.custodescommand.core.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.custodescommand.core.data.local.entity.RosterWarlordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WarlordDao {
    @Query("SELECT * FROM roster_warlords WHERE rosterId = :rosterId LIMIT 1")
    fun observe(rosterId: String): Flow<RosterWarlordEntity?>

    @Query("SELECT * FROM roster_warlords WHERE rosterId = :rosterId LIMIT 1")
    suspend fun find(rosterId: String): RosterWarlordEntity?

    @Upsert
    suspend fun upsert(selection: RosterWarlordEntity)

    @Query("DELETE FROM roster_warlords WHERE rosterId = :rosterId")
    suspend fun clear(rosterId: String)
}
