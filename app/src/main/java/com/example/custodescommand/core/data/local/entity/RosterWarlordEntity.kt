package com.example.custodescommand.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** Foreign keys automatically clear a Warlord when its roster or squad is deleted. */
@Entity(
    tableName = "roster_warlords",
    foreignKeys = [
        ForeignKey(entity = RosterEntity::class, parentColumns = ["id"],
            childColumns = ["rosterId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = RosterUnitEntity::class, parentColumns = ["instanceId"],
            childColumns = ["rosterUnitInstanceId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("rosterUnitInstanceId")]
)
data class RosterWarlordEntity(
    @PrimaryKey val rosterId: String,
    val rosterUnitInstanceId: String,
    val modelIndex: Int
)
