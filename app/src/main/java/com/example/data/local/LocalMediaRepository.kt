package com.example.data.local

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.ContentObserver
import android.media.MediaMetadataRetriever
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import com.example.data.model.CustomThemeSpec
import com.example.data.model.ListeningStats
import com.example.data.model.LocalVideo
import com.example.data.model.Playlist
import com.example.data.model.SavedTheme
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.model.TrackTechnicalInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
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

    val favoriteTrackIds: Flow<Set<String>> = musicDao.observeFavoriteIds().map { it.toSet() }

    val savedVideos: Flow<List<LocalVideo>> = musicDao.observeSavedVideos().map { list ->
        list.map {
            LocalVideo(
                uriString = it.uriString,
                title = it.title,
                durationMs = it.durationMs,
                lastPositionMs = it.lastPositionMs,
                addedAt = it.addedAt,
            )
        }
    }

    val savedThemes: Flow<List<SavedTheme>> = musicDao.observeCustomThemes().map { list ->
        list.map {
            SavedTheme(
                id = it.id,
                name = it.name,
                spec = CustomThemeSpec(
                    backgroundHex = it.backgroundHex,
                    textHex = it.textHex,
                    buttonHex = it.buttonHex,
                    iconHex = it.iconHex,
                    barHex = it.barHex,
                    cardHex = it.cardHex,
                    progressHex = it.progressHex,
                ),
                createdAt = it.createdAt,
            )
        }
    }

    val hiddenTracksCount: Flow<Int> = musicDao.observeTrackOverrides().map { list ->
        list.count { it.isHidden }
    }

    val allLibraryTracks: Flow<List<Track>> = combine(
        mediaStoreTracks,
        musicDao.observeSavedTracks(),
        musicDao.observeTrackOverrides(),
    ) { deviceTracks, savedEntities, overrides ->
        val overrideMap = overrides.associateBy { it.trackId }
        val savedTracks = savedEntities.map { it.toDomain() }
        val existingIds = savedTracks.map { it.id }.toSet()
        val combined = savedTracks + deviceTracks.filterNot { it.id in existingIds }
        combined.mapNotNull { track ->
            val ov = overrideMap[track.id]
            if (ov?.isHidden == true) return@mapNotNull null
            if (ov == null) track else track.applyOverride(ov)
        }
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
            val src = runCatching { TrackSource.valueOf(item.sourceType) }
                .getOrDefault(TrackSource.LOCAL_MEDIASTORE)
            Track(
                id = item.trackId,
                title = item.title,
                artist = item.artist,
                album = item.album,
                folderName = "Recientes",
                durationMs = item.durationMs,
                uriString = item.uriString,
                artworkUri = item.artworkUri,
                source = src,
                sourceLabel = src.defaultLabel,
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

    fun observeMediaStoreChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        runCatching {
            context.contentResolver.registerContentObserver(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                true,
                observer,
            )
        }
        awaitClose {
            runCatching { context.contentResolver.unregisterContentObserver(observer) }
        }
    }

    suspend fun scanDeviceAudio(): Int = withContext(Dispatchers.IO) {
        val found = mutableListOf<Track>()
        val supportedExts = setOf("mp3", "flac", "wav", "aac", "ogg", "m4a", "opus")
        val supportedMimes = setOf(
            "audio/mpeg", "audio/mp3", "audio/flac", "audio/x-flac",
            "audio/wav", "audio/x-wav", "audio/aac", "audio/aac-adts",
            "audio/mp4", "audio/m4a", "audio/ogg", "audio/vorbis", "application/ogg",
        )
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.IS_MUSIC,
        )
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                null,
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
                val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val isMusicCol = cursor.getColumnIndex(MediaStore.Audio.Media.IS_MUSIC)

                while (cursor.moveToNext()) {
                    val mediaId = cursor.getLong(idCol)
                    val path = cursor.getString(dataCol).orEmpty()
                    val displayName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty() else ""
                    val mime = if (mimeCol >= 0) cursor.getString(mimeCol).orEmpty().lowercase() else ""
                    val isMusic = if (isMusicCol >= 0) cursor.getInt(isMusicCol) != 0 else true
                    val ext = (displayName.ifBlank { path }).substringAfterLast('.', "").lowercase()

                    if (!isMusic && ext !in supportedExts && mime !in supportedMimes) continue

                    val duration = cursor.getLong(durCol)
                    if (duration < 2_500L) continue

                    val fallbackTitle = displayName.substringBeforeLast('.').ifBlank { "Pista sin título" }
                    val title = cursor.getString(titleCol).orEmpty().ifBlank { fallbackTitle }
                    val artist = cursor.getString(artistCol).orEmpty()
                        .let { if (it == "<unknown>" || it.isBlank()) "Artista desconocido" else it }
                    val album = cursor.getString(albumCol).orEmpty().ifBlank { "Álbum local" }
                    val albumId = cursor.getLong(albumIdCol)
                    val folder = path.substringBeforeLast('/', "").substringAfterLast('/', "Música")
                    val dateAdded = cursor.getLong(dateCol)

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        mediaId,
                    )
                    val albumArtUri = ContentUris.withAppendedId(
                        Uri.parse("content://media/external/audio/albumart"),
                        albumId,
                    )
                    val artUri = if (albumId > 0L && hasReadableAlbumArt(albumArtUri)) {
                        albumArtUri.toString()
                    } else {
                        extractEmbeddedArtToCache(contentUri, "ms_$mediaId") ?: albumArtUri.toString()
                    }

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
                        sourceLabel = if (ext.isNotBlank()) "Teléfono (${ext.uppercase()})" else "Teléfono",
                        downloadAllowed = false,
                        dateAddedSec = dateAdded,
                    )
                }
            }
        }
        mediaStoreTracks.value = found
        found.size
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
            val trackId = "imp_${uri.toString().hashCode()}_${System.currentTimeMillis()}"
            val meta = extractMetadata(uri, trackId)
            val entity = SavedTrackEntity(
                id = trackId,
                title = meta.title ?: displayName.substringBeforeLast('.'),
                artist = meta.artist ?: "Archivo Local",
                album = meta.album ?: "Importados",
                folderName = "Importados",
                durationMs = meta.durationMs,
                uriString = uri.toString(),
                artworkUri = meta.artUri,
                sourceType = TrackSource.IMPORTED_FILE.name,
                isVideo = meta.hasVideo,
                remoteTrackId = null,
                createdAt = System.currentTimeMillis(),
            )
            musicDao.insertSavedTrack(entity)
            imported++
        }
        imported
    }

    suspend fun importLocalVideo(uri: Uri): LocalVideo = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        val displayName = resolveDisplayName(uri) ?: "Video local"
        val meta = extractMetadata(uri, null)
        val entity = SavedVideoEntity(
            uriString = uri.toString(),
            title = meta.title ?: displayName.substringBeforeLast('.'),
            durationMs = meta.durationMs,
            lastPositionMs = 0L,
            addedAt = System.currentTimeMillis(),
        )
        musicDao.upsertVideo(entity)
        LocalVideo(
            uriString = entity.uriString,
            title = entity.title,
            durationMs = entity.durationMs,
            lastPositionMs = entity.lastPositionMs,
            addedAt = entity.addedAt,
        )
    }

    suspend fun updateVideoPosition(uriString: String, positionMs: Long, durationMs: Long) {
        musicDao.updateVideoPosition(uriString, positionMs.coerceAtLeast(0L), durationMs.coerceAtLeast(0L))
    }

    suspend fun deleteLocalVideo(uriString: String) {
        musicDao.deleteSavedVideo(uriString)
    }

    suspend fun toggleFavorite(trackId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            musicDao.removeFavorite(trackId)
        } else {
            musicDao.addFavorite(FavoriteTrackEntity(trackId = trackId, addedAt = System.currentTimeMillis()))
        }
    }

    suspend fun saveCustomTheme(name: String, spec: CustomThemeSpec): Long {
        return musicDao.insertCustomTheme(
            CustomThemeEntity(
                name = name.trim().ifBlank { "Tema Personalizado" },
                backgroundHex = spec.backgroundHex,
                textHex = spec.textHex,
                buttonHex = spec.buttonHex,
                iconHex = spec.iconHex,
                barHex = spec.barHex,
                cardHex = spec.cardHex,
                progressHex = spec.progressHex,
                createdAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteCustomTheme(id: Long) {
        musicDao.deleteCustomTheme(id)
    }

    suspend fun saveDownloadedTrack(
        remoteId: String,
        title: String,
        artist: String,
        album: String,
        durationMs: Long,
        localFile: File,
        artworkUrl: String?,
        sourceLabel: String = "Descargado",
    ) {
        musicDao.insertSavedTrack(
            SavedTrackEntity(
                id = "dl_$remoteId",
                title = title,
                artist = artist,
                album = album,
                folderName = "Descargas ($sourceLabel)",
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
        musicDao.deleteTrackOverride(track.id)
    }

    suspend fun updateTrackCover(track: Track, croppedCoverUri: String): Track = withContext(Dispatchers.IO) {
        val current = musicDao.getTrackOverride(track.id)
        val next = (current ?: TrackOverrideEntity(trackId = track.id)).copy(
            customArtworkUri = croppedCoverUri,
            updatedAt = System.currentTimeMillis(),
        )
        musicDao.upsertTrackOverride(next)
        track.copy(artworkUri = croppedCoverUri)
    }

    suspend fun renameTrack(track: Track, newTitle: String): Track = withContext(Dispatchers.IO) {
        val clean = newTitle.trim().ifBlank { track.title }
        val current = musicDao.getTrackOverride(track.id)
        val next = (current ?: TrackOverrideEntity(trackId = track.id)).copy(
            customTitle = clean,
            updatedAt = System.currentTimeMillis(),
        )
        musicDao.upsertTrackOverride(next)
        track.copy(title = clean)
    }

    suspend fun updateTrackTags(
        track: Track,
        title: String,
        artist: String,
        album: String,
        genre: String,
    ): Track = withContext(Dispatchers.IO) {
        val cleanTitle = title.trim().ifBlank { track.title }
        val cleanArtist = artist.trim().ifBlank { track.artist }
        val cleanAlbum = album.trim().ifBlank { track.album }
        val cleanGenre = genre.trim()
        val current = musicDao.getTrackOverride(track.id)
        val next = (current ?: TrackOverrideEntity(trackId = track.id)).copy(
            customTitle = cleanTitle,
            customArtist = cleanArtist,
            customAlbum = cleanAlbum,
            customGenre = cleanGenre,
            updatedAt = System.currentTimeMillis(),
        )
        musicDao.upsertTrackOverride(next)
        track.copy(
            title = cleanTitle,
            artist = cleanArtist,
            album = cleanAlbum,
            genre = cleanGenre,
        )
    }

    suspend fun hideTrack(trackId: String) = withContext(Dispatchers.IO) {
        val current = musicDao.getTrackOverride(trackId)
        val next = (current ?: TrackOverrideEntity(trackId = trackId)).copy(
            isHidden = true,
            updatedAt = System.currentTimeMillis(),
        )
        musicDao.upsertTrackOverride(next)
    }

    suspend fun unhideAllTracks() = withContext(Dispatchers.IO) {
        musicDao.unhideAllTracks()
    }

    suspend fun readTrackTechnicalInfo(track: Track): TrackTechnicalInfo = withContext(Dispatchers.IO) {
        val parsed = Uri.parse(track.uriString)
        var sizeBytes = 0L
        var mimeType = ""
        var durationMs = track.durationMs
        var bitrateKbps = 0
        var genre = track.genre

        if (parsed.scheme == "file") {
            val f = parsed.path?.let { File(it) }
            if (f != null && f.exists()) {
                sizeBytes = f.length()
            }
        } else if (parsed.scheme == "content") {
            runCatching {
                context.contentResolver.query(
                    parsed,
                    arrayOf(OpenableColumns.SIZE),
                    null,
                    null,
                    null,
                )?.use { c ->
                    if (c.moveToFirst() && !c.isNull(0)) {
                        sizeBytes = c.getLong(0)
                    }
                }
                mimeType = context.contentResolver.getType(parsed).orEmpty()
            }
        }

        if (parsed.scheme == "file" || parsed.scheme == "content") {
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, parsed)
                val br = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull()
                if (br != null && br > 0) {
                    bitrateKbps = (br / 1000).coerceAtLeast(1)
                }
                if (durationMs <= 0L) {
                    durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                        ?.toLongOrNull() ?: 0L
                }
                if (genre.isBlank()) {
                    genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE).orEmpty()
                }
                if (mimeType.isBlank()) {
                    mimeType = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE).orEmpty()
                }
            } catch (_: Exception) {
            } finally {
                runCatching { retriever.release() }
            }
        }

        TrackTechnicalInfo(
            durationMs = durationMs,
            sizeBytes = sizeBytes,
            bitrateKbps = bitrateKbps,
            mimeType = mimeType.ifBlank { track.sourceLabel },
            genre = genre,
            locationLabel = track.folderName,
        )
    }

    fun prepareShareUri(track: Track): Uri? {
        val parsed = Uri.parse(track.uriString)
        return when (parsed.scheme) {
            "content" -> parsed
            "file" -> {
                val file = parsed.path?.let { File(it) } ?: return null
                if (!file.exists()) return null
                runCatching {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                }.getOrNull()
            }
            else -> null
        }
    }

    suspend fun setAsRingtone(track: Track): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val parsed = Uri.parse(track.uriString)
            val targetUri: Uri = when {
                parsed.scheme == "content" && track.uriString.startsWith("content://media/") -> {
                    parsed
                }
                parsed.scheme == "file" || parsed.scheme == "content" -> {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, "${track.title.replace(Regex("[^a-zA-Z0-9._-]"), "_")}.mp3")
                        put(MediaStore.MediaColumns.TITLE, track.title)
                        put(MediaStore.MediaColumns.MIME_TYPE, "audio/mpeg")
                        put(MediaStore.Audio.Media.ARTIST, track.artist)
                        put(MediaStore.Audio.Media.IS_RINGTONE, true)
                        put(MediaStore.Audio.Media.IS_NOTIFICATION, false)
                        put(MediaStore.Audio.Media.IS_ALARM, false)
                        put(MediaStore.Audio.Media.IS_MUSIC, false)
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_RINGTONES)
                        }
                    }
                    val inserted = context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("No se pudo registrar el tono en MediaStore")
                    context.contentResolver.openOutputStream(inserted)?.use { out ->
                        context.contentResolver.openInputStream(parsed)?.use { input ->
                            input.copyTo(out)
                        } ?: error("No se pudo leer el archivo de audio")
                    } ?: error("No se pudo escribir el tono")
                    inserted
                }
                else -> error("Descarga la canción primero para usarla como tono de llamada")
            }
            RingtoneManager.setActualDefaultRingtoneUri(
                context,
                RingtoneManager.TYPE_RINGTONE,
                targetUri,
            )
        }
    }

    suspend fun deletePhysicalTrack(track: Track): Boolean = withContext(Dispatchers.IO) {
        val parsed = Uri.parse(track.uriString)
        val deleted = when (parsed.scheme) {
            "file" -> parsed.path?.let { File(it).delete() } ?: false
            "content" -> runCatching {
                context.contentResolver.delete(parsed, null, null) > 0
            }.getOrDefault(false)
            else -> false
        }
        musicDao.deleteSavedTrack(track.id)
        musicDao.deleteTrackOverride(track.id)
        if (deleted) {
            mediaStoreTracks.value = mediaStoreTracks.value.filterNot { it.id == track.id }
        }
        deleted
    }

    suspend fun onExternalMediaDeleted(trackId: String) = withContext(Dispatchers.IO) {
        musicDao.deleteSavedTrack(trackId)
        musicDao.deleteTrackOverride(trackId)
        mediaStoreTracks.value = mediaStoreTracks.value.filterNot { it.id == trackId }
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
        val title: String?,
        val artist: String?,
        val album: String?,
        val durationMs: Long,
        val hasVideo: Boolean,
        val artUri: String?,
    )

    private fun hasReadableAlbumArt(albumArtUri: Uri): Boolean {
        return runCatching {
            context.contentResolver.openAssetFileDescriptor(albumArtUri, "r")?.use { true } ?: false
        }.getOrDefault(false)
    }

    private fun extractEmbeddedArtToCache(uri: Uri, cacheKey: String): String? {
        val dir = File(context.cacheDir, "art_cache").apply { mkdirs() }
        val file = File(dir, "$cacheKey.jpg")
        if (file.exists() && file.length() > 0L) {
            return Uri.fromFile(file).toString()
        }
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val bytes = retriever.embeddedPicture ?: return null
            file.writeBytes(bytes)
            Uri.fromFile(file).toString()
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun extractMetadata(uri: Uri, artCacheKey: String?): AudioMeta {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) != null
            var artUri: String? = null
            if (artCacheKey != null) {
                val bytes = retriever.embeddedPicture
                if (bytes != null) {
                    val dir = File(context.cacheDir, "art_cache").apply { mkdirs() }
                    val file = File(dir, "$artCacheKey.jpg")
                    file.writeBytes(bytes)
                    artUri = Uri.fromFile(file).toString()
                }
            }
            AudioMeta(title, artist, album, duration, hasVideo, artUri)
        } catch (_: Exception) {
            AudioMeta(null, null, null, 0L, false, null)
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun SavedTrackEntity.toDomain(): Track {
        val src = runCatching { TrackSource.valueOf(sourceType) }
            .getOrDefault(TrackSource.IMPORTED_FILE)
        return Track(
            id = id,
            title = title,
            artist = artist,
            album = album,
            folderName = folderName,
            durationMs = durationMs,
            uriString = uriString,
            artworkUri = artworkUri,
            source = src,
            sourceLabel = src.defaultLabel,
            downloadAllowed = false,
            isVideo = isVideo,
            remoteTrackId = remoteTrackId,
            dateAddedSec = createdAt / 1000L,
        )
    }

    private fun Track.applyOverride(ov: TrackOverrideEntity): Track {
        return copy(
            title = ov.customTitle?.takeIf { it.isNotBlank() } ?: title,
            artist = ov.customArtist?.takeIf { it.isNotBlank() } ?: artist,
            album = ov.customAlbum?.takeIf { it.isNotBlank() } ?: album,
            genre = ov.customGenre?.takeIf { it.isNotBlank() } ?: genre,
            artworkUri = ov.customArtworkUri?.takeIf { it.isNotBlank() } ?: artworkUri,
        )
    }

    private fun currentDayKey(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }
}
