package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvatarShape
import com.example.data.model.ChatType
import com.example.ui.theme.AvatarPairs
import com.example.ui.theme.OnlineGreen
import com.example.ui.theme.StoryGradientEnd
import com.example.ui.theme.StoryGradientMid
import com.example.ui.theme.StoryGradientStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val avatarBitmapCache = object : LruCache<String, ImageBitmap>(120) {}

fun AvatarShape.toComposeShape(): Shape = when (this) {
    AvatarShape.CIRCLE -> CircleShape
    AvatarShape.SQUIRCLE -> RoundedCornerShape(30)
    AvatarShape.ROUNDED -> RoundedCornerShape(20)
}

@Composable
fun ChatAvatar(
    initials: String,
    hueIndex: Int,
    avatarShape: AvatarShape,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    isOnline: Boolean = false,
    hasStory: Boolean = false,
    storySeen: Boolean = false,
    chatType: ChatType = ChatType.PERSONAL,
    photoPath: String? = null,
) {
    val pair = AvatarPairs[hueIndex.mod(AvatarPairs.size)]
    val shape = avatarShape.toComposeShape()
    val outerPadding = if (hasStory) 3.dp else 0.dp

    val bitmap by produceState<ImageBitmap?>(
        initialValue = photoPath?.let { avatarBitmapCache.get(it) },
        key1 = photoPath,
    ) {
        if (photoPath.isNullOrBlank() || chatType == ChatType.SAVED) {
            value = null
            return@produceState
        }
        avatarBitmapCache.get(photoPath)?.let {
            value = it
            return@produceState
        }
        value = withContext(Dispatchers.IO) {
            runCatching {
                val f = File(photoPath)
                if (f.exists() && f.length() > 0L) {
                    BitmapFactory.decodeFile(photoPath)?.asImageBitmap()?.also {
                        avatarBitmapCache.put(photoPath, it)
                    }
                } else null
            }.getOrNull()
        }
    }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (hasStory) {
                        Modifier.border(
                            width = 2.dp,
                            brush = if (storySeen) {
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.outlineVariant,
                                        MaterialTheme.colorScheme.outline,
                                    )
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(StoryGradientStart, StoryGradientMid, StoryGradientEnd)
                                )
                            },
                            shape = shape,
                        )
                    } else Modifier
                )
                .padding(outerPadding)
                .clip(shape)
                .background(Brush.linearGradient(listOf(pair.first, pair.second))),
            contentAlignment = Alignment.Center,
        ) {
            when {
                chatType == ChatType.SAVED -> {
                    Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = "Избранное",
                        tint = Color.White,
                        modifier = Modifier.size(size * 0.46f),
                    )
                }
                bitmap != null -> {
                    Image(
                        bitmap = bitmap!!,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                else -> {
                    Text(
                        text = initials.take(2),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.34f).sp,
                    )
                }
            }
        }

        if (isOnline && chatType != ChatType.SAVED) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-1).dp, y = (-1).dp)
                    .size(if (size >= 48.dp) 14.dp else 11.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(OnlineGreen)
            )
        }
    }
}
