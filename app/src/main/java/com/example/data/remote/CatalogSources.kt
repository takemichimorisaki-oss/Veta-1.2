package com.example.data.remote

import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.net.URLEncoder

interface MusicCatalogSource {
    val sourceName: String
    suspend fun getTrending(genre: String?): List<Track>
    suspend fun search(query: String): List<Track>
}

// --- 1. AUDIUS OFFICIAL API ---
class AudiusCatalogSource(
    private val api: AudiusApi,
) : MusicCatalogSource {
    override val sourceName: String = "Audius"

    override suspend fun getTrending(genre: String?): List<Track> {
        return api.getTrendingTracks(genre = genre?.takeIf { it != "Todo" })
            .data.mapNotNull { it.toTrack() }
    }

    override suspend fun search(query: String): List<Track> {
        return if (query.isBlank()) {
            getTrending(null)
        } else {
            api.searchTracks(query = query.trim()).data.mapNotNull { it.toTrack() }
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
            album = genre ?: "Audius",
            folderName = "Audius",
            durationMs = duration * 1000L,
            uriString = streamUrl,
            artworkUri = art,
            source = TrackSource.ONLINE_STREAM,
            sourceLabel = sourceName,
            downloadAllowed = isDownloadable == true,
            remoteTrackId = id,
            genre = genre ?: "",
        )
    }
}

// --- 2. JAMENDO OFFICIAL API v3 ---
@JsonClass(generateAdapter = true)
data class JamendoResponse(
    val results: List<JamendoTrackDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class JamendoTrackDto(
    val id: String = "",
    val name: String = "",
    val duration: Long = 0L,
    @Json(name = "artist_name") val artistName: String = "",
    @Json(name = "album_name") val albumName: String = "",
    val image: String? = null,
    val audio: String = "",
    @Json(name = "audiodownload") val audioDownload: String? = null,
    @Json(name = "audiodownload_allowed") val audioDownloadAllowed: Boolean? = null,
)

interface JamendoApi {
    @GET("v3.0/tracks/")
    suspend fun getTracks(
        @Query("client_id") clientId: String,
        @Query("format") format: String = "json",
        @Query("limit") limit: Int = 25,
        @Query("order") order: String = "popularity_total",
        @Query("tags") tags: String? = null,
        @Query("search") search: String? = null,
        @Query("audioformat") audioFormat: String = "mp32",
    ): JamendoResponse
}

class JamendoCatalogSource(
    okHttpClient: OkHttpClient,
    converterFactory: MoshiConverterFactory,
    private val clientIdProvider: () -> String,
) : MusicCatalogSource {
    override val sourceName: String = "Jamendo"

    private val api: JamendoApi = Retrofit.Builder()
        .baseUrl("https://api.jamendo.com/")
        .client(okHttpClient)
        .addConverterFactory(converterFactory)
        .build()
        .create(JamendoApi::class.java)

    override suspend fun getTrending(genre: String?): List<Track> {
        val cid = clientIdProvider().trim()
        if (cid.isEmpty()) return emptyList()
        val tag = genre?.takeIf { it != "Todo" }?.lowercase()
        return api.getTracks(clientId = cid, tags = tag).results.mapNotNull { it.toTrack(tag ?: "") }
    }

    override suspend fun search(query: String): List<Track> {
        val cid = clientIdProvider().trim()
        if (cid.isEmpty()) return emptyList()
        return api.getTracks(
            clientId = cid,
            search = query.trim().takeIf { it.isNotEmpty() },
        ).results.mapNotNull { it.toTrack("") }
    }

    private fun JamendoTrackDto.toTrack(tagHint: String): Track? {
        if (id.isBlank() || name.isBlank() || audio.isBlank()) return null
        val canDownload = audioDownloadAllowed == true && !audioDownload.isNullOrBlank()
        return Track(
            id = "jam_$id",
            title = name,
            artist = artistName.ifBlank { "Artista Jamendo" },
            album = albumName.ifBlank { "Jamendo CC" },
            folderName = "Jamendo",
            durationMs = duration * 1000L,
            uriString = audio,
            artworkUri = image,
            source = TrackSource.ONLINE_STREAM,
            sourceLabel = sourceName,
            downloadAllowed = canDownload,
            remoteTrackId = "jam_$id",
            genre = tagHint.replaceFirstChar { it.uppercase() },
        )
    }
}

// --- 3. INTERNET ARCHIVE OPEN AUDIO API ---
class ArchiveOrgCatalogSource(
    private val okHttpClient: OkHttpClient,
) : MusicCatalogSource {
    override val sourceName: String = "Archive.org"

    override suspend fun getTrending(genre: String?): List<Track> {
        val q = when (genre) {
            "Electronic" -> "mediatype:audio AND subject:electronic"
            "Lo-Fi" -> "mediatype:audio AND (subject:lofi OR subject:ambient)"
            "Rock" -> "mediatype:audio AND subject:rock"
            "Pop" -> "mediatype:audio AND subject:pop"
            "Hip-Hop/Rap" -> "mediatype:audio AND (subject:hiphop OR subject:rap)"
            "R&B/Soul" -> "mediatype:audio AND (subject:soul OR subject:rnb)"
            else -> "mediatype:audio AND collection:opensource_audio"
        }
        return queryArchive(q, genre.orEmpty())
    }

    override suspend fun search(query: String): List<Track> {
        val q = if (query.isBlank()) {
            "mediatype:audio AND collection:opensource_audio"
        } else {
            val safe = query.trim().replace("\"", "")
            "mediatype:audio AND (title:($safe) OR creator:($safe) OR collection:($safe) OR $safe)"
        }
        return queryArchive(q, "")
    }

    private fun queryArchive(lucenceQuery: String, genreHint: String): List<Track> {
        val encoded = URLEncoder.encode(lucenceQuery, "UTF-8")
        val url = "https://archive.org/advancedsearch.php?q=$encoded" +
            "&fl[]=identifier&fl[]=title&fl[]=creator&fl[]=subject&sort[]=downloads+desc&rows=14&output=json"
        val req = Request.Builder().url(url).header("User-Agent", "JoshMusicPlayer/1.0").build()
        val bodyStr = okHttpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            resp.body?.string() ?: return emptyList()
        }
        val docs = JSONObject(bodyStr).optJSONObject("response")?.optJSONArray("docs") ?: return emptyList()
        val tracks = mutableListOf<Track>()
        for (i in 0 until docs.length()) {
            val doc = docs.optJSONObject(i) ?: continue
            val identifier = doc.optString("identifier")
            val title = doc.optString("title").ifBlank { identifier }
            val creator = doc.optString("creator").ifBlank { "Archivo Abierto" }
            val subject = doc.optString("subject").ifBlank { genreHint }
            if (identifier.isBlank()) continue
            val mp3Url = resolveArchiveMp3(identifier) ?: continue
            tracks += Track(
                id = "arc_$identifier",
                title = title,
                artist = creator,
                album = "Archive.org",
                folderName = "Archive.org",
                durationMs = 0L,
                uriString = mp3Url,
                artworkUri = "https://archive.org/services/img/$identifier",
                source = TrackSource.ONLINE_STREAM,
                sourceLabel = sourceName,
                downloadAllowed = true,
                remoteTrackId = "arc_$identifier",
                genre = subject,
            )
            if (tracks.size >= 8) break
        }
        return tracks
    }

    private fun resolveArchiveMp3(identifier: String): String? {
        return runCatching {
            val req = Request.Builder()
                .url("https://archive.org/metadata/$identifier/files")
                .header("User-Agent", "JoshMusicPlayer/1.0")
                .build()
            val body = okHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                resp.body?.string()
            } ?: return@runCatching null
            val files = JSONObject(body).optJSONArray("result") ?: return@runCatching null
            for (i in 0 until files.length()) {
                val f = files.optJSONObject(i) ?: continue
                val name = f.optString("name")
                if (name.endsWith(".mp3", ignoreCase = true)) {
                    val encodedName = URLEncoder.encode(name, "UTF-8").replace("+", "%20")
                    return@runCatching "https://archive.org/download/$identifier/$encodedName"
                }
            }
            null
        }.getOrNull()
    }
}
