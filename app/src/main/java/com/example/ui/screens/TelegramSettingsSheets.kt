package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.YouGramSettingsTab
import com.example.data.model.YouTgSettings

enum class TelegramSheetKind {
    PROFILE,
    NOTIFICATIONS,
    PRIVACY,
    DATA,
    CHATS,
    LANGUAGE,
    ABOUT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TelegramSettingsSheetHost(
    sheet: TelegramSheetKind,
    settings: YouTgSettings,
    onDismiss: () -> Unit,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    onClearCache: () -> Unit,
    onOpenYouGramTab: (YouGramSettingsTab) -> Unit,
) {
    val cs = MaterialTheme.colorScheme

    when (sheet) {
        TelegramSheetKind.PROFILE -> {
            var name by remember { mutableStateOf(settings.profileName) }
            var username by remember { mutableStateOf(settings.profileUsername) }
            var bio by remember { mutableStateOf(settings.profileBio) }
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Профиль You Gram") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Имя") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Имя пользователя") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("О себе") },
                            maxLines = 3,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onUpdateSettings {
                                it.copy(
                                    profileName = name.trim().ifEmpty { "You Gram" },
                                    profileUsername = username.trim().ifEmpty { "@yougram_user" },
                                    profileBio = bio.trim(),
                                )
                            }
                            onDismiss()
                        },
                    ) { Text("Сохранить") }
                },
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text("Отмена") }
                },
            )
        }

        TelegramSheetKind.LANGUAGE -> {
            val languages = listOf("Русский", "English", "Українська", "Қазақша")
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Язык интерфейса") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        languages.forEach { lang ->
                            val selected = settings.languageCode == lang
                            Surface(
                                onClick = {
                                    onUpdateSettings { it.copy(languageCode = lang) }
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) cs.primaryContainer else cs.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = if (selected) "✓ $lang" else lang,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) cs.onPrimaryContainer else cs.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                )
                            }
                        }
                    }
                },
                confirmButton = {},
                dismissButton = {
                    TextButton(onClick = onDismiss) { Text("Закрыть") }
                },
            )
        }

        TelegramSheetKind.ABOUT -> {
            AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("О приложении You Gram") },
                text = {
                    Text(
                        text = "You Gram v1.1\n\nКастомный клиент Telegram на Jetpack Compose и Material Design 3. Поддерживает живые темы, плагины, режим призрака с настройкой по зажиму и локальные визуальные эффекты Premium и подарков.",
                        fontSize = 13.sp,
                        color = cs.onSurfaceVariant,
                    )
                },
                confirmButton = {
                    Button(onClick = onDismiss) { Text("Понятно") }
                },
            )
        }

        TelegramSheetKind.NOTIFICATIONS -> {
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = cs.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Уведомления и звуки", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    SettingsSwitchRow(
                        title = "Уведомления в чатах",
                        subtitle = "Показывать оповещения о новых сообщениях",
                        checked = settings.notificationsEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(notificationsEnabled = c) } },
                    )
                    SettingsSwitchRow(
                        title = "Звук уведомлений",
                        subtitle = "Сигнал при входящих сообщениях",
                        checked = settings.notificationSound,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(notificationSound = c) } },
                    )
                    SettingsSwitchRow(
                        title = "Вибрация",
                        subtitle = "Тактильный отклик на новые сообщения",
                        checked = settings.notificationVibration,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(notificationVibration = c) } },
                    )
                    SettingsSwitchRow(
                        title = "Скрывать текст превью",
                        subtitle = "Не показывать содержимое сообщения в уведомлении",
                        checked = settings.hideMessagePreview,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(hideMessagePreview = c) } },
                    )
                    Spacer(Modifier.height(6.dp))
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Готово")
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        TelegramSheetKind.PRIVACY -> {
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = cs.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Конфиденциальность", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Кто видит время захода", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Все", "Контакты", "Никто").forEach { opt ->
                            FilterChip(
                                selected = settings.lastSeenPrivacy == opt,
                                onClick = { onUpdateSettings { it.copy(lastSeenPrivacy = opt) } },
                                label = { Text(opt, fontSize = 12.sp) },
                            )
                        }
                    }
                    SettingsSwitchRow(
                        title = "Скрывать номер телефона",
                        subtitle = "Маскировать номер в профиле и меню",
                        checked = settings.hidePhoneNumber,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(hidePhoneNumber = c) } },
                    )
                    SettingsSwitchRow(
                        title = "Anti-Delete",
                        subtitle = "Сохранять удалённые сообщения в переписке",
                        checked = settings.antiDeleteEnabled,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(antiDeleteEnabled = c) } },
                    )
                    SettingsSwitchRow(
                        title = "Подтверждать звонки",
                        subtitle = "Спрашивать перед началом вызова",
                        checked = settings.confirmCalls,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(confirmCalls = c) } },
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenYouGramTab(YouGramSettingsTab.ANONYMITY)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Открыть вкладку «Анонимность»")
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        TelegramSheetKind.DATA -> {
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = cs.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("Данные и память", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column {
                                Text("Локальный кэш", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = if (settings.cacheSizeMb > 0) "Занято ${settings.cacheSizeMb} МБ" else "Кэш очищен",
                                    fontSize = 12.sp,
                                    color = cs.onSurfaceVariant,
                                )
                            }
                            Button(
                                onClick = onClearCache,
                                enabled = settings.cacheSizeMb > 0,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cs.secondaryContainer,
                                    contentColor = cs.onSecondaryContainer,
                                ),
                            ) {
                                Icon(Icons.Rounded.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Очистить", fontSize = 12.sp)
                            }
                        }
                    }
                    SettingsSwitchRow(
                        title = "Автозагрузка медиа",
                        subtitle = "Автоматически загружать фото и файлы",
                        checked = settings.autoDownloadMedia,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(autoDownloadMedia = c) } },
                    )
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Text("Готово")
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }

        TelegramSheetKind.CHATS -> {
            ModalBottomSheet(
                onDismissRequest = onDismiss,
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = cs.surfaceContainerLow,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Настройки чатов", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Размер текста: ${settings.fontSizeSp.toInt()}.sp", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Slider(
                        value = settings.fontSizeSp,
                        onValueChange = { v -> onUpdateSettings { it.copy(fontSizeSp = v) } },
                        valueRange = 12f..20f,
                    )
                    SettingsSwitchRow(
                        title = "Отправлять по Enter",
                        subtitle = "Клавиша Enter сразу отправляет сообщение",
                        checked = settings.sendWithEnter,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(sendWithEnter = c) } },
                    )
                    SettingsSwitchRow(
                        title = "Плавные анимации",
                        subtitle = "Пружинные переходы Material 3",
                        checked = settings.smoothAnimations,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(smoothAnimations = c) } },
                    )
                    SettingsSwitchRow(
                        title = "Круглые видеосообщения",
                        subtitle = "Классический формат видео-кружков",
                        checked = settings.roundedVideoNotes,
                        onCheckedChange = { c -> onUpdateSettings { it.copy(roundedVideoNotes = c) } },
                    )
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = {
                            onDismiss()
                            onOpenYouGramTab(YouGramSettingsTab.INTERFACE)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Открыть вкладку «Интерфейс»")
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}
