package com.example.custodescommand.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

private val CardGold = Color(0xFFE4BC67)
private val CardRed = Color(0xFFE57F83)
private val CardText = Color(0xFFF5F0E6)
private val CardSubtext = Color(0xFFAFB0BA)

/**
 * Compact, data-free, reusable roster card. Portrait priority remains:
 * user's per-instance miniature photo -> built-in unit illustration -> emblem.
 * Nothing here owns a ViewModel, database, navigation or photo picker.
 */
@Composable
fun CustodesCompactRosterCardV27(
    unitId: String,
    unitName: String,
    modelCount: Int,
    points: Int?,
    photo: File?,
    photoRevision: Long,
    attachedLabel: String? = null,
    onEquip: () -> Unit,
    onDetails: () -> Unit,
    onRemove: () -> Unit,
    onPickPhoto: () -> Unit,
    onBrowsePhoto: (() -> Unit)? = null,
    onClearPhoto: (() -> Unit)? = null,
    photoBusy: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        color = Color(0xFF1A1D25),
        border = BorderStroke(1.dp, CardGold.copy(alpha = .27f))
    ) {
        BoxWithConstraints {
            val narrow = maxWidth < 315.dp
            Column(Modifier.padding(9.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(if (narrow) 80.dp else 94.dp)) {
                        CustodesMiniaturePortrait(
                            unitId = unitId,
                            photo = photo,
                            photoRevision = photoRevision,
                            modifier = Modifier.matchParentSize(),
                            cornerRadius = 10.dp
                        )
                        var menuOpen by remember { mutableStateOf(false) }
                        Box(Modifier.align(Alignment.BottomEnd)) {
                            // 48 dp hit target around a small visible camera/edit affordance.
                            IconButton(
                                onClick = { if (!photoBusy) menuOpen = true },
                                enabled = !photoBusy,
                                modifier = Modifier.size(48.dp)
                                    .semantics { contentDescription = "Photo options for $unitName" }
                            ) {
                                Box(
                                    Modifier.size(29.dp)
                                        .background(Color(0xEB15171C), RoundedCornerShape(9.dp)),
                                    contentAlignment = Alignment.Center
                                ) { Text("✎", color = CardGold, fontSize = 19.sp) }
                            }
                            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                DropdownMenuItem(
                                    text = { Text(if (photo?.isFile == true) "Change mini photo" else "Add mini photo") },
                                    onClick = { menuOpen = false; onPickPhoto() }
                                )
                                if (onBrowsePhoto != null) {
                                    DropdownMenuItem(
                                        text = { Text("Browse files") },
                                        onClick = { menuOpen = false; onBrowsePhoto() }
                                    )
                                }
                                if (photo?.isFile == true && onClearPhoto != null) {
                                    DropdownMenuItem(
                                        text = { Text("Clear photo") },
                                        onClick = { menuOpen = false; onClearPhoto() }
                                    )
                                }
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(unitName, color = CardText, style = MaterialTheme.typography.titleMedium,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("$modelCount ${if (modelCount == 1) "model" else "models"}",
                            color = CardSubtext, style = MaterialTheme.typography.bodySmall)
                        Text(points?.let { "$it pts" } ?: "Points unavailable",
                            color = CardGold, fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.labelLarge)
                        if (!attachedLabel.isNullOrBlank()) {
                            Text(attachedLabel, color = CardGold.copy(alpha = .9f),
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        if (!narrow) {
                            Spacer(Modifier.height(3.dp))
                            CompactRosterActionsV27(onEquip, onDetails, onRemove)
                        }
                    }
                }
                if (narrow) {
                    CompactRosterActionsV27(onEquip, onDetails, onRemove)
                }
            }
        }
    }
}

@Composable
private fun CompactRosterActionsV27(
    onEquip: () -> Unit,
    onDetails: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        CompactActionV27("⚒ Equip", CardGold, Modifier.weight(1f), onEquip)
        CompactActionV27("▤ Details", CardSubtext, Modifier.weight(1f), onDetails)
        CompactActionV27("× Remove", CardRed, Modifier.weight(1f), onRemove)
    }
}

@Composable
private fun CompactActionV27(
    label: String,
    tint: Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, tint.copy(alpha = .75f))
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 2.dp)) {
            Text(label, color = tint, fontSize = 10.sp, maxLines = 1)
        }
    }
}
