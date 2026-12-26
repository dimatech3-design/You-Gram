package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.CallEntity
import com.example.data.local.ChatEntity
import com.example.data.local.MessageEntity
import com.example.data.local.SeedData
import com.example.data.model.CallRecord
import com.example.data.model.ChatItem
import com.example.data.model.ChatType
import com.example.data.model.MessageItem
import com.example.data.model.MessageKind
import com.example.data.model.mapToReactionsCsv
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatRepository(private val database: AppDatabase) {
    private val chatDao = database.chatDao()
    private val messageDao = database.messageDao()
    private val callDao = database.callDao()

    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    val chatsFlow: Flow<List<ChatItem>> = chatDao.observeAllChats().map { list ->
        list.map { it.toDomain() }
    }

    val callsFlow: Flow<List<CallRecord>> = callDao.observeCalls().map { list ->
        list.map { it.toDomain() }
    }

    fun observeChat(chatId: String): Flow<ChatItem?> =
        chatDao.observeChat(chatId).map { it?.toDomain() }

    fun observeMessages(chatId: String): Flow<List<MessageItem>> =
        messageDao.observeMessages(chatId).map { list -> list.map { it.toDomain() } }

    suspend fun seedIfEmpty() {
        if (chatDao.countChats() == 0) {
            resetDemoData()
        }
    }

    suspend fun resetDemoData() {
        chatDao.deleteAllChats()
        messageDao.deleteAllMessages()
        callDao.deleteAllCalls()
        chatDao.upsertChats(SeedData.buildChats())
        messageDao.insertMessages(SeedData.buildMessages())
        callDao.insertCalls(SeedData.buildCalls())
    }

    suspend fun sendMessage(
        chatId: String,
        text: String,
        replyTo: MessageItem? = null,
        kind: MessageKind = MessageKind.TEXT,
        voiceDurationSec: Int = 0,
        attachmentTitle: String? = null,
        attachmentMeta: String? = null,
        isScheduled: Boolean = false,
        scheduledLabel: String? = null,
        forwardedFrom: String? = null,
    ): Long {
        val now = System.currentTimeMillis()
        val timeLabel = timeFormat.format(Date(now))
        val id = messageDao.insertMessage(
            MessageEntity(
                chatId = chatId,
                senderName = "Вы",
                text = text,
                timeLabel = timeLabel,
                timestamp = now,
                isOutgoing = true,
                isRead = !isScheduled,
                isEdited = false,
                editHistory = null,
                isDeletedAntiDelete = false,
                isScheduled = isScheduled,
                scheduledLabel = scheduledLabel,
                replyToText = replyTo?.text,
                replyToSender = replyTo?.senderName,
                reactionsCsv = "",
                kind = kind.name,
                voiceDurationSec = voiceDurationSec,
                attachmentTitle = attachmentTitle,
                attachmentMeta = attachmentMeta,
                forwardedFrom = forwardedFrom,
            )
        )
        val previewText = when (kind) {
            MessageKind.VOICE -> "Голосовое сообщение · 0:${voiceDurationSec.toString().padStart(2, '0')}"
            MessageKind.POLL -> "Опрос: ${attachmentTitle ?: text}"
            MessageKind.PHOTO_CARD -> "Фото: ${attachmentTitle ?: text}"
            MessageKind.LOCATION -> "Геолокация: ${attachmentTitle ?: "Точка на карте"}"
            MessageKind.FILE -> "Файл: ${attachmentTitle ?: text}"
            MessageKind.STICKER -> text
            MessageKind.TEXT -> if (isScheduled) "Отложено: $text" else text
        }
        chatDao.updateLastMessage(
            chatId = chatId,
            text = previewText,
            timeLabel = timeLabel,
            timestamp = now,
            outgoing = true,
            isRead = true,
        )
        return id
    }

    suspend fun receiveAutoReply(chatId: String, senderName: String, text: String) {
        val now = System.currentTimeMillis()
        val timeLabel = timeFormat.format(Date(now))
        messageDao.insertMessage(
            MessageEntity(
                chatId = chatId,
                senderName = senderName,
                text = text,
                timeLabel = timeLabel,
                timestamp = now,
                isOutgoing = false,
                isRead = true,
                isEdited = false,
                editHistory = null,
                isDeletedAntiDelete = false,
                isScheduled = false,
                scheduledLabel = null,
                replyToText = null,
                replyToSender = null,
                reactionsCsv = "",
                kind = MessageKind.TEXT.name,
                voiceDurationSec = 0,
                attachmentTitle = null,
                attachmentMeta = null,
                forwardedFrom = null,
            )
        )
        chatDao.updateLastMessage(
            chatId = chatId,
            text = text,
            timeLabel = timeLabel,
            timestamp = now,
            outgoing = false,
            isRead = true,
        )
    }

    suspend fun editMessage(messageId: Long, newText: String, keepHistory: Boolean) {
        val current = messageDao.getMessageById(messageId) ?: return
        val history = if (keepHistory) {
            "Ранее: ${current.text.take(80)}"
        } else {
            ""
        }
        messageDao.editMessage(messageId, newText, history)
    }

    suspend fun deleteMessage(messageId: Long, antiDeleteEnabled: Boolean) {
        if (antiDeleteEnabled) {
            messageDao.markDeletedAntiDelete(messageId)
        } else {
            messageDao.hardDeleteMessage(messageId)
        }
    }

    suspend fun toggleReaction(messageId: Long, emoji: String) {
        val current = messageDao.getMessageById(messageId)?.toDomain() ?: return
        val map = current.reactionsMap().toMutableMap()
        val existing = map[emoji] ?: 0
        if (existing > 0) {
            map.remove(emoji)
        } else {
            map[emoji] = 1
        }
        messageDao.updateReactions(messageId, mapToReactionsCsv(map))
    }

    suspend fun addCallRecord(chat: ChatItem, isVideo: Boolean) {
        val timeLabel = "Сегодня, ${timeFormat.format(Date())}"
        callDao.insertCall(
            CallEntity(
                chatId = chat.id,
                contactName = chat.title,
                avatarInitials = chat.avatarInitials,
                avatarHueIndex = chat.avatarHueIndex,
                timeLabel = timeLabel,
                durationLabel = if (isVideo) "Видеовызов · 0 мин" else "Аудиовызов · 0 мин",
                isVideo = isVideo,
                isMissed = false,
                isIncoming = false,
            )
        )
    }

    suspend fun createNewChat(title: String, type: ChatType): String {
        val id = "chat_custom_${System.currentTimeMillis()}"
        val initials = title.trim().split(" ").filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "ЮТ" }
        val now = System.currentTimeMillis()
        val timeLabel = timeFormat.format(Date(now))
        chatDao.upsertChat(
            ChatEntity(
                id = id,
                title = title.trim(),
                subtitle = when (type) {
                    ChatType.GROUP -> "новая группа"
                    ChatType.CHANNEL -> "новый канал"
                    ChatType.BOT -> "бот"
                    else -> "в сети"
                },
                type = type.name,
                avatarInitials = initials,
                avatarHueIndex = (title.hashCode() and 0x7fffffff) % 6,
                lastMessage = "Чат создан в You Gram",
                lastMessageTime = timeLabel,
                lastMessageTimestamp = now,
                unreadCount = 0,
                isPinned = false,
                isMuted = false,
                isArchived = false,
                isOnline = true,
                isVerified = false,
                membersCount = if (type == ChatType.GROUP || type == ChatType.CHANNEL) "1 участник" else null,
                draft = "",
                lastMessageOutgoing = true,
                lastMessageRead = true,
                pinnedMessageText = null,
                hasStory = false,
                storySeen = true,
            )
        )
        return id
    }

    suspend fun markChatRead(chatId: String) = chatDao.markChatRead(chatId)
    suspend fun markAllRead() = chatDao.markAllRead()
    suspend fun setPinned(chatId: String, pinned: Boolean) = chatDao.setPinned(chatId, pinned)
    suspend fun setMuted(chatId: String, muted: Boolean) = chatDao.setMuted(chatId, muted)
    suspend fun setArchived(chatId: String, archived: Boolean) = chatDao.setArchived(chatId, archived)
    suspend fun setPinnedMessage(chatId: String, text: String?) = chatDao.setPinnedMessage(chatId, text)
    suspend fun markStorySeen(chatId: String) = chatDao.markStorySeen(chatId)
    suspend fun updateDraft(chatId: String, draft: String) = chatDao.updateDraft(chatId, draft)
    suspend fun clearChatMessages(chatId: String) = messageDao.clearChatMessages(chatId)
    suspend fun deleteChat(chatId: String) {
        messageDao.clearChatMessages(chatId)
        chatDao.deleteChat(chatId)
    }
    suspend fun searchMessages(query: String): List<MessageItem> =
        if (query.isBlank()) emptyList() else messageDao.searchMessages(query).map { it.toDomain() }

    private fun ChatEntity.toDomain(): ChatItem {
        val domainType = runCatching { ChatType.valueOf(type) }.getOrDefault(ChatType.PERSONAL)
        return ChatItem(
            id = id,
            title = title,
            subtitle = subtitle,
            type = domainType,
            avatarInitials = avatarInitials,
            avatarHueIndex = avatarHueIndex,
            lastMessage = lastMessage,
            lastMessageTime = lastMessageTime,
            lastMessageTimestamp = lastMessageTimestamp,
            unreadCount = unreadCount,
            isPinned = isPinned,
            isMuted = isMuted,
            isArchived = isArchived,
            isOnline = isOnline,
            isVerified = isVerified,
            membersCount = membersCount,
            draft = draft,
            lastMessageOutgoing = lastMessageOutgoing,
            lastMessageRead = lastMessageRead,
            pinnedMessageText = pinnedMessageText,
            hasStory = hasStory,
            storySeen = storySeen,
            canSendMessages = domainType != ChatType.CHANNEL || id.startsWith("custom_"),
        )
    }

    private fun MessageEntity.toDomain() = MessageItem(
        id = id,
        chatId = chatId,
        senderName = senderName,
        text = text,
        timeLabel = timeLabel,
        timestamp = timestamp,
        isOutgoing = isOutgoing,
        isRead = isRead,
        isEdited = isEdited,
        editHistory = editHistory,
        isDeletedAntiDelete = isDeletedAntiDelete,
        isScheduled = isScheduled,
        scheduledLabel = scheduledLabel,
        replyToText = replyToText,
        replyToSender = replyToSender,
        reactionsCsv = reactionsCsv,
        kind = runCatching { MessageKind.valueOf(kind) }.getOrDefault(MessageKind.TEXT),
        voiceDurationSec = voiceDurationSec,
        attachmentTitle = attachmentTitle,
        attachmentMeta = attachmentMeta,
        forwardedFrom = forwardedFrom,
    )

    private fun CallEntity.toDomain() = CallRecord(
        id = id,
        chatId = chatId,
        contactName = contactName,
        avatarInitials = avatarInitials,
        avatarHueIndex = avatarHueIndex,
        timeLabel = timeLabel,
        durationLabel = durationLabel,
        isVideo = isVideo,
        isMissed = isMissed,
        isIncoming = isIncoming,
    )
}
