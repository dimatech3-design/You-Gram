package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvatarShape
import com.example.data.model.BubbleStyle
import com.example.data.model.ChatWallpaper
import com.example.data.model.ColorPalettePreset
import com.example.data.model.MessageItem
import com.example.data.model.ThemeMode
import com.example.data.model.YouTgSettings
import com.example.ui.components.ChatWallpaperBox
import com.example.ui.components.MessageBubble
import com.example.ui.theme.palettePreview

@Composable
fun ThemesScreen(
    settings: YouTgSettings,
    onUpdateSettings: ((YouTgSettings) -> YouTgSettings) -> Unit,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val systemDark = isSystemInDarkTheme()
    val previewDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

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
                    Text("Студия тем", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Живой предпросмотр Material You для You Gram", fontSize = 13.sp, color = cs.onSurfaceVariant)
                }
            }
        }

        // Live Interactive Chat Preview Card
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                tonalElevation = 1.dp,
                shadowElevation = 2.dp,
                border = androidx.compose.foundation.BorderStroke(
                    width = 0.8.dp,
                    color = cs.outlineVariant.copy(alpha = 0.6f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(194.dp)
                    .clip(RoundedCornerShape(28.dp)),
            ) {
                ChatWallpaperBox(settings = settings, modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        MessageBubble(
                            message = MessageItem(
                                id = -1,
                                chatId = "preview",
                                senderName = "Алина",
                                text = "Как тебе **You Gram** в стиле M3? 🔥",
                                timeLabel = "10:21",
                                timestamp = 0,
                                isOutgoing = false,
                                reactionsCsv = "❤️:2",
                            ),
                            settings = settings,
                            showSenderName = false,
                            onDoubleTap = {},
                            onReply = {},
                            onEdit = {},
                            onPin = {},
                            onForwardSaved = {},
                            onDelete = {},
                            onCopy = {},
                            onReaction = {},
                        )
                        MessageBubble(
                            message = MessageItem(
                                id = -2,
                                chatId = "preview",
                                senderName = "Вы",
                                text = "Огонь! Палитра *${settings.palette.title}* и стиль `${settings.bubbleStyle.label}`",
                                timeLabel = "10:22",
                                timestamp = 1,
                                isOutgoing = true,
                                isRead = true,
                            ),
                            settings = settings,
                            showSenderName = false,
                            onDoubleTap = {},
                            onReply = {},
                            onEdit = {},
                            onPin = {},
                            onForwardSaved = {},
                            onDelete = {},
                            onCopy = {},
                            onReaction = {},
                        )
                    }
                }
            }
        }

        // Theme Mode & AMOLED
        item {
            SettingsCard(title = "Режим и цвета") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.themeMode == mode,
                            onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                            label = { Text(mode.label, fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                SettingsSwitchRow(
                    title = "Динамический цвет (Android 12+)",
                    subtitle = "Подстраивает акценты под обои телефона",
                    checked = settings.dynamicColor,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(dynamicColor = checked) } },
                )
                SettingsSwitchRow(
                    title = "Чистый чёрный AMOLED",
                    subtitle = "Глубокий #000000 фон в тёмной теме",
                    checked = settings.amoledBlack,
                    onCheckedChange = { checked ->
                        onUpdateSettings {
                            it.copy(
                                amoledBlack = checked,
                                themeMode = if (checked) ThemeMode.DARK else it.themeMode,
                            )
                        }
                    },
                    testTag = "switch_amoled",
                )
            }
        }

        // 9 Curated Color Palettes
        item {
            SettingsCard(title = "Палитры Material You · 9 тем") {
                val rows = ColorPalettePreset.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { preset ->
                                val colors = palettePreview(preset, previewDark)
                                val selected = !settings.dynamicColor && settings.palette == preset
                                Surface(
                                    onClick = { onUpdateSettings { it.copy(palette = preset, dynamicColor = false) } },
                                    shape = RoundedCornerShape(22.dp),
                                    color = if (selected) cs.primaryContainer.copy(alpha = 0.72f) else cs.surfaceContainerHigh,
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (selected) Modifier.border(2.dp, cs.primary, RoundedCornerShape(22.dp))
                                            else Modifier
                                        )
                                        .testTag("palette_${preset.id}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(colors.primary),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = cs.onPrimary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(14.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.secondary)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(preset.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Text(preset.subtitle, fontSize = 10.sp, color = cs.onSurfaceVariant, maxLines = 1)
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Liquid Glass Optional Theme Style
        item {
            SettingsCard(title = "Стиль Liquid Glass") {
                SettingsSwitchRow(
                    title = "Включить Liquid Glass",
                    subtitle = "Полупрозрачная стеклянная панелька с бликом (по умолчанию — обычный M3)",
                    checked = settings.liquidGlassEnabled,
                    onCheckedChange = { checked -> onUpdateSettings { it.copy(liquidGlassEnabled = checked) } },
                    testTag = "switch_liquid_glass",
                )
                if (settings.liquidGlassEnabled) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Плотность стекла: ${(settings.glassIntensity * 100).toInt()}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Slider(
                        value = settings.glassIntensity,
                        onValueChange = { value -> onUpdateSettings { it.copy(glassIntensity = value) } },
                        valueRange = 0.35f..0.95f,
                    )
                }
            }
        }

        // Chat Wallpapers
        item {
            SettingsCard(title = "Обои чата") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChatWallpaper.entries.forEach { wall ->
                        FilterChip(
                            selected = settings.wallpaper == wall,
                            onClick = { onUpdateSettings { it.copy(wallpaper = wall) } },
                            label = { Text(wall.label, fontSize = 12.sp) },
                        )
                    }
                }
            }
        }

        // Bubbles & Geometry
        item {
            SettingsCard(title = "Пузыри и типографика") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BubbleStyle.entries.forEach { style ->
                        FilterChip(
                            selected = settings.bubbleStyle == style,
                            onClick = { onUpdateSettings { it.copy(bubbleStyle = style) } },
                            label = { Text(style.label, fontSize = 12.sp) },
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Скругление пузырей: ${settings.bubbleRadiusDp.toInt()}.dp",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Slider(
                    value = settings.bubbleRadiusDp,
                    onValueChange = { value -> onUpdateSettings { it.copy(bubbleRadiusDp = value) } },
                    valueRange = 6f..26f,
                )
                Text(
                    "Размер текста в чатах: ${settings.fontSizeSp.toInt()}.sp",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
                Slider(
                    value = settings.fontSizeSp,
                    onValueChange = { value -> onUpdateSettings { it.copy(fontSizeSp = value) } },
                    valueRange = 12f..20f,
                )
                Spacer(Modifier.height(4.dp))
                Text("Форма аватаров", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AvatarShape.entries.forEach { shape ->
                        FilterChip(
                            selected = settings.avatarShape == shape,
                            onClick = { onUpdateSettings { it.copy(avatarShape = shape) } },
                            label = { Text(shape.label, fontSize = 12.sp) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cs.surfaceContainerLowest,
        border = androidx.compose.foundation.BorderStroke(
            width = 0.8.dp,
            color = cs.outlineVariant.copy(alpha = 0.58f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = cs.primary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier,
        )
    }
}
