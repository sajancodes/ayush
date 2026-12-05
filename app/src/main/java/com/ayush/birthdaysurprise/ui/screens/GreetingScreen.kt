package com.ayush.birthdaysurprise.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ayush.birthdaysurprise.model.HdArtAssets
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlin.math.roundToInt

@Composable
fun GreetingScreen(
    recipientName: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val heroBmp by rememberAssetImageBitmap(context, HdArtAssets.ANNIVERSARY_HERO)

    var dodgeCount by remember { mutableIntStateOf(0) }
    val dodgeOffsets = listOf(
        Offset(0f, 0f),
        Offset(46f, -34f),
        Offset(-52f, -24f),
        Offset(28f, 22f)
    )
    val dodgeLabels = listOf("Not yet", "Pretty please?", "You'll love it!", "Okay, yes!")
    val targetOffset = dodgeOffsets[dodgeCount.coerceIn(0, dodgeOffsets.lastIndex)]
    val animatedNoOffset by animateOffsetAsState(
        targetValue = targetOffset,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dodgeNo"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "heroZoom")
    val kenBurnsScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(7500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "kenBurns"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Celebrating another beautiful year of us",
                style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Happy Anniversary,",
                style = MaterialTheme.typography.displaySmall,
                color = RosePalette.InkPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = recipientName,
                style = MaterialTheme.typography.displaySmall.copy(fontStyle = FontStyle.Italic),
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
        }

        // HD Editorial Champagne & Blush Roses Showcase Card
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = RosePalette.CreamPaper.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, RosePalette.AntiqueGold.copy(alpha = 0.45f)),
            shadowElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(10.dp)
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFFCE7F3))
            ) {
                val bmp = heroBmp
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Champagne flutes and blush garden roses",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .scale(kenBurnsScale)
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0x663B1228))
                            )
                        )
                )
                Text(
                    text = "Here's to every memory we've made & all that's yet to come",
                    style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Are you ready for our anniversary surprise?",
                style = MaterialTheme.typography.headlineSmall,
                color = RosePalette.InkPrimary,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally)
            ) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(54.dp)
                ) {
                    Text("Yes, show me!", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = {
                        if (dodgeCount >= dodgeLabels.lastIndex) {
                            onContinue()
                        } else {
                            dodgeCount++
                        }
                    },
                    border = BorderStroke(1.2.dp, RosePalette.BerryPrimary.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .offset {
                            IntOffset(
                                animatedNoOffset.x.roundToInt(),
                                animatedNoOffset.y.roundToInt()
                            )
                        }
                ) {
                    Text(
                        text = dodgeLabels[dodgeCount.coerceIn(0, dodgeLabels.lastIndex)],
                        style = MaterialTheme.typography.labelLarge,
                        color = RosePalette.BerryPrimary
                    )
                }
            }
        }
    }
}
