package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.Feedback
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalJoshColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class DrawerAction {
    THEMES,
    WIDGET,
    EQUALIZER,
    VOLUME_BOOSTER,
    SLEEP_TIMER,
    DRIVING_MODE,
    FAQ,
    FEEDBACK,
    SETTINGS,
}

@Composable
fun JoshDrawerContent(
    onSelectAction: (DrawerAction) -> Unit,
) {
    val joshColors = LocalJoshColors.current
    val items = listOf(
        Triple(DrawerAction.THEMES, "Temas", Icons.Outlined.Palette),
        Triple(DrawerAction.WIDGET, "Widget", Icons.Outlined.Widgets),
        Triple(DrawerAction.EQUALIZER, "Ecualizador", Icons.Outlined.Equalizer),
        Triple(DrawerAction.VOLUME_BOOSTER, "Amplificador de volumen", Icons.Outlined.VolumeUp),
        Triple(DrawerAction.SLEEP_TIMER, "Temporizador de Sueño", Icons.Outlined.Bedtime),
        Triple(DrawerAction.DRIVING_MODE, "Modo conductor", Icons.Outlined.DirectionsCar),
        Triple(DrawerAction.FAQ, "Preguntas y Respuestas", Icons.Outlined.HelpOutline),
        Triple(DrawerAction.FEEDBACK, "Enviar comentarios", Icons.Outlined.Feedback),
        Triple(DrawerAction.SETTINGS, "Ajustes", Icons.Outlined.Settings),
    )

    ModalDrawerSheet(
        drawerContainerColor = ObsidianSurface,
        drawerContentColor = TextPrimary,
        modifier = Modifier.width(305.dp),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                joshColors.secondaryAccent.copy(alpha = 0.28f),
                                ObsidianSurface,
                            ),
                        ),
                    )
                    .padding(horizontal = 20.dp, vertical = 22.dp),
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.josh_app_icon_fg),
                            contentDescription = "Icono Reproductor Josh",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.5.dp, joshColors.primaryAccent, RoundedCornerShape(14.dp)),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Reproductor de Música Josh",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(joshColors.primaryAccent.copy(alpha = 0.16f))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = joshColors.primaryAccent,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Funciones PRO desbloqueadas (Sin anuncios)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = joshColors.primaryAccent,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    MlmPrideFlagBar(height = 5.dp)
                }
            }

            HorizontalDivider(color = joshColors.glassBorder)
            Spacer(modifier = Modifier.height(8.dp))

            items.forEachIndexed { index, (action, title, icon) ->
                if (index == 6) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                        color = joshColors.glassBorder,
                    )
                }
                DrawerOptionItem(
                    title = title,
                    icon = icon,
                    onClick = { onSelectAction(action) },
                    modifier = Modifier.testTag("drawer_item_${action.name.lowercase()}"),
                )
            }
        }
    }
}

@Composable
private fun DrawerOptionItem(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val joshColors = LocalJoshColors.current
    NavigationDrawerItem(
        label = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = joshColors.primaryAccent,
            )
        },
        selected = false,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            unselectedContainerColor = Color.Transparent,
        ),
        modifier = modifier.padding(horizontal = 12.dp, vertical = 2.dp),
    )
}
