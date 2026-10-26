
package com.example.custodescommand.feature.datasheets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.example.custodescommand.core.data.SampleCustodesCatalog
import com.example.custodescommand.ui.design.CustodesPalette
import com.example.custodescommand.ui.design.CustodesSectionTitle
import com.example.custodescommand.ui.design.CustodesReferenceRow


@Composable
fun DatasheetListScreen(
    state: DatasheetsUiState,
    onOpenUnit: (String) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }

    val searchText = query.trim()
    val filteredUnits = state.units.filter { unit ->
        searchText.isEmpty() ||
                unit.name.contains(searchText, ignoreCase = true) ||
                unit.category.contains(searchText, ignoreCase = true)
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        CustodesSectionTitle(
            title = "Custodes Datasheets",
            subtitle = "The Emperor's chosen warriors",
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search units") },
            placeholder = { Text("Name or unit category") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        when {
            state.isLoading -> {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.errorMessage != null -> {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            state.units.isEmpty() -> {
                Text("No datasheets have been imported.")
            }
            filteredUnits.isEmpty() -> {
                Text("No units match your search.")
            }
            else -> {
                Text(
                    text = "${filteredUnits.size} unit${if (filteredUnits.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CustodesPalette.SubtleText,
                )
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                ) {
                    items(
                        items = filteredUnits,
                        key = { it.id },
                        contentType = { "datasheet" },
                    ) { unit ->
                        CustodesReferenceRow(
                            title = unit.name,
                            subtitle = unit.category,
                            unitId = unit.id,
                            onClick = { onOpenUnit(unit.id) },
                        )
                    }
                }
            }
        }
    }
}



@Composable
fun DatasheetDetailScreen(
    unitId: String
) {
    val unit = SampleCustodesCatalog.units.firstOrNull {
        it.id == unitId
    }

    if (unit == null) {
        Text("Datasheet not found.")
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = unit.name,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = unit.category,
            style = MaterialTheme.typography.titleSmall
        )

        Text(
            text = "Unit sizes: " +
                    unit.allowedModelCounts.sorted().joinToString(", ")
        )

        HorizontalDivider()

        Text(
            text = "Characteristics",
            style = MaterialTheme.typography.titleLarge
        )

        val stats = unit.characteristics

        if (stats == null) {
            Text("Profile awaiting transcription.")
        } else {
            Text(
                "M ${stats.movementInches}\"   " +
                        "T ${stats.toughness}   " +
                        "Sv ${stats.armourSave}"
            )
            Text(
                "W ${stats.wounds}   " +
                        "Ld ${stats.leadership}   " +
                        "OC ${stats.objectiveControl}"
            )
            Text(
                "Invulnerable save: " +
                        (stats.invulnerableSave ?: "None listed")
            )
        }

        HorizontalDivider()

        Text(
            text = "Weapons",
            style = MaterialTheme.typography.titleLarge
        )

        if (unit.weapons.isEmpty()) {
            Text("Weapon profiles awaiting transcription.")
        }

        unit.weapons.forEach { weapon ->
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        weapon.name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        "${weapon.type} | Range ${weapon.range}"
                    )

                    Text(
                        "A ${weapon.attacks}  " +
                                "Skill ${weapon.skill}  " +
                                "S ${weapon.strength}"
                    )

                    Text(
                        "AP ${weapon.armourPenetration}  " +
                                "D ${weapon.damage}"
                    )

                    if (weapon.abilities.isNotEmpty()) {
                        Text(
                            weapon.abilities.joinToString(", ")
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        Text(
            text = "Source",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            unit.source?.let {
                "${it.document}, page ${it.page ?: "N/A"}"
            } ?: "Source not recorded"
        )
    }
}
