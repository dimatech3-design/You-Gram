package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chats ORDER BY isPinned DESC, lastMessageTimestamp DESC")
    fun observeAllChats(): Flow<List<ChatEntity>>

    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    fun observeChat(chatId: String): Flow<ChatEntity?>

    @Query("SELECT * FROM chats WHERE id = :chatId LIMIT 1")
    suspend fun getChat(chatId: String): ChatEntity?

    @Query("SELECT COUNT(*) FROM chats")
    suspend fun countChats(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChat(chat: ChatEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertChats(chats: List<ChatEntity>)

    @Query("DELETE FROM chats WHERE id = :chatId")
    suspend fun deleteChat(chatId: String)

    @Query("DELETE FROM chats")
    suspend fun deleteAllChats()

    @Query("UPDATE chats SET unreadCount = 0 WHERE id = :chatId")
    suspend fun markChatRead(chatId: String)

    @Query("UPDATE chats SET unreadCount = 0")
    suspend fun markAllRead()

    @Query("UPDATE chats SET isPinned = :pinned WHERE id = :chatId")
    suspend fun setPinned(chatId: String, pinned: Boolean)

    @Query("UPDATE chats SET isMuted = :muted WHERE id = :chatId")
    suspend fun setMuted(chatId: String, muted: Boolean)

    @Query("UPDATE chats SET isArchived = :archived WHERE id = :chatId")
    suspend fun setArchived(chatId: String, archived: Boolean)

    @Query("UPDATE chats SET pinnedMessageText = :text WHERE id = :chatId")
    suspend fun setPinnedMessage(chatId: String, text: String?)

    @Query("UPDATE chats SET storySeen = 1 WHERE id = :chatId")
    suspend fun markStorySeen(chatId: String)

    @Query("UPDATE chats SET draft = :draft WHERE id = :chatId")
    suspend fun updateDraft(chatId: String, draft: String)

    @Query(
        "UPDATE chats SET lastMessage = :text, lastMessageTime = :timeLabel, lastMessageTimestamp = :timestamp, " +
            "lastMessageOutgoing = :outgoing, lastMessageRead = :isRead WHERE id = :chatId"
    )
    suspend fun updateLastMessage(
        chatId: String,
        text: String,
        timeLabel: String,
        timestamp: Long,
        outgoing: Boolean,
        isRead: Boolean,
    )
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE chatId = :chatId ORDER BY timestamp ASC, id ASC")
    fun observeMessages(chatId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE text LIKE '%' || :query || '%' ORDER BY timestamp DESC LIMIT 30")
    suspend fun searchMessages(query: String): List<MessageEntity>

    @Query("SELECT * FROM messages WHERE id = :id LIMIT 1")
    suspend fun getMessageById(id: Long): MessageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("UPDATE messages SET text = :newText, isEdited = 1, editHistory = :history WHERE id = :id")
    suspend fun editMessage(id: Long, newText: String, history: String)

    @Query("UPDATE messages SET isDeletedAntiDelete = 1 WHERE id = :id")
    suspend fun markDeletedAntiDelete(id: Long)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun hardDeleteMessage(id: Long)

    @Query("DELETE FROM messages WHERE chatId = :chatId")
    suspend fun clearChatMessages(chatId: String)

    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()

    @Query("UPDATE messages SET reactionsCsv = :reactionsCsv WHERE id = :id")
    suspend fun updateReactions(id: Long, reactionsCsv: String)
}

@Dao
interface CallDao {
    @Query("SELECT * FROM calls ORDER BY id DESC")
    fun observeCalls(): Flow<List<CallEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCall(call: CallEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalls(calls: List<CallEntity>)

    @Query("DELETE FROM calls")
    suspend fun deleteAllCalls()
}
