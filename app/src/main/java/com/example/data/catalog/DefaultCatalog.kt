package com.example.data.catalog

import com.example.data.db.PlaylistItemCrossRef
import com.example.data.db.PlaylistEntity
import com.example.data.db.TrackEntity

object DefaultCatalog {
    // Zero pre-installed offline songs as requested - tracks will be streamed and downloaded via the app
    val initialTracks: List<TrackEntity> = emptyList()

    val initialPlaylists: List<PlaylistEntity> = emptyList()

    val initialPlaylistItems: List<PlaylistItemCrossRef> = emptyList()
}
