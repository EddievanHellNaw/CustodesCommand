package com.example.custodescommand.core.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.custodescommand.core.data.local.dao.*
import com.example.custodescommand.core.data.local.entity.*

@Database(
    entities = [
        CatalogMetadataEntity::class, UnitEntity::class, PointTierEntity::class,
        RosterEntity::class, RosterUnitEntity::class,
        UnitProfileEntity::class, UnitWeaponEntity::class,
        UnitAbilityEntity::class, UnitWargearOptionEntity::class,
        CatalogImportStateEntity::class, OptionalWargearCostEntity::class,
        DetachmentEntity::class, DetachmentStratagemEntity::class,
        DetachmentEnhancementEntity::class, RosterDetachmentEntity::class,
        RosterEnhancementEntity::class,
        WargearDefinitionEntity::class, RosterWargearSelectionEntity::class,
        UnitCodexSectionEntity::class,
        RosterWarlordEntity::class,
        RosterAttachmentEntity::class,
    ],
    version = 8,
    exportSchema = true,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
    ]
)
@TypeConverters(Converters::class)
abstract class CustodesDatabase : RoomDatabase() {
    abstract fun referenceDao(): ReferenceDao
    abstract fun rosterDao(): RosterDao
    abstract fun detachmentDao(): DetachmentDao
    abstract fun rosterEnhancementDao(): RosterEnhancementDao
    abstract fun wargearDao(): WargearDao
    abstract fun warlordDao(): WarlordDao
    abstract fun attachmentDao(): AttachmentDao
}
