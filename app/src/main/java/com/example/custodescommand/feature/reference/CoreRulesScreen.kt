package com.example.custodescommand.feature.reference

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.rules.CoreRule
import com.example.custodescommand.core.rules.CoreRuleRepository

private val categories = listOf(
    "All", "Weapon Abilities", "Core Abilities", "Phases", "Combat",
    "Movement", "Terrain", "Objectives", "Basics", "Advanced", "Stratagems", "Datasheets"
)
private val quickAccess = listOf(
    "Assault", "Lethal Hits", "Devastating Wounds", "Feel No Pain", "Deep Strike",
    "Blast", "Benefit of Cover", "Battle-shock Rolls", "Fights First"
)

/** Offline rules browser — all rows open the same structured one-tap reminder. */
@Composable
fun CoreRulesScreen(state: CoreRulesUiState, officialUrl: String) {
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("All") }
    var selected by remember { mutableStateOf<CoreRule?>(null) }
    val context = LocalContext.current

    val matches = remember(state.rules, query, category) {
        val q = CoreRuleRepository.normalize(query)
        state.rules.filter { rule ->
            (category == "All" || rule.category == category) &&
                (q.isBlank() || listOf(
                    rule.title, rule.number, rule.summary, rule.context,
                    rule.whenToUse, rule.effect, rule.important, rule.example
                ).plus(rule.aliases).plus(rule.tags)
                    .any { CoreRuleRepository.normalize(it).contains(q) })
        }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "CORE RULES · 11TH EDITION",
            modifier = Modifier.padding(start = 16.dp, top = 12.dp),
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search timing, effects, keywords…") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { value ->
                FilterChip(
                    selected = category == value,
                    onClick = { category = value },
                    label = { Text(value) }
                )
            }
        }
        when {
            state.loading -> LinearProgressIndicator(Modifier.fillMaxWidth())
            state.error != null -> Text(
                state.error,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(16.dp)
            )
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (query.isBlank() && category == "All") {
                    item(key = "quick-lookup") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("QUICK LOOKUP", style = MaterialTheme.typography.labelMedium)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                quickAccess.forEach { name ->
                                    val match = state.rules.firstOrNull { it.title == name }
                                    if (match != null) AssistChip(
                                        onClick = { selected = match },
                                        label = { Text(name) }
                                    )
                                }
                            }
                            TextButton(onClick = {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(officialUrl))
                                )
                            }) { Text("Official free Core Rules") }
                        }
                    }
                }
                item(key = "count") {
                    Text(
                        "${matches.size} rules · tap for full reminder",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                if (matches.isEmpty()) item { Text("No matching rule.") }
                items(matches, key = { it.id }) { rule ->
                    OutlinedCard(onClick = { selected = rule }, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    rule.title,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("§${rule.number}", style = MaterialTheme.typography.labelSmall)
                            }
                            Text(rule.effect.ifBlank { rule.summary },
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2)
                            Text(rule.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
    selected?.let { rule ->
        RuleQuickPopup(rule, officialUrl = officialUrl, onDismiss = { selected = null })
    }
}
