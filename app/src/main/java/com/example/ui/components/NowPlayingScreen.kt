package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.common.Player
import coil.compose.AsyncImage
import com.example.data.model.DiscStyle
import com.example.data.model.ThemePreferences
import com.example.data.model.TrackSource
import com.example.player.PlayerUiState
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.MlmEmerald
import com.example.ui.theme.MlmIndigo
import com.example.ui.theme.MlmPrideAccentColors
import com.example.ui.theme.MlmSkyBlue
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.sin

@Composable
fun NowPlayingScreen(
    playerState: PlayerUiState,
    themePrefs: ThemePreferences,
    onDismiss: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onCycleDiscStyle: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenDrivingMode: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenThemes: () -> Unit = {},
    onOpenSongOptions: () -> Unit = {},
    onDownloadTrack: (() -> Unit)? = null,
) {
    BackHandler(onBack = onDismiss)
    val track = playerState.currentTrack ?: return
    val joshColors = LocalJoshColors.current

    var isSeeking by remember { mutableStateOf(false) }
    var seekFraction by remember { mutableFloatStateOf(0f) }
    val duration = playerState.durationMs.coerceAtLeast(1L)
    val currentFraction = if (isSeeking) {
        seekFraction
    } else {
        (playerState.positionMs.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        DynamicBackground(
            themePrefs = themePrefs,
            currentArtworkUri = track.artworkUri,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("now_playing_close"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimizar reproductor",
                        tint = joshColors.textColor,
                        modifier = Modifier.size(30.dp),
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
                ) {
                    Text(
                        text = "REPRODUCIENDO AHORA · ${track.sourceLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = joshColors.primaryAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = track.album,
                        style = MaterialTheme.typography.bodySmall,
                        color = joshColors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenThemes,
                        modifier = Modifier.testTag("now_playing_themes"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Checkroom,
                            contentDescription = "Temas y fondo",
                            tint = joshColors.textColor,
                        )
                    }
                    IconButton(
                        onClick = onOpenSongOptions,
                        modifier = Modifier.testTag("now_playing_more_options"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Opciones de canción",
                            tint = joshColors.textColor,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(joshColors.glassSurface)
                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(50))
                    .clickable(onClick = onCycleDiscStyle)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("now_playing_disc_mode"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Album,
                    contentDescription = "Cambiar vista de disco",
                    tint = joshColors.primaryAccent,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = themePrefs.discStyle.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = joshColors.textColor,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Center Visualization (4 Modes)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                DiscStage(
                    discStyle = themePrefs.discStyle,
                    artworkUri = track.artworkUri,
                    isPlaying = playerState.isPlaying,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Track Info & Download Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = joshColors.textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.titleMedium,
                        color = joshColors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (track.source == TrackSource.ONLINE_STREAM && track.downloadAllowed && onDownloadTrack != null) {
                    IconButton(
                        onClick = onDownloadTrack,
                        modifier = Modifier.testTag("now_playing_download"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Descargar pista sin conexión",
                            tint = joshColors.iconColor,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Seekbar
            Slider(
                value = currentFraction,
                onValueChange = {
                    isSeeking = true
                    seekFraction = it
                },
                onValueChangeFinished = {
                    isSeeking = false
                    onSeek((seekFraction * duration).toLong())
                },
                colors = SliderDefaults.colors(
                    thumbColor = joshColors.progressColor,
                    activeTrackColor = joshColors.progressColor,
                    inactiveTrackColor = TextSecondary.copy(alpha = 0.25f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("now_playing_seekbar"),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = formatDuration(
                        if (isSeeking) (seekFraction * duration).toLong() else playerState.positionMs,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = joshColors.textMuted,
                )
                Text(
                    text = formatDuration(duration),
                    style = MaterialTheme.typography.labelSmall,
                    color = joshColors.textMuted,
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = "Aleatorio",
                        tint = if (playerState.shuffleEnabled) joshColors.iconColor else joshColors.textMuted,
                    )
                }

                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.size(54.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Anterior",
                        tint = joshColors.textColor,
                        modifier = Modifier.size(36.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(joshColors.buttonColor)
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("now_playing_play_pause"),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Pausar" else "Reproducir",
                        tint = ObsidianBg,
                        modifier = Modifier.size(40.dp),
                    )
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.size(54.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Siguiente",
                        tint = joshColors.textColor,
                        modifier = Modifier.size(36.dp),
                    )
                }

                IconButton(
                    onClick = onCycleRepeat,
                    modifier = Modifier.size(48.dp),
                ) {
                    val repeatIcon = if (playerState.repeatMode == Player.REPEAT_MODE_ONE) {
                        Icons.Rounded.RepeatOne
                    } else {
                        Icons.Rounded.Repeat
                    }
                    Icon(
                        imageVector = repeatIcon,
                        contentDescription = "Repetir",
                        tint = if (playerState.repeatMode != Player.REPEAT_MODE_OFF) {
                            joshColors.iconColor
                        } else {
                            joshColors.textMuted
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Audio Tool Actions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(joshColors.glassSurface)
                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(18.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onOpenEqualizer) {
                    Icon(
                        imageVector = Icons.Rounded.Equalizer,
                        contentDescription = "Ecualizador",
                        tint = joshColors.iconColor,
                    )
                }
                IconButton(onClick = onOpenSleepTimer) {
                    Icon(
                        imageVector = Icons.Rounded.Bedtime,
                        contentDescription = "Temporizador de Sueño",
                        tint = if (playerState.sleepTimerRemainingSec != null || playerState.stopAfterCurrentTrack) {
                            joshColors.iconColor
                        } else {
                            joshColors.textMuted
                        },
                    )
                }
                IconButton(onClick = onOpenDrivingMode) {
                    Icon(
                        imageVector = Icons.Rounded.DirectionsCar,
                        contentDescription = "Modo conductor",
                        tint = joshColors.textMuted,
                    )
                }
                IconButton(onClick = onOpenQueue) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                        contentDescription = "Cola",
                        tint = joshColors.textMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscStage(
    discStyle: DiscStyle,
    artworkUri: String?,
    isPlaying: Boolean,
) {
    val joshColors = LocalJoshColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "disc_rotation")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "spin_angle",
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    when (discStyle) {
        DiscStyle.VINYL -> {
            Box(
                modifier = Modifier
                    .size(276.dp)
                    .rotate(if (isPlaying) spinAngle else 0f),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xFF1F2633), Color(0xFF0A0D13), Color(0xFF171E29)),
                        ),
                        radius = radius,
                    )
                    for (step in 1..6) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = radius * (0.45f + step * 0.08f),
                            style = Stroke(width = 1.5f),
                        )
                    }
                    drawCircle(
                        brush = Brush.sweepGradient(MlmPrideAccentColors + MlmPrideAccentColors.first()),
                        radius = radius * 0.99f,
                        style = Stroke(width = 3.dp.toPx()),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(126.dp)
                        .clip(CircleShape)
                        .background(ObsidianSurfaceElevated)
                        .border(2.dp, joshColors.primaryAccent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!artworkUri.isNullOrBlank()) {
                        AsyncImage(
                            model = artworkUri,
                            contentDescription = "Carátula en vinilo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = joshColors.primaryAccent,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg)
                            .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                    )
                }
            }
        }

        DiscStyle.TRANSPARENT_CD -> {
            Box(
                modifier = Modifier
                    .size(272.dp)
                    .rotate(if (isPlaying) spinAngle else 0f)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(
                            listOf(
                                MlmEmerald.copy(alpha = 0.25f),
                                MlmSkyBlue.copy(alpha = 0.30f),
                                MlmIndigo.copy(alpha = 0.28f),
                                Color.White.copy(alpha = 0.20f),
                                MlmEmerald.copy(alpha = 0.25f),
                            ),
                        ),
                    )
                    .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (!artworkUri.isNullOrBlank()) {
                    AsyncImage(
                        model = artworkUri,
                        contentDescription = "CD transparente",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(204.dp)
                            .clip(CircleShape),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .border(2.dp, Color.White.copy(alpha = 0.7f), CircleShape),
                )
            }
        }

        DiscStyle.MODERN_SQUARE -> {
            TrackArtwork(
                artworkUri = artworkUri,
                contentDescription = "Carátula moderna",
                cornerRadius = 28.dp,
                modifier = Modifier
                    .size(276.dp)
                    .border(2.dp, joshColors.primaryAccent.copy(alpha = 0.5f), RoundedCornerShape(28.dp)),
            )
        }

        DiscStyle.WAVEFORM -> {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(joshColors.glassSurface)
                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(28.dp))
                    .padding(20.dp),
            ) {
                TrackArtwork(
                    artworkUri = artworkUri,
                    contentDescription = "Visualizador",
                    cornerRadius = 18.dp,
                    modifier = Modifier.size(92.dp),
                )
                Spacer(modifier = Modifier.height(20.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                ) {
                    val barCount = 28
                    val spacing = size.width / barCount
                    val barWidth = spacing * 0.56f
                    for (i in 0 until barCount) {
                        val factor = if (isPlaying) {
                            (0.28f + 0.68f * ((sin(wavePhase + i * 0.55f) + 1f) / 2f))
                        } else {
                            0.22f
                        }
                        val barH = size.height * factor
                        val color = MlmPrideAccentColors[i % MlmPrideAccentColors.size]
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(
                                x = i * spacing + (spacing - barWidth) / 2f,
                                y = (size.height - barH) / 2f,
                            ),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (isPlaying) "ESPECTRO DE AUDIO EN VIVO" else "EN PAUSA",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
