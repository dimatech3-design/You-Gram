package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.YouTgSettings
import com.example.ui.theme.GhostAccent

@Composable
fun QuickActionPanel(
    visible: Boolean,
    settings: YouTgSettings,
    onToggleGhost: () -> Unit,
    onToggleAmoled: () -> Unit,
    onCyclePalette: () -> Unit,
    onOpenSaved: () -> Unit,
    onMarkAllRead: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuickPanelChip(
                label = if (settings.ghostModeEnabled) "Призрак ON" else "Призрак",
                icon = Icons.Rounded.VisibilityOff,
                active = settings.ghostModeEnabled,
                onClick = onToggleGhost,
                testTag = "quick_ghost",
                useGhostAccent = settings.ghostModeEnabled,
            )
            QuickPanelChip(
                label = if (settings.amoledBlack) "AMOLED ON" else "AMOLED",
                icon = Icons.Rounded.Contrast,
                active = settings.amoledBlack,
                onClick = onToggleAmoled,
                testTag = "quick_amoled",
            )
            QuickPanelChip(
                label = settings.palette.title,
                icon = Icons.Rounded.Palette,
                active = false,
                onClick = onCyclePalette,
                testTag = "quick_palette",
            )
            QuickPanelChip(
                label = "Избранное",
                icon = Icons.Rounded.Bookmark,
                active = false,
                onClick = onOpenSaved,
                testTag = "quick_saved",
            )
            QuickPanelChip(
                label = "Прочитать всё",
                icon = Icons.Rounded.DoneAll,
                active = false,
                onClick = onMarkAllRead,
                testTag = "quick_mark_read",
            )
        }
    }
}

@Composable
private fun QuickPanelChip(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    testTag: String,
    useGhostAccent: Boolean = false,
) {
    val cs = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = when {
            useGhostAccent -> GhostAccent.copy(alpha = 0.20f)
            active -> cs.primaryContainer
            else -> cs.surfaceContainerLowest.copy(alpha = 0.92f)
        },
        label = "qpBg",
    )
    val fg by animateColorAsState(
        targetValue = when {
            useGhostAccent -> GhostAccent
            active -> cs.onPrimaryContainer
            else -> cs.onSurface
        },
        label = "qpFg",
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = bg,
        tonalElevation = if (active) 2.dp else 0.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 0.8.dp,
            color = if (active) cs.primary.copy(alpha = 0.42f) else cs.outlineVariant.copy(alpha = 0.58f),
        ),
        modifier = Modifier.testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(15.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}
