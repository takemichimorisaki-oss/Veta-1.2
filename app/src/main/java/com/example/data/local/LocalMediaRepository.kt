package com.example.data.local

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.data.model.ListeningStats
import com.example.data.model.Playlist
import com.example.data.model.Track
import com.example.data.model.TrackSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LocalMediaRepository(
    private val context: Context,
    private val musicDao: MusicDao,
) {
    private val mediaStoreTracks = MutableStateFlow<List<Track>>(emptyList())

    val allLibraryTracks: Flow<List<Track>> = combine(
        mediaStoreTracks,
        musicDao.observeSavedTracks(),
    ) { deviceTracks, savedEntities ->
        val savedTracks = savedEntities.map { it.toDomain() }
        val existingIds = savedTracks.map { it.id }.toSet()
        savedTracks + deviceTracks.filterNot { it.id in existingIds }
    }

    val playlists: Flow<List<Playlist>> = combine(
        musicDao.observePlaylists(),
        musicDao.observePlaylistRefs(),
    ) { entities, refs ->
        val grouped = refs.groupBy { it.playlistId }
        entities.map { entity ->
            Playlist(
                id = entity.id,
                name = entity.name,
                trackIds = grouped[entity.id].orEmpty().map { it.trackId },
                createdAt = entity.createdAt,
            )
        }
    }

    val recentTracks: Flow<List<Track>> = musicDao.observeRecentHistory().map { list ->
        list.distinctBy { it.trackId }.map { item ->
            Track(
                id = item.trackId,
                title = item.title,
                artist = item.artist,
                album = item.album,
                folderName = "Recientes",
                durationMs = item.durationMs,
                uriString = item.uriString,
                artworkUri = item.artworkUri,
                source = runCatching { TrackSource.valueOf(item.sourceType) }
                    .getOrDefault(TrackSource.LOCAL_MEDIASTORE),
                dateAddedSec = item.playedAtMs / 1000L,
            )
        }
    }

    fun observeStats(): Flow<ListeningStats> {
        val todayKey = currentDayKey()
        return combine(
            musicDao.observeTotalPlays(),
            musicDao.observeTotalListenedMs(),
            musicDao.observePlayedToday(todayKey),
            allLibraryTracks,
        ) { plays, totalMs, todayPlays, tracks ->
            ListeningStats(
                totalPlays = plays,
                listeningMinutes = (totalMs / 60_000L).toInt(),
                playedToday = todayPlays,
                localSongsCount = tracks.size,
            )
        }
    }

    suspend fun scanDeviceAudio() = withContext(Dispatchers.IO) {
        val found = mutableListOf<Track>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DATE_ADDED,
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                sortOrder,
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

                while (cursor.moveToNext()) {
                    val mediaId = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol).orEmpty().ifBlank { "Pista sin título" }
                    val artist = cursor.getString(artistCol).orEmpty()
                        .let { if (it == "<unknown>" || it.isBlank()) "Artista desconocido" else it }
                    val album = cursor.getString(albumCol).orEmpty().ifBlank { "Álbum local" }
                    val albumId = cursor.getLong(albumIdCol)
                    val duration = cursor.getLong(durCol)
                    if (duration < 5_000L) continue
                    val path = cursor.getString(dataCol).orEmpty()
                    val folder = path.substringBeforeLast('/', "").substringAfterLast('/', "Música")
                    val dateAdded = cursor.getLong(dateCol)

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        mediaId,
                    )
                    val artUri = ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"),
                        albumId,
                    ).toString()

                    found += Track(
                        id = "ms_$mediaId",
                        title = title,
                        artist = artist,
                        album = album,
                        folderName = folder.ifBlank { "Música" },
                        durationMs = duration,
                        uriString = contentUri.toString(),
                        artworkUri = artUri,
                        source = TrackSource.LOCAL_MEDIASTORE,
                        dateAddedSec = dateAdded,
                    )
                }
            }
        }
        mediaStoreTracks.value = found
    }

    suspend fun importAudioUris(uris: List<Uri>): Int = withContext(Dispatchers.IO) {
        var imported = 0
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            val displayName = resolveDisplayName(uri) ?: "Audio importado"
            val meta = extractMetadata(uri)
            val entity = SavedTrackEntity(
                id = "imp_${uri.toString().hashCode()}_${System.currentTimeMillis()}",
                title = meta.first ?: displayName.substringBeforeLast('.'),
                artist = meta.second ?: "Archivo Local",
                album = meta.third ?: "Importados",
                folderName = "Importados",
                durationMs = meta.fourth,
                uriString = uri.toString(),
                artworkUri = null,
                sourceType = TrackSource.IMPORTED_FILE.name,
                isVideo = meta.fifth,
                remoteTrackId = null,
                createdAt = System.currentTimeMillis(),
            )
            musicDao.insertSavedTrack(entity)
            imported++
        }
        imported
    }

    suspend fun saveDownloadedTrack(
        remoteId: String,
        title: String,
        artist: String,
        album: String,
        durationMs: Long,
        localFile: File,
        artworkUrl: String?,
    ) {
        musicDao.insertSavedTrack(
            SavedTrackEntity(
                id = "dl_$remoteId",
                title = title,
                artist = artist,
                album = album,
                folderName = "Descargas",
                durationMs = durationMs,
                uriString = Uri.fromFile(localFile).toString(),
                artworkUri = artworkUrl,
                sourceType = TrackSource.DOWNLOADED_STREAM.name,
                isVideo = false,
                remoteTrackId = remoteId,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun removeSavedTrack(track: Track) {
        if (track.source == TrackSource.DOWNLOADED_STREAM || track.source == TrackSource.IMPORTED_FILE) {
            if (track.source == TrackSource.DOWNLOADED_STREAM) {
                runCatching { Uri.parse(track.uriString).path?.let { File(it).delete() } }
            }
            musicDao.deleteSavedTrack(track.id)
        }
    }

    suspend fun createPlaylist(name: String): Long {
        return musicDao.insertPlaylist(
            PlaylistEntity(name = name.trim(), createdAt = System.currentTimeMillis()),
        )
    }

    suspend fun deletePlaylist(playlistId: Long) {
        musicDao.deletePlaylist(playlistId)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: String) {
        musicDao.addTrackToPlaylist(
            PlaylistTrackCrossRef(
                playlistId = playlistId,
                trackId = trackId,
                addedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: String) {
        musicDao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun recordPlay(track: Track, listenedMs: Long) {
        musicDao.insertHistory(
            ListeningHistoryEntity(
                trackId = track.id,
                title = track.title,
                artist = track.artist,
                album = track.album,
                durationMs = track.durationMs,
                uriString = track.uriString,
                artworkUri = track.artworkUri,
                sourceType = track.source.name,
                playedAtMs = System.currentTimeMillis(),
                dayKey = currentDayKey(),
                listenedMs = listenedMs.coerceAtLeast(0L),
            ),
        )
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    private data class AudioMeta(
        val first: String?,
        val second: String?,
        val third: String?,
        val fourth: Long,
        val fifth: Boolean,
    )

    private fun extractMetadata(uri: Uri): AudioMeta {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) != null
            AudioMeta(title, artist, album, duration, hasVideo)
        } catch (_: Exception) {
            AudioMeta(null, null, null, 0L, false)
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun SavedTrackEntity.toDomain(): Track = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        folderName = folderName,
        durationMs = durationMs,
        uriString = uriString,
        artworkUri = artworkUri,
        source = runCatching { TrackSource.valueOf(sourceType) }
            .getOrDefault(TrackSource.IMPORTED_FILE),
        isVideo = isVideo,
        remoteTrackId = remoteTrackId,
        dateAddedSec = createdAt / 1000L,
    )

    private fun currentDayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
