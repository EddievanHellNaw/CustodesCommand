package com.example.custodescommand.core.domain.model

/** Selected source-checked 11th edition stratagem reminders, not verbatim rule text. */
object StratagemQuickEffects {
    fun summary(name: String): String? = when (name.trim().lowercase()) {
        "grim responsibility" -> "Fight phase: give one Custodes Infantry unit Lethal Hits against Characters and Monsters for its melee attacks."
        "no escape" -> "Enemy Movement: a qualifying nearby unengaged Custodes Infantry unit can declare a charge against enemy units that Fell Back this phase."
        "indomitable guardians" -> "Enemy Fight phase: after an enemy fights, an eligible Custodes unit on an objective gains Fights First and must be selected to fight next."
        "rapid reactions" -> "Enemy Movement: Custodes Infantry formerly engaged with a unit that Fell Back can shoot that unit when its Fall Back ends."
        "gilded champion" -> "Any phase: one Custodes Character model can reuse a once-per-battle-per-unit datasheet ability in a later phase (restricted to one use of this stratagem per model per battle)."
        "impenetrable bastion" -> "End of your Movement phase: an eligible Custodes unit can secure an objective it controls."
        else -> null
    }
}
