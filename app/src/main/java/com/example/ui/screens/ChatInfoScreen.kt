package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatItem
import com.example.data.model.MessageItem
import com.example.data.model.MessageKind
import com.example.data.model.YouTgSettings
import com.example.ui.components.ChatAvatar

@Composable
fun ChatInfoScreen(
    chat: ChatItem,
    messages: List<MessageItem>,
    settings: YouTgSettings,
    onBack: () -> Unit,
    onStartCall: (Boolean) -> Unit,
    onToggleMute: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleArchive: () -> Unit,
    onClearHistory: () -> Unit,
    onDeleteChat: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val cs = MaterialTheme.colorScheme
    val mediaCount = messages.count { it.kind == MessageKind.PHOTO_CARD || it.kind == MessageKind.FILE }
    val voiceCount = messages.count { it.kind == MessageKind.VOICE }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
            }
            Text("О чате", style = MaterialTheme.typography.titleLarge)
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ChatAvatar(
                initials = chat.avatarInitials,
                hueIndex = chat.avatarHueIndex,
                avatarShape = settings.avatarShape,
                size = 92.dp,
                isOnline = chat.isOnline,
                hasStory = chat.hasStory,
                chatType = chat.type,
                photoPath = chat.avatarPath,
            )
            Spacer(Modifier.height(12.dp))
            Text(chat.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(chat.membersCount ?: chat.subtitle, color = cs.onSurfaceVariant, fontSize = 14.sp)
        }

        val canCall = chat.type == com.example.data.model.ChatType.PERSONAL ||
            chat.type == com.example.data.model.ChatType.GROUP
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (canCall) {
                InfoActionPill(Icons.Rounded.Call, "Звонок", Modifier.weight(1f)) { onStartCall(false) }
                InfoActionPill(Icons.Rounded.Videocam, "Видео", Modifier.weight(1f)) { onStartCall(true) }
            }
            InfoActionPill(
                if (chat.isMuted) Icons.Rounded.Notifications else Icons.AutoMirrored.Rounded.VolumeOff,
                if (chat.isMuted) "Звук" else "Тихо",
                Modifier.weight(1f),
                onToggleMute,
            )
            InfoActionPill(
                Icons.Rounded.PushPin,
                if (chat.isPinned) "Открепить" else "Закреп",
                Modifier.weight(1f),
                onTogglePin,
            )
        }

        Spacer(Modifier.height(18.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = cs.surfaceContainerLowest,
            border = androidx.compose.foundation.BorderStroke(
                width = 0.8.dp,
                color = cs.outlineVariant.copy(alpha = 0.58f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Статистика переписки", style = MaterialTheme.typography.titleMedium, color = cs.primary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatBadge("${messages.size}", "Сообщений")
                    StatBadge("$mediaCount", "Файлов/Фото")
                    StatBadge("$voiceCount", "Голосовых")
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = cs.surfaceContainerLowest,
            border = androidx.compose.foundation.BorderStroke(
                width = 0.8.dp,
                color = cs.outlineVariant.copy(alpha = 0.58f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        ) {
            Column {
                InfoRowItem(
                    icon = Icons.Rounded.Archive,
                    title = if (chat.isArchived) "Вернуть из архива" else "Переместить в архив",
                    onClick = onToggleArchive,
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = cs.outlineVariant.copy(alpha = 0.5f))
                InfoRowItem(
                    icon = Icons.Rounded.CleaningServices,
                    title = "Очистить историю сообщений",
                    onClick = onClearHistory,
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = cs.outlineVariant.copy(alpha = 0.5f))
                InfoRowItem(
                    icon = Icons.Rounded.DeleteOutline,
                    title = "Удалить чат",
                    isDestructive = true,
                    onClick = onDeleteChat,
                )
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun InfoActionPill(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = cs.surfaceContainerLowest,
        border = androidx.compose.foundation.BorderStroke(
            width = 0.8.dp,
            color = cs.outlineVariant.copy(alpha = 0.58f),
        ),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = label, tint = cs.primary, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium, maxLines = 1)
        }
    }
}

@Composable
private fun StatBadge(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InfoRowItem(
    icon: ImageVector,
    title: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
) {
    val color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0f),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Text(title, color = color, fontWeight = FontWeight.Medium, fontSize = 15.sp)
        }
    }
}
