package com.example.custodescommand.feature.gamemode

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.custodescommand.core.data.battle.GameSessionStore30
import com.example.custodescommand.core.domain.model.BattleTracker30
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameSessionUiState30(
    val rosterId: String? = null,
    val loading: Boolean = true,
    val battle: BattleTracker30 = BattleTracker30(),
    val error: String? = null
)

/** Session score is mutable; GameModeSnapshot and the saved roster remain read-only. */
class GameSessionViewModel30(private val store: GameSessionStore30) : ViewModel() {
    private val mutable = MutableStateFlow(GameSessionUiState30())
    val state: StateFlow<GameSessionUiState30> = mutable.asStateFlow()
    private val writes = Channel<Pair<String, BattleTracker30>>(Channel.UNLIMITED)

    init {
        viewModelScope.launch {
            for ((rosterId, session) in writes) {
                runCatching { store.write(rosterId, session) }.onFailure { failure ->
                    if (mutable.value.rosterId == rosterId) {
                        mutable.update { it.copy(error = "Battle progress could not be saved: ${failure.message}") }
                    }
                }
            }
        }
    }

    fun open(rosterId: String) {
        if (mutable.value.rosterId == rosterId && !mutable.value.loading) return
        mutable.value = GameSessionUiState30(rosterId = rosterId)
        viewModelScope.launch {
            val result = runCatching { store.read(rosterId) }
            if (mutable.value.rosterId == rosterId) {
                mutable.value = GameSessionUiState30(
                    rosterId = rosterId,
                    loading = false,
                    battle = result.getOrDefault(BattleTracker30()),
                    error = result.exceptionOrNull()?.message
                )
            }
        }
    }

    fun edit(change: (BattleTracker30) -> BattleTracker30) {
        val stateNow = mutable.value
        val id = stateNow.rosterId ?: return
        if (stateNow.loading) return
        val next = change(stateNow.battle)
        if (next == stateNow.battle) return
        mutable.value = stateNow.copy(battle = next, error = null)
        // Stage this edit immediately so navigating away does not lose a queued score.
        runCatching { store.applyLatest(id, next) }
            .onFailure { failure -> mutable.update {
                it.copy(error = "Cannot stage battle progress: ${failure.message}")
            } }
        // Flush durably on IO in edit order.
        writes.trySend(id to next)
    }

    /** Explicit fresh-match action; call ONLY after user confirmation. */
    fun reset() = edit { BattleTracker30() }
}
