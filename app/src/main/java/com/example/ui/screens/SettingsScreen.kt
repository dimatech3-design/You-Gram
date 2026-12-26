package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.VISUAL_GIFTS
import com.example.data.model.YouGramSettingsTab
import com.example.data.model.YouTgSettings
import com.example.ui.components.AnimatedGiftIcon
import com.example.ui.components.AnimatedPremiumBadge
import com.example.ui.components.YouGramLogoBadge
import com.example.ui.theme.GhostAccent
import com.example.ui.theme.OnlineGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: YouTgSettings,
    telegramConnected: Boolean,
    onOpenYouGramSettings: (YouGramSettingsTab?) -> Unit,
    onOpenTelegramAuth: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenArchive: () -> Unit,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    onClearCache: () -> Unit,
    onResetDemoData: () -> Unit,
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val activeGifts = VISUAL_GIFTS.filter { it.id in settings.visualGiftsSet() }
    val activePluginsCount = settings.installedPluginsSet().count { it in settings.enabledPluginsSet() }
    var activeSheet by remember { mutableStateOf<TelegramSheetKind?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Centered Hero Logo + Name at the very top (no clutter header above!)
        item {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = cs.surfaceContainerLowest,
                border = BorderStroke(0.9.dp, cs.outlineVariant.copy(alpha = 0.58f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    cs.primaryContainer.copy(alpha = 0.44f),
                                    cs.surfaceContainerLowest,
                                )
                            )
                        )
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        YouGramLogoBadge(size = 82.dp, animated = true)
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
                            text = "${settings.profileUsername} · ${if (settings.hidePhoneNumber) "номер скрыт" else "+7 (999) 248-03-17"}",
                            fontSize = 12.5.sp,
                            color = cs.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        if (settings.profileBio.isNotBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = settings.profileBio,
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                            )
                        }
                        if (settings.ghostModeEnabled || settings.visualPremiumEnabled) {
                            Spacer(Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (settings.ghostModeEnabled) {
                                    Surface(
                                        shape = CircleShape,
                                        color = GhostAccent.copy(alpha = 0.18f),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VisibilityOff,
                                                contentDescription = null,
                                                tint = GhostAccent,
                                                modifier = Modifier.size(13.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "Призрак",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = GhostAccent,
                                            )
                                        }
                                    }
                                }
                                if (settings.visualPremiumEnabled) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFF8D65FF).copy(alpha = 0.18f),
                                    ) {
                                        Text(
                                            text = "Premium · только вы",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = cs.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                        if (activeGifts.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                activeGifts.forEach { gift ->
                                    AnimatedGiftIcon(
                                        giftId = gift.id,
                                        emoji = gift.emoji,
                                        size = 42.dp,
                                        selected = true,
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Подарки видны только вам",
                                fontSize = 10.sp,
                                color = cs.onSurfaceVariant.copy(alpha = 0.78f),
                            )
                        }
                    }
                }
            }
        }

        // 2. Highlighted You Gram Settings Tab Card
        item {
            Surface(
                onClick = { onOpenYouGramSettings(null) },
                shape = RoundedCornerShape(26.dp),
                color = cs.primaryContainer.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, cs.primary.copy(alpha = 0.36f)),
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_you_gram_settings"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(cs.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = cs.onPrimary,
                            modifier = Modifier.size(23.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Настройки You Gram",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = cs.onPrimaryContainer,
                        )
                        val pluginSuffix = if (activePluginsCount > 0) " · $activePluginsCount плаг." else ""
                        Text(
                            text = "Функции: Анонимность · Интерфейс · Плагины · Визуал$pluginSuffix",
                            fontSize = 11.5.sp,
                            color = cs.onPrimaryContainer.copy(alpha = 0.84f),
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Открыть настройки You Gram",
                        tint = cs.onPrimaryContainer,
                    )
                }
            }
        }

        // 3. Standard Telegram Account Section
        item {
            SettingsCard(title = "Аккаунт") {
                TelegramNavRow(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    title = if (telegramConnected) "Telegram подключён" else "Подключить Telegram",
                    subtitle = if (telegramConnected) "Реальные чаты синхронизированы" else "Войти по номеру телефона или QR-коду",
                    badgeText = if (telegramConnected) "В сети" else null,
                    onClick = onOpenTelegramAuth,
                    testTag = "settings_telegram_auth",
                )
                HorizontalDivider(
                    color = cs.outlineVariant.copy(alpha = 0.35f),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
                TelegramNavRow(
                    icon = Icons.Rounded.Edit,
                    title = "Редактировать профиль",
                    subtitle = "${settings.profileName} · ${settings.profileUsername}",
                    onClick = { activeSheet = TelegramSheetKind.PROFILE },
                    testTag = "settings_edit_profile",
                )
            }
        }

        // 4. Standard Telegram Settings Tabs
        item {
            SettingsCard(title = "Настройки") {
                TelegramNavRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Уведомления и звуки",
                    subtitle = if (settings.notificationsEnabled) "Включены · ${if (settings.notificationSound) "со звуком" else "без звука"}" else "Отключены",
                    onClick = { activeSheet = TelegramSheetKind.NOTIFICATIONS },
                    testTag = "settings_notifications",
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))
                TelegramNavRow(
                    icon = Icons.Rounded.Lock,
                    title = "Конфиденциальность и безопасность",
                    subtitle = "В сети: ${settings.lastSeenPrivacy} · Anti-Delete ${if (settings.antiDeleteEnabled) "вкл." else "выкл."}",
                    onClick = { activeSheet = TelegramSheetKind.PRIVACY },
                    testTag = "settings_privacy",
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))
                TelegramNavRow(
                    icon = Icons.Rounded.DataUsage,
                    title = "Данные и память",
                    subtitle = "Кэш: ${settings.cacheSizeMb} МБ · автозагрузка ${if (settings.autoDownloadMedia) "вкл." else "выкл."}",
                    onClick = { activeSheet = TelegramSheetKind.DATA },
                    testTag = "settings_data",
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))
                TelegramNavRow(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    title = "Настройки чатов",
                    subtitle = "Текст ${settings.fontSizeSp.toInt()}.sp · тема «${settings.palette.title}»",
                    onClick = { activeSheet = TelegramSheetKind.CHATS },
                    testTag = "settings_chats",
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))
                TelegramNavRow(
                    icon = Icons.Rounded.Language,
                    title = "Язык",
                    subtitle = settings.languageCode,
                    onClick = { activeSheet = TelegramSheetKind.LANGUAGE },
                    testTag = "settings_language",
                )
            }
        }

        // 5. Telegram Sections
        item {
            SettingsCard(title = "Разделы") {
                TelegramNavRow(
                    icon = Icons.Rounded.Bookmark,
                    title = "Избранное",
                    subtitle = "Личные заметки и сохранённые сообщения",
                    onClick = onOpenSaved,
                    testTag = "settings_saved",
                )
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.35f), modifier = Modifier.padding(vertical = 4.dp))
                TelegramNavRow(
                    icon = Icons.Rounded.Archive,
                    title = "Архив чатов",
                    subtitle = "Скрытые каналы и переписки",
                    onClick = onOpenArchive,
                    testTag = "settings_archive",
                )
            }
        }

        // 6. Help & Reset
        item {
            SettingsCard(title = "Помощь и данные") {
                TelegramNavRow(
                    icon = Icons.Rounded.Info,
                    title = "О приложении You Gram",
                    subtitle = "Версия 1.1 · Material Design 3",
                    onClick = { activeSheet = TelegramSheetKind.ABOUT },
                    testTag = "settings_about",
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onResetDemoData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_reset_demo"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cs.secondaryContainer,
                            contentColor = cs.onSecondaryContainer,
                        ),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Восстановить демо-чаты")
                    }
                    OutlinedButton(
                        onClick = onResetSettings,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_reset_prefs"),
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Сбросить настройки по умолчанию")
                    }
                }
            }
        }
    }

    val sheet = activeSheet
    if (sheet != null) {
        TelegramSettingsSheetHost(
            sheet = sheet,
            settings = settings,
            onDismiss = { activeSheet = null },
            onUpdateSettings = onUpdateSettings,
            onClearCache = onClearCache,
            onOpenYouGramTab = onOpenYouGramSettings,
        )
    }
}

@Composable
private fun TelegramNavRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    onClick: () -> Unit,
    testTag: String? = null,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(cs.primary.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    if (badgeText != null) {
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = OnlineGreen.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = badgeText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = OnlineGreen,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Text(subtitle, fontSize = 12.sp, color = cs.onSurfaceVariant)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = cs.onSurfaceVariant,
            )
        }
    }
}
