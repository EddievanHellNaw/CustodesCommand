package com.example.custodescommand.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Gold = Color(0xFFE4BC67)
private val Muted = Color(0xFFAEB0B8)
private val ScreenSurface = Color(0xFF15171E)

/**
 * Use this ONLY for the roster-editor route instead of the standard CustodesTopBar.
 * This top bar owns its DELETE CONFIRMATION, never deletes on the first tap.
 * Connect onConfirmDelete to the existing RosterDeletionViewModel.deleteRoster(id).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustodesRosterTopBarV27(
    rosterName: String,
    rosterId: String,
    onBack: () -> Unit,
    onStartGame: () -> Unit,
    onConfirmDelete: () -> Unit,
    onManageAttachments: () -> Unit,
    onManageDetachments: () -> Unit,
    onManageEnhancements: () -> Unit
) {
    var confirmDelete by rememberSaveable(rosterId) { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(containerColor = ScreenSurface),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Text("‹", color = Gold, fontSize = 34.sp)
            }
        },
        title = {
            Column {
                Text(
                    text = rosterName,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Gold,
                    style = MaterialTheme.typography.titleLarge
                )
                Text("ADEPTUS CUSTODES", color = Muted,
                    style = MaterialTheme.typography.labelSmall)
            }
        },
        actions = {
            TopActionV27("⚔", "Game", onStartGame)
            VerticalDivider(
                modifier = Modifier.height(35.dp).padding(horizontal = 2.dp),
                color = Gold.copy(alpha = .45f)
            )
            TopActionV27("⌫", "Delete", { confirmDelete = true })
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Text("⋮", fontSize = 25.sp, color = Muted)
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(text = { Text("Manage Leaders & Supports") }, onClick = {
                        showMenu = false; onManageAttachments()
                    })
                    DropdownMenuItem(text = { Text("Manage Detachments") }, onClick = {
                        showMenu = false; onManageDetachments()
                    })
                    DropdownMenuItem(text = { Text("Manage Enhancements") }, onClick = {
                        showMenu = false; onManageEnhancements()
                    })
                }
            }
        }
    )
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete $rosterName?") },
            text = { Text("This permanently deletes the roster and its unit photos. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onConfirmDelete()
                }) { Text("Delete roster", color = Color(0xFFE78B8B)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun TopActionV27(symbol: String, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(48.dp).heightIn(min = 54.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(symbol, color = Gold, fontSize = 21.sp, lineHeight = 22.sp)
        Text(label, color = Muted, style = MaterialTheme.typography.labelSmall,
            maxLines = 1)
    }
}

private data class RosterTabStyle(val title: String, val symbol: String)
private val tabsV27 = listOf(
    RosterTabStyle("Overview", "▤"),
    RosterTabStyle("Units", "♟"),
    RosterTabStyle("Detachments", "✥"),
    RosterTabStyle("Enhancements", "✧"),
    RosterTabStyle("Rules", "▣")
)

/** A navigation strip directly below CustodesArmyHero. Does not own routes or state. */
@Composable
fun CustodesRosterTabsV27(
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .background(ScreenSurface, RoundedCornerShape(12.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        tabsV27.forEach { tab ->
            val active = selected == tab.title
            val shape = RoundedCornerShape(9.dp)
            Column(
                modifier = Modifier.width(77.dp)
                    .background(if (active) Gold.copy(alpha = .09f) else Color.Transparent, shape)
                    .clickable(role = Role.Tab) { onSelect(tab.title) }
                    .padding(vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(tab.symbol, fontSize = 19.sp,
                    color = if (active) Gold else Muted)
                Text(tab.title, fontSize = 10.sp, maxLines = 1,
                    color = if (active) Gold else Muted)
                Box(
                    Modifier.padding(top = 3.dp).width(40.dp).height(2.dp)
                        .background(if (active) Gold else Color.Transparent)
                )
            }
        }
    }
}
