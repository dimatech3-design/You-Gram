package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AvatarShape
import com.example.data.model.ChatItem
import com.example.data.model.ChatType
import com.example.data.model.MessageKind
import com.example.ui.theme.MissedCallRed
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentSheet(
    onDismiss: () -> Unit,
    onSelectKind: (MessageKind, String, String, String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = cs.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            Text("Отправить вложение", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                AttachOption(
                    icon = Icons.Rounded.Image,
                    label = "Фото",
                    tint = Color(0xFF0EA5E9),
                    onClick = {
                        onSelectKind(MessageKind.PHOTO_CARD, "Новые обои M3", "wallpaper_aurora.png", "2.4 МБ · 1440×3200")
                        onDismiss()
                    },
                )
                AttachOption(
                    icon = Icons.Rounded.Description,
                    label = "Файл",
                    tint = Color(0xFF6366F1),
                    onClick = {
                        onSelectKind(MessageKind.FILE, "Конфиг темы You Gram", "YouGram_Theme_Pack.json", "124 КБ · тема M3")
                        onDismiss()
                    },
                )
                AttachOption(
                    icon = Icons.Rounded.Poll,
                    label = "Опрос",
                    tint = Color(0xFF14B8A6),
                    onClick = {
                        onSelectKind(MessageKind.POLL, "Какую палитру ставим на неделю?", "Азур You — 58%", "Лаванда — 27% · Мята — 15%")
                        onDismiss()
                    },
                )
                AttachOption(
                    icon = Icons.Rounded.LocationOn,
                    label = "Локация",
                    tint = Color(0xFFF97316),
                    onClick = {
                        onSelectKind(MessageKind.LOCATION, "Точка встречи", "Кофейня «M3 Space»", "55.7558° N, 37.6173° E")
                        onDismiss()
                    },
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AttachOption(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = tint.copy(alpha = 0.16f),
            modifier = Modifier.size(58.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(26.dp))
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun NewChatDialog(
    onDismiss: () -> Unit,
    onCreate: (String, ChatType) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ChatType.PERSONAL) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый чат в You Gram") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название или имя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        ChatType.PERSONAL to "Личный",
                        ChatType.GROUP to "Группа",
                        ChatType.CHANNEL to "Канал",
                    ).forEach { (item, label) ->
                        FilterChip(
                            selected = type == item,
                            onClick = { type = item },
                            label = { Text(label, fontSize = 12.sp) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onCreate(title, type)
                        onDismiss()
                    }
                },
            ) {
                Text("Создать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}

@Composable
fun ActiveCallDialog(
    chat: ChatItem,
    isVideo: Boolean,
    avatarShape: AvatarShape,
    onEnd: () -> Unit,
) {
    var seconds by remember { mutableIntStateOf(0) }
    var muted by remember { mutableStateOf(false) }
    var speaker by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            seconds++
        }
    }

    Dialog(onDismissRequest = onEnd) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 8.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                            )
                        )
                    )
                    .padding(28.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = if (isVideo) "ВИДЕОВЫЗОВ YOU GRAM" else "АУДИОВЫЗОВ YOU GRAM",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(18.dp))
                    ChatAvatar(
                        initials = chat.avatarInitials,
                        hueIndex = chat.avatarHueIndex,
                        avatarShape = avatarShape,
                        size = 86.dp,
                        isOnline = true,
                        photoPath = chat.avatarPath,
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(chat.title, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    val mm = (seconds / 60).toString().padStart(2, '0')
                    val ss = (seconds % 60).toString().padStart(2, '0')
                    Text(
                        text = if (seconds < 2) "Соединение…" else "$mm:$ss",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                    )
                    Spacer(Modifier.height(26.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                        Surface(
                            onClick = { muted = !muted },
                            shape = CircleShape,
                            color = if (muted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(54.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.MicOff,
                                    contentDescription = "Микрофон",
                                    tint = if (muted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Surface(
                            onClick = { speaker = !speaker },
                            shape = CircleShape,
                            color = if (speaker) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                            modifier = Modifier.size(54.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.VolumeUp,
                                    contentDescription = "Динамик",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                        Surface(
                            onClick = onEnd,
                            shape = CircleShape,
                            color = MissedCallRed,
                            modifier = Modifier.size(54.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CallEnd, contentDescription = "Завершить", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}
