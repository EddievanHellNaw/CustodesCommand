package com.example.custodescommand.ui.design

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.custodescommand.R
import com.example.custodescommand.core.domain.model.ShieldHostIdentity

/** Shared navigation row used by Datasheets and, later, Detachments.
 *  All artwork is decorative. The callback belongs to its parent screen.
 */
@Composable
fun CustodesReferenceRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    unitId: String? = null,
    emblemId: String? = null,
    showRosterBackground: Boolean = false,
) {
    val portrait = when (unitId?.lowercase()) {
        "allarus", "shield-captain-allarus", "aquilon-gauntlets", "aquilon-talons" -> R.drawable.cc_allarus
        "guard", "wardens", "sentinel", "guard-adrasite", "guard-pyrithite", "shield-captain", "blade-champion" -> R.drawable.cc_guard
        "vertus", "gyrfalcon", "shield-captain-jetbike" -> R.drawable.cc_vertus
        else -> null
    }
    // Opt-in: other consumers (Datasheets/Detachments/Rules) remain unchanged.
    val backgroundRes = if (showRosterBackground) {
        shieldHostHeroDrawableId(emblemId)
    } else null
    val shape = RoundedCornerShape(15.dp)
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = CustodesPalette.Card,
        border = BorderStroke(1.dp, CustodesPalette.Outline),
    ) {
        Box {
            if (backgroundRes != null) {
                // Match the row size without changing its measurement.
                Image(
                    painter = painterResource(backgroundRes),
                    contentDescription = null, // Decorative; row announces name.
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.CenterEnd,
                    modifier = Modifier.matchParentSize()
                )
                // Opaque on the text side, lighter near the right-side artwork.
                Box(
                    modifier = Modifier.matchParentSize().background(
                        Brush.horizontalGradient(
                            0f to Color(0xF515171C),
                            0.52f to Color(0xDE15171C),
                            1f to Color(0x9B15171C)
                        )
                    )
                )
            }
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier.size(68.dp).clip(RoundedCornerShape(11.dp))
                        .background(CustodesPalette.Surface.copy(alpha = 0.94f)),
                    contentAlignment = Alignment.Center,
                ) {
                    when {
                        emblemId != null && emblemId in ShieldHostIdentity.shieldHostIds ->
                            CustodesShieldHostMark(
                                shieldHostId = emblemId,
                                modifier = Modifier.fillMaxSize().padding(6.dp),
                                decorative = true,
                            )
                        emblemId != null -> CustodesHeraldry(
                            detachmentId = emblemId,
                            modifier = Modifier.fillMaxSize().padding(6.dp),
                        )
                        portrait != null -> Image(
                            painter = painterResource(portrait),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        else -> Image(
                            painter = painterResource(R.drawable.cc_heraldry_6),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(10.dp),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = CustodesPalette.Text,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = CustodesPalette.SubtleText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text("›", fontSize = 29.sp, color = CustodesPalette.Gold)
            }
        }
    }
}
