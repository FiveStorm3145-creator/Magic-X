package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Track

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val genre: String,
    val mood: String,
    val streamUrl: String,
    val coverUrl: String,
    val coverGradientStart: Long,
    val coverGradientEnd: Long,
    val bitrate: String,
    val bpm: Int,
    val acousticEnergy: Float,
    val acousticValence: Float,
    val isDownloaded: Boolean,
    val localFilePath: String?,
    val isFavorite: Boolean,
    val playCount: Int,
    val lyrics: String,
    val releaseYear: String
) {
    fun toTrack(recommendationReason: String = "", matchScore: Int = 0): Track = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationMs = durationMs,
        genre = genre,
        mood = mood,
        streamUrl = streamUrl,
        coverUrl = coverUrl,
        coverGradientStart = coverGradientStart,
        coverGradientEnd = coverGradientEnd,
        bitrate = bitrate,
        bpm = bpm,
        acousticEnergy = acousticEnergy,
        acousticValence = acousticValence,
        isDownloaded = isDownloaded,
        localFilePath = localFilePath,
        isFavorite = isFavorite,
        playCount = playCount,
        lyrics = lyrics,
        releaseYear = releaseYear,
        recommendationReason = recommendationReason,
        matchScore = matchScore
    )

    companion object {
        fun fromTrack(track: Track): TrackEntity = TrackEntity(
            id = track.id,
            title = track.title,
            artist = track.artist,
            album = track.album,
            durationMs = track.durationMs,
            genre = track.genre,
            mood = track.mood,
            streamUrl = track.streamUrl,
            coverUrl = track.coverUrl,
            coverGradientStart = track.coverGradientStart,
            coverGradientEnd = track.coverGradientEnd,
            bitrate = track.bitrate,
            bpm = track.bpm,
            acousticEnergy = track.acousticEnergy,
            acousticValence = track.acousticValence,
            isDownloaded = track.isDownloaded,
            localFilePath = track.localFilePath,
            isFavorite = track.isFavorite,
            playCount = track.playCount,
            lyrics = track.lyrics,
            releaseYear = track.releaseYear
        )
    }
}
