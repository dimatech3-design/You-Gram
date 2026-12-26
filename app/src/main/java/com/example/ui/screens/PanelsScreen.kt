package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BottomBarStyle
import com.example.data.model.ComposerStyle
import com.example.data.model.FolderTabsStyle
import com.example.data.model.TopBarStyle
import com.example.data.model.YouTgSettings

@Composable
fun PanelsScreen(
    settings: YouTgSettings,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .then(if (embedded) Modifier else Modifier.statusBarsPadding()),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = if (embedded) 6.dp else 12.dp,
            bottom = if (embedded) 36.dp else 116.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (!embedded) {
            item {
                Column {
                    Text("Панели и макет", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Настройте каждую панельку You Gram под свой стиль", fontSize = 13.sp, color = cs.onSurfaceVariant)
                }
            }
        }

        // Live Interactive Layout Schematic
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = cs.surfaceContainerLow,
                border = androidx.compose.foundation.BorderStroke(
                    width = 0.8.dp,
                    color = cs.outlineVariant.copy(alpha = 0.58f),
                ),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        "СХЕМА ВАШЕГО ИНТЕРФЕЙСА",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.primary,
                    )

                    // Mini Header Preview
                    Surface(
                        shape = RoundedCornerShape(if (settings.topBarStyle == TopBarStyle.SEARCH_PILL) 20.dp else 12.dp),
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = if (settings.topBarStyle == TopBarStyle.COMPACT) 6.dp else 10.dp,
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = when (settings.topBarStyle) {
                                    TopBarStyle.SEARCH_PILL -> "Поиск в You Gram…"
                                    TopBarStyle.COMPACT -> "You Gram (компакт)"
                                    TopBarStyle.WITH_FOLDERS -> "You Gram"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(cs.primary.copy(alpha = 0.3f))
                            )
                        }
                    }

                    // Mini Quick Panel
                    if (settings.showQuickPanel) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Призрак", "AMOLED", settings.palette.title).forEach { label ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = cs.primaryContainer.copy(alpha = 0.7f),
                                ) {
                                    Text(
                                        label,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = cs.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Mini Folder Tabs
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Все", "Личные", "Группы").forEachIndexed { idx, tab ->
                            val active = idx == 0
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active && settings.folderTabsStyle != FolderTabsStyle.INDICATOR) cs.primary else cs.surfaceContainerHighest,
                            ) {
                                Text(
                                    text = if (settings.folderTabsStyle == FolderTabsStyle.COUNTERS && active) "$tab 6" else tab,
                                    fontSize = 10.sp,
                                    color = if (active && settings.folderTabsStyle != FolderTabsStyle.INDICATOR) cs.onPrimary else cs.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }

                    // Mini Composer Bar Preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(if (settings.composerStyle == ComposerStyle.FLOATING_CAPSULE) 18.dp else 8.dp),
                            color = cs.surfaceContainerLowest,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                "Сообщение… (${settings.composerStyle.label})",
                                fontSize = 10.sp,
                                color = cs.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(cs.primary)
                        )
                    }

                    // Mini Bottom Dock Preview
                    Surface(
                        shape = RoundedCornerShape(
                            if (settings.bottomBarStyle == BottomBarStyle.STANDARD_M3) 8.dp else 22.dp
                        ),
                        color = cs.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = if (settings.bottomBarStyle == BottomBarStyle.COMPACT_ICONS) 24.dp else 0.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            repeat(5) { idx ->
                                Box(
                                    modifier = Modifier
                                        .width(if (idx == 0) 30.dp else 18.dp)
                                        .height(if (settings.showBottomLabels && settings.bottomBarStyle != BottomBarStyle.COMPACT_ICONS) 14.dp else 10.dp)
                                        .clip(CircleShape)
                                        .background(if (idx == 0) cs.primary else cs.onSurfaceVariant.copy(alpha = 0.25f))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom Bar Style Selector
        item {
            SettingsCard(title = "Нижняя панель навигации") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    BottomBarStyle.entries.forEach { style ->
                        val selected = settings.bottomBarStyle == style
                        Surface(
                            onClick = { onUpdateSettings { it.copy(bottomBarStyle = style) } },
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) cs.primaryContainer.copy(alpha = 0.7f) else cs.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (selected) Modifier.border(1.5.dp, cs.primary, RoundedCornerShape(18.dp))
                                    else Modifier
                                )
                                .testTag("bottom_style_${style.name.lowercase()}"),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(style.label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(style.description, fontSize = 12.sp, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                SettingsSwitchRow(
                    title = "Показывать подписи в доке",
                    subtitle = "Иконки с короткими названиями разделов",
                    checked = settings.showBottomLabels,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(showBottomLabels = checked) } },
                )
            }
        }

        // Top Bar Style Selector
        item {
            SettingsCard(title = "Верхняя шапка чатов") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TopBarStyle.entries.forEach { style ->
                        val selected = settings.topBarStyle == style
                        Surface(
                            onClick = { onUpdateSettings { it.copy(topBarStyle = style) } },
                            shape = RoundedCornerShape(18.dp),
                            color = if (selected) cs.primaryContainer.copy(alpha = 0.7f) else cs.surfaceContainerHigh,
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (selected) Modifier.border(1.5.dp, cs.primary, RoundedCornerShape(18.dp))
                                    else Modifier
                                ),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(style.label, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                Text(style.description, fontSize = 12.sp, color = cs.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // Folder Tabs & Composer
        item {
            SettingsCard(title = "Вкладки папок и ввод") {
                Text("Стиль вкладок папок", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FolderTabsStyle.entries.forEach { style ->
                        FilterChip(
                            selected = settings.folderTabsStyle == style,
                            onClick = { onUpdateSettings { it.copy(folderTabsStyle = style) } },
                            label = { Text(style.label, fontSize = 12.sp) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("Панель ввода сообщения", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ComposerStyle.entries.forEach { style ->
                        FilterChip(
                            selected = settings.composerStyle == style,
                            onClick = { onUpdateSettings { it.copy(composerStyle = style) } },
                            label = { Text(style.label, fontSize = 12.sp) },
                        )
                    }
                }
            }
        }

        // Panel Visibility Toggles
        item {
            SettingsCard(title = "Элементы и мини-панели") {
                SettingsSwitchRow(
                    title = "Быстрая панель действий",
                    subtitle = "Сверху чатов: Призрак, AMOLED, палитра, Избранное",
                    checked = settings.showQuickPanel,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(showQuickPanel = checked) } },
                    testTag = "switch_quick_panel",
                )
                SettingsSwitchRow(
                    title = "Полоса историй",
                    subtitle = "Кружки сторис над списком чатов",
                    checked = settings.showStoriesRow,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(showStoriesRow = checked) } },
                )
                SettingsSwitchRow(
                    title = "Панель форматирования",
                    subtitle = "Кнопки Жирный / Курсив / Код / Спойлер при наборе",
                    checked = settings.showFormattingBar,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(showFormattingBar = checked) } },
                )
                SettingsSwitchRow(
                    title = "Компактный список чатов",
                    subtitle = "Больше переписок на одном экране",
                    checked = settings.compactChatList,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(compactChatList = checked) } },
                )
                SettingsSwitchRow(
                    title = "Имена отправителей в группах",
                    subtitle = "Цветная подпись автора над пузырём",
                    checked = settings.showAvatarsInGroups,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(showAvatarsInGroups = checked) } },
                )
            }
        }
    }
}
