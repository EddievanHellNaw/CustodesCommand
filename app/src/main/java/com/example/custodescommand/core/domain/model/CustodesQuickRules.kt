package com.example.custodescommand.core.domain.model

/** Short non-verbatim reminders, verified against 11th edition sources Oct 2026. */
data class CustodesReminder(val title: String, val phase: String, val summary: String)

object CustodesQuickRules {
    const val OFFICIAL_PREVIEW = "https://www.warhammer-community.com/en-gb/articles/vygelghy/new-army-rules-from-codex-adeptus-custodes/"
    const val RULE_REFERENCE = "https://wahapedia.ru/wh40k11ed/factions/adeptus-custodes/"

    val katahs = listOf(
        CustodesReminder("Conservai", "Command", "Readied unit can perform actions despite engagement or Battle-shock; starting an action does not stop its shooting that turn."),
        CustodesReminder("Calistus", "Movement", "When selected to move, a readied unit can pass through models during its Normal, Advance or Fall Back move."),
        CustodesReminder("Salvus", "Shooting", "When selected to shoot, a readied unit ignores specified modifiers to BS, Hit rolls and Wound rolls."),
        CustodesReminder("Dacatarai", "Start of Fight", "Readied unit may re-roll Hit rolls of 1 for melee attacks against enemies other than Monsters or Vehicles."),
        CustodesReminder("Kaptaris", "Start of Fight", "Melee attacks targeting the selected readied unit suffer -1 to Hit rolls."),
        CustodesReminder("Rendax", "When selected to fight", "Readied unit's melee attacks gain Lethal Hits against Monsters and Vehicles.")
    )

    val armyRules = listOf(
        CustodesReminder("Martial Ka'tah", "Command / varied timing", "Eligible Custodes units become readied in your Command phase. Each may spend its readied status on one of six situational ka'tahs."),
        CustodesReminder("Aegis of the Emperor", "Passive", "Friendly Custodes units with this rule have Feel No Pain 5+ against mortal wounds."),
        CustodesReminder("Aquila Commander", "Start of battle round", "If a model with this rule is your Warlord, gain 1 CP at the start of the battle round."),
        CustodesReminder("Daughters of the Abyss", "Passive", "Relevant Anathema Psykana gain strong protection against Psychic attacks and provide Psychic protection to nearby Custodes.")
    )
}
