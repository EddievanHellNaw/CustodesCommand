package com.example.custodescommand.feature.gamemode

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.*
import com.example.custodescommand.feature.reference.WeaponAbilityChips

// Store small, session-only tracker values; roster data stays unchanged in Room.

private val KatahStatesSaver =
    mapSaver<SnapshotStateMap<String, String>>(
        save = { it.toMap() },
        restore = { saved ->
            mutableStateMapOf<String, String>().apply {
                saved.forEach { (key, value) ->
                    if (value is String) {
                        this[key] = value
                    }
                }
            }
        }
    )


/** Create at GameModeScreen scope, OUTSIDE the Units tab's when branch. */
@Composable
fun rememberGameKatahStates(rosterId: String): SnapshotStateMap<String, String> =
    rememberSaveable(rosterId, saver = KatahStatesSaver) { mutableStateMapOf() }

/** Drop-in replacement for the old UnitsTab. No navigation buttons or editing. */
@Composable
fun GameModeUnitsV25(
    game: GameModeSnapshot,
    attachments: List<RosterAttachment>,
    statuses: SnapshotStateMap<String, String>,
    modifier: Modifier = Modifier,
    onOpenSourcePage: (Int) -> Unit
) {
    val groups = remember(game.units, attachments) {
        GameCombatGroupBuilder.group(game.units, attachments)
    }
    val favouredBonuses = remember(game.detachments) {
        FavouredKatahRules.forDetachments(game.detachments)
    }
    // Keep saved tracker keys in case the user navigates away and returns.
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "katah_header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("FIELD UNITS", style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary)
                        Text("Tap a unit to expand its equipped datasheet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = {
                        groups.filter { supportsKatah(it) }.forEach { group ->
                            statuses[group.key] = KatahSessionCodec.encode(
                                KatahSessionCodec.decode(statuses[group.key]).newCommandPhase()
                            )
                        }
                    }) { Text("Ready all") }
                }
                Text("Use Ready all at the start of YOUR Command phase. Ka’tahs are tracked per unit, not army-wide.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (groups.isEmpty()) {
            item(key = "empty") { Text("No units in this army yet.") }
        }
        items(groups, key = { it.key }) { group ->
            GameCombatGroupCard(group, statuses, favouredBonuses, onOpenSourcePage)
        }
    }
}

@Composable
private fun GameCombatGroupCard(
    group: GameCombatGroup,
    statuses: SnapshotStateMap<String, String>,
    favouredBonuses: List<FavouredKatahBonus>,
    onOpenSourcePage: (Int) -> Unit
) {
    val gold = MaterialTheme.colorScheme.primary
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, gold.copy(alpha = if (group.isAttached) 0.55f else 0.25f)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF23232A))
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (group.isAttached) {
                Text("ATTACHED UNIT", color = gold, style = MaterialTheme.typography.labelSmall)
                group.leader?.let {
                    CompactGameUnit(it, label = "LEADER", onOpenSourcePage = onOpenSourcePage)
                }
                group.support?.let {
                    CompactGameUnit(it, label = "SUPPORT", onOpenSourcePage = onOpenSourcePage)
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                    color = Color(0xFF17171D),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, gold.copy(alpha = 0.18f))
                ) {
                    Box(Modifier.padding(10.dp)) {
                        CompactGameUnit(group.bodyguard, label = "BODYGUARD", onOpenSourcePage = onOpenSourcePage)
                    }
                }
            } else {
                CompactGameUnit(group.bodyguard, label = null, onOpenSourcePage = onOpenSourcePage)
            }
            if (supportsKatah(group)) {
                HorizontalDivider(color = gold.copy(alpha = 0.25f))

                KatahTrackerRowV28(
                    groupKey = group.key,
                    statuses = statuses,
                    favouredBonuses = favouredBonuses
                )

            }
        }
    }
}

@Composable
private fun CompactGameUnit(
    unit: GameUnit,
    label: String?,
    onOpenSourcePage: (Int) -> Unit
) {
    var expanded by rememberSaveable(unit.rosterUnit.instanceId) { mutableStateOf(false) }
    val gold = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
                .padding(vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                label?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = gold) }
                Text(unit.name + if (unit.isWarlord) "  ♛ WARLORD" else "",
                    style = MaterialTheme.typography.titleMedium, color = gold)
                Text("${unit.rosterUnit.modelCount} model(s) · " +
                    (unit.basePoints?.let { "$it pts" } ?: "Points unknown"),
                    style = MaterialTheme.typography.bodySmall)
            }
            Text(if (expanded) "▴" else "▾", color = gold,
                style = MaterialTheme.typography.titleLarge)
        }
        // Enhancement effects are always one tap away; no full codex button.
        unit.enhancements.forEach { enhancement ->
            CompactEnhancementChip(
                enhancement = enhancement,
                onOpenSourcePage = onOpenSourcePage
            )
        }
        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalDivider(color = gold.copy(alpha = 0.22f))
                unit.detailedUnit?.characteristics?.let { stat ->
                    Text("CHARACTERISTICS", style = MaterialTheme.typography.labelMedium, color = gold)
                    Text("M ${stat.movementInches}\"  ·  T ${stat.toughness}  ·  Sv ${stat.armourSave}  ·  " +
                        "W ${stat.wounds}  ·  Ld ${stat.leadership}  ·  OC ${stat.objectiveControl}",
                        style = MaterialTheme.typography.bodyMedium)
                    Text("Invulnerable save: ${stat.invulnerableSave ?: "—"}",
                        style = MaterialTheme.typography.bodySmall)
                } ?: Text("Characteristics unavailable — verify the datasheet.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)

                if (unit.selectedWargear.isNotEmpty()) {
                    Text("SELECTED EQUIPMENT", style = MaterialTheme.typography.labelMedium, color = gold)
                    unit.selectedWargear.forEach { option ->
                        Text("Model ${option.modelIndex}: ${option.name}",
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                CompactSelectedWeapons(unit.configuredWeapons)
                unit.detailedUnit?.abilities?.let { abilities ->
                    GameUnitAbilitiesV30(
                        abilities = abilities,
                        sourcePage = unit.sourcePage,
                        onOpenSourcePage = onOpenSourcePage
                    )
                }
                unit.detailedUnit?.keywords?.takeIf { it.isNotEmpty() }?.let {
                    Text("Keywords: ${it.joinToString(" · ")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (unit.profileStatus != null && unit.profileStatus !in setOf("VERIFIED", "FULLY_VERIFIED")) {
                    Text("Some reference data is incomplete; consult the codex for exact wording.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

/** Show only the saved model loadout, never all alternative codex weapons. */
@Composable
private fun CompactSelectedWeapons(result: ConfiguredWeaponsResult?) {
    val gold = MaterialTheme.colorScheme.primary
    Text("EQUIPPED WEAPONS", style = MaterialTheme.typography.labelMedium, color = gold)
    if (result == null || !result.supported) {
        Text("A verified equipped profile is not available for this unit.",
            style = MaterialTheme.typography.bodySmall)
        return
    }
    val grouped = result.weapons.groupBy { it.name to it.profile?.name }
    grouped.forEach { (key, equipped) ->
        val profile = equipped.first().profile
        Text("${equipped.sumOf { it.quantity }} × ${key.first}",
            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        if (profile == null) {
            Text("Weapon stats awaiting verification", style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Range ${profile.range}")
                Text("A ${profile.attacks}")
                Text("${if (profile.type.name == "RANGED") "BS" else "WS"} ${profile.skill}")
                Text("S ${profile.strength}")
                Text("AP ${profile.armourPenetration}")
                Text("D ${profile.damage}")
            }
            if (profile.abilities.isNotEmpty()) {
                WeaponAbilityChips(abilities = profile.abilities)
            }
        }
    }
    result.warnings.distinct().forEach {
        Text(it, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


private val confirmedKatahUnits = setOf(
    // Custodes infantry and characters
    "allarus",
    "guard",
    "wardens",
    "sentinel",
    "blade-champion",
    "trajann",
    "valerian",
    "shield-captain",
    "shield-captain-allarus",
    "shield-captain-jetbike",

    // Mounted and flying units
    "vertus",
    "venatari",
    "gyrfalcon",

    // Custodes Dreadnoughts
    "achillus",
    "galatus",
    "telemon"
)


/** Do not automatically grant Martial Ka'tah to every unit in the faction. */
private fun supportsKatah(group: GameCombatGroup): Boolean = group.members.any { member ->
    member.detailedUnit?.abilities?.any { ability ->
        ability.name.lowercase().replace('’', '\'').contains("martial ka'tah")
    } == true || member.rosterUnit.unitId in confirmedKatahUnits
}

@Composable
private fun KatahTrackerRow(
    key: String,
    statuses: SnapshotStateMap<String, String>
) {
    val current = KatahSessionCodec.decode(statuses[key])
    var choose by remember { mutableStateOf(false) }
    val gold = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("MARTIAL KA'TAH", color = gold, style = MaterialTheme.typography.labelMedium)
                Text(when {
                    current.readied -> "READY — tap to choose a ka'tah"
                    current.used.isNotEmpty() -> "Spent · ${current.used.joinToString { it.displayName }}"
                    else -> "Not ready — tap to mark ready"
                }, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedButton(onClick = {
                if (!current.readied) {
                    statuses[key] = KatahSessionCodec.encode(current.ready())
                } else choose = true
            }) { Text(if (current.readied) "Choose" else "Ready") }
        }
        if (!current.readied && current.used.isNotEmpty()) {
            Text("Tap Ready again only if a rule re-readies this unit or at the next Command phase.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
    if (choose) AlertDialog(
        onDismissRequest = { choose = false },
        title = { Text("Choose Martial Ka'tah") },
        text = {
            Column(Modifier.heightIn(max = 430.dp).verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                MartialKatah.entries.forEach { katah ->
                    TextButton(onClick = {
                        statuses[key] = KatahSessionCodec.encode(current.use(katah))
                        choose = false
                    }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth()) {
                            Text(katah.displayName, fontWeight = FontWeight.SemiBold)
                            Text(katah.whenToUse, style = MaterialTheme.typography.labelSmall)
                            Text(katah.reminder, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { choose = false }) { Text("Cancel") } }
    )
}
