package com.example.data.db

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "playlist_items",
    primaryKeys = ["playlistId", "trackId"],
    indices = [Index(value = ["playlistId"]), Index(value = ["trackId"])]
)
data class PlaylistItemCrossRef(
    val playlistId: String,
    val trackId: String,
    val sortOrder: Int = 0,
    val addedAt: Long = System.currentTimeMillis()
)
