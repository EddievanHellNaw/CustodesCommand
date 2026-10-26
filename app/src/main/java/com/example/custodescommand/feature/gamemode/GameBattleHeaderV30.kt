package com.example.custodescommand.feature.gamemode

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.BattleTracker30
import com.example.custodescommand.core.data.battle.GameSessionStore30

/** Insert below the existing Game Mode hero and above the tabs. */
@Composable
fun GameBattleHeaderV30(
    rosterId: String,
    modifier: Modifier = Modifier
) {
    val appContext = LocalContext.current.applicationContext
    val factory = remember(appContext) {
        viewModelFactory {
            initializer { GameSessionViewModel30(GameSessionStore30(appContext)) }
        }
    }
    val viewModel: GameSessionViewModel30 = viewModel(factory = factory)
    LaunchedEffect(rosterId) { viewModel.open(rosterId) }
    val ui by viewModel.state.collectAsState()
    var showMissions by remember { mutableStateOf(false) }
    var showReset by remember { mutableStateOf(false) }
    if (ui.loading || ui.rosterId != rosterId) {
        LinearProgressIndicator(modifier.fillMaxWidth())
        return
    }
    val battle = ui.battle
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .45f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("BATTLE TRACKER", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary)
                    Text("Round ${battle.round} / 5", style = MaterialTheme.typography.titleMedium)
                }
                TextButton(onClick = { viewModel.edit { it.changeRound(-1) } },
                    enabled = battle.round > 1) { Text("‹") }
                TextButton(onClick = { viewModel.edit { it.changeRound(1) } },
                    enabled = battle.round < 5) { Text("›") }
                TextButton(onClick = { showMissions = true }) { Text("Missions & VP") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("YOUR CP", style = MaterialTheme.typography.labelSmall)
                    Text("${battle.cp}", style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
                OutlinedButton(onClick = { viewModel.edit { it.adjustCp(-1) } },
                    enabled = battle.cp > 0) { Text("−1") }
                Button(onClick = { viewModel.edit { it.gainCoreCp() } },
                    enabled = battle.coreCpGained[battle.roundIndex] < 2) { Text("+ Core CP") }
                Column(horizontalAlignment = Alignment.End) {
                    Text("YOUR VP", style = MaterialTheme.typography.labelSmall)
                    Text("${battle.totalVp}", style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
            Text("Primary ${battle.primaryVp} / 45  ·  Secondary ${battle.secondaryVp} / 45" +
                 if (battle.battleReady) "  ·  Painted +10" else "",
                style = MaterialTheme.typography.bodySmall)
            if (ui.error != null) Text(ui.error.orEmpty(), color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall)
        }
    }
    if (showMissions) {
        GameMissionSheetV30(battle, onChange = viewModel::edit,
            onDismiss = { showMissions = false }, onReset = { showReset = true })
    }
    if (showReset) {
        AlertDialog(onDismissRequest = { showReset = false },
            title = { Text("Start a new battle?") },
            text = { Text("This clears the CP, VP and mission tracker for this roster. Your saved army is not changed.") },
            confirmButton = { TextButton(onClick = {
                viewModel.reset(); showReset = false; showMissions = false
            }) { Text("Reset battle") } },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text("Cancel") } })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GameMissionSheetV30(
    battle: BattleTracker30,
    onChange: ((BattleTracker30) -> BattleTracker30) -> Unit,
    onDismiss: () -> Unit,
    onReset: () -> Unit
) {
    val context = LocalContext.current
    var showSecondaryChooser by remember { mutableStateOf(false) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(.87f).verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Mission & scoring", style = MaterialTheme.typography.headlineSmall)
            Text("Only your score is tracked. Record VP after verifying the mission card's WHEN and conditions.",
                style = MaterialTheme.typography.bodySmall)
            HorizontalDivider()
            Text("Round ${battle.round} / 5", style = MaterialTheme.typography.titleMedium)
            ScoreEditorV30("Primary · this round", battle.primary[battle.roundIndex]) { delta ->
                onChange { it.score(primaryScore = true, delta = delta) }
            }
            ScoreEditorV30("Secondary · this round", battle.secondary[battle.roundIndex]) { delta ->
                onChange { it.score(primaryScore = false, delta = delta) }
            }
            Text("15 VP per battle round, per category; 45 VP per category per game.",
                style = MaterialTheme.typography.labelSmall)
            HorizontalDivider()
            Text("End-of-battle scoring", style = MaterialTheme.typography.titleSmall)
            Text("Record VP specifically awarded at battle end here; the 15-VP round cap does not apply.",
                style = MaterialTheme.typography.bodySmall)
            ScoreEditorV30("Final Primary", battle.endBattlePrimary) { delta ->
                onChange { it.score(primaryScore = true, delta = delta, atBattleEnd = true) }
            }
            ScoreEditorV30("Final Secondary", battle.endBattleSecondary) { delta ->
                onChange { it.score(primaryScore = false, delta = delta, atBattleEnd = true) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = battle.battleReady, onCheckedChange = { checked ->
                    onChange { it.copy(battleReady = checked) }
                })
                Text("Battle Ready painted army (+10 VP)")
            }
            Text("Total: ${battle.totalVp} VP  ·  Primary ${battle.primaryVp}  ·  Secondary ${battle.secondaryVp}",
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            HorizontalDivider()
            Text("Mission details", style = MaterialTheme.typography.titleMedium)
            OptionChooserV30("Your Force Disposition", battle.ownDisposition,
                BattleTracker30.forceDispositions) { value ->
                onChange { it.copy(ownDisposition = value) }
            }
            OptionChooserV30("Opponent's Disposition", battle.opponentDisposition,
                BattleTracker30.forceDispositions) { value ->
                onChange { it.copy(opponentDisposition = value) }
            }
            OutlinedTextField(
                value = battle.primaryMission,
                onValueChange = { text -> onChange { it.copy(primaryMission = text) } },
                label = { Text("Your Primary Mission card") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OptionChooserV30("Secondary type", battle.secondaryMode,
                listOf("Tactical", "Fixed")) { value ->
                onChange { it.copy(secondaryMode = value) }
            }
            Text("Current Secondary cards", style = MaterialTheme.typography.titleSmall)
            battle.activeSecondaries.forEach { name ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(name, modifier = Modifier.weight(1f))
                    TextButton(onClick = { onChange { it.toggleSecondary(name) } }) { Text("Remove") }
                }
            }
            OutlinedButton(onClick = { showSecondaryChooser = true }) { Text("+ Add Secondary card") }
            Text("Tactical: draw 2 new cards in your Command phase. Scoring and discarding are manual here.",
                style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(value = battle.notes,
                onValueChange = { value -> onChange { it.copy(notes = value) } },
                label = { Text("Objectives / operation markers / mission notes") },
                minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
            HorizontalDivider()
            Text("CP from special rules / discarded missions", style = MaterialTheme.typography.titleSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Non-Core CP gained this round: ${battle.bonusCpGained[battle.roundIndex]} / 1",
                    modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { onChange { it.gainBonusCp() } },
                    enabled = battle.bonusCpGained[battle.roundIndex] < 1) { Text("+1 CP") }
            }
            OutlinedButton(onClick = { onChange { it.adjustCp(1) } }) {
                Text("+1 CP (manual correction)")
            }
            Text("Manual correction bypasses gain limits; use it only to fix the tracked number or start midgame.",
                style = MaterialTheme.typography.labelSmall)
            TextButton(onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://gdmissions.app/11th")))
            }) { Text("Browse 11th-edition mission cards & matrix ↗") }
            TextButton(onClick = {
                context.startActivity(Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.warhammer-community.com/en-gb/downloads/warhammer-40000/")))
            }) { Text("Official Warhammer rules and Event Companion ↗") }
            TextButton(onClick = onReset, colors = ButtonDefaults.textButtonColors(
                contentColor = MaterialTheme.colorScheme.error)) { Text("Reset battle tracker") }
            Spacer(Modifier.height(24.dp))
        }
    }
    if (showSecondaryChooser) {
        var search by remember { mutableStateOf("") }
        AlertDialog(onDismissRequest = { showSecondaryChooser = false },
            title = { Text("Add Secondary card") },
            text = {
                Column {
                    OutlinedTextField(value = search, onValueChange = { search = it },
                        singleLine = true, label = { Text("Search mission") })
                    Column(Modifier.heightIn(max = 290.dp).verticalScroll(rememberScrollState())) {
                        BattleTracker30.secondaryMissionNames.filter {
                            it.contains(search, ignoreCase = true)
                        }.forEach { name ->
                            TextButton(onClick = {
                                onChange { it.toggleSecondary(name) }
                                showSecondaryChooser = false
                            }, enabled = name !in battle.activeSecondaries) { Text(name) }
                        }
                    }
                }
            }, confirmButton = {
                TextButton(onClick = { showSecondaryChooser = false }) { Text("Close") }
            })
    }
}

@Composable
private fun ScoreEditorV30(title: String, value: Int, change: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Text("$value VP", color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { change(-5) }, modifier = Modifier.weight(1f)) { Text("−5") }
            OutlinedButton(onClick = { change(-1) }, modifier = Modifier.weight(1f)) { Text("−1") }
            OutlinedButton(onClick = { change(1) }, modifier = Modifier.weight(1f)) { Text("+1") }
            OutlinedButton(onClick = { change(5) }, modifier = Modifier.weight(1f)) { Text("+5") }
        }
    }
}

@Composable
private fun OptionChooserV30(
    title: String,
    value: String,
    options: List<String>,
    select: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$title: ${value.ifBlank { "Select" }} ▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(text = { Text(option) }, onClick = {
                    select(option); expanded = false
                })
            }
        }
    }
}
