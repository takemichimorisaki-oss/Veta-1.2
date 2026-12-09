package com.example.data.remote

import android.content.Context
import com.example.data.local.LocalMediaRepository
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class StreamingRepository(
    private val context: Context,
    private val localMediaRepository: LocalMediaRepository,
) {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val api: AudiusApi = Retrofit.Builder()
        .baseUrl("https://api.audius.co/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(AudiusApi::class.java)

    private val _downloadProgress = MutableStateFlow<Map<String, Int>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Int>> = _downloadProgress.asStateFlow()

    suspend fun getTrending(genre: String? = null): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            api.getTrendingTracks(genre = genre?.takeIf { it != "Todo" }).data.mapNotNull { it.toTrack() }
        }
    }

    suspend fun search(query: String): Result<List<Track>> = withContext(Dispatchers.IO) {
        runCatching {
            if (query.isBlank()) {
                api.getTrendingTracks().data.mapNotNull { it.toTrack() }
            } else {
                api.searchTracks(query = query.trim()).data.mapNotNull { it.toTrack() }
            }
        }
    }

    suspend fun downloadTrackToLocal(track: Track): Result<File> = withContext(Dispatchers.IO) {
        val trackId = track.remoteTrackId ?: track.id
        runCatching {
            _downloadProgress.value = _downloadProgress.value + (track.id to 1)
            val downloadsDir = File(context.filesDir, "downloads").apply { mkdirs() }
            val safeName = track.title.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(40)
            val targetFile = File(downloadsDir, "${safeName}_${trackId}.mp3")

            val request = Request.Builder()
                .url(track.uriString)
                .header("User-Agent", "JoshMusicPlayer/1.0")
                .build()

            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Error HTTP ${response.code}")
                }
                val body = response.body ?: error("Respuesta vacía")
                val totalBytes = body.contentLength()
                var downloaded = 0L
                val buffer = ByteArray(8192)
                body.byteStream().use { input ->
                    FileOutputStream(targetFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val pct = if (totalBytes > 0) {
                                ((downloaded * 100) / totalBytes).toInt().coerceIn(1, 99)
                            } else {
                                50
                            }
                            _downloadProgress.value = _downloadProgress.value + (track.id to pct)
                        }
                    }
                }
            }

            localMediaRepository.saveDownloadedTrack(
                remoteId = trackId,
                title = track.title,
                artist = track.artist,
                album = track.album,
                durationMs = track.durationMs,
                localFile = targetFile,
                artworkUrl = track.artworkUri,
            )
            _downloadProgress.value = _downloadProgress.value - track.id
            targetFile
        }.onFailure {
            _downloadProgress.value = _downloadProgress.value - track.id
        }
    }

    private fun AudiusTrackDto.toTrack(): Track? {
        if (id.isBlank() || title.isBlank()) return null
        val streamUrl = "https://api.audius.co/v1/tracks/$id/stream?app_name=JoshMusicPlayer"
        val art = artwork?.medium ?: artwork?.large ?: artwork?.small
        return Track(
            id = "aud_$id",
            title = title,
            artist = user?.name?.ifBlank { user.handle } ?: "Artista Audius",
            album = genre ?: "Streaming HD",
            folderName = "Streaming",
            durationMs = duration * 1000L,
            uriString = streamUrl,
            artworkUri = art,
            source = TrackSource.ONLINE_STREAM,
            remoteTrackId = id,
        )
    }
}

object AdShieldBlocker {
    private val blockedHosts = setOf(
        "doubleclick.net",
        "googlesyndication.com",
        "googleadservices.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "adnxs.com",
        "ads.yahoo.com",
        "taboola.com",
        "outbrain.com",
        "popads.net",
        "propellerads.com",
        "pubmatic.com",
        "rubiconproject.com",
        "criteo.com",
        "scorecardresearch.com",
    )

    fun isBlockedHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val lower = host.lowercase()
        return blockedHosts.any { lower == it || lower.endsWith(".$it") }
    }
}
