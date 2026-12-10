package com.example.data.remote

import android.content.Context
import com.example.data.local.LocalMediaRepository
import com.example.data.model.Track
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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

    private val moshiConverter = MoshiConverterFactory.create(moshi)

    private val audiusApi: AudiusApi = Retrofit.Builder()
        .baseUrl("https://api.audius.co/")
        .client(okHttpClient)
        .addConverterFactory(moshiConverter)
        .build()
        .create(AudiusApi::class.java)

    @Volatile
    private var currentJamendoClientId: String = ""

    // Extensible list of legal MusicCatalogSource providers
    private val catalogSources: List<MusicCatalogSource> = listOf(
        AudiusCatalogSource(audiusApi),
        ArchiveOrgCatalogSource(okHttpClient),
        JamendoCatalogSource(okHttpClient, moshiConverter) { currentJamendoClientId },
    )

    val availableSourceNames: List<String> = listOf("Todas") + catalogSources.map { it.sourceName }

    private val _downloadProgress = MutableStateFlow<Map<String, Int>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Int>> = _downloadProgress.asStateFlow()

    suspend fun getTrending(
        genre: String? = null,
        sourceName: String = "Todas",
        jamendoClientId: String = "",
    ): Result<List<Track>> = withContext(Dispatchers.IO) {
        currentJamendoClientId = jamendoClientId
        val selected = selectSources(sourceName)
        runCatching {
            val results = coroutineScope {
                selected.map { src ->
                    async { runCatching { src.getTrending(genre) }.getOrDefault(emptyList()) }
                }.awaitAll().flatten()
            }
            if (results.isEmpty() && selected.isNotEmpty()) {
                // Retry Audius cleanly if combined call returned nothing
                selected.first().getTrending(genre)
            } else {
                results
            }
        }
    }

    suspend fun search(
        query: String,
        sourceName: String = "Todas",
        jamendoClientId: String = "",
    ): Result<List<Track>> = withContext(Dispatchers.IO) {
        currentJamendoClientId = jamendoClientId
        val selected = selectSources(sourceName)
        runCatching {
            coroutineScope {
                selected.map { src ->
                    async { runCatching { src.search(query) }.getOrDefault(emptyList()) }
                }.awaitAll().flatten()
            }
        }
    }

    private fun selectSources(sourceName: String): List<MusicCatalogSource> {
        return if (sourceName == "Todas") {
            catalogSources
        } else {
            catalogSources.filter { it.sourceName.equals(sourceName, ignoreCase = true) }
                .ifEmpty { catalogSources }
        }
    }

    suspend fun downloadTrackToLocal(track: Track): Result<File> = withContext(Dispatchers.IO) {
        if (!track.downloadAllowed) {
            return@withContext Result.failure(IllegalStateException("Descarga no permitida por esta fuente"))
        }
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
                sourceLabel = track.sourceLabel,
            )
            _downloadProgress.value = _downloadProgress.value - track.id
            targetFile
        }.onFailure {
            _downloadProgress.value = _downloadProgress.value - track.id
        }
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
