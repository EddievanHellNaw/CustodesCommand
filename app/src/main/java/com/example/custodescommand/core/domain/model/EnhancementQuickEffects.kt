package com.example.custodescommand.core.domain.model

/** Nonverbatim but mechanically detailed 11th-edition enhancement reminders. */
data class EnhancementEffectReminder(val timing: String, val eligibility: String, val effect: String)

object EnhancementQuickEffects {
    private fun key(name: String): String = name.substringBefore("(")
        .lowercase().replace("’", "'").replace(Regex("[^a-z0-9]"), "")
    private val all: Map<Pair<String, String>, EnhancementEffectReminder> = mapOf(
        ("aquilan-shield" to "notashellwasted") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES INFANTRY Character model", "The bearer’s unit increases the Attacks characteristic of its ranged weapons by 1."),
        ("aquilan-shield" to "pareldorscaducatrix") to EnhancementEffectReminder("At the start of any phase (once per battle per army)", "ADEPTUS CUSTODES Character model", "Heal D3+3 wounds on the bearer. Usable once per battle for the army."),
        ("auric-champions" to "inspirationalexemplar") to EnhancementEffectReminder("At the start of any phase (once per battle round per army)", "ADEPTUS CUSTODES INFANTRY Character model", "Choose a friendly Battle-shocked Custodes unit within 9 inches; it immediately ceases to be Battle-shocked. Once per battle round for the army."),
        ("auric-champions" to "shroudofthehiddenblade") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES Character model", "Bearer gains Stealth and Lone Operative."),
        ("auric-champions" to "superiorcreation") to EnhancementEffectReminder("At the end of the phase in which bearer is destroyed", "ADEPTUS CUSTODES INFANTRY Character model", "Once per battle for the army, roll a D6 after the bearer is destroyed; on 2+, return it as near as possible to its destruction position, unengaged, with 3 wounds."),
        ("dread-host" to "auricexemplar") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES Character model", "Bearer’s melee attacks gain Cleave 1."),
        ("dread-host" to "flawlessbladework") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES Character model", "Bearer’s melee attacks gain Sustained Hits 1."),
        ("emissaries-imperatus" to "auriferousorb") to EnhancementEffectReminder("When the bearer shoots; secondary effect after it has shot", "ADEPTUS CUSTODES Character model", "Grants a 12-inch ranged weapon: 3 attacks, BS 2+, Strength 1, AP 0, Damage 1; Anti non-Monster/Vehicle 2+, Devastating Wounds and Blinding Light. After shooting, select a unit hit by the orb: its attacks suffer -1 to Hit until your next turn."),
        ("emissaries-imperatus" to "edgeoftheblade") to EnhancementEffectReminder("In the turn the bearer’s unit made a Charge move", "ADEPTUS CUSTODES Character model", "After the bearer’s unit charges, the bearer’s attacks may re-roll Hit rolls of 1 and Wound rolls of 1."),
        ("emperors-chosen" to "fromthehallofarmouries") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES Character model", "Bearer’s melee attacks gain Devastating Wounds."),
        ("emperors-chosen" to "radiantmantle") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES INFANTRY Character model", "Attacks targeting the bearer’s unit suffer -1 to Hit rolls."),
        ("grav-assault" to "antigraviticmobility") to EnhancementEffectReminder("When upgraded unit Falls Back", "GRAV-ASSAULT unit (UPGRADE)", "Falling Back does not make this unit ineligible to shoot."),
        ("grav-assault" to "combatdeployment") to EnhancementEffectReminder("When a friendly Custodes unit disembarks from bearer", "GRAV-ASSAULT TRANSPORT model (UPGRADE)", "When a Custodes unit disembarks from this transport, that unit can re-roll Charge rolls and cannot be targeted by enemy Snap Shooting until the turn ends."),
        ("guardians-throne" to "baneofabominations") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES Character model", "Bearer gains +1 to Wound with attacks against Character, Monster or Vehicle targets."),
        ("guardians-throne" to "castellansmark") to EnhancementEffectReminder("After both armies have deployed", "ADEPTUS CUSTODES Character model", "After armies deploy, redeploy up to three friendly Custodes units; those units may go into Strategic Reserves despite the usual reserve cap."),
        ("guardians-throne" to "eagleseye") to EnhancementEffectReminder("Passive +1 W; optional activation when attacks are allocated (once per battle per army)", "ADEPTUS CUSTODES Character model", "Bearer gains +1 Wound. Once per battle for the army, when an attack is allocated to the bearer, it may gain a 3+ invulnerable save."),
        ("guardians-throne" to "emperorslight") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES Character model", "Bearer gains an extra-attacks melee weapon: 3 attacks, WS 2+, Strength 5, AP -2, Damage 2."),
        ("honoured-companions" to "araeshrike") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES INFANTRY Character model", "Enemy units making Ingress moves cannot be set up within 12 inches of the bearer."),
        ("honoured-companions" to "celeritoussentries") to EnhancementEffectReminder("When targeting the unit with Heroic Intervention (once per phase per unit)", "TRUSTED SENTINEL unit (UPGRADE)", "Once per phase per unit, this unit can use Heroic Intervention despite other uses that phase; this use costs 1 fewer CP and does not limit other units’ uses."),
        ("lions" to "leonineferocity") to EnhancementEffectReminder("When using Rapid Ingress on bearer’s unit (once per phase per army)", "SHIELD-CAPTAIN IN ALLARUS TERMINATOR ARMOUR model", "Once per phase for the army, Rapid Ingress may target this bearer’s unit even if used elsewhere in that phase, costs 1 fewer CP, and does not block use on other units."),
        ("lions" to "lightningdescent") to EnhancementEffectReminder("Your first Movement phase", "SHIELD-CAPTAIN IN ALLARUS TERMINATOR ARMOUR model", "The bearer’s unit may make an Ingress move during your first Movement phase."),
        ("moritoi" to "auguryuplink") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES DREADNOUGHT model only; UPGRADE; one per army", "Upgraded Dreadnought model gains Feel No Pain 5+."),
        ("moritoi" to "mementomoritoi") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES DREADNOUGHT model only; UPGRADE; one per army", "Increase the upgraded Dreadnought’s melee weapon Attacks, Strength and Damage by 1 each."),
        ("null-maiden" to "huntresseye") to EnhancementEffectReminder("Your Movement phase", "ANATHEMA PSYKANA Character model", "Choose a visible enemy within 12 inches of the bearer; it must make a Battle-shock roll with -1."),
        ("null-maiden" to "oblivionknight") to EnhancementEffectReminder("Passive / always active", "ANATHEMA PSYKANA Character model", "The bearer’s unit gains +1 to Hit; against Psykers or Battle-shocked units it gains +1 to Hit and +1 to Wound."),
        ("shadowkeepers" to "genalchemicwarding") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES Character model", "Bearer gains Feel No Pain 5+."),
        ("shadowkeepers" to "unstoppabledestroyer") to EnhancementEffectReminder("When bearer’s unit Piles In or Consolidates", "ADEPTUS CUSTODES INFANTRY Character model", "When bearer’s unit Piles In or Consolidates, move up to 4 inches; for Consolidation it may select any mode without satisfying that mode’s usual before-move restriction."),
        ("solar-watch" to "auriceagle") to EnhancementEffectReminder("Passive / always active", "ADEPTUS CUSTODES INFANTRY or MOUNTED unit, excluding TERMINATOR; UPGRADE", "This unit adds 1 to Advance and Charge rolls."),
        ("solar-watch" to "sallyforth") to EnhancementEffectReminder("Start of your Charge phase", "ADEPTUS CUSTODES SHIELD-CAPTAIN Character model", "Select a friendly Custodes Infantry unit within 6 inches of bearer. If that unit Advanced this turn, it may nevertheless declare a charge.")
    )

    fun entry(detachmentId: String, name: String): EnhancementEffectReminder? =
        all[detachmentId to key(name)]

    /** Backwards-compatible with Lesson 20 EnhancementReminder. */
    fun summary(detachmentId: String, name: String): String? =
        entry(detachmentId, name)?.let { "WHEN: ${it.timing}\nEFFECT: ${it.effect}" }
}
