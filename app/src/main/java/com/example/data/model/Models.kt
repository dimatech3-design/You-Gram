package com.example.data.model

enum class ThemeMode(val label: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная"),
}

enum class ColorPalettePreset(
    val id: String,
    val title: String,
    val subtitle: String,
) {
    VANILLA("vanilla", "Ваниль", "Тёплый крем и карамель"),
    AZURE("azure", "Азур You", "Фирменный небесный"),
    SAPPHIRE("sapphire", "Сапфир", "Глубокий индиго"),
    MINT("mint", "Мята", "Свежий изумруд"),
    SUNSET("sunset", "Закат", "Тёплый коралл"),
    LAVENDER("lavender", "Лаванда", "Мягкий ирис"),
    GRAPHITE("graphite", "Графит", "Минимал моно"),
    NEON("neon", "Неон", "Кибер бирюза"),
    SAKURA("sakura", "Сакура", "Нежный розовый"),
}

enum class BubbleStyle(val label: String) {
    CLASSIC_M3("Классика M3"),
    GRADIENT("Градиент"),
    OUTLINED("Контурный"),
    GLASS("Стекло"),
}

enum class ChatWallpaper(val label: String) {
    VANILLA_CREAM("Ванильный крем"),
    CLEAN("Чистый тон"),
    AURORA("Аврора"),
    BREEZE("Бриз M3"),
    OCEAN_GRADIENT("Океан"),
    SUNSET_GRADIENT("Закат"),
    DUSK_MESH("Сумерки"),
}

enum class BottomBarStyle(val label: String, val description: String) {
    FLOATING_PILL("Скруглённая пилюля", "Плавная капсула с пружинной анимацией"),
    STANDARD_M3("Стандарт M3", "Классическая панель во всю ширину"),
    COMPACT_ICONS("Только иконки", "Узкая скруглённая капсула без подписей"),
}

enum class TopBarStyle(val label: String, val description: String) {
    WITH_FOLDERS("С папками", "Классическая шапка с вкладками ниже"),
    SEARCH_PILL("Поиск в шапке", "Встроенная строка поиска M3 сверху"),
    COMPACT("Компактная", "Тонкая панель с быстрыми иконками"),
}

enum class FolderTabsStyle(val label: String) {
    PILLS("Пилюли"),
    INDICATOR("Линия"),
    COUNTERS("Со счётчиками"),
}

enum class ComposerStyle(val label: String) {
    FLOATING_CAPSULE("Капсула M3"),
    FLAT_BAR("Классическая"),
}

enum class AvatarShape(val label: String) {
    CIRCLE("Круг"),
    SQUIRCLE("Сквиркл"),
    ROUNDED("Скруглённый"),
}

enum class ChatFolder(val id: String, val label: String) {
    ALL("all", "Все"),
    PERSONAL("personal", "Личные"),
    GROUPS("groups", "Группы"),
    CHANNELS("channels", "Каналы"),
    BOTS("bots", "Боты"),
    ARCHIVE("archive", "Архив"),
}

enum class ChatType {
    PERSONAL,
    GROUP,
    CHANNEL,
    BOT,
    SAVED,
}

enum class MessageKind {
    TEXT,
    VOICE,
    POLL,
    PHOTO_CARD,
    LOCATION,
    FILE,
    STICKER,
}

enum class MainDestination(val label: String) {
    CHATS("Чаты"),
    CALLS("Звонки"),
    MUSIC("Музыка"),
    SETTINGS("Настройки"),
    PROFILE("Профиль"),
}

enum class YouGramSettingsTab(val label: String) {
    ANONYMITY("Анонимность"),
    INTERFACE("Интерфейс"),
    PLUGINS("Плагины"),
    VISUAL("Визуал"),
}

data class YouGramPlugin(
    val id: String,
    val title: String,
    val author: String,
    val version: String,
    val description: String,
    val category: String,
    val badge: String,
)

val PLUGIN_STORE: List<YouGramPlugin> = listOf(
    YouGramPlugin(
        id = "char_counter",
        title = "Счётчик символов",
        author = "You Gram Team",
        version = "1.2",
        description = "Показывает количество символов в поле ввода при наборе сообщения.",
        category = "Ввод",
        badge = "🔢",
    ),
    YouGramPlugin(
        id = "quick_quote_btn",
        title = "Быстрая цитата",
        author = "Vanilla Labs",
        version = "1.0",
        description = "Добавляет кнопку быстрой вставки цитаты в панель форматирования.",
        category = "Ввод",
        badge = "❝",
    ),
    YouGramPlugin(
        id = "warm_vignette",
        title = "Тёплая виньетка",
        author = "Design Kit",
        version = "1.1",
        description = "Добавляет мягкое атмосферное затемнение по краям переписки.",
        category = "Вид",
        badge = "🌅",
    ),
    YouGramPlugin(
        id = "ghost_stories_guard",
        title = "Тихие сторис",
        author = "Privacy Mod",
        version = "2.0",
        description = "Блокирует отправку локальной отметки о просмотре историй.",
        category = "Приватность",
        badge = "👻",
    ),
    YouGramPlugin(
        id = "compact_header",
        title = "Компактная шапка",
        author = "You Gram Team",
        version = "1.0",
        description = "Уменьшает отступы шапки в чатах для большего пространства сообщений.",
        category = "Вид",
        badge = "📐",
    ),
    YouGramPlugin(
        id = "double_confirm_delete",
        title = "Защита от очистки",
        author = "SafeChat",
        version = "1.3",
        description = "Выделяет удалённые Anti-Delete сообщения ярким бейджем в чате.",
        category = "Утилиты",
        badge = "🛡️",
    ),
)

data class VisualGift(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
)

val VISUAL_GIFTS: List<VisualGift> = listOf(
    VisualGift("bear", "🧸", "Плюшевый мишка", "Локальный сувенир"),
    VisualGift("rose", "🌹", "Золотая роза", "Коллекционный"),
    VisualGift("crystal", "💎", "Кристалл", "Редкий стиль"),
    VisualGift("crown", "👑", "Корона", "Премиум-вид"),
    VisualGift("rocket", "🚀", "Ракета", "Космос"),
    VisualGift("cake", "🎂", "Ванильный торт", "Лимитированный"),
    VisualGift("trophy", "🏆", "Кубок", "Легендарный"),
    VisualGift("music", "🎵", "Винил", "Мелодия"),
)

val VISUAL_PREMIUM_EMOJIS = listOf("⭐", "💎", "👑", "🦋", "🔥", "✨")

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val category: String,
    val durationSec: Int,
    val coverHueIndex: Int,
    val localUri: String? = null,
)

val MUSIC_CATALOG: List<MusicTrack> = listOf(
    MusicTrack("track_vanilla_rain", "Vanilla Rain", "Mellow Dusk", "Lo-Fi", 194, 0),
    MusicTrack("track_late_coffee", "Late Night Coffee", "Espresso Trio", "Вечер", 218, 2),
    MusicTrack("track_warm_vinyl", "Warm Vinyl Drift", "Analog Room", "Чилл", 176, 5),
    MusicTrack("track_midnight_code", "Midnight Compose", "Focus Tape", "Фокус", 242, 4),
    MusicTrack("track_amber_waves", "Amber Waves", "Soft Horizon", "Lo-Fi", 205, 1),
    MusicTrack("track_velvet_echo", "Velvet Echo", "Nora & Keys", "Вечер", 189, 3),
    MusicTrack("track_city_lights", "Quiet City Lights", "Subway Calm", "Фокус", 231, 4),
    MusicTrack("track_crema_soul", "Crema & Soul", "Studio Nine", "Чилл", 164, 0),
)

data class YouTgSettings(
    // Theme & Appearance
    val themeMode: ThemeMode = ThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val amoledBlack: Boolean = false,
    val palette: ColorPalettePreset = ColorPalettePreset.VANILLA,
    val bubbleStyle: BubbleStyle = BubbleStyle.CLASSIC_M3,
    val bubbleRadiusDp: Float = 22f,
    val wallpaper: ChatWallpaper = ChatWallpaper.VANILLA_CREAM,
    val fontSizeSp: Float = 15f,
    val avatarShape: AvatarShape = AvatarShape.SQUIRCLE,
    val compactChatList: Boolean = false,
    val showAvatarsInGroups: Boolean = true,
    val liquidGlassEnabled: Boolean = false,
    val glassIntensity: Float = 0.72f,

    // Panels ("Панельки")
    val bottomBarStyle: BottomBarStyle = BottomBarStyle.FLOATING_PILL,
    val topBarStyle: TopBarStyle = TopBarStyle.WITH_FOLDERS,
    val folderTabsStyle: FolderTabsStyle = FolderTabsStyle.PILLS,
    val composerStyle: ComposerStyle = ComposerStyle.FLOATING_CAPSULE,
    val showQuickPanel: Boolean = true,
    val showFormattingBar: Boolean = true,
    val showQuickReplies: Boolean = false,
    val showBottomLabels: Boolean = true,
    val showStoriesRow: Boolean = true,

    // Client Features & Mods ("Функции")
    val ghostModeEnabled: Boolean = false,
    val ghostNoReadReceipts: Boolean = true,
    val ghostHideTyping: Boolean = true,
    val ghostHideOnline: Boolean = true,
    val ghostHideStories: Boolean = true,
    val ghostQuietReactions: Boolean = false,
    val hideMessagePreview: Boolean = false,
    val antiDeleteEnabled: Boolean = true,
    val showEditHistory: Boolean = true,
    val smoothAnimations: Boolean = true,
    val hidePhoneNumber: Boolean = true,
    val confirmCalls: Boolean = false,
    val doubleTapReaction: String = "❤️",
    val sendWithEnter: Boolean = false,
    val roundedVideoNotes: Boolean = true,
    val autoDownloadMedia: Boolean = true,
    val translatorEnabled: Boolean = true,

    // Plugins (installed & enabled IDs persisted as CSV)
    val installedPluginsCsv: String = "",
    val enabledPluginsCsv: String = "",

    // Local-only visual cosmetics (visible ONLY to current user)
    val visualPremiumEnabled: Boolean = false,
    val visualPremiumEmoji: String = "⭐",
    val visualGiftsCsv: String = "",

    // Standard Telegram Settings & Profile
    val profileName: String = "You Gram",
    val profileUsername: String = "@yougram_user",
    val profileBio: String = "Material Design 3 · You Gram",
    val profileAvatarPath: String = "",
    val recentTrackIdsCsv: String = "track_vanilla_rain,track_late_coffee,track_warm_vinyl",
    val likedTrackIdsCsv: String = "track_vanilla_rain",
    val notificationsEnabled: Boolean = true,
    val notificationSound: Boolean = true,
    val notificationVibration: Boolean = true,
    val lastSeenPrivacy: String = "Никто",
    val languageCode: String = "Русский",
    val cacheSizeMb: Int = 42,
) {
    fun installedPluginsSet(): Set<String> =
        installedPluginsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun enabledPluginsSet(): Set<String> =
        enabledPluginsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun isPluginActive(id: String): Boolean =
        id in installedPluginsSet() && id in enabledPluginsSet()

    fun visualGiftsSet(): Set<String> =
        visualGiftsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    fun recentTrackIdsList(): List<String> =
        recentTrackIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    fun likedTrackIdsSet(): Set<String> =
        likedTrackIdsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
}

data class ChatItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: ChatType,
    val avatarInitials: String,
    val avatarHueIndex: Int,
    val lastMessage: String,
    val lastMessageTime: String,
    val lastMessageTimestamp: Long,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isArchived: Boolean = false,
    val isOnline: Boolean = false,
    val isVerified: Boolean = false,
    val membersCount: String? = null,
    val draft: String = "",
    val lastMessageOutgoing: Boolean = false,
    val lastMessageRead: Boolean = true,
    val pinnedMessageText: String? = null,
    val hasStory: Boolean = false,
    val storySeen: Boolean = false,
    val canSendMessages: Boolean = true,
    val avatarPath: String? = null,
)

data class MessageItem(
    val id: Long = 0,
    val chatId: String,
    val senderName: String,
    val text: String,
    val timeLabel: String,
    val timestamp: Long,
    val isOutgoing: Boolean,
    val isRead: Boolean = true,
    val isEdited: Boolean = false,
    val editHistory: String? = null,
    val isDeletedAntiDelete: Boolean = false,
    val isScheduled: Boolean = false,
    val scheduledLabel: String? = null,
    val replyToText: String? = null,
    val replyToSender: String? = null,
    val reactionsCsv: String = "",
    val kind: MessageKind = MessageKind.TEXT,
    val voiceDurationSec: Int = 0,
    val attachmentTitle: String? = null,
    val attachmentMeta: String? = null,
    val forwardedFrom: String? = null,
) {
    fun reactionsMap(): Map<String, Int> {
        if (reactionsCsv.isBlank()) return emptyMap()
        return reactionsCsv.split(",")
            .mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val count = parts[1].toIntOrNull() ?: return@mapNotNull null
                    if (count > 0) parts[0] to count else null
                } else null
            }
            .toMap()
    }
}

data class CallRecord(
    val id: Long = 0,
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

fun mapToReactionsCsv(map: Map<String, Int>): String {
    return map.entries.filter { it.value > 0 }.joinToString(",") { "${it.key}:${it.value}" }
}
