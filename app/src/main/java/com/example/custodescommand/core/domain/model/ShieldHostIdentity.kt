package com.example.custodescommand.core.domain.model

/**
 * 11th edition has six detachments with the Unique: Shield Host tag.
 * These are their *stable catalogue IDs*, not UI labels.
 *
 * Pure Kotlin domain logic: does not depend on Room, Compose, or drawable IDs.
 */
object ShieldHostIdentity {
    val shieldHostIds: Set<String> = setOf(
        "shadowkeepers",
        "solar-watch",
        "aquilan-shield",
        "dread-host",
        "emissaries-imperatus",
        "emperors-chosen"
    )

    /**
     * Returns exactly one selected Shield Host, or null for none / ambiguous selection.
     * Other (non-Shield Host) detachments do not affect the result.
     */
    fun forSelections(selectedDetachmentIds: Collection<String>): String? =
        selectedDetachmentIds
            .filter { it in shieldHostIds }
            .distinct()
            .singleOrNull()

    /** Only valid Shield Hosts are returned; absent keys render the default icon. */
    fun forRosters(
        selectedDetachmentIdsByRoster: Map<String, Collection<String>>
    ): Map<String, String> = buildMap {
        selectedDetachmentIdsByRoster.forEach { (rosterId, ids) ->
            forSelections(ids)?.let { put(rosterId, it) }
        }
    }
}
