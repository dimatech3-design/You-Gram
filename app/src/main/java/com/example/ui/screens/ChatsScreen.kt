package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatFolder
import com.example.data.model.ChatItem
import com.example.data.model.FolderTabsStyle
import com.example.data.model.TopBarStyle
import com.example.data.model.YouTgSettings
import com.example.ui.components.AnimatedPremiumBadge
import com.example.ui.components.ChatAvatar
import com.example.ui.components.ChatListRow
import com.example.ui.components.QuickActionPanel
import com.example.ui.theme.BodyFontFamily
import com.example.ui.theme.GhostAccent

@Composable
fun ChatsScreen(
    chats: List<ChatItem>,
    allChats: List<ChatItem>,
    selectedFolder: ChatFolder,
    searchQuery: String,
    isSearchActive: Boolean,
    settings: YouTgSettings,
    quickPanelExpanded: Boolean,
    onOpenDrawer: () -> Unit,
    onSelectFolder: (ChatFolder) -> Unit,
    onSearchActiveChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleQuickPanel: () -> Unit,
    onToggleGhost: () -> Unit,
    onToggleAmoled: () -> Unit,
    onCyclePalette: () -> Unit,
    onOpenChat: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onMarkStorySeen: (String) -> Unit,
    onTogglePin: (ChatItem) -> Unit,
    onToggleMute: (ChatItem) -> Unit,
    onToggleArchive: (ChatItem) -> Unit,
    onDeleteChat: (String) -> Unit,
    onNewChatClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val storyChats = allChats.filter { it.hasStory && !it.isArchived }
    val archivedCount = allChats.count { it.isArchived }

    val archiveLabel = when {
        archivedCount % 100 in 11..14 -> "$archivedCount скрытых чатов"
        archivedCount % 10 == 1 -> "$archivedCount скрытый чат"
        archivedCount % 10 in 2..4 -> "$archivedCount скрытых чата"
        else -> "$archivedCount скрытых чатов"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(
                        cs.surfaceContainerLow.copy(alpha = 0.72f),
                        cs.background,
                        cs.background,
                    )
                )
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            // Customizable Header / Top Bar ("Панелька шапки")
            when (settings.topBarStyle) {
                TopBarStyle.SEARCH_PILL -> {
                    SearchPillHeader(
                        query = searchQuery,
                        settings = settings,
                        onQueryChange = onSearchQueryChange,
                        onOpenDrawer = onOpenDrawer,
                        onToggleGhost = onToggleGhost,
                        onCyclePalette = onCyclePalette,
                    )
                }
                TopBarStyle.COMPACT -> {
                    StandardChatsHeader(
                        compact = true,
                        isSearchActive = isSearchActive,
                        searchQuery = searchQuery,
                        settings = settings,
                        quickPanelExpanded = quickPanelExpanded,
                        onOpenDrawer = onOpenDrawer,
                        onSearchActiveChange = onSearchActiveChange,
                        onSearchQueryChange = onSearchQueryChange,
                        onToggleQuickPanel = onToggleQuickPanel,
                        onToggleGhost = onToggleGhost,
                        onCyclePalette = onCyclePalette,
                    )
                }
                TopBarStyle.WITH_FOLDERS -> {
                    StandardChatsHeader(
                        compact = false,
                        isSearchActive = isSearchActive,
                        searchQuery = searchQuery,
                        settings = settings,
                        quickPanelExpanded = quickPanelExpanded,
                        onOpenDrawer = onOpenDrawer,
                        onSearchActiveChange = onSearchActiveChange,
                        onSearchQueryChange = onSearchQueryChange,
                        onToggleQuickPanel = onToggleQuickPanel,
                        onToggleGhost = onToggleGhost,
                        onCyclePalette = onCyclePalette,
                    )
                }
            }

            // Collapsible Quick Action Panel ("Быстрая панель")
            QuickActionPanel(
                visible = settings.showQuickPanel && quickPanelExpanded && !isSearchActive,
                settings = settings,
                onToggleGhost = onToggleGhost,
                onToggleAmoled = onToggleAmoled,
                onCyclePalette = onCyclePalette,
                onOpenSaved = { onOpenChat("saved") },
                onMarkAllRead = onMarkAllRead,
            )

            // Stories strip
            AnimatedVisibility(visible = settings.showStoriesRow && storyChats.isNotEmpty() && !isSearchActive && selectedFolder == ChatFolder.ALL) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    storyChats.forEach { chat ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(56.dp)
                                .clickable {
                                    onMarkStorySeen(chat.id)
                                    onOpenChat(chat.id)
                                },
                        ) {
                            ChatAvatar(
                                initials = chat.avatarInitials,
                                hueIndex = chat.avatarHueIndex,
                                avatarShape = settings.avatarShape,
                                size = 48.dp,
                                hasStory = true,
                                storySeen = chat.storySeen,
                                chatType = chat.type,
                                photoPath = chat.avatarPath,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = chat.title.substringBefore(" "),
                                fontSize = 10.sp,
                                color = cs.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Customizable Folder Tabs
            if (!isSearchActive) {
                FolderTabsBar(
                    selected = selectedFolder,
                    style = settings.folderTabsStyle,
                    allChats = allChats,
                    onSelect = onSelectFolder,
                )
            }

            // Chat list
            if (chats.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = cs.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(54.dp),
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Ничего не найдено", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Попробуйте другой запрос или переключите папку",
                            style = MaterialTheme.typography.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(top = 0.dp, bottom = 116.dp),
                ) {
                    if (selectedFolder == ChatFolder.ALL && archivedCount > 0 && !isSearchActive) {
                        item(key = "archive_row") {
                            Surface(
                                onClick = { onSelectFolder(ChatFolder.ARCHIVE) },
                                shape = RoundedCornerShape(20.dp),
                                color = cs.surfaceContainerLowest.copy(alpha = 0.92f),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 0.8.dp,
                                    color = cs.outlineVariant.copy(alpha = 0.6f),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(cs.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            Icons.Rounded.Archive,
                                            contentDescription = null,
                                            tint = cs.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Архив чатов", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = cs.onSurface)
                                        Text(archiveLabel, fontSize = 12.sp, color = cs.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    items(chats, key = { it.id }) { chat ->
                        ChatListRow(
                            chat = chat,
                            settings = settings,
                            onClick = { onOpenChat(chat.id) },
                            onTogglePin = { onTogglePin(chat) },
                            onToggleMute = { onToggleMute(chat) },
                            onToggleArchive = { onToggleArchive(chat) },
                            onDelete = { onDeleteChat(chat.id) },
                        )
                    }
                }
            }
        }

        // Floating New Chat Button hovering above bottom dock
        FloatingActionButton(
            onClick = onNewChatClick,
            shape = RoundedCornerShape(20.dp),
            containerColor = cs.primary,
            contentColor = cs.onPrimary,
            elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(
                defaultElevation = 4.dp,
                pressedElevation = 6.dp,
            ),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 18.dp, bottom = 102.dp)
                .testTag("fab_new_chat"),
        ) {
            Icon(Icons.Rounded.Create, contentDescription = "Новый чат")
        }
    }
}

@Composable
private fun StandardChatsHeader(
    compact: Boolean,
    isSearchActive: Boolean,
    searchQuery: String,
    settings: YouTgSettings,
    quickPanelExpanded: Boolean,
    onOpenDrawer: () -> Unit,
    onSearchActiveChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleQuickPanel: () -> Unit,
    onToggleGhost: () -> Unit,
    onCyclePalette: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("btn_open_drawer")) {
            Icon(Icons.Rounded.Menu, contentDescription = "Открыть меню")
        }
        if (isSearchActive) {
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text("Поиск чатов…", color = cs.onSurfaceVariant, fontSize = 16.sp)
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = cs.onSurface, fontSize = 16.sp, fontFamily = BodyFontFamily),
                    cursorBrush = SolidColor(cs.primary),
                    modifier = Modifier.fillMaxWidth().testTag("search_input"),
                )
            }
            IconButton(onClick = { onSearchActiveChange(false) }) {
                Icon(Icons.Rounded.Close, contentDescription = "Закрыть поиск")
            }
        } else {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(cs.primary)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "You Gram",
                    style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = cs.onSurface,
                )
                if (settings.visualPremiumEnabled) {
                    Spacer(Modifier.width(6.dp))
                    AnimatedPremiumBadge(
                        iconKey = settings.visualPremiumEmoji,
                        size = if (compact) 20.dp else 24.dp,
                        showHalo = true,
                    )
                }
                if (settings.ghostModeEnabled) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = onToggleGhost,
                        shape = RoundedCornerShape(12.dp),
                        color = GhostAccent.copy(alpha = 0.2f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = GhostAccent, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Призрак", color = GhostAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (settings.showQuickPanel) {
                IconButton(onClick = onToggleQuickPanel) {
                    Icon(
                        if (quickPanelExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = "Быстрая панель",
                    )
                }
            }
            IconButton(onClick = onCyclePalette, modifier = Modifier.testTag("btn_cycle_palette")) {
                Icon(Icons.Rounded.Palette, contentDescription = "Сменить тему", tint = cs.primary)
            }
            IconButton(onClick = { onSearchActiveChange(true) }, modifier = Modifier.testTag("btn_search")) {
                Icon(Icons.Rounded.Search, contentDescription = "Поиск")
            }
        }
    }
}

@Composable
private fun SearchPillHeader(
    query: String,
    settings: YouTgSettings,
    onQueryChange: (String) -> Unit,
    onOpenDrawer: () -> Unit,
    onToggleGhost: () -> Unit,
    onCyclePalette: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(50),
        color = cs.surfaceContainerLowest.copy(alpha = 0.96f),
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 0.9.dp,
            color = cs.outlineVariant.copy(alpha = 0.65f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 5.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onOpenDrawer, modifier = Modifier.testTag("btn_open_drawer")) {
                Icon(Icons.Rounded.Menu, contentDescription = "Открыть меню")
            }
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text("Поиск в You Gram…", color = cs.onSurfaceVariant, fontSize = 15.sp)
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(color = cs.onSurface, fontSize = 15.sp, fontFamily = BodyFontFamily),
                    cursorBrush = SolidColor(cs.primary),
                    modifier = Modifier.fillMaxWidth().testTag("search_pill_input"),
                )
            }
            IconButton(onClick = onToggleGhost) {
                Icon(
                    Icons.Rounded.VisibilityOff,
                    contentDescription = "Режим призрака",
                    tint = if (settings.ghostModeEnabled) GhostAccent else cs.onSurfaceVariant,
                )
            }
            IconButton(onClick = onCyclePalette) {
                Icon(Icons.Rounded.Palette, contentDescription = "Сменить тему", tint = cs.primary)
            }
        }
    }
}

@Composable
private fun FolderTabsBar(
    selected: ChatFolder,
    style: FolderTabsStyle,
    allChats: List<ChatItem>,
    onSelect: (ChatFolder) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    fun unreadFor(folder: ChatFolder): Int = when (folder) {
        ChatFolder.ALL -> allChats.filter { !it.isArchived }.sumOf { it.unreadCount }
        ChatFolder.PERSONAL -> allChats.filter { !it.isArchived && it.type.name == "PERSONAL" }.sumOf { it.unreadCount }
        ChatFolder.GROUPS -> allChats.filter { !it.isArchived && it.type.name == "GROUP" }.sumOf { it.unreadCount }
        ChatFolder.CHANNELS -> allChats.filter { !it.isArchived && it.type.name == "CHANNEL" }.sumOf { it.unreadCount }
        ChatFolder.BOTS -> allChats.filter { !it.isArchived && it.type.name == "BOT" }.sumOf { it.unreadCount }
        ChatFolder.ARCHIVE -> allChats.filter { it.isArchived }.sumOf { it.unreadCount }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        ChatFolder.entries.forEach { folder ->
            val isSelected = selected == folder
            val count = unreadFor(folder)
            when (style) {
                FolderTabsStyle.INDICATOR -> {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelect(folder) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = folder.label,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) cs.primary else cs.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .width(28.dp)
                                .height(3.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) cs.primary else cs.surface.copy(alpha = 0f))
                        )
                    }
                }
                FolderTabsStyle.PILLS, FolderTabsStyle.COUNTERS -> {
                    Surface(
                        onClick = { onSelect(folder) },
                        shape = RoundedCornerShape(50),
                        color = if (isSelected) cs.primary else cs.surfaceContainerLowest.copy(alpha = 0.9f),
                        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(
                            width = 0.8.dp,
                            color = cs.outlineVariant.copy(alpha = 0.58f),
                        ),
                        modifier = Modifier.testTag("folder_${folder.id}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = folder.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSelected) cs.onPrimary else cs.onSurfaceVariant,
                            )
                            if (style == FolderTabsStyle.COUNTERS && count > 0) {
                                Spacer(Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isSelected) cs.onPrimary.copy(alpha = 0.24f) else cs.primary.copy(alpha = 0.2f))
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                ) {
                                    Text(
                                        text = "$count",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) cs.onPrimary else cs.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
