package com.example.ui.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChatFolder
import com.example.data.model.MainDestination
import com.example.ui.components.ActiveCallDialog
import com.example.ui.components.NewChatDialog
import com.example.ui.components.YouTgBottomDock
import com.example.ui.components.YouTgDrawerContent
import com.example.ui.screens.CallsScreen
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatInfoScreen
import com.example.ui.screens.ChatsScreen
import com.example.ui.screens.MiniMusicPlayer
import com.example.ui.screens.MusicScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TelegramAuthScreen
import com.example.ui.screens.YouGramSettingsScreen
import com.example.ui.theme.YouTgTheme
import com.example.ui.viewmodel.YouTgViewModel
import kotlinx.coroutines.launch

@Composable
fun YouTgApp(viewModel: YouTgViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val selectedFolder by viewModel.selectedFolder.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val isSearchActive by viewModel.isSearchActive.collectAsStateWithLifecycle()
    val filteredChats by viewModel.filteredChats.collectAsStateWithLifecycle()
    val allChats by viewModel.allChats.collectAsStateWithLifecycle()
    val calls by viewModel.calls.collectAsStateWithLifecycle()
    val totalUnread by viewModel.totalUnread.collectAsStateWithLifecycle()
    val activeChat by viewModel.activeChat.collectAsStateWithLifecycle()
    val activeMessages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val showChatInfo by viewModel.showChatInfo.collectAsStateWithLifecycle()
    val showYouGramSettings by viewModel.showYouGramSettings.collectAsStateWithLifecycle()
    val youGramInitialTab by viewModel.youGramInitialTab.collectAsStateWithLifecycle()
    val isPartnerTyping by viewModel.isPartnerTyping.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()
    val quickPanelExpanded by viewModel.quickPanelExpanded.collectAsStateWithLifecycle()
    val showTelegramAuth by viewModel.showTelegramAuth.collectAsStateWithLifecycle()
    val telegramAuthState by viewModel.telegramAuthState.collectAsStateWithLifecycle()
    val telegramError by viewModel.telegramError.collectAsStateWithLifecycle()
    val telegramStatus by viewModel.telegramStatus.collectAsStateWithLifecycle()
    val telegramConnectionLabel by viewModel.telegramConnectionLabel.collectAsStateWithLifecycle()
    val telegramSubmitting by viewModel.telegramSubmitting.collectAsStateWithLifecycle()
    val telegramConnected by viewModel.telegramConnected.collectAsStateWithLifecycle()
    val loadingOlderChats by viewModel.loadingOlderChats.collectAsStateWithLifecycle()
    val historyStartReached by viewModel.historyStartReached.collectAsStateWithLifecycle()
    val musicState by viewModel.musicState.collectAsStateWithLifecycle()
    val showMiniPlayer by viewModel.showMiniPlayer.collectAsStateWithLifecycle()

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showNewChatDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(telegramAuthState) {
        if (telegramAuthState is com.example.data.telegram.TelegramAuthState.Ready && showTelegramAuth) {
            viewModel.closeTelegramAuth()
        }
    }

    YouTgTheme(settings = settings) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = activeChat == null,
            drawerContent = {
                YouTgDrawerContent(
                    settings = settings,
                    telegramConnected = telegramConnected,
                    onOpenTelegramAuth = {
                        scope.launch { drawerState.close() }
                        viewModel.openTelegramAuth()
                    },
                    onNavigate = { target ->
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(target)
                    },
                    onOpenSaved = {
                        scope.launch { drawerState.close() }
                        viewModel.openChat("saved")
                    },
                    onOpenArchive = {
                        scope.launch { drawerState.close() }
                        viewModel.navigateTo(MainDestination.CHATS)
                        viewModel.selectFolder(ChatFolder.ARCHIVE)
                    },
                    onOpenYouGramSettings = {
                        scope.launch { drawerState.close() }
                        viewModel.openYouGramSettings()
                    },
                    onToggleGhost = viewModel::toggleGhostMode,
                    onToggleAmoled = viewModel::toggleAmoled,
                )
            },
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (activeChat == null) 88.dp else 64.dp),
                    )
                },
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    val chat = activeChat
                    when {
                        showTelegramAuth -> {
                            TelegramAuthScreen(
                                authState = telegramAuthState,
                                errorText = telegramError,
                                statusText = telegramStatus,
                                connectionLabel = telegramConnectionLabel,
                                isSubmitting = telegramSubmitting,
                                onBack = viewModel::closeTelegramAuth,
                                onConnect = viewModel.telegramManager::startIfNeeded,
                                onSubmitPhone = viewModel.telegramManager::submitPhone,
                                onRequestQr = viewModel.telegramManager::requestQrAuth,
                                onSubmitCode = viewModel.telegramManager::submitCode,
                                onResendCode = viewModel.telegramManager::resendCode,
                                onChangePhone = viewModel.telegramManager::changePhoneNumber,
                                onResetSession = viewModel.telegramManager::resetAuthSession,
                                onSubmitPassword = viewModel.telegramManager::submitPassword,
                                onLogOut = viewModel.telegramManager::logOut,
                                onClearError = viewModel.telegramManager::clearError,
                            )
                        }
                        chat != null && showChatInfo -> {
                            ChatInfoScreen(
                                chat = chat,
                                messages = activeMessages,
                                settings = settings,
                                onBack = viewModel::closeChatInfo,
                                onStartCall = { isVideo -> viewModel.startCall(chat, isVideo) },
                                onToggleMute = { viewModel.toggleMute(chat) },
                                onTogglePin = { viewModel.togglePin(chat) },
                                onToggleArchive = { viewModel.toggleArchive(chat) },
                                onClearHistory = { viewModel.clearChatHistory(chat.id) },
                                onDeleteChat = { viewModel.deleteChat(chat.id) },
                            )
                        }
                        chat != null -> {
                            ChatDetailScreen(
                                chat = chat,
                                messages = activeMessages,
                                settings = settings,
                                isPartnerTyping = isPartnerTyping,
                                onBack = viewModel::closeChat,
                                onOpenInfo = viewModel::openChatInfo,
                                onStartCall = { isVideo -> viewModel.startCall(chat, isVideo) },
                                onSendMessage = { text, reply, kind, voiceSec, title, meta, sched, schedLabel ->
                                    viewModel.sendMessage(chat.id, text, reply, kind, voiceSec, title, meta, sched, schedLabel)
                                },
                                onEditMessage = viewModel::editMessage,
                                onDeleteMessage = viewModel::deleteMessage,
                                onPinMessage = { text -> viewModel.pinMessage(chat.id, text) },
                                onForwardSaved = viewModel::forwardToSaved,
                                onToggleReaction = viewModel::toggleReaction,
                                onSaveDraft = { draft -> viewModel.saveDraft(chat.id, draft) },
                                onToggleMute = { viewModel.toggleMute(chat) },
                                isLoadingOlder = chat.id in loadingOlderChats,
                                hasReachedHistoryStart = chat.id in historyStartReached,
                                onLoadOlder = { viewModel.loadOlderHistory(chat.id) },
                            )
                        }
                        showYouGramSettings -> {
                            YouGramSettingsScreen(
                                settings = settings,
                                initialTab = youGramInitialTab,
                                onBack = viewModel::closeYouGramSettings,
                                onUpdateSettings = viewModel::updateSettings,
                                onToggleGhost = viewModel::toggleGhostMode,
                                onInstallPlugin = viewModel::installPlugin,
                                onTogglePlugin = viewModel::togglePlugin,
                                onRemovePlugin = viewModel::removePlugin,
                                onToggleVisualGift = viewModel::toggleVisualGift,
                            )
                        }
                        else -> {
                            AnimatedContent(
                                targetState = destination,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "mainTab",
                            ) { tab ->
                                when (tab) {
                                    MainDestination.CHATS -> ChatsScreen(
                                        chats = filteredChats,
                                        allChats = allChats,
                                        selectedFolder = selectedFolder,
                                        searchQuery = searchQuery,
                                        isSearchActive = isSearchActive,
                                        settings = settings,
                                        quickPanelExpanded = quickPanelExpanded,
                                        onOpenDrawer = { scope.launch { drawerState.open() } },
                                        onSelectFolder = viewModel::selectFolder,
                                        onSearchActiveChange = viewModel::setSearchActive,
                                        onSearchQueryChange = viewModel::updateSearchQuery,
                                        onToggleQuickPanel = viewModel::toggleQuickPanelExpanded,
                                        onToggleGhost = viewModel::toggleGhostMode,
                                        onToggleAmoled = viewModel::toggleAmoled,
                                        onCyclePalette = viewModel::cyclePalette,
                                        onOpenChat = viewModel::openChat,
                                        onMarkAllRead = viewModel::markAllRead,
                                        onMarkStorySeen = viewModel::markStorySeen,
                                        onTogglePin = viewModel::togglePin,
                                        onToggleMute = viewModel::toggleMute,
                                        onToggleArchive = viewModel::toggleArchive,
                                        onDeleteChat = viewModel::deleteChat,
                                        onNewChatClick = { showNewChatDialog = true },
                                    )
                                    MainDestination.CALLS -> CallsScreen(
                                        calls = calls,
                                        chats = allChats,
                                        settings = settings,
                                        onCallChat = viewModel::startCall,
                                    )
                                    MainDestination.MUSIC -> MusicScreen(
                                        playerState = musicState,
                                        settings = settings,
                                        onPlayTrack = viewModel::playMusicTrack,
                                        onTogglePlayPause = viewModel::toggleMusicPlayPause,
                                        onSeekTo = viewModel::seekMusicTo,
                                        onNext = viewModel::nextMusicTrack,
                                        onPrev = viewModel::prevMusicTrack,
                                        onToggleShuffle = viewModel::toggleMusicShuffle,
                                        onToggleRepeat = viewModel::toggleMusicRepeat,
                                        onToggleLike = viewModel::toggleLikeTrack,
                                        onAddLocalAudio = viewModel::addLocalAudioTrack,
                                    )
                                    MainDestination.SETTINGS -> SettingsScreen(
                                        settings = settings,
                                        telegramConnected = telegramConnected,
                                        onOpenYouGramSettings = viewModel::openYouGramSettings,
                                        onOpenTelegramAuth = viewModel::openTelegramAuth,
                                        onOpenSaved = { viewModel.openChat("saved") },
                                        onOpenArchive = {
                                            viewModel.navigateTo(MainDestination.CHATS)
                                            viewModel.selectFolder(ChatFolder.ARCHIVE)
                                        },
                                        onUpdateSettings = viewModel::updateSettings,
                                        onClearCache = viewModel::clearLocalCache,
                                        onResetDemoData = viewModel::resetDemoData,
                                        onResetSettings = viewModel::resetAllSettings,
                                    )
                                    MainDestination.PROFILE -> ProfileScreen(
                                        settings = settings,
                                        telegramConnected = telegramConnected,
                                        likedTracksCount = settings.likedTrackIdsSet().size,
                                        onPickAvatar = viewModel::saveProfileAvatar,
                                        onClearAvatar = viewModel::clearProfileAvatar,
                                        onUpdateSettings = viewModel::updateSettings,
                                        onOpenMusic = { viewModel.navigateTo(MainDestination.MUSIC) },
                                        onOpenSaved = { viewModel.openChat("saved") },
                                        onOpenYouGramSettings = viewModel::openYouGramSettings,
                                        onOpenTelegramAuth = viewModel::openTelegramAuth,
                                        onNotify = viewModel::notifyMessage,
                                    )
                                }
                            }

                            if (showMiniPlayer && destination != MainDestination.MUSIC && musicState.currentTrack != null) {
                                MiniMusicPlayer(
                                    playerState = musicState,
                                    onOpenMusic = { viewModel.navigateTo(MainDestination.MUSIC) },
                                    onTogglePlayPause = viewModel::toggleMusicPlayPause,
                                    onClose = viewModel::closeMiniPlayer,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 86.dp),
                                )
                            }

                            YouTgBottomDock(
                                current = destination,
                                style = settings.bottomBarStyle,
                                showLabels = settings.showBottomLabels,
                                unreadCount = totalUnread,
                                onSelect = viewModel::navigateTo,
                                modifier = Modifier.align(Alignment.BottomCenter),
                                liquidGlassEnabled = settings.liquidGlassEnabled,
                                glassIntensity = settings.glassIntensity,
                                themeMode = settings.themeMode,
                            )
                        }
                    }
                }
            }
        }

        if (showNewChatDialog) {
            NewChatDialog(
                onDismiss = { showNewChatDialog = false },
                onCreate = viewModel::createNewChat,
            )
        }

        val call = activeCall
        if (call != null) {
            ActiveCallDialog(
                chat = call.chat,
                isVideo = call.isVideo,
                avatarShape = settings.avatarShape,
                onEnd = viewModel::endCall,
            )
        }
    }
}
