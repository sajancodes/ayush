package com.ayush.birthdaysurprise.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ayush.birthdaysurprise.model.SkyMood
import com.ayush.birthdaysurprise.ui.components.AmbientDreamscapeCanvas
import com.ayush.birthdaysurprise.ui.components.PersonalizeSheet
import com.ayush.birthdaysurprise.ui.screens.BalloonPopScreen
import com.ayush.birthdaysurprise.ui.screens.CandleBlowScreen
import com.ayush.birthdaysurprise.ui.screens.EnvelopeLetterScreen
import com.ayush.birthdaysurprise.ui.screens.GiftFinaleScreen
import com.ayush.birthdaysurprise.ui.screens.GreetingScreen
import com.ayush.birthdaysurprise.ui.screens.PasscodeScreen
import com.ayush.birthdaysurprise.ui.screens.PolaroidDeckScreen
import com.ayush.birthdaysurprise.ui.screens.RoseBouquetScreen
import com.ayush.birthdaysurprise.ui.theme.RosePalette

@Composable
fun BirthdaySurpriseApp(
    viewModel: BirthdayViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isTwilight = state.skyMood == SkyMood.TWILIGHT
    val barTint = if (isTwilight) Color(0xFFFFF4FA) else RosePalette.InkPrimary

    Box(modifier = modifier.fillMaxSize()) {
        AmbientDreamscapeCanvas(
            skyMood = state.skyMood,
            latestBurst = state.latestBurst,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Minimal top bar with Back and Sound toggle only (no 1/8 stage counter)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    if (state.stageIndex > 0) {
                        IconButton(onClick = { viewModel.previousStage() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Go back",
                                tint = barTint
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { viewModel.toggleSound() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (state.soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = if (state.soundEnabled) "Mute sound" else "Enable sound",
                        tint = barTint
                    )
                }
            }

            AnimatedContent(
                targetState = state.stageIndex,
                transitionSpec = {
                    val forward = targetState >= initialState
                    (fadeIn(tween(420)) + slideInHorizontally(tween(420)) { if (forward) it / 6 else -it / 6 })
                        .togetherWith(
                            fadeOut(tween(280)) + slideOutHorizontally(tween(280)) { if (forward) -it / 8 else it / 8 }
                        )
                },
                label = "stageRouter",
                modifier = Modifier.weight(1f)
            ) { stage ->
                when (stage) {
                    0 -> PasscodeScreen(
                        expectedPasscode = state.config.passcode,
                        passcodeHint = state.config.passcodeHint,
                        onKeyDigit = { digit -> viewModel.audioEngine.playKeyTap(digit) },
                        onWrongAttempt = { viewModel.audioEngine.playErrorShake() },
                        onUnlocked = {
                            viewModel.audioEngine.playUnlockChime()
                            viewModel.startMusicIfEnabled()
                            viewModel.triggerBurst(0.5f, 0.36f, count = 56)
                            viewModel.nextStage()
                        },
                        onOpenPersonalize = { viewModel.setPersonalizeOpen(true) }
                    )

                    1 -> GreetingScreen(
                        recipientName = state.config.recipientName,
                        onContinue = {
                            viewModel.triggerBurst(0.5f, 0.45f, count = 46)
                            viewModel.nextStage()
                        }
                    )

                    2 -> BalloonPopScreen(
                        words = state.config.balloonWords,
                        onPopBalloon = { nx, ny, color ->
                            viewModel.audioEngine.playBalloonPop()
                            viewModel.triggerBurst(
                                normalizedX = nx,
                                normalizedY = ny,
                                count = 36,
                                palette = listOf(color, RosePalette.BerryPrimary, RosePalette.AntiqueGold, Color.White)
                            )
                        },
                        onContinue = { viewModel.nextStage() }
                    )

                    3 -> CandleBlowScreen(
                        recipientName = state.config.recipientName,
                        onCandleExtinguished = {
                            viewModel.audioEngine.playWishShimmer()
                            viewModel.setSkyMood(SkyMood.TWILIGHT)
                            viewModel.triggerBurst(0.5f, 0.42f, count = 48)
                        },
                        onContinue = { viewModel.nextStage() }
                    )

                    4 -> RoseBouquetScreen(
                        notes = state.config.bouquetNotes,
                        onBloomBurst = {
                            viewModel.audioEngine.playUnlockChime()
                            viewModel.triggerBurst(0.5f, 0.48f, count = 48)
                        },
                        onNoteTap = { nx, ny ->
                            viewModel.audioEngine.playKeyTap(7)
                            viewModel.triggerBurst(nx, ny, count = 20)
                        },
                        onContinue = { viewModel.nextStage() }
                    )

                    5 -> PolaroidDeckScreen(
                        photos = state.config.memoryPhotos,
                        onPhotoSwiped = { viewModel.audioEngine.playKeyTap(4) },
                        onContinue = { viewModel.nextStage() }
                    )

                    6 -> EnvelopeLetterScreen(
                        recipientName = state.config.recipientName,
                        paragraphs = state.config.letterParagraphs,
                        signoff = state.config.senderSignoff,
                        onEnvelopeOpened = {
                            viewModel.audioEngine.playUnlockChime()
                            viewModel.triggerBurst(0.5f, 0.48f, count = 36)
                        },
                        onContinue = { viewModel.nextStage() }
                    )

                    else -> GiftFinaleScreen(
                        recipientName = state.config.recipientName,
                        photos = state.config.memoryPhotos,
                        onUnwrapBurst = {
                            viewModel.audioEngine.playGiftCelebration()
                            viewModel.setSkyMood(SkyMood.CELEBRATION)
                            viewModel.triggerBurst(0.5f, 0.44f, count = 78)
                        },
                        onReplay = { viewModel.replaySurprise() }
                    )
                }
            }
        }

        if (state.isPersonalizeOpen) {
            PersonalizeSheet(
                config = state.config,
                onDismiss = { viewModel.setPersonalizeOpen(false) },
                onSave = { name, code, hint, letter, signoff ->
                    viewModel.savePersonalization(name, code, hint, letter, signoff)
                },
                onReset = { viewModel.resetPersonalization() }
            )
        }
    }
}
