package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Track
import com.example.data.model.UserProfile
import com.example.ui.components.MlmPrideFlagBar
import com.example.ui.components.TrackArtwork
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    libraryTracks: List<Track>,
    recentTracks: List<Track>,
    recommendedTracks: List<Track>,
    onOpenDrawer: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenDrivingMode: () -> Unit,
    onImportFiles: () -> Unit,
    onPlayTracks: (List<Track>, Int, Boolean) -> Unit,
    onPlayTrack: (Track) -> Unit,
    onDownloadTrack: (Track) -> Unit,
    onGoToStreaming: () -> Unit,
) {
    val joshColors = LocalJoshColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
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
                        tint = TextPrimary,
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, ${userProfile.name}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                    )
                    Text(
                        text = "Reproductor de Música Josh • Sin Anuncios",
                        style = MaterialTheme.typography.bodySmall,
                        color = joshColors.primaryAccent,
                    )
                }
                IconButton(
                    onClick = onOpenThemes,
                    modifier = Modifier.testTag("home_vip_crown"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WorkspacePremium,
                        contentDescription = "Personalización VIP gratis",
                        tint = joshColors.primaryAccent,
                    )
                }
            }
        }

        // MLM Pride Hero Card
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
                                ObsidianSurfaceElevated,
                            ),
                        ),
                    )
                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(22.dp))
                    .clickable(onClick = onOpenThemes)
                    .padding(18.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.mlm_pride_flag),
                            contentDescription = "Bandera Orgullo MLM",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 48.dp, height = 30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .border(1.dp, joshColors.glassBorder, RoundedCornerShape(6.dp)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Edición Oscura MLM Pride",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Personaliza colores, fondos y disco vinilo gratis",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    MlmPrideFlagBar(height = 4.dp)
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
                    color = TextPrimary,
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

        // Recently Played
        item {
            Column {
                Text(
                    text = "Escuchado Recientemente",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (recentTracks.isEmpty()) {
                    Text(
                        text = "Reproduce tu primera canción para construir tu historial reciente.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(recentTracks.take(10), key = { it.id }) { track ->
                            Column(
                                modifier = Modifier
                                    .width(132.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(joshColors.glassSurface)
                                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(16.dp))
                                    .clickable { onPlayTrack(track) }
                                    .padding(10.dp),
                            ) {
                                TrackArtwork(
                                    artworkUri = track.artworkUri,
                                    contentDescription = track.title,
                                    cornerRadius = 12.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = track.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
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
                    color = TextPrimary,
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
                    color = TextSecondary,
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
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(onClick = { onDownloadTrack(track) }) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Descargar ${track.title}",
                            tint = joshColors.primaryAccent,
                        )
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
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
