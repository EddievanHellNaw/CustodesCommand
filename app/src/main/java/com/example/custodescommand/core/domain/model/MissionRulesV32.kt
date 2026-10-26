package com.example.custodescommand.core.domain.model

/**
 * Community-checked, nonverbatim tabletop reminders for Chapter Approved 2026–27.
 * Source: 11th-edition mission references (see lesson32/SOURCES.md).
 * VP facts and timing are useful quick references, but official FAQs/cards prevail.
 * This module is pure Kotlin: no network or Room is needed during a match.
 */
internal object MissionRulesV32 {
    private const val PRIMARY_URL = "https://gdmissions.app/11th/primary-missions"
    private const val SECONDARY_URL = "https://gdmissions.app/11th/secondary-missions"

    private fun primary(name: String, vararg rules: ChapterApprovedMissions31.ScoreRule,
                        setup: String = "", notes: String = ""): ChapterApprovedMissions31.Objective =
        ChapterApprovedMissions31.Objective(name, "Check the scoring conditions below.",
            "Use each scoring window shown below.", PRIMARY_URL,
            rules.toList(), setup, notes)

    private fun secondary(name: String, vararg rules: ChapterApprovedMissions31.ScoreRule,
                          setup: String = "", notes: String = ""): ChapterApprovedMissions31.Objective =
        ChapterApprovedMissions31.Objective(name, "Score the listed objective when it is achieved.",
            "Use each scoring window shown below.", SECONDARY_URL,
            rules.toList(), setup, notes)

    private val primaries = mapOf(
        "Battlefield Dominance" to primary("Battlefield Dominance",
            ChapterApprovedMissions31.ScoreRule("Rounds 1–2 · end of your turn", "2 VP", "You hold more objective markers than the opponent."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "3 VP each", "For every objective you control."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "+2 VP each", "For each controlled objective other than home, provided you also hold home.")
        ),
        "Immovable Object" to primary("Immovable Object",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "You control at least one central objective."),
            ChapterApprovedMissions31.ScoreRule("Rounds 2–4 · Command phase; round 5 · end of turn", "5 VP each", "For each controlled objective except home.")
        ),
        "Determined Acquisition" to primary("Determined Acquisition",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP each", "For each non-home objective you gained control of this turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "3 VP each", "For each objective you control."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "+3 VP each", "Extra for controlled objectives within enemy territory.")
        ),
        "Purge and Secure" to primary("Purge and Secure",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "Destroy an enemy unit that began near an objective, or destroy one using your own unit near an objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP each", "For each controlled non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "3 VP", "You gained control of at least one non-home objective this turn.")
        ),
        "Inescapable Dominion" to primary("Inescapable Dominion",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "Control at least three objectives."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "5 VP", "Control two or more objectives."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control more objectives than the opponent."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "5 VP", "Control the opposing home objective.")
        ),
        "Unstoppable Force" to primary("Unstoppable Force",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "Destroy at least one enemy unit this turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP each", "For each controlled objective except home."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "3 VP", "Gain control of a non-home objective this turn."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "5 VP", "Control a central objective.")
        ),
        "Meatgrinder" to primary("Meatgrinder",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "Destroy at least one enemy unit this turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "5 VP", "Destroy more enemy units this turn than your opponent destroyed of yours last turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "5 VP", "Control the enemy home objective.")
        ),
        "Punishment" to primary("Punishment",
            ChapterApprovedMissions31.ScoreRule("End of either player’s turn", "5 VP", "A unit you marked Condemned left the battlefield this turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Hold at least one non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "5 VP", "Hold more objectives than your opponent."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "8 VP", "Control the enemy home objective."),
            setup = "At the start of your turn, mark 1–3 eligible enemy units as Condemned; prioritize those at objectives or that destroyed your units the preceding turn."
        ),
        "Consecrate" to primary("Consecrate",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 / 6 VP", "Consecrate 1–2 objectives for 3 VP, or at least 3 for 6 VP."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control more objectives than your opponent."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "5 VP", "The enemy home objective has been consecrated."),
            setup = "Destroying enemies enables a qualifying unit to consecrate a nearby non-home objective at your turn end; use markers."
        ),
        "Destroyer's Wrath" to primary("Destroyer's Wrath",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "Destroy one or more enemy units this turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Hold at least one objective that is not home."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "6 VP", "Hold more objective markers than the opponent."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "4 VP", "Enemy unit losses this turn exceed your losses during the opponent’s previous turn.")
        ),
        "Death Trap" to primary("Death Trap",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP each", "For every terrain area trapped during this turn."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "+3 VP each", "Additional points when that trap was placed on an objective."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "An enemy that began within a terrain area was destroyed and that terrain area is trapped by the scoring check (it need not have been trapped when destruction occurred)."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Hold at least one objective other than home."),
            setup = "Booby Trap action: in your Shooting phase, an eligible unit at a non-home objective or in qualifying terrain outside your deployment zone places a trap marker."
        ),
        "Delaying Action" to primary("Delaying Action",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP each", "For each enemy unit destroyed this turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "3 VP", "Control both a central objective and an expansion objective.")
        ),
        "Outmanoeuvre" to primary("Outmanoeuvre",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "10 VP", "You control the enemy home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 1 · end of your turn", "4 VP each", "For controlled non-home objectives."),
            ChapterApprovedMissions31.ScoreRule("Rounds 2–3 · Command phase", "5 VP each", "For controlled non-home objectives."),
            ChapterApprovedMissions31.ScoreRule("Rounds 4–5 · end of your turn", "6 VP each", "For controlled non-home objectives.")
        ),
        "Smoke and Mirrors" to primary("Smoke and Mirrors",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP each", "For each objective turned into a Decoy."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "+2 VP each", "Additional points for decoy objectives in enemy territory."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control at least one non-home objective."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "10 VP", "At least four objectives are Decoys."),
            setup = "Decoy action: during your Shooting phase, turn an eligible non-home objective your unit is at into a Decoy; mark it."
        ),
        "Locate and Deny" to primary("Locate and Deny",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "Destroy an enemy unit that started near an objective."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "Exactly one of your search markers remains, with a friendly unit there and no enemy."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "5 VP", "Only one of your markers survives with your unit there and no enemy."),
            setup = "At setup, deploy five search markers in terrain areas outside your own deployment zone."
        ),
        "Reconnaissance Sweep" to primary("Reconnaissance Sweep",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 / 6 VP", "Position eligible units in 3 distinct table quarters for 3 VP, or 4 quarters for 6 VP; stay beyond 6 inches of the centre."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "1 VP each", "For each enemy unit destroyed this turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "3 VP", "Control a non-home objective.")
        ),
        "Triangulation" to primary("Triangulation",
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control at least one non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "3 / 6 / 10 VP", "Have 1, 2 or at least 3 objectives triangulated, respectively."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "10 VP", "Control at least four objectives."),
            notes = "Use the mission’s triangulation markers and procedure; only score once at the applicable tier."
        ),
        "Surveil the Foe" to primary("Surveil the Foe",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "Successfully surveil at least one enemy, subject to the mission’s marker exception."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Hold a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Hold more objectives than the opponent."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "5 VP", "There are no enemy mission markers left."),
            setup = "Surveil action: in your Shooting phase, choose a visible enemy unit within 18 inches that has not already been surveilled this turn."
        ),
        "Gather Intel" to primary("Gather Intel",
            ChapterApprovedMissions31.ScoreRule("Round 1 · end of your turn", "6 VP", "Control a central objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · end of your turn", "7 VP each", "For each unit completing the Extract Intelligence action this turn."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "5 VP", "Have at least three of your intelligence markers on the table."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "5 VP", "Have an intelligence marker near the opponent’s home objective."),
            setup = "Extract Intelligence: from round 2, a unit at an eligible non-home objective performs the Shooting-phase action and must control that objective at turn end to place a marker."
        ),
        "Search and Scour" to primary("Search and Scour",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "You hold a central objective."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP", "Destroy an enemy that began the turn in a terrain area."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP each", "For every non-home objective you control."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "5 VP", "No enemy units are wholly inside your territory.")
        ),
        "Secure Asset" to primary("Secure Asset",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "A unit finished Secure Asset this turn."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP", "Destroy an enemy unit that began near a central objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control at least three objectives."),
            setup = "Secure Asset: once per turn in your Shooting phase, an eligible unit at a non-home objective performs the action and must control it to complete."
        ),
        "Vital Link" to primary("Vital Link",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP", "Hold a central objective."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "+1 VP each", "For each friendly mission marker close to a central objective you hold."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Hold a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "+4 VP", "Additional points if one of those objectives is central."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "10 VP", "Hold the opponent’s home objective."),
            setup = "Maintain Control action: in your Shooting phase, one unit at a central objective can place a mission marker nearby."
        ),
        "Extract Relic" to primary("Extract Relic",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "Complete a Sensor Sweep this turn."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "Destroy a unit that started near an objective."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "Only one opposing marker remains and your unit occupies that area uncontested."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control a non-home objective."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "5 VP", "Only one opposing marker remains, with your unit there and no enemy."),
            setup = "Sensor Sweep action: once per turn in your Shooting phase, a unit at a central objective removes an opposing marker, but cannot remove the last one."
        ),
        "Vanguard Operation" to primary("Vanguard Operation",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "Complete a Vanguard Operation action."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP", "Destroy at least one enemy unit this turn."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Hold at least one non-home objective."),
            ChapterApprovedMissions31.ScoreRule("End of battle", "10 VP", "Control the enemy home objective."),
            setup = "Vanguard Operation: once per turn in your Shooting phase, choose a unit in terrain in enemy territory; complete the action if no enemy remains in that terrain at turn end."
        ),
        "Sabotage" to primary("Sabotage",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP each", "For each friendly unit completing Sabotage this turn."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "+2 VP each", "Extra for each such unit at an objective inside enemy territory."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · Command scoring", "4 VP", "Control a non-home objective."),
            setup = "Sabotage: in your Shooting phase, units at different non-home objectives can perform the action; success requires controlling the target objective."
        ),
    )

    private val tacticalSecondaries = mapOf(
        "A Grievous Blow" to secondary("A Grievous Blow",
            ChapterApprovedMissions31.ScoreRule("End of either player’s turn", "5 VP", "At least one enemy unit of starting strength 13+ was destroyed this turn."),
            setup = "When drawn, if the enemy has no units of starting strength 13+ on the field, you may replace this Secondary."
        ),
        "A Tempting Target" to secondary("A Tempting Target",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "5 VP", "Control the non-home objective in No Man’s Land nominated by your opponent."),
            setup = "When drawn, your opponent chooses an eligible objective for you to capture."
        ),
        "Assassination" to secondary("Assassination",
            ChapterApprovedMissions31.ScoreRule("End of either player’s turn", "5 VP", "Destroy at least one enemy Character this turn, or have eliminated all opposing Characters during the battle.")
        ),
        "Beacon" to secondary("Beacon",
            ChapterApprovedMissions31.ScoreRule("End of opposing turn / end of round 5", "3 VP", "Your nominated beacon unit is on the table and outside your deployment zone."),
            ChapterApprovedMissions31.ScoreRule("End of opposing turn / end of round 5", "5 VP", "The beacon is instead outside your whole territory (higher result replaces 3 VP)."),
            setup = "Upon drawing, identify a friendly unit on the battlefield or embarked on a Transport to be the beacon; if lost, it cannot be replaced."
        ),
        "Behind Enemy Lines" to secondary("Behind Enemy Lines",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP each (max 5)", "Each non-battle-shocked non-Aircraft unit wholly inside the enemy deployment zone."),
            setup = "On round 1 you may replace this card with another draw."
        ),
        "Bring It Down" to secondary("Bring It Down",
            ChapterApprovedMissions31.ScoreRule("End of either player’s turn", "5 VP", "Destroy at least one opposing model with a Wounds characteristic of 10 or more this turn."),
            setup = "May replace when drawn if no qualifying enemy model is on the battlefield."
        ),
        "Burden of Trust" to secondary("Burden of Trust",
            ChapterApprovedMissions31.ScoreRule("End of opposing turn / end of round 5", "2 VP each (max 5)", "For each objective still guarded by a nominated friendly unit."),
            setup = "Designate a friendly guard for objectives; the nominated unit must stay near that objective and you must still control it."
        ),
        "Centre Ground" to secondary("Centre Ground",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "Your eligible unit is within 3 inches of battlefield centre, with no enemy within 3 inches."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "5 VP", "As above, but no enemies are within 6 inches of the centre (higher tier).")
        ),
        "Cleanse" to secondary("Cleanse",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP", "Complete the Cleanse action at one eligible objective."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "5 VP", "Complete it at two or more eligible objectives (higher tier)."),
            setup = "In your Shooting phase, eligible units at different non-home objectives may begin Cleanse; each must still control its objective at turn end. May redraw when Plunder is already active."
        ),
        "Defend Stronghold" to secondary("Defend Stronghold",
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · opposing turn end / round 5 end", "3 VP", "You control your home objective."),
            ChapterApprovedMissions31.ScoreRule("Round 2 onward · opposing turn end / round 5 end", "+2 VP", "No opposing unit is inside your deployment zone (5 VP total)."),
            setup = "May replace with another draw during round 1."
        ),
        "Display of Might" to secondary("Display of Might",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP", "More qualifying friendly units than enemy units wholly occupy No Man’s Land."),
            ChapterApprovedMissions31.ScoreRule("End of opponent’s turn", "5 VP", "More qualifying friendly units than enemy units wholly occupy No Man’s Land.")
        ),
        "Engage on All Fronts" to secondary("Engage on All Fronts",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "Presence in three table quarters."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "5 VP", "Presence in all four quarters (higher tier)."),
            setup = "Presence requires an eligible non-battle-shocked, non-Aircraft unit wholly in each quarter and beyond 6 inches from the battlefield centre."
        ),
        "Forward Position" to secondary("Forward Position",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "5 VP", "Hold the enemy home objective and/or all expansion objectives specified by the mission."),
            setup = "May replace if drawn during round 1."
        ),
        "No Prisoners" to secondary("No Prisoners",
            ChapterApprovedMissions31.ScoreRule("End of either player’s turn", "2 VP each (max 5)", "For enemy units destroyed during that turn.")
        ),
        "Outflank" to secondary("Outflank",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "3 VP", "Eligible friendly unit(s) are within 6 inches of a battlefield edge outside your territory."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "5 VP", "Eligible friendly units occupy opposite battlefield edges, with at least one outside your territory."),
            setup = "Opposite edges are the two parallel edges; exclude Aircraft and Battle-shocked units."
        ),
        "Overwhelming Force" to secondary("Overwhelming Force",
            ChapterApprovedMissions31.ScoreRule("End of either player’s turn", "3 VP each (max 5)", "Destroy enemy units that began that turn within range of at least one objective.")
        ),
        "Plunder" to secondary("Plunder",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "5 VP", "Successfully plunder a qualifying terrain area this turn."),
            setup = "Once per turn in your Shooting phase, an eligible unit within a terrain area located outside your territory can carry out Plunder. May redraw if Cleanse is already active."
        ),
        "Secure No Man's Land" to secondary("Secure No Man's Land",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "5 VP", "Control at least two qualifying objectives in No Man’s Land (not your home objective).")
        ),
    )

    private val fixedSecondaries = mapOf(
        "A Grievous Blow" to secondary("A Grievous Blow",
            ChapterApprovedMissions31.ScoreRule("End of either player’s turn", "4 VP each", "For each destroyed enemy unit that began the battle with at least 13 models."),
            setup = "When drawn, if the enemy has no units of starting strength 13+ on the field, you may replace this Secondary."
        ),
        "Assassination" to secondary("Assassination",
            ChapterApprovedMissions31.ScoreRule("As Characters are destroyed", "3 VP each", "For each eliminated opposing Character."),
            ChapterApprovedMissions31.ScoreRule("As Characters are destroyed", "+1 VP each", "Extra if that Character has Wounds 4+.")
        ),
        "Bring It Down" to secondary("Bring It Down",
            ChapterApprovedMissions31.ScoreRule("End of either player’s turn", "4 VP each", "For each opposing model of Wounds 10+ destroyed this turn."),
            setup = "May replace when drawn if no qualifying enemy model is on the battlefield."
        ),
        "Engage on All Fronts" to secondary("Engage on All Fronts",
            ChapterApprovedMissions31.ScoreRule("End of your turn", "2 VP", "Presence in three table quarters."),
            ChapterApprovedMissions31.ScoreRule("End of your turn", "4 VP", "Presence in all four quarters (higher tier)."),
            setup = "Presence requires an eligible non-battle-shocked, non-Aircraft unit wholly in each quarter and beyond 6 inches from the battlefield centre."
        ),
    )

    fun primary(name: String): ChapterApprovedMissions31.Objective =
        primaries[name] ?: ChapterApprovedMissions31.Objective(name,
            "Scoring entry not verified.", "Check official mission source.", PRIMARY_URL)

    fun secondary(name: String, mode: String): ChapterApprovedMissions31.Objective =
        if (mode == "Fixed") fixedSecondaries[name] ?: tacticalSecondaries[name] ?:
            ChapterApprovedMissions31.Objective(name, "Unknown mission", "Verify card", SECONDARY_URL)
        else tacticalSecondaries[name] ?: ChapterApprovedMissions31.Objective(name,
            "Unknown mission", "Verify card", SECONDARY_URL)

    fun allPrimaryNames(): Set<String> = primaries.keys
    fun allSecondaryNames(): Set<String> = tacticalSecondaries.keys
}
