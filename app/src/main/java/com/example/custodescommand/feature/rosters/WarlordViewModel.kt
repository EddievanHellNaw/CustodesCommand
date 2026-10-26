package com.example.custodescommand.feature.rosters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.custodescommand.core.data.repository.DetachmentRepository
import com.example.custodescommand.core.data.repository.RosterRepository
import com.example.custodescommand.core.data.repository.WarlordRepository
import com.example.custodescommand.core.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class WarlordUiState(
    val rosterId: String? = null,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val selected: RosterWarlord? = null,
    val candidates: List<WarlordCandidate> = emptyList(),
    val selectedDpCosts: List<Int> = emptyList(),
    val detachmentCount: Int = 0,
    val error: String? = null
) {
    val selectedName: String? get() = candidates.firstOrNull {
        it.instanceId == selected?.rosterUnitInstanceId
    }?.unitName
}

class WarlordViewModel(
    private val rosters: RosterRepository,
    private val detachments: DetachmentRepository,
    private val repository: WarlordRepository,
    private val initializeData: suspend () -> Unit
) : ViewModel() {
    private val mutableState = MutableStateFlow(WarlordUiState())
    val state: StateFlow<WarlordUiState> = mutableState.asStateFlow()
    private var watcher: Job? = null

    fun open(rosterId: String) {
        if (mutableState.value.rosterId == rosterId && watcher?.isActive == true) return
        watcher?.cancel()
        mutableState.value = WarlordUiState(rosterId = rosterId)
        watcher = viewModelScope.launch {
            try {
                initializeData()
                combine(rosters.observeRoster(rosterId),
                    detachments.observeSelectedIds(rosterId), repository.observe(rosterId))
                { roster, selected, warlord -> Triple(roster, selected, warlord) }
                    .collectLatest { (roster, selected, warlord) ->
                        val sourceCandidates = roster?.let { repository.candidates(it, selected) }.orEmpty()
                        val requiredTrajann = roster?.units?.any { it.unitId == "trajann" } == true
                        val options = if (requiredTrajann) sourceCandidates.map { c ->
                            if (c.unitId == "trajann") c else c.copy(
                                eligible = false,
                                restriction = "Trajann Valoris has the Supreme Commander requirement."
                            )
                        } else sourceCandidates
                        val costs = selected.mapNotNull { id -> detachments.findDetail(id)?.summary?.dpCost }
                        mutableState.update { current -> current.copy(
                            loading = false, selected = warlord, candidates = options,
                            selectedDpCosts = costs, detachmentCount = selected.size,
                            error = if (roster == null) "Roster could not be found." else current.error
                        ) }
                    }
            } catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                mutableState.update { it.copy(loading = false,
                    error = error.message ?: "Warlord information unavailable.") }
            }
        }
    }

    fun assign(instanceId: String, modelIndex: Int) {
        val rosterId = mutableState.value.rosterId ?: return
        if (mutableState.value.saving) return
        mutableState.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try { repository.set(rosterId, instanceId, modelIndex) }
            catch (cancelled: CancellationException) { throw cancelled }
            catch (error: Exception) {
                mutableState.update { it.copy(error = error.message ?: "Unable to assign Warlord.") }
            } finally { mutableState.update { it.copy(saving = false) } }
        }
    }

    fun dismissError() = mutableState.update { it.copy(error = null) }
}
