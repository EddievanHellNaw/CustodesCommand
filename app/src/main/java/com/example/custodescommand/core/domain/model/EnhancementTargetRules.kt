package com.example.custodescommand.core.domain.model

/** Eligibility is evaluated against the model/unit printed requirement, not display names. */
enum class TargetVerdict { ELIGIBLE, INELIGIBLE, UNVERIFIED }
data class TargetDecision(val verdict: TargetVerdict, val reason: String)
data class EnhancementSpec(
    val detachmentId: String,
    val name: String,
    /** Required KEYWORDS on the TARGET; values are joined with AND. */
    val required: Set<String> = emptySet(),
    /** At least one of these target keywords when nonempty. */
    val anyOf: Set<String> = emptySet(),
    val excluded: Set<String> = emptySet(),
    val onlyUnitId: String? = null,
    val upgrade: Boolean = false,
    val oncePerArmy: Boolean = false
)

/**
 * October 2026 11e Custodes enhancement target restrictions, keyed by detachment+name.
 * Upgrades are unit targets, ordinary enhancements require a non-Epic Hero CHARACTER model.
 * Status UNVERIFIED when a datasheet lacks keyword data; never silently permit it.
 */
object EnhancementTargetRules {
    private fun spec(det: String, name: String, required: String = "ADEPTUS CUSTODES",
                     any: String = "", excluded: String = "", id: String? = null,
                     upgrade: Boolean = false, once: Boolean = false) =
        EnhancementSpec(det, name, required.split('|').filter { it.isNotBlank() }.toSet(),
            any.split('|').filter { it.isNotBlank() }.toSet(),
            excluded.split('|').filter { it.isNotBlank() }.toSet(), id, upgrade, once)

    val all = listOf(
        spec("aquilan-shield", "Not a Shell Wasted", "ADEPTUS CUSTODES|INFANTRY", excluded = "EPIC HERO",),
        spec("aquilan-shield", "Pareldor's Caducatrix", excluded = "EPIC HERO",),
        spec("auric-champions", "Inspirational Exemplar", "ADEPTUS CUSTODES|INFANTRY", excluded = "EPIC HERO",),
        spec("auric-champions", "Shroud of the Hidden Blade", excluded = "EPIC HERO",),
        spec("auric-champions", "Superior Creation", "ADEPTUS CUSTODES|INFANTRY", excluded = "EPIC HERO",),
        spec("dread-host", "Auric Exemplar", excluded = "EPIC HERO",),
        spec("dread-host", "Flawless Bladework", excluded = "EPIC HERO",),
        spec("emissaries-imperatus", "Auriferous Orb", excluded = "EPIC HERO",),
        spec("emissaries-imperatus", "Edge of the Blade", excluded = "EPIC HERO",),
        spec("emperors-chosen", "From the Hall of Armouries", excluded = "EPIC HERO",),
        spec("emperors-chosen", "Radiant Mantle", "ADEPTUS CUSTODES|INFANTRY", excluded = "EPIC HERO",),
        spec("grav-assault", "Anti-gravitic Mobility", "GRAV-ASSAULT",excluded = "EPIC HERO", upgrade = true),
        spec("grav-assault", "Combat Deployment", "GRAV-ASSAULT|TRANSPORT",excluded = "EPIC HERO", upgrade = true),
        spec("guardians-throne", "Bane of Abominations", excluded = "EPIC HERO",),
        spec("guardians-throne", "Castellan's Mark" ,excluded = "EPIC HERO",),
        spec("guardians-throne", "Eagle's Eye", excluded = "EPIC HERO",),
        spec("guardians-throne", "Emperor's Light",excluded = "EPIC HERO",),
        spec("honoured-companions", "Arae-Shrike", "ADEPTUS CUSTODES|INFANTRY", excluded = "EPIC HERO",),
        spec("honoured-companions", "Celeritous Sentries", "TRUSTED SENTINEL", excluded = "EPIC HERO",upgrade = true),
        spec("lions", "Leonine Ferocity", "", excluded = "EPIC HERO",id = "shield-captain-allarus"),
        spec("lions", "Lightning Descent", "",excluded = "EPIC HERO", id = "shield-captain-allarus"),
        spec("moritoi", "Augury Uplink", "ADEPTUS CUSTODES|DREADNOUGHT", excluded = "EPIC HERO",upgrade = true, once = true),
        spec("moritoi", "Memento Moritoi", "ADEPTUS CUSTODES|DREADNOUGHT",excluded = "EPIC HERO", upgrade = true, once = true),
        spec("null-maiden", "Huntress' Eye", "ANATHEMA PSYKANA",excluded = "EPIC HERO",),
        spec("null-maiden", "Oblivion Knight", "ANATHEMA PSYKANA",excluded = "EPIC HERO",),
        spec("shadowkeepers", "Genalchemic Warding",excluded = "EPIC HERO",),
        spec("shadowkeepers", "Unstoppable Destroyer", "ADEPTUS CUSTODES|INFANTRY",excluded = "EPIC HERO",),
        spec("solar-watch", "Auric Eagle", "ADEPTUS CUSTODES", any = "INFANTRY|MOUNTED", excluded = "TERMINATOR|EPIC HERO", upgrade = true),
        spec("solar-watch", "Sally Forth", "ADEPTUS CUSTODES|SHIELD-CAPTAIN",excluded = "EPIC HERO",)
    )

    private fun key(name: String): String = name.substringBefore('(')
        .lowercase().replace("’", "'").replace(Regex("[^a-z0-9]"), "")

    fun lookup(detachmentId: String, enhancementName: String): EnhancementSpec? =
        all.firstOrNull { it.detachmentId == detachmentId && key(it.name) == key(enhancementName) }

    /** keywords must include Faction Keywords, e.g. ADEPTUS CUSTODES. */
    fun evaluate(spec: EnhancementSpec?, unitId: String, keywords: Set<String>,
                 currentlyAttached: Set<String> = emptySet(),
                 occupiedInstances: Set<String> = emptySet(),
                 targetInstanceId: String = ""): TargetDecision {
        if (spec == null) return TargetDecision(TargetVerdict.UNVERIFIED, "Enhancement target rule has not been verified.")
        if (targetInstanceId.isNotBlank() && currentlyAttached.any { it in occupiedInstances })
            return TargetDecision(TargetVerdict.INELIGIBLE, "This attached unit already has an enhancement.")
        if (spec.onlyUnitId != null && unitId != spec.onlyUnitId)
            return TargetDecision(TargetVerdict.INELIGIBLE, "Only ${spec.onlyUnitId} can receive this enhancement.")
        if (keywords.isEmpty()) return TargetDecision(TargetVerdict.UNVERIFIED, "This unit has no verified keywords.")
        val k = keywords.map { it.uppercase().replace('_','-').trim() }.toSet()
        if (spec.onlyUnitId == null && !k.containsAll(spec.required))
            return TargetDecision(TargetVerdict.INELIGIBLE, "Requires: ${spec.required.joinToString(" + ")}")
        if (spec.anyOf.isNotEmpty() && spec.anyOf.none { it in k })
            return TargetDecision(TargetVerdict.INELIGIBLE, "Requires one of: ${spec.anyOf.joinToString(", ")}")
        if (spec.excluded.any { it in k })
            return TargetDecision(TargetVerdict.INELIGIBLE, "Excluded keyword: ${spec.excluded.joinToString(", ")}")
        if (!spec.upgrade && "CHARACTER" !in k)
            return TargetDecision(TargetVerdict.INELIGIBLE, "Standard enhancements require a Character unit.")
        if (!spec.upgrade && "EPIC HERO" in k)
            return TargetDecision(TargetVerdict.INELIGIBLE, "Epic Heroes cannot receive enhancements.")
        return TargetDecision(TargetVerdict.ELIGIBLE, "Eligible according to its datasheet keywords and enhancement restriction.")
    }
}
