package com.example.custodescommand.ui.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.custodescommand.R

/** Faithful gold-on-transparent reproductions of the six user-supplied symbol images. */
@DrawableRes
fun shieldHostDrawableId(shieldHostId: String?): Int = when (shieldHostId) {
    "shadowkeepers" -> R.drawable.cc_sh_shadowkeepers
    "solar-watch" -> R.drawable.cc_sh_solar_watch
    "aquilan-shield" -> R.drawable.cc_sh_aquilan_shield
    "dread-host" -> R.drawable.cc_sh_dread_host
    "emissaries-imperatus" -> R.drawable.cc_sh_emissaries_imperatus
    "emperors-chosen" -> R.drawable.cc_sh_emperors_chosen
    else -> R.drawable.ic_custodes_foreground  // Your existing default emblem.
}

@Composable
fun CustodesShieldHostMark(
    shieldHostId: String?,
    modifier: Modifier = Modifier,
    decorative: Boolean = false
) {
    Image(
        painter = painterResource(shieldHostDrawableId(shieldHostId)),
        contentDescription = if (decorative) null else (
            shieldHostId?.let { "Shield Host: ${shieldHostDisplayName(it)}" }
                ?: "Adeptus Custodes emblem"
        ),
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

fun shieldHostDisplayName(id: String): String = when (id) {
    "shadowkeepers" -> "Shadowkeepers"
    "solar-watch" -> "Solar Watch"
    "aquilan-shield" -> "Aquilan Shield"
    "dread-host" -> "Dread Host"
    "emissaries-imperatus" -> "Emissaries Imperatus"
    "emperors-chosen" -> "Emperor's Chosen"
    else -> "Adeptus Custodes"
}

/** Place INSIDE the current CustodesArmyHero Box, between the gradient and text. */
@Composable
fun CustodesShieldHostHeroDecoration(
    shieldHostId: String?,
    modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxSize()) {
        if (shieldHostId != null) {
            // Decorative watermark: remains behind the points labels.
            CustodesShieldHostMark(
                shieldHostId = shieldHostId,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 6.dp, top = 22.dp)
                    .size(146.dp)
                    .alpha(0.17f),
                decorative = true
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(59.dp)
                .clip(CircleShape)
                .background(Color(0xB5090B10)),
            contentAlignment = Alignment.Center
        ) {
            CustodesShieldHostMark(
                shieldHostId,
                modifier = Modifier.fillMaxSize().padding(9.dp)
            )
        }
    }
}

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
