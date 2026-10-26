package com.example.custodescommand.feature.rosters

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Shows only characters the repository can actually select. Entire rows are tappable. */
@Composable
fun WarlordControls(
    state: WarlordUiState,
    onAssign: (String, Int) -> Unit,
    onDismissError: () -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("WARLORD", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary)
            if (state.loading) CircularProgressIndicator()
            else Text(state.selectedName?.let { "♛ $it · Model ${state.selected?.modelIndex}" }
                ?: "No Warlord chosen", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = { showPicker = true }, enabled = !state.loading && !state.saving) {
                Text(if (state.selected == null) "Choose Warlord" else "Change Warlord")
            }
            state.error?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = onDismissError) { Text("Dismiss") }
            }
        }
    }
    if (showPicker) {
        val candidates = state.candidates.filter { it.eligible }
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text("Choose Warlord") },
            text = {
                if (candidates.isEmpty()) {
                    Text("No eligible Character in this roster. Add a Character, or select Null Maiden Vigil for Knight-Centura.")
                } else {
                    LazyColumn(Modifier.heightIn(max = 410.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(candidates, key = { it.instanceId }) { character ->
                            // A Character unit may have multiple Character models; preserve slot identity.
                            (1..character.modelCount).forEach { index ->
                                val chosen = state.selected?.rosterUnitInstanceId == character.instanceId &&
                                    state.selected?.modelIndex == index
                                Row(Modifier.fillMaxWidth().clickable(enabled = !state.saving) {
                                    onAssign(character.instanceId, index)
                                    showPicker = false
                                }.padding(vertical = 8.dp)) {
                                    RadioButton(selected = chosen, onClick = null, modifier = Modifier.padding(end = 8.dp))
                                    Column {
                                        Text(character.unitName, style = MaterialTheme.typography.bodyLarge)
                                        if (character.modelCount > 1) Text("Model $index")
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPicker = false }) { Text("Close") }
            }
        )
    }
}
