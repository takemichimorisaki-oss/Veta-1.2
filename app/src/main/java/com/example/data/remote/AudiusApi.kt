package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class AudiusListResponse(
    val data: List<AudiusTrackDto> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class AudiusTrackDto(
    val id: String = "",
    val title: String = "",
    val duration: Long = 0L,
    val genre: String? = null,
    @Json(name = "mood") val mood: String? = null,
    @Json(name = "is_downloadable") val isDownloadable: Boolean? = null,
    val artwork: AudiusArtworkDto? = null,
    val user: AudiusUserDto? = null,
)

@JsonClass(generateAdapter = true)
data class AudiusArtworkDto(
    @Json(name = "150x150") val small: String? = null,
    @Json(name = "480x480") val medium: String? = null,
    @Json(name = "1000x1000") val large: String? = null,
)

@JsonClass(generateAdapter = true)
data class AudiusUserDto(
    val name: String = "",
    val handle: String = "",
)

interface AudiusApi {
    @GET("v1/tracks/trending")
    suspend fun getTrendingTracks(
        @Query("genre") genre: String? = null,
        @Query("limit") limit: Int = 25,
        @Query("app_name") appName: String = "JoshMusicPlayer",
    ): AudiusListResponse

    @GET("v1/tracks/search")
    suspend fun searchTracks(
        @Query("query") query: String,
        @Query("limit") limit: Int = 25,
        @Query("app_name") appName: String = "JoshMusicPlayer",
    ): AudiusListResponse
}
