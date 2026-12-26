package com.example.data.telegram

import android.content.Context
import android.os.Build
import com.example.BuildConfig
import com.example.data.model.ChatItem
import com.example.data.model.ChatType
import com.example.data.model.MessageItem
import com.example.data.model.MessageKind
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.drinkless.tdlib.Client
import org.drinkless.tdlib.TdApi
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

sealed interface TelegramAuthState {
    data object Idle : TelegramAuthState
    data object MissingSecrets : TelegramAuthState
    data object Connecting : TelegramAuthState
    data object WaitPhone : TelegramAuthState
    data class WaitQr(val link: String) : TelegramAuthState
    data class WaitCode(
        val phone: String,
        val codeLength: Int = 6,
        val deliveryLabel: String = "в приложение Telegram",
        val timeoutSec: Int = 0,
        val nextDeliveryLabel: String? = null,
        val isRestoredSession: Boolean = false,
        val requestedAtLabel: String = "",
        val serverDebug: String = "",
    ) : TelegramAuthState
    data class WaitPassword(val hint: String) : TelegramAuthState
    data object Ready : TelegramAuthState
    data class Error(val message: String) : TelegramAuthState
}

class TelegramClientManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val exactTimeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    private var client: Client? = null
    private val rawChats = ConcurrentHashMap<Long, TdApi.Chat>()
    private val rawMessages = ConcurrentHashMap<Long, MutableList<TdApi.Message>>()
    private val supergroupCanPost = ConcurrentHashMap<Long, Boolean>()
    private val supergroupMemberCounts = ConcurrentHashMap<Long, Int>()
    private val userNames = ConcurrentHashMap<Long, String>()
    private val botUserIds = ConcurrentHashMap.newKeySet<Long>()
    private val userOnlineMap = ConcurrentHashMap<Long, Boolean>()
    private val requestingUserIds = ConcurrentHashMap.newKeySet<Long>()
    private val chatAvatarPaths = ConcurrentHashMap<Long, String>()
    private val fileIdToChatId = ConcurrentHashMap<Int, Long>()
    private val downloadingFileIds = ConcurrentHashMap.newKeySet<Int>()
    private val loadingOlderSet = ConcurrentHashMap.newKeySet<String>()
    private val historyStartSet = ConcurrentHashMap.newKeySet<String>()
    @Volatile
    private var myUserId: Long = 0L
    private var currentPhone: String = ""
    @Volatile
    private var pendingReset: Boolean = false
    @Volatile
    private var pendingQrAfterReset: Boolean = false
    @Volatile
    private var lastAuthKind: String = ""
    @Volatile
    private var phoneSubmittedThisRun: Boolean = false
    @Volatile
    private var lastRequestedAt: String = ""
    private var resetWatchdogJob: Job? = null

    private val _authState = MutableStateFlow<TelegramAuthState>(TelegramAuthState.Idle)
    val authState: StateFlow<TelegramAuthState> = _authState.asStateFlow()

    private val _connectionLabel = MutableStateFlow("Ожидание сети")
    val connectionLabel: StateFlow<String> = _connectionLabel.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _remoteChats = MutableStateFlow<List<ChatItem>>(emptyList())
    val remoteChats: StateFlow<List<ChatItem>> = _remoteChats.asStateFlow()

    private val _remoteMessages = MutableStateFlow<Map<String, List<MessageItem>>>(emptyMap())
    val remoteMessages: StateFlow<Map<String, List<MessageItem>>> = _remoteMessages.asStateFlow()

    private val _loadingOlderChats = MutableStateFlow<Set<String>>(emptySet())
    val loadingOlderChats: StateFlow<Set<String>> = _loadingOlderChats.asStateFlow()

    private val _historyStartReached = MutableStateFlow<Set<String>>(emptySet())
    val historyStartReached: StateFlow<Set<String>> = _historyStartReached.asStateFlow()

    val hasConfiguredSecrets: Boolean
        get() = resolveApiId() != null && resolveApiHash().isNotBlank()

    private fun resolveApiId(): Int? =
        runCatching { BuildConfig.TELEGRAM_API_ID.trim().toIntOrNull() }.getOrNull()?.takeIf { it > 0 }

    private fun resolveApiHash(): String =
        runCatching { BuildConfig.TELEGRAM_API_HASH.trim() }
            .getOrDefault("")
            .takeIf { it != "MY_TELEGRAM_API_HASH" }
            .orEmpty()

    fun clearError() {
        _errorBanner.value = null
    }

    fun startIfNeeded() {
        val apiId = resolveApiId()
        val apiHash = resolveApiHash()
        if (apiId == null || apiHash.isBlank()) {
            _authState.value = TelegramAuthState.MissingSecrets
            return
        }
        if (client != null) return

        _authState.value = TelegramAuthState.Connecting
        runCatching {
            Client.setLogMessageHandler(0) { _, _ -> }
            client = Client.create(
                { obj -> handleUpdate(obj) },
                { err -> _errorBanner.value = err.message ?: "Ошибка TDLib" },
                { err -> _errorBanner.value = err.message ?: "Критическая ошибка TDLib" },
            )
        }.onFailure { throwable ->
            _authState.value = TelegramAuthState.Error(
                "Не удалось запустить TDLib: ${throwable.localizedMessage ?: "ошибка загрузки"}"
            )
        }
    }

    private fun handleUpdate(obj: TdApi.Object) {
        when (obj) {
            is TdApi.UpdateAuthorizationState -> handleAuthState(obj.authorizationState)
            is TdApi.UpdateConnectionState -> {
                _connectionLabel.value = when (obj.state) {
                    is TdApi.ConnectionStateReady -> "Подключено к Telegram"
                    is TdApi.ConnectionStateConnecting -> "Подключение к серверам…"
                    is TdApi.ConnectionStateConnectingToProxy -> "Подключение через прокси…"
                    is TdApi.ConnectionStateUpdating -> "Обновление…"
                    is TdApi.ConnectionStateWaitingForNetwork -> "Ожидание сети"
                    else -> "Связь…"
                }
            }
            is TdApi.UpdateNewChat -> {
                rawChats[obj.chat.id] = obj.chat
                fetchSupergroupPermissions(obj.chat)
                ensureAvatarDownloaded(obj.chat)
                publishChats()
            }
            is TdApi.UpdateChatPhoto -> {
                rawChats[obj.chatId]?.let {
                    it.photo = obj.photo
                    ensureAvatarDownloaded(it)
                    publishChats()
                }
            }
            is TdApi.UpdateFile -> {
                val file = obj.file ?: return
                val chatId = fileIdToChatId[file.id]
                val local = file.local
                if (chatId != null && local != null && local.isDownloadingCompleted && local.path.isNotBlank()) {
                    downloadingFileIds.remove(file.id)
                    val prev = chatAvatarPaths.put(chatId, local.path)
                    if (prev != local.path) {
                        publishChats()
                    }
                }
            }
            is TdApi.UpdateChatTitle -> {
                rawChats[obj.chatId]?.let {
                    it.title = obj.title
                    publishChats()
                }
            }
            is TdApi.UpdateChatLastMessage -> {
                rawChats[obj.chatId]?.let {
                    it.lastMessage = obj.lastMessage
                    publishChats()
                }
            }
            is TdApi.UpdateChatReadInbox -> {
                rawChats[obj.chatId]?.let {
                    it.unreadCount = obj.unreadCount
                    publishChats()
                }
            }
            is TdApi.UpdateNewMessage -> {
                val msg = obj.message
                val list = rawMessages.getOrPut(msg.chatId) { mutableListOf() }
                synchronized(list) {
                    if (list.none { it.id == msg.id }) {
                        list.add(msg)
                        list.sortWith(compareBy({ it.date }, { it.id }))
                    }
                }
                publishMessages(msg.chatId)
            }
        }
    }

    private fun handleAuthState(state: TdApi.AuthorizationState) {
        when (state) {
            is TdApi.AuthorizationStateWaitTdlibParameters -> {
                lastAuthKind = "wait_params"
                val apiId = resolveApiId() ?: return
                val apiHash = resolveApiHash()
                val dbDir = File(context.filesDir, "tdlib_db").apply { mkdirs() }.absolutePath
                val filesDir = File(context.filesDir, "tdlib_files").apply { mkdirs() }.absolutePath
                val params = TdApi.SetTdlibParameters().apply {
                    useTestDc = false
                    databaseDirectory = dbDir
                    filesDirectory = filesDir
                    databaseEncryptionKey = ByteArray(0)
                    useFileDatabase = true
                    useChatInfoDatabase = true
                    useMessageDatabase = true
                    useSecretChats = false
                    this.apiId = apiId
                    this.apiHash = apiHash
                    systemLanguageCode = "ru"
                    deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}"
                    systemVersion = Build.VERSION.RELEASE ?: "Android"
                    applicationVersion = "3.5"
                }
                client?.send(params) { res ->
                    if (res is TdApi.Error) {
                        _authState.value = TelegramAuthState.Error("Параметры TDLib: ${res.message} [${res.code}]")
                    }
                }
            }
            is TdApi.AuthorizationStateWaitPhoneNumber -> {
                lastAuthKind = "wait_phone"
                _isConnected.value = false
                if (pendingQrAfterReset) {
                    pendingQrAfterReset = false
                    triggerQrRequestInternal()
                } else {
                    _authState.value = TelegramAuthState.WaitPhone
                }
            }
            is TdApi.AuthorizationStateWaitOtherDeviceConfirmation -> {
                lastAuthKind = "wait_qr"
                _isSubmitting.value = false
                _errorBanner.value = null
                _statusMessage.value = "Отсканируй QR или нажми «Открыть в Telegram» → Подтверди вход."
                _authState.value = TelegramAuthState.WaitQr(state.link.orEmpty())
            }
            is TdApi.AuthorizationStateWaitCode -> {
                val info = state.codeInfo
                val (len, channel, rawTypeName) = describeCodeType(info?.type)
                val nextType = info?.nextType
                val nextChannel = when (nextType) {
                    is TdApi.AuthenticationCodeTypeTelegramMessage -> "Telegram"
                    is TdApi.AuthenticationCodeTypeSms -> "SMS"
                    is TdApi.AuthenticationCodeTypeCall -> "звонок"
                    is TdApi.AuthenticationCodeTypeFragment -> "Fragment"
                    is TdApi.AuthenticationCodeTypeMissedCall -> "звонок"
                    is TdApi.AuthenticationCodeTypeSmsWord -> "SMS-слово"
                    is TdApi.AuthenticationCodeTypeSmsPhrase -> "SMS-фраза"
                    null -> null
                    else -> nextType.javaClass.simpleName.removePrefix("AuthenticationCodeType")
                }
                val formattedPhone = info?.phoneNumber?.takeIf { it.isNotBlank() }?.let {
                    if (it.startsWith("+")) it else "+$it"
                } ?: currentPhone
                val isFreshTransition = lastAuthKind != "wait_code"
                val restored = !phoneSubmittedThisRun
                val timeoutVal = info?.timeout ?: 0
                val debugSummary = buildString {
                    append(rawTypeName)
                    append(" (").append(len).append(" цифр)")
                    append(" • next: ").append(nextChannel ?: "нет")
                    if (timeoutVal > 0) append(" • ").append(timeoutVal).append("с")
                }
                lastAuthKind = "wait_code"
                if (isFreshTransition) {
                    _errorBanner.value = null
                    if (restored) {
                        _statusMessage.value = "Восстановлена старая сессия. Если кода нет — войди по QR-коду или сбрось сессию."
                    }
                }
                _authState.value = TelegramAuthState.WaitCode(
                    phone = formattedPhone,
                    codeLength = len,
                    deliveryLabel = channel,
                    timeoutSec = timeoutVal,
                    nextDeliveryLabel = nextChannel,
                    isRestoredSession = restored,
                    requestedAtLabel = lastRequestedAt,
                    serverDebug = debugSummary,
                )
            }
            is TdApi.AuthorizationStateWaitEmailAddress -> {
                _errorBanner.value = "Telegram запросил email для входа (используй вход по QR-коду — он работает без email и SMS)."
                _authState.value = TelegramAuthState.WaitPhone
            }
            is TdApi.AuthorizationStateWaitEmailCode -> {
                _errorBanner.value = "Telegram запросил код на email. Попробуй вход по QR-коду."
                _authState.value = TelegramAuthState.WaitPhone
            }
            is TdApi.AuthorizationStateWaitRegistration -> {
                _errorBanner.value = "Этот номер ещё не зарегистрирован в Telegram."
                _authState.value = TelegramAuthState.WaitPhone
            }
            is TdApi.AuthorizationStateWaitPremiumPurchase -> {
                _errorBanner.value = "Для входа на этот номер Telegram требует Premium. Попробуй вход по QR-коду."
                _authState.value = TelegramAuthState.WaitPhone
            }
            is TdApi.AuthorizationStateWaitPassword -> {
                lastAuthKind = "wait_password"
                _isSubmitting.value = false
                _errorBanner.value = null
                _statusMessage.value = null
                _authState.value = TelegramAuthState.WaitPassword(state.passwordHint.orEmpty())
            }
            is TdApi.AuthorizationStateReady -> {
                lastAuthKind = "ready"
                _isConnected.value = true
                _isSubmitting.value = false
                _authState.value = TelegramAuthState.Ready
                _errorBanner.value = null
                _statusMessage.value = null
                client?.send(TdApi.GetMe()) { res ->
                    if (res is TdApi.User) {
                        myUserId = res.id
                        publishChats()
                    }
                }
                loadChats()
            }
            is TdApi.AuthorizationStateLoggingOut -> {
                lastAuthKind = "logging_out"
                _isConnected.value = false
                _authState.value = TelegramAuthState.Connecting
            }
            is TdApi.AuthorizationStateClosed -> {
                resetWatchdogJob?.cancel()
                lastAuthKind = "closed"
                _isConnected.value = false
                client = null
                myUserId = 0L
                rawChats.clear()
                rawMessages.clear()
                supergroupCanPost.clear()
                supergroupMemberCounts.clear()
                userNames.clear()
                botUserIds.clear()
                userOnlineMap.clear()
                requestingUserIds.clear()
                chatAvatarPaths.clear()
                fileIdToChatId.clear()
                downloadingFileIds.clear()
                loadingOlderSet.clear()
                historyStartSet.clear()
                _loadingOlderChats.value = emptySet()
                _historyStartReached.value = emptySet()
                _remoteChats.value = emptyList()
                _remoteMessages.value = emptyMap()
                if (pendingReset) {
                    pendingReset = false
                    wipeTdlibStorageAndRestart()
                } else {
                    _authState.value = TelegramAuthState.Idle
                }
            }
            else -> Unit
        }
    }

    private fun describeCodeType(type: TdApi.AuthenticationCodeType?): Triple<Int, String, String> = when (type) {
        is TdApi.AuthenticationCodeTypeTelegramMessage ->
            Triple(type.length.coerceIn(4, 6), "в приложение Telegram", "TelegramMessage")
        is TdApi.AuthenticationCodeTypeSms ->
            Triple(type.length.coerceIn(4, 6), "по SMS", "SMS")
        is TdApi.AuthenticationCodeTypeCall ->
            Triple(type.length.coerceIn(4, 6), "голосовым звонком", "Call")
        is TdApi.AuthenticationCodeTypeFragment ->
            Triple(type.length.coerceIn(4, 6), "в Fragment", "Fragment")
        is TdApi.AuthenticationCodeTypeMissedCall ->
            Triple(type.length.coerceIn(4, 6), "последними цифрами звонка", "MissedCall")
        is TdApi.AuthenticationCodeTypeFlashCall ->
            Triple(5, "входящим звонком", "FlashCall")
        is TdApi.AuthenticationCodeTypeFirebaseAndroid ->
            Triple(type.length.coerceIn(4, 6), "через Firebase Push", "FirebaseAndroid")
        is TdApi.AuthenticationCodeTypeSmsWord ->
            Triple(6, "словом по SMS", "SmsWord")
        is TdApi.AuthenticationCodeTypeSmsPhrase ->
            Triple(6, "фразой по SMS", "SmsPhrase")
        null ->
            Triple(6, "в Telegram", "null")
        else ->
            Triple(6, "в Telegram (${type.javaClass.simpleName.removePrefix("AuthenticationCodeType")})", type.javaClass.simpleName.removePrefix("AuthenticationCodeType"))
    }

    private fun wipeTdlibStorageAndRestart() {
        scope.launch {
            delay(200L)
            val dbDeleted = runCatching {
                val dir = File(context.filesDir, "tdlib_db")
                !dir.exists() || dir.deleteRecursively()
            }.getOrDefault(false)
            runCatching {
                val dir = File(context.filesDir, "tdlib_files")
                if (dir.exists()) dir.deleteRecursively()
            }
            currentPhone = ""
            phoneSubmittedThisRun = false
            lastRequestedAt = ""
            _isSubmitting.value = false
            _errorBanner.value = null
            _statusMessage.value = when {
                pendingQrAfterReset -> "Генерируем свежий QR-код…"
                !dbDeleted -> "Не удалось полностью очистить кэш сессии. Попробуй QR-код."
                else -> "Сессия сброшена. Выбери вход по QR-коду или введи номер."
            }
            startIfNeeded()
        }
    }

    fun resetAuthSession(startQrAfter: Boolean = false) {
        _errorBanner.value = null
        _isSubmitting.value = false
        pendingQrAfterReset = startQrAfter
        _statusMessage.value = if (startQrAfter) "Подготавливаем вход по QR-коду…" else "Сбрасываем сессию…"
        val activeClient = client
        if (activeClient == null) {
            pendingReset = false
            wipeTdlibStorageAndRestart()
            return
        }
        pendingReset = true
        _authState.value = TelegramAuthState.Connecting
        resetWatchdogJob?.cancel()
        resetWatchdogJob = scope.launch {
            delay(1800L)
            if (pendingReset) {
                pendingReset = false
                client = null
                wipeTdlibStorageAndRestart()
            }
        }
        activeClient.send(TdApi.Close()) { res ->
            if (res is TdApi.Error && pendingReset) {
                resetWatchdogJob?.cancel()
                pendingReset = false
                wipeTdlibStorageAndRestart()
            }
        }
    }

    fun requestQrAuth() {
        _errorBanner.value = null
        val current = _authState.value
        val activeClient = client
        if (activeClient == null) {
            pendingQrAfterReset = true
            startIfNeeded()
            return
        }
        if (current is TelegramAuthState.WaitPhone) {
            triggerQrRequestInternal()
        } else {
            resetAuthSession(startQrAfter = true)
        }
    }

    private fun triggerQrRequestInternal() {
        val activeClient = client ?: return
        _isSubmitting.value = true
        _statusMessage.value = "Запрашиваем QR-код у Telegram…"
        activeClient.send(TdApi.RequestQrCodeAuthentication(longArrayOf())) { res ->
            _isSubmitting.value = false
            if (res is TdApi.Error) {
                _errorBanner.value = "${humanizeError(res.message)} [${res.code}]"
                _statusMessage.value = null
            } else {
                refreshAuthState()
            }
        }
    }

    fun submitPhone(phone: String) {
        val digits = phone.filter { it.isDigit() }
        if (digits.length < 7) {
            _errorBanner.value = "Введите корректный номер телефона"
            return
        }
        val normalized = "+$digits"
        currentPhone = normalized
        _errorBanner.value = null
        _statusMessage.value = null
        val activeClient = client
        if (activeClient == null) {
            _errorBanner.value = "TDLib ещё не инициализирован. Попробуй переподключиться."
            startIfNeeded()
            return
        }
        _isSubmitting.value = true
        phoneSubmittedThisRun = true
        lastRequestedAt = exactTimeFormat.format(Date())
        val settings = TdApi.PhoneNumberAuthenticationSettings().apply {
            allowFlashCall = false
            allowMissedCall = false
            isCurrentPhoneNumber = false
            hasUnknownPhoneNumber = false
            allowSmsRetrieverApi = false
        }
        activeClient.send(TdApi.SetAuthenticationPhoneNumber(normalized, settings)) { res ->
            _isSubmitting.value = false
            if (res is TdApi.Error) {
                phoneSubmittedThisRun = false
                if (res.message.orEmpty().contains("AUTH_RESTART", ignoreCase = true)) {
                    resetAuthSession()
                } else {
                    _errorBanner.value = "${humanizeError(res.message)} [${res.code}]"
                }
            } else {
                _statusMessage.value = "Запрос принят Telegram в $lastRequestedAt. Если кода нет в «Служебных уведомлениях» — жми «Войти по QR-коду»."
                refreshAuthState()
            }
        }
    }

    fun refreshAuthState() {
        client?.send(TdApi.GetAuthorizationState()) { res ->
            if (res is TdApi.AuthorizationState) {
                handleAuthState(res)
            }
        }
    }

    fun submitCode(code: String) {
        val digits = code.filter { it.isDigit() }
        if (digits.length < 4) {
            _errorBanner.value = "Введите все цифры кода"
            return
        }
        _errorBanner.value = null
        _statusMessage.value = null
        _isSubmitting.value = true
        client?.send(TdApi.CheckAuthenticationCode(digits)) { res ->
            _isSubmitting.value = false
            if (res is TdApi.Error) {
                _errorBanner.value = "${humanizeError(res.message)} [${res.code}]"
            } else {
                refreshAuthState()
            }
        }
    }

    fun resendCode() {
        _errorBanner.value = null
        _statusMessage.value = null
        val activeClient = client
        if (activeClient == null) {
            _errorBanner.value = "Клиент Telegram отключён. Нажми «Сбросить и запросить заново»."
            return
        }
        _isSubmitting.value = true
        activeClient.send(TdApi.ResendAuthenticationCode(TdApi.ResendCodeReasonUserRequest())) { res ->
            _isSubmitting.value = false
            if (res is TdApi.Error) {
                _errorBanner.value = "${humanizeError(res.message)} [${res.code}]"
                if (res.message.orEmpty().contains("SEND_CODE_UNAVAILABLE", ignoreCase = true) ||
                    res.message.orEmpty().contains("RESEND", ignoreCase = true)
                ) {
                    _statusMessage.value = "Telegram не шлёт повторный код для этой сессии — нажми «Войти по QR-коду» ниже!"
                }
            } else {
                lastRequestedAt = exactTimeFormat.format(Date())
                _statusMessage.value = "Повторный код запрошен в $lastRequestedAt. Вводи самое свежее сообщение!"
                refreshAuthState()
            }
        }
    }

    fun changePhoneNumber() {
        resetAuthSession(startQrAfter = false)
    }

    fun submitPassword(password: String) {
        if (password.isEmpty()) {
            _errorBanner.value = "Введите облачный пароль"
            return
        }
        _errorBanner.value = null
        _isSubmitting.value = true
        client?.send(TdApi.CheckAuthenticationPassword(password)) { res ->
            _isSubmitting.value = false
            if (res is TdApi.Error) {
                _errorBanner.value = "${humanizeError(res.message)} [${res.code}]"
            } else {
                refreshAuthState()
            }
        }
    }

    private fun humanizeError(raw: String?): String {
        val msg = raw.orEmpty()
        return when {
            msg.contains("PHONE_CODE_INVALID", ignoreCase = true) ->
                "Неверный или устаревший код. Используй «Войти по QR-коду» — это мгновенный вход без кода."
            msg.contains("PHONE_CODE_EXPIRED", ignoreCase = true) ->
                "Срок действия кода истёк. Нажми «Войти по QR-коду» или «Сбросить и запросить заново»."
            msg.contains("PHONE_NUMBER_INVALID", ignoreCase = true) ->
                "Неверный формат номера. Выбери страну из списка и проверь цифры."
            msg.contains("PHONE_NUMBER_BANNED", ignoreCase = true) ->
                "Этот номер заблокирован в Telegram."
            msg.contains("PASSWORD_HASH_INVALID", ignoreCase = true) ->
                "Неверный облачный пароль 2FA."
            msg.contains("FLOOD_WAIT", ignoreCase = true) ->
                "Слишком много попыток на номер ($msg). Попробуй «Войти по QR-коду»."
            msg.contains("SEND_CODE_UNAVAILABLE", ignoreCase = true) ||
                msg.contains("RESEND", ignoreCase = true) ->
                "Telegram отклонил повторную отправку кода ($msg)."
            msg.contains("AUTH_RESTART", ignoreCase = true) ->
                "Сессия авторизации устарела. Перезапускаем вход…"
            msg.contains("PHONE_CODE_EMPTY", ignoreCase = true) ->
                "Введи цифры кода."
            msg.contains("UPDATE_APP_TO_LOGIN", ignoreCase = true) ->
                "Telegram требует другой способ входа — нажми «Войти по QR-коду»."
            else -> msg.ifBlank { "Ошибка соединения с Telegram" }
        }
    }

    fun loadChats(limit: Int = 40) {
        client?.send(TdApi.LoadChats(TdApi.ChatListMain(), limit)) {
            client?.send(TdApi.GetChats(TdApi.ChatListMain(), limit)) { res ->
                if (res is TdApi.Chats) {
                    res.chatIds.forEach { chatId ->
                        client?.send(TdApi.GetChat(chatId)) { chatRes ->
                            if (chatRes is TdApi.Chat) {
                                rawChats[chatRes.id] = chatRes
                                fetchSupergroupPermissions(chatRes)
                                ensureAvatarDownloaded(chatRes)
                                publishChats()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun fetchSupergroupPermissions(chat: TdApi.Chat) {
        when (val t = chat.type) {
            is TdApi.ChatTypeSupergroup -> {
                client?.send(TdApi.GetSupergroup(t.supergroupId)) { res ->
                    if (res is TdApi.Supergroup) {
                        val status = res.status
                        val canPost = when {
                            status is TdApi.ChatMemberStatusCreator -> true
                            status is TdApi.ChatMemberStatusAdministrator ->
                                if (res.isChannel) status.rights?.canPostMessages == true else true
                            res.isChannel -> false
                            else -> chat.permissions?.canSendBasicMessages ?: true
                        }
                        val prevPost = supergroupCanPost.put(t.supergroupId, canPost)
                        val prevCount = supergroupMemberCounts.put(t.supergroupId, res.memberCount)
                        if (prevPost != canPost || prevCount != res.memberCount) {
                            publishChats()
                        }
                    }
                }
            }
            is TdApi.ChatTypePrivate -> ensureUserLoaded(t.userId, refreshChats = true)
            else -> Unit
        }
    }

    private fun ensureUserLoaded(userId: Long, refreshChats: Boolean = false, refreshChatId: Long? = null) {
        if (userId <= 0L || userNames.containsKey(userId)) return
        if (!requestingUserIds.add(userId)) return
        client?.send(TdApi.GetUser(userId)) { res ->
            requestingUserIds.remove(userId)
            if (res is TdApi.User) {
                val full = listOf(res.firstName, res.lastName)
                    .filter { !it.isNullOrBlank() }
                    .joinToString(" ")
                    .trim()
                if (full.isNotBlank()) userNames[userId] = full
                if (res.type is TdApi.UserTypeBot) botUserIds.add(userId)
                userOnlineMap[userId] = res.status is TdApi.UserStatusOnline
                if (refreshChats) publishChats()
                if (refreshChatId != null) publishMessages(refreshChatId)
            }
        }
    }

    private fun canSendInChat(chat: TdApi.Chat): Boolean = when (val t = chat.type) {
        is TdApi.ChatTypeSupergroup -> {
            if (t.isChannel) supergroupCanPost[t.supergroupId] ?: false
            else supergroupCanPost[t.supergroupId] ?: (chat.permissions?.canSendBasicMessages ?: true)
        }
        is TdApi.ChatTypeBasicGroup -> chat.permissions?.canSendBasicMessages ?: true
        else -> true
    }

    private fun ensureAvatarDownloaded(chat: TdApi.Chat) {
        val small = chat.photo?.small ?: return
        fileIdToChatId[small.id] = chat.id
        val local = small.local
        if (local != null && local.isDownloadingCompleted && local.path.isNotBlank()) {
            chatAvatarPaths[chat.id] = local.path
            return
        }
        if (local != null && local.canBeDownloaded && downloadingFileIds.add(small.id)) {
            client?.send(TdApi.DownloadFile(small.id, 4, 0L, 0L, false)) { res ->
                if (res is TdApi.File) {
                    val loc = res.local
                    if (loc != null && loc.isDownloadingCompleted && loc.path.isNotBlank()) {
                        downloadingFileIds.remove(small.id)
                        val prev = chatAvatarPaths.put(chat.id, loc.path)
                        if (prev != loc.path) {
                            publishChats()
                        }
                    }
                } else {
                    downloadingFileIds.remove(small.id)
                }
            }
        }
    }

    fun loadHistory(chatIdKey: String, limit: Int = 50) {
        val chatId = chatIdKey.removePrefix("tg_").toLongOrNull() ?: return
        rawChats[chatId]?.let {
            fetchSupergroupPermissions(it)
            ensureAvatarDownloaded(it)
        }
        client?.send(TdApi.GetChatHistory(chatId, 0, 0, limit, false)) { res ->
            if (res is TdApi.Messages) {
                val list = rawMessages.getOrPut(chatId) { mutableListOf() }
                var count = 0
                synchronized(list) {
                    res.messages.forEach { msg ->
                        if (list.none { it.id == msg.id }) {
                            list.add(msg)
                        }
                    }
                    list.sortWith(compareBy({ it.date }, { it.id }))
                    count = list.size
                }
                publishMessages(chatId)
                // TDLib often returns only the cached last message on the first call
                if (count in 1 until 25 && !historyStartSet.contains(chatIdKey)) {
                    loadOlderMessages(chatIdKey, limit)
                }
            }
        }
    }

    fun loadOlderMessages(chatIdKey: String, limit: Int = 50) {
        val chatId = chatIdKey.removePrefix("tg_").toLongOrNull() ?: return
        if (historyStartSet.contains(chatIdKey)) return
        if (!loadingOlderSet.add(chatIdKey)) return
        _loadingOlderChats.value = loadingOlderSet.toSet()

        val list = rawMessages.getOrPut(chatId) { mutableListOf() }
        val oldestId = synchronized(list) { list.firstOrNull()?.id ?: 0L }
        client?.send(TdApi.GetChatHistory(chatId, oldestId, 0, limit, false)) { res ->
            loadingOlderSet.remove(chatIdKey)
            _loadingOlderChats.value = loadingOlderSet.toSet()
            if (res is TdApi.Messages) {
                if (res.messages.isEmpty()) {
                    historyStartSet.add(chatIdKey)
                    _historyStartReached.value = historyStartSet.toSet()
                    return@send
                }
                var addedCount = 0
                synchronized(list) {
                    res.messages.forEach { msg ->
                        if (list.none { it.id == msg.id }) {
                            list.add(msg)
                            addedCount += 1
                        }
                    }
                    list.sortWith(compareBy({ it.date }, { it.id }))
                }
                publishMessages(chatId)
                if (addedCount == 0) {
                    historyStartSet.add(chatIdKey)
                    _historyStartReached.value = historyStartSet.toSet()
                }
            }
        }
    }

    fun sendTextMessage(chatIdKey: String, text: String) {
        val chatId = chatIdKey.removePrefix("tg_").toLongOrNull() ?: return
        val chat = rawChats[chatId]
        if (chat != null && !canSendInChat(chat)) {
            _errorBanner.value = "В этом канале нельзя отправлять сообщения"
            return
        }
        val formatted = TdApi.FormattedText(text, emptyArray())
        val content = TdApi.InputMessageText(formatted, null, true)
        client?.send(TdApi.SendMessage(chatId, null, null, null, null, content)) { res ->
            if (res is TdApi.Error) {
                _errorBanner.value = "Ошибка отправки: ${res.message}"
            }
        }
    }

    fun setChatMuted(chatIdKey: String, muted: Boolean) {
        val chatId = chatIdKey.removePrefix("tg_").toLongOrNull() ?: return
        val chat = rawChats[chatId] ?: return
        val current = chat.notificationSettings ?: TdApi.ChatNotificationSettings()
        current.useDefaultMuteFor = false
        current.muteFor = if (muted) Int.MAX_VALUE else 0
        chat.notificationSettings = current
        publishChats()
        client?.send(TdApi.SetChatNotificationSettings(chatId, current)) { res ->
            if (res is TdApi.Error) {
                _errorBanner.value = "Не удалось изменить уведомления: ${res.message}"
            }
        }
    }

    fun markChatRead(chatIdKey: String) {
        val chatId = chatIdKey.removePrefix("tg_").toLongOrNull() ?: return
        val lastId = rawChats[chatId]?.lastMessage?.id ?: return
        if (lastId == 0L) return
        client?.send(TdApi.ViewMessages(chatId, longArrayOf(lastId), null, true)) { }
    }

    fun logOut() {
        client?.send(TdApi.LogOut()) { }
    }

    private fun publishChats() {
        scope.launch {
            val mapped = rawChats.values
                .sortedByDescending { it.lastMessage?.date ?: 0 }
                .map { it.toDomain() }
            _remoteChats.value = mapped
        }
    }

    private fun publishMessages(chatId: Long) {
        val key = "tg_$chatId"
        val chatTitle = rawChats[chatId]?.title ?: "Telegram"
        val list = rawMessages[chatId]?.let { synchronized(it) { it.toList() } }.orEmpty()
        list.forEach { msg ->
            val sender = msg.senderId
            if (sender is TdApi.MessageSenderUser && !msg.isOutgoing) {
                ensureUserLoaded(sender.userId, refreshChats = false, refreshChatId = chatId)
            }
        }
        val mapped = list.map { it.toDomain(key, chatTitle) }
        _remoteMessages.update { prev -> prev + (key to mapped) }
    }

    private fun TdApi.Chat.toDomain(): ChatItem {
        val t = type
        val domainType = when {
            t is TdApi.ChatTypeSupergroup -> if (t.isChannel) ChatType.CHANNEL else ChatType.GROUP
            t is TdApi.ChatTypeBasicGroup -> ChatType.GROUP
            t is TdApi.ChatTypePrivate && myUserId != 0L && t.userId == myUserId -> ChatType.SAVED
            t is TdApi.ChatTypePrivate && botUserIds.contains(t.userId) -> ChatType.BOT
            else -> ChatType.PERSONAL
        }
        val memberCount = if (t is TdApi.ChatTypeSupergroup) supergroupMemberCounts[t.supergroupId] else null
        val online = t is TdApi.ChatTypePrivate && userOnlineMap[t.userId] == true && domainType == ChatType.PERSONAL
        val formattedMembers = memberCount?.takeIf { it > 0 }?.let { formatMemberCount(it, domainType == ChatType.CHANNEL) }
        val lastText = extractText(lastMessage?.content)
        val ts = (lastMessage?.date?.toLong() ?: 0L) * 1000L
        val timeLabel = if (ts > 0) timeFormat.format(Date(ts)) else ""
        val displayTitle = if (domainType == ChatType.SAVED) "Избранное" else title
        val initials = displayTitle.trim().split(" ").filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "TG" }
        return ChatItem(
            id = "tg_$id",
            title = displayTitle,
            subtitle = when {
                domainType == ChatType.SAVED -> "Сохранённые сообщения"
                domainType == ChatType.BOT -> "Бот Telegram"
                formattedMembers != null -> formattedMembers
                domainType == ChatType.CHANNEL -> "Канал Telegram"
                domainType == ChatType.GROUP -> "Группа Telegram"
                online -> "в сети"
                else -> "был(а) недавно"
            },
            type = domainType,
            avatarInitials = initials,
            avatarHueIndex = (id.hashCode() and 0x7fffffff) % 6,
            lastMessage = lastText,
            lastMessageTime = timeLabel,
            lastMessageTimestamp = ts,
            unreadCount = unreadCount,
            isPinned = false,
            isMuted = (notificationSettings?.muteFor ?: 0) > 0,
            isArchived = false,
            isOnline = online,
            isVerified = false,
            membersCount = formattedMembers,
            lastMessageOutgoing = lastMessage?.isOutgoing ?: false,
            lastMessageRead = lastMessage?.let { it.isOutgoing && it.id <= lastReadOutboxMessageId } ?: false,
            canSendMessages = canSendInChat(this),
            avatarPath = chatAvatarPaths[id],
        )
    }

    private fun formatMemberCount(count: Int, isChannel: Boolean): String {
        val grouped = "%,d".format(Locale.US, count).replace(',', ' ')
        return if (isChannel) "$grouped подписчиков" else "$grouped участников"
    }

    private fun resolveSenderName(sender: TdApi.MessageSender?, fallback: String): String = when (sender) {
        is TdApi.MessageSenderUser -> userNames[sender.userId] ?: fallback
        is TdApi.MessageSenderChat -> rawChats[sender.chatId]?.title ?: fallback
        else -> fallback
    }

    private fun TdApi.Message.toDomain(chatKey: String, chatTitle: String): MessageItem {
        val ts = date.toLong() * 1000L
        val msgSender = if (isOutgoing) "Вы" else resolveSenderName(senderId, chatTitle)
        val c = content
        val kind = when (c) {
            is TdApi.MessageVoiceNote -> MessageKind.VOICE
            is TdApi.MessageSticker -> MessageKind.STICKER
            is TdApi.MessageDocument -> MessageKind.FILE
            is TdApi.MessagePhoto -> MessageKind.PHOTO_CARD
            else -> MessageKind.TEXT
        }
        val voiceSec = (c as? TdApi.MessageVoiceNote)?.voiceNote?.duration ?: 0
        val attachTitle = when (c) {
            is TdApi.MessageDocument -> c.document.fileName.ifBlank { "Документ" }
            is TdApi.MessagePhoto -> "Фотография"
            else -> null
        }
        val attachMeta = when (c) {
            is TdApi.MessageDocument -> {
                val kb = (c.document.document?.size ?: 0L) / 1024L
                if (kb >= 1024L) "${kb / 1024L}.${(kb % 1024L) / 100L} МБ" else if (kb > 0) "$kb КБ" else c.document.mimeType.orEmpty()
            }
            is TdApi.MessagePhoto -> c.photo?.sizes?.lastOrNull()?.let { "${it.width}×${it.height}" }
            else -> null
        }
        return MessageItem(
            id = id,
            chatId = chatKey,
            senderName = msgSender,
            text = extractText(c),
            timeLabel = timeFormat.format(Date(ts)),
            timestamp = ts,
            isOutgoing = isOutgoing,
            isRead = true,
            isEdited = editDate > 0,
            kind = kind,
            voiceDurationSec = voiceSec,
            attachmentTitle = attachTitle,
            attachmentMeta = attachMeta,
        )
    }

    private fun extractText(content: TdApi.MessageContent?): String = when (content) {
        is TdApi.MessageText -> content.text.text
        is TdApi.MessagePhoto -> content.caption?.text?.takeIf { it.isNotBlank() } ?: "Фотография"
        is TdApi.MessageVideo -> content.caption?.text?.takeIf { it.isNotBlank() } ?: "Видео"
        is TdApi.MessageVoiceNote -> "Голосовое сообщение"
        is TdApi.MessageDocument -> content.document.fileName.ifBlank { "Документ" }
        is TdApi.MessageSticker -> content.sticker.emoji.ifBlank { "✨" }
        is TdApi.MessageAudio -> content.audio.title.ifBlank { "Аудио" }
        is TdApi.MessageAnimation -> "GIF"
        null -> ""
        else -> "Сообщение"
    }
}
