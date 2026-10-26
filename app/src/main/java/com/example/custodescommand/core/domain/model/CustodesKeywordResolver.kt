package com.example.custodescommand.core.domain.model

/**
 * Source-audited 11th-edition keywords for CURRENT Custodes catalogue IDs.
 * Does not grant ADEPTUS CUSTODES to Sisters of Silence.
 * All keys are the stable IDs stored by Custodes Command.
 * Unknown/Legends IDs keep their existing reference keywords without invented additions.
 */
object CustodesKeywordResolver {
    private val verified: Map<String, Set<String>> = mapOf(
        "allarus" to setOf("ADEPTUS CUSTODES", "IMPERIUM", "INFANTRY", "TERMINATOR"),
        "aquilon-gauntlets" to setOf("ADEPTUS CUSTODES", "IMPERIUM", "INFANTRY", "TERMINATOR"),
        "aquilon-talons" to setOf("ADEPTUS CUSTODES", "IMPERIUM", "INFANTRY", "TERMINATOR"),
        "ares-gunship" to setOf("ADEPTUS CUSTODES", "AIRCRAFT", "FLY", "IMPERIUM", "VEHICLE"),
        "blade-champion" to setOf("ADEPTUS CUSTODES", "CHARACTER", "IMPERIUM", "INFANTRY"),
        "caladius-annihilator" to setOf("ADEPTUS CUSTODES", "CALADIUS", "FLY", "FRAME", "GRAV-ASSAULT", "IMPERIUM", "VEHICLE"),
        "caladius" to setOf("ADEPTUS CUSTODES", "CALADIUS", "FLY", "FRAME", "GRAV-ASSAULT", "IMPERIUM", "VEHICLE"),
        "achillus" to setOf("ADEPTUS CUSTODES", "DREADNOUGHT", "IMPERIUM", "VEHICLE", "WALKER"),
        "galatus" to setOf("ADEPTUS CUSTODES", "DREADNOUGHT", "IMPERIUM", "VEHICLE", "WALKER"),
        "coronus" to setOf("ADEPTUS CUSTODES", "FLY", "FRAME", "GRAV-ASSAULT", "IMPERIUM", "TRANSPORT", "VEHICLE"),
        "guard" to setOf("ADEPTUS CUSTODES", "BATTLELINE", "IMPERIUM", "INFANTRY", "TRUSTED SENTINEL"),
        "wardens" to setOf("ADEPTUS CUSTODES", "IMPERIUM", "INFANTRY", "TRUSTED SENTINEL"),
        "gyrfalcon" to setOf("ADEPTUS CUSTODES", "FLY", "IMPERIUM", "MOUNTED"),
        "orion-dropship" to setOf("ADEPTUS CUSTODES", "FLY", "IMPERIUM", "TRANSPORT", "VEHICLE"),
        "pallas" to setOf("ADEPTUS CUSTODES", "FLY", "FRAME", "GRAV-ASSAULT", "IMPERIUM", "VEHICLE"),
        "sentinel" to setOf("ADEPTUS CUSTODES", "BATTLELINE", "IMPERIUM", "INFANTRY", "TRUSTED SENTINEL"),
        "shield-captain" to setOf("ADEPTUS CUSTODES", "CHARACTER", "IMPERIUM", "INFANTRY", "SHIELD-CAPTAIN"),
        "shield-captain-allarus" to setOf("ADEPTUS CUSTODES", "CHARACTER", "IMPERIUM", "INFANTRY", "SHIELD-CAPTAIN", "TERMINATOR"),
        "shield-captain-jetbike" to setOf("ADEPTUS CUSTODES", "CHARACTER", "FLY", "IMPERIUM", "MOUNTED", "SHIELD-CAPTAIN"),
        "telemon" to setOf("ADEPTUS CUSTODES", "DREADNOUGHT", "IMPERIUM", "VEHICLE", "WALKER"),
        "trajann" to setOf("ADEPTUS CUSTODES", "CHARACTER", "EPIC HERO", "IMPERIUM", "INFANTRY"),
        "venatari-kinetic" to setOf("ADEPTUS CUSTODES", "EXPLOSIVES", "FLY", "IMPERIUM", "INFANTRY", "JUMP PACK"),
        "venatari-lances" to setOf("ADEPTUS CUSTODES", "EXPLOSIVES", "FLY", "IMPERIUM", "INFANTRY", "JUMP PACK"),
        "vertus" to setOf("ADEPTUS CUSTODES", "FLY", "IMPERIUM", "MOUNTED"),
        "rhino" to setOf("ANATHEMA PSYKANA", "DEDICATED TRANSPORT", "FRAME", "IMPERIUM", "SMOKE", "TRANSPORT", "VEHICLE"),
        "knight-centura" to setOf("ANATHEMA PSYKANA", "CHARACTER", "IMPERIUM", "INFANTRY"),
        "prosecutor" to setOf("ANATHEMA PSYKANA", "IMPERIUM", "INFANTRY"),
        "vigilator" to setOf("ANATHEMA PSYKANA", "IMPERIUM", "INFANTRY"),
        "witchseeker" to setOf("ANATHEMA PSYKANA", "IMPERIUM", "INFANTRY")
    )

    /** Canonicalize formatting so DB, UI and domain checks agree. */
    fun normalize(keyword: String): String = keyword.uppercase()
        .replace("_", "-")
        .replace(Regex("\\s+"), " ").trim()

    fun forUnit(unitId: String, raw: Collection<String>): Set<String> =
        (verified[unitId] ?: raw.toSet()).map(::normalize).toSet()

    fun auditedIds(): Set<String> = verified.keys
}
