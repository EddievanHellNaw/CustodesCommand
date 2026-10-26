package com.example.custodescommand.core.data.local

import android.content.Context
import androidx.room.withTransaction
import com.example.custodescommand.core.data.local.entity.CatalogImportStateEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/**
 * Lesson 21: additive-in-place reference import. No table clearing, no DB migration.
 * Requires Lesson 8 detachment entries and Lesson 7 unit profiles to be present.
 * A failed count/identity check rolls back the entire import.
 */
class CustodesRules21Importer(
    private val context: Context,
    private val db: CustodesDatabase
) {
    suspend fun importIfNeeded(): Boolean {
        val rules = readJson("rules/custodes_detachment_rules_l21_v1.json")
        val keywords = readJson("rules/custodes_keywords_l21_v1.json")
        val packId = rules.getString("packId")
        val detachmentDao = db.detachmentDao()
        val referenceDao = db.referenceDao()

        return db.withTransaction {
            if (referenceDao.hasImported(packId)) return@withTransaction false
            var stratagems = 0
            var enhancements = 0
            var profiles = 0
            val strata = rules.getJSONArray("stratagems")
            for (i in 0 until strata.length()) {
                val s = strata.getJSONObject(i)
                val displayName = if (s.getString("stratagemId") == "golden-light-of-the-moritades")
                    "Golden Light of the Moiraides" else s.getString("name")
                val affected = detachmentDao.updateStratagemRule(
                    s.getString("detachmentId"), s.getString("stratagemId"), displayName,
                    s.getString("whenText"), s.getString("targetText"),
                    s.getString("effectText"), s.getString("textStatus")
                )
                require(affected == 1) { "Missing stratagem ${s.getString("stratagemId")}: import Lesson 8 data first" }
                stratagems++
            }
            val enh = rules.getJSONArray("enhancements")
            for (i in 0 until enh.length()) {
                val e = enh.getJSONObject(i)
                val time = e.getString("timingText")
                // Current v8 enhancement table has no separate timing field.
                val compositeEffect = "WHEN: $time\nEFFECT: ${e.getString("effectText")}"
                val affected = detachmentDao.updateEnhancementRule(
                    e.getString("detachmentId"), e.getString("enhancementId"),
                    compositeEffect, e.getString("eligibilityText"), e.getString("textStatus")
                )
                require(affected == 1) { "Missing enhancement ${e.getString("enhancementId")}: import Lesson 8 data first" }
                enhancements++
            }
            val units = keywords.getJSONArray("unitKeywords")
            for (i in 0 until units.length()) {
                val u = units.getJSONObject(i)
                val affected = referenceDao.updateUnitProfileKeywords(
                    u.getString("unitId"), u.getJSONArray("keywords").toString()
                )
                require(affected == 1) { "Missing unit profile ${u.getString("unitId")}: seed reference data first" }
                profiles++
            }
            require(stratagems == 41 && enhancements == 29 && profiles == 29) {
                "Unexpected pack contents: $stratagems / $enhancements / $profiles"
            }
            referenceDao.markImported(CatalogImportStateEntity(
                importId = packId,
                importedAtEpochMillis = System.currentTimeMillis()
            ))
            true
        }
    }

    private suspend fun readJson(path: String): JSONObject = withContext(Dispatchers.IO) {
        context.assets.open(path).bufferedReader().use { JSONObject(it.readText()) }
    }
}
