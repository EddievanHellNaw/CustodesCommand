package com.example.custodescommand.feature.gamemode

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.KatahSessionCodec
import com.example.custodescommand.core.domain.model.MartialKatah

private val cardGold = Color(0xFFD9B762)
private val cardDark = Color(0xFF232329)

/** Drop-in replacement for KatahTrackerRowV26; uses the SAME session state/codec. */
@Composable
fun KatahTrackerRowV28(
    groupKey: String,
    statuses: SnapshotStateMap<String, String>,
    favouredBonuses: List<FavouredKatahBonus>
) {
    val session = KatahSessionCodec.decode(statuses[groupKey])
    val lastUsed = session.used.lastOrNull()
    var showPicker by rememberSaveable(groupKey) { mutableStateOf(false) }
    var showReReady by rememberSaveable(groupKey) { mutableStateOf(false) }
    var showUsedReminder by rememberSaveable(groupKey) { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("MARTIAL KA'TAH", style = MaterialTheme.typography.labelMedium, color = cardGold)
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
                    lastUsed != null -> showReReady = true
                    else -> statuses[groupKey] = KatahSessionCodec.encode(session.ready())
                }
            }) {
                Text(if (session.readied) "Choose" else if (lastUsed != null) "Re-ready" else "Ready")
            }
        }
        if (lastUsed != null && !session.readied) {
            val favoured = favouredBonuses.filter { it.katah == lastUsed }
            TextButton(onClick = { showUsedReminder = true }, contentPadding = PaddingValues(0.dp)) {
                Text("View ${lastUsed.displayName} effect" + if (favoured.isNotEmpty()) " ★" else "")
            }
        }
    }

    if (showPicker) {
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Choose Martial Ka'tah") },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 450.dp),
                    verticalArrangement = Arrangement.spacedBy(9.dp),
                    contentPadding = PaddingValues(bottom = 6.dp)
                ) {
                    item {
                        Text(
                            "Activate only when the selected Ka'tah's WHEN condition is met.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(MartialKatah.entries, key = { it.name }) { katah ->
                        KatahChoiceCardV28(
                            katah = katah,
                            bonuses = favouredBonuses.filter { it.katah == katah },
                            onClick = {
                                statuses[groupKey] = KatahSessionCodec.encode(session.use(katah))
                                showPicker = false
                            }
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        )
    }

    if (showReReady) {
        AlertDialog(
            onDismissRequest = { showReReady = false },
            title = { Text("Re-ready this unit?") },
            text = { Text("Only do this if a rule allows it, or when your next Command phase begins.") },
            confirmButton = {
                TextButton(onClick = {
                    statuses[groupKey] = KatahSessionCodec.encode(session.ready())
                    showReReady = false
                }) { Text("Re-ready") }
            },
            dismissButton = { TextButton(onClick = { showReReady = false }) { Text("Cancel") } }
        )
    }

    if (showUsedReminder && lastUsed != null) {
        AlertDialog(
            onDismissRequest = { showUsedReminder = false },
            title = { Text(lastUsed.displayName) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("WHEN: ${lastUsed.whenToUse}")
                    Text(lastUsed.reminder)
                    favouredBonuses.filter { it.katah == lastUsed }.forEach { bonus ->
                        HorizontalDivider(color = cardGold.copy(alpha = 0.4f))
                        Text("★ ${bonus.detachmentName} · additional effect", color = cardGold)
                        Text(bonus.additionalEffect)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUsedReminder = false }) { Text("Close") }
            }
        )
    }
}

/** One readable, fully tappable card; visual style matches the compact roster cards. */
@Composable
private fun KatahChoiceCardV28(
    katah: MartialKatah,
    bonuses: List<FavouredKatahBonus>,
    onClick: () -> Unit
) {
    val isFavoured = bonuses.isNotEmpty()
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isFavoured) 1.5.dp else 1.dp,
            if (isFavoured) cardGold else cardGold.copy(alpha = 0.27f)),
        colors = CardDefaults.cardColors(containerColor = cardDark)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(katah.displayName, Modifier.weight(1f), color = cardGold,
                    style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("›", style = MaterialTheme.typography.titleLarge, color = cardGold)
            }
            if (isFavoured) {
                Text("★ FAVOURED KA'TAH · ${bonuses.joinToString { it.detachmentName }}",
                    color = cardGold, style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold)
            }
            Text("WHEN · ${katah.whenToUse}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(katah.reminder, style = MaterialTheme.typography.bodySmall)
            bonuses.forEach { bonus ->
                HorizontalDivider(color = cardGold.copy(alpha = 0.3f))
                Text("BONUS · ${bonus.detachmentName}",
                    color = cardGold, style = MaterialTheme.typography.labelSmall)
                Text(bonus.additionalEffect, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
