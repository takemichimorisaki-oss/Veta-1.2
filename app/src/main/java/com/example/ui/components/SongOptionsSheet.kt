package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.data.model.Track
import com.example.data.model.TrackSource
import com.example.data.model.TrackTechnicalInfo
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SongOptionsSheet(
    track: Track,
    isFavorite: Boolean,
    keepScreenOn: Boolean,
    techInfo: TrackTechnicalInfo,
    onDismiss: () -> Unit,
    onToggleFavorite: () -> Unit,
    onChangeCoverSaved: (String) -> Unit,
    onRenameTrack: (String) -> Unit,
    onEditTags: (title: String, artist: String, album: String, genre: String) -> Unit,
    onPlayNext: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onSetAsRingtone: () -> Unit,
    onShareTrack: () -> Unit,
    onSearchOnYouTube: () -> Unit,
    onHideTrack: () -> Unit,
    onDeleteFromDevice: () -> Unit,
) {
    val context = LocalContext.current
    val joshColors = LocalJoshColors.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showDetailedInfo by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showEditTagsDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }

    val coverPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }

    val effectiveDuration = techInfo.durationMs.takeIf { it > 0L } ?: track.durationMs
    val metaLine = "${formatDuration(effectiveDuration)} | ${techInfo.formattedSizeMb} | ${techInfo.formattedBitrate}"

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        containerColor = ObsidianSurface,
        contentColor = joshColors.textColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
        ) {
            // Cabecera del panel
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TrackArtwork(
                    artworkUri = track.artworkUri,
                    contentDescription = track.title,
                    cornerRadius = 14.dp,
                    modifier = Modifier.size(58.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = joshColors.textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = metaLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = joshColors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = { showDetailedInfo = true },
                    modifier = Modifier.testTag("song_sheet_info_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Información técnica de la canción",
                        tint = joshColors.textMuted,
                    )
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("song_sheet_fav_btn"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Añadir a favoritos",
                        tint = if (isFavorite) joshColors.primaryAccent else joshColors.textMuted,
                    )
                }
            }

            // Opciones de edición (Parte superior)
            Text(
                text = "Edición de pista",
                style = MaterialTheme.typography.labelMedium,
                color = joshColors.primaryAccent,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EditActionTile(
                    icon = Icons.Rounded.Image,
                    label = "Cambiar portada",
                    onClick = {
                        coverPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("song_opt_change_cover"),
                )
                EditActionTile(
                    icon = Icons.Rounded.DriveFileRenameOutline,
                    label = "Cambiar nombre",
                    onClick = { showRenameDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("song_opt_rename"),
                )
                EditActionTile(
                    icon = Icons.Rounded.EditNote,
                    label = "Editar etiqueta",
                    onClick = { showEditTagsDialog = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("song_opt_edit_tags"),
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = joshColors.glassBorder)
            Spacer(modifier = Modifier.height(8.dp))

            // Opciones de reproducción y archivo
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ObsidianSurfaceElevated.copy(alpha = 0.72f))
                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(18.dp)),
            ) {
                SheetActionRow(
                    icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    label = "Reproducir después",
                    onClick = {
                        onPlayNext()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("song_opt_play_next"),
                )
                HorizontalDivider(color = joshColors.glassBorder.copy(alpha = 0.45f))

                SheetActionRow(
                    icon = Icons.AutoMirrored.Rounded.PlaylistAdd,
                    label = "Agregar a playlist",
                    onClick = {
                        onAddToPlaylist()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("song_opt_add_playlist"),
                )
                HorizontalDivider(color = joshColors.glassBorder.copy(alpha = 0.45f))

                // Mantener pantalla encendida con Switch
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleKeepScreenOn(!keepScreenOn) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("song_opt_keep_screen_on"),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        tint = if (keepScreenOn) joshColors.iconColor else joshColors.textMuted,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = "Mantener pantalla encendida",
                        style = MaterialTheme.typography.bodyMedium,
                        color = joshColors.textColor,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(
                        checked = keepScreenOn,
                        onCheckedChange = onToggleKeepScreenOn,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianBg,
                            checkedTrackColor = joshColors.primaryAccent,
                        ),
                    )
                }
                HorizontalDivider(color = joshColors.glassBorder.copy(alpha = 0.45f))

                SheetActionRow(
                    icon = Icons.Rounded.NotificationsActive,
                    label = "Establecer como tono de llamada",
                    onClick = {
                        onSetAsRingtone()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("song_opt_ringtone"),
                )
                HorizontalDivider(color = joshColors.glassBorder.copy(alpha = 0.45f))

                SheetActionRow(
                    icon = Icons.Rounded.Share,
                    label = "Compartir",
                    onClick = {
                        onShareTrack()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("song_opt_share"),
                )
                HorizontalDivider(color = joshColors.glassBorder.copy(alpha = 0.45f))

                SheetActionRow(
                    icon = Icons.Rounded.Search,
                    label = "Buscar en YouTube",
                    onClick = {
                        onSearchOnYouTube()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("song_opt_youtube"),
                )
                HorizontalDivider(color = joshColors.glassBorder.copy(alpha = 0.45f))

                SheetActionRow(
                    icon = Icons.Rounded.VisibilityOff,
                    label = "Ocultar canciones",
                    onClick = {
                        onHideTrack()
                        onDismiss()
                    },
                    modifier = Modifier.testTag("song_opt_hide"),
                )
                HorizontalDivider(color = joshColors.glassBorder.copy(alpha = 0.45f))

                val deleteLabel = if (track.source == TrackSource.ONLINE_STREAM) {
                    "Quitar de la cola actual"
                } else {
                    "Eliminar del dispositivo"
                }
                SheetActionRow(
                    icon = Icons.Rounded.DeleteForever,
                    label = deleteLabel,
                    tint = Color(0xFFFF6B6B),
                    onClick = { showDeleteConfirmDialog = true },
                    modifier = Modifier.testTag("song_opt_delete"),
                )
            }
        }
    }

    if (showDetailedInfo) {
        InfoDialog(
            title = "Información de la canción",
            body = "Título: ${track.title}\n" +
                "Artista: ${track.artist}\n" +
                "Álbum: ${track.album}\n" +
                "Género: ${techInfo.genre.ifBlank { track.genre.ifBlank { "Sin género" } }}\n" +
                "Duración: ${formatDuration(effectiveDuration)}\n" +
                "Tamaño: ${techInfo.formattedSizeMb}\n" +
                "Bitrate: ${techInfo.formattedBitrate}\n" +
                "Formato / Origen: ${techInfo.mimeType.ifBlank { track.sourceLabel }}\n" +
                "Ubicación: ${techInfo.locationLabel}",
            onDismiss = { showDetailedInfo = false },
        )
    }

    if (showRenameDialog) {
        var titleText by remember { mutableStateOf(track.title) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Cambiar nombre", color = joshColors.textColor) },
            text = {
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text("Nombre de la canción") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("rename_track_input"),
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (titleText.isNotBlank()) {
                            onRenameTrack(titleText)
                            showRenameDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                ) {
                    Text("Guardar", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancelar") }
            },
        )
    }

    if (showEditTagsDialog) {
        var titleInput by remember { mutableStateOf(track.title) }
        var artistInput by remember { mutableStateOf(track.artist) }
        var albumInput by remember { mutableStateOf(track.album) }
        var genreInput by remember { mutableStateOf(techInfo.genre.ifBlank { track.genre }) }
        AlertDialog(
            onDismissRequest = { showEditTagsDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Editar etiqueta", color = joshColors.textColor) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text("Título") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = artistInput,
                        onValueChange = { artistInput = it },
                        label = { Text("Artista") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = albumInput,
                        onValueChange = { albumInput = it },
                        label = { Text("Álbum") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = genreInput,
                        onValueChange = { genreInput = it },
                        label = { Text("Género") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditTags(titleInput, artistInput, albumInput, genreInput)
                        showEditTagsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                ) {
                    Text("Guardar", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditTagsDialog = false }) { Text("Cancelar") }
            },
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Eliminar del dispositivo", color = Color(0xFFFF8A80)) },
            text = {
                Text(
                    text = if (track.source == TrackSource.ONLINE_STREAM) {
                        "¿Deseas quitar \"${track.title}\" de la cola de reproducción?"
                    } else {
                        "¿Estás seguro de eliminar permanentemente \"${track.title}\" de tu dispositivo? Esta acción no se puede deshacer."
                    },
                    color = joshColors.textMuted,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteFromDevice()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                ) {
                    Text("Eliminar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) { Text("Cancelar") }
            },
        )
    }

    pendingCropUri?.let { pickedUri ->
        SquareCoverCropDialog(
            sourceUri = pickedUri,
            onDismiss = { pendingCropUri = null },
            onConfirmCrop = { scale, offset, boxSize ->
                scope.launch {
                    val savedPath = cropAndSaveSquareCover(
                        context = context,
                        sourceUri = pickedUri,
                        trackId = track.id,
                        userScale = scale,
                        userOffset = offset,
                        viewportSize = boxSize,
                    )
                    if (savedPath != null) {
                        onChangeCoverSaved(savedPath)
                    }
                    pendingCropUri = null
                }
            },
        )
    }
}

@Composable
private fun EditActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val joshColors = LocalJoshColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ObsidianSurfaceElevated)
            .border(1.dp, joshColors.glassBorder, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(joshColors.primaryAccent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = joshColors.primaryAccent,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = joshColors.textColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
) {
    val joshColors = LocalJoshColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint ?: joshColors.iconColor,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = tint ?: joshColors.textColor,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SquareCoverCropDialog(
    sourceUri: Uri,
    onDismiss: () -> Unit,
    onConfirmCrop: (scale: Float, offset: Offset, viewportSize: IntSize) -> Unit,
) {
    val context = LocalContext.current
    val joshColors = LocalJoshColors.current
    var bitmap by remember(sourceUri) { mutableStateOf<Bitmap?>(null) }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var viewportSize by remember { mutableStateOf(IntSize(512, 512)) }

    LaunchedEffect(sourceUri) {
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input)
                }
            }.getOrNull()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        title = { Text("Recortar portada (1:1)", color = joshColors.textColor) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Arrastra o haz zoom para encuadrar la portada cuadrada",
                    style = MaterialTheme.typography.bodySmall,
                    color = joshColors.textMuted,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ObsidianBg)
                        .border(2.dp, joshColors.primaryAccent, RoundedCornerShape(16.dp))
                        .onSizeChanged { viewportSize = it }
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 4f)
                                val maxPan = (viewportSize.width * (scale - 1f) / 2f).coerceAtLeast(120f)
                                offset = Offset(
                                    x = (offset.x + pan.x).coerceIn(-maxPan, maxPan),
                                    y = (offset.y + pan.y).coerceIn(-maxPan, maxPan),
                                )
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = bitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Vista previa de recorte",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = scale,
                                    scaleY = scale,
                                    translationX = offset.x,
                                    translationY = offset.y,
                                ),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Slider(
                    value = scale,
                    onValueChange = { scale = it },
                    valueRange = 1f..4f,
                    colors = SliderDefaults.colors(
                        thumbColor = joshColors.primaryAccent,
                        activeTrackColor = joshColors.primaryAccent,
                    ),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmCrop(scale, offset, viewportSize) },
                colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
            ) {
                Text("Guardar portada", color = ObsidianBg, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
    )
}

private suspend fun cropAndSaveSquareCover(
    context: android.content.Context,
    sourceUri: Uri,
    trackId: String,
    userScale: Float,
    userOffset: Offset,
    viewportSize: IntSize,
): String? = withContext(Dispatchers.IO) {
    runCatching {
        val original = context.contentResolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input)
        } ?: return@runCatching null

        val outSize = 512
        val output = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val vw = viewportSize.width.coerceAtLeast(1).toFloat()
        val vh = viewportSize.height.coerceAtLeast(1).toFloat()

        // Match ContentScale.Crop base scale + userScale + pan offset
        val baseScale = maxOf(outSize.toFloat() / original.width, outSize.toFloat() / original.height)
        val totalScale = baseScale * userScale
        val dx = (outSize - original.width * totalScale) / 2f + (userOffset.x * outSize / vw)
        val dy = (outSize - original.height * totalScale) / 2f + (userOffset.y * outSize / vh)

        val matrix = Matrix().apply {
            postScale(totalScale, totalScale)
            postTranslate(dx, dy)
        }
        canvas.drawBitmap(original, matrix, null)
        original.recycle()

        val coversDir = File(context.filesDir, "covers").apply { mkdirs() }
        val safeId = trackId.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val file = File(coversDir, "cover_${safeId}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { out ->
            output.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        output.recycle()
        Uri.fromFile(file).toString()
    }.getOrNull()
}
