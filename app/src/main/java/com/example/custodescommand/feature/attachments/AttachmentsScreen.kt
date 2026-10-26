package com.example.custodescommand.feature.attachments

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.*

@Composable
fun AttachmentsScreen(
    rosterId: String,
    state: AttachmentsUiState,
    onAttach: (sourceId: String, bodyguardId: String) -> Unit,
    onDetach: (sourceId: String) -> Unit,
    onDismissError: () -> Unit
) {
    var selectedSourceId by rememberSaveable(rosterId) { mutableStateOf<String?>(null) }
    val roster = state.roster
    if (state.rosterId != rosterId || state.loading) {
        Box(Modifier.fillMaxSize().padding(24.dp)) { CircularProgressIndicator() }
        return
    }
    if (roster == null) { Text("Roster unavailable", Modifier.padding(16.dp)); return }
    val sources = roster.units.filter { CustodesAttachmentRules.options.containsKey(it.unitId) }
    val byId = roster.units.associateBy { it.instanceId }
    fun label(u: RosterUnit) = state.names[u.unitId] ?: u.unitId
    val missingSupport = CustodesAttachmentRules.unattachedSupports(roster, state.attachments)

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Leader & Support", style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary)
            Text("Each Bodyguard normally accepts one Leader and one Support. Only verified joins are selectable.",
                style = MaterialTheme.typography.bodySmall)
        }
        if (state.error != null) item {
            Text(state.error, color = MaterialTheme.colorScheme.error)
            TextButton(onClick = onDismissError) { Text("Dismiss") }
        }
        if (missingSupport.isNotEmpty()) item {
            Text("Unattached Support: ${missingSupport.joinToString { label(it) }}",
                color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        if (sources.isEmpty()) item { Text("Add a Leader or Support unit to your roster first.") }
        items(sources, key = { it.instanceId }) { source ->
            val assignment = state.attachments.firstOrNull { it.sourceInstanceId == source.instanceId }
            val option = CustodesAttachmentRules.options[source.unitId]!!
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(label(source), style = MaterialTheme.typography.titleMedium)
                    Text(option.role.name, color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium)
                    Text(assignment?.let { "Attached to: ${byId[it.bodyguardInstanceId]?.let(::label) ?: "Missing Bodyguard"}" }
                        ?: "Not attached", style = MaterialTheme.typography.bodyMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (assignment == null) OutlinedButton(onClick = { selectedSourceId = source.instanceId },
                            enabled = !state.saving) { Text("Attach") }
                        else OutlinedButton(onClick = { onDetach(source.instanceId) }, enabled = !state.saving) {
                            Text("Detach")
                        }
                    }
                }
            }
        }
    }
    selectedSourceId?.let { sourceId ->
        val source = roster.units.firstOrNull { it.instanceId == sourceId }
        if (source != null) {
            val targets = CustodesAttachmentRules.targetCandidates(source, roster, state.attachments)
            AlertDialog(onDismissRequest = { selectedSourceId = null },
                title = { Text("Choose Bodyguard") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (targets.isEmpty()) Text("No eligible Bodyguard has an available ${CustodesAttachmentRules.options[source.unitId]?.role} slot.")
                        else targets.forEach { bodyguard ->
                            Text(label(bodyguard) + " · ${bodyguard.modelCount} models",
                                modifier = Modifier.fillMaxWidth().clickable {
                                    onAttach(sourceId, bodyguard.instanceId)
                                    selectedSourceId = null
                                }.padding(vertical = 10.dp))
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { selectedSourceId = null }) { Text("Close") } }
            )
        }
    }
}
