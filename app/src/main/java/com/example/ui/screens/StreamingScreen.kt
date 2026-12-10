package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.LocalVideo
import com.example.data.model.Track
import com.example.data.remote.AdShieldBlocker
import com.example.ui.components.LocalVideoPlayerWidget
import com.example.ui.components.TrackArtwork
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import java.io.ByteArrayInputStream

private enum class StreamingMode(val label: String) {
    CATALOG("Catálogos"),
    VIDEOS("Videos"),
    WEB_SHIELD("Web Abierta"),
}

@Composable
fun StreamingScreen(
    searchQuery: String,
    selectedGenre: String,
    selectedSource: String,
    jamendoClientId: String,
    tracks: List<Track>,
    savedVideos: List<LocalVideo>,
    downloadedIds: Set<String>,
    downloadProgress: Map<String, Int>,
    isLoading: Boolean,
    errorMessage: String?,
    currentTrackId: String?,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onSelectGenre: (String) -> Unit,
    onSelectSource: (String) -> Unit,
    onSaveJamendoClientId: (String) -> Unit,
    onPlayTracks: (List<Track>, Int) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onImportLocalVideo: (android.net.Uri, (LocalVideo) -> Unit) -> Unit,
    onSaveVideoPosition: (String, Long, Long) -> Unit,
    onDeleteLocalVideo: (String) -> Unit,
    onOpenDrawer: () -> Unit,
) {
    val joshColors = LocalJoshColors.current
    val sources = listOf("Todas", "Audius", "Archive.org", "Jamendo")
    val genres = listOf("Todo", "Electronic", "Pop", "Hip-Hop/Rap", "Lo-Fi", "Rock", "R&B/Soul")

    var activeMode by remember { mutableStateOf(StreamingMode.CATALOG) }
    var activeVideo by remember { mutableStateOf<LocalVideo?>(null) }
    var showJamendoKeyDialog by remember { mutableStateOf(false) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                onImportLocalVideo(uri) { imported ->
                    activeVideo = imported
                    activeMode = StreamingMode.VIDEOS
                }
            }
        },
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Rounded.Menu, contentDescription = "Menú", tint = joshColors.textColor)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (activeMode) {
                        StreamingMode.CATALOG -> "Música en Línea"
                        StreamingMode.VIDEOS -> "Videos Locales"
                        StreamingMode.WEB_SHIELD -> "Web Abierta con Escudo"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = joshColors.textColor,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = joshColors.iconColor,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Brave Shields · Cero anuncios ni rastreadores",
                        style = MaterialTheme.typography.labelSmall,
                        color = joshColors.iconColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Top Mode Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StreamingMode.entries.forEach { mode ->
                val icon = when (mode) {
                    StreamingMode.CATALOG -> Icons.Rounded.MusicNote
                    StreamingMode.VIDEOS -> Icons.Rounded.Movie
                    StreamingMode.WEB_SHIELD -> Icons.Rounded.Language
                }
                FilterChip(
                    selected = activeMode == mode,
                    onClick = { activeMode = mode },
                    label = { Text(mode.label, maxLines = 1) },
                    leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = joshColors.primaryAccent.copy(alpha = 0.22f),
                        selectedLabelColor = joshColors.primaryAccent,
                    ),
                    modifier = Modifier.testTag("stream_mode_${mode.name.lowercase()}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        when (activeMode) {
            StreamingMode.VIDEOS -> {
                if (activeVideo != null) {
                    LocalVideoPlayerWidget(
                        video = activeVideo!!,
                        onSavePosition = onSaveVideoPosition,
                        onBack = { activeVideo = null },
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 160.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            Button(
                                onClick = {
                                    videoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = ObsidianBg)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Abrir Video del Teléfono", color = ObsidianBg, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (savedVideos.isEmpty()) {
                            item {
                                Text(
                                    text = "Selecciona cualquier video local para verlo en pantalla completa, avanzar/retroceder 10s y recordar automáticamente dónde lo dejaste.",
                                    color = joshColors.textMuted,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 12.dp),
                                )
                            }
                        } else {
                            items(savedVideos, key = { it.uriString }) { vid ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(joshColors.cardColor)
                                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(14.dp))
                                        .clickable { activeVideo = vid }
                                        .padding(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ObsidianSurfaceElevated),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(Icons.Rounded.Movie, contentDescription = null, tint = joshColors.iconColor)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = vid.title,
                                            color = joshColors.textColor,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        val posLabel = if (vid.lastPositionMs > 1000L) {
                                            "Continuar en ${formatDuration(vid.lastPositionMs)}"
                                        } else {
                                            "Inicio"
                                        }
                                        Text(
                                            text = "$posLabel • ${formatDuration(vid.durationMs)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = joshColors.textMuted,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteLocalVideo(vid.uriString) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Quitar", tint = joshColors.textMuted)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            StreamingMode.WEB_SHIELD -> {
                OpenWebShieldBrowser(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            }

            StreamingMode.CATALOG -> {
                // Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onQueryChange,
                        placeholder = { Text("Buscar canción, artista o álbum...") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = joshColors.textMuted)
                        },
                        trailingIcon = {
                            IconButton(onClick = onSearchSubmit) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Buscar",
                                    tint = joshColors.iconColor,
                                )
                            }
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = joshColors.cardColor,
                            unfocusedContainerColor = joshColors.cardColor,
                            focusedBorderColor = joshColors.primaryAccent,
                            unfocusedBorderColor = joshColors.glassBorder,
                            focusedTextColor = joshColors.textColor,
                            unfocusedTextColor = joshColors.textColor,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("streaming_search_input"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Source Filter Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(sources) { src ->
                        FilterChip(
                            selected = selectedSource == src,
                            onClick = { onSelectSource(src) },
                            label = { Text(src) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = joshColors.buttonColor.copy(alpha = 0.24f),
                                selectedLabelColor = joshColors.buttonColor,
                            ),
                            modifier = Modifier.testTag("catalog_source_${src.lowercase()}"),
                        )
                    }
                    if (jamendoClientId.isBlank()) {
                        item {
                            FilterChip(
                                selected = false,
                                onClick = { showJamendoKeyDialog = true },
                                label = { Text("Configurar Jamendo") },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                            )
                        }
                    }
                }

                // Genre Filter Chips
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(genres) { genre ->
                        FilterChip(
                            selected = selectedGenre == genre,
                            onClick = { onSelectGenre(genre) },
                            label = { Text(genre) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = joshColors.primaryAccent.copy(alpha = 0.22f),
                                selectedLabelColor = joshColors.primaryAccent,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = joshColors.progressColor)
                        }
                    }

                    errorMessage != null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(24.dp),
                        ) {
                            Text(errorMessage, color = joshColors.textMuted)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onSelectGenre(selectedGenre) },
                                colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = ObsidianBg)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Reintentar", color = ObsidianBg)
                            }
                        }
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 160.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (tracks.isNotEmpty()) {
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(joshColors.buttonColor.copy(alpha = 0.14f))
                                            .border(1.dp, joshColors.buttonColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                            .clickable { onPlayTracks(tracks, 0) }
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Reproducción continua (${tracks.size} pistas)",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = joshColors.textColor,
                                            )
                                            Text(
                                                text = "Sin cortes ni anuncios entre canciones",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = joshColors.textMuted,
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Reproducir cola continua",
                                            tint = joshColors.buttonColor,
                                        )
                                    }
                                }
                            }
                            itemsIndexed(tracks, key = { _, t -> t.id }) { idx, track ->
                                val isCurrent = track.id == currentTrackId
                                val progressPct = downloadProgress[track.id]
                                val isDownloaded = track.remoteTrackId != null &&
                                    ("dl_${track.remoteTrackId}" in downloadedIds)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isCurrent) joshColors.primaryAccent.copy(alpha = 0.14f)
                                            else joshColors.cardColor,
                                        )
                                        .border(
                                            1.dp,
                                            if (isCurrent) joshColors.primaryAccent.copy(alpha = 0.45f)
                                            else joshColors.glassBorder,
                                            RoundedCornerShape(14.dp),
                                        )
                                        .clickable { onPlayTracks(tracks, idx) }
                                        .padding(10.dp),
                                ) {
                                    TrackArtwork(
                                        artworkUri = track.artworkUri,
                                        contentDescription = track.title,
                                        modifier = Modifier.size(54.dp),
                                        isPlaying = isCurrent,
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = track.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrent) joshColors.primaryAccent else joshColors.textColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${track.artist} • ${formatDuration(track.durationMs)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = joshColors.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "Fuente: ${track.sourceLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = joshColors.iconColor,
                                        )
                                    }
                                    when {
                                        progressPct != null -> {
                                            Box(
                                                modifier = Modifier.size(48.dp),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                CircularProgressIndicator(
                                                    progress = { progressPct / 100f },
                                                    color = joshColors.progressColor,
                                                    modifier = Modifier.size(26.dp),
                                                    strokeWidth = 3.dp,
                                                )
                                            }
                                        }

                                        isDownloaded -> {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Descargado",
                                                tint = joshColors.iconColor,
                                                modifier = Modifier.padding(12.dp),
                                            )
                                        }

                                        track.downloadAllowed -> {
                                            IconButton(
                                                onClick = { onDownloadTrack(track) },
                                                modifier = Modifier.testTag("download_${track.id}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Download,
                                                    contentDescription = "Descargar pista permitida",
                                                    tint = joshColors.iconColor,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showJamendoKeyDialog) {
        var clientIdText by remember { mutableStateOf(jamendoClientId) }
        AlertDialog(
            onDismissRequest = { showJamendoKeyDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("API Oficial de Jamendo", color = joshColors.textColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Ingresa tu Client ID gratuito de devportal.jamendo.com para habilitar la búsqueda y reproducción de Jamendo.",
                        color = joshColors.textMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = clientIdText,
                        onValueChange = { clientIdText = it },
                        label = { Text("Jamendo Client ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSaveJamendoClientId(clientIdText)
                    showJamendoKeyDialog = false
                }) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showJamendoKeyDialog = false }) { Text("Cancelar") }
            },
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun OpenWebShieldBrowser(modifier: Modifier = Modifier) {
    val joshColors = LocalJoshColors.current
    val portals = listOf(
        "Archive Audio" to "https://archive.org/details/audio",
        "Jamendo" to "https://www.jamendo.com/start",
        "Audius" to "https://audius.co/explore",
    )
    var currentUrl by remember { mutableStateOf(portals.first().second) }
    var blockedCount by remember { mutableIntStateOf(0) }

    Column(modifier = modifier.padding(horizontal = 12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            portals.forEach { (label, url) ->
                OutlinedButton(
                    onClick = { currentUrl = url },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Brave Shields activo • Anuncios/rastreadores bloqueados: $blockedCount",
            style = MaterialTheme.typography.labelSmall,
            color = joshColors.iconColor,
        )
        Spacer(modifier = Modifier.height(6.dp))
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.javaScriptCanOpenWindowsAutomatically = false
                    settings.setSupportMultipleWindows(false)
                    CookieManager.getInstance().setAcceptThirdPartyCookies(this, false)
                    webViewClient = object : WebViewClient() {
                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?,
                        ): WebResourceResponse? {
                            val reqUrl = request?.url?.toString()
                            val host = request?.url?.host
                            if (AdShieldBlocker.shouldBlockUrl(reqUrl, host)) {
                                blockedCount++
                                AdShieldBlocker.recordBlocked()
                                return WebResourceResponse(
                                    "text/plain",
                                    "utf-8",
                                    ByteArrayInputStream(ByteArray(0)),
                                )
                            }
                            return super.shouldInterceptRequest(view, request)
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            view?.evaluateJavascript(AdShieldBlocker.BRAVE_SHIELD_COSMETIC_JS, null)
                        }
                    }
                    loadUrl(currentUrl)
                }
            },
            update = { webView ->
                if (webView.url != currentUrl) {
                    webView.loadUrl(currentUrl)
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 140.dp)
                .clip(RoundedCornerShape(16.dp)),
        )
    }
}
