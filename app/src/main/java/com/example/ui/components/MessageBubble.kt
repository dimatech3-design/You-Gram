package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.AutoDelete
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BubbleStyle
import com.example.data.model.MessageItem
import com.example.data.model.MessageKind
import com.example.data.model.YouTgSettings
import kotlinx.coroutines.delay

private val QUICK_REACTIONS = listOf("❤️", "🔥", "👍", "😂", "🤩", "👏")

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MessageBubble(
    message: MessageItem,
    settings: YouTgSettings,
    showSenderName: Boolean,
    onDoubleTap: () -> Unit,
    onReply: () -> Unit,
    onEdit: () -> Unit,
    onPin: () -> Unit,
    onForwardSaved: () -> Unit,
    onDelete: () -> Unit,
    onCopy: () -> Unit,
    onReaction: (String) -> Unit,
    canReply: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    var menuOpen by remember { mutableStateOf(false) }

    val r = settings.bubbleRadiusDp.dp
    val tail = (settings.bubbleRadiusDp * 0.25f).coerceAtLeast(4f).dp
    val shape = if (message.isOutgoing) {
        RoundedCornerShape(topStart = r, topEnd = r, bottomStart = r, bottomEnd = tail)
    } else {
        RoundedCornerShape(topStart = r, topEnd = r, bottomStart = tail, bottomEnd = r)
    }

    val isSticker = message.kind == MessageKind.STICKER
    val textColor = when {
        isSticker -> cs.onSurface
        settings.bubbleStyle == BubbleStyle.OUTLINED -> cs.onSurface
        settings.bubbleStyle == BubbleStyle.GRADIENT && message.isOutgoing -> cs.onPrimary
        message.isOutgoing -> cs.onPrimaryContainer
        else -> cs.onSurface
    }

    val bubbleModifier = when {
        isSticker -> Modifier
        settings.bubbleStyle == BubbleStyle.GRADIENT && message.isOutgoing -> Modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(cs.primary, cs.tertiary)))
        settings.bubbleStyle == BubbleStyle.GRADIENT -> Modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(
                        cs.surfaceContainerLowest.copy(alpha = 0.98f),
                        cs.surfaceContainerLow.copy(alpha = 0.95f),
                    )
                )
            )
            .border(BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.55f)), shape)
        settings.bubbleStyle == BubbleStyle.GLASS -> Modifier
            .clip(shape)
            .background(
                if (message.isOutgoing) cs.primaryContainer.copy(alpha = 0.78f)
                else cs.surfaceContainerLowest.copy(alpha = 0.76f)
            )
            .border(BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.52f)), shape)
        settings.bubbleStyle == BubbleStyle.OUTLINED -> Modifier
            .clip(shape)
            .background(cs.surfaceContainerLowest.copy(alpha = 0.65f))
            .border(
                BorderStroke(
                    width = 1.4.dp,
                    color = if (message.isOutgoing) cs.primary else cs.outlineVariant,
                ),
                shape,
            )
        else -> Modifier
            .clip(shape)
            .background(if (message.isOutgoing) cs.primaryContainer else cs.surfaceContainerLowest)
            .border(
                BorderStroke(
                    width = 0.75.dp,
                    color = if (message.isOutgoing) cs.primary.copy(alpha = 0.16f) else cs.outlineVariant.copy(alpha = 0.55f),
                ),
                shape,
            )
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp),
        horizontalArrangement = if (message.isOutgoing) Arrangement.End else Arrangement.Start,
    ) {
        Box {
            Column(
                modifier = Modifier
                    .widthIn(min = 76.dp, max = 304.dp)
                    .alpha(if (message.isDeletedAntiDelete) 0.72f else 1f)
                    .then(bubbleModifier)
                    .combinedClickable(
                        onClick = {},
                        onDoubleClick = onDoubleTap,
                        onLongClick = { menuOpen = true },
                    )
                    .padding(horizontal = if (isSticker) 4.dp else 13.dp, vertical = if (isSticker) 2.dp else 9.dp)
                    .animateContentSize(),
            ) {
                if (message.forwardedFrom != null) {
                    Text(
                        text = "Переслано от ${message.forwardedFrom}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (message.isOutgoing && settings.bubbleStyle == BubbleStyle.GRADIENT) cs.onPrimary.copy(alpha = 0.85f) else cs.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                }

                if (showSenderName && !message.isOutgoing && !isSticker) {
                    Text(
                        text = message.senderName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary,
                    )
                    Spacer(Modifier.height(2.dp))
                }

                if (message.replyToText != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 5.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(textColor.copy(alpha = 0.09f))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(26.dp)
                                .clip(CircleShape)
                                .background(
                                    if (message.isOutgoing && settings.bubbleStyle == BubbleStyle.GRADIENT) cs.onPrimary
                                    else cs.primary
                                )
                        )
                        Spacer(Modifier.width(7.dp))
                        Column {
                            Text(
                                text = message.replyToSender ?: "Ответ",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor.copy(alpha = 0.9f),
                                maxLines = 1,
                            )
                            Text(
                                text = message.replyToText,
                                fontSize = 11.sp,
                                color = textColor.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                when (message.kind) {
                    MessageKind.STICKER -> {
                        Text(text = message.text, fontSize = 52.sp)
                    }
                    MessageKind.VOICE -> {
                        VoiceMessageContent(
                            durationSec = message.voiceDurationSec.coerceAtLeast(8),
                            note = message.attachmentTitle,
                            tint = textColor,
                            accent = if (message.isOutgoing && settings.bubbleStyle == BubbleStyle.GRADIENT) cs.onPrimary else cs.primary,
                        )
                    }
                    MessageKind.POLL -> {
                        PollMessageContent(
                            question = message.text,
                            topOption = message.attachmentTitle ?: "Плавающая пилюля — 74%",
                            meta = message.attachmentMeta ?: "Остальные — 26%",
                            textColor = textColor,
                            accent = if (message.isOutgoing && settings.bubbleStyle == BubbleStyle.GRADIENT) cs.onPrimary else cs.primary,
                        )
                    }
                    MessageKind.FILE, MessageKind.LOCATION, MessageKind.PHOTO_CARD -> {
                        AttachmentCardContent(
                            kind = message.kind,
                            title = message.attachmentTitle ?: message.text,
                            meta = message.attachmentMeta ?: "",
                            textColor = textColor,
                        )
                        if (message.text.isNotBlank() && message.text != message.attachmentTitle) {
                            Spacer(Modifier.height(5.dp))
                            FormattedMessageText(
                                rawText = message.text,
                                textColor = textColor,
                                fontSize = settings.fontSizeSp.sp,
                            )
                        }
                    }
                    MessageKind.TEXT -> {
                        FormattedMessageText(
                            rawText = message.text,
                            textColor = textColor,
                            fontSize = settings.fontSizeSp.sp,
                        )
                    }
                }

                if (message.isDeletedAntiDelete) {
                    Spacer(Modifier.height(4.dp))
                    val strongBadge = settings.isPluginActive("double_confirm_delete")
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (strongBadge) cs.errorContainer.copy(alpha = 0.85f) else Color.Transparent,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = if (strongBadge) Modifier.padding(horizontal = 6.dp, vertical = 2.dp) else Modifier,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoDelete,
                                contentDescription = "Сохранено Anti-Delete",
                                tint = if (strongBadge) cs.onErrorContainer else cs.error,
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (strongBadge) "Защищено · Anti-Delete" else "Удалено · Anti-Delete",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (strongBadge) cs.onErrorContainer else cs.error,
                            )
                        }
                    }
                }

                if (message.isEdited && settings.showEditHistory && !message.editHistory.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = message.editHistory,
                        fontSize = 10.sp,
                        color = textColor.copy(alpha = 0.58f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                val reactions = message.reactionsMap()
                if (reactions.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        reactions.forEach { (emoji, count) ->
                            Surface(
                                onClick = { onReaction(emoji) },
                                shape = RoundedCornerShape(14.dp),
                                color = textColor.copy(alpha = 0.12f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(emoji, fontSize = 12.sp)
                                    Spacer(Modifier.width(3.dp))
                                    Text(
                                        "$count",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = textColor,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(3.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (message.isScheduled) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = "Отложенное",
                            tint = textColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = message.scheduledLabel ?: "Отложено",
                            fontSize = 10.sp,
                            color = textColor.copy(alpha = 0.7f),
                        )
                        Spacer(Modifier.width(5.dp))
                    }
                    if (message.isEdited) {
                        Text(
                            text = "изм. ",
                            fontSize = 10.sp,
                            color = textColor.copy(alpha = 0.62f),
                        )
                    }
                    Text(
                        text = message.timeLabel,
                        fontSize = 10.sp,
                        color = textColor.copy(alpha = 0.68f),
                    )
                    if (message.isOutgoing && !message.isScheduled) {
                        Spacer(Modifier.width(3.dp))
                        Icon(
                            imageVector = if (message.isRead) Icons.Rounded.DoneAll else Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (message.isRead) textColor.copy(alpha = 0.85f) else textColor.copy(alpha = 0.55f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }

            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QUICK_REACTIONS.forEach { emoji ->
                        Surface(
                            onClick = {
                                menuOpen = false
                                onReaction(emoji)
                            },
                            shape = CircleShape,
                            color = cs.surfaceContainerHigh,
                        ) {
                            Text(
                                text = emoji,
                                fontSize = 18.sp,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
                if (canReply) {
                    DropdownMenuItem(
                        text = { Text("Ответить") },
                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null) },
                        onClick = { menuOpen = false; onReply() },
                    )
                }
                DropdownMenuItem(
                    text = { Text("Копировать") },
                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null) },
                    onClick = { menuOpen = false; onCopy() },
                )
                if (canReply) {
                    DropdownMenuItem(
                        text = { Text("Закрепить") },
                        leadingIcon = { Icon(Icons.Rounded.PushPin, contentDescription = null) },
                        onClick = { menuOpen = false; onPin() },
                    )
                }
                DropdownMenuItem(
                    text = { Text("В Избранное") },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Forward, contentDescription = null) },
                    onClick = { menuOpen = false; onForwardSaved() },
                )
                if (canReply && message.isOutgoing && message.kind == MessageKind.TEXT && !message.isDeletedAntiDelete) {
                    DropdownMenuItem(
                        text = { Text("Редактировать") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                        onClick = { menuOpen = false; onEdit() },
                    )
                }
                if (canReply) {
                    DropdownMenuItem(
                        text = { Text("Удалить", color = cs.error) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = cs.error) },
                        onClick = { menuOpen = false; onDelete() },
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceMessageContent(
    durationSec: Int,
    note: String?,
    tint: Color,
    accent: Color,
) {
    var playing by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(playing) {
        while (playing) {
            delay(100)
            progress += 0.04f
            if (progress >= 1f) {
                progress = 0f
                playing = false
            }
        }
    }

    val bars = remember { listOf(0.35f, 0.7f, 0.5f, 0.9f, 0.65f, 0.4f, 0.85f, 1f, 0.6f, 0.45f, 0.8f, 0.55f, 0.72f, 0.35f, 0.62f, 0.9f, 0.4f, 0.5f) }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                onClick = { playing = !playing },
                shape = CircleShape,
                color = accent,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playing) "Пауза" else "Воспроизвести",
                        tint = if (accent == Color.White) Color.Black else MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(26.dp),
                ) {
                    bars.forEachIndexed { idx, h ->
                        val active = idx.toFloat() / bars.size <= progress
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height((8 + h * 18).dp)
                                .clip(CircleShape)
                                .background(if (active) accent else tint.copy(alpha = 0.35f))
                        )
                    }
                }
                val secLeft = (durationSec * (1f - progress)).toInt()
                Text(
                    text = "0:${secLeft.toString().padStart(2, '0')} · голосовое",
                    fontSize = 11.sp,
                    color = tint.copy(alpha = 0.72f),
                )
            }
        }
        if (!note.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = note,
                fontSize = 12.sp,
                color = tint.copy(alpha = 0.78f),
            )
        }
    }
}

@Composable
private fun PollMessageContent(
    question: String,
    topOption: String,
    meta: String,
    textColor: Color,
    accent: Color,
) {
    var voted by remember { mutableStateOf(false) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Poll, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Опрос", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
        }
        Spacer(Modifier.height(4.dp))
        Text(question, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = textColor)
        Spacer(Modifier.height(8.dp))
        Surface(
            onClick = { voted = !voted },
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = if (voted) 0.28f else 0.14f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = if (voted) "✓ $topOption" else topOption,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = textColor,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(meta, fontSize = 11.sp, color = textColor.copy(alpha = 0.65f))
    }
}

@Composable
private fun AttachmentCardContent(
    kind: MessageKind,
    title: String,
    meta: String,
    textColor: Color,
) {
    val icon = when (kind) {
        MessageKind.FILE -> Icons.Rounded.Description
        MessageKind.LOCATION -> Icons.Rounded.LocationOn
        MessageKind.PHOTO_CARD -> Icons.Rounded.Image
        else -> Icons.Rounded.Description
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(textColor.copy(alpha = 0.08f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (meta.isNotBlank()) {
                Text(meta, fontSize = 11.sp, color = textColor.copy(alpha = 0.7f), maxLines = 1)
            }
        }
    }
}
