package com.ayush.birthdaysurprise.model

import androidx.compose.ui.graphics.Color

enum class SkyMood {
    PASTEL,
    TWILIGHT,
    CELEBRATION
}

object HdArtAssets {
    const val PADLOCK = "art/hd_heart_padlock.jpg"
    const val ANNIVERSARY_HERO = "art/hd_anniversary_hero.jpg"
    const val ANNIVERSARY_CAKE = "art/hd_anniversary_cake.jpg"
    const val ROSE_BOUQUET = "art/hd_rose_bouquet.jpg"
    const val WAX_ENVELOPE = "art/hd_wax_envelope.jpg"
    const val LUXURY_GIFTBOX = "art/hd_luxury_giftbox.jpg"
}

data class MemoryPhoto(
    val id: Int,
    val assetPath: String,
    val caption: String,
    val subCaption: String,
    val tiltDegrees: Float
)

data class BurstRequest(
    val id: Long = System.nanoTime(),
    val normalizedX: Float = 0.5f,
    val normalizedY: Float = 0.5f,
    val count: Int = 40,
    val palette: List<Color> = listOf(
        Color(0xFFBE185D),
        Color(0xFFF472B6),
        Color(0xFFD4A359),
        Color(0xFFFBCFE8),
        Color(0xFFE11D48)
    )
)

data class SurpriseConfig(
    val recipientName: String = "Geeta",
    val passcode: String = "1206",
    val passcodeHint: String = "Our special four-digit anniversary date",
    val balloonWords: List<String> = listOf("Forever", "starts", "with", "you"),
    val bouquetNotes: List<String> = listOf(
        "Every year with you is my favorite",
        "Still falling for you every day",
        "My heart, my home, my always",
        "Forever feels too short with you",
        "Cheers to us & every tomorrow",
        "So lucky to love you, Geeta"
    ),
    val letterParagraphs: List<String> = listOf(
        "Happy Anniversary, Nani — to the one who has turned every ordinary day of my life into my favorite story.",
        "Looking back at every laugh we have shared, every quiet evening together, and every place we have stood side by side, my heart only grows fuller knowing I get to love you.",
        "Thank you for your tenderness, your patience, and the effortless way you make the world feel softer and brighter just by holding my hand.",
        "Here is to every memory behind us and every beautiful chapter still waiting ahead. I choose you today, tomorrow, and for all of our years to come."
    ),
    val senderSignoff: String = "Forever & always yours,\nAayush",
    val memoryPhotos: List<MemoryPhoto> = DefaultSurpriseData.photos
)

data class SurpriseUiState(
    val stageIndex: Int = 0,
    val skyMood: SkyMood = SkyMood.PASTEL,
    val soundEnabled: Boolean = true,
    val isPersonalizeOpen: Boolean = false,
    val config: SurpriseConfig = SurpriseConfig(),
    val latestBurst: BurstRequest? = null
) {
    val totalStages: Int get() = 8
}

object DefaultSurpriseData {
    val photos: List<MemoryPhoto> = listOf(
        MemoryPhoto(
            id = 1,
            assetPath = "photos/memory_01.jpg",
            caption = "Your laugh is my favorite sound",
            subCaption = "Misty hills & endless smiles",
            tiltDegrees = -3.2f
        ),
        MemoryPhoto(
            id = 2,
            assetPath = "photos/memory_02.jpg",
            caption = "Every moment feels like magic",
            subCaption = "Flowers for my favorite heart",
            tiltDegrees = 2.6f
        ),
        MemoryPhoto(
            id = 3,
            assetPath = "photos/memory_03.jpg",
            caption = "Twin hearts in blush pink",
            subCaption = "My favorite smile in the world",
            tiltDegrees = -2.1f
        ),
        MemoryPhoto(
            id = 4,
            assetPath = "photos/memory_04.jpg",
            caption = "Home is wherever you are",
            subCaption = "Always held close",
            tiltDegrees = 3.4f
        ),
        MemoryPhoto(
            id = 5,
            assetPath = "photos/memory_05.jpg",
            caption = "Quiet moments, endless peace",
            subCaption = "Right beside each other",
            tiltDegrees = -2.5f
        ),
        MemoryPhoto(
            id = 6,
            assetPath = "photos/memory_06.jpg",
            caption = "Walking through life side by side",
            subCaption = "Hand in hand under clear skies",
            tiltDegrees = 2.0f
        ),
        MemoryPhoto(
            id = 7,
            assetPath = "photos/memory_07.jpg",
            caption = "My favorite place to rest",
            subCaption = "Warmth in every glance",
            tiltDegrees = -3.1f
        ),
        MemoryPhoto(
            id = 8,
            assetPath = "photos/memory_08.jpg",
            caption = "You fill every day with joy",
            subCaption = "Little hearts everywhere",
            tiltDegrees = 2.3f
        ),
        MemoryPhoto(
            id = 9,
            assetPath = "photos/memory_09.jpg",
            caption = "So lucky to call you mine",
            subCaption = "Today and every tomorrow",
            tiltDegrees = -1.8f
        ),
        MemoryPhoto(
            id = 10,
            assetPath = "photos/memory_10.jpg",
            caption = "Above the clouds with you",
            subCaption = "Right where I belong",
            tiltDegrees = 2.8f
        )
    )
}
