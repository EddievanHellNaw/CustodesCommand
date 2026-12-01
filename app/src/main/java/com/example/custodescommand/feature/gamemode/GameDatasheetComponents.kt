package com.example.custodescommand.feature.gamemode

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.custodescommand.core.domain.model.ConfiguredWeaponsResult
import com.example.custodescommand.core.domain.model.GameUnit
import com.example.custodescommand.feature.reference.WeaponAbilityChips

/**
 * Presentation only. Reads the resolved roster data; does not edit a loadout,
 * infer missing weapons, or substitute a profile from the full codex.
 */
@Composable
internal fun GameDatasheetCharacteristics(
    unit: GameUnit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        GameDatasheetHeading("UNIT PROFILE")
        val stat = unit.detailedUnit?.characteristics
        if (stat == null) {
            Text(
                "Characteristics unavailable — verify the datasheet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            GameProfileStat("M", "${stat.movementInches}\"", Modifier.weight(1f))
            GameProfileStat("T", "${stat.toughness}", Modifier.weight(1f))
            GameProfileStat("SV", "${stat.armourSave}", Modifier.weight(1f))
            GameProfileStat("W", "${stat.wounds}", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
            GameProfileStat("LD", "${stat.leadership}", Modifier.weight(1f))
            GameProfileStat("OC", "${stat.objectiveControl}", Modifier.weight(1f))
            GameProfileStat("INV", stat.invulnerableSave?.toString() ?: "—", Modifier.weight(1f))
        }
    }
}

@Composable
private fun GameProfileStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.70f),
        shape = RoundedCornerShape(7.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .22f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                label,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center
            )
            Text(
                value,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun GameDatasheetHeading(title: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary.copy(alpha = .14f),
        shape = RoundedCornerShape(5.dp)
    ) {
        Text(
            title,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Mobile-friendly datasheet: a consistent six-column profile underneath each
 * weapon name. All columns fit in a phone-width card without sideways scrolling.
 * Only the weapons already resolved for the saved unit are displayed.
 */
@Composable
internal fun GameDatasheetWeapons(
    result: ConfiguredWeaponsResult?,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(7.dp)) {
        GameDatasheetHeading("EQUIPPED WEAPONS")
        if (result == null || !result.supported) {
            Text(
                "A verified equipped profile is not available for this unit.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }

        // Keep the original resolver's weapon/profile grouping; only change the rendering.
        val grouped = result.weapons.groupBy { it.name to it.profile?.name }
        listOf("RANGED", "MELEE", "UNVERIFIED").forEach { category ->
            val entries = grouped.entries.filter { (_, equipped) ->
                val type = equipped.first().profile?.type?.name
                when (category) {
                    "RANGED" -> type == "RANGED"
                    "MELEE" -> type != null && type != "RANGED"
                    else -> type == null
                }
            }
            if (entries.isNotEmpty()) {
                Text(
                    when (category) {
                        "RANGED" -> "RANGED WEAPONS"
                        "MELEE" -> "MELEE WEAPONS"
                        else -> "PROFILES TO VERIFY"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .36f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .20f))
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        entries.forEachIndexed { index, (key, equipped) ->
                            if (index > 0) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .23f))
                            }
                            val profile = equipped.first().profile
                            Column(
                                Modifier.fillMaxWidth().padding(horizontal = 9.dp, vertical = 9.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${equipped.sumOf { it.quantity }}×",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            key.first,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val profileName = profile?.name.orEmpty()
                                        if (profileName.isNotBlank() &&
                                            !profileName.equals(key.first, ignoreCase = true)) {
                                            Text(
                                                profileName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                if (profile == null) {
                                    Text(
                                        "Weapon stats awaiting verification",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    // Repeat the column headings for each weapon, directly
                                    // beneath its name. This avoids scanning back up to a
                                    // category-level header when several weapons are shown.
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .38f),
                                        shape = RoundedCornerShape(5.dp)
                                    ) {
                                        Column(
                                            Modifier.fillMaxWidth().padding(horizontal = 3.dp, vertical = 6.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Row(Modifier.fillMaxWidth()) {
                                                GameWeaponCell("RANGE", Modifier.weight(1.55f), true)
                                                GameWeaponCell("A", Modifier.weight(.73f), true)
                                                GameWeaponCell(if (category == "RANGED") "BS" else "WS", Modifier.weight(.85f), true)
                                                GameWeaponCell("S", Modifier.weight(.73f), true)
                                                GameWeaponCell("AP", Modifier.weight(.85f), true)
                                                GameWeaponCell("D", Modifier.weight(.73f), true)
                                            }
                                            HorizontalDivider(
                                                color = MaterialTheme.colorScheme.outline.copy(alpha = .18f)
                                            )
                                            Row(Modifier.fillMaxWidth()) {
                                                GameWeaponCell(profile.range.toString(), Modifier.weight(1.55f))
                                                GameWeaponCell(profile.attacks.toString(), Modifier.weight(.73f))
                                                GameWeaponCell(profile.skill.toString(), Modifier.weight(.85f))
                                                GameWeaponCell(profile.strength.toString(), Modifier.weight(.73f))
                                                GameWeaponCell(profile.armourPenetration.toString(), Modifier.weight(.85f))
                                                GameWeaponCell(profile.damage.toString(), Modifier.weight(.73f))
                                            }
                                        }
                                    }
                                    if (profile.abilities.isNotEmpty()) {
                                        WeaponAbilityChips(abilities = profile.abilities)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        result.warnings.distinct().forEach { warning ->
            Text(
                warning,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun GameWeaponCell(
    value: String,
    modifier: Modifier = Modifier,
    isHeading: Boolean = false
) {
    Text(
        value,
        modifier = modifier.padding(horizontal = 1.dp),
        textAlign = TextAlign.Center,
        style = if (isHeading) MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                else MaterialTheme.typography.bodySmall,
        fontWeight = if (isHeading) FontWeight.Bold else FontWeight.Medium,
        color = if (isHeading) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        lineHeight = 15.sp
    )
}
