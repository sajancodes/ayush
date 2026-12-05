package com.ayush.birthdaysurprise.data

import android.content.Context
import com.ayush.birthdaysurprise.model.SurpriseConfig

class SurpriseRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadConfig(): SurpriseConfig {
        val defaultConfig = SurpriseConfig()
        val recipient = prefs.getString(KEY_RECIPIENT, null)?.takeIf { it.isNotBlank() }
            ?: defaultConfig.recipientName
        val passcode = prefs.getString(KEY_PASSCODE, null)
            ?.takeIf { it.length == 4 && it.all(Char::isDigit) }
            ?: defaultConfig.passcode
        val hint = prefs.getString(KEY_HINT, null)?.takeIf { it.isNotBlank() }
            ?: defaultConfig.passcodeHint
        val signoff = prefs.getString(KEY_SIGNOFF, null)?.takeIf { it.isNotBlank() }
            ?: defaultConfig.senderSignoff
        val letterRaw = prefs.getString(KEY_LETTER, null)
        val paragraphs = if (!letterRaw.isNullOrBlank()) {
            letterRaw.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            defaultConfig.letterParagraphs
        }

        return defaultConfig.copy(
            recipientName = recipient,
            passcode = passcode,
            passcodeHint = hint,
            letterParagraphs = paragraphs.ifEmpty { defaultConfig.letterParagraphs },
            senderSignoff = signoff
        )
    }

    fun saveConfig(config: SurpriseConfig) {
        prefs.edit()
            .putString(KEY_RECIPIENT, config.recipientName.trim())
            .putString(KEY_PASSCODE, config.passcode)
            .putString(KEY_HINT, config.passcodeHint.trim())
            .putString(KEY_LETTER, config.letterParagraphs.joinToString("\n\n"))
            .putString(KEY_SIGNOFF, config.senderSignoff.trim())
            .apply()
    }

    fun resetToDefaults(): SurpriseConfig {
        prefs.edit().clear().apply()
        return SurpriseConfig()
    }

    private companion object {
        const val PREFS_NAME = "ayush_anniversary_surprise_prefs_v2"
        const val KEY_RECIPIENT = "recipient_name"
        const val KEY_PASSCODE = "passcode"
        const val KEY_HINT = "passcode_hint"
        const val KEY_LETTER = "letter_paragraphs"
        const val KEY_SIGNOFF = "sender_signoff"
    }
}
