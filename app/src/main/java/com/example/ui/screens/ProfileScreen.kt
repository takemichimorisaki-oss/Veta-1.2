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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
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
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.LgbtFlag
import com.example.data.model.ListeningStats
import com.example.data.model.UserProfile
import com.example.ui.components.MlmPrideFlagBar
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg

@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    stats: ListeningStats,
    sleepTimerRemainingSec: Int?,
    onOpenDrawer: () -> Unit,
    onEditProfile: () -> Unit,
    onShareApp: () -> Unit,
    onOpenThemes: () -> Unit,
    onOpenWidgetPreview: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenVolumeBooster: () -> Unit,
    onOpenSleepTimer: () -> Unit,
) {
    val joshColors = LocalJoshColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 160.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Menú", tint = joshColors.textColor)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Mío",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = joshColors.textColor,
                )
            }
        }

        // Editable User Profile Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                joshColors.glassSurface,
                                joshColors.secondaryAccent.copy(alpha = 0.20f),
                            ),
                        ),
                    )
                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(22.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .border(2.dp, joshColors.primaryAccent, CircleShape)
                            .clickable(onClick = onEditProfile),
                    ) {
                        if (!userProfile.avatarUri.isNullOrBlank()) {
                            AsyncImage(
                                model = userProfile.avatarUri,
                                contentDescription = "Foto de perfil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.josh_app_icon_fg),
                                contentDescription = "Avatar de Josh",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = joshColors.textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = userProfile.status,
                            style = MaterialTheme.typography.bodyMedium,
                            color = joshColors.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    IconButton(
                        onClick = onEditProfile,
                        modifier = Modifier.testTag("profile_edit_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Editar perfil",
                            tint = joshColors.iconColor,
                        )
                    }
                }
                if (joshColors.lgbtFlag != LgbtFlag.HIDDEN) {
                    Spacer(modifier = Modifier.height(12.dp))
                    MlmPrideFlagBar(height = 4.dp)
                }
            }
        }

        // 2x2 Stats Panel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatGridCard(
                        label = "Música reproducida",
                        value = "${stats.totalPlays} veces",
                        icon = Icons.Rounded.PlayCircle,
                        modifier = Modifier.weight(1f),
                    )
                    StatGridCard(
                        label = "Tiempo de escucha",
                        value = "${stats.listeningMinutes} min",
                        icon = Icons.Rounded.Timer,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatGridCard(
                        label = "Reproducido hoy",
                        value = "${stats.playedToday} pistas",
                        icon = Icons.Rounded.Today,
                        modifier = Modifier.weight(1f),
                    )
                    StatGridCard(
                        label = "Almacenamiento",
                        value = "${stats.localSongsCount} canciones",
                        icon = Icons.Rounded.Folder,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Wide COMPARTIR Button
        item {
            Button(
                onClick = onShareApp,
                colors = ButtonDefaults.buttonColors(containerColor = joshColors.buttonColor),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("profile_share_button"),
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = ObsidianBg)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "COMPARTIR",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianBg,
                )
            }
        }

        // Featured Quick Access Cards: Temas y Widget
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FeaturedCard(
                    title = "Temas",
                    subtitle = "MLM Pride, Dorado y más",
                    icon = Icons.Rounded.Palette,
                    onClick = onOpenThemes,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_themes_card"),
                )
                FeaturedCard(
                    title = "Widget",
                    subtitle = "Vista rápida de inicio",
                    icon = Icons.Rounded.Widgets,
                    onClick = onOpenWidgetPreview,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_widget_card"),
                )
            }
        }

        // Bottom Audio Tools List
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(joshColors.glassSurface)
                    .border(1.dp, joshColors.glassBorder, RoundedCornerShape(20.dp)),
            ) {
                ToolListRow(
                    title = "Ecualizador",
                    subtitle = "5 bandas con presets Bass, Pop, Rock",
                    icon = Icons.Outlined.Equalizer,
                    onClick = onOpenEqualizer,
                )
                HorizontalDivider(color = joshColors.glassBorder)
                ToolListRow(
                    title = "Amplificador de volumen",
                    subtitle = "Booster de ganancia segura",
                    icon = Icons.Outlined.VolumeUp,
                    onClick = onOpenVolumeBooster,
                )
                HorizontalDivider(color = joshColors.glassBorder)
                ToolListRow(
                    title = "Temporizador de Sueño",
                    subtitle = if (sleepTimerRemainingSec != null) {
                        "Activo: ${sleepTimerRemainingSec / 60}m ${sleepTimerRemainingSec % 60}s"
                    } else {
                        "Detener música automáticamente"
                    },
                    icon = Icons.Outlined.Bedtime,
                    onClick = onOpenSleepTimer,
                )
            }
        }
    }
}

@Composable
private fun StatGridCard(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    val joshColors = LocalJoshColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(joshColors.cardColor)
            .border(1.dp, joshColors.glassBorder, RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = joshColors.iconColor,
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = joshColors.textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = joshColors.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun FeaturedCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val joshColors = LocalJoshColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(joshColors.cardColor)
            .border(1.dp, joshColors.glassBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(joshColors.iconColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = title, tint = joshColors.iconColor)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = joshColors.textColor)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = joshColors.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ToolListRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val joshColors = LocalJoshColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = joshColors.iconColor)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = joshColors.textColor)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = joshColors.textMuted)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = joshColors.textMuted,
        )
    }
}
