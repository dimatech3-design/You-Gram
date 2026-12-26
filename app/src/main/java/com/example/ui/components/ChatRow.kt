package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatItem
import com.example.data.model.YouTgSettings
import com.example.ui.theme.VerifiedBlue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatListRow(
    chat: ChatItem,
    settings: YouTgSettings,
    onClick: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    var menuExpanded by remember { mutableStateOf(false) }
    val avatarSize = if (settings.compactChatList) 44.dp else 54.dp
    val verticalPad = if (settings.compactChatList) 7.dp else 10.dp

    Box(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = if (chat.isPinned) cs.surfaceContainerLow.copy(alpha = 0.92f) else cs.surface.copy(alpha = 0f),
            shape = RoundedCornerShape(22.dp),
            border = if (chat.isPinned) androidx.compose.foundation.BorderStroke(
                width = 0.8.dp,
                color = cs.outlineVariant.copy(alpha = 0.52f),
            ) else null,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = if (chat.isPinned) 3.dp else 1.dp)
                .clip(RoundedCornerShape(22.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { menuExpanded = true },
                )
                .testTag("chat_row_${chat.id}"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = verticalPad),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ChatAvatar(
                    initials = chat.avatarInitials,
                    hueIndex = chat.avatarHueIndex,
                    avatarShape = settings.avatarShape,
                    size = avatarSize,
                    isOnline = chat.isOnline,
                    hasStory = chat.hasStory,
                    storySeen = chat.storySeen,
                    chatType = chat.type,
                    photoPath = chat.avatarPath,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = chat.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (chat.isVerified) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Подтверждён",
                                tint = VerifiedBlue,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                        if (chat.isMuted) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = "Без звука",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        if (chat.lastMessageOutgoing) {
                            Icon(
                                imageVector = if (chat.lastMessageRead) Icons.Rounded.DoneAll else Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (chat.lastMessageRead) cs.primary else cs.onSurfaceVariant,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                        }
                        Text(
                            text = chat.lastMessageTime,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (chat.unreadCount > 0 && !chat.isMuted) cs.primary else cs.onSurfaceVariant,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val preview = if (chat.draft.isNotBlank()) "Черновик: ${chat.draft}" else chat.lastMessage
                        Text(
                            text = preview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (chat.draft.isNotBlank()) cs.error else cs.onSurfaceVariant,
                            maxLines = if (settings.compactChatList) 1 else 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        if (chat.unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (chat.isMuted) cs.surfaceContainerHighest else cs.primary)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${chat.unreadCount}",
                                    color = if (chat.isMuted) cs.onSurfaceVariant else cs.onPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        } else if (chat.isPinned) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Закреплён",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }

        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(if (chat.isPinned) "Открепить" else "Закрепить") },
                leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) },
                onClick = {
                    menuExpanded = false
                    onTogglePin()
                },
            )
            DropdownMenuItem(
                text = { Text(if (chat.isMuted) "Включить звук" else "Без звука") },
                leadingIcon = { Icon(Icons.AutoMirrored.Rounded.VolumeOff, contentDescription = null) },
                onClick = {
                    menuExpanded = false
                    onToggleMute()
                },
            )
            DropdownMenuItem(
                text = { Text(if (chat.isArchived) "Из архива" else "В архив") },
                leadingIcon = {
                    Icon(
                        if (chat.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                        contentDescription = null,
                    )
                },
                onClick = {
                    menuExpanded = false
                    onToggleArchive()
                },
            )
            DropdownMenuItem(
                text = { Text("Удалить чат", color = cs.error) },
                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = cs.error) },
                onClick = {
                    menuExpanded = false
                    onDelete()
                },
            )
        }
    }
}
