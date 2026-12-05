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
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlin.math.roundToInt

@Composable
fun BalloonPopScreen(
    words: List<String>,
    onPopBalloon: (normX: Float, normY: Float, color: Color) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeWords = remember(words) {
        if (words.size >= 4) words.take(4) else listOf("Forever", "starts", "with", "you")
    }
    val balloonPalettes = remember {
        listOf(
            Triple(Color(0xFFFCE7F3), Color(0xFFF472B6), Color(0xFFBE185D)),
            Triple(Color(0xFFFEF3C7), Color(0xFFE7B975), Color(0xFFB07D36)),
            Triple(Color(0xFFFFE4E6), Color(0xFFFB7185), Color(0xFFBE123C)),
            Triple(Color(0xFFF3E8FF), Color(0xFFC084FC), Color(0xFF7E22CE))
        )
    }
    var poppedSet by remember { mutableStateOf(emptySet<Int>()) }
    val allPopped = poppedSet.size == 4

    val infiniteTransition = rememberInfiniteTransition(label = "balloons")
    val swayA by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "swayA"
    )
    val swayB by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(tween(2700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "swayB"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (allPopped) "Every word belongs to you" else "Pop the floating balloons",
                style = MaterialTheme.typography.headlineMedium,
                color = RosePalette.BerryPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (allPopped) {
                    "Our favorite promise, revealed one heart at a time"
                } else {
                    "Tap each pearl balloon to uncover a hidden promise"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = RosePalette.InkMuted,
                textAlign = TextAlign.Center
            )
        }

        if (allPopped) {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(500)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = RosePalette.CreamPaper.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, RosePalette.AntiqueGold.copy(alpha = 0.45f)),
                    shadowElevation = 6.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 26.dp, vertical = 32.dp)
                    ) {
                        Text(
                            text = safeWords.joinToString(" "),
                            style = MaterialTheme.typography.displaySmall.copy(fontStyle = FontStyle.Italic),
                            color = RosePalette.BerryPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Every day beside you feels like coming home.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RosePalette.InkMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                listOf(listOf(0, 1), listOf(2, 3)).forEachIndexed { rowIndex, indices ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        indices.forEach { idx ->
                            val isPopped = poppedSet.contains(idx)
                            val floatOffset = if (idx % 2 == 0) swayA else swayB
                            val (lightC, midC, deepC) = balloonPalettes[idx]
                            Box(
                                modifier = Modifier
                                    .size(136.dp, 174.dp)
                                    .offset { IntOffset(0, floatOffset.roundToInt()) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPopped) {
                                    Text(
                                        text = safeWords[idx],
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = RosePalette.BerryPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                } else {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) {
                                                poppedSet = poppedSet + idx
                                                val nx = if (idx % 2 == 0) 0.32f else 0.68f
                                                val ny = if (rowIndex == 0) 0.36f else 0.58f
                                                onPopBalloon(nx, ny, midC)
                                            }
                                    ) {
                                        val cx = size.width / 2f
                                        val bw = size.width * 0.74f
                                        val bh = size.height * 0.58f

                                        val ribbon = Path().apply {
                                            moveTo(cx, bh + 8f)
                                            cubicTo(
                                                cx - 14f, bh + 34f,
                                                cx + 16f, bh + 54f,
                                                cx - 4f, size.height - 6f
                                            )
                                        }
                                        drawPath(
                                            path = ribbon,
                                            color = RosePalette.AntiqueGold.copy(alpha = 0.75f),
                                            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                                        )

                                        drawOval(
                                            brush = Brush.radialGradient(
                                                colors = listOf(Color.White, lightC, midC, deepC),
                                                center = Offset(cx - bw * 0.22f, bh * 0.28f),
                                                radius = bw * 0.9f
                                            ),
                                            topLeft = Offset((size.width - bw) / 2f, 4f),
                                            size = Size(bw, bh)
                                        )

                                        // Specular reflection highlight
                                        drawOval(
                                            color = Color.White.copy(alpha = 0.6f),
                                            topLeft = Offset(cx - bw * 0.28f, bh * 0.2f),
                                            size = Size(bw * 0.18f, bh * 0.26f)
                                        )

                                        val knot = Path().apply {
                                            moveTo(cx - 7f, bh + 10f)
                                            lineTo(cx + 7f, bh + 10f)
                                            lineTo(cx, bh + 2f)
                                            close()
                                        }
                                        drawPath(knot, color = deepC)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            contentAlignment = Alignment.Center
        ) {
            if (allPopped) {
                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text("Continue", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Text(
                    text = "Tap every balloon to reveal the promise",
                    style = MaterialTheme.typography.bodyMedium,
                    color = RosePalette.InkMuted
                )
            }
        }
    }
}
