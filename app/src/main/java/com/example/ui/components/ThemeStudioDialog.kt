package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.ColorUtils
import com.example.data.model.BackgroundStyle
import com.example.data.model.CustomThemeSpec
import com.example.data.model.DiscStyle
import com.example.data.model.LgbtFlag
import com.example.data.model.SavedTheme
import com.example.data.model.ThemeAccent
import com.example.data.model.ThemePreferences
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

private enum class ThemeColorSlot(val label: String) {
    BACKGROUND("Fondo"),
    TEXT("Texto"),
    BUTTONS("Botones"),
    ICONS("Iconos"),
    BARS("Barras"),
    CARDS("Tarjetas"),
    PROGRESS("Progreso"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ThemeStudioSheet(
    themePrefs: ThemePreferences,
    savedThemes: List<SavedTheme>,
    onSelectAccent: (ThemeAccent) -> Unit,
    onApplyCustomTheme: (CustomThemeSpec) -> Unit,
    onSaveNamedTheme: (String, CustomThemeSpec) -> Unit,
    onDeleteSavedTheme: (Long) -> Unit,
    onRestoreDefault: () -> Unit,
    onSelectBackground: (BackgroundStyle) -> Unit,
    onPickCustomBackground: (Uri?) -> Unit,
    onChangeBackgroundBlur: (Float) -> Unit,
    onChangeBackgroundDim: (Float) -> Unit,
    onSelectDiscStyle: (DiscStyle) -> Unit,
    onSelectLgbtFlag: (LgbtFlag) -> Unit,
    onDismiss: () -> Unit,
) {
    val joshColors = LocalJoshColors.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) onPickCustomBackground(uri) },
    )

    var draftSpec by remember(themePrefs.customTheme, themePrefs.accent) {
        mutableStateOf(
            themePrefs.customTheme ?: CustomThemeSpec(
                backgroundHex = joshColors.backgroundColor.toArgb().toLong() and 0xFFFFFFFFL,
                textHex = joshColors.textColor.toArgb().toLong() and 0xFFFFFFFFL,
                buttonHex = joshColors.buttonColor.toArgb().toLong() and 0xFFFFFFFFL,
                iconHex = joshColors.iconColor.toArgb().toLong() and 0xFFFFFFFFL,
                barHex = joshColors.barColor.toArgb().toLong() and 0xFFFFFFFFL,
                cardHex = joshColors.cardColor.toArgb().toLong() and 0xFFFFFFFFL,
                progressHex = joshColors.progressColor.toArgb().toLong() and 0xFFFFFFFFL,
            ),
        )
    }

    var selectedSlot by remember { mutableStateOf(ThemeColorSlot.BUTTONS) }
    var themeNameInput by remember { mutableStateOf("") }

    val activeSlotColor = when (selectedSlot) {
        ThemeColorSlot.BACKGROUND -> draftSpec.backgroundHex
        ThemeColorSlot.TEXT -> draftSpec.textHex
        ThemeColorSlot.BUTTONS -> draftSpec.buttonHex
        ThemeColorSlot.ICONS -> draftSpec.iconHex
        ThemeColorSlot.BARS -> draftSpec.barHex
        ThemeColorSlot.CARDS -> draftSpec.cardHex
        ThemeColorSlot.PROGRESS -> draftSpec.progressHex
    }

    var hexText by remember(selectedSlot, activeSlotColor) {
        mutableStateOf(String.format("#%06X", (activeSlotColor and 0xFFFFFFL).toInt()))
    }

    val updateSlotColor: (Long) -> Unit = { newHex ->
        val fullArgb = 0xFF000000L or (newHex and 0xFFFFFFL)
        draftSpec = when (selectedSlot) {
            ThemeColorSlot.BACKGROUND -> draftSpec.copy(backgroundHex = fullArgb)
            ThemeColorSlot.TEXT -> draftSpec.copy(textHex = fullArgb)
            ThemeColorSlot.BUTTONS -> draftSpec.copy(buttonHex = fullArgb)
            ThemeColorSlot.ICONS -> draftSpec.copy(iconHex = fullArgb)
            ThemeColorSlot.BARS -> draftSpec.copy(barHex = fullArgb)
            ThemeColorSlot.CARDS -> draftSpec.copy(cardHex = fullArgb)
            ThemeColorSlot.PROGRESS -> draftSpec.copy(progressHex = fullArgb)
        }
    }

    val bgContrast = ColorUtils.calculateContrast(
        (0xFF000000L or draftSpec.textHex).toInt(),
        (0xFF000000L or draftSpec.backgroundHex).toInt(),
    )
    val cardContrast = ColorUtils.calculateContrast(
        (0xFF000000L or draftSpec.textHex).toInt(),
        (0xFF000000L or draftSpec.cardHex).toInt(),
    )
    val minContrast = min(bgContrast, cardContrast)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface,
        contentColor = joshColors.textColor,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Temas & Banderas LGBT",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = joshColors.textColor,
                )
                OutlinedButton(
                    onClick = onRestoreDefault,
                    modifier = Modifier.testTag("restore_default_theme_btn"),
                ) {
                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Original")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            MlmPrideFlagBar(height = 5.dp)

            // 1. LGBT FLAGS SECTION
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Bandera LGBT",
                style = MaterialTheme.typography.titleMedium,
                color = joshColors.primaryAccent,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LgbtFlag.entries.forEach { flag ->
                    val selected = themePrefs.lgbtFlag == flag
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectLgbtFlag(flag) },
                        label = { Text(flag.label) },
                        leadingIcon = {
                            if (flag == LgbtFlag.HIDDEN) {
                                Icon(Icons.Rounded.VisibilityOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            } else {
                                Row(
                                    modifier = Modifier
                                        .size(width = 20.dp, height = 12.dp)
                                        .clip(RoundedCornerShape(3.dp)),
                                ) {
                                    flag.stripeHexes.take(6).forEach { hex ->
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(12.dp)
                                                .background(Color(hex)),
                                        )
                                    }
                                }
                            }
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = joshColors.primaryAccent.copy(alpha = 0.22f),
                            selectedLabelColor = joshColors.primaryAccent,
                        ),
                        modifier = Modifier.testTag("lgbt_flag_${flag.name.lowercase()}"),
                    )
                }
            }

            // 2. PRESET ACCENTS
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Estilos Rápidos",
                style = MaterialTheme.typography.titleMedium,
                color = joshColors.primaryAccent,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeAccent.entries.forEach { accent ->
                    val selected = themePrefs.customTheme == null && accent == themePrefs.accent
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) Color(accent.primaryHex).copy(alpha = 0.22f) else ObsidianSurfaceElevated)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Color(accent.primaryHex) else joshColors.glassBorder,
                                shape = RoundedCornerShape(50),
                            )
                            .clickable { onSelectAccent(accent) }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(Color(accent.primaryHex)),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(accent.label, style = MaterialTheme.typography.labelMedium, color = joshColors.textColor)
                    }
                }
            }

            // 3. FREE COLOR PICKER (WHEEL + HEX + 7 ELEMENTS + CONTRAST WARNING + PREVIEW)
            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = joshColors.glassBorder)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Selector de Color Libre (Rueda + HEX)",
                style = MaterialTheme.typography.titleMedium,
                color = joshColors.primaryAccent,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 7 Element Slots
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeColorSlot.entries.forEach { slot ->
                    val slotColor = when (slot) {
                        ThemeColorSlot.BACKGROUND -> draftSpec.backgroundHex
                        ThemeColorSlot.TEXT -> draftSpec.textHex
                        ThemeColorSlot.BUTTONS -> draftSpec.buttonHex
                        ThemeColorSlot.ICONS -> draftSpec.iconHex
                        ThemeColorSlot.BARS -> draftSpec.barHex
                        ThemeColorSlot.CARDS -> draftSpec.cardHex
                        ThemeColorSlot.PROGRESS -> draftSpec.progressHex
                    }
                    FilterChip(
                        selected = selectedSlot == slot,
                        onClick = { selectedSlot = slot },
                        label = { Text(slot.label) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Color(slotColor))
                                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                            )
                        },
                        modifier = Modifier.testTag("theme_slot_${slot.name.lowercase()}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Color Wheel + HEX input
            HsvColorWheelPicker(
                currentColor = Color(activeSlotColor),
                hexText = hexText,
                onHexChange = { raw ->
                    hexText = raw
                    val clean = raw.removePrefix("#").trim()
                    if (clean.length == 6) {
                        clean.toLongOrNull(16)?.let { updateSlotColor(it) }
                    }
                },
                onColorPicked = { picked ->
                    val rgb = picked.toArgb().toLong() and 0xFFFFFFL
                    hexText = String.format("#%06X", rgb.toInt())
                    updateSlotColor(rgb)
                },
            )

            // Contrast Warning
            if (minContrast < 4.5) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x33FF5252))
                        .border(1.dp, Color(0xFFFF5252), RoundedCornerShape(12.dp))
                        .padding(10.dp)
                        .testTag("contrast_warning_banner"),
                ) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = Color(0xFFFF8A80))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = String.format(
                            "Advertencia: El texto puede no leerse bien sobre el fondo o tarjetas (contraste %.1f:1, recomendado >= 4.5:1).",
                            minContrast,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFCDD2),
                    )
                }
            }

            // Live Theme Preview
            Spacer(modifier = Modifier.height(12.dp))
            ThemeLivePreviewCard(spec = draftSpec)

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { onApplyCustomTheme(draftSpec) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(draftSpec.buttonHex)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_custom_theme_btn"),
            ) {
                Text("Aplicar Vista Previa", color = ObsidianBg, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = themeNameInput,
                    onValueChange = { themeNameInput = it },
                    placeholder = { Text("Nombre para guardar tema") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSaveNamedTheme(themeNameInput.ifBlank { "Mi Tema ${savedThemes.size + 1}" }, draftSpec)
                        themeNameInput = ""
                    },
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Guardar tema")
                }
            }

            // Saved Themes List
            if (savedThemes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Temas Guardados",
                    style = MaterialTheme.typography.titleSmall,
                    color = joshColors.primaryAccent,
                )
                Spacer(modifier = Modifier.height(6.dp))
                savedThemes.forEach { saved ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianSurfaceElevated)
                            .clickable {
                                draftSpec = saved.spec
                                onApplyCustomTheme(saved.spec)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(Color(saved.spec.backgroundHex))
                                .border(2.dp, Color(saved.spec.buttonHex), CircleShape),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = saved.name,
                            color = joshColors.textColor,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(onClick = { onDeleteSavedTheme(saved.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Eliminar tema", tint = joshColors.textMuted)
                        }
                    }
                }
            }

            // 4. BACKGROUND & DISC STYLE
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "Personalización de Fondo",
                style = MaterialTheme.typography.titleMedium,
                color = joshColors.primaryAccent,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_gallery_background_btn"),
            ) {
                Icon(Icons.Rounded.Image, contentDescription = null, tint = ObsidianBg)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Elegir Foto de la Galería como Fondo", color = ObsidianBg, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BackgroundStyle.entries.forEach { bg ->
                    FilterChip(
                        selected = themePrefs.backgroundStyle == bg,
                        onClick = {
                            if (bg == BackgroundStyle.CUSTOM_IMAGE) {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                )
                            } else {
                                onSelectBackground(bg)
                            }
                        },
                        label = { Text(bg.label) },
                        leadingIcon = if (bg == BackgroundStyle.CUSTOM_IMAGE) {
                            { Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp)) }
                        } else null,
                    )
                }
            }

            if (themePrefs.backgroundStyle == BackgroundStyle.CUSTOM_IMAGE ||
                themePrefs.backgroundStyle == BackgroundStyle.DYNAMIC_ART_BLUR
            ) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianSurfaceElevated)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Desenfoque (Blur)",
                            style = MaterialTheme.typography.labelMedium,
                            color = joshColors.textColor,
                        )
                        Text(
                            text = "${themePrefs.backgroundBlurDp.toInt()} dp",
                            style = MaterialTheme.typography.labelMedium,
                            color = joshColors.primaryAccent,
                        )
                    }
                    Slider(
                        value = themePrefs.backgroundBlurDp,
                        onValueChange = onChangeBackgroundBlur,
                        valueRange = 0f..48f,
                        colors = SliderDefaults.colors(
                            thumbColor = joshColors.progressColor,
                            activeTrackColor = joshColors.progressColor,
                        ),
                        modifier = Modifier.testTag("bg_blur_slider"),
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Oscuridad / Opacidad (Dimmer)",
                            style = MaterialTheme.typography.labelMedium,
                            color = joshColors.textColor,
                        )
                        Text(
                            text = "${(themePrefs.backgroundDimAlpha * 100).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = joshColors.primaryAccent,
                        )
                    }
                    Slider(
                        value = themePrefs.backgroundDimAlpha,
                        onValueChange = onChangeBackgroundDim,
                        valueRange = 0.15f..0.92f,
                        colors = SliderDefaults.colors(
                            thumbColor = joshColors.progressColor,
                            activeTrackColor = joshColors.progressColor,
                        ),
                        modifier = Modifier.testTag("bg_dimmer_slider"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Diseño del Disco en Pantalla Completa",
                style = MaterialTheme.typography.titleMedium,
                color = joshColors.primaryAccent,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DiscStyle.entries.forEach { style ->
                    FilterChip(
                        selected = themePrefs.discStyle == style,
                        onClick = { onSelectDiscStyle(style) },
                        label = { Text(style.label) },
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HsvColorWheelPicker(
    currentColor: Color,
    hexText: String,
    onHexChange: (String) -> Unit,
    onColorPicked: (Color) -> Unit,
) {
    val hsv = remember(currentColor) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(currentColor.toArgb(), it) }
    }
    var hue by remember(currentColor) { mutableFloatStateOf(hsv[0]) }
    var sat by remember(currentColor) { mutableFloatStateOf(hsv[1]) }
    var value by remember(currentColor) { mutableFloatStateOf(hsv[2]) }

    val emit: (Float, Float, Float) -> Unit = { h, s, v ->
        hue = h
        sat = s
        value = v
        val argb = android.graphics.Color.HSVToColor(floatArrayOf(h, s, v))
        onColorPicked(Color(argb))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier.size(136.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(
                modifier = Modifier
                    .size(136.dp)
                    .pointerInput(value) {
                        detectTapGestures { pos ->
                            val r = size.width / 2f
                            val dx = pos.x - r
                            val dy = pos.y - r
                            val dist = hypot(dx, dy).coerceAtMost(r)
                            val angle = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                            emit(angle, (dist / r).coerceIn(0f, 1f), value)
                        }
                    }
                    .pointerInput(value) {
                        detectDragGestures { change, _ ->
                            val r = size.width / 2f
                            val dx = change.position.x - r
                            val dy = change.position.y - r
                            val dist = hypot(dx, dy).coerceAtMost(r)
                            val angle = ((Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())) + 360.0) % 360.0).toFloat()
                            emit(angle, (dist / r).coerceIn(0f, 1f), value)
                        }
                    },
            ) {
                val radius = size.minDimension / 2f
                val center = Offset(radius, radius)
                val sweepColors = (0..360 step 30).map { deg ->
                    Color(android.graphics.Color.HSVToColor(floatArrayOf(deg.toFloat(), 1f, value)))
                }
                drawCircle(brush = Brush.sweepGradient(sweepColors, center = center), radius = radius)
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(android.graphics.Color.HSVToColor(floatArrayOf(0f, 0f, value))), Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                )
                val rad = Math.toRadians(hue.toDouble())
                val selectorOffset = Offset(
                    x = center.x + (sat * radius * cos(rad)).toFloat(),
                    y = center.y + (sat * radius * sin(rad)).toFloat(),
                )
                drawCircle(color = Color.White, radius = 8.dp.toPx(), center = selectorOffset)
                drawCircle(color = currentColor, radius = 5.dp.toPx(), center = selectorOffset)
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            OutlinedTextField(
                value = hexText,
                onValueChange = onHexChange,
                label = { Text("Código HEX") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_hex_input"),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text("Brillo", style = MaterialTheme.typography.labelSmall)
            Slider(
                value = value,
                onValueChange = { emit(hue, sat, it) },
                valueRange = 0.05f..1f,
                colors = SliderDefaults.colors(thumbColor = currentColor, activeTrackColor = currentColor),
            )
        }
    }
}

@Composable
private fun ThemeLivePreviewCard(spec: CustomThemeSpec) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(spec.backgroundHex))
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
            .padding(12.dp),
    ) {
        Text(
            text = "Vista Previa del Tema",
            style = MaterialTheme.typography.labelMedium,
            color = Color(spec.textHex),
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color(spec.cardHex))
                .padding(10.dp),
        ) {
            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(spec.iconHex))
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Título de Canción", color = Color(spec.textHex), fontWeight = FontWeight.SemiBold)
                Text("Artista • Álbum", style = MaterialTheme.typography.bodySmall, color = Color(spec.textHex).copy(alpha = 0.7f))
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(spec.buttonHex)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(spec.backgroundHex), modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(spec.barHex))
                .padding(8.dp),
        ) {
            LinearProgressIndicator(
                progress = { 0.65f },
                color = Color(spec.progressHex),
                trackColor = Color.White.copy(alpha = 0.18f),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
