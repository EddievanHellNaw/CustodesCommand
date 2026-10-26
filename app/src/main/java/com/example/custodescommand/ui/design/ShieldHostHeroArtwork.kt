package com.example.custodescommand.ui.design

import androidx.annotation.DrawableRes
import com.example.custodescommand.R

/**
 * One artwork resolver for both roster-list cards and the roster points hero.
 *
 * Each resource initially contains the existing cc_hero image. Replace the
 * corresponding WEBP file with custom art later; this mapping won't change.
 * Non-host, unknown, or missing selections use the established default.
 *
 * Input IDs match ShieldHostIdentity and the existing detachment table.
 */
@DrawableRes
fun shieldHostHeroDrawableId(shieldHostId: String?): Int = when (shieldHostId) {
    "shadowkeepers" -> R.drawable.cc_hero_shadowkeepers
    "solar-watch" -> R.drawable.cc_hero_solar_watch
    "aquilan-shield" -> R.drawable.cc_hero_aquilan_shield
    "dread-host" -> R.drawable.cc_hero_dread_host
    "emissaries-imperatus" -> R.drawable.cc_hero_emissaries_imperatus
    "emperors-chosen" -> R.drawable.cc_hero_emperors_chosen
    else -> R.drawable.cc_hero
}
