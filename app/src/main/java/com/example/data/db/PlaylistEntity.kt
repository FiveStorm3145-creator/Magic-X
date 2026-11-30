package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Playlist

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val coverGradientStart: Long,
    val coverGradientEnd: Long,
    val iconName: String,
    val createdAt: Long,
    val isSmartPlaylist: Boolean
) {
    fun toPlaylist(): Playlist = Playlist(
        id = id,
        name = name,
        description = description,
        coverGradientStart = coverGradientStart,
        coverGradientEnd = coverGradientEnd,
        iconName = iconName,
        createdAt = createdAt,
        isSmartPlaylist = isSmartPlaylist
    )

    companion object {
        fun fromPlaylist(playlist: Playlist): PlaylistEntity = PlaylistEntity(
            id = playlist.id,
            name = playlist.name,
            description = playlist.description,
            coverGradientStart = playlist.coverGradientStart,
            coverGradientEnd = playlist.coverGradientEnd,
            iconName = playlist.iconName,
            createdAt = playlist.createdAt,
            isSmartPlaylist = playlist.isSmartPlaylist
        )
    }
}
