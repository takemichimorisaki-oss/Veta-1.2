package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.Track
import com.example.ui.components.TrackArtwork
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StreamingScreen(
    searchQuery: String,
    selectedGenre: String,
    tracks: List<Track>,
    downloadedIds: Set<String>,
    downloadProgress: Map<String, Int>,
    isLoading: Boolean,
    errorMessage: String?,
    currentTrackId: String?,
    onQueryChange: (String) -> Unit,
    onSearchSubmit: () -> Unit,
    onSelectGenre: (String) -> Unit,
    onPlayTracks: (List<Track>, Int) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onOpenDrawer: () -> Unit,
) {
    val joshColors = LocalJoshColors.current
    val context = LocalContext.current
    val genres = listOf("Todo", "Electronic", "Pop", "Hip-Hop/Rap", "Lo-Fi", "Rock", "R&B/Soul")

    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var showVideoPlayerMode by remember { mutableStateOf(false) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                selectedVideoUri = uri
                showVideoPlayerMode = true
            }
        },
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header + Mode Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Rounded.Menu, contentDescription = "Menú", tint = TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Streaming & Video",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = joshColors.primaryAccent,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Reproducción limpia 0% anuncios • Segundo plano",
                        style = MaterialTheme.typography.labelSmall,
                        color = joshColors.primaryAccent,
                    )
                }
            }
            OutlinedButton(
                onClick = {
                    if (showVideoPlayerMode) {
                        showVideoPlayerMode = false
                    } else {
                        videoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                        )
                    }
                },
                modifier = Modifier.testTag("streaming_video_toggle"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Movie,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (showVideoPlayerMode) "Música" else "Video")
            }
        }

        if (showVideoPlayerMode && selectedVideoUri != null) {
            LocalVideoPlayerCard(
                videoUri = selectedVideoUri!!,
                onPickAnother = {
                    videoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                    )
                },
                onBackToAudio = { showVideoPlayerMode = false },
                context = context,
            )
        } else {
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
                    placeholder = { Text("Buscar música o artistas en línea...") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary)
                    },
                    trailingIcon = {
                        IconButton(onClick = onSearchSubmit) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Buscar",
                                tint = joshColors.primaryAccent,
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearchSubmit() }),
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = joshColors.glassSurface,
                        unfocusedContainerColor = joshColors.glassSurface,
                        focusedBorderColor = joshColors.primaryAccent,
                        unfocusedBorderColor = joshColors.glassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("streaming_search_input"),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Genre Chips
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

            Spacer(modifier = Modifier.height(10.dp))

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = joshColors.primaryAccent)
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
                        Text(errorMessage, color = TextSecondary)
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onSelectGenre(selectedGenre) },
                            colors = ButtonDefaults.buttonColors(containerColor = joshColors.primaryAccent),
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
                                        else joshColors.glassSurface,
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
                                        color = if (isCurrent) joshColors.primaryAccent else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${track.artist} • ${formatDuration(track.durationMs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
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
                                                color = joshColors.primaryAccent,
                                                modifier = Modifier.size(26.dp),
                                                strokeWidth = 3.dp,
                                            )
                                        }
                                    }

                                    isDownloaded -> {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Descargado",
                                            tint = joshColors.primaryAccent,
                                            modifier = Modifier.padding(12.dp),
                                        )
                                    }

                                    else -> {
                                        IconButton(
                                            onClick = { onDownloadTrack(track) },
                                            modifier = Modifier.testTag("download_${track.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Download,
                                                contentDescription = "Descargar MP3 sin conexión",
                                                tint = joshColors.primaryAccent,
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

@Composable
private fun LocalVideoPlayerCard(
    videoUri: Uri,
    onPickAnother: () -> Unit,
    onBackToAudio: () -> Unit,
    context: android.content.Context,
) {
    val joshColors = LocalJoshColors.current
    val exoPlayer = remember(videoUri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUri))
            prepare()
            playWhenReady = true
        }
    }
    DisposableEffect(exoPlayer) {
        onDispose { exoPlayer.release() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(ObsidianSurfaceElevated)
                .border(1.dp, joshColors.glassBorder, RoundedCornerShape(18.dp)),
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = onPickAnother,
                colors = ButtonDefaults.buttonColors(containerColor = joshColors.primaryAccent),
                modifier = Modifier.weight(1f),
            ) {
                Text("Elegir otro video", color = ObsidianBg)
            }
            OutlinedButton(
                onClick = onBackToAudio,
                modifier = Modifier.weight(1f),
            ) {
                Text("Volver a Streaming")
            }
        }
    }
}
