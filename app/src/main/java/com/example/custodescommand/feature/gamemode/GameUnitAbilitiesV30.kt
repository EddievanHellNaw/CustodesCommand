package com.example.custodescommand.feature.gamemode

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.RuleSnippet

/**
 * Abilities are now expanded inline instead of in a blocking dialog: this keeps
 * the datasheet readable while leaving the game in its current scroll position.
 */
@Composable
fun GameUnitAbilitiesV30(
    abilities: List<RuleSnippet>,
    sourcePage: Int?,
    onOpenSourcePage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val distinct = remember(abilities) { abilities.distinctBy { it.name.trim().lowercase() } }
    if (distinct.isEmpty()) return
    var expandedAbility by rememberSaveable { mutableStateOf<String?>(null) }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        GameDatasheetHeading("UNIT ABILITIES")
        distinct.forEach { ability ->
            val isExpanded = expandedAbility == ability.name
            OutlinedCard(
                onClick = { expandedAbility = if (isExpanded) null else ability.name },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.primary.copy(alpha = if (isExpanded) .55f else .20f)
                )
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            ability.name,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(if (isExpanded) "▴" else "▾", color = MaterialTheme.colorScheme.primary)
                    }
                    AnimatedVisibility(isExpanded) {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))
                            Text(
                                ability.text.ifBlank { "Consult the source datasheet for the full rule." },
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (sourcePage != null) {
                                TextButton(onClick = { onOpenSourcePage(sourcePage) }) {
                                    Text("Source p$sourcePage")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
