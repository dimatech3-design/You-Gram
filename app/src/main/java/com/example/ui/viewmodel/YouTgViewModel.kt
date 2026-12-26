package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import com.example.data.local.AppDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.model.CallRecord
import com.example.data.model.ChatFolder
import com.example.data.model.ChatItem
import com.example.data.model.ChatType
import com.example.data.model.ColorPalettePreset
import com.example.data.model.MainDestination
import com.example.data.model.MessageItem
import com.example.data.model.MessageKind
import com.example.data.model.PLUGIN_STORE
import com.example.data.model.ThemeMode
import com.example.data.model.YouGramSettingsTab
import com.example.data.model.YouTgSettings
import com.example.data.repository.ChatRepository
import com.example.data.telegram.TelegramAuthState
import com.example.data.telegram.TelegramClientManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CallDialogState(
    val chat: ChatItem,
    val isVideo: Boolean,
)

class YouTgViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val chatRepository = ChatRepository(database)
    private val prefsRepository = PreferencesRepository(application)
    val telegramManager = TelegramClientManager(application)

    private val _showTelegramAuth = MutableStateFlow(false)
    val showTelegramAuth: StateFlow<Boolean> = _showTelegramAuth.asStateFlow()

    val telegramAuthState: StateFlow<TelegramAuthState> = telegramManager.authState
    val telegramError: StateFlow<String?> = telegramManager.errorBanner
    val telegramStatus: StateFlow<String?> = telegramManager.statusMessage
    val telegramConnectionLabel: StateFlow<String> = telegramManager.connectionLabel
    val telegramSubmitting: StateFlow<Boolean> = telegramManager.isSubmitting
    val telegramConnected: StateFlow<Boolean> = telegramManager.isConnected
    val loadingOlderChats: StateFlow<Set<String>> = telegramManager.loadingOlderChats
    val historyStartReached: StateFlow<Set<String>> = telegramManager.historyStartReached

    private val _currentDestination = MutableStateFlow(MainDestination.CHATS)
    val currentDestination: StateFlow<MainDestination> = _currentDestination.asStateFlow()

    private val _selectedFolder = MutableStateFlow(ChatFolder.ALL)
    val selectedFolder: StateFlow<ChatFolder> = _selectedFolder.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    private val _activeChatId = MutableStateFlow<String?>(null)
    val activeChatId: StateFlow<String?> = _activeChatId.asStateFlow()

    private val _showChatInfo = MutableStateFlow(false)
    val showChatInfo: StateFlow<Boolean> = _showChatInfo.asStateFlow()

    private val _showYouGramSettings = MutableStateFlow(false)
    val showYouGramSettings: StateFlow<Boolean> = _showYouGramSettings.asStateFlow()

    private val _youGramInitialTab = MutableStateFlow<YouGramSettingsTab?>(null)
    val youGramInitialTab: StateFlow<YouGramSettingsTab?> = _youGramInitialTab.asStateFlow()

    private val _isPartnerTyping = MutableStateFlow(false)
    val isPartnerTyping: StateFlow<Boolean> = _isPartnerTyping.asStateFlow()

    private val _activeCall = MutableStateFlow<CallDialogState?>(null)
    val activeCall: StateFlow<CallDialogState?> = _activeCall.asStateFlow()

    private val _quickPanelExpanded = MutableStateFlow(true)
    val quickPanelExpanded: StateFlow<Boolean> = _quickPanelExpanded.asStateFlow()

    private val _snackMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackMessages: SharedFlow<String> = _snackMessages.asSharedFlow()

    private val _showMiniPlayer = MutableStateFlow(false)
    val showMiniPlayer: StateFlow<Boolean> = _showMiniPlayer.asStateFlow()

    private val musicController = MusicPlayerController(
        context = application,
        scope = viewModelScope,
        onTrackStarted = ::recordRecentTrack,
        onNotify = ::emitSnack,
    )
    val musicState: StateFlow<MusicPlayerState> = musicController.state

    val settings: StateFlow<YouTgSettings> = prefsRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = YouTgSettings(),
        )

    private val localChats: StateFlow<List<ChatItem>> = chatRepository.chatsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val allChats: StateFlow<List<ChatItem>> = combine(
        localChats,
        telegramManager.remoteChats,
        telegramManager.isConnected,
    ) { local, remote, connected ->
        if (connected && remote.isNotEmpty()) remote else local
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList(),
    )

    val calls: StateFlow<List<CallRecord>> = chatRepository.callsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val filteredChats: StateFlow<List<ChatItem>> = combine(
        allChats,
        _selectedFolder,
        _searchQuery,
    ) { chats, folder, query ->
        val byFolder = when (folder) {
            ChatFolder.ALL -> chats.filter { !it.isArchived }
            ChatFolder.PERSONAL -> chats.filter { !it.isArchived && (it.type == ChatType.PERSONAL || it.type == ChatType.SAVED) }
            ChatFolder.GROUPS -> chats.filter { !it.isArchived && it.type == ChatType.GROUP }
            ChatFolder.CHANNELS -> chats.filter { !it.isArchived && it.type == ChatType.CHANNEL }
            ChatFolder.BOTS -> chats.filter { !it.isArchived && it.type == ChatType.BOT }
            ChatFolder.ARCHIVE -> chats.filter { it.isArchived }
        }
        val q = query.trim().lowercase()
        if (q.isEmpty()) byFolder
        else chats.filter {
            it.title.lowercase().contains(q) ||
                it.lastMessage.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalUnread: StateFlow<Int> = allChats.combine(_selectedFolder) { chats, _ ->
        chats.filter { !it.isArchived && !it.isMuted }.sumOf { it.unreadCount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    @Suppress("OPT_IN_USAGE")
    val activeChat: StateFlow<ChatItem?> = combine(_activeChatId, allChats) { id, list ->
        if (id == null) null else list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @Suppress("OPT_IN_USAGE")
    val activeMessages: StateFlow<List<MessageItem>> = _activeChatId
        .flatMapLatest { id ->
            when {
                id == null -> flowOf(emptyList())
                id.startsWith("tg_") -> telegramManager.remoteMessages.combine(flowOf(id)) { map, key ->
                    map[key].orEmpty()
                }
                else -> chatRepository.observeMessages(id)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            chatRepository.seedIfEmpty()
        }
        if (telegramManager.hasConfiguredSecrets) {
            _showTelegramAuth.value = true
            telegramManager.startIfNeeded()
        }
    }

    fun navigateTo(destination: MainDestination) {
        _currentDestination.value = destination
        _activeChatId.value = null
        _showChatInfo.value = false
        _showYouGramSettings.value = false
    }

    fun openYouGramSettings(tab: YouGramSettingsTab? = null) {
        _youGramInitialTab.value = tab
        _showYouGramSettings.value = true
    }

    fun closeYouGramSettings() {
        _showYouGramSettings.value = false
    }

    fun clearLocalCache() {
        val freed = settings.value.cacheSizeMb
        updateSettings { it.copy(cacheSizeMb = 0) }
        emitSnack(if (freed > 0) "Кэш очищен (освобождено $freed МБ)" else "Кэш уже пуст")
    }

    fun selectFolder(folder: ChatFolder) {
        _selectedFolder.value = folder
    }

    fun setSearchActive(active: Boolean) {
        _isSearchActive.value = active
        if (!active) _searchQuery.value = ""
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleQuickPanelExpanded() {
        _quickPanelExpanded.value = !_quickPanelExpanded.value
    }

    fun openTelegramAuth() {
        _showTelegramAuth.value = true
        telegramManager.startIfNeeded()
    }

    fun closeTelegramAuth() {
        _showTelegramAuth.value = false
    }

    fun openChat(chatId: String) {
        _activeChatId.value = chatId
        _showChatInfo.value = false
        if (chatId.startsWith("tg_")) {
            telegramManager.loadHistory(chatId)
            val currentSettings = settings.value
            if (!(currentSettings.ghostModeEnabled && currentSettings.ghostNoReadReceipts)) {
                telegramManager.markChatRead(chatId)
            }
            return
        }
        val currentSettings = settings.value
        if (!(currentSettings.ghostModeEnabled && currentSettings.ghostNoReadReceipts)) {
            viewModelScope.launch { chatRepository.markChatRead(chatId) }
        }
    }

    fun loadOlderHistory(chatId: String) {
        if (chatId.startsWith("tg_")) {
            telegramManager.loadOlderMessages(chatId)
        }
    }

    fun closeChat() {
        _activeChatId.value = null
        _showChatInfo.value = false
        _isPartnerTyping.value = false
    }

    fun openChatInfo() {
        _showChatInfo.value = true
    }

    fun closeChatInfo() {
        _showChatInfo.value = false
    }

    fun updateSettings(transform: (YouTgSettings) -> YouTgSettings) {
        viewModelScope.launch {
            val next = transform(settings.value)
            prefsRepository.saveSettings(next)
        }
    }

    fun cyclePalette() {
        val presets = ColorPalettePreset.entries
        val currentIdx = presets.indexOf(settings.value.palette)
        val next = presets[(currentIdx + 1) % presets.size]
        updateSettings { it.copy(palette = next, dynamicColor = false) }
        emitSnack("Палитра: ${next.title}")
    }

    fun toggleGhostMode() {
        val next = !settings.value.ghostModeEnabled
        updateSettings { it.copy(ghostModeEnabled = next) }
        emitSnack(if (next) "Режим призрака включён" else "Режим призрака выключен")
    }

    fun toggleAmoled() {
        val next = !settings.value.amoledBlack
        updateSettings {
            it.copy(
                amoledBlack = next,
                themeMode = if (next) ThemeMode.DARK else it.themeMode,
            )
        }
        emitSnack(if (next) "AMOLED чёрный включён" else "AMOLED чёрный выключен")
    }

    fun markAllRead() {
        viewModelScope.launch {
            chatRepository.markAllRead()
            emitSnack("Все чаты отмечены прочитанными")
        }
    }

    fun markStorySeen(chatId: String) {
        val current = settings.value
        if (current.isPluginActive("ghost_stories_guard") || (current.ghostModeEnabled && current.ghostHideStories)) {
            return
        }
        viewModelScope.launch {
            chatRepository.markStorySeen(chatId)
        }
    }

    fun installPlugin(pluginId: String) {
        val plugin = PLUGIN_STORE.firstOrNull { it.id == pluginId } ?: return
        updateSettings { current ->
            val installed = current.installedPluginsSet() + pluginId
            val enabled = current.enabledPluginsSet() + pluginId
            current.copy(
                installedPluginsCsv = installed.joinToString(","),
                enabledPluginsCsv = enabled.joinToString(","),
            )
        }
        emitSnack("Плагин «${plugin.title}» добавлен")
    }

    fun togglePlugin(pluginId: String) {
        val plugin = PLUGIN_STORE.firstOrNull { it.id == pluginId } ?: return
        val wasEnabled = pluginId in settings.value.enabledPluginsSet()
        updateSettings { current ->
            val enabled = current.enabledPluginsSet().toMutableSet()
            if (wasEnabled) enabled.remove(pluginId) else enabled.add(pluginId)
            current.copy(enabledPluginsCsv = enabled.joinToString(","))
        }
        emitSnack(if (wasEnabled) "Плагин «${plugin.title}» выключен" else "Плагин «${plugin.title}» включён")
    }

    fun removePlugin(pluginId: String) {
        val plugin = PLUGIN_STORE.firstOrNull { it.id == pluginId } ?: return
        updateSettings { current ->
            val installed = current.installedPluginsSet() - pluginId
            val enabled = current.enabledPluginsSet() - pluginId
            current.copy(
                installedPluginsCsv = installed.joinToString(","),
                enabledPluginsCsv = enabled.joinToString(","),
            )
        }
        emitSnack("Плагин «${plugin.title}» удалён")
    }

    fun toggleVisualGift(giftId: String) {
        updateSettings { current ->
            val gifts = current.visualGiftsSet().toMutableSet()
            if (!gifts.add(giftId)) gifts.remove(giftId)
            current.copy(visualGiftsCsv = gifts.joinToString(","))
        }
    }

    fun togglePin(chat: ChatItem) {
        viewModelScope.launch {
            chatRepository.setPinned(chat.id, !chat.isPinned)
            emitSnack(if (!chat.isPinned) "Чат закреплён" else "Чат откреплён")
        }
    }

    fun toggleMute(chat: ChatItem) {
        if (chat.id.startsWith("tg_")) {
            telegramManager.setChatMuted(chat.id, !chat.isMuted)
            emitSnack(if (!chat.isMuted) "Уведомления выключены" else "Уведомления включены")
            return
        }
        viewModelScope.launch {
            chatRepository.setMuted(chat.id, !chat.isMuted)
            emitSnack(if (!chat.isMuted) "Уведомления выключены" else "Уведомления включены")
        }
    }

    fun toggleArchive(chat: ChatItem) {
        viewModelScope.launch {
            chatRepository.setArchived(chat.id, !chat.isArchived)
            emitSnack(if (!chat.isArchived) "Перемещено в архив" else "Возвращено из архива")
        }
    }

    fun deleteChat(chatId: String) {
        viewModelScope.launch {
            chatRepository.deleteChat(chatId)
            if (_activeChatId.value == chatId) closeChat()
            emitSnack("Чат удалён")
        }
    }

    fun clearChatHistory(chatId: String) {
        viewModelScope.launch {
            chatRepository.clearChatMessages(chatId)
            emitSnack("История очищена")
        }
    }

    fun createNewChat(title: String, type: ChatType) {
        if (title.isBlank()) return
        viewModelScope.launch {
            val id = chatRepository.createNewChat(title, type)
            openChat(id)
        }
    }

    fun saveDraft(chatId: String, draft: String) {
        viewModelScope.launch {
            chatRepository.updateDraft(chatId, draft)
        }
    }

    fun sendMessage(
        chatId: String,
        text: String,
        replyTo: MessageItem? = null,
        kind: MessageKind = MessageKind.TEXT,
        voiceDurationSec: Int = 0,
        attachmentTitle: String? = null,
        attachmentMeta: String? = null,
        isScheduled: Boolean = false,
        scheduledLabel: String? = null,
    ) {
        if (text.isBlank() && kind == MessageKind.TEXT) return
        if (chatId.startsWith("tg_")) {
            telegramManager.sendTextMessage(chatId, text.trim())
            return
        }
        viewModelScope.launch {
            chatRepository.sendMessage(
                chatId = chatId,
                text = text.trim(),
                replyTo = replyTo,
                kind = kind,
                voiceDurationSec = voiceDurationSec,
                attachmentTitle = attachmentTitle,
                attachmentMeta = attachmentMeta,
                isScheduled = isScheduled,
                scheduledLabel = scheduledLabel,
            )
            chatRepository.updateDraft(chatId, "")

            val chat = allChats.value.firstOrNull { it.id == chatId }
            if (chat != null && !isScheduled && chat.type == ChatType.BOT) {
                triggerSimulatedReply(chat)
            } else if (chat != null && !isScheduled && chat.type == ChatType.PERSONAL) {
                triggerSimulatedReply(chat)
            }
        }
    }

    private fun triggerSimulatedReply(chat: ChatItem) {
        viewModelScope.launch {
            delay(650)
            if (_activeChatId.value == chat.id) {
                _isPartnerTyping.value = true
            }
            delay(1400)
            _isPartnerTyping.value = false
            val reply = when {
                chat.type == ChatType.BOT -> "Принято! Я проверил текущую тему **${settings.value.palette.title}** и панель *${settings.value.bottomBarStyle.label}* — выглядит чисто и контрастно."
                chat.id == "chat_artem" -> "Круто! Обожаю как в **You Gram** выглядят плавные пилюли и живые обои 🙌"
                chat.id == "chat_alina" -> "Супер, посмотрю чуть позже — и спасибо за кастомную тему M3!"
                else -> "Получил сообщение! Стиль Material 3 реально топ ✨"
            }
            chatRepository.receiveAutoReply(chat.id, chat.title, reply)
        }
    }

    fun editMessage(messageId: Long, newText: String) {
        if (newText.isBlank()) return
        viewModelScope.launch {
            chatRepository.editMessage(messageId, newText.trim(), settings.value.showEditHistory)
            emitSnack("Сообщение отредактировано")
        }
    }

    fun deleteMessage(messageId: Long) {
        viewModelScope.launch {
            val antiDelete = settings.value.antiDeleteEnabled
            chatRepository.deleteMessage(messageId, antiDelete)
            emitSnack(if (antiDelete) "Сохранено Anti-Delete" else "Сообщение удалено")
        }
    }

    fun pinMessage(chatId: String, text: String?) {
        viewModelScope.launch {
            chatRepository.setPinnedMessage(chatId, text)
            emitSnack(if (text != null) "Сообщение закреплено" else "Закреп убран")
        }
    }

    fun toggleReaction(messageId: Long, emoji: String) {
        viewModelScope.launch {
            chatRepository.toggleReaction(messageId, emoji)
        }
    }

    fun forwardToSaved(message: MessageItem) {
        viewModelScope.launch {
            chatRepository.sendMessage(
                chatId = "saved",
                text = message.text,
                kind = message.kind,
                voiceDurationSec = message.voiceDurationSec,
                attachmentTitle = message.attachmentTitle,
                attachmentMeta = message.attachmentMeta,
                forwardedFrom = message.senderName,
            )
            emitSnack("Переслано в Избранное")
        }
    }

    fun startCall(chat: ChatItem, isVideo: Boolean) {
        if (chat.type != ChatType.PERSONAL && chat.type != ChatType.GROUP) {
            emitSnack("Звонки недоступны для каналов и ботов")
            return
        }
        _activeCall.value = CallDialogState(chat, isVideo)
        viewModelScope.launch {
            chatRepository.addCallRecord(chat, isVideo)
        }
    }

    fun endCall() {
        _activeCall.value = null
    }

    fun resetDemoData() {
        viewModelScope.launch {
            chatRepository.resetDemoData()
            emitSnack("Демо-чаты восстановлены")
        }
    }

    fun resetAllSettings() {
        viewModelScope.launch {
            prefsRepository.resetSettings()
            emitSnack("Настройки тем и панелей сброшены")
        }
    }

    fun playMusicTrack(track: com.example.data.model.MusicTrack) {
        _showMiniPlayer.value = true
        musicController.playTrack(track)
    }

    fun toggleMusicPlayPause() {
        val willPlay = !musicState.value.isPlaying
        if (willPlay) _showMiniPlayer.value = true
        musicController.togglePlayPause()
    }

    fun seekMusicTo(second: Int) {
        musicController.seekTo(second)
    }

    fun nextMusicTrack() {
        _showMiniPlayer.value = true
        musicController.nextTrack()
    }

    fun prevMusicTrack() {
        _showMiniPlayer.value = true
        musicController.prevTrack()
    }

    fun toggleMusicShuffle() {
        musicController.toggleShuffle()
    }

    fun toggleMusicRepeat() {
        musicController.toggleRepeatOne()
    }

    fun closeMiniPlayer() {
        _showMiniPlayer.value = false
        musicController.closeMiniPlayer()
    }

    fun addLocalAudioTrack(uri: Uri) {
        _showMiniPlayer.value = true
        musicController.addLocalAudio(uri)
    }

    fun toggleLikeTrack(trackId: String) {
        val wasLiked = trackId in settings.value.likedTrackIdsSet()
        updateSettings { current ->
            val set = current.likedTrackIdsSet().toMutableSet()
            if (wasLiked) set.remove(trackId) else set.add(trackId)
            current.copy(likedTrackIdsCsv = set.joinToString(","))
        }
        emitSnack(if (wasLiked) "Убрано из любимых" else "Добавлено в любимые")
    }

    private fun recordRecentTrack(trackId: String) {
        updateSettings { current ->
            val updated = (listOf(trackId) + current.recentTrackIdsList().filter { it != trackId }).take(12)
            current.copy(recentTrackIdsCsv = updated.joinToString(","))
        }
    }

    fun saveProfileAvatar(uri: Uri) {
        viewModelScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                runCatching {
                    val app = getApplication<Application>()
                    val destFile = File(app.filesDir, "profile_avatar_${System.currentTimeMillis()}.jpg")
                    app.contentResolver.openInputStream(uri)?.use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                    } ?: return@runCatching null
                    val oldPath = settings.value.profileAvatarPath
                    if (oldPath.isNotBlank() && oldPath.startsWith(app.filesDir.absolutePath)) {
                        runCatching { File(oldPath).delete() }
                    }
                    destFile.absolutePath
                }.getOrNull()
            }
            if (savedPath != null) {
                updateSettings { it.copy(profileAvatarPath = savedPath) }
                emitSnack("Аватар обновлён")
            } else {
                emitSnack("Не удалось загрузить фото")
            }
        }
    }

    fun clearProfileAvatar() {
        val oldPath = settings.value.profileAvatarPath
        val app = getApplication<Application>()
        if (oldPath.isNotBlank() && oldPath.startsWith(app.filesDir.absolutePath)) {
            viewModelScope.launch(Dispatchers.IO) {
                runCatching { File(oldPath).delete() }
            }
        }
        updateSettings { it.copy(profileAvatarPath = "") }
        emitSnack("Фото профиля удалено")
    }

    fun notifyMessage(message: String) {
        emitSnack(message)
    }

    override fun onCleared() {
        super.onCleared()
        musicController.release()
    }

    private fun emitSnack(message: String) {
        _snackMessages.tryEmit(message)
    }
}
