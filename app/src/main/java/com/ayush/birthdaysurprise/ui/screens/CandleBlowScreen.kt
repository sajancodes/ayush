package com.ayush.birthdaysurprise.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.ayush.birthdaysurprise.audio.MicBlowDetector
import com.ayush.birthdaysurprise.model.HdArtAssets
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlinx.coroutines.delay

@Composable
fun CandleBlowScreen(
    recipientName: String,
    onCandleExtinguished: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cakeBmp by rememberAssetImageBitmap(context, HdArtAssets.ANNIVERSARY_CAKE)
    val detector = remember { MicBlowDetector() }

    var isListeningMic by remember { mutableStateOf(false) }
    var isHoldingFallback by remember { mutableStateOf(false) }
    var breathIntensity by remember { mutableFloatStateOf(0f) }
    var blowProgress by remember { mutableFloatStateOf(0f) }
    var isExtinguished by remember { mutableStateOf(false) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isListeningMic = true
        }
    }

    LaunchedEffect(isListeningMic, isExtinguished) {
        if (isListeningMic && !isExtinguished) {
            detector.observeBreathIntensity().collect { level ->
                breathIntensity = level
                if (level > 0.25f) {
                    blowProgress = (blowProgress + level * 0.08f).coerceIn(0f, 1f)
                    if (blowProgress >= 1f) {
                        isExtinguished = true
                        isListeningMic = false
                        onCandleExtinguished()
                    }
                }
            }
        }
    }

    LaunchedEffect(isHoldingFallback, isExtinguished) {
        while (isHoldingFallback && !isExtinguished) {
            breathIntensity = 0.85f
            blowProgress = (blowProgress + 0.055f).coerceIn(0f, 1f)
            if (blowProgress >= 1f) {
                isExtinguished = true
                isHoldingFallback = false
                onCandleExtinguished()
            }
            delay(45)
        }
        if (!isListeningMic && !isExtinguished) {
            breathIntensity = 0f
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "flame")
    val flicker by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(240, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "flicker"
    )
    val smokeRise by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "smoke"
    )

    val headingColor = if (isExtinguished) Color(0xFFFFF4FA) else RosePalette.BerryPrimary
    val bodyColor = if (isExtinguished) Color(0xFFFBCFE8) else RosePalette.InkMuted

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isExtinguished) {
                    "Make an Anniversary Wish, $recipientName"
                } else {
                    "Blow the Candle, $recipientName"
                },
                style = MaterialTheme.typography.headlineMedium,
                color = headingColor,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isExtinguished) {
                    "Close your eyes & wish for all our years ahead"
                } else {
                    "Blow softly into your mic or hold the button below"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = bodyColor,
                textAlign = TextAlign.Center
            )
        }

        // HD Artisanal Anniversary Cake + Live Reactive Taper Candle
        Surface(
            shape = RoundedCornerShape(30.dp),
            border = BorderStroke(1.dp, if (isExtinguished) Color(0x4DF9A8D4) else Color.White),
            shadowElevation = 10.dp,
            modifier = Modifier.size(292.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(30.dp))
                    .background(Color(0xFFFCE7F3))
            ) {
                val bmp = cakeBmp
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = "Luxury anniversary buttercream cake",
                        contentScale = ContentScale.Crop,
                        alpha = if (isExtinguished) 0.72f else 1f,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val candleTop = size.height * 0.19f
                    val candleH = size.height * 0.16f

                    // Champagne-gold taper candle
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            listOf(RosePalette.SoftGoldLight, RosePalette.CreamPaper, RosePalette.AntiqueGold)
                        ),
                        topLeft = Offset(cx - 5.dp.toPx(), candleTop),
                        size = Size(10.dp.toPx(), candleH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawLine(
                        color = RosePalette.InkPrimary,
                        start = Offset(cx, candleTop - 7.dp.toPx()),
                        end = Offset(cx, candleTop),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )

                    if (!isExtinguished) {
                        val bend = (flicker * 3.5f) + (breathIntensity * 24f)
                        val flameScale = (1f - blowProgress * 0.45f).coerceAtLeast(0.45f)

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x77FBBF24), Color.Transparent),
                                center = Offset(cx + bend * 0.4f, candleTop - 16.dp.toPx()),
                                radius = 58.dp.toPx() * flameScale
                            ),
                            radius = 58.dp.toPx() * flameScale,
                            center = Offset(cx + bend * 0.4f, candleTop - 16.dp.toPx())
                        )

                        val outerFlame = Path().apply {
                            moveTo(cx + bend, candleTop - 38.dp.toPx() * flameScale)
                            quadraticTo(cx + 14.dp.toPx() * flameScale + bend * 0.3f, candleTop - 16.dp.toPx(), cx, candleTop - 6.dp.toPx())
                            quadraticTo(cx - 14.dp.toPx() * flameScale + bend * 0.3f, candleTop - 16.dp.toPx(), cx + bend, candleTop - 38.dp.toPx() * flameScale)
                        }
                        drawPath(outerFlame, color = Color(0xFFF59E0B))

                        val innerFlame = Path().apply {
                            moveTo(cx + bend * 0.5f, candleTop - 24.dp.toPx() * flameScale)
                            quadraticTo(cx + 6.dp.toPx() * flameScale, candleTop - 13.dp.toPx(), cx, candleTop - 7.dp.toPx())
                            quadraticTo(cx - 6.dp.toPx() * flameScale, candleTop - 13.dp.toPx(), cx + bend * 0.5f, candleTop - 24.dp.toPx() * flameScale)
                        }
                        drawPath(innerFlame, color = Color(0xFFFEF08A))
                    } else {
                        val smokeAlpha = (1f - smokeRise) * 0.6f
                        val smokePath = Path().apply {
                            moveTo(cx, candleTop - 8.dp.toPx())
                            cubicTo(
                                cx - 16f, candleTop - 30f - smokeRise * 25f,
                                cx + 20f, candleTop - 54f - smokeRise * 40f,
                                cx - 4f, candleTop - 84f - smokeRise * 50f
                            )
                        }
                        drawPath(
                            path = smokePath,
                            color = Color(0xFFFFF4FA).copy(alpha = smokeAlpha),
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!isExtinguished) {
                if (blowProgress > 0.02f) {
                    LinearProgressIndicator(
                        progress = { blowProgress },
                        color = RosePalette.BerryPrimary,
                        trackColor = RosePalette.BerryPrimary.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(6.dp)
                    )
                }

                Button(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPerm) {
                            isListeningMic = !isListeningMic
                        } else {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RosePalette.BerryPrimary),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = if (isListeningMic) "Listening — blow now!" else "Blow into the mic",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = RosePalette.FrostedSurface,
                    border = BorderStroke(1.dp, RosePalette.HairlineRose),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .pointerInput(Unit) {
                            awaitEachGesture {
                                awaitFirstDown()
                                isHoldingFallback = true
                                waitForUpOrCancellation()
                                isHoldingFallback = false
                            }
                        }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isHoldingFallback) "Keep holding..." else "Or press & hold to blow",
                            style = MaterialTheme.typography.labelLarge,
                            color = RosePalette.BerryPrimary
                        )
                    }
                }
            } else {
                AnimatedVisibility(visible = true, enter = fadeIn(tween(700))) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "May every tomorrow be even sweeter than today.",
                            style = MaterialTheme.typography.headlineSmall.copy(fontStyle = FontStyle.Italic),
                            color = Color(0xFFFFF4FA),
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = onContinue,
                            border = BorderStroke(1.2.dp, Color(0xFFF9A8D4)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Air,
                                contentDescription = null,
                                tint = Color(0xFFFFF4FA),
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = "Continue to your roses",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFF4FA)
                            )
                        }
                    }
                }
            }
        }
    }
}
