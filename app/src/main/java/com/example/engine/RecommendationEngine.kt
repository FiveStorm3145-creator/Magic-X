package com.example.engine

import com.example.data.model.TasteProfile
import com.example.data.model.Track
import kotlin.math.abs
import kotlin.math.roundToInt

class RecommendationEngine {

    /**
     * Scores a track against the user's taste profile from 0 to 100.
     */
    fun calculateScore(track: Track, profile: TasteProfile): Int {
        var score = 0f

        // 1. Genre Score (0 - 40 points)
        if (profile.favoriteGenres.contains(track.genre)) {
            score += 40f
        } else {
            // Partial match on related acoustic genres
            val relatedBonus = when (track.genre) {
                "Synthwave", "Cyberpunk" -> 20f
                "Lo-Fi", "Ambient", "Acoustic" -> 20f
                "Deep House" -> 15f
                else -> 10f
            }
            score += relatedBonus
        }

        // 2. Mood Alignment (0 - 25 points)
        if (profile.preferredMoods.contains(track.mood)) {
            score += 25f
        } else {
            score += 10f
        }

        // 3. Acoustic Profile Distance (0 - 25 points)
        val energyDelta = abs(track.acousticEnergy - profile.targetEnergy)
        val valenceDelta = abs(track.acousticValence - profile.targetValence)
        val acousticScore = (1f - (energyDelta * 0.5f + valenceDelta * 0.5f)).coerceIn(0f, 1f) * 25f
        score += acousticScore

        // 4. Play count & familiarity bonus (0 - 10 points)
        val affinityBonus = (track.playCount.coerceAtMost(10) / 10f) * 5f
        val favoriteBonus = if (track.isFavorite) 5f else 0f
        score += affinityBonus + favoriteBonus

        return score.roundToInt().coerceIn(40, 99)
    }

    /**
     * Generates the personalized "Made For You Daily Mix"
     */
    fun getDailyMix(allTracks: List<Track>, profile: TasteProfile): List<Track> {
        if (allTracks.isEmpty()) return emptyList()

        return allTracks
            .map { track ->
                val score = calculateScore(track, profile)
                val reason = when {
                    track.isFavorite -> "In your Heavy Rotation"
                    score >= 90 -> "98% Match • Matches your sonic vibe"
                    profile.favoriteGenres.contains(track.genre) -> "Because you love ${track.genre}"
                    profile.preferredMoods.contains(track.mood) -> "Curated for ${track.mood}"
                    else -> "Trending in high fidelity"
                }
                track.copy(recommendationReason = reason, matchScore = score)
            }
            .sortedByDescending { it.matchScore + if (it.isFavorite) 15 else 0 }
    }

    /**
     * Generates "Discovery Radar" - focuses on songs with high affinity that user hasn't overplayed
     */
    fun getDiscoveryRadar(allTracks: List<Track>, profile: TasteProfile): List<Track> {
        return allTracks
            .filter { it.playCount < 20 }
            .map { track ->
                val score = calculateScore(track, profile)
                val reason = "Discovery Radar • ${score}% Match"
                track.copy(recommendationReason = reason, matchScore = score)
            }
            .sortedByDescending { it.matchScore }
    }

    /**
     * Generates recommendations matching a specific mood filter
     */
    fun getMoodMix(allTracks: List<Track>, mood: String, profile: TasteProfile): List<Track> {
        return allTracks
            .filter { it.mood.equals(mood, ignoreCase = true) || mood == "All" }
            .map { track ->
                val score = calculateScore(track, profile)
                val reason = "Perfect for ${track.mood} • ${track.bpm} BPM"
                track.copy(recommendationReason = reason, matchScore = score)
            }
            .sortedByDescending { it.matchScore }
    }

    /**
     * Recommends tracks similar to a currently playing track ("Song Radio")
     */
    fun getSimilarTracks(currentTrack: Track, allTracks: List<Track>, profile: TasteProfile): List<Track> {
        return allTracks
            .filter { it.id != currentTrack.id }
            .map { candidate ->
                var similarity = 0
                if (candidate.genre == currentTrack.genre) similarity += 45
                if (candidate.mood == currentTrack.mood) similarity += 25
                val energyDelta = abs(candidate.acousticEnergy - currentTrack.acousticEnergy)
                similarity += ((1f - energyDelta) * 30).toInt()
                val score = similarity.coerceIn(50, 99)
                candidate.copy(
                    recommendationReason = "Similar to ${currentTrack.title} (${currentTrack.genre})",
                    matchScore = score
                )
            }
            .sortedByDescending { it.matchScore }
    }
}
