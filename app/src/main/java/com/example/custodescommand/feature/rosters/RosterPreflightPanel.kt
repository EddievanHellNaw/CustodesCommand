package com.example.custodescommand.feature.rosters

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.*

@Composable
fun RosterPreflightPanel(issues: List<PreflightIssue>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("ARMY CHECK", style = MaterialTheme.typography.titleMedium)
            if (issues.isEmpty()) Text("Basic checks passed.")
            issues.forEach { issue ->
                Text((if (issue.severity == PreflightSeverity.ERROR) "✕ " else "! ") + issue.message,
                    color = if (issue.severity == PreflightSeverity.ERROR)
                        MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
