package com.example.custodescommand.core.domain.model

/** Source: Chapter Approved 2026–27 Force Disposition matrix; opponent order is fixed. */
object ChapterApprovedMissions31 {
    val dispositions = listOf("Take and Hold", "Purge the Foe", "Disruption", "Reconnaissance", "Priority Assets")
    private val rows = mapOf(
        "Take and Hold" to listOf("Battlefield Dominance", "Immovable Object", "Determined Acquisition", "Purge and Secure", "Inescapable Dominion"),
        "Purge the Foe" to listOf("Unstoppable Force", "Meatgrinder", "Punishment", "Consecrate", "Destroyer's Wrath"),
        "Disruption" to listOf("Death Trap", "Delaying Action", "Outmanoeuvre", "Smoke and Mirrors", "Locate and Deny"),
        "Reconnaissance" to listOf("Reconnaissance Sweep", "Triangulation", "Surveil the Foe", "Gather Intel", "Search and Scour"),
        "Priority Assets" to listOf("Secure Asset", "Vital Link", "Extract Relic", "Vanguard Operation", "Sabotage"),
    )
    fun primaryFor(own: String, opponent: String): String? =
        rows[own]?.getOrNull(dispositions.indexOf(opponent))

    val fixedNames = setOf("A Grievous Blow", "Assassination", "Bring It Down", "Engage on All Fronts")

    /** A concise offline scoring instruction, separated from presentation state. */
    data class ScoreRule(val whenToScore: String, val vp: String, val condition: String)

    data class Objective(
        val name: String,
        val focus: String,
        val timing: String,
        val sourceUrl: String,
        val scoring: List<ScoreRule> = emptyList(),
        val setup: String = "",
        val notes: String = ""
    )

    fun primaryObjective(name: String): Objective = MissionRulesV32.primary(name)

    /** Fixed and Tactical can award different VP for the same mission. */
    fun secondaryObjective(name: String, mode: String = "Tactical"): Objective =
        MissionRulesV32.secondary(name, mode)
}
