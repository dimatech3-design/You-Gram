package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatFolder
import com.example.data.model.MainDestination
import com.example.data.model.VISUAL_GIFTS
import com.example.data.model.YouTgSettings
import com.example.ui.theme.GhostAccent

@Composable
fun YouTgDrawerContent(
    settings: YouTgSettings,
    telegramConnected: Boolean = false,
    onOpenTelegramAuth: () -> Unit = {},
    onNavigate: (MainDestination) -> Unit,
    onOpenSaved: () -> Unit,
    onOpenArchive: () -> Unit,
    onOpenYouGramSettings: () -> Unit = {},
    onToggleGhost: () -> Unit,
    onToggleAmoled: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme

    ModalDrawerSheet(
        drawerContainerColor = cs.surfaceContainerLow,
        modifier = Modifier.width(310.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(218.dp),
            ) {
                val primary = cs.primary
                val primaryContainer = cs.primaryContainer
                val tertiaryContainer = cs.tertiaryContainer
                val tertiary = cs.tertiary
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(primaryContainer, tertiaryContainer, primary.copy(alpha = 0.85f)),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height),
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width * 0.84f, size.height * 0.22f),
                            radius = size.maxDimension * 0.56f,
                        ),
                        radius = size.maxDimension * 0.56f,
                        center = Offset(size.width * 0.84f, size.height * 0.22f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(tertiary.copy(alpha = 0.36f), Color.Transparent),
                            center = Offset(size.width * 0.16f, size.height * 0.85f),
                            radius = size.maxDimension * 0.48f,
                        ),
                        radius = size.maxDimension * 0.48f,
                        center = Offset(size.width * 0.16f, size.height * 0.85f),
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, cs.onPrimaryContainer.copy(alpha = 0.22f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp),
                ) {
                    YouGramLogoBadge(
                        size = 54.dp,
                        animated = true,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = settings.profileName,
                            color = cs.onPrimaryContainer,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (settings.visualPremiumEnabled) {
                            Spacer(Modifier.width(6.dp))
                            AnimatedPremiumBadge(
                                iconKey = settings.visualPremiumEmoji,
                                size = 21.dp,
                                showHalo = true,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = cs.surfaceContainerLowest.copy(alpha = 0.62f),
                        ) {
                            Text(
                                text = "Ваниль M3",
                                color = cs.onPrimaryContainer,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = if (settings.hidePhoneNumber) "${settings.profileUsername} · номер скрыт" else "+7 (999) 248-03-17",
                        color = cs.onPrimaryContainer.copy(alpha = 0.82f),
                        fontSize = 12.sp,
                    )
                    val drawerGifts = VISUAL_GIFTS.filter { it.id in settings.visualGiftsSet() }.take(5)
                    if (drawerGifts.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            drawerGifts.forEach { gift ->
                                AnimatedGiftIcon(
                                    giftId = gift.id,
                                    emoji = gift.emoji,
                                    size = 26.dp,
                                    selected = true,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Quick switches inside drawer
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cs.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = if (settings.ghostModeEnabled) GhostAccent else cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text("Режим призрака", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Switch(checked = settings.ghostModeEnabled, onCheckedChange = { onToggleGhost() })
                    }
                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Rounded.Contrast,
                                contentDescription = null,
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text("AMOLED чёрный", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                        Switch(checked = settings.amoledBlack, onCheckedChange = { onToggleAmoled() })
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            NavigationDrawerItem(
                label = { Text(if (telegramConnected) "Telegram подключён ✓" else "Подключить Telegram") },
                selected = false,
                onClick = onOpenTelegramAuth,
                icon = { Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )
            NavigationDrawerItem(
                label = { Text("Избранное") },
                selected = false,
                onClick = onOpenSaved,
                icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )
            NavigationDrawerItem(
                label = { Text("Архив чатов") },
                selected = false,
                onClick = onOpenArchive,
                icon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )
            NavigationDrawerItem(
                label = { Text("Звонки") },
                selected = false,
                onClick = { onNavigate(MainDestination.CALLS) },
                icon = { Icon(Icons.Rounded.Call, contentDescription = null) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                color = cs.outlineVariant.copy(alpha = 0.6f),
            )

            Text(
                text = "НАСТРОЙКИ YOU GRAM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = cs.primary,
                modifier = Modifier.padding(horizontal = 26.dp, vertical = 4.dp),
            )
            NavigationDrawerItem(
                label = { Text("Настройки You Gram") },
                selected = false,
                onClick = onOpenYouGramSettings,
                icon = { Icon(Icons.Rounded.Tune, contentDescription = null) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )
            NavigationDrawerItem(
                label = { Text("Настройки") },
                selected = false,
                onClick = { onNavigate(MainDestination.SETTINGS) },
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
            )

            Spacer(Modifier.height(16.dp))
            Text(
                text = "You Gram · Material Design 3\nСобрано для быстрой и красивой переписки",
                fontSize = 11.sp,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
        }
    }
}
