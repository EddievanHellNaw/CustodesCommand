package com.example.custodescommand.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "roster_attachments",
    primaryKeys = ["sourceInstanceId"],
    foreignKeys = [
        ForeignKey(entity = RosterEntity::class, parentColumns = ["id"], childColumns = ["rosterId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = RosterUnitEntity::class, parentColumns = ["instanceId"], childColumns = ["sourceInstanceId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = RosterUnitEntity::class, parentColumns = ["instanceId"], childColumns = ["bodyguardInstanceId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [
        Index("rosterId"),
        Index("bodyguardInstanceId"),
        Index(value = ["rosterId", "bodyguardInstanceId", "role"], unique = true)
    ]
)
data class RosterAttachmentEntity(
    val rosterId: String,
    val sourceInstanceId: String,
    val bodyguardInstanceId: String,
    /** LEADER or SUPPORT. */
    val role: String
)
