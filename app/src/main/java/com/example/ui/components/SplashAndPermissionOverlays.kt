package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg

@Composable
fun JoshSplashOverlay(visible: Boolean) {
    val joshColors = LocalJoshColors.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(420)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF191A1E), ObsidianBg, Color(0xFF0E131D)),
                    ),
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
                .testTag("josh_splash_screen"),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 230.dp, height = 340.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xFF191A1E))
                        .border(2.dp, joshColors.primaryAccent.copy(alpha = 0.65f), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.josh_splash_image),
                        contentDescription = "Splash Reproductor de Música Josh",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Reproductor de Música Josh",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = joshColors.textColor,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Música local • Widgets en tiempo real • Sin anuncios",
                    style = MaterialTheme.typography.bodySmall,
                    color = joshColors.textMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(20.dp))
                LinearProgressIndicator(
                    color = joshColors.primaryAccent,
                    trackColor = joshColors.glassSurface,
                    modifier = Modifier
                        .widthIn(max = 180.dp)
                        .clip(RoundedCornerShape(50)),
                )
            }
        }
    }
}

@Composable
fun AudioPermissionExplanationScreen(
    permanentlyDenied: Boolean,
    onGrantPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onContinueWithoutPermission: () -> Unit,
    onImportManual: () -> Unit,
) {
    val joshColors = LocalJoshColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.94f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .testTag("audio_permission_rationale"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(joshColors.cardColor)
                .border(1.dp, joshColors.glassBorder, RoundedCornerShape(26.dp))
                .padding(24.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(joshColors.primaryAccent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.LibraryMusic,
                    contentDescription = "Permiso de música",
                    tint = joshColors.primaryAccent,
                    modifier = Modifier.size(34.dp),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Acceso necesario a tu música",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = joshColors.textColor,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Para detectar automáticamente tus archivos locales (MP3, FLAC, WAV, AAC, OGG, M4A) junto con su título, artista, álbum, duración y carátula incrustada mediante MediaStore, necesitamos permiso de lectura de audio.",
                style = MaterialTheme.typography.bodyMedium,
                color = joshColors.textMuted,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(joshColors.backgroundColor.copy(alpha = 0.55f))
                    .padding(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "• Tu música nunca sale del dispositivo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = joshColors.textColor,
                    )
                    Text(
                        text = "• Se actualiza al instante al abrir o escanear.",
                        style = MaterialTheme.typography.bodySmall,
                        color = joshColors.textColor,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (permanentlyDenied) {
                Button(
                    onClick = onOpenSettings,
                    colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("permission_open_settings_button"),
                ) {
                    Icon(Icons.Rounded.Settings, contentDescription = null, tint = ObsidianBg)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Abrir Ajustes de la App", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onGrantPermission,
                    colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("permission_retry_button"),
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = ObsidianBg)
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Conceder Permiso de Audio", color = ObsidianBg, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onImportManual,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = joshColors.iconColor)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Elegir archivos manualmente", color = joshColors.textColor)
            }

            Spacer(modifier = Modifier.height(4.dp))
            TextButton(onClick = onContinueWithoutPermission) {
                Text("Continuar sin acceso local", color = joshColors.textMuted)
            }
        }
    }
}
