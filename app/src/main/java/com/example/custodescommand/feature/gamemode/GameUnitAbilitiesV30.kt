package com.example.custodescommand.feature.gamemode

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.RuleSnippet

/** Use inside the expanded unit section of GameModeUnitsV25. */
@Composable
fun GameUnitAbilitiesV30(
    abilities: List<RuleSnippet>,
    sourcePage: Int?,
    onOpenSourcePage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val distinct = remember(abilities) { abilities.distinctBy { it.name.trim().lowercase() } }
    if (distinct.isEmpty()) return
    var selected by remember { mutableStateOf<RuleSnippet?>(null) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("UNIT ABILITIES", style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary)
        distinct.forEach { ability ->
            OutlinedCard(onClick = { selected = ability },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .25f))) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(ability.name, modifier = Modifier.weight(1f))
                    Text("›", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
    selected?.let { ability ->
        AlertDialog(onDismissRequest = { selected = null },
            title = { Text(ability.name) },
            text = { Text(ability.text.ifBlank { "Consult the source datasheet for the full rule." }) },
            confirmButton = {
                TextButton(onClick = { selected = null }) { Text("Close") }
            },
            dismissButton = {
                if (sourcePage != null) TextButton(onClick = {
                    selected = null
                    onOpenSourcePage(sourcePage)
                }) { Text("Source p$sourcePage") }
            })
    }
}
