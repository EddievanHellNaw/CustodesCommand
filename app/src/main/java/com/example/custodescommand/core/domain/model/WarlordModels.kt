package com.example.custodescommand.core.domain.model

/** A chosen individual model within a saved roster unit. */
data class RosterWarlord(
    val rosterId: String,
    val rosterUnitInstanceId: String,
    val modelIndex: Int
)

data class WarlordCandidate(
    val instanceId: String,
    val unitId: String,
    val unitName: String,
    val modelCount: Int,
    val eligible: Boolean,
    val restriction: String? = null,
    val keywords: Set<String> = emptySet()
)

/**
 * 11e character identities verified against the current Custodes reference.
 * This list is a fallback for INCOMPLETE imported keywords, not a replacement
 * for the full datasheet keyword catalogue. No non-Character is promoted.
 * Keep it versioned as the codex changes.
 */
object CustodesCharacterIndex {
    val verifiedCharacters = setOf(
        "blade-champion", "shield-captain", "shield-captain-allarus",
        "shield-captain-jetbike", "trajann", "knight-centura"
    )
}

object WarlordRules {
    fun candidate(
        instanceId: String,
        unitId: String,
        name: String,
        modelCount: Int,
        keywords: Collection<String>,
        selectedDetachments: Set<String>,
        isSourceVerified: Boolean = true
    ): WarlordCandidate {
        val terms = keywords.map { it.trim().uppercase() }.toSet()
        val verifiedCharacter = unitId in CustodesCharacterIndex.verifiedCharacters
        val isCharacter = "CHARACTER" in terms || verifiedCharacter
        val isNullSister = unitId == "knight-centura" || "ANATHEMA PSYKANA" in terms
        val hasFaction = "ADEPTUS CUSTODES" in terms ||
            (verifiedCharacter && !isNullSister)
        val nullMaiden = selectedDetachments.any { it.equals("null-maiden", true) ||
            it.equals("null-maiden-vigil", true) }
        val exception = nullMaiden && isNullSister && isCharacter
        val restriction = when {
            !isCharacter && !isSourceVerified -> "Character keyword not verified for this datasheet."
            !isCharacter -> "Only CHARACTER models can be selected."
            isNullSister && !exception -> "Anathema Psykana Characters require Null Maiden Vigil."
            !hasFaction && !exception -> "Selected Character lacks the required faction eligibility."
            else -> null
        }
        return WarlordCandidate(instanceId, unitId, name, modelCount,
            eligible = restriction == null, restriction = restriction,
            keywords = if (isCharacter) terms + "CHARACTER" else terms)
    }

    fun validate(roster: Roster, candidate: WarlordCandidate, modelIndex: Int): List<String> {
        val errors = mutableListOf<String>()
        if (roster.units.none { it.instanceId == candidate.instanceId && it.unitId == candidate.unitId })
            errors += "Warlord selection is not part of this roster."
        if (modelIndex !in 1..candidate.modelCount)
            errors += "Choose a model that exists in the chosen unit."
        if (!candidate.eligible) errors += candidate.restriction ?: "Ineligible Warlord."
        if (roster.units.any { it.unitId == "trajann" } && candidate.unitId != "trajann")
            errors += "Trajann Valoris must be your Warlord when included in the army."
        return errors
    }
}
