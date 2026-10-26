package com.example.custodescommand.feature.gamemode

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.*

/** Compact Ka'tah and army-rule reference suitable for Game Mode's References tab. */
@Composable
fun CustodesBattleReminders() {
    var open by remember { mutableStateOf<CustodesReminder?>(null) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("ARMY RULES", style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CustodesQuickRules.armyRules.forEach { r ->
                AssistChip(onClick = { open = r }, label = { Text(r.title) })
            }
        }
        Text("MARTIAL KA'TAHS", style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CustodesQuickRules.katahs.forEach { r ->
                AssistChip(onClick = { open = r }, label = { Text(r.title) })
            }
        }
    }
    open?.let { r ->
        AlertDialog(
            onDismissRequest = { open = null },
            title = { Text(r.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("WHEN: ${r.phase}", color = MaterialTheme.colorScheme.primary)
                    Text(r.summary)
                    Text("Quick reminder — consult the current codex for complete conditions.",
                        style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { open = null }) { Text("Close") } }
        )
    }
}

/** Enhancement pop-up reuses existing verified summaries; source can always be opened. */
@Composable
fun EnhancementReminder(
    enhancement: AssignedEnhancement,
    onOpenSourcePage: (Int) -> Unit
) {
    val entry = EnhancementQuickEffects.entry(
        enhancement.detachmentId, enhancement.name
    )
    if (entry != null) {
        Text("WHEN: ${entry.timing}")
        Text("TARGET: ${entry.eligibility}")
        Text("EFFECT: ${entry.effect}")
    } else {
        Text("Source text not verified; open the codex page.")
    }
    var open by remember { mutableStateOf(false) }
    TextButton(onClick = { open = true }) { Text("${enhancement.name} · reminder") }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        title = { Text(enhancement.name) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("+${enhancement.points} pts", color = MaterialTheme.colorScheme.primary)

                enhancement.eligibilityText?.takeIf { it.isNotBlank() }?.let { Text(it) }
                TextButton(onClick = { open = false; onOpenSourcePage(enhancement.sourcePage) }) {
                    Text("Open source page ${enhancement.sourcePage}")
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text("Close") } }
    )
}

/** Stratagem quick view; no invented effects for index-only records. */
@Composable
fun StratagemReminder(
    stratagem: GameStratagem,
    onOpenSourcePage: (Int) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    TextButton(onClick = { open = true }) { Text("${stratagem.rule.name} · reminder") }
    if (open) AlertDialog(
        onDismissRequest = { open = false },
        title = { Text("${stratagem.rule.name} · ${stratagem.rule.cpCost} CP") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("PHASE: ${stratagem.rule.phase}")
                stratagem.rule.whenText?.let { Text("WHEN: $it") }
                stratagem.rule.targetText?.let { Text("TARGET: $it") }
                Text(stratagem.rule.effectText?.takeIf { it.isNotBlank() }
                    ?: StratagemQuickEffects.summary(stratagem.rule.name)
                    ?: "Exact stratagem effect not yet verified in the local reference. Open the source page.")
                TextButton(onClick = { open = false; onOpenSourcePage(stratagem.rule.sourcePage) }) {
                    Text("Source page ${stratagem.rule.sourcePage}")
                }
            }
        },
        confirmButton = { TextButton(onClick = { open = false }) { Text("Close") } }
    )
}
