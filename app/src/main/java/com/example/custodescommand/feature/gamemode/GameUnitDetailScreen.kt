package com.example.custodescommand.feature.gamemode

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.GameUnit
import com.example.custodescommand.core.domain.model.RosterAttachment
import com.example.custodescommand.feature.wargear.ConfiguredWeaponsPanel

/** Contextual datasheet: shows ONLY the weapons equipped on this saved squad. */
@Composable
fun GameUnitDetailScreen(
    unit: GameUnit?,
    attachments: List<RosterAttachment> = emptyList(),
    namesByInstance: Map<String, String> = emptyMap(),
    onOpenFullReference: (String) -> Unit,
    onOpenSourcePage: (Int) -> Unit
) {
    if (unit == null) {
        Text("This squad is no longer in the active roster.", Modifier.padding(20.dp))
        return
    }
    val details = unit.detailedUnit
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("YOUR SQUAD · GAME MODE", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary)
        Text(unit.name, style = MaterialTheme.typography.headlineSmall)
        if (unit.isWarlord) {
            Text("♛ WARLORD · Model ${unit.warlordModelIndex}",
                style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
        Text("${unit.rosterUnit.modelCount} models · " +
            (unit.basePoints?.let { "Base $it pts" } ?: "Base points unavailable"))
        details?.characteristics?.let { c ->
            Card {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("CHARACTERISTICS", style = MaterialTheme.typography.labelMedium)
                    Text("M ${c.movementInches}\" · T ${c.toughness} · Sv ${c.armourSave} · W ${c.wounds}")
                    Text("Ld ${c.leadership} · OC ${c.objectiveControl}" +
                        (c.invulnerableSave?.let { " · Inv $it" } ?: ""))
                }
            }
        }

        val instanceId = unit.rosterUnit.instanceId
        val companionEntries = attachments.filter { it.bodyguardInstanceId == instanceId }
        val ownAttachment = attachments.firstOrNull { it.sourceInstanceId == instanceId }
        if (companionEntries.isNotEmpty() || ownAttachment != null) {
            HorizontalDivider()
            Text("ATTACHED UNIT", style = MaterialTheme.typography.titleMedium)
            companionEntries.forEach { a ->
                Text("${a.role.name.lowercase().replaceFirstChar { it.uppercase() }}: " +
                        (namesByInstance[a.sourceInstanceId] ?: "Unknown squad"))
            }
            ownAttachment?.let { a ->
                Text("Attached as ${a.role.name.lowercase()} to " +
                        (namesByInstance[a.bodyguardInstanceId] ?: "Unknown Bodyguard"))
            }
        }
        // This panel is the same loadout resolver used by the Equipment editor.
        ConfiguredWeaponsPanel(unit.configuredWeapons)
        HorizontalDivider()
        Text("SELECTED EQUIPMENT", style = MaterialTheme.typography.titleMedium)
        if (unit.selectedWargear.isEmpty()) Text("Default loadout; no optional equipment selected.")
        else unit.selectedWargear.forEach { gear ->
            Text("Model ${gear.modelIndex} · ${gear.name}" +
                (if (gear.points > 0) " · +${gear.points} pts" else ""))
        }
        if (unit.enhancements.isNotEmpty()) {
            HorizontalDivider()
            Text("ASSIGNED ENHANCEMENTS", style = MaterialTheme.typography.titleMedium)
            unit.enhancements.forEach { enhancement ->
                Text("${enhancement.name} · +${enhancement.points} pts")
            }
        }
        details?.abilities?.takeIf { it.isNotEmpty() }?.let { abilities ->
            HorizontalDivider()
            Text("UNIT ABILITIES", style = MaterialTheme.typography.titleMedium)
            abilities.forEach { ability ->
                Text(ability.name, style = MaterialTheme.typography.titleSmall)
                Text(ability.text, style = MaterialTheme.typography.bodyMedium)
            }
        }
        details?.keywords?.takeIf { it.isNotEmpty() }?.let { keywords ->
            HorizontalDivider()
            Text("KEYWORDS", style = MaterialTheme.typography.labelLarge)
            Text(keywords.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
        }
        if (unit.configuredWeapons?.complete != true) {
            Text("Some loadouts or profiles are unverified. Use the original datasheet to confirm them.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error)
        }
        OutlinedButton(onClick = { onOpenFullReference(unit.rosterUnit.unitId) },
            modifier = Modifier.fillMaxWidth()) {
            Text("Full codex datasheet (all options)")
        }
        unit.sourcePage?.let { page ->
            TextButton(onClick = { onOpenSourcePage(page) }, modifier = Modifier.fillMaxWidth()) {
                Text("Source page $page")
            }
        }
    }
}
