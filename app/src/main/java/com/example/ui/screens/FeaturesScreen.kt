package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.YouTgSettings
import com.example.ui.theme.GhostAccent

@Composable
fun FeaturesScreen(
    settings: YouTgSettings,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    onResetDemoData: () -> Unit,
    onResetSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 116.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Функции You Gram", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("Приватность, режим призрака и продвинутые опции", fontSize = 13.sp, color = cs.onSurfaceVariant)
            }
        }

        // Hero Ghost Mode Banner
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = if (settings.ghostModeEnabled) GhostAccent.copy(alpha = 0.2f) else cs.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VisibilityOff,
                            contentDescription = null,
                            tint = if (settings.ghostModeEnabled) GhostAccent else cs.primary,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Режим призрака",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = if (settings.ghostModeEnabled) "Активен — вы невидимы в чатах" else "Выключен — обычные статусы",
                                fontSize = 12.sp,
                                color = cs.onSurfaceVariant,
                            )
                        }
                    }
                    Switch(
                        checked = settings.ghostModeEnabled,
                        onCheckedChange = { checked -> onUpdateSettings { it.copy(ghostModeEnabled = checked) } },
                        modifier = Modifier.testTag("switch_ghost_master"),
                    )
                }
            }
        }

        // Ghost Sub-toggles
        item {
            SettingsCard(title = "Настройки невидимки") {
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
                    title = "Скрывать номер телефона",
                    subtitle = "Маскировать номер в меню профиля",
                    checked = settings.hidePhoneNumber,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(hidePhoneNumber = c) } },
                )
            }
        }

        // Messages & Anti-Delete
        item {
            SettingsCard(title = "Сообщения и Anti-Delete") {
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
                Spacer(Modifier.height(6.dp))
                Text("Реакция по двойному тапу", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("❤️", "🔥", "👍", "😂", "🤩").forEach { emoji ->
                        FilterChip(
                            selected = settings.doubleTapReaction == emoji,
                            onClick = { onUpdateSettings { it.copy(doubleTapReaction = emoji) } },
                            label = { Text(emoji, fontSize = 16.sp) },
                        )
                    }
                }
            }
        }

        // Media & Comfort
        item {
            SettingsCard(title = "Комфорт и медиа") {
                SettingsSwitchRow(
                    title = "Плавные пружинные анимации",
                    subtitle = "Экспрессивное движение элементов Material 3",
                    checked = settings.smoothAnimations,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(smoothAnimations = c) } },
                )
                SettingsSwitchRow(
                    title = "Встроенный переводчик",
                    subtitle = "Кнопка мгновенного перевода в каналах",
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
                SettingsSwitchRow(
                    title = "Подтверждать звонки",
                    subtitle = "Защита от случайного нажатия иконки вызова",
                    checked = settings.confirmCalls,
                    onCheckedChange = { c -> onUpdateSettings { it.copy(confirmCalls = c) } },
                )
            }
        }

        // Data & Reset Actions
        item {
            SettingsCard(title = "Данные и сброс") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onResetDemoData,
                        modifier = Modifier.fillMaxWidth(),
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
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Сбросить темы и панели по умолчанию")
                    }
                }
            }
        }
    }
}
