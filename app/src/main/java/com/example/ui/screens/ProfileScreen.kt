package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VISUAL_GIFTS
import com.example.data.model.YouGramSettingsTab
import com.example.data.model.YouTgSettings
import com.example.ui.components.AnimatedGiftIcon
import com.example.ui.components.AnimatedPremiumBadge
import com.example.ui.components.ChatAvatar
import com.example.ui.components.toComposeShape

@Composable
fun ProfileScreen(
    settings: YouTgSettings,
    telegramConnected: Boolean,
    likedTracksCount: Int,
    onPickAvatar: (Uri) -> Unit,
    onClearAvatar: () -> Unit,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    onOpenMusic: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenYouGramSettings: (YouGramSettingsTab?) -> Unit,
    onOpenTelegramAuth: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    var showEditDialog by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) onPickAvatar(uri)
    }

    val initials = remember(settings.profileName) {
        settings.profileName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.take(1).uppercase() }
            .ifBlank { "YG" }
    }
    val ownedGifts = remember(settings.visualGiftsCsv) {
        val ids = settings.visualGiftsSet()
        VISUAL_GIFTS.filter { it.id in ids }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 124.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Профиль",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onBackground,
                )
                Surface(
                    shape = CircleShape,
                    color = if (telegramConnected) Color(0xFF2EAD66).copy(alpha = 0.16f) else cs.surfaceContainerHigh,
                    modifier = Modifier.clickable(onClick = onOpenTelegramAuth),
                ) {
                    Text(
                        text = if (telegramConnected) "Telegram в сети" else "Офлайн-профиль",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (telegramConnected) Color(0xFF4CD989) else cs.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }

        // Hero Avatar + Nickname + Username card
        item {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = cs.surfaceContainerHigh,
                border = BorderStroke(
                    width = if (settings.visualPremiumEnabled) 1.3.dp else 0.8.dp,
                    brush = if (settings.visualPremiumEnabled) {
                        Brush.linearGradient(
                            listOf(
                                Color(0xFF5BA8FF).copy(alpha = 0.72f),
                                Color(0xFF8D65FF).copy(alpha = 0.72f),
                                Color(0xFFE059D9).copy(alpha = 0.72f),
                            )
                        )
                    } else {
                        Brush.linearGradient(
                            listOf(cs.outlineVariant.copy(alpha = 0.5f), cs.outlineVariant.copy(alpha = 0.35f))
                        )
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    cs.primaryContainer.copy(alpha = 0.34f),
                                    Color.Transparent,
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clickable {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("profile_avatar_picker"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(116.dp)
                                .then(
                                    if (settings.visualPremiumEnabled) {
                                        Modifier.border(
                                            width = 3.dp,
                                            brush = Brush.linearGradient(
                                                listOf(Color(0xFF5BA8FF), Color(0xFF8D65FF), Color(0xFFE059D9))
                                            ),
                                            shape = settings.avatarShape.toComposeShape(),
                                        )
                                    } else {
                                        Modifier.border(
                                            width = 2.dp,
                                            color = cs.primary.copy(alpha = 0.45f),
                                            shape = settings.avatarShape.toComposeShape(),
                                        )
                                    }
                                )
                                .padding(3.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ChatAvatar(
                                initials = initials,
                                hueIndex = 0,
                                avatarShape = settings.avatarShape,
                                size = 108.dp,
                                photoPath = settings.profileAvatarPath.ifBlank { null },
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = cs.primary,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(36.dp)
                                .border(2.dp, cs.surfaceContainerHigh, CircleShape),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.CameraAlt,
                                    contentDescription = "Сменить аватар",
                                    tint = cs.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Ник
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = settings.profileName.ifBlank { "You Gram" },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("profile_nickname_text"),
                        )
                        if (settings.visualPremiumEnabled) {
                            Spacer(Modifier.width(8.dp))
                            AnimatedPremiumBadge(
                                iconKey = settings.visualPremiumEmoji,
                                size = 24.dp,
                            )
                        }
                    }

                    Spacer(Modifier.height(6.dp))

                    // Юзернейм (tap to copy)
                    val formattedUsername = remember(settings.profileUsername) {
                        val raw = settings.profileUsername.trim().ifBlank { "@yougram_user" }
                        if (raw.startsWith("@")) raw else "@$raw"
                    }
                    Surface(
                        onClick = {
                            clipboard.setText(AnnotatedString(formattedUsername))
                            onNotify("Скопировано: $formattedUsername")
                        },
                        shape = CircleShape,
                        color = cs.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.testTag("profile_username_chip"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = formattedUsername,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = cs.onPrimaryContainer,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Скопировать юзернейм",
                                tint = cs.onPrimaryContainer.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }

                    if (settings.profileBio.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = settings.profileBio,
                            fontSize = 13.5.sp,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { showEditDialog = true },
                            shape = CircleShape,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("profile_edit_button"),
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Редактировать", fontWeight = FontWeight.SemiBold)
                        }
                        if (settings.profileAvatarPath.isNotBlank()) {
                            OutlinedButton(
                                onClick = onClearAvatar,
                                shape = CircleShape,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("profile_clear_avatar_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Удалить фото",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Info summary card
        item {
            Spacer(Modifier.height(14.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SettingsCard(title = "Данные аккаунта") {
                    ProfileInfoRow(
                        icon = Icons.Rounded.Phone,
                        label = "Телефон",
                        value = if (settings.hidePhoneNumber) "Скрыт (настройка приватности)" else "+7 ••• ••• •• ••",
                    )
                    Spacer(Modifier.height(10.dp))
                    ProfileInfoRow(
                        icon = Icons.Rounded.Edit,
                        label = "О себе",
                        value = settings.profileBio.ifBlank { "Добавьте описание в редакторе профиля" },
                    )
                }
            }
        }

        // Local collectible gifts showcase
        if (ownedGifts.isNotEmpty()) {
            item {
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = cs.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Подарки в профиле",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "видны только вам",
                                fontSize = 11.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(ownedGifts, key = { it.id }) { gift ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(68.dp),
                                ) {
                                    AnimatedGiftIcon(
                                        giftId = gift.id,
                                        emoji = gift.emoji,
                                        size = 52.dp,
                                        selected = true,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = gift.title,
                                        fontSize = 10.sp,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick actions
        item {
            Spacer(Modifier.height(14.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SettingsCard(title = "Быстрый доступ") {
                    ProfileActionRow(
                        icon = Icons.Rounded.MusicNote,
                        title = "Моя музыка",
                        subtitle = "Любимых треков: $likedTracksCount",
                        onClick = onOpenMusic,
                    )
                    ProfileActionRow(
                        icon = Icons.Rounded.Bookmark,
                        title = "Избранное",
                        subtitle = "Сохранённые сообщения и заметки",
                        onClick = onOpenSaved,
                    )
                    ProfileActionRow(
                        icon = Icons.Rounded.Tune,
                        title = "Настройки You Gram",
                        subtitle = "Анонимность, темы, плагины, визуал",
                        onClick = { onOpenYouGramSettings(null) },
                    )
                    ProfileActionRow(
                        icon = Icons.Rounded.Send,
                        title = if (telegramConnected) "Аккаунт Telegram подключён" else "Подключить Telegram",
                        subtitle = if (telegramConnected) "Управление сессией TDLib" else "Войти по номеру или QR-коду",
                        onClick = onOpenTelegramAuth,
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        TelegramSettingsSheetHost(
            sheet = TelegramSheetKind.PROFILE,
            settings = settings,
            onDismiss = { showEditDialog = false },
            onUpdateSettings = onUpdateSettings,
            onClearCache = {},
            onOpenYouGramTab = { tab -> onOpenYouGramSettings(tab) },
        )
    }
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cs.primaryContainer.copy(alpha = 0.6f),
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = cs.onPrimaryContainer,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = cs.onSurface)
            Text(text = label, fontSize = 11.5.sp, color = cs.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = cs.surfaceContainerHighest,
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = cs.onSurface)
            Text(text = subtitle, fontSize = 12.sp, color = cs.onSurfaceVariant)
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = cs.onSurfaceVariant,
        )
    }
}
