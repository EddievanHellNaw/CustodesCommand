package com.example.custodescommand.feature.enhancements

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
fun SmartEnhancementDialog(
    state: RosterEnhancementsUiState,
    onDismiss: () -> Unit,
    onConfirm: (AvailableEnhancement, String) -> Unit
) {
    var enhancementKey by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedUnit by rememberSaveable { mutableStateOf<String?>(null) }
    val roster = state.roster ?: return
    // Restrict the picker to options that have not already been assigned.
    // Current Room primary key supports one copy per enhancement; multi-copy
    // Upgrades require a separate later schema migration.
    val assignedKeys = state.assignments.map { "${it.detachmentId}:${it.enhancementId}" }.toSet()
    val options = state.options.filter { "${it.detachmentId}:${it.enhancementId}" !in assignedKeys }
    val choice = options.firstOrNull { "${it.detachmentId}:${it.enhancementId}" == enhancementKey }
    val occupied = state.assignments.map { it.rosterUnitInstanceId }.toSet()
    val spec = choice?.let { EnhancementTargetRules.lookup(it.detachmentId, it.name) }
    val candidates = if (choice == null) emptyList() else roster.units.filter { unit ->
        val group = CustodesAttachmentRules.groupMembers(unit.instanceId, state.attachments)
        EnhancementTargetRules.evaluate(
            spec, unit.unitId, state.unitKeywords[unit.instanceId].orEmpty(),
            currentlyAttached = group, occupiedInstances = occupied,
            targetInstanceId = unit.instanceId
        ).verdict == TargetVerdict.ELIGIBLE
    }
    val candidateIds = candidates.map { it.instanceId }.toSet()
    LaunchedEffect(enhancementKey, candidateIds) {
        if (selectedUnit !in candidateIds) selectedUnit = null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign enhancement") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Choose enhancement", style = MaterialTheme.typography.titleSmall)
                LazyColumn(Modifier.heightIn(max = 175.dp)) {
                    items(options, key = { "${it.detachmentId}:${it.enhancementId}" }) { option ->
                        val key = "${option.detachmentId}:${option.enhancementId}"
                        Row(Modifier.fillMaxWidth().clickable { enhancementKey = key }.padding(vertical = 2.dp)) {
                            RadioButton(selected = enhancementKey == key, onClick = { enhancementKey = key })
                            Column(Modifier.padding(start = 5.dp)) {
                                Text(option.name, style = MaterialTheme.typography.bodyMedium)
                                Text("${option.points} pts · ${option.detachmentId}",
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                HorizontalDivider()
                Text("Eligible roster units (${candidates.size})", style = MaterialTheme.typography.titleSmall)
                if (choice != null && candidates.isEmpty()) {
                    Text("No qualifying model/unit is available. Check its keywords, Epic Hero status or existing attached-unit enhancement.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                }
                LazyColumn(Modifier.heightIn(max = 165.dp)) {
                    items(candidates, key = { it.instanceId }) { unit ->
                        Row(Modifier.fillMaxWidth().clickable { selectedUnit = unit.instanceId }.padding(vertical = 2.dp)) {
                            RadioButton(selected = selectedUnit == unit.instanceId,
                                onClick = { selectedUnit = unit.instanceId })
                            Text("${state.unitNames[unit.unitId] ?: unit.unitId} · ${unit.modelCount} models",
                                modifier = Modifier.padding(top = 12.dp, start = 5.dp),
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Text("Only matching keyword/role targets appear. An enhancement applies to its qualifying model; multi-model character targeting is not yet individually tracked.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(
                enabled = choice != null && (selectedUnit?.let { it in candidateIds } == true) && !state.saving,
                onClick = {
                    val instance = selectedUnit
                    if (choice != null && instance != null) onConfirm(choice, instance)
                }
            ) { Text("Assign") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
