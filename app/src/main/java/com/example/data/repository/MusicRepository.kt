package com.example.data.repository

import com.example.data.db.MusicDao
import com.example.data.db.PlaylistItemCrossRef
import com.example.data.db.PlaylistEntity
import com.example.data.db.TrackEntity
import com.example.data.model.Playlist
import com.example.data.model.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class MusicRepository(private val dao: MusicDao) {

    val allTracks: Flow<List<Track>> = dao.getAllTracks().map { list ->
        list.map { it.toTrack() }
    }

    val favoriteTracks: Flow<List<Track>> = dao.getFavoriteTracks().map { list ->
        list.map { it.toTrack() }
    }

    val downloadedTracks: Flow<List<Track>> = dao.getDownloadedTracks().map { list ->
        list.map { it.toTrack() }
    }

    val allPlaylists: Flow<List<Playlist>> = dao.getAllPlaylists().map { list ->
        list.map { it.toPlaylist() }
    }

    fun getPlaylistWithTracks(playlistId: String): Flow<Playlist?> {
        return combine(
            dao.getAllPlaylists(),
            dao.getPlaylistTracks(playlistId),
            dao.getFavoriteTracks(),
            dao.getDownloadedTracks()
        ) { playlists, playlistTracks, favorites, downloaded ->
            val entity = playlists.find { it.id == playlistId } ?: return@combine null

            val actualTracks = when (playlistId) {
                "playlist_favorites" -> favorites.map { it.toTrack() }
                "playlist_downloaded" -> downloaded.map { it.toTrack() }
                else -> playlistTracks.map { it.toTrack() }
            }

            entity.toPlaylist().copy(tracks = actualTracks)
        }
    }

    suspend fun toggleFavorite(trackId: String, currentStatus: Boolean) {
        dao.setFavorite(trackId, !currentStatus)
    }

    suspend fun toggleFavoriteTrack(track: Track) {
        val newStatus = !track.isFavorite
        dao.insertTrack(TrackEntity.fromTrack(track.copy(isFavorite = newStatus)))
        dao.setFavorite(track.id, newStatus)
    }

    suspend fun setDownloaded(trackId: String, isDownloaded: Boolean, localPath: String?) {
        dao.setDownloaded(trackId, isDownloaded, localPath)
    }

    suspend fun incrementPlayCount(trackId: String) {
        dao.incrementPlayCount(trackId)
    }

    suspend fun createPlaylist(
        name: String,
        description: String,
        gradientStart: Long,
        gradientEnd: Long,
        iconName: String
    ): String {
        val id = "playlist_custom_" + UUID.randomUUID().toString().take(8)
        val entity = PlaylistEntity(
            id = id,
            name = name.trim().ifEmpty { "New Playlist" },
            description = description.trim(),
            coverGradientStart = gradientStart,
            coverGradientEnd = gradientEnd,
            iconName = iconName,
            createdAt = System.currentTimeMillis(),
            isSmartPlaylist = false
        )
        dao.insertPlaylist(entity)
        return id
    }

    suspend fun deletePlaylist(playlistId: String) {
        dao.deletePlaylist(playlistId)
        dao.deletePlaylistItems(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: String, trackId: String): Boolean {
        val count = dao.isTrackInPlaylist(playlistId, trackId)
        if (count > 0) return false // already in playlist

        val maxOrder = dao.getMaxSortOrder(playlistId) ?: -1
        val crossRef = PlaylistItemCrossRef(
            playlistId = playlistId,
            trackId = trackId,
            sortOrder = maxOrder + 1,
            addedAt = System.currentTimeMillis()
        )
        dao.addTrackToPlaylist(crossRef)
        return true
    }

    suspend fun addTrackToPlaylist(playlistId: String, track: Track): Boolean {
        dao.insertTrack(TrackEntity.fromTrack(track))
        return addTrackToPlaylist(playlistId, track.id)
    }

    suspend fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        dao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun reorderPlaylistTrack(playlistId: String, trackId: String, newOrder: Int) {
        dao.updateTrackOrder(playlistId, trackId, newOrder)
    }

    suspend fun saveDownloadedTrack(track: Track, localPath: String) {
        val entity = TrackEntity.fromTrack(track).copy(
            isDownloaded = true,
            localFilePath = localPath
        )
        dao.insertTrack(entity)
    }

    suspend fun removeDownloadedTrack(trackId: String) {
        dao.deleteTrack(trackId)
    }

    suspend fun ensureDefaultTracksLoaded() {
        // Remove any previously seeded dummy tracks
        dao.deletePreinstalledTracks()
    }
}
