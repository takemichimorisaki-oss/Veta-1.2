package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_tracks")
data class SavedTrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val folderName: String,
    val durationMs: Long,
    val uriString: String,
    val artworkUri: String?,
    val sourceType: String,
    val isVideo: Boolean,
    val remoteTrackId: String?,
    val createdAt: Long,
)

@Entity(tableName = "favorite_tracks")
data class FavoriteTrackEntity(
    @PrimaryKey val trackId: String,
    val addedAt: Long,
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long,
)

@Entity(tableName = "playlist_tracks", primaryKeys = ["playlistId", "trackId"])
data class PlaylistTrackCrossRef(
    val playlistId: Long,
    val trackId: String,
    val addedAt: Long,
)

@Entity(tableName = "listening_history")
data class ListeningHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uriString: String,
    val artworkUri: String?,
    val sourceType: String,
    val playedAtMs: Long,
    val dayKey: String,
    val listenedMs: Long,
)

@Entity(tableName = "saved_videos")
data class SavedVideoEntity(
    @PrimaryKey val uriString: String,
    val title: String,
    val durationMs: Long,
    val lastPositionMs: Long,
    val addedAt: Long,
)

@Entity(tableName = "custom_themes")
data class CustomThemeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val backgroundHex: Long,
    val textHex: Long,
    val buttonHex: Long,
    val iconHex: Long,
    val barHex: Long,
    val cardHex: Long,
    val progressHex: Long,
    val createdAt: Long,
)

@Entity(tableName = "track_overrides")
data class TrackOverrideEntity(
    @PrimaryKey val trackId: String,
    val customTitle: String? = null,
    val customArtist: String? = null,
    val customAlbum: String? = null,
    val customGenre: String? = null,
    val customArtworkUri: String? = null,
    val isHidden: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
)
