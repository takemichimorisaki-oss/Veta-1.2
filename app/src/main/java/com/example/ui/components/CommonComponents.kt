package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.BackgroundStyle
import com.example.data.model.LgbtFlag
import com.example.data.model.ThemePreferences
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.MlmDarkTeal
import com.example.ui.theme.MlmDeepViolet
import com.example.ui.theme.MlmIndigo
import com.example.ui.theme.MlmSkyBlue
import com.example.ui.theme.ObsidianBg
import java.util.Locale

@Composable
fun DynamicBackground(
    themePrefs: ThemePreferences,
    currentArtworkUri: String?,
    modifier: Modifier = Modifier,
) {
    val joshColors = LocalJoshColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(joshColors.backgroundColor),
    ) {
        when (themePrefs.backgroundStyle) {
            BackgroundStyle.SOLID_CUSTOM -> {
                // Uses joshColors.backgroundColor directly
            }

            BackgroundStyle.DARK_TEXTURE -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                joshColors.primaryAccent.copy(alpha = 0.14f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.85f, size.height * 0.12f),
                            radius = size.maxDimension * 0.55f,
                        ),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                joshColors.secondaryAccent.copy(alpha = 0.10f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.15f, size.height * 0.78f),
                            radius = size.maxDimension * 0.5f,
                        ),
                    )
                }
            }

            BackgroundStyle.DARK_GRADIENT -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF06080E),
                                    joshColors.barColor.copy(alpha = 0.92f),
                                    joshColors.primaryAccent.copy(alpha = 0.18f),
                                    Color(0xFF040509),
                                ),
                            ),
                        ),
                )
            }

            BackgroundStyle.PRIDE_AURORA -> {
                val auroraColors = if (themePrefs.lgbtFlag != LgbtFlag.HIDDEN && themePrefs.lgbtFlag.stripeHexes.size >= 3) {
                    listOf(
                        Color(themePrefs.lgbtFlag.stripeHexes.first()),
                        Color(themePrefs.lgbtFlag.stripeHexes[themePrefs.lgbtFlag.stripeHexes.size / 2]),
                        Color(themePrefs.lgbtFlag.stripeHexes.last()),
                    )
                } else {
                    listOf(MlmDarkTeal, MlmSkyBlue, MlmIndigo, MlmDeepViolet)
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(auroraColors[0].copy(alpha = 0.24f), Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.12f),
                            radius = size.maxDimension * 0.55f,
                        ),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(auroraColors[1 % auroraColors.size].copy(alpha = 0.15f), Color.Transparent),
                            center = Offset(size.width * 0.88f, size.height * 0.34f),
                            radius = size.maxDimension * 0.45f,
                        ),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(auroraColors.last().copy(alpha = 0.22f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.82f),
                            radius = size.maxDimension * 0.6f,
                        ),
                    )
                }
            }

            BackgroundStyle.DYNAMIC_ART_BLUR -> {
                val blurModifier = if (themePrefs.backgroundBlurDp > 0.5f) {
                    Modifier.blur(themePrefs.backgroundBlurDp.dp)
                } else {
                    Modifier
                }
                if (!currentArtworkUri.isNullOrBlank()) {
                    AsyncImage(
                        model = currentArtworkUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(blurModifier),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        joshColors.primaryAccent.copy(alpha = 0.26f),
                                        joshColors.backgroundColor,
                                        joshColors.secondaryAccent.copy(alpha = 0.24f),
                                    ),
                                ),
                            ),
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            joshColors.backgroundColor.copy(
                                alpha = themePrefs.backgroundDimAlpha.coerceIn(0.15f, 0.92f),
                            ),
                        ),
                )
            }

            BackgroundStyle.CUSTOM_IMAGE -> {
                val blurModifier = if (themePrefs.backgroundBlurDp > 0.5f) {
                    Modifier.blur(themePrefs.backgroundBlurDp.dp)
                } else {
                    Modifier
                }
                if (!themePrefs.customBackgroundUri.isNullOrBlank()) {
                    AsyncImage(
                        model = themePrefs.customBackgroundUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(blurModifier),
                    )
                }
                val topAlpha = (themePrefs.backgroundDimAlpha * 0.88f).coerceIn(0.12f, 0.92f)
                val bottomAlpha = (themePrefs.backgroundDimAlpha + 0.14f).coerceIn(0.25f, 0.96f)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    joshColors.backgroundColor.copy(alpha = topAlpha),
                                    joshColors.backgroundColor.copy(alpha = bottomAlpha),
                                ),
                            ),
                        ),
                )
            }
        }
    }
}

@Composable
fun MlmPrideFlagBar(
    modifier: Modifier = Modifier,
    height: Dp = 4.dp,
) {
    val joshColors = LocalJoshColors.current
    val flag = joshColors.lgbtFlag
    if (flag == LgbtFlag.HIDDEN || flag.stripeHexes.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50)),
    ) {
        flag.stripeHexes.forEach { hex ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(height)
                    .background(Color(hex)),
            )
        }
    }
}

@Composable
fun TrackArtwork(
    artworkUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 12.dp,
    isPlaying: Boolean = false,
) {
    val joshColors = LocalJoshColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    listOf(
                        joshColors.primaryAccent.copy(alpha = 0.35f),
                        joshColors.secondaryAccent.copy(alpha = 0.45f),
                    ),
                ),
            )
            .border(1.dp, joshColors.glassBorder, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = joshColors.textColor.copy(alpha = 0.65f),
            modifier = Modifier.size(24.dp),
        )
        if (!artworkUri.isNullOrBlank()) {
            AsyncImage(
                model = artworkUri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (isPlaying) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg.copy(alpha = 0.42f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Reproduciendo",
                    tint = joshColors.iconColor,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
fun TrackListRow(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    onPlayNext: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onShowDetails: () -> Unit,
    onDeleteSaved: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val joshColors = LocalJoshColors.current
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isCurrent) {
                    joshColors.primaryAccent.copy(alpha = 0.16f)
                } else {
                    joshColors.cardColor.copy(alpha = 0.84f)
                },
            )
            .border(
                width = 1.dp,
                color = if (isCurrent) joshColors.primaryAccent.copy(alpha = 0.48f) else joshColors.glassBorder,
                shape = RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TrackArtwork(
            artworkUri = track.artworkUri,
            contentDescription = track.title,
            modifier = Modifier.size(52.dp),
            cornerRadius = 12.dp,
            isPlaying = isCurrent && isPlaying,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                color = if (isCurrent) joshColors.primaryAccent else joshColors.textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${track.artist} • ${track.album}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = joshColors.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (track.durationMs > 0) {
                    Text(
                        text = "  ${formatDuration(track.durationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = joshColors.textMuted.copy(alpha = 0.78f),
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "Fuente: ${track.sourceLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = joshColors.iconColor.copy(alpha = 0.9f),
                maxLines = 1,
            )
        }

        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier
                .size(48.dp)
                .testTag("track_fav_${track.id}"),
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos",
                tint = if (isFavorite) joshColors.primaryAccent else joshColors.textMuted,
            )
        }

        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.testTag("track_menu_${track.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = "Opciones de ${track.title}",
                    tint = joshColors.textMuted,
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos") },
                    leadingIcon = {
                        Icon(
                            if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onToggleFavorite()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Reproducir siguiente") },
                    leadingIcon = { Icon(Icons.Rounded.QueueMusic, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        onPlayNext()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Añadir a playlist") },
                    leadingIcon = { Icon(Icons.Rounded.PlaylistAdd, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        onAddToPlaylist()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Opciones y detalles") },
                    leadingIcon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                    onClick = {
                        menuExpanded = false
                        onShowDetails()
                    },
                )
                if (onDeleteSaved != null &&
                    (track.source == TrackSource.DOWNLOADED_STREAM || track.source == TrackSource.IMPORTED_FILE)
                ) {
                    DropdownMenuItem(
                        text = { Text("Eliminar archivo guardado") },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                        onClick = {
                            menuExpanded = false
                            onDeleteSaved()
                        },
                    )
                }
            }
        }
    }
}

fun formatDuration(durationMs: Long): String {
    if (durationMs <= 0L) return "0:00"
    val totalSeconds = durationMs / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", minutes, seconds)
}
