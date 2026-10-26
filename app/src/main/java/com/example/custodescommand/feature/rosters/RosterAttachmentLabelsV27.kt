package com.example.custodescommand.feature.rosters

import com.example.custodescommand.core.domain.model.Roster
import com.example.custodescommand.core.domain.model.RosterAttachment

/**
 * Read-only view labels for attachments already saved by Lesson 18.
 * Keys are roster-unit instance IDs, NOT datasheet IDs.
 */
fun buildRosterAttachmentLabelsV27(
    roster: Roster,
    unitNames: Map<String, String>,
    attachments: List<RosterAttachment>
): Map<String, String> {
    val unitsByInstance = roster.units.associateBy { it.instanceId }
    fun nameOf(instanceId: String): String {
        val unitId = unitsByInstance[instanceId]?.unitId ?: return "Unknown squad"
        return unitNames[unitId] ?: unitId
    }
    val result = mutableMapOf<String, String>()
    attachments.forEach { attachment ->
        if (attachment.sourceInstanceId in unitsByInstance &&
            attachment.bodyguardInstanceId in unitsByInstance) {
            result[attachment.sourceInstanceId] =
                "Attached to: ${nameOf(attachment.bodyguardInstanceId)}"
        }
    }
    attachments.groupBy { it.bodyguardInstanceId }.forEach { (bodyguardId, members) ->
        if (bodyguardId in unitsByInstance) {
            result[bodyguardId] = members.mapNotNull { member ->
                if (member.sourceInstanceId in unitsByInstance) {
                    "${member.role.name.lowercase().replaceFirstChar { it.uppercase() }}: ${nameOf(member.sourceInstanceId)}"
                } else null
            }.joinToString(" · ")
        }
    }
    return result
}
