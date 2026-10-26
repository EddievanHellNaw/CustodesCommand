package com.example.custodescommand.core.domain.model

/** Roster editing is allowed before these checks pass. A result is an actionable preflight, not a game judge. */
enum class PreflightSeverity { ERROR, WARNING }
data class PreflightIssue(val severity: PreflightSeverity, val message: String)

data class UnitQuotaInfo(val unitId: String, val keywords: Set<String>)

data class ArmyLimits(val dp: Int, val enhancements: Int, val copies: Int) {
    companion object {
        fun fromPoints(pointsLimit: Int): ArmyLimits? = when (pointsLimit) {
            1000 -> ArmyLimits(dp = 2, enhancements = 2, copies = 2)
            2000 -> ArmyLimits(dp = 3, enhancements = 4, copies = 3)
            else -> null
        }
    }
}

object RosterPreflight {
    fun check(
        roster: Roster,
        pointsTotal: Int?,
        warlord: RosterWarlord?,
        selectedDpCosts: List<Int>,
        enhancementCount: Int,
        unitQuotas: List<UnitQuotaInfo>,
        detachmentCount: Int,
        warlordEligible: Boolean? = null
    ): List<PreflightIssue> {
        val issues = mutableListOf<PreflightIssue>()
        val limits = ArmyLimits.fromPoints(roster.pointsLimit)
        if (roster.units.isEmpty()) issues += PreflightIssue(PreflightSeverity.ERROR, "The roster has no units.")
        if (warlord == null) issues += PreflightIssue(PreflightSeverity.ERROR, "Select a Warlord.")
        else if (roster.units.none { it.instanceId == warlord.rosterUnitInstanceId && warlord.modelIndex in 1..it.modelCount })
            issues += PreflightIssue(PreflightSeverity.ERROR, "Warlord reference is not valid for the current roster.")
        if (warlord != null && warlordEligible == false) issues += PreflightIssue(
            PreflightSeverity.ERROR,
            "Selected Warlord is no longer eligible. Check its faction, selected detachments or mandatory-Warlord rules.")
        if (warlord != null && warlordEligible == null) issues += PreflightIssue(
            PreflightSeverity.WARNING, "Warlord eligibility has not been fully verified.")
        if (roster.units.any { it.unitId == "trajann" } &&
            roster.units.firstOrNull { it.instanceId == warlord?.rosterUnitInstanceId }?.unitId != "trajann")
            issues += PreflightIssue(PreflightSeverity.ERROR, "Trajann Valoris must be the Warlord if fielded.")
        if (pointsTotal == null) issues += PreflightIssue(PreflightSeverity.WARNING, "Points data is incomplete.")
        else if (pointsTotal > roster.pointsLimit)
            issues += PreflightIssue(PreflightSeverity.ERROR, "Army exceeds the points limit by ${pointsTotal-roster.pointsLimit}.")
        if (detachmentCount == 0) issues += PreflightIssue(PreflightSeverity.ERROR, "Select at least one detachment.")
        if (selectedDpCosts.size != detachmentCount) issues += PreflightIssue(
            PreflightSeverity.WARNING, "Some selected detachment DP costs have not been loaded.")
        if (limits != null) {
            val dpUsed = selectedDpCosts.sum()
            // Explicit 11e exception: Incursion may take one 3DP detachment as its only detachment.
            val specialIncursion = roster.pointsLimit == 1000 && detachmentCount == 1 &&
                selectedDpCosts.singleOrNull() == 3
            if (dpUsed > limits.dp && !specialIncursion)
                issues += PreflightIssue(PreflightSeverity.ERROR, "Uses $dpUsed DP; maximum ${limits.dp} DP.")
            if (enhancementCount > limits.enhancements)
                issues += PreflightIssue(PreflightSeverity.ERROR, "Too many enhancements for this battle size.")
            roster.units.groupBy { it.unitId }.forEach { (id, instances) ->
                val keywords = unitQuotas.firstOrNull { it.unitId == id }?.keywords
                    ?.map(String::uppercase)?.toSet()
                if (keywords.isNullOrEmpty()) {
                    issues += PreflightIssue(PreflightSeverity.WARNING, "Unit limit unknown for $id.")
                    return@forEach
                }
                val cap = if ("EPIC HERO" in keywords) 1 else if (
                    "BATTLELINE" in keywords || "DEDICATED TRANSPORT" in keywords
                ) limits.copies * 2 else limits.copies
                if (instances.size > cap) issues += PreflightIssue(PreflightSeverity.ERROR,
                    "${instances.size} copies of $id exceed the unit limit ($cap).")
            }
        } else {
            issues += PreflightIssue(PreflightSeverity.WARNING,
                "Automatic DP and copy limits support 1,000- and 2,000-point battle sizes only.")
        }
        issues += PreflightIssue(PreflightSeverity.WARNING,
            "Leader/support attachments, force dispositions, equipment eligibility, and unit-specific restrictions still require checking.")
        return issues.distinct()
    }
}
