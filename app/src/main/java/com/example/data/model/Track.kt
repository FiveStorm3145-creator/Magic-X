package com.example.data.model

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val genre: String,
    val mood: String,
    val streamUrl: String,
    val coverUrl: String,
    val coverGradientStart: Long = 0xFF7928CA,
    val coverGradientEnd: Long = 0xFFFF0080,
    val bitrate: String = "320 kbps HQ",
    val bpm: Int = 120,
    val acousticEnergy: Float = 0.7f,
    val acousticValence: Float = 0.6f,
    val isDownloaded: Boolean = false,
    val localFilePath: String? = null,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val lyrics: String = "",
    val releaseYear: String = "2024",
    val recommendationReason: String = "",
    val matchScore: Int = 0
) {
    fun formattedDuration(): String {
        val totalSeconds = durationMs / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%d:%02d".format(minutes, seconds)
    }

    val durationFormatted: String
        get() = formattedDuration()

    val isLossless: Boolean
        get() = bitrate.contains("Lossless", ignoreCase = true) || bitrate.contains("FLAC", ignoreCase = true)
}

enum class AudioQuality(val label: String, val bitrateKbps: Int, val description: String) {
    DATA_SAVER("Data Saver", 96, "96 kbps AAC • Minimal data usage"),
    HIGH_QUALITY("High Quality", 320, "320 kbps MP3 • Crystal clear studio sound"),
    LOSSLESS("Lossless Master", 1411, "24-bit / 96kHz FLAC • Bit-perfect audio")
}

enum class PlaybackState {
    IDLE,
    BUFFERING,
    PLAYING,
    PAUSED,
    ERROR
}

enum class RepeatMode {
    NONE,
    ALL,
    ONE
}
