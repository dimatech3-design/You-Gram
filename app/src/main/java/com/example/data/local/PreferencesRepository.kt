package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AvatarShape
import com.example.data.model.BottomBarStyle
import com.example.data.model.BubbleStyle
import com.example.data.model.ChatWallpaper
import com.example.data.model.ColorPalettePreset
import com.example.data.model.ComposerStyle
import com.example.data.model.FolderTabsStyle
import com.example.data.model.ThemeMode
import com.example.data.model.TopBarStyle
import com.example.data.model.YouTgSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "you_tg_settings")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val VANILLA_THEME_V1 = booleanPreferencesKey("vanilla_dark_v2")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val AMOLED_BLACK = booleanPreferencesKey("amoled_black")
        val PALETTE = stringPreferencesKey("palette")
        val BUBBLE_STYLE = stringPreferencesKey("bubble_style")
        val BUBBLE_RADIUS = floatPreferencesKey("bubble_radius")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val AVATAR_SHAPE = stringPreferencesKey("avatar_shape")
        val COMPACT_CHAT_LIST = booleanPreferencesKey("compact_chat_list")
        val SHOW_AVATARS_GROUPS = booleanPreferencesKey("show_avatars_groups")
        val LIQUID_GLASS_ENABLED = booleanPreferencesKey("liquid_glass_enabled")
        val GLASS_INTENSITY = floatPreferencesKey("glass_intensity")

        val BOTTOM_BAR_STYLE = stringPreferencesKey("bottom_bar_style")
        val TOP_BAR_STYLE = stringPreferencesKey("top_bar_style")
        val FOLDER_TABS_STYLE = stringPreferencesKey("folder_tabs_style")
        val COMPOSER_STYLE = stringPreferencesKey("composer_style")
        val SHOW_QUICK_PANEL = booleanPreferencesKey("show_quick_panel")
        val SHOW_FORMATTING_BAR = booleanPreferencesKey("show_formatting_bar")
        val SHOW_QUICK_REPLIES = booleanPreferencesKey("show_quick_replies")
        val SHOW_BOTTOM_LABELS = booleanPreferencesKey("show_bottom_labels")
        val SHOW_STORIES_ROW = booleanPreferencesKey("show_stories_row")

        val GHOST_MODE = booleanPreferencesKey("ghost_mode")
        val GHOST_NO_READ = booleanPreferencesKey("ghost_no_read")
        val GHOST_HIDE_TYPING = booleanPreferencesKey("ghost_hide_typing")
        val GHOST_HIDE_ONLINE = booleanPreferencesKey("ghost_hide_online")
        val GHOST_HIDE_STORIES = booleanPreferencesKey("ghost_hide_stories")
        val GHOST_QUIET_REACTIONS = booleanPreferencesKey("ghost_quiet_reactions")
        val HIDE_MESSAGE_PREVIEW = booleanPreferencesKey("hide_message_preview")
        val ANTI_DELETE = booleanPreferencesKey("anti_delete")
        val SHOW_EDIT_HISTORY = booleanPreferencesKey("show_edit_history")
        val SMOOTH_ANIMATIONS = booleanPreferencesKey("smooth_animations")
        val HIDE_PHONE = booleanPreferencesKey("hide_phone")
        val CONFIRM_CALLS = booleanPreferencesKey("confirm_calls")
        val DOUBLE_TAP_REACTION = stringPreferencesKey("double_tap_reaction")
        val SEND_WITH_ENTER = booleanPreferencesKey("send_with_enter")
        val ROUNDED_VIDEO_NOTES = booleanPreferencesKey("rounded_video_notes")
        val AUTO_DOWNLOAD = booleanPreferencesKey("auto_download")
        val TRANSLATOR = booleanPreferencesKey("translator")

        val INSTALLED_PLUGINS = stringPreferencesKey("installed_plugins_csv")
        val ENABLED_PLUGINS = stringPreferencesKey("enabled_plugins_csv")
        val VISUAL_PREMIUM = booleanPreferencesKey("visual_premium_enabled")
        val VISUAL_PREMIUM_EMOJI = stringPreferencesKey("visual_premium_emoji")
        val VISUAL_GIFTS = stringPreferencesKey("visual_gifts_csv")

        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_USERNAME = stringPreferencesKey("profile_username")
        val PROFILE_BIO = stringPreferencesKey("profile_bio")
        val PROFILE_AVATAR_PATH = stringPreferencesKey("profile_avatar_path")
        val RECENT_TRACKS_CSV = stringPreferencesKey("recent_tracks_csv")
        val LIKED_TRACKS_CSV = stringPreferencesKey("liked_tracks_csv")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIFICATION_SOUND = booleanPreferencesKey("notification_sound")
        val NOTIFICATION_VIBRATION = booleanPreferencesKey("notification_vibration")
        val LAST_SEEN_PRIVACY = stringPreferencesKey("last_seen_privacy")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val CACHE_SIZE_MB = intPreferencesKey("cache_size_mb")
    }

    val settingsFlow: Flow<YouTgSettings> = context.settingsDataStore.data.map { prefs ->
        val vanillaApplied = prefs[Keys.VANILLA_THEME_V1] ?: false
        YouTgSettings(
            themeMode = if (vanillaApplied) {
                prefs[Keys.THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.DARK
            } else ThemeMode.DARK,
            dynamicColor = if (vanillaApplied) prefs[Keys.DYNAMIC_COLOR] ?: false else false,
            amoledBlack = if (vanillaApplied) prefs[Keys.AMOLED_BLACK] ?: false else false,
            palette = if (vanillaApplied) {
                prefs[Keys.PALETTE]?.let { runCatching { ColorPalettePreset.valueOf(it) }.getOrNull() } ?: ColorPalettePreset.VANILLA
            } else ColorPalettePreset.VANILLA,
            bubbleStyle = prefs[Keys.BUBBLE_STYLE]?.let { runCatching { BubbleStyle.valueOf(it) }.getOrNull() } ?: BubbleStyle.CLASSIC_M3,
            bubbleRadiusDp = if (vanillaApplied) prefs[Keys.BUBBLE_RADIUS] ?: 22f else 22f,
            wallpaper = if (vanillaApplied) {
                prefs[Keys.WALLPAPER]?.let { runCatching { ChatWallpaper.valueOf(it) }.getOrNull() } ?: ChatWallpaper.VANILLA_CREAM
            } else ChatWallpaper.VANILLA_CREAM,
            fontSizeSp = prefs[Keys.FONT_SIZE] ?: 15f,
            avatarShape = if (vanillaApplied) {
                prefs[Keys.AVATAR_SHAPE]?.let { runCatching { AvatarShape.valueOf(it) }.getOrNull() } ?: AvatarShape.SQUIRCLE
            } else AvatarShape.SQUIRCLE,
            compactChatList = prefs[Keys.COMPACT_CHAT_LIST] ?: false,
            showAvatarsInGroups = prefs[Keys.SHOW_AVATARS_GROUPS] ?: true,
            liquidGlassEnabled = prefs[Keys.LIQUID_GLASS_ENABLED] ?: false,
            glassIntensity = prefs[Keys.GLASS_INTENSITY] ?: 0.72f,

            bottomBarStyle = prefs[Keys.BOTTOM_BAR_STYLE]?.let { runCatching { BottomBarStyle.valueOf(it) }.getOrNull() } ?: BottomBarStyle.FLOATING_PILL,
            topBarStyle = prefs[Keys.TOP_BAR_STYLE]?.let { runCatching { TopBarStyle.valueOf(it) }.getOrNull() } ?: TopBarStyle.WITH_FOLDERS,
            folderTabsStyle = prefs[Keys.FOLDER_TABS_STYLE]?.let { runCatching { FolderTabsStyle.valueOf(it) }.getOrNull() } ?: FolderTabsStyle.PILLS,
            composerStyle = prefs[Keys.COMPOSER_STYLE]?.let { runCatching { ComposerStyle.valueOf(it) }.getOrNull() } ?: ComposerStyle.FLOATING_CAPSULE,
            showQuickPanel = prefs[Keys.SHOW_QUICK_PANEL] ?: true,
            showFormattingBar = prefs[Keys.SHOW_FORMATTING_BAR] ?: true,
            showQuickReplies = prefs[Keys.SHOW_QUICK_REPLIES] ?: false,
            showBottomLabels = prefs[Keys.SHOW_BOTTOM_LABELS] ?: true,
            showStoriesRow = prefs[Keys.SHOW_STORIES_ROW] ?: true,

            ghostModeEnabled = prefs[Keys.GHOST_MODE] ?: false,
            ghostNoReadReceipts = prefs[Keys.GHOST_NO_READ] ?: true,
            ghostHideTyping = prefs[Keys.GHOST_HIDE_TYPING] ?: true,
            ghostHideOnline = prefs[Keys.GHOST_HIDE_ONLINE] ?: true,
            ghostHideStories = prefs[Keys.GHOST_HIDE_STORIES] ?: true,
            ghostQuietReactions = prefs[Keys.GHOST_QUIET_REACTIONS] ?: false,
            hideMessagePreview = prefs[Keys.HIDE_MESSAGE_PREVIEW] ?: false,
            antiDeleteEnabled = prefs[Keys.ANTI_DELETE] ?: true,
            showEditHistory = prefs[Keys.SHOW_EDIT_HISTORY] ?: true,
            smoothAnimations = prefs[Keys.SMOOTH_ANIMATIONS] ?: true,
            hidePhoneNumber = prefs[Keys.HIDE_PHONE] ?: true,
            confirmCalls = prefs[Keys.CONFIRM_CALLS] ?: false,
            doubleTapReaction = prefs[Keys.DOUBLE_TAP_REACTION] ?: "❤️",
            sendWithEnter = prefs[Keys.SEND_WITH_ENTER] ?: false,
            roundedVideoNotes = prefs[Keys.ROUNDED_VIDEO_NOTES] ?: true,
            autoDownloadMedia = prefs[Keys.AUTO_DOWNLOAD] ?: true,
            translatorEnabled = prefs[Keys.TRANSLATOR] ?: true,

            installedPluginsCsv = prefs[Keys.INSTALLED_PLUGINS] ?: "",
            enabledPluginsCsv = prefs[Keys.ENABLED_PLUGINS] ?: "",
            visualPremiumEnabled = prefs[Keys.VISUAL_PREMIUM] ?: false,
            visualPremiumEmoji = prefs[Keys.VISUAL_PREMIUM_EMOJI] ?: "⭐",
            visualGiftsCsv = prefs[Keys.VISUAL_GIFTS] ?: "",

            profileName = prefs[Keys.PROFILE_NAME] ?: "You Gram",
            profileUsername = prefs[Keys.PROFILE_USERNAME] ?: "@yougram_user",
            profileBio = prefs[Keys.PROFILE_BIO] ?: "Material Design 3 · You Gram",
            profileAvatarPath = prefs[Keys.PROFILE_AVATAR_PATH] ?: "",
            recentTrackIdsCsv = prefs[Keys.RECENT_TRACKS_CSV] ?: "track_vanilla_rain,track_late_coffee,track_warm_vinyl",
            likedTrackIdsCsv = prefs[Keys.LIKED_TRACKS_CSV] ?: "track_vanilla_rain",
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            notificationSound = prefs[Keys.NOTIFICATION_SOUND] ?: true,
            notificationVibration = prefs[Keys.NOTIFICATION_VIBRATION] ?: true,
            lastSeenPrivacy = prefs[Keys.LAST_SEEN_PRIVACY] ?: "Никто",
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "Русский",
            cacheSizeMb = prefs[Keys.CACHE_SIZE_MB] ?: 42,
        )
    }

    suspend fun saveSettings(settings: YouTgSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.VANILLA_THEME_V1] = true
            prefs[Keys.THEME_MODE] = settings.themeMode.name
            prefs[Keys.DYNAMIC_COLOR] = settings.dynamicColor
            prefs[Keys.AMOLED_BLACK] = settings.amoledBlack
            prefs[Keys.PALETTE] = settings.palette.name
            prefs[Keys.BUBBLE_STYLE] = settings.bubbleStyle.name
            prefs[Keys.BUBBLE_RADIUS] = settings.bubbleRadiusDp
            prefs[Keys.WALLPAPER] = settings.wallpaper.name
            prefs[Keys.FONT_SIZE] = settings.fontSizeSp
            prefs[Keys.AVATAR_SHAPE] = settings.avatarShape.name
            prefs[Keys.COMPACT_CHAT_LIST] = settings.compactChatList
            prefs[Keys.SHOW_AVATARS_GROUPS] = settings.showAvatarsInGroups
            prefs[Keys.LIQUID_GLASS_ENABLED] = settings.liquidGlassEnabled
            prefs[Keys.GLASS_INTENSITY] = settings.glassIntensity

            prefs[Keys.BOTTOM_BAR_STYLE] = settings.bottomBarStyle.name
            prefs[Keys.TOP_BAR_STYLE] = settings.topBarStyle.name
            prefs[Keys.FOLDER_TABS_STYLE] = settings.folderTabsStyle.name
            prefs[Keys.COMPOSER_STYLE] = settings.composerStyle.name
            prefs[Keys.SHOW_QUICK_PANEL] = settings.showQuickPanel
            prefs[Keys.SHOW_FORMATTING_BAR] = settings.showFormattingBar
            prefs[Keys.SHOW_QUICK_REPLIES] = settings.showQuickReplies
            prefs[Keys.SHOW_BOTTOM_LABELS] = settings.showBottomLabels
            prefs[Keys.SHOW_STORIES_ROW] = settings.showStoriesRow

            prefs[Keys.GHOST_MODE] = settings.ghostModeEnabled
            prefs[Keys.GHOST_NO_READ] = settings.ghostNoReadReceipts
            prefs[Keys.GHOST_HIDE_TYPING] = settings.ghostHideTyping
            prefs[Keys.GHOST_HIDE_ONLINE] = settings.ghostHideOnline
            prefs[Keys.GHOST_HIDE_STORIES] = settings.ghostHideStories
            prefs[Keys.GHOST_QUIET_REACTIONS] = settings.ghostQuietReactions
            prefs[Keys.HIDE_MESSAGE_PREVIEW] = settings.hideMessagePreview
            prefs[Keys.ANTI_DELETE] = settings.antiDeleteEnabled
            prefs[Keys.SHOW_EDIT_HISTORY] = settings.showEditHistory
            prefs[Keys.SMOOTH_ANIMATIONS] = settings.smoothAnimations
            prefs[Keys.HIDE_PHONE] = settings.hidePhoneNumber
            prefs[Keys.CONFIRM_CALLS] = settings.confirmCalls
            prefs[Keys.DOUBLE_TAP_REACTION] = settings.doubleTapReaction
            prefs[Keys.SEND_WITH_ENTER] = settings.sendWithEnter
            prefs[Keys.ROUNDED_VIDEO_NOTES] = settings.roundedVideoNotes
            prefs[Keys.AUTO_DOWNLOAD] = settings.autoDownloadMedia
            prefs[Keys.TRANSLATOR] = settings.translatorEnabled

            prefs[Keys.INSTALLED_PLUGINS] = settings.installedPluginsCsv
            prefs[Keys.ENABLED_PLUGINS] = settings.enabledPluginsCsv
            prefs[Keys.VISUAL_PREMIUM] = settings.visualPremiumEnabled
            prefs[Keys.VISUAL_PREMIUM_EMOJI] = settings.visualPremiumEmoji
            prefs[Keys.VISUAL_GIFTS] = settings.visualGiftsCsv

            prefs[Keys.PROFILE_NAME] = settings.profileName
            prefs[Keys.PROFILE_USERNAME] = settings.profileUsername
            prefs[Keys.PROFILE_BIO] = settings.profileBio
            prefs[Keys.PROFILE_AVATAR_PATH] = settings.profileAvatarPath
            prefs[Keys.RECENT_TRACKS_CSV] = settings.recentTrackIdsCsv
            prefs[Keys.LIKED_TRACKS_CSV] = settings.likedTrackIdsCsv
            prefs[Keys.NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            prefs[Keys.NOTIFICATION_SOUND] = settings.notificationSound
            prefs[Keys.NOTIFICATION_VIBRATION] = settings.notificationVibration
            prefs[Keys.LAST_SEEN_PRIVACY] = settings.lastSeenPrivacy
            prefs[Keys.LANGUAGE_CODE] = settings.languageCode
            prefs[Keys.CACHE_SIZE_MB] = settings.cacheSizeMb
        }
    }

    suspend fun resetSettings() {
        context.settingsDataStore.edit { it.clear() }
    }
}
