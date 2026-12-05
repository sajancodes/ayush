package com.ayush.birthdaysurprise.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ayush.birthdaysurprise.model.HdArtAssets
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlinx.coroutines.delay

@Composable
fun EnvelopeLetterScreen(
    recipientName: String,
    paragraphs: List<String>,
    signoff: String,
    onEnvelopeOpened: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val envelopeBmp by rememberAssetImageBitmap(context, HdArtAssets.WAX_ENVELOPE)

    var isOpened by remember { mutableStateOf(false) }
    var showLetter by remember { mutableStateOf(false) }
    var revealedCount by remember { mutableIntStateOf(0) }

    val fullText = remember(recipientName, paragraphs, signoff) {
        val letterName = if (recipientName.trim().equals("Geeta", ignoreCase = true)) "Nani" else recipientName
        buildString {
            append("Dearest ")
            append(letterName)
            append(",\n\n")
            paragraphs.forEach { p ->
                append(p)
                append("\n\n")
            }
            append(signoff)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sealPulse")
    val sealPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.28f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    LaunchedEffect(isOpened) {
        if (isOpened) {
            delay(540)
            showLetter = true
        }
    }

    LaunchedEffect(showLetter, fullText) {
        if (showLetter) {
            while (revealedCount < fullText.length) {
                revealedCount = (revealedCount + 2).coerceAtMost(fullText.length)
                delay(22)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "A Letter From My Heart",
                style = MaterialTheme.typography.headlineMedium,
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (showLetter) "For our anniversary, with all my love" else "Tap the crimson wax seal to open",
                style = MaterialTheme.typography.bodyMedium,
                color = RosePalette.InkMuted,
                textAlign = TextAlign.Center
            )
        }

        if (!showLetter) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = RosePalette.CreamPaper,
                    border = BorderStroke(1.2.dp, RosePalette.AntiqueGold.copy(alpha = 0.55f)),
                    shadowElevation = 10.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isOpened) {
                            isOpened = true
                            onEnvelopeOpened()
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFFCE7F3)),
                        contentAlignment = Alignment.Center
                    ) {
                        val bmp = envelopeBmp
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = "Wax sealed cream love letter envelope",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        if (!isOpened) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .scale(sealPulse)
                                    .border(2.dp, RosePalette.SoftGoldLight, CircleShape)
                            )
                        }
                    }
                }
            }
        } else {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(500)) + slideInVertically(tween(600)) { it / 5 },
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = RosePalette.CreamPaper,
                    border = BorderStroke(1.dp, RosePalette.AntiqueGold.copy(alpha = 0.45f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(22.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Happy Anniversary",
                                style = MaterialTheme.typography.labelLarge.copy(fontStyle = FontStyle.Italic),
                                color = RosePalette.AntiqueGold
                            )
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .background(RosePalette.CrimsonRose, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = fullText.take(revealedCount),
                            style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                            color = RosePalette.InkPrimary
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showLetter && revealedCount < fullText.length) {
                TextButton(onClick = { revealedCount = fullText.length }) {
                    Text(
                        text = "Show full letter",
                        style = MaterialTheme.typography.labelLarge,
                        color = RosePalette.InkMuted
                    )
                }
            }

            if (showLetter) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("One last surprise", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Spacer(modifier = Modifier.height(54.dp))
            }
        }
    }
}
