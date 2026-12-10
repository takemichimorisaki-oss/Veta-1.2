package com.example.data.model

enum class TrackSource(val defaultLabel: String) {
    LOCAL_MEDIASTORE("Teléfono"),
    IMPORTED_FILE("Importado"),
    DOWNLOADED_STREAM("Descargado"),
    ONLINE_STREAM("En línea"),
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
    val sourceLabel: String = source.defaultLabel,
    val downloadAllowed: Boolean = source != TrackSource.ONLINE_STREAM,
    val isVideo: Boolean = false,
    val remoteTrackId: String? = null,
    val dateAddedSec: Long = 0L,
    val genre: String = "",
)

data class TrackTechnicalInfo(
    val durationMs: Long = 0L,
    val sizeBytes: Long = 0L,
    val bitrateKbps: Int = 0,
    val mimeType: String = "",
    val genre: String = "",
    val locationLabel: String = "",
) {
    val formattedSizeMb: String
        get() = if (sizeBytes > 0L) {
            String.format(java.util.Locale.US, "%.1f MB", sizeBytes / (1024.0 * 1024.0))
        } else {
            "— MB"
        }

    val formattedBitrate: String
        get() = if (bitrateKbps > 0) "$bitrateKbps kbps" else "Streaming"
}

data class LocalVideo(
    val uriString: String,
    val title: String,
    val durationMs: Long,
    val lastPositionMs: Long,
    val addedAt: Long,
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
    DARK_GRADIENT("Degradado Nocturno"),
    PRIDE_AURORA("Aurora Pride"),
    DYNAMIC_ART_BLUR("Blur Carátula Dinámica"),
    CUSTOM_IMAGE("Imagen de Galería"),
    SOLID_CUSTOM("Color Sólido Libre"),
}

enum class DiscStyle(val label: String) {
    VINYL("Vinilo Clásico"),
    TRANSPARENT_CD("CD Transparente"),
    MODERN_SQUARE("Carátula Moderna"),
    WAVEFORM("Ondas de Audio"),
}

enum class LgbtFlag(
    val label: String,
    val stripeHexes: List<Long>,
) {
    MLM_PRIDE(
        "Orgullo MLM (2019)",
        listOf(0xFF078D70, 0xFF26CEAA, 0xFF98E8C1, 0xFFFFFFFF, 0xFF7BADE2, 0xFF5049CC, 0xFF3D1A78),
    ),
    RAINBOW(
        "Arcoíris",
        listOf(0xFFE40303, 0xFFFF8C00, 0xFFFFED00, 0xFF008026, 0xFF004DFF, 0xFF750787),
    ),
    TRANS(
        "Trans",
        listOf(0xFF5BCEFA, 0xFFF5A9B8, 0xFFFFFFFF, 0xFFF5A9B8, 0xFF5BCEFA),
    ),
    BISEXUAL(
        "Bisexual",
        listOf(0xFFD60270, 0xFFD60270, 0xFF9B4F96, 0xFF0038A8, 0xFF0038A8),
    ),
    LESBIAN(
        "Lésbica",
        listOf(0xFFD52D00, 0xFFEF7627, 0xFFFF9A56, 0xFFFFFFFF, 0xFFD162A4, 0xFFB55690, 0xFFA30262),
    ),
    PANSEXUAL(
        "Pansexual",
        listOf(0xFFFF218C, 0xFFFFD800, 0xFF21B1FF),
    ),
    ASEXUAL(
        "Asexual",
        listOf(0xFF000000, 0xFFA3A3A3, 0xFFFFFFFF, 0xFF800080),
    ),
    NON_BINARY(
        "No Binaria",
        listOf(0xFFFCF434, 0xFFFFFFFF, 0xFF9C59D1, 0xFF2C2C2C),
    ),
    PROGRESS(
        "Progreso",
        listOf(0xFFFFFFFF, 0xFFFFAFC8, 0xFF74D7EE, 0xFF613915, 0xFF000000, 0xFFE40303, 0xFFFF8C00, 0xFFFFED00, 0xFF008026, 0xFF004DFF, 0xFF750787),
    ),
    HIDDEN(
        "Ocultar banderas",
        emptyList(),
    ),
}

data class CustomThemeSpec(
    val backgroundHex: Long = 0xFF080B12,
    val textHex: Long = 0xFFF6F8FC,
    val buttonHex: Long = 0xFF26CEAA,
    val iconHex: Long = 0xFF26CEAA,
    val barHex: Long = 0xFF101622,
    val cardHex: Long = 0xFF151E2D,
    val progressHex: Long = 0xFF26CEAA,
)

data class SavedTheme(
    val id: Long,
    val name: String,
    val spec: CustomThemeSpec,
    val createdAt: Long,
)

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
    val lgbtFlag: LgbtFlag = LgbtFlag.MLM_PRIDE,
    val customTheme: CustomThemeSpec? = null,
    val backgroundBlurDp: Float = 24f,
    val backgroundDimAlpha: Float = 0.58f,
    val keepScreenOn: Boolean = false,
)

data class AudioToolPreferences(
    val eqEnabled: Boolean = true,
    val eqPreset: EqPreset = EqPreset.NORMAL,
    val customBandLevels: List<Int> = listOf(0, 0, 0, 0, 0),
    val volumeBoostMb: Int = 0,
)

enum class HomeModuleType(
    val title: String,
    val subtitle: String,
) {
    RECENT_PLAYED("Reproducidos recientemente", "Tus últimas canciones escuchadas"),
    OFFLINE_DOWNLOADS("Descargas offline", "Acceso rápido sin conexión"),
    QUICK_PLAYLISTS("Playlists rápidas", "Tus listas listas para sonar"),
    MINI_EQUALIZER("Mini-ecualizador", "Control rápido de presets y booster"),
}
