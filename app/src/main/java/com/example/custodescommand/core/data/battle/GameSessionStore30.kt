package com.example.custodescommand.core.data.battle

import android.content.Context
import com.example.custodescommand.core.domain.model.BattleTracker30
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/** Per-roster, app-private session data. No Room migration or network permission. */
class GameSessionStore30(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "custodes_battle_sessions_v30", Context.MODE_PRIVATE
    )

    suspend fun read(rosterId: String): BattleTracker30 = withContext(Dispatchers.IO) {
        val raw = preferences.getString(rosterId, null) ?: return@withContext BattleTracker30()
        runCatching {
            val data = JSONObject(raw)
            BattleTracker30(
                round = data.optInt("round", 1).coerceIn(1, 5),
                cp = data.optInt("cp", 0).coerceAtLeast(0),
                coreCpGained = data.intArray("coreGained", 2),
                bonusCpGained = data.intArray("bonusGained", 1),
                primary = data.intArray("primary", 15),
                secondary = data.intArray("secondary", 15),
                endBattlePrimary = data.optInt("finalPrimary", 0).coerceIn(0, 45),
                endBattleSecondary = data.optInt("finalSecondary", 0).coerceIn(0, 45),
                battleReady = data.optBoolean("battleReady", false),
                ownDisposition = data.optString("ownDisposition"),
                opponentDisposition = data.optString("opponentDisposition"),
                primaryMission = data.optString("primaryMission"),
                secondaryMode = data.optString("secondaryMode", "Tactical"),
                activeSecondaries = data.optJSONArray("activeSecondaries")?.let { array ->
                    (0 until array.length()).mapNotNull { array.optString(it).takeIf(String::isNotBlank) }
                }.orEmpty(),
                notes = data.optString("notes"),
                secondaryDeck = data.stringArray31("secondaryDeckV31"),
                discardedSecondaries = data.stringArray31("discardedV31"),
                tacticalLastDrawRound = data.optInt("lastDrawRoundV31", 0).coerceIn(0, 5)
            )
        }.getOrDefault(BattleTracker30())
    }

    /** Apply the latest edit to in-process preferences immediately before navigation can dispose the ViewModel. */
    fun applyLatest(rosterId: String, session: BattleTracker30) {
        preferences.edit().putString(rosterId, serialize(session)).apply()
    }

    suspend fun write(rosterId: String, session: BattleTracker30) = withContext(Dispatchers.IO) {
        check(preferences.edit().putString(rosterId, serialize(session)).commit()) {
            "Unable to save game progress"
        }
    }

    private fun serialize(session: BattleTracker30): String {
        val data = JSONObject()
            .put("schema", 1)
            .put("round", session.round)
            .put("cp", session.cp)
            .put("coreGained", JSONArray(session.coreCpGained))
            .put("bonusGained", JSONArray(session.bonusCpGained))
            .put("primary", JSONArray(session.primary))
            .put("secondary", JSONArray(session.secondary))
            .put("finalPrimary", session.endBattlePrimary)
            .put("finalSecondary", session.endBattleSecondary)
            .put("battleReady", session.battleReady)
            .put("ownDisposition", session.ownDisposition)
            .put("opponentDisposition", session.opponentDisposition)
            .put("primaryMission", session.primaryMission)
            .put("secondaryMode", session.secondaryMode)
            .put("activeSecondaries", JSONArray(session.activeSecondaries))
            .put("notes", session.notes)
            .put("secondaryDeckV31", JSONArray(session.secondaryDeck))
            .put("discardedV31", JSONArray(session.discardedSecondaries))
            .put("lastDrawRoundV31", session.tacticalLastDrawRound)
        return data.toString()
    }

    private fun JSONObject.stringArray31(key: String): List<String> {
        val values = optJSONArray(key) ?: return emptyList()
        return (0 until values.length()).mapNotNull { idx ->
            values.optString(idx).takeIf { it.isNotBlank() }
        }.distinct()
    }

    private fun JSONObject.intArray(key: String, maximum: Int): List<Int> {
        val source = optJSONArray(key) ?: JSONArray()
        return List(5) { index -> source.optInt(index, 0).coerceIn(0, maximum) }
    }
}
