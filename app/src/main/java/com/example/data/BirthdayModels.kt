package com.example.data

import com.squareup.moshi.JsonClass
import java.util.UUID

enum class BirthdayChapter(val label: String) {
    GIFT("Gift"),
    ANNOUNCEMENT("Celebrate"),
    CAKE("Wish"),
    BALLOONS("Balloons"),
    MEMORIES("Memories"),
    LETTER("Letter"),
    FINALE("Finale"),
}

@JsonClass(generateAdapter = true)
data class MemoryItem(
    val id: String = UUID.randomUUID().toString(),
    val caption: String,
    val dateLabel: String,
    val bundledKey: String? = null,
    val localPath: String? = null,
    val rotationDeg: Float = 0f,
)

@JsonClass(generateAdapter = true)
data class BirthdayConfig(
    val recipientName: String = "Hritik",
    val senderSignOff: String = "With all my heart",
    val paletteId: String = "velvet_wine",
    val greetingNote: String = "Here’s to another radiant year of laughter, late-night talks, soft golden sunsets, and dreams turning real. Today belongs completely to you.",
    val balloonMessages: List<String> = defaultBalloonMessages,
    val letterBody: String = defaultLetterBody,
    val memories: List<MemoryItem> = defaultMemories,
) {
    companion object {
        val defaultBalloonMessages: List<String> = listOf(
            "Your smile has a quiet magic that lights up every single room you walk into.",
            "May this year bring adventures that leave you breathless and mornings that feel calm.",
            "Thank you for being effortlessly kind, endlessly thoughtful, and wonderfully you.",
            "Wishing you warm coffee, golden skies, good music, and zero reasons to rush.",
            "Every ordinary moment feels a little more special when shared with you.",
            "Keep dreaming big — the very best chapters of your story are still ahead!",
        )

        val defaultLetterBody: String =
            "My dearest Hritik,\n\n" +
            "Happy Birthday! I wanted to make a quiet little corner of the world just for you today — something soft, warm, and filled with everything that reminds me of how bright you make life.\n\n" +
            "Thank you for the laughs that come easy, the warmth you carry so naturally, and the way you make even simple days feel like memories worth framing.\n\n" +
            "May this new chapter wrap you in good health, unexpected joys, deep peace, and dreams that unfold even more beautifully than you imagined.\n\n" +
            "Never forget how truly cherished you are — today and on every ordinary day in between."

        val defaultMemories: List<MemoryItem> = listOf(
            MemoryItem(
                id = "mem_sunset",
                caption = "Chasing lavender & gold skies",
                dateLabel = "Golden Hour",
                bundledKey = "sunset",
                rotationDeg = -2.8f,
            ),
            MemoryItem(
                id = "mem_sparklers",
                caption = "Sparklers & midnight wishes",
                dateLabel = "Favorite Night",
                bundledKey = "sparklers",
                rotationDeg = 2.4f,
            ),
            MemoryItem(
                id = "mem_flowers",
                caption = "Soft blooms & handwritten notes",
                dateLabel = "Always Cherished",
                bundledKey = "flowers",
                rotationDeg = -1.6f,
            ),
        )
    }
}
