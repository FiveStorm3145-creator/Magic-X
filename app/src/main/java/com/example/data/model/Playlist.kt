package com.example.data.model

data class Playlist(
    val id: String,
    val name: String,
    val description: String,
    val coverGradientStart: Long = 0xFF8B5CF6,
    val coverGradientEnd: Long = 0xFF06B6D4,
    val iconName: String = "playlist",
    val createdAt: Long = System.currentTimeMillis(),
    val isSmartPlaylist: Boolean = false,
    val tracks: List<Track> = emptyList()
) {
    val trackCount: Int
        get() = tracks.size

    val totalDurationMs: Long
        get() = tracks.sumOf { it.durationMs }

    val formattedTotalDuration: String
        get() {
            val totalSeconds = totalDurationMs / 1000
            val minutes = totalSeconds / 60
            val hours = minutes / 60
            val remainingMins = minutes % 60
            return if (hours > 0) {
                "%d hr %d min".format(hours, remainingMins)
            } else {
                "%d min".format(remainingMins)
            }
        }
}
