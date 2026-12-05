package com.ayush.birthdaysurprise.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ayush.birthdaysurprise.model.HdArtAssets
import com.ayush.birthdaysurprise.model.MemoryPhoto
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlinx.coroutines.delay

@Composable
fun GiftFinaleScreen(
    recipientName: String,
    photos: List<MemoryPhoto>,
    onUnwrapBurst: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val giftBmp by rememberAssetImageBitmap(context, HdArtAssets.LUXURY_GIFTBOX)

    var isUnwrapping by remember { mutableStateOf(false) }
    var isRevealed by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "giftWiggle")
    val wiggle by infiniteTransition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "wiggle"
    )

    LaunchedEffect(isUnwrapping) {
        if (isUnwrapping) {
            delay(650)
            isRevealed = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isRevealed) "Forever & Always Yours" else "One Last Thing...",
                style = MaterialTheme.typography.displaySmall,
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isRevealed) {
                    "Happy Anniversary, $recipientName"
                } else {
                    "Tap the velvet gift box to unwrap your finale"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = RosePalette.InkMuted,
                textAlign = TextAlign.Center
            )
        }

        if (!isRevealed) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = RosePalette.CreamPaper,
                border = BorderStroke(1.5.dp, RosePalette.AntiqueGold.copy(alpha = 0.55f)),
                shadowElevation = 10.dp,
                modifier = Modifier
                    .size(250.dp)
                    .rotate(if (isUnwrapping) 0f else wiggle)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        enabled = !isUnwrapping
                    ) {
                        isUnwrapping = true
                        onUnwrapBurst()
                    }
            ) {
                Box(
                    modifier = Modifier
                        .padding(10.dp)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xFFFCE7F3))
                ) {
                    val bmp = giftBmp
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Blush velvet anniversary gift box with champagne ribbon",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        } else {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(500)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = RosePalette.CreamPaper.copy(alpha = 0.95f),
                    border = BorderStroke(1.dp, RosePalette.AntiqueGold.copy(alpha = 0.45f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Favorite,
                            contentDescription = null,
                            tint = RosePalette.CrimsonRose,
                            modifier = Modifier.size(44.dp)
                        )

                        Text(
                            text = "Every year beside you is my greatest gift.",
                            style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                            color = RosePalette.InkPrimary,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            photos.take(3).forEachIndexed { idx, photo ->
                                val bmp by rememberAssetImageBitmap(context, photo.assetPath)
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.White,
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(98.dp)
                                        .rotate(if (idx == 0) -4f else if (idx == 2) 4f else 0f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFFCE7F3))
                                    ) {
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp!!,
                                                contentDescription = photo.caption,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Text(
                            text = "Here's to forever together, $recipientName — love always, Aayush.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RosePalette.InkMuted,
                            textAlign = TextAlign.Center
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
            if (isRevealed) {
                Button(
                    onClick = onReplay,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Replay Anniversary Surprise", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
