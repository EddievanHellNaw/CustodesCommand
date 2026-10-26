package com.example.custodescommand.feature.attachments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.custodescommand.core.data.repository.AttachmentRepository
import com.example.custodescommand.core.data.repository.ReferenceRepository
import com.example.custodescommand.core.data.repository.RosterRepository
import com.example.custodescommand.core.domain.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class AttachmentsUiState(
    val rosterId: String? = null,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val roster: Roster? = null,
    val names: Map<String, String> = emptyMap(),
    val attachments: List<RosterAttachment> = emptyList(),
    val error: String? = null
)

class AttachmentsViewModel(
    private val rosters: RosterRepository,
    private val references: ReferenceRepository,
    private val attachmentsRepo: AttachmentRepository,
    private val initializeData: suspend () -> Unit
) : ViewModel() {
    private val _state = MutableStateFlow(AttachmentsUiState())
    val state: StateFlow<AttachmentsUiState> = _state.asStateFlow()
    private var watch: Job? = null

    fun open(rosterId: String) {
        if (_state.value.rosterId == rosterId && watch?.isActive == true) return
        watch?.cancel()
        _state.value = AttachmentsUiState(rosterId = rosterId)
        watch = viewModelScope.launch {
            try {
                initializeData()
                combine(rosters.observeRoster(rosterId), references.observeUnits(), attachmentsRepo.observe(rosterId)) {
                    roster, summaries, attached ->
                    AttachmentsUiState(rosterId, loading = false, roster = roster,
                        names = summaries.associate { it.id to it.name }, attachments = attached)
                }.collect { incoming ->
                    _state.update { current -> incoming.copy(saving = current.saving, error = current.error) }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.update { it.copy(loading = false, error = e.message ?: "Unable to load attachments") } }
        }
    }

    fun attach(sourceInstanceId: String, bodyguardInstanceId: String) {
        val rosterId = _state.value.rosterId ?: return
        mutate { attachmentsRepo.attach(rosterId, sourceInstanceId, bodyguardInstanceId) }
    }

    fun detach(sourceInstanceId: String) {
        val rosterId = _state.value.rosterId ?: return
        mutate { attachmentsRepo.detach(rosterId, sourceInstanceId) }
    }

    fun dismissError() { _state.update { it.copy(error = null) } }

    private fun mutate(block: suspend () -> Unit) {
        if (_state.value.saving) return
        _state.update { it.copy(saving = true, error = null) }
        viewModelScope.launch {
            try { block() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.update { it.copy(error = e.message ?: "Unable to save attachment") } }
            finally { _state.update { it.copy(saving = false) } }
        }
    }
}
