package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chats")
data class ChatEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val type: String,
    val avatarInitials: String,
    val avatarHueIndex: Int,
    val lastMessage: String,
    val lastMessageTime: String,
    val lastMessageTimestamp: Long,
    val unreadCount: Int,
    val isPinned: Boolean,
    val isMuted: Boolean,
    val isArchived: Boolean,
    val isOnline: Boolean,
    val isVerified: Boolean,
    val membersCount: String?,
    val draft: String,
    val lastMessageOutgoing: Boolean,
    val lastMessageRead: Boolean,
    val pinnedMessageText: String?,
    val hasStory: Boolean,
    val storySeen: Boolean,
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatId: String,
    val senderName: String,
    val text: String,
    val timeLabel: String,
    val timestamp: Long,
    val isOutgoing: Boolean,
    val isRead: Boolean,
    val isEdited: Boolean,
    val editHistory: String?,
    val isDeletedAntiDelete: Boolean,
    val isScheduled: Boolean,
    val scheduledLabel: String?,
    val replyToText: String?,
    val replyToSender: String?,
    val reactionsCsv: String,
    val kind: String,
    val voiceDurationSec: Int,
    val attachmentTitle: String?,
    val attachmentMeta: String?,
    val forwardedFrom: String?,
)

@Entity(tableName = "calls")
data class CallEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val chatId: String,
    val contactName: String,
    val avatarInitials: String,
    val avatarHueIndex: Int,
    val timeLabel: String,
    val durationLabel: String,
    val isVideo: Boolean,
    val isMissed: Boolean,
    val isIncoming: Boolean,
)
