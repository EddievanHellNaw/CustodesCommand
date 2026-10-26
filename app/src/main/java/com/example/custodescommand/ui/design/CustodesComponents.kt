package com.example.custodescommand.ui.design

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.example.custodescommand.R
import com.example.custodescommand.core.domain.model.ShieldHostIdentity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Place once around NavDisplay in CustodesApp. Content is not clipped. */
@Composable
fun CustodesAppBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier.background(CustodesPalette.Background)) {
        Image(
            painter = painterResource(R.drawable.cc_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(330.dp).align(Alignment.TopCenter).alpha(0.15f)
        )
        Box(
            Modifier.fillMaxWidth().height(390.dp).align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, CustodesPalette.Background),
                        startY = 0f
                    )
                )
        )
        content()
    }
}

@Composable
fun CustodesPanel(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = CustodesPalette.Card,
        border = BorderStroke(1.dp, CustodesPalette.Outline.copy(alpha = .85f))
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

@Composable
fun CustodesSectionTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.width(3.dp).height(23.dp).background(CustodesPalette.Gold, RoundedCornerShape(2.dp)))
            Text(title, style = MaterialTheme.typography.titleLarge, color = CustodesPalette.Text)
        }
        if (subtitle != null) Text(subtitle, color = CustodesPalette.SubtleText, style = MaterialTheme.typography.bodySmall)
        Box(Modifier.fillMaxWidth().height(1.dp).background(CustodesPalette.Outline.copy(alpha = .65f)))
    }
}

@Composable
fun CustodesGoldButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(25.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CustodesPalette.Gold,
            contentColor = CustodesPalette.Background
        ),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
fun CustodesOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    destructive: Boolean = false
) {
    val accent = if (destructive) CustodesPalette.Crimson else CustodesPalette.Gold
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, accent.copy(alpha = .75f)),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.heightIn(min = 40.dp)
    ) {
        Text(text, color = accent, maxLines = 1, style = MaterialTheme.typography.labelMedium)
    }
}

/** Artwork is original illustrative art, NOT an official Shield Host insignia. */
@Composable
fun CustodesHeraldry(detachmentId: String, modifier: Modifier = Modifier) {
    val drawable = if (detachmentId in ShieldHostIdentity.shieldHostIds) {
        shieldHostDrawableId(detachmentId)
    } else {
        R.drawable.cc_heraldry_6  // Existing decorative fallback for non-host detachments
    }
    Image(
        painter = painterResource(drawable),
        contentDescription = null,
        modifier = modifier,
        contentScale = ContentScale.Fit
    )
}

/** Used as a decorative header in roster and Game Mode, without taking control of gameplay state. */
@Composable
fun CustodesArmyHero(
    rosterName: String,
    totalPoints: Int?,
    pointsLimit: Int,
    basePoints: Int?,
    enhancementPoints: Int?,
    wargearPoints: Int?,
    modifier: Modifier = Modifier,
    shieldHostId: String? = null
) {
    val shape = RoundedCornerShape(17.dp)
    Box(
        modifier = modifier.fillMaxWidth().height(252.dp).clip(shape)
            .background(CustodesPalette.Surface)
            .border(1.dp, CustodesPalette.GoldMuted, shape)
    ) {
        Image(
            painter = painterResource(
                shieldHostHeroDrawableId(shieldHostId)
            ),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    0f to Color(0xF5090B10),
                    .53f to Color(0xDB090B10),
                    1f to Color(0x1A090B10)
                )
            )
        )
        CustodesShieldHostHeroDecoration(shieldHostId)

        Column(
            Modifier.fillMaxWidth(.77f).fillMaxHeight().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("ARMY POINTS", color = CustodesPalette.Gold, style = MaterialTheme.typography.labelMedium)
            Text(
                rosterName,
                color = CustodesPalette.Text,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${totalPoints?.toString() ?: "—"} / $pointsLimit pts",
                color = CustodesPalette.Text,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
            )
            val fraction = if (totalPoints != null && pointsLimit > 0) (totalPoints.toFloat()/pointsLimit).coerceIn(0f,1f) else 0f
            Box(Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(5.dp)).background(CustodesPalette.Outline)) {
                Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(CustodesPalette.Gold))
            }
            CustodesArmyPointLine("Base units", basePoints)
            CustodesArmyPointLine("Enhancements", enhancementPoints)
            CustodesArmyPointLine("Wargear", wargearPoints)
            CustodesArmyPointLine("Remaining", totalPoints?.let { pointsLimit-it })
        }
    }
}


@Composable
private fun CustodesArmyPointLine(label: String, pts: Int?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = CustodesPalette.SubtleText, style = MaterialTheme.typography.bodySmall)
        Text(pts?.let { "$it pts" } ?: "—", color = CustodesPalette.Gold, style = MaterialTheme.typography.bodySmall)
    }
}

/** Stable fallback artwork: a user's OWN miniature photo always takes precedence. */
@Composable
fun CustodesMiniaturePortrait(
    unitId: String,
    photo: File?,
    photoRevision: Long,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp
) {
    val bitmap by produceState<Bitmap?>(null, photo?.absolutePath, photoRevision) {
        value = withContext(Dispatchers.IO) {
            if (photo?.isFile != true) return@withContext null
            runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(photo.absolutePath, opts)
                val big = maxOf(opts.outWidth, opts.outHeight)
                if (big < 1) return@runCatching null
                var sample = 1
                while (big / sample > 512) sample *= 2
                BitmapFactory.decodeFile(
                    photo.absolutePath,
                    BitmapFactory.Options().apply { inSampleSize = sample }
                )
            }.getOrNull()
        }
    }
    val artId = when (unitId.lowercase()) {
        "allarus", "shield-captain-allarus" -> R.drawable.cc_allarus
        "guard", "sentinel", "guard-adrasite", "guard-pyrithite", "wardens" -> R.drawable.cc_guard
        "vertus", "gyrfalcon" -> R.drawable.cc_vertus
        else -> R.drawable.ic_custodes_foreground // Existing gold fallback retained from Lesson 13
    }
    Box(
        modifier.clip(RoundedCornerShape(cornerRadius))
            .background(CustodesPalette.Surface)
            .border(1.dp, CustodesPalette.GoldMuted.copy(alpha = .5f), RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        val current = bitmap
        if (current != null) {
            Image(
                bitmap = current.asImageBitmap(),
                contentDescription = "Your photograph of this miniature",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(artId),
                contentDescription = "Illustration for this unit",
                contentScale = if (artId == R.drawable.ic_custodes_foreground) ContentScale.Fit else ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/** Drop into the existing roster LazyColumn instead of rewriting navigation or photo storage. */
@Composable
fun CustodesRosterUnitCard(
    unitId: String,
    name: String,
    modelCount: Int,
    points: Int?,
    photo: File?,
    photoRevision: Long,
    onEquip: () -> Unit,
    onDetails: () -> Unit,
    onRemove: () -> Unit,
    onChangePhoto: () -> Unit,
    onClearPhoto: () -> Unit,
    onBrowsePhoto: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    CustodesPanel(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.CenterVertically) {
            CustodesMiniaturePortrait(
                unitId = unitId,
                photo = photo,
                photoRevision = photoRevision,
                modifier = Modifier.size(92.dp)
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    name,
                    color = CustodesPalette.Text,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text("$modelCount ${if (modelCount == 1) "model" else "models"}", color = CustodesPalette.SubtleText)
                Text(points?.let { "$it pts" } ?: "Points unavailable", color = CustodesPalette.Gold, fontWeight = FontWeight.Bold)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CustodesOutlineButton("Equip", onEquip, Modifier.weight(1f))
            CustodesOutlineButton("Details", onDetails, Modifier.weight(1f))
            CustodesOutlineButton("Remove", onRemove, Modifier.weight(1f), destructive = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.TextButton(onClick = onChangePhoto) {
                Text(if (photo?.isFile == true) "Change mini photo" else "Add my mini photo", color = CustodesPalette.Gold)
            }
            if (onBrowsePhoto != null) {
                androidx.compose.material3.TextButton(onClick = onBrowsePhoto) {
                    Text("Browse files", color = CustodesPalette.SubtleText)
                }
            }
            if (photo?.isFile == true) {
                androidx.compose.material3.TextButton(onClick = onClearPhoto) {
                    Text("Clear", color = CustodesPalette.SubtleText)
                }
            }
        }
    }
}
