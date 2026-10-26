package com.example.custodescommand.feature.reference

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.custodescommand.core.rules.CoreRule
import com.example.custodescommand.core.rules.CoreRuleRepository

/** Same one-tap rules dialog used by Core Rules, Datasheets and Game Mode. */
@Composable
fun RuleQuickPopup(
    rule: CoreRule?,
    unknownLabel: String? = null,
    officialUrl: String,
    onDismiss: () -> Unit,
    displayLabel: String? = null
) {
    val context = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    displayLabel ?: rule?.title ?: unknownLabel ?: "Ability not indexed",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleLarge
                )
                if (rule != null) {
                    Text(
                        "11th edition · §${rule.number} · ${rule.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = 430.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (rule == null) {
                    Text(
                        "This label is not currently indexed in the universal Core Rules. " +
                            "It may be a faction-specific ability; consult its datasheet.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    RuleReminderPart("WHEN", rule.whenToUse)
                    RuleReminderPart("EFFECT", rule.effect.ifBlank { rule.summary })
                    RuleReminderPart("IMPORTANT TO REMEMBER", rule.important.ifBlank { rule.context })
                    if (rule.example.isNotBlank()) RuleReminderPart("EXAMPLE", rule.example)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    "Independent tabletop summary — use official rules and updates " +
                        "for disputed interactions.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
        dismissButton = {
            TextButton(onClick = {
                val link = rule?.sourceUrl?.ifBlank { officialUrl } ?: officialUrl
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
            }) {
                Text("Official Core Rules")
            }
        }
    )
}

@Composable
private fun RuleReminderPart(title: String, content: String) {
    if (content.isBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            title,
            color = MaterialTheme.colorScheme.primary,
            style = MaterialTheme.typography.labelMedium
        )
        Text(content, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Drop-in replacement for weapon.abilities.joinToString(...). */
@Composable
fun WeaponAbilityChips(
    abilities: List<String>,
    modifier: Modifier = Modifier
) {
    if (abilities.isEmpty()) return
    val context = LocalContext.current
    val repo = remember(context.applicationContext) {
        CoreRuleRepository.from(context.applicationContext)
    }
    var selected by remember { mutableStateOf<String?>(null) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            abilities.forEach { label ->
                AssistChip(
                    onClick = { selected = label },
                    label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.heightIn(min = 32.dp)
                )
            }
        }
    }
    selected?.let { label ->
        val found = remember(label) { repo.forAbility(label) }
        RuleQuickPopup(
            rule = found,
            unknownLabel = label,
            displayLabel = label,
            officialUrl = repo.officialPdfUrl,
            onDismiss = { selected = null }
        )
    }
}
