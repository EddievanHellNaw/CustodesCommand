package com.example.custodescommand.feature.gamemode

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.*

private val StratagemGold = Color(0xFFD6B65F)

/**
 * Lesson 29: replacing ONLY the old Stratagems tab presentation.
 * Universal is always available. All other groups derive from selected
 * detachment detail records, never from the full unselected catalogue.
 */
@Composable
fun GameModeStratagemsV31(
    game: GameModeSnapshot,
    modifier: Modifier = Modifier,
    onOpenSourcePage: (Int) -> Unit,
    onOpenCoreRules: () -> Unit
) {
    val sessionVm = rememberGameSessionVm31()
    LaunchedEffect(game.rosterId) { sessionVm.open(game.rosterId) }
    val battleUi by sessionVm.state.collectAsState()
    var confirmSpend by remember { mutableStateOf<GameStratagem?>(null) }
    var phaseName by rememberSaveable(game.rosterId) {
        mutableStateOf(GamePhase.ALL.name)
    }
    val phase = GamePhase.entries.firstOrNull { it.name == phaseName } ?: GamePhase.ALL
    val groups = remember(game, phase) { GameStratagemGrouping.forRoster(game, phase) }

    // One group expanded at a time keeps Game Mode compact on a phone.
    var expandedGroupId by rememberSaveable(game.rosterId) {
        mutableStateOf("universal")
    }
    var selectedRule by remember { mutableStateOf<GameStratagem?>(null) }

    Column(modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GamePhase.entries.forEach { candidate ->
                FilterChip(
                    selected = candidate == phase,
                    onClick = { phaseName = candidate.name },
                    label = { Text(candidate.label) }
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(groups, key = { "group-${it.id}" }) { group ->
                val expanded = expandedGroupId == group.id
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Card(
                        onClick = {
                            expandedGroupId = if (expanded) "" else group.id
                        },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StratagemGold.copy(alpha = if (expanded) .75f else .30f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(if (group.universal) "✦" else "⚜", color = StratagemGold)
                            Text(
                                group.title,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("${group.stratagems.size}", style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (expanded) "▴" else "▾", color = StratagemGold,
                                style = MaterialTheme.typography.titleLarge)
                        }
                    }
                    if (expanded) {
                        if (group.stratagems.isEmpty()) {
                            Text(
                                "No stratagems match this phase.",
                                Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        } else {
                            group.stratagems.forEach { stratagem ->
                                StratagemCompactRow(stratagem) { selectedRule = stratagem }
                            }
                        }
                    }
                }
            }
        }
    }

    confirmSpend?.let { selected ->
        ConfirmStratagemSpendV31(
            selected = selected,
            available = battleUi.battle.cp,
            onCancel = { confirmSpend = null },
            onConfirm = {
                sessionVm.edit { it.spendCp(selected.rule.cpCost) }
                confirmSpend = null
            }
        )
    }
    selectedRule?.let { selected ->
        AlertDialog(
            onDismissRequest = { selectedRule = null },
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(selected.rule.name)
                    Text("${selected.rule.cpCost} CP · ${selected.detachmentName}",
                        color = StratagemGold, style = MaterialTheme.typography.labelMedium)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RuleDetailLine("PHASE", selected.rule.phase)
                    selected.rule.whenText?.let { RuleDetailLine("WHEN", it) }
                    selected.rule.targetText?.let { RuleDetailLine("TARGET", it) }
                    selected.rule.effectText?.let { RuleDetailLine("EFFECT", it) }
                    if (selected.detachmentId == "universal") {
                        Text("Quick summary of the universal rule; check the Core Rules for exact wording.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else if (selected.rule.textStatus != "VERIFIED") {
                        Text("Reference summary; source-page wording takes precedence.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedRule = null }) { Text("Close") }
            },
            dismissButton = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        selectedRule = null
                        if (selected.detachmentId == "universal") onOpenCoreRules()
                        else if (selected.rule.sourcePage > 0) onOpenSourcePage(selected.rule.sourcePage)
                    }) {
                        Text(if (selected.detachmentId == "universal") "Core Rules" else "Source")
                    }
                    if (!battleUi.loading && battleUi.rosterId == game.rosterId) {
                        TextButton(
                            enabled = battleUi.battle.cp >= selected.rule.cpCost,
                            onClick = {
                                confirmSpend = selected
                                selectedRule = null
                            }
                        ) { Text("Use · ${selected.rule.cpCost} CP") }
                    }
                }
            }
        )
    }
}

/** Spending requires confirmation. Merely opening a stratagem always costs 0 CP. */
@Composable
private fun ConfirmStratagemSpendV31(
    selected: GameStratagem,
    available: Int,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(onDismissRequest = onCancel,
        title = { Text("Use ${selected.rule.name}?") },
        text = { Text("Spend ${selected.rule.cpCost} CP? Available: $available CP. " +
            "Check any discounts or CP-cost modifiers before confirming.") },
        confirmButton = { TextButton(
            enabled = available >= selected.rule.cpCost,
            onClick = onConfirm
        ) { Text("Spend ${selected.rule.cpCost} CP") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
    )
}

@Composable
private fun StratagemCompactRow(stratagem: GameStratagem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(start = 13.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, StratagemGold.copy(alpha = .18f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(stratagem.rule.name, style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold)
                Text(stratagem.rule.phase, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${stratagem.rule.cpCost} CP", color = StratagemGold,
                style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun RuleDetailLine(label: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = StratagemGold)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
