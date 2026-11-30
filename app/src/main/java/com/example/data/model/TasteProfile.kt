package com.example.data.model

data class TasteProfile(
    val favoriteGenres: Set<String> = setOf("Synthwave", "Lo-Fi", "Cyberpunk", "Indie Pop", "Ambient"),
    val preferredMoods: Set<String> = setOf("Chill", "Focus", "Late Night", "Workout"),
    val targetEnergy: Float = 0.65f,
    val targetValence: Float = 0.60f,
    val targetAcousticness: Float = 0.40f,
    val preferredQuality: AudioQuality = AudioQuality.HIGH_QUALITY,
    val offlineOnlyMode: Boolean = false,
    val listeningMinutesToday: Int = 42,
    val totalSongsPlayed: Int = 128
)

enum class EqualizerPreset(
    val title: String,
    val description: String,
    val bands: List<Float> // 5 bands: 60Hz, 230Hz, 910Hz, 3600Hz, 14000Hz (range -10 to +10 dB)
) {
    FLAT("Flat (Neutral)", "Balanced reference studio curve", listOf(0f, 0f, 0f, 0f, 0f)),
    BASS_BOOST("Bass Boost", "Deep resonant low-end punch", listOf(7f, 5f, 1f, 0f, 0f)),
    VOCAL_BOOSTER("Vocal Clarity", "Crisp prominent vocal presence", listOf(-1f, 2f, 6f, 4f, 2f)),
    ELECTRONIC("Electronic / Dance", "V-shaped curve with snappy treble", listOf(6f, 3f, -1f, 4f, 6f)),
    ROCK("Rock & Metal", "Punchy kicks, crisp guitars and crash", listOf(5f, 3f, -2f, 3f, 5f)),
    ACOUSTIC("Acoustic Warmth", "Lush mids and warm string harmonics", listOf(3f, 4f, 3f, 2f, 1f)),
    NIGHT_LISTENING("Night Mode", "Tamed transients for relaxed ears", listOf(2f, 1f, -1f, -2f, -4f))
}
