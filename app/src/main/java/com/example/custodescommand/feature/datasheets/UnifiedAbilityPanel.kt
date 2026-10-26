package com.example.custodescommand.feature.datasheets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.DetailedUnit
import com.example.custodescommand.core.domain.model.RuleSnippet

/**
 * Canonical source preference:
 * 1) structured unit_abilities rows
 * 2) codex ABILITY_SUMMARY only if no structured rows exist
 * 3) ABILITY_INDEX as an index when neither exists
 * Never renders two separate copies of an ability.
 */
internal fun consolidatedAbilities(unit: DetailedUnit): List<RuleSnippet> {
    val unique = linkedMapOf<String, RuleSnippet>()
    fun key(value: String) = value.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
    unit.abilities.filter { it.name.isNotBlank() }.forEach { ability ->
        unique[key(ability.name)] = ability
    }
    // Old codex summaries often contain several ability descriptions in one blob.
    // Only use that blob as a fallback, rather than displaying it after the
    // structured abilities and accidentally duplicating text.
    if (unique.isEmpty()) {
        val summary = unit.codexSections.firstOrNull { it.kind == "ABILITY_SUMMARY" }?.text
        if (!summary.isNullOrBlank()) unique["summary"] = RuleSnippet("Abilities · summary", summary)
    }
    if (unique.isEmpty()) {
        val index = unit.codexSections.firstOrNull { it.kind == "ABILITY_INDEX" }?.text
        if (!index.isNullOrBlank()) unique["index"] = RuleSnippet("Abilities listed", index)
    }
    return unique.values.toList()
}

@Composable
fun UnifiedAbilityPanel(unit: DetailedUnit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("ABILITIES", color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.titleMedium)
        HorizontalDivider()
        val abilities = consolidatedAbilities(unit)
        if (abilities.isEmpty()) {
            Text("Ability transcription incomplete. Consult the source datasheet.",
                style = MaterialTheme.typography.bodySmall)
        }
        abilities.forEach { ability ->
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(ability.name, style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary)
                Text(ability.text, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (unit.abilities.isEmpty() && abilities.isNotEmpty()) {
            Text("Reference summary — check the original datasheet for exact timing and restrictions.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (unit.keywords.isNotEmpty()) {
            HorizontalDivider()
            Text("KEYWORDS", color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium)
            Text(unit.keywords.distinct().joinToString("  •  "),
                style = MaterialTheme.typography.bodySmall)
        }
    }
}
