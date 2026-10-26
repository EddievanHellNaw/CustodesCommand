package com.example.custodescommand.core.domain.model

/** One active game per saved roster; this is NOT the roster itself. */
data class BattleTracker30(
    val round: Int = 1,
    val cp: Int = 0,
    val coreCpGained: List<Int> = List(5) { 0 },
    val bonusCpGained: List<Int> = List(5) { 0 },
    val primary: List<Int> = List(5) { 0 },
    val secondary: List<Int> = List(5) { 0 },
    val endBattlePrimary: Int = 0,
    val endBattleSecondary: Int = 0,
    val battleReady: Boolean = false,
    val ownDisposition: String = "",
    val opponentDisposition: String = "",
    val primaryMission: String = "",
    val secondaryMode: String = "Tactical",
    val activeSecondaries: List<String> = emptyList(),
    val notes: String = "",
    // Added in Lesson 31. Default values preserve all Lesson 30 sessions.
    val secondaryDeck: List<String> = emptyList(),
    val discardedSecondaries: List<String> = emptyList(),
    val tacticalLastDrawRound: Int = 0
) {
    val primaryVp: Int get() = primary.sum() + endBattlePrimary
    val secondaryVp: Int get() = secondary.sum() + endBattleSecondary
    val totalVp: Int get() = primaryVp + secondaryVp + if (battleReady) 10 else 0
    val roundIndex: Int get() = round.coerceIn(1, 5) - 1

    fun adjustCp(delta: Int) = copy(cp = (cp + delta).coerceAtLeast(0))

    /** Both players gain Core CP during EACH player's Command phase. */
    fun gainCoreCp(): BattleTracker30 {
        val count = coreCpGained[roundIndex]
        if (count >= 2) return this
        return copy(cp = cp + 1, coreCpGained = coreCpGained.changed(roundIndex, count + 1))
    }

    /** Event Companion limit: at most 1 non-Core CP gained per battle round. */
    fun gainBonusCp(): BattleTracker30 {
        val count = bonusCpGained[roundIndex]
        if (count >= 1) return this
        return copy(cp = cp + 1, bonusCpGained = bonusCpGained.changed(roundIndex, count + 1))
    }

    fun changeRound(delta: Int) = copy(round = (round + delta).coerceIn(1, 5))

    fun score(primaryScore: Boolean, delta: Int, atBattleEnd: Boolean = false): BattleTracker30 {
        val total = if (primaryScore) primaryVp else secondaryVp
        val currentList = if (primaryScore) primary else secondary
        val end = if (primaryScore) endBattlePrimary else endBattleSecondary
        val current = if (atBattleEnd) end else currentList[roundIndex]
        val perRoundMax = if (atBattleEnd) 45 else 15
        val requested = (current + delta).coerceIn(0, perRoundMax)
        val capped = requested.coerceAtMost((45 - (total - current)).coerceAtLeast(0))
        return when {
            primaryScore && atBattleEnd -> copy(endBattlePrimary = capped)
            !primaryScore && atBattleEnd -> copy(endBattleSecondary = capped)
            primaryScore -> copy(primary = primary.changed(roundIndex, capped))
            else -> copy(secondary = secondary.changed(roundIndex, capped))
        }
    }

    /** Core functionality is deliberately manual: spending is a separate confirmed action. */
    fun spendCp(cost: Int): BattleTracker30 =
        if (cost < 0 || cp < cost) this else copy(cp = cp - cost)

    /** Dispositions determine YOUR primary (the opponent receives their own primary). */
    fun setDispositions(own: String, opponent: String): BattleTracker30 = copy(
        ownDisposition = own,
        opponentDisposition = opponent,
        primaryMission = ChapterApprovedMissions31.primaryFor(own, opponent).orEmpty()
    )

    fun setSecondaryMode(mode: String): BattleTracker30 {
        if (mode !in listOf("Tactical", "Fixed") || mode == secondaryMode) return this
        return copy(secondaryMode = mode, activeSecondaries = emptyList(),
            secondaryDeck = emptyList(), discardedSecondaries = emptyList(),
            tacticalLastDrawRound = 0)
    }

    /** Fixed: exactly two choices, from only the four fixed-eligible missions. */
    fun toggleFixedSecondary(name: String): BattleTracker30 {
        if (secondaryMode != "Fixed" || name !in ChapterApprovedMissions31.fixedNames) return this
        if (name in activeSecondaries) return copy(activeSecondaries = activeSecondaries - name)
        return if (activeSecondaries.size < 2) copy(activeSecondaries = activeSecondaries + name) else this
    }

    /** Tactical: draw TWO NEW cards in each of YOUR Command phases.
     *  Previously drawn, still-active cards remain active and do not go back into the deck.
     */
    fun drawTactical(random: kotlin.random.Random = kotlin.random.Random.Default): BattleTracker30 {
        if (secondaryMode != "Tactical" || tacticalLastDrawRound == round) return this
        val available = if (secondaryDeck.isNotEmpty()) secondaryDeck
            else secondaryMissionNames.filterNot {
                it in activeSecondaries || it in discardedSecondaries
            }.shuffled(random)
        val drawn = available.take(2)
        if (drawn.isEmpty()) return this
        return copy(
            activeSecondaries = activeSecondaries + drawn,
            secondaryDeck = available.drop(drawn.size),
            tacticalLastDrawRound = round
        )
    }

    /** Score VP separately after checking objective conditions; then archive the card. */
    fun archiveTacticalSecondary(name: String): BattleTracker30 {
        if (secondaryMode != "Tactical" || name !in activeSecondaries) return this
        return copy(activeSecondaries = activeSecondaries - name,
            discardedSecondaries = discardedSecondaries + name)
    }

    fun toggleSecondary(name: String): BattleTracker30 {
        if (name.isBlank()) return this
        val next = if (name in activeSecondaries) activeSecondaries - name
                   else activeSecondaries + name
        return copy(activeSecondaries = next)
    }

    companion object {
        val forceDispositions = listOf(
            "Take and Hold", "Disruption", "Purge the Foe", "Priority Assets", "Reconnaissance"
        )
        val secondaryMissionNames = listOf(
            "A Grievous Blow", "A Tempting Target", "Assassination", "Beacon",
            "Behind Enemy Lines", "Bring It Down", "Burden of Trust", "Centre Ground",
            "Cleanse", "Defend Stronghold", "Display of Might", "Engage on All Fronts",
            "Forward Position", "No Prisoners", "Outflank", "Overwhelming Force",
            "Plunder", "Secure No Man's Land"
        )
    }
}

private fun List<Int>.changed(index: Int, value: Int) = toMutableList().also { it[index] = value }
