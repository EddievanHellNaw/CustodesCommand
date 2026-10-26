package com.example.custodescommand.feature.wargear

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.WargearOption
import com.example.custodescommand.core.domain.model.WargearSelection

/** Radio-style group: options are complete replacement loadouts, not independent checkboxes. */
@Composable
fun ShieldCaptainLoadoutPicker(
    options: List<WargearOption>,
    selections: List<WargearSelection>,
    isSaving: Boolean,
    onChoose: (String) -> Unit
) {
    val choices = options.filter { it.exclusivityGroup == "captain-primary" }
    val chosen = selections.firstOrNull { it.optionId in choices.map { c -> c.optionId } }?.optionId
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("SHIELD-CAPTAIN · COMPLETE LOADOUT", style = MaterialTheme.typography.titleMedium)
        Text("Select one configuration. The Paragon Blade keeps the shield; Axe and Guardian Spear remove it.",
            style = MaterialTheme.typography.bodySmall)
        if (chosen == null) Text("Choose a configuration to confirm shield points.",
            color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        choices.forEach { option ->
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().clickable(enabled = !isSaving) { onChoose(option.optionId) }
                    .padding(12.dp)) {
                    RadioButton(selected = chosen == option.optionId, onClick = null,
                        modifier = Modifier.padding(end = 8.dp))
                    Column {
                        Text(option.name, style = MaterialTheme.typography.bodyLarge)
                        Text(if (option.pointsPerSelection == 0) "Included" else "+${option.pointsPerSelection} pts",
                            style = MaterialTheme.typography.labelSmall)
                        Text(option.description, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}
