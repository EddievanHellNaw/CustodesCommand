package com.example.custodescommand.feature.rosters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.custodescommand.core.data.repository.DetachmentRepository
import com.example.custodescommand.core.domain.model.ShieldHostIdentity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Read-only appearance projection. Uses existing roster-detachment relationship;
 * does not copy a Shield Host ID into roster rows or alter any game state.
 */
class ShieldHostAppearanceViewModel(
    detachmentRepository: DetachmentRepository
) : ViewModel() {
    val shieldHostByRoster: StateFlow<Map<String, String>> =
        detachmentRepository.observeAllSelectedIdsByRoster()
            .map { selections -> ShieldHostIdentity.forRosters(selections) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
                initialValue = emptyMap()
            )
}
