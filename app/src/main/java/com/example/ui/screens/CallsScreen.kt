package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CallRecord
import com.example.data.model.ChatItem
import com.example.data.model.YouTgSettings
import com.example.ui.components.ChatAvatar
import com.example.ui.theme.MissedCallRed
import com.example.ui.theme.OnlineGreen

@Composable
fun CallsScreen(
    calls: List<CallRecord>,
    chats: List<ChatItem>,
    settings: YouTgSettings,
    onCallChat: (ChatItem, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text("Звонки", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("История аудио- и видеовызовов", fontSize = 13.sp, color = cs.onSurfaceVariant)
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(calls, key = { it.id }) { call ->
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = cs.surfaceContainerLowest,
                    border = androidx.compose.foundation.BorderStroke(
                        width = 0.8.dp,
                        color = cs.outlineVariant.copy(alpha = 0.58f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val matchedChat = chats.firstOrNull { it.id == call.chatId }
                        ChatAvatar(
                            initials = call.avatarInitials,
                            hueIndex = call.avatarHueIndex,
                            avatarShape = settings.avatarShape,
                            size = 50.dp,
                            photoPath = matchedChat?.avatarPath,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = call.contactName,
                                fontWeight = FontWeight.SemiBold,
                                color = if (call.isMissed) MissedCallRed else cs.onSurface,
                                fontSize = 15.sp,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (call.isIncoming) Icons.AutoMirrored.Rounded.CallReceived else Icons.AutoMirrored.Rounded.CallMade,
                                    contentDescription = null,
                                    tint = if (call.isMissed) MissedCallRed else OnlineGreen,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${call.timeLabel} · ${call.durationLabel}",
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(onClick = {
                            val target = chats.firstOrNull {
                                it.id == call.chatId &&
                                    (it.type == com.example.data.model.ChatType.PERSONAL || it.type == com.example.data.model.ChatType.GROUP)
                            }
                            if (target != null) onCallChat(target, call.isVideo)
                        }) {
                            Icon(
                                imageVector = if (call.isVideo) Icons.Rounded.Videocam else Icons.Rounded.Call,
                                contentDescription = "Позвонить",
                                tint = cs.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}
