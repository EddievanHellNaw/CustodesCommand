package com.example.custodescommand.feature.gamemode

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.custodescommand.core.domain.model.BattleTracker30
import com.example.custodescommand.core.domain.model.ChapterApprovedMissions31
import com.example.custodescommand.core.data.battle.GameSessionStore30

private val BattleGold31 = Color(0xFFDDB85F)

@Composable
fun rememberGameSessionVm31(): GameSessionViewModel30 {
    val context = LocalContext.current.applicationContext
    val factory = remember(context) {
        viewModelFactory { initializer { GameSessionViewModel30(GameSessionStore30(context)) } }
    }
    return viewModel(factory = factory)
}

/** Attach the returned connection to the parent Column holding the active scrollable tab.
 * Negative Y = moving down through content; positive Y = returning upward.
 * It consumes NO scroll pixels, so the unit/stratagem list keeps scrolling normally.
 */
@Composable
fun rememberBattleHeaderScrollV31(onCollapsedChange: (Boolean) -> Unit): NestedScrollConnection {
    val latestCallback by rememberUpdatedState(onCollapsedChange)
    return remember {
        object : NestedScrollConnection {
            var accumulated = 0f
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput || kotlin.math.abs(available.y) < 0.5f) {
                    return Offset.Zero
                }
                if (accumulated * available.y < 0f) accumulated = 0f
                accumulated = (accumulated + available.y).coerceIn(-90f, 90f)
                if (accumulated < -38f) {
                    latestCallback(true)
                    accumulated = 0f
                } else if (accumulated > 38f) {
                    latestCallback(false)
                    accumulated = 0f
                }
                return Offset.Zero
            }
        }
    }
}

/** Use instead of GameBattleHeaderV30. Keep the Game Mode tab row BELOW this. */
@Composable
fun GameBattleHeaderV31(
    rosterId: String,
    collapsed: Boolean,
    onCollapsedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val vm = rememberGameSessionVm31()
    LaunchedEffect(rosterId) { vm.open(rosterId) }
    val ui by vm.state.collectAsState()
    var missionsOpen by rememberSaveable(rosterId) { mutableStateOf(false) }
    var resetConfirm by remember { mutableStateOf(false) }

    if (ui.loading || ui.rosterId != rosterId) {
        LinearProgressIndicator(modifier.fillMaxWidth())
        return
    }
    val battle = ui.battle
    val goldBorder = BorderStroke(1.dp, BattleGold31.copy(alpha = 0.45f))

    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = goldBorder,
        shape = RoundedCornerShape(14.dp)
    ) {
        if (collapsed) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("${battle.cp} CP", color = BattleGold31, fontWeight = FontWeight.Bold)
                TextButton(onClick = { vm.edit { it.adjustCp(1) } }) { Text("+") }
                VerticalDivider(Modifier.height(25.dp))
                Text("${battle.totalVp} VP", color = BattleGold31, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = { missionsOpen = true }) { Text("Missions") }
                IconButton(onClick = { onCollapsedChange(false) }) {
                    Text("⌄", style = MaterialTheme.typography.headlineSmall, color = BattleGold31)
                }
            }
        } else {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("BATTLE ROUND  ${battle.round} / 5", color = BattleGold31,
                        style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    TextButton(onClick = { vm.edit { it.changeRound(-1) } },
                        enabled = battle.round > 1) { Text("◀") }
                    TextButton(onClick = { vm.edit { it.changeRound(1) } },
                        enabled = battle.round < 5) { Text("▶") }
                    IconButton(onClick = { onCollapsedChange(true) }) {
                        Text("⌃", style = MaterialTheme.typography.headlineSmall, color = BattleGold31)
                    }
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("COMMAND POINTS", style = MaterialTheme.typography.labelSmall)
                        Text("${battle.cp} CP", style = MaterialTheme.typography.headlineSmall,
                            color = BattleGold31)
                    }
                    OutlinedButton(onClick = { vm.edit { it.adjustCp(-1) } }, enabled = battle.cp > 0) {
                        Text("−")
                    }
                    Spacer(Modifier.width(6.dp))
                    Button(onClick = { vm.edit { it.adjustCp(1) } }) { Text("+") }
                    Spacer(Modifier.width(18.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("VICTORY POINTS", style = MaterialTheme.typography.labelSmall)
                        Text("${battle.totalVp} VP", style = MaterialTheme.typography.headlineSmall,
                            color = BattleGold31)
                    }
                }
                Text("Primary ${battle.primaryVp}  ·  Secondary ${battle.secondaryVp}" +
                    if (battle.battleReady) "  ·  Painted 10" else "",
                    style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(battle.primaryMission.ifBlank { "Set dispositions to determine your Primary" },
                        modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall,
                        maxLines = 2)
                    TextButton(onClick = { missionsOpen = true }) { Text("Missions & VP  ›") }
                }
            }
        }
    }
    if (ui.error != null) Text(ui.error.orEmpty(), color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(horizontal = 12.dp), style = MaterialTheme.typography.bodySmall)

    if (missionsOpen) {
        BattleMissionSheetV31(
            battle = battle, edit = vm::edit, onDismiss = { missionsOpen = false },
            onReset = { resetConfirm = true }
        )
    }
    if (resetConfirm) {
        AlertDialog(onDismissRequest = { resetConfirm = false },
            title = { Text("Start another battle?") },
            text = { Text("This clears this roster's CP, VP and mission session, but leaves the army untouched.") },
            confirmButton = { TextButton(onClick = {
                vm.reset(); resetConfirm = false; missionsOpen = false
            }) { Text("Reset") } },
            dismissButton = { TextButton(onClick = { resetConfirm = false }) { Text("Cancel") } })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BattleMissionSheetV31(
    battle: BattleTracker30,
    edit: ((BattleTracker30) -> BattleTracker30) -> Unit,
    onDismiss: () -> Unit,
    onReset: () -> Unit
) {
    var ruleDetail by remember { mutableStateOf<ChapterApprovedMissions31.Objective?>(null) }
    val fixed = battle.secondaryMode == "Fixed"
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(.9f).verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Missions & Victory Points", style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Close") }
            }
            Text("YOUR mission setup and scoring only", style = MaterialTheme.typography.labelSmall,
                color = BattleGold31)
            SelectionMenu31("Your Force Disposition", battle.ownDisposition,
                ChapterApprovedMissions31.dispositions) { choice ->
                edit { it.setDispositions(choice, it.opponentDisposition) }
            }
            SelectionMenu31("Opponent's Force Disposition", battle.opponentDisposition,
                ChapterApprovedMissions31.dispositions) { choice ->
                edit { it.setDispositions(it.ownDisposition, choice) }
            }
            if (battle.primaryMission.isNotBlank()) {
                Card(onClick = { ruleDetail = ChapterApprovedMissions31.primaryObjective(battle.primaryMission) },
                    border = BorderStroke(1.dp, BattleGold31.copy(alpha = .65f))) {
                    Column(Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("YOUR PRIMARY MISSION", color = BattleGold31,
                            style = MaterialTheme.typography.labelSmall)
                        Text(battle.primaryMission, style = MaterialTheme.typography.titleMedium)
                        Text("Tap to read objectives and timing  ›", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                Text("Select both dispositions to determine your Primary automatically.",
                    style = MaterialTheme.typography.bodySmall)
            }
            HorizontalDivider()
            Text("Secondary Missions", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = !fixed, onClick = { edit { it.setSecondaryMode("Tactical") } },
                    label = { Text("Tactical") })
                FilterChip(selected = fixed, onClick = { edit { it.setSecondaryMode("Fixed") } },
                    label = { Text("Fixed") })
            }
            if (fixed) {
                Text("Select two eligible Fixed missions; they remain throughout the battle.",
                    style = MaterialTheme.typography.bodySmall)
                ChapterApprovedMissions31.fixedNames.sorted().forEach { name ->
                    val chosen = name in battle.activeSecondaries
                    OutlinedCard(onClick = { edit { it.toggleFixedSecondary(name) } },
                        enabled = chosen || battle.activeSecondaries.size < 2) {
                        Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = chosen, onCheckedChange = null)
                            Text(name, modifier = Modifier.weight(1f))
                            IconButton(onClick = { ruleDetail = ChapterApprovedMissions31.secondaryObjective(name, battle.secondaryMode) }) {
                                Text("ⓘ", color = BattleGold31)
                            }
                        }
                    }
                }
            } else {
                Text("Draw 2 NEW cards at the start of each of your Command phases. Cards from previous rounds remain active until archived.",
                    style = MaterialTheme.typography.bodySmall)
                Button(onClick = { edit { it.drawTactical() } },
                    enabled = battle.tacticalLastDrawRound != battle.round &&
                        (battle.secondaryDeck.isNotEmpty() ||
                            BattleTracker30.secondaryMissionNames.any {
                                it !in battle.activeSecondaries && it !in battle.discardedSecondaries
                            })) {
                    Text(if (battle.tacticalLastDrawRound == battle.round) "Already drawn this round" else "Draw 2 new cards")
                }
            }
            if (battle.activeSecondaries.isEmpty()) {
                Text("No active Secondary cards", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            battle.activeSecondaries.forEach { mission ->
                Card(onClick = { ruleDetail = ChapterApprovedMissions31.secondaryObjective(mission, battle.secondaryMode) }) {
                    Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(mission, style = MaterialTheme.typography.titleSmall)
                            Text("View objective  ›", style = MaterialTheme.typography.bodySmall,
                                color = BattleGold31)
                        }
                        if (!fixed) {
                            TextButton(onClick = { edit { it.archiveTacticalSecondary(mission) } }) {
                                Text("Archive")
                            }
                        }
                    }
                }
            }
            HorizontalDivider()
            Text("Score this battle round (${battle.round}/5)", style = MaterialTheme.typography.titleMedium)
            ScoreControl31("Primary", battle.primary[battle.roundIndex]) { delta ->
                edit { session -> session.score(primaryScore = true, delta = delta) }
            }
            ScoreControl31("Secondary", battle.secondary[battle.roundIndex]) { delta ->
                edit { session -> session.score(primaryScore = false, delta = delta) }
            }
            Text("Maximum 15 VP per round in each category; 45 total per category.",
                style = MaterialTheme.typography.labelSmall)
            Text("End-of-battle scores", style = MaterialTheme.typography.titleSmall)
            ScoreControl31("Final Primary", battle.endBattlePrimary) { delta ->
                edit { session -> session.score(primaryScore = true, delta = delta, atBattleEnd = true) }
            }
            ScoreControl31("Final Secondary", battle.endBattleSecondary) { delta ->
                edit { session -> session.score(primaryScore = false, delta = delta, atBattleEnd = true) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = battle.battleReady,
                    onCheckedChange = { checked -> edit { it.copy(battleReady = checked) } })
                Text("Battle Ready army · +10 VP")
            }
            Text("TOTAL ${battle.totalVp} VP", style = MaterialTheme.typography.titleLarge,
                color = BattleGold31)
            HorizontalDivider()
            Text("CP / corrections", style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { edit { it.adjustCp(-1) } }, enabled = battle.cp > 0) {
                    Text("−1")
                }
                Text("${battle.cp} CP", modifier = Modifier.weight(1f))
                Button(onClick = { edit { it.adjustCp(1) } }) { Text("+1") }
            }
            OutlinedButton(onClick = { edit { it.gainCoreCp() } },
                enabled = battle.coreCpGained[battle.roundIndex] < 2) {
                Text("Record a Core CP gain (${battle.coreCpGained[battle.roundIndex]}/2)")
            }
            OutlinedButton(onClick = { edit { it.gainBonusCp() } },
                enabled = battle.bonusCpGained[battle.roundIndex] < 1) {
                Text("Record eligible bonus CP (${battle.bonusCpGained[battle.roundIndex]}/1)")
            }
            Text("The + button makes a manual correction. Special CP gain caps are checked by the separate Core/bonus actions.",
                style = MaterialTheme.typography.labelSmall)
            OutlinedTextField(battle.notes, onValueChange = { text ->
                edit { it.copy(notes = text) }
            }, modifier = Modifier.fillMaxWidth(), label = { Text("Objective and battlefield notes") },
                minLines = 2, maxLines = 4)
            TextButton(onClick = onReset) { Text("Reset this battle") }
            Spacer(Modifier.height(18.dp))
        }
    }
    ruleDetail?.let { rule ->
        MissionObjectiveDialog31(rule, onDismiss = { ruleDetail = null })
    }
}

@Composable
private fun SelectionMenu31(
    label: String,
    selected: String,
    choices: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: ${selected.ifBlank { "Choose" }}  ▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { item ->
                DropdownMenuItem(text = { Text(item) }, onClick = {
                    expanded = false
                    onSelect(item)
                })
            }
        }
    }
}

@Composable
private fun ScoreControl31(label: String, value: Int, edit: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(label, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = { edit(-1) }, enabled = value > 0) { Text("−") }
        Text("$value", fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = { edit(1) }) { Text("+") }
    }
}

@Composable
private fun MissionObjectiveDialog31(
    detail: ChapterApprovedMissions31.Objective,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(detail.name) },
        text = {
            Column(
                Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (detail.setup.isNotBlank()) {
                    Text("SETUP / SPECIAL ACTION", color = BattleGold31,
                        style = MaterialTheme.typography.labelSmall)
                    Text(detail.setup, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider()
                }
                Text("HOW YOU SCORE", color = BattleGold31,
                    style = MaterialTheme.typography.labelSmall)
                if (detail.scoring.isEmpty()) {
                    Text(detail.focus)
                    Text(detail.timing)
                } else {
                    detail.scoring.forEach { rule ->
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(rule.whenToScore,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(rule.vp, style = MaterialTheme.typography.titleSmall,
                                color = BattleGold31)
                            Text(rule.condition, style = MaterialTheme.typography.bodyMedium)
                        }
                        HorizontalDivider(color = BattleGold31.copy(alpha = .19f))
                    }
                }
                if (detail.notes.isNotBlank()) {
                    Text("REMEMBER", color = BattleGold31,
                        style = MaterialTheme.typography.labelSmall)
                    Text(detail.notes)
                }
                Text("Offline scoring summary. Apply mission-wide VP limits and current FAQs.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = {
            TextButton(onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(detail.sourceUrl)))
            }) { Text("Source ↗") }
        }
    )
}
