package com.example.custodescommand.feature.gamemode

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.domain.model.AssignedEnhancement
import com.example.custodescommand.core.domain.model.EnhancementQuickEffects

/**
 * Game Mode only. Collapsed view intentionally shows JUST the enhancement name.
 * Rule text is drawn in an on-demand dialog using Lesson 21 verified quick-effect data.
 * This does not create, modify or remove enhancement assignments.
 */
@Composable
fun CompactEnhancementChip(
    enhancement: AssignedEnhancement,
    onOpenSourcePage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDetails by rememberSaveable(
        enhancement.rosterUnitInstanceId,
        enhancement.detachmentId,
        enhancement.enhancementId
    ) { mutableStateOf(false) }

    val rule = remember(enhancement.detachmentId, enhancement.name) {
        EnhancementQuickEffects.entry(enhancement.detachmentId, enhancement.name)
    }

    OutlinedButton(
        onClick = { showDetails = true },
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text("✦", color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(
            enhancement.name,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text("›", color = MaterialTheme.colorScheme.primary)
    }

    if (showDetails) {
        AlertDialog(
            onDismissRequest = { showDetails = false },
            title = {
                Text(
                    enhancement.name,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("+${enhancement.points} pts", fontWeight = FontWeight.SemiBold)
                    if (rule != null) {
                        ReminderField("WHEN", rule.timing)
                        ReminderField("TARGET", rule.eligibility)
                        ReminderField("EFFECT", rule.effect)
                    } else {
                        Text(
                            EnhancementQuickEffects.summary(
                                enhancement.detachmentId,
                                enhancement.name
                            ) ?: "Rule details are not verified locally. Consult the codex page."
                        )
                        enhancement.eligibilityText?.takeIf { it.isNotBlank() }?.let {
                            ReminderField("ELIGIBILITY", it)
                        }
                    }
                    if (enhancement.sourcePage > 0) {
                        TextButton(
                            onClick = {
                                showDetails = false
                                onOpenSourcePage(enhancement.sourcePage)
                            }
                        ) {
                            Text("View codex page ${enhancement.sourcePage}")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDetails = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ReminderField(label: String, text: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
