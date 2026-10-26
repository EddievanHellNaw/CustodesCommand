package com.example.custodescommand.core.domain.model

/** A weapon that the selected physical model is expected to carry. */
data class EquippedWeapon(
    val modelIndex: Int,
    val name: String,
    val quantity: Int,
    val profile: WeaponProfile?
)

data class ConfiguredWeaponsResult(
    val weapons: List<EquippedWeapon>,
    val warnings: List<String>,
    val supported: Boolean
) {
    val complete: Boolean get() = supported && warnings.isEmpty() && weapons.all { it.profile != null }
}

private data class Grant(val weapon: String, val count: Int = 1)
private data class Replacement(val remove: List<Grant>, val add: List<Grant>)
private data class Definition(
    val defaults: List<Grant>,
    val replacements: Map<String, Replacement>
)

private fun grant(weapon: String, count: Int = 1) = Grant(weapon, count)
private fun swap(old: String, new: String) = Replacement(listOf(grant(old)), listOf(grant(new)))

/**
 * Source-scoped loadout rules, drawn from the supplied Custodes pages.
 * The reference catalogue is intentionally NOT assumed to describe equipped weapons;
 * it also contains alternatives that a model cannot use simultaneously.
 * No rule is inferred for unregistered datasheets.
 */
object ConfiguredWeaponResolver {
    private val definitions: Map<String, Definition> = mapOf(
        "shield-captain" to Definition(
            listOf(grant("Pyrithite Spear (ranged)"), grant("Pyrithite Spear (melee)")),
            mapOf(
                "praesidium-shield" to Replacement(emptyList(), emptyList()),
                "captain-paragon-shield" to Replacement(
                    listOf(grant("Pyrithite Spear (ranged)"), grant("Pyrithite Spear (melee)")),
                    listOf(grant("Eternity-pattern Paragon Blade"))
                ),
                "captain-castellan-axe" to Replacement(
                    listOf(grant("Pyrithite Spear (ranged)"), grant("Pyrithite Spear (melee)")),
                    listOf(grant("Castellan Axe (ranged)"), grant("Castellan Axe (melee)"))
                ),
                "captain-guardian-spear" to Replacement(
                    listOf(grant("Pyrithite Spear (ranged)"), grant("Pyrithite Spear (melee)")),
                    listOf(grant("Guardian Spear (ranged)"), grant("Guardian Spear (melee)"))
                )
            )
        ),
        "allarus" to Definition(
            listOf(grant("Ballistus Grenade Launcher"), grant("Guardian Spear (ranged)"), grant("Guardian Spear (melee)")),
            mapOf("castellan-axe" to Replacement(
                listOf(grant("Guardian Spear (ranged)"), grant("Guardian Spear (melee)")),
                listOf(grant("Castellan Axe (ranged)"), grant("Castellan Axe (melee)"))
            ))
        ),
        "wardens" to Definition(
            listOf(grant("Guardian Spear (ranged)"), grant("Guardian Spear (melee)")),
            mapOf("castellan-axe" to Replacement(
                listOf(grant("Guardian Spear (ranged)"), grant("Guardian Spear (melee)")),
                listOf(grant("Castellan Axe (ranged)"), grant("Castellan Axe (melee)"))
            ))
        ),
        "guard" to Definition(listOf(grant("Guardian Spear (ranged)"), grant("Guardian Spear (melee)")), emptyMap()),
        "sentinel" to Definition(listOf(grant("Sentinel Blade (ranged)"), grant("Sentinel Blade (melee)")), emptyMap()),
        "aquilon-talons" to Definition(
            listOf(grant("Lastrum Storm Bolter"), grant("Solarite Power Talon")),
            mapOf("infernus-firepike" to swap("Lastrum Storm Bolter", "Infernus Firepike"))
        ),
        "shield-captain-allarus" to Definition(
            listOf(grant("Ballistus Grenade Launcher"), grant("Guardian Spear (ranged)"), grant("Guardian Spear (melee)")),
            mapOf("castellan-axe" to Replacement(
                listOf(grant("Guardian Spear (ranged)"), grant("Guardian Spear (melee)")),
                listOf(grant("Castellan Axe (ranged)"), grant("Castellan Axe (melee)"))
            ))
        ),
        "vertus" to Definition(
            listOf(grant("Salvo Launcher"), grant("Interceptor Lance")),
            mapOf("hurricane-bolter" to swap("Salvo Launcher", "Hurricane Bolter"))
        ),
        "shield-captain-jetbike" to Definition(
            listOf(grant("Salvo Launcher"), grant("Interceptor Lance")),
            mapOf("hurricane-bolter" to swap("Salvo Launcher", "Hurricane Bolter"))
        ),
        "gyrfalcon" to Definition(
            listOf(grant("Lastrum Bolt Cannon"), grant("Solarite Power Lance")),
            mapOf(
                "adrathic-devastator" to swap("Lastrum Bolt Cannon", "Adrathic Devastator"),
                "arachnus-volley-cannon" to swap("Lastrum Bolt Cannon", "Arachnus Volley Cannon"),
                "twin-corvae-las-pulser" to swap("Lastrum Bolt Cannon", "Twin Corvae Las-pulser")
            )
        ),
        "pallas" to Definition(
            listOf(grant("Twin Arachnus Blaze Cannon"), grant("Armoured Hull")),
            mapOf("twin-iliastus" to swap("Twin Arachnus Blaze Cannon", "Twin Iliastus Accelerator Fusil"))
        ),
        "caladius" to Definition(
            listOf(grant("Iliastus Accelerator Cannon"), grant("Twin Lastrum Bolt Cannon"), grant("Armoured Hull")),
            mapOf("twin-neutronium" to swap("Twin Lastrum Bolt Cannon", "Twin Neutronium Cascade Projectors"))
        ),
        "caladius-annihilator" to Definition(
            listOf(grant("Arachnus Blaze Carronade"), grant("Twin Lastrum Bolt Cannon"), grant("Armoured Hull")),
            mapOf("twin-neutronium" to swap("Twin Lastrum Bolt Cannon", "Twin Neutronium Cascade Projectors"))
        ),
        "coronus" to Definition(
            listOf(grant("Twin Arachnus Blaze Cannon"), grant("Twin Lastrum Bolt Cannon"), grant("Armoured Hull")),
            mapOf("twin-neutronium" to swap("Twin Lastrum Bolt Cannon", "Twin Neutronium Cascade Projectors"))
        ),
        "knight-centura" to Definition(
            listOf(grant("Executioner Greatblade")),
            mapOf(
                "master-crafted-boltgun" to Replacement(listOf(grant("Executioner Greatblade")), listOf(grant("Master-crafted Boltgun"), grant("Gun Stock"))),
                "master-crafted-flamer" to Replacement(listOf(grant("Executioner Greatblade")), listOf(grant("Master-crafted Flamer"), grant("Gun Stock")))
            )
        ),
        "achillus" to Definition(
            listOf(grant("Dreadspear (ranged)"), grant("Lastrum Storm Bolter", 2), grant("Dreadspear (melee)")),
            mapOf(
                "double-adrathic" to Replacement(listOf(grant("Lastrum Storm Bolter", 2)), listOf(grant("Adrathic Combi-destructor", 2))),
                "double-infernus" to Replacement(listOf(grant("Lastrum Storm Bolter", 2)), listOf(grant("Twin Infernus Incinerator", 2)))
            )
        ),
        "telemon" to Definition(
            listOf(grant("Spiculus Bolt Launcher"), grant("Twin Neutronium Cascade Projectors", 2), grant("Dual Caestus Fists")),
            mapOf(
                "adrathic-desolator" to Replacement(
                    listOf(grant("Twin Neutronium Cascade Projectors", 2), grant("Dual Caestus Fists")),
                    listOf(grant("Twin Neutronium Cascade Projectors"), grant("Caestus Fists"), grant("Adrathic Desolator"))
                ),
                "arachnus-storm-cannon" to Replacement(
                    listOf(grant("Twin Neutronium Cascade Projectors", 2), grant("Dual Caestus Fists")),
                    listOf(grant("Twin Neutronium Cascade Projectors"), grant("Caestus Fists"), grant("Arachnus Storm Cannon"))
                ),
                "iliastus-culverin" to Replacement(
                    listOf(grant("Twin Neutronium Cascade Projectors", 2), grant("Dual Caestus Fists")),
                    listOf(grant("Twin Neutronium Cascade Projectors"), grant("Caestus Fists"), grant("Iliastus Accelerator Culverin"))
                )
            )
        )
    )

    /**
     * A common source of earlier missing profiles was spelling/case mismatches,
     * e.g. the photographed codex uses Balistus, while older seeds used Ballistus.
     */
    private fun normalized(name: String): String = name.lowercase()
        .replace('’', '\'').replace('‘', '\'')
        .replace("ballistus", "balistus")
        .replace(Regex("[^a-z0-9]+"), " ").trim()

    /** Extract default names from the SAME imported codex sections as the full datasheet. */
    private fun sourceDefaults(unit: DetailedUnit): List<Grant>? {
        val section = unit.codexSections.firstOrNull {
            it.kind == "DEFAULT_EQUIPMENT" && it.status == "SOURCE_READ"
        } ?: return null
        val grants = mutableListOf<Grant>()
        val names = unit.weapons.map { normalized(it.name) }
        section.text.split(';').forEach { segment ->
            val cleaned = segment.trim().replace(Regex("^(each model|every model|this model)\\s*:\\s*", RegexOption.IGNORE_CASE), "")
            val match = Regex("^(\\d+)\\s+(.+)").find(cleaned) ?: return@forEach
            val count = match.groupValues[1].toInt()
            val label = match.groupValues[2].trim().removeSuffix(".")
            val basic = normalized(label)
            // Praesidium Shields and similar equipment are abilities, not weapon profiles.
            val knownNonWeapon = basic in setOf("praesidium shield", "vexilla", "tarsus buckler")
            if (knownNonWeapon) return@forEach
            val matched = names.any { it == basic || it.startsWith("$basic ") ||
                (basic.endsWith("s") && (it == basic.dropLast(1) || it.startsWith("${basic.dropLast(1)} "))) }
            if (matched) grants += Grant(label, count)
        }
        return grants.takeIf { it.isNotEmpty() }
    }

    private fun profilesFor(name: String, unit: DetailedUnit): List<WeaponProfile> {
        val target = normalized(name)
        val exact = unit.weapons.filter { normalized(it.name) == target }
        if (exact.isNotEmpty()) return exact
        val expanded = unit.weapons.filter {
            val p = normalized(it.name)
            p.startsWith("$target ") || (target.endsWith("s") && (p == target.dropLast(1) || p.startsWith("${target.dropLast(1)} ")))
        }
        return expanded
    }

    fun resolve(unit: DetailedUnit, modelCount: Int, selected: List<WargearSelection>): ConfiguredWeaponsResult {
        val configured = definitions[unit.id]
        val sourceDefaults = sourceDefaults(unit)
        val defaults = configured?.defaults ?: sourceDefaults
        if (defaults == null) return ConfiguredWeaponsResult(
            emptyList(),
            listOf("No source-verified default equipment available. Open the full codex reference."),
            supported = false
        )
        val warnings = mutableListOf<String>()
        val output = mutableListOf<EquippedWeapon>()
        val relevant = selected.filter { it.unitId == unit.id }
        // Must pick exactly one paid/default-or-replacement loadout to determine Captain costs.
        if (unit.id == "shield-captain") {
            val choices = relevant.filter { it.optionId in setOf("praesidium-shield",
                "captain-paragon-shield", "captain-castellan-axe", "captain-guardian-spear") }
            if (choices.size != 1) warnings +=
                "Select exactly one Shield-Captain loadout to verify equipment AND shield points."
        }
        for (model in 1..modelCount) {
            val equipped = defaults.map { it.copy() }.toMutableList()
            relevant.filter { it.modelIndex == model }.forEach { choice ->
                if (choice.optionId == "vexilla") return@forEach
                val replacement = configured?.replacements?.get(choice.optionId)
                if (replacement == null) {
                    warnings += "Equipment effect is not yet mapped: ${choice.name} (model $model)."
                    return@forEach
                }
                var possible = true
                for (removed in replacement.remove) {
                    val present = equipped.indexOfFirst { existing ->
                        normalized(existing.weapon) == normalized(removed.weapon) && existing.count >= removed.count
                    }
                    if (present < 0) {
                        // Defaults sourced from the codex often omit (ranged)/(melee) suffixes.
                        val sourceStyle = equipped.indexOfFirst { existing ->
                            normalized(removed.weapon).startsWith("${normalized(existing.weapon)} ") &&
                                existing.count >= removed.count
                        }
                        if (sourceStyle >= 0) {
                            // A single codex spear represents both ranged and melee profiles.
                            equipped.removeAt(sourceStyle)
                        } else {
                            possible = false
                            warnings += "Could not replace ${removed.weapon}: not in default loadout for model $model."
                        }
                    } else {
                        val g = equipped.removeAt(present)
                        if (g.count > removed.count) equipped.add(g.copy(count = g.count - removed.count))
                    }
                }
                if (possible) equipped.addAll(replacement.add)
            }
            equipped.forEach { item ->
                val resolved = profilesFor(item.weapon, unit)
                if (resolved.isEmpty()) {
                    warnings += "Weapon profile unavailable: ${item.weapon} (model $model)."
                    output += EquippedWeapon(model, item.weapon, item.count, null)
                } else resolved.forEach { profile ->
                    output += EquippedWeapon(model, profile.name, item.count, profile)
                }
            }
        }
        return ConfiguredWeaponsResult(output, warnings.distinct(), supported = true)
    }
}
