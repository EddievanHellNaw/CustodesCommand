package com.example.custodescommand

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.custodescommand.core.data.local.CustodesDatabase
import com.example.custodescommand.core.data.local.entity.UnitEntity
import com.example.custodescommand.core.data.repository.AttachmentRepository
import com.example.custodescommand.core.data.repository.RosterRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AttachmentPersistenceTest {
    @Test fun attachmentPersistsAndCascadeRemovesWithBodyguard() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, CustodesDatabase::class.java).build()
        try {
            db.referenceDao().insertUnits(listOf(
                UnitEntity("shield-captain", "Shield-Captain", "Character", setOf(1), "Test", null),
                UnitEntity("guard", "Custodian Guard", "Infantry", setOf(3), "Test", null)
            ))
            val rosters = RosterRepository(db)
            val attachments = AttachmentRepository(db)
            val rosterId = rosters.createRoster("Test Army", 2000)
            rosters.addUnit(rosterId, "shield-captain", 1)
            rosters.addUnit(rosterId, "guard", 3)
            val units = rosters.getRoster(rosterId)!!.units
            val captain = units.single { it.unitId == "shield-captain" }
            val guard = units.single { it.unitId == "guard" }
            attachments.attach(rosterId, captain.instanceId, guard.instanceId)
            assertEquals(1, attachments.getForRoster(rosterId).size)
            rosters.removeUnit(rosterId, guard.instanceId)
            assertTrue(attachments.getForRoster(rosterId).isEmpty())
        } finally { db.close() }
    }
}
