package com.example.custodescommand.core.domain.model

/**
 * Offline, independent summaries of the ten Core Stratagems in 11th edition.
 * These are never conditional on the roster's selected detachments.
 * The mission-pack-only New Orders option is intentionally not included.
 *
 * Reviewed 22 October 2026. Compare official updates and the free Core Rules.
 */
object UniversalStratagems11 {

    private fun core(
        number: String,
        name: String,
        cp: Int,
        phase: String,
        whenText: String,
        targetText: String,
        effectText: String
    ) = GameStratagem(
        detachmentId = "universal",
        detachmentName = "Universal",
        rule = StratagemReference(
            id = "core-$number",
            name = name,
            cpCost = cp,
            phase = phase,
            whenText = whenText,
            targetText = targetText,
            effectText = effectText,
            textStatus = "QUICK_SUMMARY",
            // No scanned Custodes PDF page exists for a universal Core Stratagem.
            sourcePage = 0
        )
    )

    val all: List<GameStratagem> = listOf(
        core("15.02", "Command Re-roll", 1, "Any phase",
            "Immediately after an eligible Advance, Charge, Damage, Hazard, Hit, Save, Wound, or weapon-attacks roll.",
            "The friendly unit or model that made the roll.",
            "Re-roll the roll; for multiple dice, ordinarily choose one die, but re-roll the whole Charge roll."),
        core("15.03", "Epic Challenge", 1, "Fight phase",
            "Immediately after one of your CHARACTER units is selected to fight.",
            "That friendly CHARACTER unit.",
            "Choose one CHARACTER model in the unit; its melee weapons gain Precision until phase end."),
        core("15.04", "Insane Bravery", 1, "Command phase",
            "During your Battle-shock step, before rolling for a friendly unit.",
            "That unit.",
            "Automatically pass this Battle-shock roll. Once per battle."),
        core("15.05", "Explosives", 1, "Shooting phase",
            "During your Shooting phase.",
            "Your eligible, unengaged EXPLOSIVES/GRENADES unit that did not Advance this turn.",
            "Choose an eligible model and visible, unengaged enemy within 8 inches; roll six dice. Each 4+ inflicts a mortal wound."),
        core("15.06", "Crushing Impact", 1, "Charge phase",
            "After one of your MONSTER/VEHICLE units completes a charge.",
            "That charging unit.",
            "Pick an engaged enemy and one of your engaged models; roll dice equal to its Toughness. Each 5+ causes a mortal wound to the enemy (max 6); each 1 damages your unit."),
        core("15.07", "Rapid Ingress", 1, "Movement phase",
            "At the end of your opponent's Movement phase.",
            "Your non-AIRCRAFT unit in Strategic Reserves.",
            "Make an Ingress move. Unavailable during the first battle round."),
        core("15.08", "Fire Overwatch", 1, "Movement phase",
            "At the end of your opponent's Movement phase.",
            "Your unengaged, non-TITANIC unit.",
            "Shoot using Snap Shooting: one visible eligible target within 24 inches; unmodified 6s hit, without hit re-rolls. Consult current Snap Shooting restrictions."),
        core("15.10", "Smokescreen", 1, "Shooting phase",
            "At the start of your opponent's Shooting phase.",
            "One friendly SMOKE unit.",
            "Until phase end, eligible attacks against that unit, or units screened from full visibility by it, grant their targets Benefit of Cover."),
        core("15.11", "Heroic Intervention", 1, "Charge phase",
            "At the end of your opponent's Charge phase.",
            "An eligible unengaged friendly unit near enemy units; VEHICLES require CHARACTER/WALKER.",
            "Make a reactive charge using Leap to Defend against a unit that charged this phase. Spend +1 CP for Into the Fray, which permits other nearby targets with a capped 6-inch charge."),
        core("15.12", "Counteroffensive", 2, "Fight phase",
            "In the opponent's Fight step, after an enemy finishes attacking.",
            "One friendly unit eligible to fight.",
            "Your unit gains Fights First until phase end and must be your next unit selected to fight.")
    )
}

/** Pure projection for rendering the Universal group plus selected detachments. */
data class GameStratagemGroup(
    val id: String,
    val title: String,
    val stratagems: List<GameStratagem>,
    val universal: Boolean = false
)

object GameStratagemGrouping {
    fun forRoster(game: GameModeSnapshot, phase: GamePhase): List<GameStratagemGroup> {
        val universal = GameStratagemGroup(
            id = "universal",
            title = "Universal",
            universal = true,
            stratagems = UniversalStratagems11.all.filter {
                GamePhaseFilter.matches(it.rule.phase, phase)
            }
        )
        val detachments = game.detachments.map { detail ->
            val id = detail.summary.id
            GameStratagemGroup(
                id = id,
                title = detail.summary.name,
                stratagems = game.stratagems
                    .filter { it.detachmentId == id && GamePhaseFilter.matches(it.rule.phase, phase) }
                    .sortedBy { it.rule.name }
            )
        }
        return listOf(universal) + detachments
    }
}
