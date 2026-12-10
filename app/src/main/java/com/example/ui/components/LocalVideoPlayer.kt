package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.model.LocalVideo
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun LocalVideoPlayerWidget(
    video: LocalVideo,
    onSavePosition: (uriString: String, positionMs: Long, durationMs: Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val joshColors = LocalJoshColors.current

    var isFullscreen by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(true) }
    var currentPosMs by remember(video.uriString) { mutableLongStateOf(video.lastPositionMs) }
    var durationMs by remember(video.uriString) { mutableLongStateOf(video.durationMs) }

    val exoPlayer = remember(video.uriString) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(video.uriString)))
            prepare()
            if (video.lastPositionMs > 1000L) {
                seekTo(video.lastPositionMs)
            }
            playWhenReady = true
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val dur = exoPlayer.duration
                if (dur > 0L) durationMs = dur
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(durationMs)
            onSavePosition(video.uriString, pos, dur)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    LaunchedEffect(exoPlayer) {
        while (isActive) {
            delay(1000L)
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.takeIf { it > 0L } ?: durationMs
            currentPosMs = pos
            durationMs = dur
            if (exoPlayer.isPlaying) {
                onSavePosition(video.uriString, pos, dur)
            }
        }
    }

    val togglePlay: () -> Unit = {
        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
    }
    val rewind10: () -> Unit = {
        val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
        exoPlayer.seekTo(target)
        currentPosMs = target
    }
    val forward10: () -> Unit = {
        val maxDur = exoPlayer.duration.takeIf { it > 0L } ?: durationMs
        val target = (exoPlayer.currentPosition + 10_000L).coerceAtMost(maxDur.coerceAtLeast(0L))
        exoPlayer.seekTo(target)
        currentPosMs = target
    }

    if (isFullscreen) {
        FullscreenVideoDialog(
            exoPlayer = exoPlayer,
            title = video.title,
            isPlaying = isPlaying,
            currentPosMs = currentPosMs,
            durationMs = durationMs,
            onTogglePlay = togglePlay,
            onRewind10 = rewind10,
            onForward10 = forward10,
            onSeek = { target ->
                exoPlayer.seekTo(target)
                currentPosMs = target
            },
            onExitFullscreen = { isFullscreen = false },
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = joshColors.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (video.lastPositionMs > 1000L) {
                    Text(
                        text = "Posición guardada: ${formatDuration(video.lastPositionMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = joshColors.progressColor,
                    )
                }
            }
            Text(
                text = "Volver",
                style = MaterialTheme.typography.labelLarge,
                color = joshColors.buttonColor,
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(8.dp),
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(225.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black)
                .border(1.dp, joshColors.glassBorder, RoundedCornerShape(18.dp)),
        ) {
            if (!isFullscreen) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = exoPlayer
                            useController = false
                        }
                    },
                    update = { it.player = exoPlayer },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            IconButton(
                onClick = { isFullscreen = true },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                    .testTag("video_fullscreen_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Fullscreen,
                    contentDescription = "Pantalla completa",
                    tint = Color.White,
                )
            }
        }

        VideoTransportControls(
            isPlaying = isPlaying,
            currentPosMs = currentPosMs,
            durationMs = durationMs,
            isFullscreen = false,
            onTogglePlay = togglePlay,
            onRewind10 = rewind10,
            onForward10 = forward10,
            onSeek = { target ->
                exoPlayer.seekTo(target)
                currentPosMs = target
            },
            onToggleFullscreen = { isFullscreen = true },
        )
    }
}

@Composable
private fun FullscreenVideoDialog(
    exoPlayer: ExoPlayer,
    title: String,
    isPlaying: Boolean,
    currentPosMs: Long,
    durationMs: Long,
    onTogglePlay: () -> Unit,
    onRewind10: () -> Unit,
    onForward10: () -> Unit,
    onSeek: (Long) -> Unit,
    onExitFullscreen: () -> Unit,
) {
    val context = LocalContext.current
    DisposableEffect(Unit) {
        val activity = context.findActivity()
        val prevOrientation = activity?.requestedOrientation ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())

        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            activity?.requestedOrientation = prevOrientation
        }
    }

    Dialog(
        onDismissRequest = onExitFullscreen,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        BackHandler(onBack = onExitFullscreen)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false
                    }
                },
                update = { it.player = exoPlayer },
                modifier = Modifier.fillMaxSize(),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onExitFullscreen) {
                    Icon(Icons.Rounded.FullscreenExit, contentDescription = "Salir de pantalla completa", tint = Color.White)
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.62f))
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
            ) {
                VideoTransportControls(
                    isPlaying = isPlaying,
                    currentPosMs = currentPosMs,
                    durationMs = durationMs,
                    isFullscreen = true,
                    onTogglePlay = onTogglePlay,
                    onRewind10 = onRewind10,
                    onForward10 = onForward10,
                    onSeek = onSeek,
                    onToggleFullscreen = onExitFullscreen,
                )
            }
        }
    }
}

@Composable
private fun VideoTransportControls(
    isPlaying: Boolean,
    currentPosMs: Long,
    durationMs: Long,
    isFullscreen: Boolean,
    onTogglePlay: () -> Unit,
    onRewind10: () -> Unit,
    onForward10: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleFullscreen: () -> Unit,
) {
    val joshColors = LocalJoshColors.current
    val safeDuration = durationMs.coerceAtLeast(1L)
    val fraction = (currentPosMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)

    Column(modifier = Modifier.fillMaxWidth()) {
        Slider(
            value = fraction,
            onValueChange = { onSeek((it * safeDuration).toLong()) },
            colors = SliderDefaults.colors(
                thumbColor = joshColors.progressColor,
                activeTrackColor = joshColors.progressColor,
                inactiveTrackColor = Color.White.copy(alpha = 0.25f),
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(formatDuration(currentPosMs), style = MaterialTheme.typography.labelSmall, color = joshColors.textMuted)
            Text(formatDuration(durationMs), style = MaterialTheme.typography.labelSmall, color = joshColors.textMuted)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onRewind10,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("video_rewind_10"),
            ) {
                Icon(Icons.Rounded.Replay10, contentDescription = "Retroceder 10s", tint = joshColors.iconColor, modifier = Modifier.size(30.dp))
            }
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(joshColors.buttonColor)
                    .clickable(onClick = onTogglePlay)
                    .testTag("video_play_pause"),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pausar video" else "Reproducir video",
                    tint = ObsidianBg,
                    modifier = Modifier.size(30.dp),
                )
            }
            IconButton(
                onClick = onForward10,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("video_forward_10"),
            ) {
                Icon(Icons.Rounded.Forward10, contentDescription = "Avanzar 10s", tint = joshColors.iconColor, modifier = Modifier.size(30.dp))
            }
            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                    contentDescription = "Pantalla completa",
                    tint = joshColors.textColor,
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
