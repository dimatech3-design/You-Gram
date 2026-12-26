package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.data.model.ChatWallpaper
import com.example.data.model.ThemeMode
import com.example.data.model.YouTgSettings

@Composable
fun ChatWallpaperBox(
    settings: YouTgSettings,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val cs = MaterialTheme.colorScheme

    Box(modifier = modifier.background(cs.background)) {
        when (settings.wallpaper) {
            ChatWallpaper.VANILLA_CREAM -> {
                val pureBlack = isDark && settings.amoledBlack
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val bgBrush = when {
                        pureBlack -> Brush.verticalGradient(listOf(Color.Black, Color.Black))
                        isDark -> Brush.verticalGradient(
                            listOf(
                                Color(0xFF1A1510),
                                Color(0xFF17130F),
                                Color(0xFF1D1711),
                            )
                        )
                        else -> Brush.verticalGradient(
                            listOf(
                                Color(0xFFFCF7EB),
                                Color(0xFFF6EEDB),
                                Color(0xFFFBF5E7),
                            )
                        )
                    }
                    drawRect(brush = bgBrush)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (isDark) Color(0xFF5C4321) else Color(0xFFF5DFB5)).copy(
                                    alpha = when {
                                        pureBlack -> 0.14f
                                        isDark -> 0.28f
                                        else -> 0.48f
                                    }
                                ),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.14f, size.height * 0.16f),
                            radius = size.maxDimension * 0.52f,
                        ),
                        radius = size.maxDimension * 0.52f,
                        center = Offset(size.width * 0.14f, size.height * 0.16f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (isDark) Color(0xFF4F3220) else Color(0xFFF6DEC7)).copy(
                                    alpha = when {
                                        pureBlack -> 0.12f
                                        isDark -> 0.26f
                                        else -> 0.46f
                                    }
                                ),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.88f, size.height * 0.55f),
                            radius = size.maxDimension * 0.48f,
                        ),
                        radius = size.maxDimension * 0.48f,
                        center = Offset(size.width * 0.88f, size.height * 0.55f),
                    )
                    if (!pureBlack) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    (if (isDark) Color(0xFF3E3323) else Color(0xFFFFFDF7)).copy(alpha = if (isDark) 0.22f else 0.60f),
                                    Color.Transparent,
                                ),
                                center = Offset(size.width * 0.35f, size.height * 0.90f),
                                radius = size.maxDimension * 0.44f,
                            ),
                            radius = size.maxDimension * 0.44f,
                            center = Offset(size.width * 0.35f, size.height * 0.90f),
                        )
                    }
                }
            }
            ChatWallpaper.CLEAN -> Unit
            ChatWallpaper.AURORA -> {
                Image(
                    painter = painterResource(R.drawable.img_wallpaper_aurora_1798017664056),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = if (isDark) 0.72f else 0.25f,
                )
            }
            ChatWallpaper.BREEZE -> {
                Image(
                    painter = painterResource(R.drawable.img_wallpaper_breeze_1798017663700),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alpha = if (isDark) 0.16f else 0.9f,
                )
            }
            ChatWallpaper.OCEAN_GRADIENT -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                if (isDark) listOf(Color(0xFF071B2E), Color(0xFF0D2E45), Color(0xFF0B1324))
                                else listOf(Color(0xFFE0F2FE), Color(0xFFCCFBF1), Color(0xFFF0F9FF))
                            )
                        )
                )
            }
            ChatWallpaper.SUNSET_GRADIENT -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                if (isDark) listOf(Color(0xFF28121E), Color(0xFF3A1A25), Color(0xFF151226))
                                else listOf(Color(0xFFFFEDD5), Color(0xFFFCE7F3), Color(0xFFEDE9FE))
                            )
                        )
                )
            }
            ChatWallpaper.DUSK_MESH -> {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = if (isDark) listOf(
                                    cs.primaryContainer.copy(alpha = 0.55f),
                                    cs.tertiaryContainer.copy(alpha = 0.28f),
                                    cs.background,
                                ) else listOf(
                                    cs.primaryContainer.copy(alpha = 0.7f),
                                    cs.tertiaryContainer.copy(alpha = 0.35f),
                                    cs.background,
                                )
                            )
                        )
                )
            }
        }
        content()
    }
}
