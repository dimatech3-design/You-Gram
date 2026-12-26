package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PLUGIN_STORE
import com.example.data.model.VISUAL_GIFTS
import com.example.data.model.VISUAL_PREMIUM_EMOJIS
import com.example.data.model.YouGramPlugin
import com.example.data.model.YouGramSettingsTab
import com.example.data.model.YouTgSettings
import com.example.ui.components.AnimatedGiftIcon
import com.example.ui.components.AnimatedPremiumBadge
import com.example.ui.components.PremiumShimmerBanner
import com.example.ui.components.YouGramLogoBadge
import com.example.ui.theme.GhostAccent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouGramSettingsScreen(
    settings: YouTgSettings,
    initialTab: YouGramSettingsTab? = null,
    onBack: () -> Unit,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    onToggleGhost: () -> Unit,
    onInstallPlugin: (String) -> Unit,
    onTogglePlugin: (String) -> Unit,
    onRemovePlugin: (String) -> Unit,
    onToggleVisualGift: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var showGhostSheet by remember { mutableStateOf(false) }
    var showPluginStoreSheet by remember { mutableStateOf(false) }

    val handleBack = {
        if (activeTab != null) {
            activeTab = null
        } else {
            onBack()
        }
    }

    BackHandler(onBack = handleBack)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "youGramHubOrTab",
            modifier = Modifier.weight(1f),
        ) { tab ->
            if (tab == null) {
                // Hub view: Logo + Name on top, then all 4 tabs clearly listed below
                YouGramMenuHub(
                    settings = settings,
                    onBack = onBack,
                    onSelectTab = { activeTab = it },
                )
            } else {
                // Opened tab view with clean Back arrow back to the 4-tab menu
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { activeTab = null },
                            modifier = Modifier.testTag("yougram_tab_back"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад к вкладкам")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Настройки You Gram",
                                fontSize = 11.5.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        if (settings.visualPremiumEnabled) {
                            AnimatedPremiumBadge(
                                iconKey = settings.visualPremiumEmoji,
                                size = 24.dp,
                                showHalo = true,
                                modifier = Modifier.padding(end = 12.dp),
                            )
                        }
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        when (tab) {
                            YouGramSettingsTab.ANONYMITY -> AnonymityTabContent(
                                settings = settings,
                                onUpdateSettings = onUpdateSettings,
                                onToggleGhost = onToggleGhost,
                                onOpenGhostSheet = { showGhostSheet = true },
                            )
                            YouGramSettingsTab.INTERFACE -> InterfaceTabContent(
                                settings = settings,
                                onUpdateSettings = onUpdateSettings,
                            )
                            YouGramSettingsTab.PLUGINS -> PluginsTabContent(
                                settings = settings,
                                onOpenStore = { showPluginStoreSheet = true },
                                onTogglePlugin = onTogglePlugin,
                                onRemovePlugin = onRemovePlugin,
                            )
                            YouGramSettingsTab.VISUAL -> VisualTabContent(
                                settings = settings,
                                onUpdateSettings = onUpdateSettings,
                                onToggleVisualGift = onToggleVisualGift,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGhostSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showGhostSheet = false },
            sheetState = sheetState,
            containerColor = cs.surfaceContainerLow,
        ) {
            GhostConfigSheetContent(
                settings = settings,
                onUpdateSettings = onUpdateSettings,
                onClose = { showGhostSheet = false },
            )
        }
    }

    if (showPluginStoreSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showPluginStoreSheet = false },
            sheetState = sheetState,
            containerColor = cs.surfaceContainerLow,
        ) {
            PluginStoreSheetContent(
                installedIds = settings.installedPluginsSet(),
                onInstall = onInstallPlugin,
                onClose = { showPluginStoreSheet = false },
            )
        }
    }
}

@Composable
private fun YouGramMenuHub(
    settings: YouTgSettings,
    onBack: () -> Unit,
    onSelectTab: (YouGramSettingsTab) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val activePluginsCount = settings.installedPluginsSet().count { it in settings.enabledPluginsSet() }
    val installedPluginsCount = settings.installedPluginsSet().size
    val giftsCount = settings.visualGiftsSet().size

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Centered Logo + Name at the very top
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .testTag("yougram_settings_back"),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Назад")
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    YouGramLogoBadge(size = 86.dp, animated = true)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = settings.profileName,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        if (settings.visualPremiumEnabled) {
                            Spacer(Modifier.width(7.dp))
                            AnimatedPremiumBadge(
                                iconKey = settings.visualPremiumEmoji,
                                size = 26.dp,
                                showHalo = true,
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "Настройки You Gram · Функции",
                        fontSize = 13.sp,
                        color = cs.onSurfaceVariant,
                    )
                }
            }
        }

        // All 4 main tabs stacked cleanly underneath the logo & name
        item {
            YouGramHubTabCard(
                icon = Icons.Rounded.Shield,
                title = "Анонимность",
                subtitle = if (settings.ghostModeEnabled) {
                    "Режим призрака включён · настройка по зажиму"
                } else {
                    "Режим призрака, Anti-Delete и приватность"
                },
                badgeText = if (settings.ghostModeEnabled) "Вкл." else null,
                accentColor = GhostAccent,
                onClick = { onSelectTab(YouGramSettingsTab.ANONYMITY) },
                testTag = "yg_tab_anonymity",
            )
        }
        item {
            YouGramHubTabCard(
                icon = Icons.Rounded.Palette,
                title = "Интерфейс",
                subtitle = "Тема «${settings.palette.title}», обои и панели макета",
                accentColor = cs.primary,
                onClick = { onSelectTab(YouGramSettingsTab.INTERFACE) },
                testTag = "yg_tab_interface",
            )
        }
        item {
            YouGramHubTabCard(
                icon = Icons.Rounded.Extension,
                title = "Плагины",
                subtitle = if (installedPluginsCount > 0) {
                    "Активно $activePluginsCount из $installedPluginsCount · магазин плагинов"
                } else {
                    "Добавить плагин из магазина плагинов"
                },
                badgeText = if (activePluginsCount > 0) "$activePluginsCount" else null,
                accentColor = cs.tertiary,
                onClick = { onSelectTab(YouGramSettingsTab.PLUGINS) },
                testTag = "yg_tab_plugins",
            )
        }
        item {
            YouGramHubTabCard(
                icon = Icons.Rounded.AutoAwesome,
                title = "Визуал",
                subtitle = "Премиум: ${if (settings.visualPremiumEnabled) "вкл." else "выкл."} · Подарков: $giftsCount · только вы",
                badgeText = if (settings.visualPremiumEnabled) "Локально" else null,
                accentColor = cs.secondary,
                trailingPremiumKey = if (settings.visualPremiumEnabled) settings.visualPremiumEmoji else null,
                onClick = { onSelectTab(YouGramSettingsTab.VISUAL) },
                testTag = "yg_tab_visual",
            )
        }

        item {
            Text(
                text = "Визуал Premium и подарки отображаются локально только на вашем устройстве — другие пользователи Telegram их не видят.",
                fontSize = 11.5.sp,
                color = cs.onSurfaceVariant.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun YouGramHubTabCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: androidx.compose.ui.graphics.Color,
    badgeText: String? = null,
    trailingPremiumKey: String? = null,
    onClick: () -> Unit,
    testTag: String,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = cs.surfaceContainerLowest,
        border = BorderStroke(0.9.dp, cs.outlineVariant.copy(alpha = 0.58f)),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    if (trailingPremiumKey != null) {
                        Spacer(Modifier.width(6.dp))
                        AnimatedPremiumBadge(
                            iconKey = trailingPremiumKey,
                            size = 18.dp,
                            showHalo = false,
                        )
                    }
                    if (badgeText != null) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = badgeText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Открыть $title",
                tint = cs.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AnonymityTabContent(
    settings: YouTgSettings,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    onToggleGhost: () -> Unit,
    onOpenGhostSheet: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val enabledGhostCount = listOf(
        settings.ghostNoReadReceipts,
        settings.ghostHideTyping,
        settings.ghostHideOnline,
        settings.ghostHideStories,
        settings.ghostQuietReactions,
    ).count { it }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero Ghost Mode Card with long-press config sheet
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = if (settings.ghostModeEnabled) GhostAccent.copy(alpha = 0.22f) else cs.surfaceContainerHigh,
                border = BorderStroke(
                    width = if (settings.ghostModeEnabled) 1.2.dp else 0.85.dp,
                    color = if (settings.ghostModeEnabled) GhostAccent.copy(alpha = 0.65f) else cs.outlineVariant.copy(alpha = 0.55f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .combinedClickable(
                        onClick = onToggleGhost,
                        onLongClick = onOpenGhostSheet,
                    )
                    .testTag("ghost_mode_card"),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(15.dp))
                                    .background(
                                        if (settings.ghostModeEnabled) GhostAccent.copy(alpha = 0.28f)
                                        else cs.surfaceContainerHighest
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VisibilityOff,
                                    contentDescription = null,
                                    tint = if (settings.ghostModeEnabled) GhostAccent else cs.primary,
                                    modifier = Modifier.size(25.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Режим призрака",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (settings.ghostModeEnabled) {
                                        "Активен · $enabledGhostCount из 5 фильтров"
                                    } else {
                                        "Выключен · нажмите для включения"
                                    },
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(
                            onClick = onOpenGhostSheet,
                            modifier = Modifier.testTag("ghost_tune_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Настроить режим призрака",
                                tint = if (settings.ghostModeEnabled) GhostAccent else cs.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = settings.ghostModeEnabled,
                            onCheckedChange = { onToggleGhost() },
                            modifier = Modifier.testTag("switch_ghost_master"),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        shape = CircleShape,
                        color = cs.surfaceContainerLowest.copy(alpha = 0.58f),
                    ) {
                        Text(
                            text = "Зажмите карточку для настройки призрака",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        )
                    }
                }
            }
        }

        // Privacy Settings
        item {
            SettingsCard(title = "Приватность и защита") {
                SettingsSwitchRow(
                    title = "Скрывать номер телефона",
                    subtitle = "Маскировать номер в меню и профиле",
                    checked = settings.hidePhoneNumber,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(hidePhoneNumber = c) } },
                )
                SettingsSwitchRow(
                    title = "Скрывать превью сообщений",
                    subtitle = "Не показывать текст последних сообщений в шторке",
                    checked = settings.hideMessagePreview,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(hideMessagePreview = c) } },
                )
                SettingsSwitchRow(
                    title = "Anti-Delete (сохранять удалённое)",
                    subtitle = "Удалённые сообщения остаются с меткой Anti-Delete",
                    checked = settings.antiDeleteEnabled,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(antiDeleteEnabled = c) } },
                    testTag = "switch_antidelete",
                )
                SettingsSwitchRow(
                    title = "История редактирования",
                    subtitle = "Показывать прежний текст под изменённым сообщением",
                    checked = settings.showEditHistory,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(showEditHistory = c) } },
                )
                SettingsSwitchRow(
                    title = "Подтверждать звонки",
                    subtitle = "Защита от случайного нажатия иконки вызова",
                    checked = settings.confirmCalls,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(confirmCalls = c) } },
                )
            }
        }

        // Extra client features
        item {
            SettingsCard(title = "Дополнительные функции") {
                Text("Реакция по двойному тапу", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf("❤️", "🔥", "👍", "😂", "🤩").forEach { emoji ->
                        FilterChip(
                            selected = settings.doubleTapReaction == emoji,
                            onClick = { onUpdateSettings { it.copy(doubleTapReaction = emoji) } },
                            label = { Text(emoji, fontSize = 16.sp) },
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                SettingsSwitchRow(
                    title = "Плавные пружинные анимации",
                    subtitle = "Экспрессивное движение элементов Material 3",
                    checked = settings.smoothAnimations,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(smoothAnimations = c) } },
                )
                SettingsSwitchRow(
                    title = "Встроенный переводчик",
                    subtitle = "Быстрый перевод сообщений в каналах",
                    checked = settings.translatorEnabled,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(translatorEnabled = c) } },
                )
                SettingsSwitchRow(
                    title = "Круглые видеосообщения",
                    subtitle = "Классический формат видео-кружков",
                    checked = settings.roundedVideoNotes,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(roundedVideoNotes = c) } },
                )
                SettingsSwitchRow(
                    title = "Автозагрузка медиа",
                    subtitle = "Кэшировать фото и файлы для офлайн-просмотра",
                    checked = settings.autoDownloadMedia,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(autoDownloadMedia = c) } },
                )
            }
        }
    }
}

@Composable
private fun GhostConfigSheetContent(
    settings: YouTgSettings,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    onClose: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.VisibilityOff,
                contentDescription = null,
                tint = GhostAccent,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "Настройка режима призрака",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Выберите, что именно скрывать при активном режиме",
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant,
                )
            }
        }

        Spacer(Modifier.height(4.dp))

        SettingsSwitchRow(
            title = "Не отмечать прочитанным",
            subtitle = "Открытые чаты сохраняют счётчик непрочитанных",
            checked = settings.ghostNoReadReceipts,
            onCheckedChange = { c -> onUpdateSettings { it.copy(ghostNoReadReceipts = c) } },
        )
        SettingsSwitchRow(
            title = "Скрывать «печатает…»",
            subtitle = "Собеседник не видит процесс набора текста",
            checked = settings.ghostHideTyping,
            onCheckedChange = { c -> onUpdateSettings { it.copy(ghostHideTyping = c) } },
        )
        SettingsSwitchRow(
            title = "Скрывать статус «в сети»",
            subtitle = "Оставаться офлайн для всех контактов",
            checked = settings.ghostHideOnline,
            onCheckedChange = { c -> onUpdateSettings { it.copy(ghostHideOnline = c) } },
        )
        SettingsSwitchRow(
            title = "Скрывать просмотр сторис",
            subtitle = "Не отмечать истории просмотренными",
            checked = settings.ghostHideStories,
            onCheckedChange = { c -> onUpdateSettings { it.copy(ghostHideStories = c) } },
        )
        SettingsSwitchRow(
            title = "Тихие реакции",
            subtitle = "Ставить реакции без лишних уведомлений",
            checked = settings.ghostQuietReactions,
            onCheckedChange = { c -> onUpdateSettings { it.copy(ghostQuietReactions = c) } },
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = {
                    onUpdateSettings {
                        it.copy(
                            ghostNoReadReceipts = false,
                            ghostHideTyping = false,
                            ghostHideOnline = false,
                            ghostHideStories = false,
                            ghostQuietReactions = false,
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Text("Сбросить всё", fontSize = 13.sp)
            }
            Button(
                onClick = {
                    onUpdateSettings {
                        it.copy(
                            ghostModeEnabled = true,
                            ghostNoReadReceipts = true,
                            ghostHideTyping = true,
                            ghostHideOnline = true,
                            ghostHideStories = true,
                            ghostQuietReactions = true,
                        )
                    }
                    onClose()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Text("Включить всё", fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun InterfaceTabContent(
    settings: YouTgSettings,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var subTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = subTab == 0,
                onClick = { subTab = 0 },
                label = { Text("Темы и обои", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("interface_sub_themes"),
            )
            FilterChip(
                selected = subTab == 1,
                onClick = { subTab = 1 },
                label = { Text("Панели и макет", fontSize = 13.sp, fontWeight = FontWeight.SemiBold) },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("interface_sub_panels"),
            )
        }

        AnimatedContent(
            targetState = subTab,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "interfaceSubTab",
            modifier = Modifier.weight(1f),
        ) { index ->
            if (index == 0) {
                ThemesScreen(
                    settings = settings,
                    onUpdateSettings = onUpdateSettings,
                    embedded = true,
                )
            } else {
                PanelsScreen(
                    settings = settings,
                    onUpdateSettings = onUpdateSettings,
                    embedded = true,
                )
            }
        }
    }
}

@Composable
private fun PluginsTabContent(
    settings: YouTgSettings,
    onOpenStore: () -> Unit,
    onTogglePlugin: (String) -> Unit,
    onRemovePlugin: (String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val installedIds = settings.installedPluginsSet()
    val enabledIds = settings.enabledPluginsSet()
    val installedPlugins = PLUGIN_STORE.filter { it.id in installedIds }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Button(
                onClick = onOpenStore,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("add_plugin_button"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Добавить плагин", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        if (installedPlugins.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = cs.surfaceContainerLowest,
                    border = BorderStroke(0.85.dp, cs.outlineVariant.copy(alpha = 0.58f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(cs.primaryContainer.copy(alpha = 0.7f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Плагины ещё не добавлены",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Нажмите «Добавить плагин», чтобы открыть магазин плагинов You Gram и включить нужные модули.",
                            fontSize = 13.sp,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        } else {
            item {
                Text(
                    text = "Установленные плагины (${installedPlugins.size})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = cs.primary,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
            items(installedPlugins, key = { it.id }) { plugin ->
                val isEnabled = plugin.id in enabledIds
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = cs.surfaceContainerLowest,
                    border = BorderStroke(
                        width = 0.85.dp,
                        color = if (isEnabled) cs.primary.copy(alpha = 0.4f) else cs.outlineVariant.copy(alpha = 0.55f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(cs.surfaceContainerHigh),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(plugin.badge, fontSize = 20.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(plugin.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${plugin.author} · v${plugin.version}",
                                fontSize = 11.sp,
                                color = cs.primary,
                            )
                            Text(
                                text = plugin.description,
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onRemovePlugin(plugin.id) },
                            modifier = Modifier.testTag("remove_plugin_${plugin.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Удалить плагин",
                                tint = cs.error,
                            )
                        }
                        Switch(
                            checked = isEnabled,
                            onCheckedChange = { onTogglePlugin(plugin.id) },
                            modifier = Modifier.testTag("toggle_plugin_${plugin.id}"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PluginStoreSheetContent(
    installedIds: Set<String>,
    onInstall: (String) -> Unit,
    onClose: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val categories = listOf("Все") + PLUGIN_STORE.map { it.category }.distinct()
    var activeCategory by remember { mutableStateOf("Все") }
    val filtered = PLUGIN_STORE.filter { activeCategory == "Все" || it.category == activeCategory }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 12.dp),
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Магазин плагинов",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Устанавливаются локально и сразу работают в You Gram",
                fontSize = 12.sp,
                color = cs.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            categories.forEach { cat ->
                FilterChip(
                    selected = activeCategory == cat,
                    onClick = { activeCategory = cat },
                    label = { Text(cat, fontSize = 12.sp) },
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(380.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(filtered, key = { it.id }) { plugin ->
                val isInstalled = plugin.id in installedIds
                PluginStoreRow(
                    plugin = plugin,
                    isInstalled = isInstalled,
                    onInstall = { onInstall(plugin.id) },
                )
            }
        }

        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
            OutlinedButton(
                onClick = onClose,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) {
                Text("Готово")
            }
        }
    }
}

@Composable
private fun PluginStoreRow(
    plugin: YouGramPlugin,
    isInstalled: Boolean,
    onInstall: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cs.surfaceContainerHigh.copy(alpha = 0.7f),
        border = BorderStroke(0.75.dp, cs.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(cs.surfaceContainerLowest),
                contentAlignment = Alignment.Center,
            ) {
                Text(plugin.badge, fontSize = 20.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(plugin.title, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("${plugin.category} · v${plugin.version}", fontSize = 11.sp, color = cs.primary)
                Text(plugin.description, fontSize = 11.5.sp, color = cs.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            if (isInstalled) {
                Surface(
                    shape = CircleShape,
                    color = cs.primaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = cs.onPrimaryContainer,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Есть",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onPrimaryContainer,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onInstall,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.primary,
                        contentColor = cs.onPrimary,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("install_plugin_${plugin.id}"),
                ) {
                    Text("Добавить", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VisualTabContent(
    settings: YouTgSettings,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    onToggleVisualGift: (String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val selectedGifts = settings.visualGiftsSet()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Explicit Local-only Disclaimer
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = cs.tertiaryContainer.copy(alpha = 0.52f),
                border = BorderStroke(0.85.dp, cs.tertiary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = cs.tertiary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp),
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Только для вас · никто не видит",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = cs.onTertiaryContainer,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Визуал Premium и визуал подарки отображаются локально только на вашем устройстве. Другие пользователи Telegram их не видят.",
                            fontSize = 12.sp,
                            color = cs.onTertiaryContainer.copy(alpha = 0.85f),
                        )
                    }
                }
            }
        }

        // Visual Premium Section with animated TG Premium star & shimmer
        item {
            SettingsCard(title = "Визуал Premium") {
                PremiumShimmerBanner(
                    name = settings.profileName,
                    iconKey = settings.visualPremiumEmoji,
                    enabled = settings.visualPremiumEnabled,
                )
                Spacer(Modifier.height(10.dp))
                SettingsSwitchRow(
                    title = "Анимация и значок Premium",
                    subtitle = "Иконка ТГ Премиума с переливом (только для вас)",
                    checked = settings.visualPremiumEnabled,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(visualPremiumEnabled = c) } },
                    testTag = "switch_visual_premium",
                )
                Spacer(Modifier.height(10.dp))
                Text("Выберите иконку ТГ Премиума", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    VISUAL_PREMIUM_EMOJIS.forEach { emoji ->
                        val selected = settings.visualPremiumEmoji == emoji
                        Surface(
                            onClick = {
                                onUpdateSettings {
                                    it.copy(visualPremiumEmoji = emoji, visualPremiumEnabled = true)
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) cs.primaryContainer.copy(alpha = 0.78f) else cs.surfaceContainerHigh,
                            border = if (selected) BorderStroke(1.6.dp, cs.primary) else BorderStroke(0.7.dp, cs.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("premium_icon_$emoji"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                AnimatedPremiumBadge(
                                    iconKey = emoji,
                                    size = 34.dp,
                                    showHalo = selected,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Visual Gifts Section with animated TG-style Gift icons
        item {
            SettingsCard(title = "Визуал подарки (${selectedGifts.size})") {
                Text(
                    text = "Нажмите на подарок, чтобы добавить или убрать его с вашей локальной витрины профиля.",
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                val rows = VISUAL_GIFTS.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { gift ->
                                val active = gift.id in selectedGifts
                                Surface(
                                    onClick = { onToggleVisualGift(gift.id) },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (active) cs.primaryContainer.copy(alpha = 0.65f) else cs.surfaceContainerHigh,
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (active) Modifier.border(1.5.dp, cs.primary, RoundedCornerShape(20.dp))
                                            else Modifier
                                        )
                                        .testTag("visual_gift_${gift.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        AnimatedGiftIcon(
                                            giftId = gift.id,
                                            emoji = gift.emoji,
                                            size = 42.dp,
                                            selected = active,
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(gift.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Text(gift.subtitle, fontSize = 10.sp, color = cs.onSurfaceVariant, maxLines = 1)
                                        }
                                        if (active) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Выбрано",
                                                tint = cs.primary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
