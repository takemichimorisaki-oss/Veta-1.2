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
}
