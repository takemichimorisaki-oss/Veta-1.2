package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicDao {
    @Query("SELECT * FROM saved_tracks ORDER BY createdAt DESC")
    fun observeSavedTracks(): Flow<List<SavedTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedTrack(track: SavedTrackEntity)

    @Query("DELETE FROM saved_tracks WHERE id = :id")
    suspend fun deleteSavedTrack(id: String)

    // Favorites
    @Query("SELECT trackId FROM favorite_tracks")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(fav: FavoriteTrackEntity)

    @Query("DELETE FROM favorite_tracks WHERE trackId = :trackId")
    suspend fun removeFavorite(trackId: String)

    // Playlists
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Long)

    @Query("SELECT * FROM playlist_tracks ORDER BY addedAt ASC")
    fun observePlaylistRefs(): Flow<List<PlaylistTrackCrossRef>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addTrackToPlaylist(ref: PlaylistTrackCrossRef)

    @Query("DELETE FROM playlist_tracks WHERE playlistId = :playlistId AND trackId = :trackId")
    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String)

    // History & Stats
    @Insert
    suspend fun insertHistory(entry: ListeningHistoryEntity)

    @Query("SELECT COUNT(*) FROM listening_history")
    fun observeTotalPlays(): Flow<Int>

    @Query("SELECT COALESCE(SUM(listenedMs), 0) FROM listening_history")
    fun observeTotalListenedMs(): Flow<Long>

    @Query("SELECT COUNT(*) FROM listening_history WHERE dayKey = :dayKey")
    fun observePlayedToday(dayKey: String): Flow<Int>

    @Query("SELECT * FROM listening_history ORDER BY playedAtMs DESC LIMIT 25")
    fun observeRecentHistory(): Flow<List<ListeningHistoryEntity>>

    // Local Videos
    @Query("SELECT * FROM saved_videos ORDER BY addedAt DESC")
    fun observeSavedVideos(): Flow<List<SavedVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVideo(video: SavedVideoEntity)

    @Query("UPDATE saved_videos SET lastPositionMs = :positionMs, durationMs = :durationMs WHERE uriString = :uriString")
    suspend fun updateVideoPosition(uriString: String, positionMs: Long, durationMs: Long)

    @Query("DELETE FROM saved_videos WHERE uriString = :uriString")
    suspend fun deleteSavedVideo(uriString: String)

    // Saved Custom Themes
    @Query("SELECT * FROM custom_themes ORDER BY createdAt DESC")
    fun observeCustomThemes(): Flow<List<CustomThemeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomTheme(theme: CustomThemeEntity): Long

    @Query("DELETE FROM custom_themes WHERE id = :themeId")
    suspend fun deleteCustomTheme(themeId: Long)

    // Track Overrides (custom cover, tags, rename, hide)
    @Query("SELECT * FROM track_overrides")
    fun observeTrackOverrides(): Flow<List<TrackOverrideEntity>>

    @Query("SELECT * FROM track_overrides WHERE trackId = :trackId LIMIT 1")
    suspend fun getTrackOverride(trackId: String): TrackOverrideEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrackOverride(overrideEntity: TrackOverrideEntity)

    @Query("UPDATE track_overrides SET isHidden = 0")
    suspend fun unhideAllTracks()

    @Query("DELETE FROM track_overrides WHERE trackId = :trackId")
    suspend fun deleteTrackOverride(trackId: String)
}
