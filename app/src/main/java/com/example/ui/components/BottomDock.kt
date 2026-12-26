package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BottomBarStyle
import com.example.data.model.MainDestination
import com.example.data.model.ThemeMode
import kotlin.math.abs
import kotlin.math.roundToInt

private data class NavTabItem(
    val destination: MainDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val NAV_ITEMS = listOf(
    NavTabItem(MainDestination.CHATS, Icons.Rounded.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_chats"),
    NavTabItem(MainDestination.CALLS, Icons.Rounded.Call, Icons.Outlined.Call, "nav_calls"),
    NavTabItem(MainDestination.MUSIC, Icons.Rounded.MusicNote, Icons.Outlined.MusicNote, "nav_music"),
    NavTabItem(MainDestination.SETTINGS, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
    NavTabItem(MainDestination.PROFILE, Icons.Rounded.Person, Icons.Outlined.PersonOutline, "nav_profile"),
)

@Composable
fun YouTgBottomDock(
    current: MainDestination,
    style: BottomBarStyle,
    showLabels: Boolean,
    unreadCount: Int,
    onSelect: (MainDestination) -> Unit,
    modifier: Modifier = Modifier,
    liquidGlassEnabled: Boolean = false,
    glassIntensity: Float = 0.72f,
    themeMode: ThemeMode = ThemeMode.DARK,
) {
    val cs = MaterialTheme.colorScheme
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    when (style) {
        BottomBarStyle.STANDARD_M3 -> {
            NavigationBar(
                modifier = modifier,
                containerColor = cs.surfaceContainer,
                tonalElevation = 3.dp,
            ) {
                NAV_ITEMS.forEach { item ->
                    val selected = current == item.destination
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelect(item.destination) },
                        modifier = Modifier.testTag(item.testTag),
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (item.destination == MainDestination.CHATS && unreadCount > 0) {
                                        Badge(containerColor = cs.primary, contentColor = cs.onPrimary) {
                                            Text(if (unreadCount > 99) "99+" else "$unreadCount")
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.destination.label,
                                )
                            }
                        },
                        label = if (showLabels) {
                            { Text(item.destination.label, maxLines = 1, fontSize = 11.sp) }
                        } else null,
                        alwaysShowLabel = showLabels,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = cs.onPrimaryContainer,
                            selectedTextColor = cs.onSurface,
                            indicatorColor = cs.primaryContainer,
                            unselectedIconColor = cs.onSurfaceVariant,
                            unselectedTextColor = cs.onSurfaceVariant,
                        ),
                    )
                }
            }
        }

        BottomBarStyle.FLOATING_PILL, BottomBarStyle.COMPACT_ICONS -> {
            val compact = style == BottomBarStyle.COMPACT_ICONS
            val selectedIndex = NAV_ITEMS.indexOfFirst { it.destination == current }.coerceAtLeast(0)
            var isDragging by remember { mutableStateOf(false) }
            var dragIndex by remember { mutableFloatStateOf(selectedIndex.toFloat()) }

            val targetIndex = if (isDragging) dragIndex else selectedIndex.toFloat()
            val animatedIndex by animateFloatAsState(
                targetValue = targetIndex,
                animationSpec = if (isDragging) {
                    spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessHigh)
                } else {
                    spring(dampingRatio = 0.62f, stiffness = 340f)
                },
                label = "liquidLensPosition",
            )

            // Morph stretch like iOS 26 Liquid Glass when sliding fast between tabs
            val distance = abs(animatedIndex - selectedIndex.toFloat())
            val stretchFactor = (distance.coerceAtMost(1.2f) * 0.24f) + if (isDragging) 0.08f else 0f
            val dockHeight = if (compact || !showLabels) 58.dp else 66.dp
            val outerShape = CircleShape

            val glassAlpha = glassIntensity.coerceIn(0.35f, 0.96f)
            val glassFill = if (liquidGlassEnabled) {
                Brush.verticalGradient(
                    listOf(
                        (if (isDark) cs.surfaceContainerHighest else cs.surfaceContainerLowest).copy(alpha = (glassAlpha + 0.08f).coerceAtMost(0.95f)),
                        cs.surfaceContainerHigh.copy(alpha = (glassAlpha - 0.12f).coerceAtLeast(0.32f)),
                    )
                )
            } else {
                Brush.verticalGradient(
                    listOf(
                        cs.surfaceContainerLowest.copy(alpha = 0.98f),
                        cs.surfaceContainerLow.copy(alpha = 0.96f),
                    )
                )
            }
            val glassBorder = if (liquidGlassEnabled) {
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = if (isDark) 0.34f else 0.90f),
                        cs.primary.copy(alpha = if (isDark) 0.24f else 0.18f),
                        Color.White.copy(alpha = if (isDark) 0.10f else 0.42f),
                    )
                )
            } else {
                Brush.verticalGradient(
                    listOf(cs.outlineVariant.copy(alpha = 0.72f), cs.outlineVariant.copy(alpha = 0.48f))
                )
            }

            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = if (compact) 28.dp else 14.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dockHeight)
                        .shadow(
                            elevation = if (isDark) 16.dp else 10.dp,
                            shape = outerShape,
                            ambientColor = cs.primary.copy(alpha = if (isDark) 0.20f else 0.14f),
                            spotColor = Color.Black.copy(alpha = if (isDark) 0.48f else 0.12f),
                        )
                        .clip(outerShape)
                        .background(glassFill)
                        .border(width = 1.dp, brush = glassBorder, shape = outerShape)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                ) {
                    val density = LocalDensity.current
                    val totalWidthPx = with(density) { maxWidth.toPx() }
                    val tabWidthDp = maxWidth / NAV_ITEMS.size
                    val tabWidthPx = totalWidthPx / NAV_ITEMS.size

                    // Interactive finger scrubbing across the Liquid Glass dock
                    val scrubModifier = Modifier.pointerInput(NAV_ITEMS.size, tabWidthPx) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                dragIndex = ((offset.x / tabWidthPx) - 0.5f).coerceIn(0f, (NAV_ITEMS.size - 1).toFloat())
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val next = ((change.position.x / tabWidthPx) - 0.5f).coerceIn(0f, (NAV_ITEMS.size - 1).toFloat())
                                dragIndex = next
                            },
                            onDragEnd = {
                                val target = dragIndex.roundToInt().coerceIn(0, NAV_ITEMS.size - 1)
                                isDragging = false
                                onSelect(NAV_ITEMS[target].destination)
                            },
                            onDragCancel = {
                                isDragging = false
                            },
                        )
                    }

                    // Single fluid morphing Liquid Glass Lens bubble
                    val lensWidth = tabWidthDp * (1f + stretchFactor)
                    val lensExtraPx = with(density) { (lensWidth - tabWidthDp).toPx() }
                    val lensOffsetX = (animatedIndex * tabWidthPx - lensExtraPx / 2f)
                        .coerceIn(0f, (totalWidthPx - tabWidthPx - lensExtraPx).coerceAtLeast(0f))

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(lensOffsetX.roundToInt(), 0) }
                            .width(lensWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleY = if (isDragging) 1.07f else (1f - (stretchFactor * 0.14f))
                            }
                            .clip(CircleShape)
                            .background(
                                if (liquidGlassEnabled) {
                                    Brush.verticalGradient(
                                        listOf(
                                            cs.primary.copy(alpha = if (isDark) 0.34f else 0.22f),
                                            cs.primaryContainer.copy(alpha = if (isDark) 0.62f else 0.78f),
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(listOf(cs.primaryContainer, cs.primaryContainer))
                                }
                            )
                            .then(
                                if (liquidGlassEnabled) {
                                    Modifier.border(
                                        width = 1.dp,
                                        brush = Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = if (isDark) 0.45f else 0.92f),
                                                cs.primary.copy(alpha = 0.20f),
                                            )
                                        ),
                                        shape = CircleShape,
                                    )
                                } else Modifier
                            )
                    ) {
                        if (liquidGlassEnabled) {
                            // Subtle top glass sheen reflection only in Liquid Glass theme mode
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.76f)
                                    .height(12.dp)
                                    .align(Alignment.TopCenter)
                                    .padding(top = 2.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.White.copy(alpha = if (isDark) 0.22f else 0.55f),
                                                Color.Transparent,
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    // Tabs row on top of the liquid glass lens
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .then(scrubModifier),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NAV_ITEMS.forEachIndexed { idx, item ->
                            val selected = current == item.destination
                            val closeness = (1f - abs(animatedIndex - idx)).coerceIn(0f, 1f)
                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()

                            val iconScale by animateFloatAsState(
                                targetValue = when {
                                    isPressed -> 0.86f
                                    selected -> 1.14f
                                    closeness > 0.45f -> 1.08f
                                    else -> 1.0f
                                },
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium,
                                ),
                                label = "iconBounce",
                            )
                            val iconTint by animateColorAsState(
                                targetValue = if (closeness > 0.48f) cs.onPrimaryContainer else cs.onSurfaceVariant,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "iconTint",
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = { onSelect(item.destination) },
                                    )
                                    .testTag(item.testTag),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(24.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (item.destination == MainDestination.CHATS && unreadCount > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(16.dp)
                                                        .clip(CircleShape)
                                                        .background(cs.primary),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = if (unreadCount > 9) "9+" else "$unreadCount",
                                                        color = cs.onPrimary,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (closeness > 0.5f) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.destination.label,
                                            tint = iconTint,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }
                                }
                                if (!compact && showLabels) {
                                    Text(
                                        text = item.destination.label,
                                        color = iconTint,
                                        fontSize = 10.sp,
                                        fontWeight = if (closeness > 0.5f) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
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
