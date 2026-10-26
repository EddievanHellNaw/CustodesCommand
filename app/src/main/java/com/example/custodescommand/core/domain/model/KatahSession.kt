package com.example.custodescommand.core.domain.model

/** Current 11th edition timings; concise reminders, not rules replacements. */
enum class MartialKatah(
    val displayName: String,
    val whenToUse: String,
    val reminder: String
) {
    CONSERVAI("Conservai", "Your Command phase", "Until end of turn: action eligibility is preserved in combat/while Battle-shocked, and an action doesn't stop the unit shooting."),
    CALISTUS("Calistus", "Your Movement phase, when selected to move", "The unit can move through models during its Normal, Advance or Fall Back move."),
    SALVUS("Salvus", "Your Shooting phase, when selected to shoot", "Ignore modifiers to the unit's BS, Hit rolls and Wound rolls."),
    DACATARAI("Dacatarai", "Start of a Fight phase", "Melee attacks against units other than Monsters/Vehicles can re-roll Hit rolls of 1."),
    KAPTARIS("Kaptaris", "Start of a Fight phase", "Enemy melee attacks targeting this unit suffer -1 to Hit rolls."),
    RENDAX("Rendax", "Fight phase, when selected to fight", "The unit's melee attacks gain Lethal Hits against Monster/Vehicle targets.")
}

data class KatahSession(
    val readied: Boolean = false,
    val used: List<MartialKatah> = emptyList()
) {
    fun ready(): KatahSession = copy(readied = true)
    fun use(katah: MartialKatah): KatahSession {
        require(readied) { "Only a readied unit can use a ka'tah." }
        return copy(readied = false, used = used + katah)
    }
    /** At the start of your Command phase, not automatically on app startup. */
    fun newCommandPhase(): KatahSession = KatahSession(readied = true)
}

/** Saver-friendly compact format; unit IDs are handled separately by the UI. */
object KatahSessionCodec {
    fun encode(value: KatahSession): String =
        (if (value.readied) "R" else "N") + ":" + value.used.joinToString(",") { it.name }

    fun decode(raw: String?): KatahSession {
        if (raw.isNullOrBlank()) return KatahSession()
        val chunks = raw.split(":", limit = 2)
        val used = chunks.getOrNull(1).orEmpty().split(",").mapNotNull { name ->
            MartialKatah.entries.firstOrNull { it.name == name }
        }
        return KatahSession(readied = chunks.firstOrNull() == "R", used = used)
    }
}
