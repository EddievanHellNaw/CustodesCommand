package com.example.custodescommand.feature.rosters

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.UnitSummary
import com.example.custodescommand.core.domain.model.*
import com.example.custodescommand.feature.attachments.AttachmentsUiState
import com.example.custodescommand.feature.media.MiniatureThumbnail
import com.example.custodescommand.feature.media.UnitPhotosUiState
import java.io.File
import com.example.custodescommand.ui.design.CustodesArmyHero
import com.example.custodescommand.ui.design.CustodesCompactRosterCardV27
import com.example.custodescommand.ui.design.CustodesRosterUnitCard
import com.example.custodescommand.ui.design.CustodesScrollTabs
import com.example.custodescommand.ui.design.CustodesGoldButton
import com.example.custodescommand.ui.design.CustodesRosterTabsV27
import com.example.custodescommand.ui.design.CustodesSectionTitle

private val CustodesGold = Color(0xFFD6B65F)
private val CustodesRed = Color(0xFFF28C8C)

/**
 * A clean roster presentation. Only the editor ViewModel owns edits; this
 * composable receives immutable state and emits UI actions through callbacks.
 * Existing Navigation 3 destinations are deliberately kept in the app shell.
 */
@Composable
fun RosterCommandScreen(
    rosterId: String,
    state: RosterEditorUiState,
    preflightIssues: List<PreflightIssue>?,
    photoState: UnitPhotosUiState,
    photoRevision: Long,
    photoFor: (String) -> File?,
    deletionState: RosterDeletionState,
    onAddUnit: (String, Int) -> Unit,
    onRemoveUnit: (String) -> Unit,
    onEquipUnit: (String) -> Unit,
    onOpenUnit: (String) -> Unit,
    onManageDetachments: () -> Unit,
    onManageEnhancements: () -> Unit,
    onOpenRules: () -> Unit,
    onStartGame: () -> Unit,
    onDeleteRoster: () -> Unit,
    onPhotoSelected: (String, Uri) -> Unit,
    onRemovePhoto: (String) -> Unit,
    warlordState: WarlordUiState,
    onAssignWarlord: (String, Int) -> Unit,
    onDismissWarlordError: () -> Unit,
    onManageAttachments: () -> Unit,
    attachmentState: AttachmentsUiState? = null,
    shieldHostId: String? = null
) {
    var showAddDialog by rememberSaveable(rosterId) { mutableStateOf(false) }
    var showDeleteDialog by rememberSaveable(rosterId) { mutableStateOf(false) }
    var removeInstanceId by rememberSaveable(rosterId) { mutableStateOf<String?>(null) }
    var photoTargetId by rememberSaveable(rosterId) { mutableStateOf<String?>(null) }
    var activeTab by rememberSaveable(rosterId) { mutableStateOf("Overview") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val instanceId = photoTargetId
        if (uri != null && instanceId != null) onPhotoSelected(instanceId, uri)
        photoTargetId = null
    }

    // Alternative document-provider route for devices/cloud photo providers that
    // do not serve Photo Picker URIs reliably. Import happens immediately.
    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val instanceId = photoTargetId
        if (uri != null && instanceId != null) onPhotoSelected(instanceId, uri)
        photoTargetId = null
    }

    if (state.rosterId != rosterId || state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val roster = state.roster
    if (roster == null) {
        Text(
            text = state.loadError ?: "Roster not found.",
            modifier = Modifier.padding(20.dp),
            color = MaterialTheme.colorScheme.error
        )
        return
    }

    val definitions = remember(state.availableUnits) {
        state.availableUnits.associateBy { it.id }
    }
    val baseCosts = remember(state.points) {
        state.points?.lines?.associateBy { it.rosterUnitId }.orEmpty()
    }
    val isDeleting = deletionState is RosterDeletionState.Deleting &&
        deletionState.rosterId == rosterId

    Column(
        Modifier.fillMaxSize().padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (state.actionError != null || state.pricingError != null || photoState.errorMessage != null) {
            Text(
                state.actionError ?: state.pricingError ?: photoState.errorMessage.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        val attachmentLabels = remember(roster.units, state.availableUnits, attachmentState?.attachments) {
            buildRosterAttachmentLabels(
                roster = roster,
                unitNames = definitions.mapValues { it.value.name },
                attachments = attachmentState?.attachments.orEmpty()
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item(key = "points-hero") {

                    CustodesArmyHero(
                        rosterName = roster.name,
                        totalPoints = state.armyTotalPoints,
                        pointsLimit = roster.pointsLimit,
                        basePoints = state.points?.totalPoints,
                        enhancementPoints = state.enhancementPoints,
                        wargearPoints = state.wargearPoints,
                        shieldHostId = shieldHostId,
                    )
            }
            item(key = "roster-tabs") {
                CustodesRosterTabsV27(
                    selected = activeTab,
                    onSelect = { tab ->
                        when (tab) {
                            "Detachments" -> onManageDetachments()
                            "Enhancements" -> onManageEnhancements()
                            "Rules" -> onOpenRules()
                            else -> activeTab = tab
                        }
                    }
                )
            }

            if (activeTab == "Overview") {
                item {
                    WarlordControls(
                        state = warlordState,
                        onAssign = onAssignWarlord,
                        onDismissError = onDismissWarlordError
                    )
                    OutlinedButton(onClick = onManageAttachments, modifier = Modifier.fillMaxWidth()) {
                        Text("Manage Leaders & Supports")
                    }
                }
                if (preflightIssues != null) {
                    item { CompactArmyCheck(preflightIssues) }
                }
            }

            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Units", style = MaterialTheme.typography.titleLarge,
                        fontFamily = FontFamily.Serif)
                    Text(
                        "${roster.units.size} squads",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if (roster.units.isEmpty()) {
                item {
                    Text("This roster is empty. Add a unit to get started.")
                }
            }

            items(roster.units, key = { it.instanceId }) { rosterUnit ->
                val instanceId = rosterUnit.instanceId
                CustodesCompactRosterCardV27(
                    unitId = rosterUnit.unitId,
                    unitName = definitions[rosterUnit.unitId]?.name ?: rosterUnit.unitId,
                    modelCount = rosterUnit.modelCount,
                    points = baseCosts[instanceId]?.points,
                    photo = photoFor(instanceId),
                    photoRevision = photoRevision,
                    attachedLabel = attachmentLabels[instanceId],
                    photoBusy = instanceId in photoState.busyUnitIds,
                    onEquip = { onEquipUnit(instanceId) },
                    onDetails = { onOpenUnit(rosterUnit.unitId) },
                    onRemove = { removeInstanceId = instanceId },
                    onPickPhoto = {
                        photoTargetId = instanceId
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onBrowsePhoto = {
                        photoTargetId = instanceId
                        documentPicker.launch(arrayOf("image/*"))
                    },
                    onClearPhoto = { onRemovePhoto(instanceId) }
                )
            }
        }

        CustodesGoldButton(
            text = "+ Add Unit",
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isSaving && !isDeleting
        )
    }

    if (showAddDialog) {
        RosterAddUnitDialog(
            units = state.availableUnits,
            onDismiss = { showAddDialog = false },
            onAdd = { unitId, count ->
                onAddUnit(unitId, count)
                showAddDialog = false
            }
        )
    }
    if (removeInstanceId != null) {
        AlertDialog(
            onDismissRequest = { removeInstanceId = null },
            title = { Text("Remove this squad?") },
            text = { Text("Its equipment and assigned enhancements will also be removed.") },
            confirmButton = {
                TextButton(onClick = {
                    removeInstanceId?.let(onRemoveUnit)
                    removeInstanceId = null
                }) { Text("Remove", color = CustodesRed) }
            },
            dismissButton = { TextButton(onClick = { removeInstanceId = null }) { Text("Cancel") } }
        )
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { if (!isDeleting) showDeleteDialog = false },
            title = { Text("Permanently delete ${roster.name}?") },
            text = {
                val failure = deletionState as? RosterDeletionState.Failed
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("This deletes the saved army, its squads and their private mini photos. This cannot be undone.")
                    if (failure?.rosterId == rosterId) {
                        Text(failure.message, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDeleteRoster, enabled = !isDeleting) {
                    Text(if (isDeleting) "Deleting…" else "Delete roster", color = CustodesRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }, enabled = !isDeleting) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun RosterAddUnitDialog(
    units: List<UnitSummary>,
    onDismiss: () -> Unit,
    onAdd: (String, Int) -> Unit
) {
    var search by rememberSaveable { mutableStateOf("") }
    var selectedUnitId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCount by rememberSaveable { mutableIntStateOf(0) }
    val selected = units.firstOrNull { it.id == selectedUnitId }
    val filtered = units.filter {
        it.name.contains(search, ignoreCase = true) || it.category.contains(search, ignoreCase = true)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a unit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search datasheets") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(Modifier.heightIn(max = 240.dp)) {
                    items(filtered, key = { it.id }) { unit ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                selectedUnitId = unit.id
                                selectedCount = unit.allowedModelCounts.minOrNull() ?: 0
                            }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selectedUnitId == unit.id,
                                onClick = {
                                    selectedUnitId = unit.id
                                    selectedCount = unit.allowedModelCounts.minOrNull() ?: 0
                                }
                            )
                            Text(unit.name, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                if (selected != null) {
                    Text("Unit size", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        selected.allowedModelCounts.sorted().forEach { count ->
                            FilterChip(
                                selected = selectedCount == count,
                                onClick = { selectedCount = count },
                                label = { Text("$count") }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selected != null && selectedCount in selected.allowedModelCounts,
                onClick = { selected?.let { onAdd(it.id, selectedCount) } }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/**
 * Read-only view labels for attachments already saved by Lesson 18.
 * Keys are roster-unit instance IDs, NOT datasheet IDs.
 */
private fun buildRosterAttachmentLabels(
    roster: Roster,
    unitNames: Map<String, String>,
    attachments: List<RosterAttachment>
): Map<String, String> {
    val unitsByInstance = roster.units.associateBy { it.instanceId }
    fun nameOf(instanceId: String): String {
        val unitId = unitsByInstance[instanceId]?.unitId ?: return "Unknown squad"
        return unitNames[unitId] ?: unitId
    }
    val result = mutableMapOf<String, String>()
    attachments.forEach { attachment ->
        if (attachment.sourceInstanceId in unitsByInstance &&
            attachment.bodyguardInstanceId in unitsByInstance) {
            result[attachment.sourceInstanceId] =
                "Attached to: ${nameOf(attachment.bodyguardInstanceId)}"
        }
    }
    attachments.groupBy { it.bodyguardInstanceId }.forEach { (bodyguardId, members) ->
        if (bodyguardId in unitsByInstance) {
            result[bodyguardId] = members.mapNotNull { member ->
                if (member.sourceInstanceId in unitsByInstance) {
                    "${member.role.name.lowercase().replaceFirstChar { it.uppercase() }}: ${nameOf(member.sourceInstanceId)}"
                } else null
            }.joinToString(" · ")
        }
    }
    return result
}
