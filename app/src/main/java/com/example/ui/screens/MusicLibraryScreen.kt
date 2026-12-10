package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Playlist
import com.example.data.model.SortOrder
import com.example.data.model.Track
import com.example.ui.components.TrackListRow
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import kotlinx.coroutines.launch

@Composable
fun MusicLibraryScreen(
    tracks: List<Track>,
    allRawTracks: List<Track>,
    favoriteIds: Set<String>,
    playlists: List<Playlist>,
    currentTrackId: String?,
    isPlaying: Boolean,
    searchQuery: String,
    sortOrder: SortOrder,
    hasAudioPermission: Boolean,
    onSearchChange: (String) -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenVipThemes: () -> Unit,
    onRequestAudioScan: () -> Unit,
    onImportAudioFiles: () -> Unit,
    onPlayTracks: (List<Track>, Int, Boolean) -> Unit,
    onPlayNext: (Track) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onAddToPlaylistRequest: (Track) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onRemoveFromPlaylist: (Long, String) -> Unit,
    onDeleteSavedTrack: (Track) -> Unit,
    onShowTrackDetails: (Track) -> Unit,
    onGoToStreaming: () -> Unit,
) {
    val joshColors = LocalJoshColors.current
    val tabs = listOf("Canciones", "Favoritos", "Playlists", "Álbumes", "Carpetas", "Artistas")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    var sortMenuExpanded by remember { mutableStateOf(false) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var selectedPlaylistDetail by remember { mutableStateOf<Playlist?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Search & VIP Crown Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("music_drawer_button"),
            ) {
                Icon(Icons.Rounded.Menu, contentDescription = "Menú", tint = joshColors.textColor)
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Buscar canciones, álbumes...", maxLines = 1) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = joshColors.textMuted)
                },
                singleLine = true,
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
                    .weight(1f)
                    .height(50.dp)
                    .testTag("music_search_input"),
            )

            IconButton(
                onClick = onOpenVipThemes,
                modifier = Modifier.testTag("music_vip_crown"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.WorkspacePremium,
                    contentDescription = "Personalización VIP Gratis",
                    tint = joshColors.iconColor,
                )
            }
        }

        // Scrollable Swipeable Tabs
        ScrollableTabRow(
            selectedTabIndex = pagerState.currentPage,
            containerColor = Color.Transparent,
            contentColor = joshColors.primaryAccent,
            edgePadding = 12.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[pagerState.currentPage]),
                    color = joshColors.primaryAccent,
                    height = 3.dp,
                )
            },
            divider = {},
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = pagerState.currentPage == index,
                    onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                    text = {
                        Text(
                            text = title,
                            fontWeight = if (pagerState.currentPage == index) FontWeight.Bold else FontWeight.Medium,
                            color = if (pagerState.currentPage == index) joshColors.primaryAccent else joshColors.textMuted,
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.testTag("library_tab_$index"),
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
        ) { page ->
            when (page) {
                0 -> SongsTabContent(
                    tracks = tracks,
                    favoriteIds = favoriteIds,
                    currentTrackId = currentTrackId,
                    isPlaying = isPlaying,
                    sortOrder = sortOrder,
                    sortMenuExpanded = sortMenuExpanded,
                    hasAudioPermission = hasAudioPermission,
                    onToggleSortMenu = { sortMenuExpanded = it },
                    onSortChange = onSortChange,
                    onRequestAudioScan = onRequestAudioScan,
                    onImportAudioFiles = onImportAudioFiles,
                    onPlayTracks = onPlayTracks,
                    onPlayNext = onPlayNext,
                    onToggleFavorite = onToggleFavorite,
                    onAddToPlaylistRequest = onAddToPlaylistRequest,
                    onDeleteSavedTrack = onDeleteSavedTrack,
                    onShowTrackDetails = onShowTrackDetails,
                    onGoToStreaming = onGoToStreaming,
                )

                1 -> FavoritesTabContent(
                    favoriteTracks = tracks.filter { it.id in favoriteIds },
                    favoriteIds = favoriteIds,
                    currentTrackId = currentTrackId,
                    isPlaying = isPlaying,
                    onPlayTracks = onPlayTracks,
                    onPlayNext = onPlayNext,
                    onToggleFavorite = onToggleFavorite,
                    onAddToPlaylistRequest = onAddToPlaylistRequest,
                    onDeleteSavedTrack = onDeleteSavedTrack,
                    onShowTrackDetails = onShowTrackDetails,
                )

                2 -> PlaylistsTabContent(
                    playlists = playlists,
                    allTracks = allRawTracks,
                    onCreatePlaylistClick = { showCreatePlaylistDialog = true },
                    onOpenPlaylist = { selectedPlaylistDetail = it },
                    onPlayPlaylist = { pl ->
                        val plTracks = allRawTracks.filter { it.id in pl.trackIds }
                        if (plTracks.isNotEmpty()) onPlayTracks(plTracks, 0, false)
                    },
                    onDeletePlaylist = onDeletePlaylist,
                )

                3 -> GroupedTabContent(
                    groups = tracks.groupBy { it.album },
                    icon = Icons.Rounded.Album,
                    emptyText = "No hay álbumes en tu biblioteca local.",
                    onPlayGroup = { groupTracks ->
                        if (groupTracks.isNotEmpty()) onPlayTracks(groupTracks, 0, false)
                    },
                )

                4 -> GroupedTabContent(
                    groups = tracks.groupBy { it.folderName },
                    icon = Icons.Rounded.Folder,
                    emptyText = "No hay carpetas de audio detectadas aún.",
                    onPlayGroup = { groupTracks ->
                        if (groupTracks.isNotEmpty()) onPlayTracks(groupTracks, 0, false)
                    },
                )

                5 -> GroupedTabContent(
                    groups = tracks.groupBy { it.artist },
                    icon = Icons.Rounded.Person,
                    emptyText = "No hay artistas en tu biblioteca local.",
                    onPlayGroup = { groupTracks ->
                        if (groupTracks.isNotEmpty()) onPlayTracks(groupTracks, 0, false)
                    },
                )
            }
        }
    }

    if (showCreatePlaylistDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreatePlaylistDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Nueva Playlist", color = joshColors.textColor) },
            text = {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre de la playlist") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onCreatePlaylist(name)
                        showCreatePlaylistDialog = false
                    }
                }) {
                    Text("Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylistDialog = false }) { Text("Cancelar") }
            },
        )
    }

    selectedPlaylistDetail?.let { pl ->
        val freshPl = playlists.find { it.id == pl.id } ?: pl
        val plTracks = allRawTracks.filter { it.id in freshPl.trackIds }
        AlertDialog(
            onDismissRequest = { selectedPlaylistDetail = null },
            containerColor = ObsidianSurface,
            title = { Text(freshPl.name, color = joshColors.textColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (plTracks.isEmpty()) {
                        Text(
                            "Playlist vacía. Usa el menú de 3 puntos en cualquier canción para agregar pistas.",
                            color = joshColors.textMuted,
                        )
                    } else {
                        plTracks.forEachIndexed { idx, track ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianSurfaceElevated)
                                    .clickable {
                                        onPlayTracks(plTracks, idx, false)
                                        selectedPlaylistDetail = null
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.title, color = joshColors.textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.artist, style = MaterialTheme.typography.bodySmall, color = joshColors.textMuted, maxLines = 1)
                                }
                                IconButton(onClick = { onRemoveFromPlaylist(freshPl.id, track.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Quitar", tint = joshColors.textMuted)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (plTracks.isNotEmpty()) {
                    Button(onClick = {
                        onPlayTracks(plTracks, 0, false)
                        selectedPlaylistDetail = null
                    }) {
                        Text("Reproducir todo")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedPlaylistDetail = null }) { Text("Cerrar") }
            },
        )
    }
}

@Composable
private fun SongsTabContent(
    tracks: List<Track>,
    favoriteIds: Set<String>,
    currentTrackId: String?,
    isPlaying: Boolean,
    sortOrder: SortOrder,
    sortMenuExpanded: Boolean,
    hasAudioPermission: Boolean,
    onToggleSortMenu: (Boolean) -> Unit,
    onSortChange: (SortOrder) -> Unit,
    onRequestAudioScan: () -> Unit,
    onImportAudioFiles: () -> Unit,
    onPlayTracks: (List<Track>, Int, Boolean) -> Unit,
    onPlayNext: (Track) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onAddToPlaylistRequest: (Track) -> Unit,
    onDeleteSavedTrack: (Track) -> Unit,
    onShowTrackDetails: (Track) -> Unit,
    onGoToStreaming: () -> Unit,
) {
    val joshColors = LocalJoshColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(joshColors.buttonColor)
                        .clickable(enabled = tracks.isNotEmpty()) { onPlayTracks(tracks, 0, false) }
                        .testTag("pill_play_all"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = ObsidianBg,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Reproducir",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianBg,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(joshColors.cardColor)
                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(50))
                        .clickable(enabled = tracks.isNotEmpty()) { onPlayTracks(tracks, 0, true) }
                        .testTag("pill_shuffle_all"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = null,
                        tint = joshColors.iconColor,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Aleatorio",
                        style = MaterialTheme.typography.labelLarge,
                        color = joshColors.textColor,
                    )
                }

                Box {
                    IconButton(
                        onClick = { onToggleSortMenu(true) },
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(joshColors.cardColor)
                            .border(1.dp, joshColors.glassBorder, RoundedCornerShape(50)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sort,
                            contentDescription = "Ordenar por ${sortOrder.label}",
                            tint = joshColors.textColor,
                        )
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { onToggleSortMenu(false) },
                    ) {
                        SortOrder.entries.forEach { order ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = order.label,
                                        color = if (order == sortOrder) joshColors.primaryAccent else joshColors.textColor,
                                    )
                                },
                                onClick = {
                                    onToggleSortMenu(false)
                                    onSortChange(order)
                                },
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onRequestAudioScan,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasAudioPermission) "Reescanear" else "Escanear Audio",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = onImportAudioFiles,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Importar Audio", maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        if (tracks.isEmpty()) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(joshColors.cardColor)
                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(20.dp))
                        .padding(24.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = joshColors.iconColor,
                        modifier = Modifier.size(48.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tu biblioteca local está vacía",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = joshColors.textColor,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Escanea los audios de tu teléfono, importa archivos locales o escucha música en Streaming sin internet después de descargar pistas permitidas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = joshColors.textMuted,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onGoToStreaming,
                        colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                    ) {
                        Text("Explorar Música en Línea", color = ObsidianBg)
                    }
                }
            }
        } else {
            itemsIndexed(tracks, key = { _, item -> item.id }) { idx, track ->
                val isFav = track.id in favoriteIds
                TrackListRow(
                    track = track,
                    isCurrent = track.id == currentTrackId,
                    isPlaying = isPlaying,
                    isFavorite = isFav,
                    onToggleFavorite = { onToggleFavorite(track.id, isFav) },
                    onClick = { onPlayTracks(tracks, idx, false) },
                    onPlayNext = { onPlayNext(track) },
                    onAddToPlaylist = { onAddToPlaylistRequest(track) },
                    onShowDetails = { onShowTrackDetails(track) },
                    onDeleteSaved = { onDeleteSavedTrack(track) },
                )
            }
        }
    }
}

@Composable
private fun FavoritesTabContent(
    favoriteTracks: List<Track>,
    favoriteIds: Set<String>,
    currentTrackId: String?,
    isPlaying: Boolean,
    onPlayTracks: (List<Track>, Int, Boolean) -> Unit,
    onPlayNext: (Track) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    onAddToPlaylistRequest: (Track) -> Unit,
    onDeleteSavedTrack: (Track) -> Unit,
    onShowTrackDetails: (Track) -> Unit,
) {
    val joshColors = LocalJoshColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (favoriteTracks.isEmpty()) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(joshColors.cardColor)
                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(20.dp))
                        .padding(24.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = null,
                        tint = joshColors.iconColor,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Sin canciones favoritas", fontWeight = FontWeight.Bold, color = joshColors.textColor)
                    Text(
                        "Toca el corazón en cualquier canción para guardarla aquí.",
                        style = MaterialTheme.typography.bodySmall,
                        color = joshColors.textMuted,
                    )
                }
            }
        } else {
            item {
                Button(
                    onClick = { onPlayTracks(favoriteTracks, 0, false) },
                    colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = ObsidianBg)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reproducir Favoritos (${favoriteTracks.size})", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            }
            itemsIndexed(favoriteTracks, key = { _, t -> t.id }) { idx, track ->
                val isFav = track.id in favoriteIds
                TrackListRow(
                    track = track,
                    isCurrent = track.id == currentTrackId,
                    isPlaying = isPlaying,
                    isFavorite = isFav,
                    onToggleFavorite = { onToggleFavorite(track.id, isFav) },
                    onClick = { onPlayTracks(favoriteTracks, idx, false) },
                    onPlayNext = { onPlayNext(track) },
                    onAddToPlaylist = { onAddToPlaylistRequest(track) },
                    onShowDetails = { onShowTrackDetails(track) },
                    onDeleteSaved = { onDeleteSavedTrack(track) },
                )
            }
        }
    }
}

@Composable
private fun PlaylistsTabContent(
    playlists: List<Playlist>,
    allTracks: List<Track>,
    onCreatePlaylistClick: () -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onPlayPlaylist: (Playlist) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
) {
    val joshColors = LocalJoshColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Button(
                onClick = onCreatePlaylistClick,
                colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = ObsidianBg)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Crear Nueva Playlist", color = ObsidianBg, fontWeight = FontWeight.Bold)
            }
        }
        if (playlists.isEmpty()) {
            item {
                Text(
                    text = "Aún no tienes playlists. Crea una o añade canciones desde el menú de tres puntos.",
                    color = joshColors.textMuted,
                    modifier = Modifier.padding(top = 16.dp),
                )
            }
        } else {
            itemsIndexed(playlists, key = { _, p -> p.id }) { _, playlist ->
                val count = allTracks.count { it.id in playlist.trackIds }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(joshColors.cardColor)
                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(14.dp))
                        .clickable { onOpenPlaylist(playlist) }
                        .padding(14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QueueMusic,
                        contentDescription = null,
                        tint = joshColors.iconColor,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(playlist.name, fontWeight = FontWeight.Bold, color = joshColors.textColor)
                        Text("$count canciones", style = MaterialTheme.typography.bodySmall, color = joshColors.textMuted)
                    }
                    IconButton(onClick = { onPlayPlaylist(playlist) }) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Reproducir", tint = joshColors.iconColor)
                    }
                    IconButton(onClick = { onDeletePlaylist(playlist.id) }) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Eliminar playlist",
                            tint = joshColors.textMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GroupedTabContent(
    groups: Map<String, List<Track>>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    emptyText: String,
    onPlayGroup: (List<Track>) -> Unit,
) {
    val joshColors = LocalJoshColors.current
    val entries = groups.entries.sortedBy { it.key.lowercase() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (entries.isEmpty()) {
            item {
                Text(emptyText, color = joshColors.textMuted, modifier = Modifier.padding(16.dp))
            }
        } else {
            itemsIndexed(entries, key = { _, e -> e.key }) { _, entry ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(joshColors.cardColor)
                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(14.dp))
                        .clickable { onPlayGroup(entry.value) }
                        .padding(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianSurfaceElevated),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(icon, contentDescription = null, tint = joshColors.iconColor)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.key,
                            fontWeight = FontWeight.SemiBold,
                            color = joshColors.textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${entry.value.size} pista(s)",
                            style = MaterialTheme.typography.bodySmall,
                            color = joshColors.textMuted,
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Reproducir grupo",
                        tint = joshColors.iconColor,
                    )
                }
            }
        }
    }
}
