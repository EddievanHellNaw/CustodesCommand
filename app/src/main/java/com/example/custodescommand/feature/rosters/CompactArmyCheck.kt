package com.example.custodescommand.feature.rosters

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.PreflightIssue
import com.example.custodescommand.core.domain.model.PreflightSeverity

/** Compact summary; original full preflight logic remains authoritative. */
@Composable
fun CompactArmyCheck(issues: List<PreflightIssue>, modifier: Modifier = Modifier) {
    val errors = issues.count { it.severity == PreflightSeverity.ERROR }
    val warnings = issues.count { it.severity == PreflightSeverity.WARNING }
    var showDetails by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { showDetails = true }, modifier = modifier.fillMaxWidth()) {
        Text(if (issues.isEmpty()) "✓ Army Check · no reported issues"
            else "ⓘ Army Check · $errors errors · $warnings warnings")
    }
    if (showDetails) {
        AlertDialog(
            onDismissRequest = { showDetails = false },
            title = { Text("Army Check") },
            text = {
                Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (issues.isEmpty()) Text("No known issues. This is not an official legality certification.")
                    issues.forEach { issue ->
                        Text((if (issue.severity == PreflightSeverity.ERROR) "✕ " else "! ") + issue.message,
                            color = if (issue.severity == PreflightSeverity.ERROR) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showDetails = false }) { Text("Close") } }
        )
    }
}
