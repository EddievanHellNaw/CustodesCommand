package com.example.custodescommand.feature.gamemode

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.KatahSessionCodec
import com.example.custodescommand.core.domain.model.MartialKatah

/** Optional UI improvement for Lesson 25's existing per-group session tracker. */
@Composable
fun KatahTrackerRowV26(
    groupKey: String,
    statuses: SnapshotStateMap<String, String>
) {
    val session = KatahSessionCodec.decode(statuses[groupKey])
    var showPicker by rememberSaveable(groupKey) { mutableStateOf(false) }
    var showReReadyConfirmation by rememberSaveable(groupKey) { mutableStateOf(false) }
    var showLastUsed by rememberSaveable(groupKey) { mutableStateOf(false) }
    val lastUsed = session.used.lastOrNull()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    "MARTIAL KA'TAH",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    when {
                        session.readied -> "● READY"
                        lastUsed != null -> "○ USED · ${lastUsed.displayName}"
                        else -> "○ NOT READY"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedButton(onClick = {
                when {
                    session.readied -> showPicker = true
                    lastUsed != null -> showReReadyConfirmation = true
                    else -> statuses[groupKey] = KatahSessionCodec.encode(session.ready())
                }
            }) {
                Text(when {
                    session.readied -> "Choose"
                    lastUsed != null -> "Re-ready"
                    else -> "Ready"
                })
            }
        }
        if (lastUsed != null && !session.readied) {
            TextButton(onClick = { showLastUsed = true }) {
                Text("Last used: ${lastUsed.displayName} · View effect")
            }
        }
    }

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Choose Martial Ka'tah") },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "Choose only when its WHEN condition is met.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    MartialKatah.entries.forEach { katah ->
                        OutlinedButton(
                            onClick = {
                                statuses[groupKey] = KatahSessionCodec.encode(session.use(katah))
                                showPicker = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(katah.displayName, fontWeight = FontWeight.Bold)
                                Text("WHEN: ${katah.whenToUse}", style = MaterialTheme.typography.labelSmall)
                                Text(katah.reminder, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        )
    }
    if (showReReadyConfirmation) {
        AlertDialog(
            onDismissRequest = { showReReadyConfirmation = false },
            title = { Text("Re-ready this unit?") },
            text = { Text("Only re-ready now if a rule permits it. Otherwise, use Ready all at the start of your next Command phase.") },
            confirmButton = {
                TextButton(onClick = {
                    statuses[groupKey] = KatahSessionCodec.encode(session.ready())
                    showReReadyConfirmation = false
                }) { Text("Re-ready") }
            },
            dismissButton = {
                TextButton(onClick = { showReReadyConfirmation = false }) { Text("Cancel") }
            }
        )
    }
    if (showLastUsed && lastUsed != null) {
        AlertDialog(
            onDismissRequest = { showLastUsed = false },
            title = { Text(lastUsed.displayName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("WHEN: ${lastUsed.whenToUse}")
                    Text("EFFECT: ${lastUsed.reminder}")
                    Text(
                        "Used means this unit is no longer readied. Depending on the Ka'tah, an effect can still be active for its stated duration.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = { TextButton(onClick = { showLastUsed = false }) { Text("Close") } }
        )
    }
}
