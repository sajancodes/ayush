package com.ayush.birthdaysurprise.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ayush.birthdaysurprise.model.HdArtAssets
import com.ayush.birthdaysurprise.ui.theme.RosePalette
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun PasscodeScreen(
    expectedPasscode: String,
    passcodeHint: String,
    onKeyDigit: (Int) -> Unit,
    onWrongAttempt: () -> Unit,
    onUnlocked: () -> Unit,
    onOpenPersonalize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val padlockBmp by rememberAssetImageBitmap(context, HdArtAssets.PADLOCK)

    var entered by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var isUnlocked by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "lockFloat")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    val ringSweep by animateFloatAsState(
        targetValue = (entered.length / 4f) * 360f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "ringSweep"
    )

    LaunchedEffect(entered) {
        if (entered.length == 4) {
            if (entered == expectedPasscode) {
                isUnlocked = true
                delay(900)
                onUnlocked()
            } else {
                isError = true
                onWrongAttempt()
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                listOf(-18f, 16f, -12f, 10f, -6f, 0f).forEach { target ->
                    shakeOffset.animateTo(target, animationSpec = tween(55))
                }
                delay(320)
                entered = ""
                isError = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(4.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(152.dp)
                    .offset {
                        IntOffset(
                            x = shakeOffset.value.roundToInt(),
                            y = floatY.roundToInt()
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = RosePalette.HairlineRose,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = when {
                            isError -> RosePalette.CrimsonRose
                            isUnlocked -> RosePalette.AntiqueGold
                            else -> RosePalette.BerryPrimary
                        },
                        startAngle = -90f,
                        sweepAngle = ringSweep,
                        useCenter = false,
                        style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, Color.White),
                    shadowElevation = 8.dp,
                    modifier = Modifier.size(134.dp)
                ) {
                    val bmp = padlockBmp
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "Rose gold heart padlock",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFFFDE7F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Favorite,
                                contentDescription = null,
                                tint = RosePalette.BerryPrimary,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isUnlocked) "Unlocked with Love" else "Enter Passcode",
                style = MaterialTheme.typography.headlineMedium,
                color = RosePalette.InkPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = when {
                    isError -> "Not quite right — try our special anniversary date"
                    showHint -> passcodeHint
                    else -> "For Geeta, from Aayush — enter our date to unlock"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = if (isError) RosePalette.CrimsonRose else RosePalette.InkMuted
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            ) {
                repeat(4) { index ->
                    val filled = index < entered.length
                    val slotScale by animateFloatAsState(
                        targetValue = if (filled) 1.07f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "slotScale$index"
                    )
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .scale(slotScale)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (filled) RosePalette.BerryPrimary.copy(alpha = 0.12f)
                                else RosePalette.FrostedSurface
                            )
                            .border(
                                width = 1.5.dp,
                                color = when {
                                    isError -> RosePalette.CrimsonRose
                                    filled -> RosePalette.BerryPrimary
                                    else -> RosePalette.HairlineRose
                                },
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (filled) {
                            if (isUnlocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    tint = RosePalette.AntiqueGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            } else {
                                Text(
                                    text = entered[index].toString(),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = RosePalette.BerryPrimary
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    row.forEach { digit ->
                        KeypadCircleButton(
                            label = digit,
                            onClick = {
                                if (!isUnlocked && entered.length < 4) {
                                    onKeyDigit(digit.toInt())
                                    entered += digit
                                }
                            }
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .clickable { showHint = !showHint },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Hint",
                        style = MaterialTheme.typography.labelLarge,
                        color = RosePalette.InkMuted
                    )
                }

                KeypadCircleButton(
                    label = "0",
                    onClick = {
                        if (!isUnlocked && entered.length < 4) {
                            onKeyDigit(0)
                            entered += "0"
                        }
                    }
                )

                Surface(
                    onClick = {
                        if (!isUnlocked && entered.isNotEmpty()) {
                            entered = entered.dropLast(1)
                        }
                    },
                    shape = CircleShape,
                    color = RosePalette.FrostedSurface,
                    border = BorderStroke(1.dp, RosePalette.HairlineRose),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = "Delete digit",
                            tint = RosePalette.InkPrimary
                        )
                    }
                }
            }
        }

        TextButton(onClick = onOpenPersonalize) {
            Text(
                text = "Personalize name, code & letter",
                style = MaterialTheme.typography.labelMedium,
                color = RosePalette.InkMuted
            )
        }
    }
}

@Composable
private fun KeypadCircleButton(
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = RosePalette.FrostedSurface,
        border = BorderStroke(1.dp, RosePalette.HairlineRose),
        shadowElevation = 2.dp,
        modifier = Modifier.size(64.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = RosePalette.InkPrimary
            )
        }
    }
}
