package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatItem
import com.example.data.model.ChatType
import com.example.data.model.MessageItem
import com.example.data.model.MessageKind
import com.example.data.model.YouTgSettings
import com.example.ui.components.AttachmentSheet
import com.example.ui.components.ChatAvatar
import com.example.ui.components.ChatComposerPanel
import com.example.ui.components.ChatWallpaperBox
import com.example.ui.components.MessageBubble
import com.example.ui.components.ReadOnlyChannelBar
import com.example.ui.theme.GhostAccent

@Composable
fun ChatDetailScreen(
    chat: ChatItem,
    messages: List<MessageItem>,
    settings: YouTgSettings,
    isPartnerTyping: Boolean,
    onBack: () -> Unit,
    onOpenInfo: () -> Unit,
    onStartCall: (Boolean) -> Unit,
    onSendMessage: (String, MessageItem?, MessageKind, Int, String?, String?, Boolean, String?) -> Unit,
    onEditMessage: (Long, String) -> Unit,
    onDeleteMessage: (Long) -> Unit,
    onPinMessage: (String?) -> Unit,
    onForwardSaved: (MessageItem) -> Unit,
    onToggleReaction: (Long, String) -> Unit,
    onSaveDraft: (String) -> Unit,
    onToggleMute: () -> Unit = {},
    isLoadingOlder: Boolean = false,
    hasReachedHistoryStart: Boolean = false,
    onLoadOlder: () -> Unit = {},
) {
    BackHandler(onBack = onBack)

    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val showScrollDown by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 3 }
    }

    var composerText by remember(chat.id) { mutableStateOf(chat.draft) }
    var replyTarget by remember { mutableStateOf<MessageItem?>(null) }
    var editingTarget by remember { mutableStateOf<MessageItem?>(null) }
    var showEmojiStrip by remember { mutableStateOf(false) }
    var showAttachments by remember { mutableStateOf(false) }
    var showScheduleDialog by remember { mutableStateOf(false) }

    val reversedMessages = remember(messages) { messages.asReversed() }

    LaunchedEffect(chat.id) {
        if (reversedMessages.isNotEmpty()) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(messages.lastOrNull()?.id) {
        if (reversedMessages.isNotEmpty() && listState.firstVisibleItemIndex <= 2) {
            listState.animateScrollToItem(0)
        }
    }

    // Automatically load older messages all the way back to the very first message
    LaunchedEffect(listState, chat.id, reversedMessages.size, isLoadingOlder, hasReachedHistoryStart) {
        if (!chat.id.startsWith("tg_")) return@LaunchedEffect
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            lastVisible to layoutInfo.totalItemsCount
        }.collect { (lastVisible, total) ->
            if (total > 0 && lastVisible >= total - 10 && !isLoadingOlder && !hasReachedHistoryStart) {
                onLoadOlder()
            }
        }
    }

    ChatWallpaperBox(settings = settings, modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Surface(
                color = cs.surfaceContainerLowest.copy(alpha = 0.94f),
                tonalElevation = 0.dp,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    val compactHeader = settings.isPluginActive("compact_header")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = if (compactHeader) 0.dp else 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = {
                            onSaveDraft(composerText)
                            onBack()
                        }, modifier = Modifier.testTag("chat_back_button")) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onOpenInfo() }
                                .padding(horizontal = 4.dp, vertical = if (compactHeader) 1.dp else 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ChatAvatar(
                                initials = chat.avatarInitials,
                                hueIndex = chat.avatarHueIndex,
                                avatarShape = settings.avatarShape,
                                size = 40.dp,
                                isOnline = chat.isOnline,
                                chatType = chat.type,
                                photoPath = chat.avatarPath,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = chat.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (settings.ghostModeEnabled) {
                                        Spacer(Modifier.width(6.dp))
                                        Icon(
                                            Icons.Rounded.VisibilityOff,
                                            contentDescription = "Режим призрака",
                                            tint = GhostAccent,
                                            modifier = Modifier.size(14.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = when {
                                        isPartnerTyping -> "печатает…"
                                        settings.ghostModeEnabled && settings.ghostNoReadReceipts -> "${chat.subtitle} · без отметок"
                                        else -> chat.subtitle
                                    },
                                    fontSize = 12.sp,
                                    color = if (isPartnerTyping) cs.primary else cs.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        if (chat.type == ChatType.PERSONAL || chat.type == ChatType.GROUP) {
                            IconButton(onClick = { onStartCall(false) }) {
                                Icon(Icons.Rounded.Call, contentDescription = "Аудиозвонок")
                            }
                            IconButton(onClick = { onStartCall(true) }) {
                                Icon(Icons.Rounded.Videocam, contentDescription = "Видеозвонок")
                            }
                        }
                    }

                    // Pinned message bar
                    AnimatedVisibility(visible = !chat.pinnedMessageText.isNullOrBlank()) {
                        Surface(
                            color = cs.surfaceContainerHigh.copy(alpha = 0.9f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Rounded.PushPin,
                                    contentDescription = null,
                                    tint = cs.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Закреплённое сообщение", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = cs.primary)
                                    Text(
                                        chat.pinnedMessageText.orEmpty(),
                                        fontSize = 12.sp,
                                        color = cs.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(onClick = { onPinMessage(null) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Убрать закреп", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                    androidx.compose.material3.HorizontalDivider(
                        color = cs.outlineVariant.copy(alpha = 0.45f),
                        thickness = 0.7.dp,
                    )
                }
            }

            // Messages list anchored to the bottom (newest messages first in reverseLayout)
            Box(modifier = Modifier.weight(1f)) {
                if (settings.isPluginActive("warm_vignette")) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        cs.scrim.copy(alpha = 0.24f),
                                    ),
                                    radius = 950f,
                                )
                            )
                    )
                }
                LazyColumn(
                    state = listState,
                    reverseLayout = true,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 10.dp),
                ) {
                if (isPartnerTyping) {
                    item(key = "typing") {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = cs.surfaceContainerHigh,
                            ) {
                                Text(
                                    text = "${chat.title.substringBefore(" ")} печатает…",
                                    fontSize = 12.sp,
                                    color = cs.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }

                items(reversedMessages, key = { it.id }) { msg ->
                    MessageBubble(
                        message = msg,
                        settings = settings,
                        showSenderName = settings.showAvatarsInGroups && (chat.type == ChatType.GROUP || chat.type == ChatType.CHANNEL),
                        canReply = chat.canSendMessages,
                        onDoubleTap = { onToggleReaction(msg.id, settings.doubleTapReaction) },
                        onReply = {
                            if (chat.canSendMessages) {
                                editingTarget = null
                                replyTarget = msg
                            }
                        },
                        onEdit = {
                            if (chat.canSendMessages) {
                                replyTarget = null
                                editingTarget = msg
                                composerText = msg.text
                            }
                        },
                        onPin = { onPinMessage(msg.text) },
                        onForwardSaved = { onForwardSaved(msg) },
                        onDelete = { onDeleteMessage(msg.id) },
                        onCopy = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cb.setPrimaryClip(ClipData.newPlainText("You Gram", msg.text))
                        },
                        onReaction = { emoji -> onToggleReaction(msg.id, emoji) },
                    )
                }

                if (isLoadingOlder) {
                    item(key = "history_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp,
                            )
                        }
                    }
                } else if (messages.isNotEmpty() && (hasReachedHistoryStart || !chat.id.startsWith("tg_"))) {
                    item(key = "date_chip") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = cs.surfaceContainerLowest.copy(alpha = 0.88f),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 0.7.dp,
                                    color = cs.outlineVariant.copy(alpha = 0.55f),
                                ),
                            ) {
                                Text(
                                    text = if (chat.id.startsWith("tg_")) "Начало истории" else "Сегодня",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cs.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showScrollDown,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 14.dp, bottom = 12.dp),
                ) {
                    SmallFloatingActionButton(
                        onClick = { scope.launch { listState.animateScrollToItem(0) } },
                        shape = CircleShape,
                        containerColor = cs.surfaceContainerLowest,
                        contentColor = cs.primary,
                        elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                            defaultElevation = 3.dp,
                        ),
                        modifier = Modifier.testTag("scroll_to_bottom_fab"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "К последним сообщениям",
                        )
                    }
                }
            }

            // Composer Panel or read-only channel bottom bar
            if (chat.canSendMessages) {
                ChatComposerPanel(
                    text = composerText,
                    settings = settings,
                    replyTarget = replyTarget,
                    editingTarget = editingTarget,
                    showEmojiStrip = showEmojiStrip,
                    onTextChange = { composerText = it },
                    onToggleEmojiStrip = { showEmojiStrip = !showEmojiStrip },
                    onInsertToken = { token ->
                        composerText = if (composerText.isEmpty()) token else "$composerText $token"
                    },
                    onSend = {
                        val editing = editingTarget
                        if (editing != null) {
                            onEditMessage(editing.id, composerText)
                            editingTarget = null
                        } else {
                            onSendMessage(composerText, replyTarget, MessageKind.TEXT, 0, null, null, false, null)
                            replyTarget = null
                        }
                        composerText = ""
                        showEmojiStrip = false
                    },
                    onSendScheduled = { showScheduleDialog = true },
                    onSendVoice = {
                        onSendMessage(
                            "Голосовое сообщение",
                            replyTarget,
                            MessageKind.VOICE,
                            (10..42).random(),
                            "Записано в You Gram",
                            null,
                            false,
                            null,
                        )
                        replyTarget = null
                    },
                    onOpenAttachments = { showAttachments = true },
                    onClearContext = {
                        replyTarget = null
                        if (editingTarget != null) {
                            editingTarget = null
                            composerText = ""
                        }
                    },
                    onSendSticker = { sticker ->
                        onSendMessage(sticker, replyTarget, MessageKind.STICKER, 0, null, null, false, null)
                        replyTarget = null
                        showEmojiStrip = false
                    },
                )
            } else {
                ReadOnlyChannelBar(
                    isChannel = chat.type == ChatType.CHANNEL,
                    isMuted = chat.isMuted,
                    onToggleMute = onToggleMute,
                )
            }
        }
    }

    if (showAttachments) {
        AttachmentSheet(
            onDismiss = { showAttachments = false },
            onSelectKind = { kind, text, title, meta ->
                onSendMessage(text, replyTarget, kind, 0, title, meta, false, null)
                replyTarget = null
            },
        )
    }

    if (showScheduleDialog) {
        AlertDialog(
            onDismissRequest = { showScheduleDialog = false },
            title = { Text("Отложенная отправка") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Через 15 мин", "Сегодня в 18:00", "Завтра в 09:00").forEach { slot ->
                        Surface(
                            onClick = {
                                onSendMessage(composerText, replyTarget, MessageKind.TEXT, 0, null, null, true, slot)
                                composerText = ""
                                replyTarget = null
                                showScheduleDialog = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = slot,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showScheduleDialog = false }) { Text("Отмена") }
            },
        )
    }
}
