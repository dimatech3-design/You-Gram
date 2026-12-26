package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ComposerStyle
import com.example.data.model.MessageItem
import com.example.data.model.YouTgSettings
import com.example.ui.theme.BodyFontFamily

@Composable
fun ChatComposerPanel(
    text: String,
    settings: YouTgSettings,
    replyTarget: MessageItem?,
    editingTarget: MessageItem?,
    showEmojiStrip: Boolean,
    onTextChange: (String) -> Unit,
    onToggleEmojiStrip: () -> Unit,
    onInsertToken: (String) -> Unit,
    onSend: () -> Unit,
    onSendScheduled: () -> Unit,
    onSendVoice: () -> Unit,
    onOpenAttachments: () -> Unit,
    onClearContext: () -> Unit,
    onSendSticker: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val isCapsule = settings.composerStyle == ComposerStyle.FLOATING_CAPSULE

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isCapsule) Modifier else Modifier.background(cs.surfaceContainer)
            )
            .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(
                horizontal = if (isCapsule) 10.dp else 6.dp,
                vertical = if (isCapsule) 8.dp else 6.dp,
            ),
    ) {
        // Reply / Edit context bar
        AnimatedVisibility(
            visible = replyTarget != null || editingTarget != null,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            val title = if (editingTarget != null) "Редактирование" else "Ответ · ${replyTarget?.senderName.orEmpty()}"
            val subtitle = editingTarget?.text ?: replyTarget?.text.orEmpty()
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = cs.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (editingTarget != null) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cs.primary)
                        Text(subtitle, fontSize = 12.sp, color = cs.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    IconButton(onClick = onClearContext) {
                        Icon(Icons.Rounded.Close, contentDescription = "Отменить", tint = cs.onSurfaceVariant)
                    }
                }
            }
        }

        // Formatting bar
        AnimatedVisibility(visible = settings.showFormattingBar && text.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val formatTokens = buildList {
                    add("B" to "**текст**")
                    add("I" to "*текст*")
                    add("</>" to "`код`")
                    add("S" to "~~текст~~")
                    add("Спойлер" to "||секрет||")
                    if (settings.isPluginActive("quick_quote_btn")) {
                        add("❝ Цитата" to "> цитата")
                    }
                }
                formatTokens.forEach { (label, snippet) ->
                    Surface(
                        onClick = { onInsertToken(snippet) },
                        shape = RoundedCornerShape(12.dp),
                        color = cs.secondaryContainer,
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Emoji / Sticker mini drawer
        AnimatedVisibility(visible = showEmojiStrip) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = cs.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("🚀", "🔥", "❤️", "😎", "🤩", "✨", "🎨", "👏").forEach { sticker ->
                        Surface(
                            onClick = { onSendSticker(sticker) },
                            shape = RoundedCornerShape(14.dp),
                            color = cs.surfaceContainerHighest,
                        ) {
                            Text(
                                text = sticker,
                                fontSize = 26.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }

        // Main composer bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(if (isCapsule) 28.dp else 18.dp),
                color = if (isCapsule) cs.surfaceContainerLowest.copy(alpha = 0.97f) else cs.surfaceContainerLowest,
                tonalElevation = if (isCapsule) 1.dp else 0.dp,
                shadowElevation = if (isCapsule) 3.dp else 0.dp,
                border = androidx.compose.foundation.BorderStroke(
                    width = 0.9.dp,
                    color = cs.outlineVariant.copy(alpha = 0.68f),
                ),
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onToggleEmojiStrip,
                        modifier = Modifier.testTag("composer_emoji_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SentimentSatisfiedAlt,
                            contentDescription = "Смайлы и стикеры",
                            tint = if (showEmojiStrip) cs.primary else cs.onSurfaceVariant,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = 10.dp),
                    ) {
                        if (text.isEmpty()) {
                            Text(
                                text = "Сообщение…",
                                color = cs.onSurfaceVariant,
                                fontSize = 15.sp,
                                fontFamily = BodyFontFamily,
                            )
                        }
                        BasicTextField(
                            value = text,
                            onValueChange = onTextChange,
                            textStyle = TextStyle(
                                color = cs.onSurface,
                                fontSize = 15.sp,
                                fontFamily = BodyFontFamily,
                            ),
                            cursorBrush = SolidColor(cs.primary),
                            maxLines = 5,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("composer_input"),
                        )
                    }
                    if (settings.isPluginActive("char_counter") && text.isNotEmpty()) {
                        Surface(
                            shape = CircleShape,
                            color = cs.primaryContainer.copy(alpha = 0.72f),
                            modifier = Modifier.padding(end = 2.dp),
                        ) {
                            Text(
                                text = "${text.length}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = cs.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            )
                        }
                    }
                    if (text.isNotBlank() && editingTarget == null) {
                        IconButton(
                            onClick = onSendScheduled,
                            modifier = Modifier.testTag("composer_schedule_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Отложенное сообщение",
                                tint = cs.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenAttachments,
                        modifier = Modifier.testTag("composer_attach_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AttachFile,
                            contentDescription = "Вложение",
                            tint = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            Surface(
                onClick = {
                    if (text.isNotBlank()) onSend() else onSendVoice()
                },
                shape = CircleShape,
                color = cs.primary,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("composer_send_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (text.isNotBlank()) {
                            if (editingTarget != null) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Send
                        } else Icons.Rounded.Mic,
                        contentDescription = if (text.isNotBlank()) "Отправить" else "Голосовое",
                        tint = cs.onPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun ReadOnlyChannelBar(
    isChannel: Boolean,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(cs.surfaceContainerLowest.copy(alpha = 0.94f))
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 10.dp),
    ) {
        if (isChannel) {
            Surface(
                onClick = onToggleMute,
                shape = CircleShape,
                color = cs.primaryContainer,
                border = androidx.compose.foundation.BorderStroke(
                    width = 0.8.dp,
                    color = cs.primary.copy(alpha = 0.25f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("channel_mute_bar"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsOff,
                        contentDescription = null,
                        tint = cs.onPrimaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isMuted) "Включить звук канала" else "Выключить звук канала",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = cs.onPrimaryContainer,
                    )
                }
            }
        } else {
            Surface(
                shape = CircleShape,
                color = cs.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("readonly_chat_bar"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Отправка сообщений отключена",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }
    }
}
