package com.ayush.birthdaysurprise.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ayush.birthdaysurprise.model.HdArtAssets
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlin.math.roundToInt

@Composable
fun RoseBouquetScreen(
    notes: List<String>,
    onBloomBurst: () -> Unit,
    onNoteTap: (normX: Float, normY: Float) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bouquetBmp by rememberAssetImageBitmap(context, HdArtAssets.ROSE_BOUQUET)
    var isBloomed by remember { mutableStateOf(false) }

    val bloomScale by animateFloatAsState(
        targetValue = if (isBloomed) 1.06f else 0.95f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "bloomScale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "bouquetFloat")
    val gentleHover by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hover"
    )

    val displayNotes = remember(notes) {
        if (notes.size >= 6) notes.take(6) else listOf(
            "Every year with you is my favorite",
            "Still falling for you every day",
            "My heart, my home, my always",
            "Forever feels too short with you",
            "Cheers to us & every tomorrow",
            "So lucky to love you"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Roses For My Favorite Heart",
                style = MaterialTheme.typography.headlineMedium,
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isBloomed) {
                    "Tap any love note to send a shower of hearts"
                } else {
                    "Tap the bouquet to bloom our anniversary notes"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = RosePalette.InkMuted,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isBloomed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LoveNoteCard(
                        text = displayNotes[0],
                        onClick = { onNoteTap(0.28f, 0.28f) },
                        modifier = Modifier.weight(1f)
                    )
                    LoveNoteCard(
                        text = displayNotes[1],
                        onClick = { onNoteTap(0.72f, 0.28f) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = RosePalette.CreamPaper,
                border = BorderStroke(2.dp, RosePalette.AntiqueGold.copy(alpha = 0.5f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .size(226.dp)
                    .scale(bloomScale)
                    .offset { IntOffset(0, gentleHover.roundToInt()) }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        isBloomed = true
                        onBloomBurst()
                    }
            ) {
                Box(
                    modifier = Modifier
                        .padding(6.dp)
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color(0xFFFCE7F3))
                ) {
                    val bmp = bouquetBmp
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Luxury crimson and blush rose bouquet",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isBloomed,
                enter = fadeIn(tween(500)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LoveNoteCard(
                            text = displayNotes[2],
                            onClick = { onNoteTap(0.28f, 0.62f) },
                            modifier = Modifier.weight(1f)
                        )
                        LoveNoteCard(
                            text = displayNotes[3],
                            onClick = { onNoteTap(0.72f, 0.62f) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LoveNoteCard(
                            text = displayNotes[4],
                            onClick = { onNoteTap(0.28f, 0.74f) },
                            modifier = Modifier.weight(1f)
                        )
                        LoveNoteCard(
                            text = displayNotes[5],
                            onClick = { onNoteTap(0.72f, 0.74f) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isBloomed) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Open our photo memories", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun LoveNoteCard(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = RosePalette.CreamPaper.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, RosePalette.AntiqueGold.copy(alpha = 0.4f)),
        shadowElevation = 2.dp,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = RosePalette.InkPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        )
    }
}
