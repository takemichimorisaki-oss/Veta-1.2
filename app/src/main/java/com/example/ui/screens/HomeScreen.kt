package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AudioToolPreferences
import com.example.data.model.EqPreset
import com.example.data.model.HomeModuleType
import com.example.data.model.LgbtFlag
import com.example.data.model.Playlist
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.model.UserProfile
import com.example.ui.components.MlmPrideFlagBar
import com.example.ui.components.TrackArtwork
import com.example.ui.theme.LocalJoshColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    userProfile: UserProfile,
    libraryTracks: List<Track>,
    recentTracks: List<Track>,
    recommendedTracks: List<Track>,
    playlists: List<Playlist>,
    audioPrefs: AudioToolPreferences,
    homeModulesOrder: List<HomeModuleType>,
    onMoveHomeModule: (Int, Int) -> Unit,
    onToggleEq: (Boolean) -> Unit,
    onSelectEqPreset: (EqPreset) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenDrivingMode: () -> Unit,
    onOpenWidgets: () -> Unit,
    onImportFiles: () -> Unit,
    onPlayTracks: (List<Track>, Int, Boolean) -> Unit,
    onPlayTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onGoToStreaming: () -> Unit,
) {
    val joshColors = LocalJoshColors.current
    var editModulesOrder by remember { mutableStateOf(false) }

    val offlineTracks = remember(libraryTracks) {
        libraryTracks.filter {
            it.source == TrackSource.DOWNLOADED_STREAM || it.source == TrackSource.IMPORTED_FILE
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("home_drawer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "Abrir menú",
                        tint = joshColors.textColor,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, ${userProfile.name}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = joshColors.textColor,
                    )
                    Text(
                        text = "Reproductor de Música Josh • Sin Anuncios",
                        style = MaterialTheme.typography.bodySmall,
                        color = joshColors.primaryAccent,
                    )
                }
                IconButton(onClick = onOpenWidgets) {
                    Icon(
                        imageVector = Icons.Rounded.Widgets,
                        contentDescription = "Widgets externos",
                        tint = joshColors.iconColor,
                    )
                }
                IconButton(
                    onClick = onOpenThemes,
                    modifier = Modifier.testTag("home_vip_crown"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "Personalización VIP gratis",
                        tint = joshColors.iconColor,
                    )
                }
            }
        }

        // Pride & Theme Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                joshColors.miniPlayerBg.copy(alpha = 0.35f),
                                joshColors.secondaryAccent.copy(alpha = 0.25f),
                                joshColors.cardColor,
                            ),
                        ),
                    )
                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenThemes)
                    .padding(18.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (joshColors.lgbtFlag != LgbtFlag.HIDDEN) {
                            Row(
                                modifier = Modifier
                                    .size(width = 48.dp, height = 30.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(6.dp)),
                            ) {
                                joshColors.lgbtFlag.stripeHexes.forEach { hex ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(30.dp)
                                            .background(Color(hex)),
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (joshColors.lgbtFlag == LgbtFlag.HIDDEN) {
                                    "Estudio de Temas Libres"
                                } else {
                                    "Edición ${joshColors.lgbtFlag.label}"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = joshColors.textColor,
                            )
                            Text(
                                text = "Personaliza colores HEX, widgets y banderas gratis",
                                style = MaterialTheme.typography.bodySmall,
                                color = joshColors.textMuted,
                            )
                        }
                    }
                    if (joshColors.lgbtFlag != LgbtFlag.HIDDEN) {
                        Spacer(modifier = Modifier.height(14.dp))
                        MlmPrideFlagBar(height = 4.dp)
                    }
                }
            }
        }

        // Quick Access Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Accesos Rápidos",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = joshColors.textColor,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        title = "Reproducir",
                        icon = Icons.Rounded.PlayArrow,
                        onClick = {
                            val list = libraryTracks.ifEmpty { recommendedTracks }
                            if (list.isNotEmpty()) onPlayTracks(list, 0, false)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        title = "Aleatorio",
                        icon = Icons.Rounded.Shuffle,
                        onClick = {
                            val list = libraryTracks.ifEmpty { recommendedTracks }
                            if (list.isNotEmpty()) onPlayTracks(list, 0, true)
                        },
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        title = "Importar",
                        icon = Icons.Rounded.FolderOpen,
                        onClick = onImportFiles,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionTile(
                        title = "Ecualizador",
                        icon = Icons.Rounded.Equalizer,
                        onClick = onOpenEqualizer,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        title = "Conductor",
                        icon = Icons.Rounded.DirectionsCar,
                        onClick = onOpenDrivingMode,
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionTile(
                        title = "Temas",
                        icon = Icons.Rounded.Palette,
                        onClick = onOpenThemes,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Reorderable Internal Modules Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Módulos Interactivos",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = joshColors.textColor,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(joshColors.cardColor)
                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(50))
                        .clickable { editModulesOrder = !editModulesOrder }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("home_reorder_toggle"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Reordenar módulos",
                        tint = joshColors.iconColor,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (editModulesOrder) "Listo" else "Reordenar",
                        style = MaterialTheme.typography.labelMedium,
                        color = joshColors.textColor,
                    )
                }
            }
        }

        // Dynamic Reorderable Home Widgets
        homeModulesOrder.forEachIndexed { moduleIndex, moduleType ->
            item(key = moduleType.name) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(joshColors.cardColor)
                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(20.dp))
                        .padding(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = moduleType.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = joshColors.textColor,
                            )
                            Text(
                                text = moduleType.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = joshColors.textMuted,
                            )
                        }
                        if (editModulesOrder) {
                            IconButton(
                                onClick = { onMoveHomeModule(moduleIndex, -1) },
                                enabled = moduleIndex > 0,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowUpward,
                                    contentDescription = "Subir módulo",
                                    tint = if (moduleIndex > 0) joshColors.iconColor else joshColors.textMuted.copy(alpha = 0.35f),
                                )
                            }
                            IconButton(
                                onClick = { onMoveHomeModule(moduleIndex, 1) },
                                enabled = moduleIndex < homeModulesOrder.lastIndex,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowDownward,
                                    contentDescription = "Bajar módulo",
                                    tint = if (moduleIndex < homeModulesOrder.lastIndex) joshColors.iconColor else joshColors.textMuted.copy(alpha = 0.35f),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    when (moduleType) {
                        HomeModuleType.RECENT_PLAYED -> {
                            if (recentTracks.isEmpty()) {
                                Text(
                                    text = "Reproduce tu primera canción para construir tu historial reciente.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = joshColors.textMuted,
                                )
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(recentTracks.take(10), key = { "rec_${it.id}" }) { track ->
                                        Column(
                                            modifier = Modifier
                                                .width(120.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(joshColors.backgroundColor.copy(alpha = 0.5f))
                                                .border(1.dp, joshColors.glassBorder, RoundedCornerShape(14.dp))
                                                .clickable { onPlayTrack(track) }
                                                .padding(8.dp),
                                        ) {
                                            TrackArtwork(
                                                artworkUri = track.artworkUri,
                                                contentDescription = track.title,
                                                cornerRadius = 10.dp,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(92.dp),
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = track.title,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = joshColors.textColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = track.artist,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = joshColors.textMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HomeModuleType.OFFLINE_DOWNLOADS -> {
                            if (offlineTracks.isEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = "Aún no tienes pistas descargadas o importadas.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = joshColors.textMuted,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = onGoToStreaming) {
                                        Text("Explorar", color = joshColors.primaryAccent)
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    offlineTracks.take(3).forEachIndexed { idx, track ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(joshColors.backgroundColor.copy(alpha = 0.5f))
                                                .clickable { onPlayTracks(offlineTracks, idx, false) }
                                                .padding(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DownloadDone,
                                                contentDescription = null,
                                                tint = joshColors.iconColor,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = track.title,
                                                    color = joshColors.textColor,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = track.artist,
                                                    color = joshColors.textMuted,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    maxLines = 1,
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.PlayArrow,
                                                contentDescription = "Reproducir",
                                                tint = joshColors.primaryAccent,
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HomeModuleType.QUICK_PLAYLISTS -> {
                            if (playlists.isEmpty()) {
                                Text(
                                    text = "Crea una playlist en la pestaña Música para verla aquí.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = joshColors.textMuted,
                                )
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(playlists, key = { "qpl_${it.id}" }) { pl ->
                                        val plTracks = libraryTracks.filter { it.id in pl.trackIds }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(joshColors.backgroundColor.copy(alpha = 0.5f))
                                                .border(1.dp, joshColors.glassBorder, RoundedCornerShape(14.dp))
                                                .clickable {
                                                    if (plTracks.isNotEmpty()) onPlayTracks(plTracks, 0, false)
                                                }
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PlaylistPlay,
                                                contentDescription = null,
                                                tint = joshColors.iconColor,
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = pl.name,
                                                    color = joshColors.textColor,
                                                    fontWeight = FontWeight.SemiBold,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                )
                                                Text(
                                                    text = "${plTracks.size} pistas",
                                                    color = joshColors.textMuted,
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HomeModuleType.MINI_EQUALIZER -> {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = if (audioPrefs.eqEnabled) {
                                            "Activo: ${audioPrefs.eqPreset.label} • Booster ${audioPrefs.volumeBoostMb / 10}%"
                                        } else {
                                            "Ecualizador desactivado"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = joshColors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Switch(
                                        checked = audioPrefs.eqEnabled,
                                        onCheckedChange = onToggleEq,
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    EqPreset.entries.filter { it != EqPreset.CUSTOM }.forEach { preset ->
                                        FilterChip(
                                            selected = audioPrefs.eqPreset == preset,
                                            onClick = { onSelectEqPreset(preset) },
                                            label = { Text(preset.label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = joshColors.primaryAccent.copy(alpha = 0.22f),
                                                selectedLabelColor = joshColors.primaryAccent,
                                            ),
                                        )
                                    }
                                    TextButton(onClick = onOpenEqualizer) {
                                        Text("Ajuste fino", color = joshColors.iconColor)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Online Recommendations
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recomendaciones Sin Anuncios",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = joshColors.textColor,
                )
                Text(
                    text = "Ver todo",
                    style = MaterialTheme.typography.labelLarge,
                    color = joshColors.primaryAccent,
                    modifier = Modifier.clickable(onClick = onGoToStreaming),
                )
            }
        }

        if (recommendedTracks.isEmpty()) {
            item {
                Text(
                    text = "Conéctate para explorar pistas en tendencia o reproduce música local en la pestaña Música.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = joshColors.textMuted,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            items(recommendedTracks.take(6), key = { it.id }) { track ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(joshColors.glassSurface)
                        .border(1.dp, joshColors.glassBorder, RoundedCornerShape(14.dp))
                        .clickable { onPlayTrack(track) }
                        .padding(10.dp),
                ) {
                    TrackArtwork(
                        artworkUri = track.artworkUri,
                        contentDescription = track.title,
                        modifier = Modifier.size(50.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = joshColors.textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${track.artist} • Fuente: ${track.sourceLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = joshColors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (track.downloadAllowed) {
                        IconButton(onClick = { onDownloadTrack(track) }) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = "Descargar ${track.title}",
                                tint = joshColors.iconColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val joshColors = LocalJoshColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(joshColors.glassSurface)
            .border(1.dp, joshColors.glassBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(joshColors.primaryAccent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = joshColors.primaryAccent,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = joshColors.textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
