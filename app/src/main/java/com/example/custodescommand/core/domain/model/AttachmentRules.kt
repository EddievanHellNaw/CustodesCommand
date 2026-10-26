package com.example.custodescommand.core.domain.model

/** Source: 11e Core Rules §19.01, current Adeptus Custodes datasheets (October 2026). */
enum class AttachmentRole { LEADER, SUPPORT }

data class RosterAttachment(
    val rosterId: String,
    val sourceInstanceId: String,
    val bodyguardInstanceId: String,
    val role: AttachmentRole
)

data class AttachmentOption(
    val unitId: String,
    val role: AttachmentRole,
    val bodyguardIds: Set<String>
)

/** Use stable app IDs rather than localized datasheet names. Excludes unverified attachment combinations. */
object CustodesAttachmentRules {
    private val guardBodyguards = setOf(
        "guard", "guard-adrasite", "guard-pyrithite", "wardens", "sagittarum", "sentinel"
    )
    private val sistersBodyguards = setOf("prosecutor", "vigilator", "witchseeker")
    private val terminatorBodyguards = setOf("allarus", "aquilon-gauntlets", "aquilon-talons")
    private val allCustodesInfantry = guardBodyguards + terminatorBodyguards

    val options: Map<String, AttachmentOption> = listOf(
        AttachmentOption("trajann", AttachmentRole.LEADER, allCustodesInfantry),
        AttachmentOption("valerian", AttachmentRole.LEADER, guardBodyguards),
        AttachmentOption("aleya", AttachmentRole.LEADER, sistersBodyguards),
        AttachmentOption("blade-champion", AttachmentRole.LEADER, setOf("guard", "wardens", "sentinel")),
        AttachmentOption("shield-captain", AttachmentRole.LEADER, guardBodyguards),
        AttachmentOption("shield-captain-allarus", AttachmentRole.LEADER, terminatorBodyguards),
        AttachmentOption("shield-captain-jetbike", AttachmentRole.LEADER, setOf("gyrfalcon", "vertus")),
        AttachmentOption("knight-centura", AttachmentRole.SUPPORT, sistersBodyguards)
    ).associateBy { it.unitId }

    fun targetCandidates(source: RosterUnit, roster: Roster, current: List<RosterAttachment>): List<RosterUnit> {
        val definition = options[source.unitId] ?: return emptyList()
        return roster.units.filter { target ->
            target.instanceId != source.instanceId &&
                target.unitId in definition.bodyguardIds &&
                current.none { it.bodyguardInstanceId == target.instanceId && it.role == definition.role }
        }
    }

    fun validate(source: RosterUnit, target: RosterUnit, roster: Roster, current: List<RosterAttachment>): List<String> {
        val problems = mutableListOf<String>()
        val option = options[source.unitId]
        if (option == null) problems += "This unit does not have a verified Leader or Support option."
        if (source.instanceId == target.instanceId) problems += "A unit cannot attach to itself."
        if (roster.units.none { it.instanceId == source.instanceId } || roster.units.none { it.instanceId == target.instanceId })
            problems += "Both units must belong to this roster."
        if (option != null && target.unitId !in option.bodyguardIds) problems += "This Bodyguard is not allowed on the source datasheet."
        if (current.any { it.sourceInstanceId == source.instanceId }) problems += "This Leader or Support is already attached."
        if (option != null && current.any { it.bodyguardInstanceId == target.instanceId && it.role == option.role })
            problems += "Bodyguard already has a ${option.role.name.lowercase()} attached."
        return problems
    }

    /** Members share the one-enhancement limit when Leader/Support are attached to a Bodyguard. */
    fun groupMembers(instanceId: String, current: List<RosterAttachment>): Set<String> {
        val bodyguard = current.firstOrNull { it.sourceInstanceId == instanceId }?.bodyguardInstanceId ?: instanceId
        return (setOf(bodyguard) + current.filter { it.bodyguardInstanceId == bodyguard }.map { it.sourceInstanceId }).toSet()
    }

    fun unattachedSupports(roster: Roster, current: List<RosterAttachment>): List<RosterUnit> =
        roster.units.filter { options[it.unitId]?.role == AttachmentRole.SUPPORT &&
            current.none { a -> a.sourceInstanceId == it.instanceId } }
}
