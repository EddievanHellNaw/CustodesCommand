package com.example.custodescommand.feature.gamemode

import com.example.custodescommand.core.domain.model.DetachmentDetail
import com.example.custodescommand.core.domain.model.MartialKatah

/** Presentation-only detachment bonus. The roster and imported reference data stay unchanged. */
data class FavouredKatahBonus(
    val detachmentId: String,
    val detachmentName: String,
    val katah: MartialKatah,
    val additionalEffect: String
)

object FavouredKatahRules {
    // Verified 11th-edition fallbacks for old reference packs with incomplete text.
    // Prefer the selected detachment's imported favoured Ka'tah data if it is present.
    private val known = mapOf(
        "shadowkeepers" to (MartialKatah.KAPTARIS to
            "Choose one engaged enemy unit. It takes a Battle-shock test with -1 to the roll. " +
            "That same enemy unit cannot be chosen more than once per phase for this effect."),
        "solar-watch" to (MartialKatah.CALISTUS to
            "This unit gains +2\" Movement."),
        "aquilan-shield" to (MartialKatah.SALVUS to
            "This unit's ranged weapons gain +6\" Range."),
        "dread-host" to (MartialKatah.DACATARAI to
            "Enemy units engaged with this unit subtract 2\" from pile-in and consolidation moves."),
        "emissaries-imperatus" to (MartialKatah.CONSERVAI to
            "Until the end of the turn, Advancing or Falling Back does not prevent this " +
            "unit from starting an action."),
        "emperors-chosen" to (MartialKatah.RENDAX to
            "Select one engaged enemy Monster or Vehicle and roll a D6: 1-2 = 1 mortal wound; " +
            "3-5 = D3 mortal wounds; 6 = 3 mortal wounds.")
    )

    fun forDetachments(detachments: List<DetachmentDetail>): List<FavouredKatahBonus> =
        detachments.mapNotNull { selected ->
            if (!selected.summary.uniqueShieldHost) return@mapNotNull null
            val stored = selected.favouredKatah
                ?.trim()?.replace('’', '\'')?.replace(' ', '_')?.uppercase()
            val fromCatalogue = MartialKatah.entries.firstOrNull { it.name == stored }
            val fallback = known[selected.summary.id]
            val katah = fromCatalogue ?: fallback?.first ?: return@mapNotNull null
            val storedEffect = selected.favouredKatahEffect?.takeUnless { text ->
                text.isBlank() || listOf("consult", "source page", "as described")
                    .any { marker -> text.contains(marker, ignoreCase = true) }
            }
            val effect = storedEffect ?: fallback?.second ?: return@mapNotNull null
            FavouredKatahBonus(selected.summary.id, selected.summary.name, katah, effect)
        }
}
