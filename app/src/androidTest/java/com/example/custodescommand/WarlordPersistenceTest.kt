package com.example.custodescommand

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.custodescommand.core.data.local.CustodesDatabase
import com.example.custodescommand.core.data.local.FullCatalogImporter
import com.example.custodescommand.core.data.repository.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WarlordPersistenceTest {
    private lateinit var context: Context
    private lateinit var db: CustodesDatabase
    private val dbName = "l17-warlord-test.db"
    private fun open() = Room.databaseBuilder(context, CustodesDatabase::class.java, dbName).build()

    @Before fun setup() = runBlocking {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(dbName)
        db = open()
        FullCatalogImporter(context, db).importIfNeeded()
    }
    @After fun cleanup() { db.close(); context.deleteDatabase(dbName) }

    private fun rosters() = RosterRepository(db)
    private fun warlords() = WarlordRepository(db, UnitDetailRepository(db.referenceDao()))

    @Test fun assignmentPersistsAndCascadesAfterRemovingSquad() = runBlocking {
        val rosterId = rosters().createRoster("Persist captain", 2000)
        rosters().addUnit(rosterId, "shield-captain", 1)
        val instanceId = rosters().getRoster(rosterId)!!.units.single().instanceId
        warlords().set(rosterId, instanceId, 1)
        assertEquals(instanceId, warlords().observe(rosterId).first()!!.rosterUnitInstanceId)
        db.close(); db = open()
        assertEquals(instanceId, warlords().observe(rosterId).first()!!.rosterUnitInstanceId)
        rosters().removeUnit(rosterId, instanceId)
        assertNull(warlords().observe(rosterId).first())
    }

    @Test fun cannotAssignWarlordFromAnotherRoster() = runBlocking {
        val first = rosters().createRoster("first", 2000)
        val second = rosters().createRoster("second", 2000)
        rosters().addUnit(first, "shield-captain", 1)
        val foreign = rosters().getRoster(first)!!.units.single().instanceId
        assertTrue(runCatching { warlords().set(second, foreign, 1) }.isFailure)
        assertNull(warlords().observe(second).first())
    }

    @Test fun trajannMustBeWarlordIfPresent() = runBlocking {
        val rosterId = rosters().createRoster("Supreme Commander", 2000)
        rosters().addUnit(rosterId, "shield-captain", 1)
        rosters().addUnit(rosterId, "trajann", 1)
        val units = rosters().getRoster(rosterId)!!.units
        val captain = units.first { it.unitId == "shield-captain" }
        val trajann = units.first { it.unitId == "trajann" }
        assertTrue(runCatching { warlords().set(rosterId, captain.instanceId, 1) }.isFailure)
        warlords().set(rosterId, trajann.instanceId, 1)
        assertEquals(trajann.instanceId, warlords().observe(rosterId).first()!!.rosterUnitInstanceId)
    }
}
