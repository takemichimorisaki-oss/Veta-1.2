package com.example.data.model

enum class TrackSource {
    LOCAL_MEDIASTORE,
    IMPORTED_FILE,
    DOWNLOADED_STREAM,
    ONLINE_STREAM,
}

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val folderName: String,
    val durationMs: Long,
    val uriString: String,
    val artworkUri: String?,
    val source: TrackSource,
    val isVideo: Boolean = false,
    val remoteTrackId: String? = null,
    val dateAddedSec: Long = 0L,
)

data class Playlist(
    val id: Long,
    val name: String,
    val trackIds: List<String>,
    val createdAt: Long,
)

enum class SortOrder(val label: String) {
    TITLE("Título (A-Z)"),
    ARTIST("Artista"),
    DURATION("Duración"),
    RECENT("Recientes"),
}

enum class ThemeAccent(
    val label: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val miniPlayerHex: Long,
) {
    MLM_PRIDE("Orgullo MLM (2019)", 0xFF26CEAA, 0xFF5049CC, 0xFF078D70),
    GOLD_LUXURY("Dorado Lujo", 0xFFD49A42, 0xFFE6B86A, 0xFFC88A36),
    NEON_RED("Rojo Neón", 0xFFFF3B5C, 0xFFFF758F, 0xFFB81D3A),
    ELECTRIC_CYAN("Azul Cian", 0xFF00D2FF, 0xFF7BADE2, 0xFF0088B8),
    COSMIC_VIOLET("Morado Cósmico", 0xFF9D4EDD, 0xFF5049CC, 0xFF3D1A78),
}

enum class BackgroundStyle(val label: String) {
    DARK_TEXTURE("Oscuro Texturizado"),
    PRIDE_AURORA("Aurora MLM Pride"),
    DYNAMIC_ART_BLUR("Blur Carátula Dinámica"),
    CUSTOM_IMAGE("Imagen de Galería"),
}

enum class DiscStyle(val label: String) {
    VINYL("Vinilo Clásico"),
    TRANSPARENT_CD("CD Transparente"),
    MODERN_SQUARE("Carátula Moderna"),
    WAVEFORM("Ondas de Audio"),
}

enum class EqPreset(
    val label: String,
    val bandLevelsMb: List<Int>,
) {
    NORMAL("Normal", listOf(0, 0, 0, 0, 0)),
    BASS_BOOST("Bass Boost", listOf(900, 600, 100, 0, 100)),
    POP("Pop", listOf(-100, 300, 600, 400, -100)),
    ROCK("Rock", listOf(600, 300, -200, 400, 700)),
    ELECTRONIC("Electrónica", listOf(800, 400, 0, 500, 700)),
    CUSTOM("Personalizado", listOf(200, 100, 0, 100, 200)),
}

data class UserProfile(
    val name: String = "Josh",
    val status: String = "Disfruta la música",
    val avatarUri: String? = null,
)

data class ListeningStats(
    val totalPlays: Int = 0,
    val listeningMinutes: Int = 0,
    val playedToday: Int = 0,
    val localSongsCount: Int = 0,
)

data class ThemePreferences(
    val accent: ThemeAccent = ThemeAccent.MLM_PRIDE,
    val backgroundStyle: BackgroundStyle = BackgroundStyle.PRIDE_AURORA,
    val customBackgroundUri: String? = null,
    val discStyle: DiscStyle = DiscStyle.VINYL,
)

data class AudioToolPreferences(
    val eqEnabled: Boolean = true,
    val eqPreset: EqPreset = EqPreset.NORMAL,
    val customBandLevels: List<Int> = listOf(0, 0, 0, 0, 0),
    val volumeBoostMb: Int = 0,
)
