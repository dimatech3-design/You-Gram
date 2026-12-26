package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MUSIC_CATALOG
import com.example.data.model.MusicTrack
import com.example.data.model.YouTgSettings
import com.example.ui.theme.AvatarPairs
import com.example.ui.viewmodel.MusicPlayerState

private val MUSIC_CATEGORIES = listOf("Все", "Lo-Fi", "Вечер", "Фокус", "Чилл", "Любимые", "Мои")

@Composable
fun MusicScreen(
    playerState: MusicPlayerState,
    settings: YouTgSettings,
    onPlayTrack: (MusicTrack) -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleLike: (String) -> Unit,
    onAddLocalAudio: (Uri) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    var selectedCategory by remember { mutableStateOf("Все") }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            onAddLocalAudio(uri)
        }
    }

    val allTracks = remember(playerState.localTracks) {
        playerState.localTracks + MUSIC_CATALOG
    }
    val likedIds = remember(settings.likedTrackIdsCsv) { settings.likedTrackIdsSet() }
    val recentTracks = remember(settings.recentTrackIdsCsv, allTracks) {
        val byId = allTracks.associateBy { it.id }
        settings.recentTrackIdsList().mapNotNull { byId[it] }
    }
    val recommendedTracks = remember(selectedCategory, allTracks, likedIds) {
        when (selectedCategory) {
            "Все" -> allTracks
            "Любимые" -> allTracks.filter { it.id in likedIds }
            "Мои" -> allTracks.filter { it.localUri != null }
            else -> allTracks.filter { it.category == selectedCategory }
        }
    }

    val currentTrack = playerState.currentTrack ?: allTracks.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(cs.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 124.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Музыка",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onBackground,
                    )
                    Text(
                        text = "Плеер · Недавнее · Рекомендации",
                        fontSize = 12.sp,
                        color = cs.onSurfaceVariant,
                    )
                }
                FilledTonalButton(
                    onClick = { audioPicker.launch("audio/*") },
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("music_add_local_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Добавить", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (currentTrack != null) {
            item {
                NowPlayingHeroCard(
                    track = currentTrack,
                    isPlaying = playerState.isPlaying,
                    positionSec = playerState.positionSec,
                    durationSec = playerState.durationSec,
                    isShuffle = playerState.isShuffle,
                    isRepeatOne = playerState.isRepeatOne,
                    isLiked = currentTrack.id in likedIds,
                    onTogglePlayPause = onTogglePlayPause,
                    onSeekTo = onSeekTo,
                    onNext = onNext,
                    onPrev = onPrev,
                    onToggleShuffle = onToggleShuffle,
                    onToggleRepeat = onToggleRepeat,
                    onToggleLike = { onToggleLike(currentTrack.id) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        if (recentTracks.isNotEmpty()) {
            item {
                Spacer(Modifier.height(22.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Недавно слушали",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onBackground,
                    )
                }
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(recentTracks, key = { "recent_${it.id}" }) { track ->
                        val active = currentTrack?.id == track.id
                        RecentTrackCard(
                            track = track,
                            isActive = active,
                            isPlaying = active && playerState.isPlaying,
                            onClick = {
                                if (active) onTogglePlayPause() else onPlayTrack(track)
                            },
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = null,
                        tint = cs.primary,
                        modifier = Modifier.size(19.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Рекомендации",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = cs.onBackground,
                    )
                }
                Text(
                    text = "${recommendedTracks.size} треков",
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(MUSIC_CATEGORIES) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category, fontSize = 12.5.sp) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("music_filter_$category"),
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
        }

        if (recommendedTracks.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = cs.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = cs.onSurfaceVariant,
                            modifier = Modifier.size(32.dp),
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (selectedCategory == "Мои") {
                                "Добавьте аудиофайл с устройства"
                            } else {
                                "В этой подборке пока пусто"
                            },
                            fontWeight = FontWeight.SemiBold,
                            color = cs.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (selectedCategory == "Мои") {
                                "Нажмите «Добавить» выше, чтобы слушать свои MP3/M4A треки."
                            } else {
                                "Нажмите на сердечко у понравившихся треков."
                            },
                            fontSize = 12.sp,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(recommendedTracks, key = { "rec_${it.id}" }) { track ->
                val isCurrent = currentTrack?.id == track.id
                RecommendationTrackRow(
                    track = track,
                    isCurrent = isCurrent,
                    isPlaying = isCurrent && playerState.isPlaying,
                    isLiked = track.id in likedIds,
                    onClick = {
                        if (isCurrent) onTogglePlayPause() else onPlayTrack(track)
                    },
                    onToggleLike = { onToggleLike(track.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
        }

        item {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Встроенная подборка работает как демо-плеер. Свои аудиофайлы можно добавить кнопкой «Добавить» — они проигрываются с устройства.",
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = cs.onSurfaceVariant.copy(alpha = 0.85f),
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

@Composable
private fun NowPlayingHeroCard(
    track: MusicTrack,
    isPlaying: Boolean,
    positionSec: Int,
    durationSec: Int,
    isShuffle: Boolean,
    isRepeatOne: Boolean,
    isLiked: Boolean,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Int) -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onToggleLike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val pair = AvatarPairs[track.coverHueIndex.mod(AvatarPairs.size)]
    val safeDuration = durationSec.coerceAtLeast(1)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = cs.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.linearGradient(
                listOf(pair.first.copy(alpha = 0.45f), cs.outlineVariant.copy(alpha = 0.4f))
            ),
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("music_player_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            pair.first.copy(alpha = 0.16f),
                            cs.surfaceContainerHigh,
                        )
                    )
                )
                .padding(18.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    VinylCoverDisc(
                        hueIndex = track.coverHueIndex,
                        isPlaying = isPlaying,
                        size = 86.dp,
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = cs.primaryContainer.copy(alpha = 0.85f),
                            ) {
                                Text(
                                    text = if (track.localUri != null) "Локальный файл" else "${track.category} · Демо",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cs.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                            if (isPlaying) {
                                EqualizerBars(color = cs.primary)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = cs.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = track.artist,
                            fontSize = 13.5.sp,
                            color = cs.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onToggleLike,
                        modifier = Modifier.testTag("music_like_current"),
                    ) {
                        Icon(
                            imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isLiked) "Убрать из любимых" else "В любимые",
                            tint = if (isLiked) Color(0xFFFF6B81) else cs.onSurfaceVariant,
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Slider(
                    value = positionSec.coerceIn(0, safeDuration).toFloat(),
                    onValueChange = { onSeekTo(it.toInt()) },
                    valueRange = 0f..safeDuration.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = cs.primary,
                        activeTrackColor = cs.primary,
                        inactiveTrackColor = cs.surfaceContainerHighest,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formatDuration(positionSec),
                        fontSize = 11.sp,
                        color = cs.onSurfaceVariant,
                    )
                    Text(
                        text = formatDuration(safeDuration),
                        fontSize = 11.sp,
                        color = cs.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onToggleShuffle) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = "Перемешать",
                            tint = if (isShuffle) cs.primary else cs.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onPrev) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = "Предыдущий трек",
                            tint = cs.onSurface,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Surface(
                        onClick = onTogglePlayPause,
                        shape = CircleShape,
                        color = cs.primary,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .size(58.dp)
                            .testTag("music_play_pause_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Пауза" else "Играть",
                                tint = cs.onPrimary,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                    IconButton(onClick = onNext) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Следующий трек",
                            tint = cs.onSurface,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    IconButton(onClick = onToggleRepeat) {
                        Icon(
                            imageVector = if (isRepeatOne) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = "Повтор трека",
                            tint = if (isRepeatOne) cs.primary else cs.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VinylCoverDisc(
    hueIndex: Int,
    isPlaying: Boolean,
    size: Dp,
) {
    val pair = AvatarPairs[hueIndex.mod(AvatarPairs.size)]
    val rotation = if (isPlaying) {
        val infinite = rememberInfiniteTransition(label = "vinylSpin")
        val angle by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "vinylAngle",
        )
        angle
    } else 0f

    Box(
        modifier = Modifier
            .size(size)
            .rotate(rotation)
            .shadow(elevation = 8.dp, shape = CircleShape)
            .clip(CircleShape)
            .background(
                Brush.sweepGradient(
                    listOf(pair.first, pair.second, Color(0xFF211812), pair.first)
                )
            )
            .border(2.dp, Color.White.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.68f)
                .clip(CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
        )
        Box(
            modifier = Modifier
                .size(size * 0.34f)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(pair.first, pair.second)))
                .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(size * 0.11f)
                    .clip(CircleShape)
                    .background(Color(0xFF1A140F)),
            )
        }
    }
}

@Composable
private fun RecentTrackCard(
    track: MusicTrack,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val pair = AvatarPairs[track.coverHueIndex.mod(AvatarPairs.size)]
    val borderColor by animateColorAsState(
        targetValue = if (isActive) cs.primary else Color.Transparent,
        label = "recentBorder",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (isActive) cs.primaryContainer.copy(alpha = 0.48f) else cs.surfaceContainerHigh,
        border = BorderStroke(1.5.dp, borderColor),
        modifier = Modifier
            .width(138.dp)
            .testTag("music_recent_${track.id}"),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(listOf(pair.first, pair.second))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(34.dp),
                )
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.35f),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp),
                ) {
                    Text(
                        text = formatDuration(track.durationSec),
                        fontSize = 9.5.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = track.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = cs.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artist,
                fontSize = 11.sp,
                color = cs.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecommendationTrackRow(
    track: MusicTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isLiked: Boolean,
    onClick: () -> Unit,
    onToggleLike: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val pair = AvatarPairs[track.coverHueIndex.mod(AvatarPairs.size)]

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (isCurrent) cs.primaryContainer.copy(alpha = 0.45f) else cs.surfaceContainerLow,
        border = if (isCurrent) BorderStroke(1.dp, cs.primary.copy(alpha = 0.4f)) else null,
        modifier = modifier
            .fillMaxWidth()
            .testTag("music_track_${track.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(pair.first, pair.second))),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when {
                        isPlaying -> Icons.Rounded.GraphicEq
                        isCurrent -> Icons.Rounded.Pause
                        else -> Icons.Rounded.PlayArrow
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    fontSize = 14.5.sp,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isCurrent) cs.primary else cs.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${track.artist} · ${if (track.localUri != null) "С устройства" else track.category}",
                    fontSize = 12.sp,
                    color = cs.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = formatDuration(track.durationSec),
                fontSize = 11.5.sp,
                color = cs.onSurfaceVariant,
                modifier = Modifier.padding(end = 4.dp),
            )
            IconButton(onClick = onToggleLike) {
                Icon(
                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = if (isLiked) "Убрать из любимых" else "Добавить в любимые",
                    tint = if (isLiked) Color(0xFFFF6B81) else cs.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
fun MiniMusicPlayer(
    playerState: MusicPlayerState,
    onOpenMusic: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val track = playerState.currentTrack ?: return
    val cs = MaterialTheme.colorScheme
    val pair = AvatarPairs[track.coverHueIndex.mod(AvatarPairs.size)]
    val progress = (playerState.positionSec.toFloat() / playerState.durationSec.coerceAtLeast(1).toFloat())
        .coerceIn(0f, 1f)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cs.surfaceContainerHighest.copy(alpha = 0.96f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .clickable(onClick = onOpenMusic)
            .testTag("mini_music_player"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(pair.first, pair.second))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = cs.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${track.artist} · ${formatDuration(playerState.positionSec)}",
                        fontSize = 11.sp,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onTogglePlayPause) {
                    Icon(
                        imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playerState.isPlaying) "Пауза" else "Играть",
                        tint = cs.primary,
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Закрыть плеер",
                        tint = cs.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress },
                color = cs.primary,
                trackColor = cs.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
            )
        }
    }
}

@Composable
private fun EqualizerBars(color: Color) {
    val infinite = rememberInfiniteTransition(label = "eqBars")
    val bar1 by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq1",
    )
    val bar2 by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(520, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq2",
    )
    val bar3 by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(380, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "eq3",
    )

    Row(
        modifier = Modifier.height(14.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .fillMaxHeight(fraction)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

private fun formatDuration(totalSec: Int): String {
    val safe = totalSec.coerceAtLeast(0)
    val min = safe / 60
    val sec = safe % 60
    return "%d:%02d".format(min, sec)
}
