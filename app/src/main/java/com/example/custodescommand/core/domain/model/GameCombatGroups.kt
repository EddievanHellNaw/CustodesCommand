package com.example.custodescommand.core.domain.model

/** Game Mode projection only. Does not change any of the stored roster records. */
data class GameCombatGroup(
    val key: String,
    val bodyguard: GameUnit,
    val leader: GameUnit? = null,
    val support: GameUnit? = null
) {
    val isAttached: Boolean get() = leader != null || support != null

    /** The attached models act as one unit for Martial Ka'tah readiness. */
    val members: List<GameUnit>
        get() = listOfNotNull(leader, support, bodyguard)
}

object GameCombatGroupBuilder {
    /**
     * Each saved roster unit appears exactly once. A Leader is shown first,
     * with its Bodyguard nested below. A Support is grouped with the same
     * Bodyguard. Broken/obsolete attachment IDs are ignored for rendering,
     * never used to hide a unit from the roster.
     */
    fun group(units: List<GameUnit>, attachments: List<RosterAttachment>): List<GameCombatGroup> {
        val byId = units.associateBy { it.rosterUnit.instanceId }
        val order = units.mapIndexed { i, unit -> unit.rosterUnit.instanceId to i }.toMap()
        val validLinks = attachments.filter {
            it.sourceInstanceId in byId &&
                it.bodyguardInstanceId in byId &&
                it.sourceInstanceId != it.bodyguardInstanceId
        }
        val handled = mutableSetOf<String>()
        val result = mutableListOf<GameCombatGroup>()

        for (unit in units) {
            val id = unit.rosterUnit.instanceId
            val attachedToThis = validLinks.filter { it.bodyguardInstanceId == id }
            if (attachedToThis.isEmpty()) continue
            val leader = attachedToThis.firstOrNull { it.role == AttachmentRole.LEADER }
                ?.let { byId[it.sourceInstanceId] }
            val support = attachedToThis.firstOrNull { it.role == AttachmentRole.SUPPORT }
                ?.let { byId[it.sourceInstanceId] }
            // Existing attachment validation allows at most one per role.
            val group = GameCombatGroup(id, unit, leader, support)
            result += group
            handled += group.members.map { it.rosterUnit.instanceId }
        }
        for (unit in units) {
            val id = unit.rosterUnit.instanceId
            if (id !in handled) result += GameCombatGroup(id, unit)
        }
        return result.sortedBy { group ->
            group.members.minOf { order[it.rosterUnit.instanceId] ?: Int.MAX_VALUE }
        }
    }
}
