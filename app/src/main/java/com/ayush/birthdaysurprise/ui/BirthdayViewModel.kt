package com.ayush.birthdaysurprise.ui

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ayush.birthdaysurprise.audio.MusicBoxAudioEngine
import com.ayush.birthdaysurprise.data.SurpriseRepository
import com.ayush.birthdaysurprise.model.BurstRequest
import com.ayush.birthdaysurprise.model.SkyMood
import com.ayush.birthdaysurprise.model.SurpriseConfig
import com.ayush.birthdaysurprise.model.SurpriseUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BirthdayViewModel(
    private val repository: SurpriseRepository,
    val audioEngine: MusicBoxAudioEngine = MusicBoxAudioEngine()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SurpriseUiState(config = repository.loadConfig())
    )
    val uiState: StateFlow<SurpriseUiState> = _uiState.asStateFlow()

    fun goToStage(index: Int) {
        val clamped = index.coerceIn(0, _uiState.value.totalStages - 1)
        val mood = when (clamped) {
            7 -> SkyMood.CELEBRATION
            else -> SkyMood.PASTEL
        }
        _uiState.update { it.copy(stageIndex = clamped, skyMood = mood) }
    }

    fun nextStage() = goToStage(_uiState.value.stageIndex + 1)

    fun previousStage() {
        val prev = (_uiState.value.stageIndex - 1).coerceAtLeast(0)
        goToStage(prev)
    }

    fun setSkyMood(mood: SkyMood) {
        _uiState.update { it.copy(skyMood = mood) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        audioEngine.setEnabled(next)
        if (next && _uiState.value.stageIndex > 0) {
            audioEngine.startAmbientMelody()
        }
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun startMusicIfEnabled() {
        if (_uiState.value.soundEnabled) {
            audioEngine.startAmbientMelody()
        }
    }

    fun triggerBurst(
        normalizedX: Float = 0.5f,
        normalizedY: Float = 0.45f,
        count: Int = 40,
        palette: List<Color> = BurstRequest().palette
    ) {
        _uiState.update {
            it.copy(
                latestBurst = BurstRequest(
                    normalizedX = normalizedX,
                    normalizedY = normalizedY,
                    count = count,
                    palette = palette
                )
            )
        }
    }

    fun setPersonalizeOpen(open: Boolean) {
        _uiState.update { it.copy(isPersonalizeOpen = open) }
    }

    fun savePersonalization(
        recipientName: String,
        passcode: String,
        hint: String,
        letterText: String,
        signoff: String
    ) {
        val cleanCode = passcode.filter(Char::isDigit).take(4).padEnd(4, '0')
        val paragraphs = letterText
            .split("\n\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val updated = _uiState.value.config.copy(
            recipientName = recipientName.trim().ifEmpty { "Geeta" },
            passcode = cleanCode,
            passcodeHint = hint.trim().ifEmpty { "Our special four-digit anniversary date" },
            letterParagraphs = paragraphs.ifEmpty { _uiState.value.config.letterParagraphs },
            senderSignoff = signoff.trim().ifEmpty { "Forever & always yours,\nAayush" }
        )
        repository.saveConfig(updated)
        _uiState.update { it.copy(config = updated, isPersonalizeOpen = false) }
    }

    fun resetPersonalization() {
        val defaults = repository.resetToDefaults()
        _uiState.update { it.copy(config = defaults, isPersonalizeOpen = false) }
    }

    fun replaySurprise() {
        _uiState.update { it.copy(stageIndex = 0, skyMood = SkyMood.PASTEL) }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}

class BirthdayViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BirthdayViewModel(SurpriseRepository(context.applicationContext)) as T
    }
}
