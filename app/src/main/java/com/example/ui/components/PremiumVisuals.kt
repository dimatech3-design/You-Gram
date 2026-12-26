package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * You Gram brand logo emblem with optional subtle breathing glow halo.
 */
@Composable
fun YouGramLogoBadge(
    modifier: Modifier = Modifier,
    size: Dp = 76.dp,
    animated: Boolean = true,
) {
    val cs = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(size * 0.28f)

    val pulse = if (animated) {
        val infinite = rememberInfiniteTransition(label = "logoPulse")
        val value by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "logoHalo",
        )
        value
    } else 0.5f

    Box(
        modifier = modifier.size(size + 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size + 10.dp)
                .graphicsLayer {
                    val s = 0.96f + 0.08f * pulse
                    scaleX = s
                    scaleY = s
                    alpha = 0.28f + 0.22f * pulse
                }
                .clip(shape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(cs.primary, cs.tertiary.copy(alpha = 0.35f), Color.Transparent)
                    )
                )
        )
        Box(
            modifier = Modifier
                .size(size)
                .shadow(
                    elevation = 10.dp,
                    shape = shape,
                    ambientColor = cs.primary.copy(alpha = 0.35f),
                    spotColor = Color.Black.copy(alpha = 0.4f),
                )
                .clip(shape)
                .background(Color(0xFF15100A))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.32f),
                            cs.primary.copy(alpha = 0.42f),
                            Color.White.copy(alpha = 0.08f),
                        )
                    ),
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_you_gram_fg_clean),
                contentDescription = "Логотип You Gram",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

/**
 * Animated Telegram-style Premium badge icon with iridescent gradient shimmer and floating sparkles.
 * Accepts either emoji key ("⭐", "💎", "👑", "🦋", "🔥", "✨") or semantic name.
 */
@Composable
fun AnimatedPremiumBadge(
    iconKey: String,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    showHalo: Boolean = true,
) {
    val infinite = rememberInfiniteTransition(label = "tgPremium")
    val shimmerShift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmerShift",
    )
    val floatPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatPhase",
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glowPulse",
    )

    val gradientColors = when (iconKey) {
        "💎", "diamond" -> listOf(
            Color(0xFF4ADEDE),
            Color(0xFF6B8BFF),
            Color(0xFFB56CFF),
            Color(0xFF4ADEDE),
        )
        "👑", "crown" -> listOf(
            Color(0xFFFFD86F),
            Color(0xFFFFA938),
            Color(0xFFFFE59A),
            Color(0xFFE08B1B),
        )
        "🦋", "butterfly" -> listOf(
            Color(0xFF7B8CFF),
            Color(0xFFC264FF),
            Color(0xFFFF79B0),
            Color(0xFF5CE1E6),
        )
        "🔥", "fire" -> listOf(
            Color(0xFFFFC145),
            Color(0xFFFF6B35),
            Color(0xFFFF3E7F),
            Color(0xFFFFD166),
        )
        "✨", "sparkle" -> listOf(
            Color(0xFFFFE7A0),
            Color(0xFFE6A7FF),
            Color(0xFF83C5FF),
            Color(0xFFFFE7A0),
        )
        else -> listOf( // Telegram Premium signature faceted star gradient
            Color(0xFF5BA8FF),
            Color(0xFF8D65FF),
            Color(0xFFE059D9),
            Color(0xFF5BA8FF),
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val scale = 0.96f + 0.08f * floatPhase
                scaleX = scale
                scaleY = scale
                rotationZ = if (iconKey == "⭐" || iconKey == "star") -4f + 8f * floatPhase else -2f + 4f * floatPhase
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val radius = minOf(w, h) * 0.44f

            // Soft animated glow halo
            if (showHalo) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            gradientColors[1].copy(alpha = 0.46f * glowPulse),
                            gradientColors[2].copy(alpha = 0.16f * glowPulse),
                            Color.Transparent,
                        ),
                        center = Offset(cx, cy),
                        radius = minOf(w, h) * 0.56f,
                    ),
                    radius = minOf(w, h) * 0.56f,
                    center = Offset(cx, cy),
                )
            }

            // Moving iridescent brush
            val sx = w * (shimmerShift * 2f - 0.5f)
            val brush = Brush.linearGradient(
                colors = gradientColors,
                start = Offset(sx - w * 0.6f, 0f),
                end = Offset(sx + w * 0.8f, h),
            )

            when (iconKey) {
                "💎", "diamond" -> drawTelegramDiamond(cx, cy, radius, brush, shimmerShift)
                "👑", "crown" -> drawPremiumCrown(cx, cy, radius, brush, shimmerShift)
                "🦋", "butterfly" -> drawCrystalWings(cx, cy, radius, brush, shimmerShift)
                "🔥", "fire" -> drawPremiumFlame(cx, cy, radius, brush)
                "✨", "sparkle" -> drawSparkleCluster(cx, cy, radius, brush, glowPulse)
                else -> drawTelegramPremiumStar(cx, cy, radius, brush, shimmerShift)
            }

            // Orbiting micro sparkle glint
            val angle = shimmerShift * 2f * PI.toFloat()
            val spX = cx + cos(angle) * radius * 0.92f
            val spY = cy + sin(angle) * radius * 0.78f
            val spSize = (radius * 0.22f) * (0.4f + 0.6f * glowPulse)
            drawFourPointStar(Offset(spX, spY), spSize, Color.White.copy(alpha = 0.9f))
        }
    }
}

private fun DrawScope.drawTelegramPremiumStar(
    cx: Float,
    cy: Float,
    radius: Float,
    brush: Brush,
    shimmer: Float,
) {
    val path = Path()
    val points = 5
    val innerRadius = radius * 0.48f
    val startAngle = -PI / 2.0
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) radius else innerRadius
        val angle = startAngle + i * PI / points
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, brush = brush)

    // Subtle Telegram-style inner curve facet highlight
    val glintX = cx + (shimmer - 0.5f) * radius * 0.6f
    drawPath(
        path = Path().apply {
            moveTo(cx, cy - radius * 0.92f)
            lineTo(cx + innerRadius * 0.55f, cy - innerRadius * 0.35f)
            lineTo(cx - radius * 0.08f, cy + radius * 0.08f)
            close()
        },
        color = Color.White.copy(alpha = 0.36f),
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.48f), Color.Transparent),
            center = Offset(glintX, cy - radius * 0.22f),
            radius = radius * 0.48f,
        ),
        radius = radius * 0.48f,
        center = Offset(glintX, cy - radius * 0.22f),
    )
}

private fun DrawScope.drawTelegramDiamond(
    cx: Float,
    cy: Float,
    radius: Float,
    brush: Brush,
    shimmer: Float,
) {
    val topY = cy - radius * 0.72f
    val midY = cy - radius * 0.16f
    val botY = cy + radius * 0.92f
    val outer = Path().apply {
        moveTo(cx - radius * 0.56f, topY)
        lineTo(cx + radius * 0.56f, topY)
        lineTo(cx + radius * 0.96f, midY)
        lineTo(cx, botY)
        lineTo(cx - radius * 0.96f, midY)
        close()
    }
    drawPath(outer, brush = brush)
    // Upper facet
    val facet = Path().apply {
        moveTo(cx - radius * 0.56f, topY)
        lineTo(cx + radius * 0.56f, topY)
        lineTo(cx + radius * 0.35f, midY)
        lineTo(cx - radius * 0.35f, midY)
        close()
    }
    drawPath(facet, color = Color.White.copy(alpha = 0.28f + 0.18f * sin(shimmer * PI).toFloat()))
    drawLine(
        color = Color.White.copy(alpha = 0.5f),
        start = Offset(cx - radius * 0.9f, midY),
        end = Offset(cx + radius * 0.9f, midY),
        strokeWidth = (radius * 0.08f).coerceAtLeast(1f),
    )
}

private fun DrawScope.drawPremiumCrown(
    cx: Float,
    cy: Float,
    radius: Float,
    brush: Brush,
    shimmer: Float,
) {
    val crown = Path().apply {
        moveTo(cx - radius * 0.88f, cy + radius * 0.52f)
        lineTo(cx - radius * 0.96f, cy - radius * 0.34f)
        lineTo(cx - radius * 0.36f, cy + radius * 0.06f)
        lineTo(cx, cy - radius * 0.68f)
        lineTo(cx + radius * 0.36f, cy + radius * 0.06f)
        lineTo(cx + radius * 0.96f, cy - radius * 0.34f)
        lineTo(cx + radius * 0.88f, cy + radius * 0.52f)
        close()
    }
    drawPath(crown, brush = brush)
    drawRoundRect(
        brush = brush,
        topLeft = Offset(cx - radius * 0.86f, cy + radius * 0.56f),
        size = Size(radius * 1.72f, radius * 0.24f),
        cornerRadius = CornerRadius(radius * 0.12f, radius * 0.12f),
    )
    val jewelAlpha = 0.65f + 0.35f * sin(shimmer * 2f * PI).toFloat()
    drawCircle(Color.White.copy(alpha = jewelAlpha), radius = radius * 0.14f, center = Offset(cx, cy - radius * 0.68f))
    drawCircle(Color.White.copy(alpha = 0.7f), radius = radius * 0.10f, center = Offset(cx - radius * 0.92f, cy - radius * 0.32f))
    drawCircle(Color.White.copy(alpha = 0.7f), radius = radius * 0.10f, center = Offset(cx + radius * 0.92f, cy - radius * 0.32f))
}

private fun DrawScope.drawCrystalWings(
    cx: Float,
    cy: Float,
    radius: Float,
    brush: Brush,
    shimmer: Float,
) {
    val flap = 0.92f + 0.12f * sin(shimmer * 2f * PI).toFloat()
    rotate(degrees = 0f, pivot = Offset(cx, cy)) {
        val left = Path().apply {
            moveTo(cx, cy)
            cubicTo(cx - radius * 0.6f, cy - radius * 1.0f * flap, cx - radius * 1.15f, cy - radius * 0.2f, cx - radius * 0.32f, cy + radius * 0.25f)
            cubicTo(cx - radius * 0.92f, cy + radius * 0.55f, cx - radius * 0.45f, cy + radius * 1.0f, cx, cy + radius * 0.45f)
            close()
        }
        val right = Path().apply {
            moveTo(cx, cy)
            cubicTo(cx + radius * 0.6f, cy - radius * 1.0f * flap, cx + radius * 1.15f, cy - radius * 0.2f, cx + radius * 0.32f, cy + radius * 0.25f)
            cubicTo(cx + radius * 0.92f, cy + radius * 0.55f, cx + radius * 0.45f, cy + radius * 1.0f, cx, cy + radius * 0.45f)
            close()
        }
        drawPath(left, brush = brush)
        drawPath(right, brush = brush)
        drawLine(
            color = Color.White.copy(alpha = 0.7f),
            start = Offset(cx, cy - radius * 0.48f),
            end = Offset(cx, cy + radius * 0.55f),
            strokeWidth = (radius * 0.14f).coerceAtLeast(1.5f),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawPremiumFlame(
    cx: Float,
    cy: Float,
    radius: Float,
    brush: Brush,
) {
    val flame = Path().apply {
        moveTo(cx, cy - radius * 0.95f)
        cubicTo(cx + radius * 0.45f, cy - radius * 0.42f, cx + radius * 0.92f, cy + radius * 0.18f, cx + radius * 0.64f, cy + radius * 0.64f)
        cubicTo(cx + radius * 0.36f, cy + radius * 1.02f, cx - radius * 0.36f, cy + radius * 1.02f, cx - radius * 0.64f, cy + radius * 0.64f)
        cubicTo(cx - radius * 0.92f, cy + radius * 0.18f, cx - radius * 0.45f, cy - radius * 0.32f, cx, cy - radius * 0.95f)
        close()
    }
    drawPath(flame, brush = brush)
    val core = Path().apply {
        moveTo(cx, cy - radius * 0.22f)
        cubicTo(cx + radius * 0.35f, cy + radius * 0.16f, cx + radius * 0.38f, cy + radius * 0.68f, cx, cy + radius * 0.76f)
        cubicTo(cx - radius * 0.38f, cy + radius * 0.68f, cx - radius * 0.35f, cy + radius * 0.16f, cx, cy - radius * 0.22f)
        close()
    }
    drawPath(core, color = Color.White.copy(alpha = 0.58f))
}

private fun DrawScope.drawSparkleCluster(
    cx: Float,
    cy: Float,
    radius: Float,
    brush: Brush,
    pulse: Float,
) {
    drawFourPointStar(Offset(cx - radius * 0.08f, cy + radius * 0.04f), radius * 0.88f, brush)
    drawFourPointStar(
        Offset(cx + radius * 0.56f, cy - radius * 0.52f),
        radius * 0.34f * (0.7f + 0.3f * pulse),
        Color.White.copy(alpha = 0.92f),
    )
    drawFourPointStar(
        Offset(cx - radius * 0.62f, cy + radius * 0.56f),
        radius * 0.24f * (1f - 0.25f * pulse),
        Color.White.copy(alpha = 0.78f),
    )
}

private fun DrawScope.drawFourPointStar(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y - size)
        quadraticTo(center.x, center.y, center.x + size, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + size)
        quadraticTo(center.x, center.y, center.x - size, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - size)
        close()
    }
    drawPath(path, color = color)
}

private fun DrawScope.drawFourPointStar(center: Offset, size: Float, brush: Brush) {
    val path = Path().apply {
        moveTo(center.x, center.y - size)
        quadraticTo(center.x, center.y, center.x + size, center.y)
        quadraticTo(center.x, center.y, center.x, center.y + size)
        quadraticTo(center.x, center.y, center.x - size, center.y)
        quadraticTo(center.x, center.y, center.x, center.y - size)
        close()
    }
    drawPath(path, brush = brush)
}

/**
 * Animated Telegram-style collectible gift badge rendered with rich gradient glow and gentle bobbing.
 */
@Composable
fun AnimatedGiftIcon(
    giftId: String,
    emoji: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    selected: Boolean = false,
) {
    val infinite = rememberInfiniteTransition(label = "giftAnim_$giftId")
    val bob by infinite.animateFloat(
        initialValue = -1.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "giftBob",
    )
    val glow by infinite.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "giftGlow",
    )
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.07f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "giftScale",
    )

    val pair = when (giftId) {
        "bear" -> Color(0xFFD99A5B) to Color(0xFF9C5E35)
        "rose" -> Color(0xFFFF6E8A) to Color(0xFFB52B55)
        "crystal" -> Color(0xFF56CCF2) to Color(0xFF7B61FF)
        "crown" -> Color(0xFFFFD86F) to Color(0xFFD98A1F)
        "rocket" -> Color(0xFF6B8BFF) to Color(0xFFD259E0)
        "cake" -> Color(0xFFFFB5C2) to Color(0xFFE07A90)
        "trophy" -> Color(0xFFFAD961) to Color(0xFFC98A1A)
        "music" -> Color(0xFF4ADEDE) to Color(0xFF3E63DD)
        else -> Color(0xFF8D65FF) to Color(0xFFE059D9)
    }

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                if (selected) translationY = bob.dp.toPx()
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = minOf(this.size.width, this.size.height) / 2f
            if (selected) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(pair.first.copy(alpha = 0.42f * glow), Color.Transparent)
                    ),
                    radius = r * 1.15f,
                )
            }
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        pair.first.copy(alpha = if (selected) 0.36f else 0.22f),
                        pair.second.copy(alpha = if (selected) 0.42f else 0.20f),
                    )
                ),
                cornerRadius = CornerRadius(r * 0.56f, r * 0.56f),
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = if (selected) 0.55f else 0.22f),
                        pair.first.copy(alpha = if (selected) 0.72f else 0.35f),
                    )
                ),
                cornerRadius = CornerRadius(r * 0.56f, r * 0.56f),
                style = Stroke(width = if (selected) 2.6f else 1.2f),
            )
            if (selected) {
                drawFourPointStar(
                    Offset(this.size.width * 0.80f, this.size.height * 0.20f),
                    r * 0.18f * (0.65f + 0.35f * glow),
                    Color.White.copy(alpha = 0.92f),
                )
            }
        }
        Text(
            text = emoji,
            fontSize = (size.value * 0.48f).sp,
        )
    }
}

/**
 * Animated Telegram Premium Hero Preview Card with sweeping iridescent shimmer.
 */
@Composable
fun PremiumShimmerBanner(
    name: String,
    iconKey: String,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val infinite = rememberInfiniteTransition(label = "premiumCardShimmer")
    val shift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cardShift",
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = cs.surfaceContainerHigh,
        border = BorderStroke(
            width = if (enabled) 1.2.dp else 0.8.dp,
            brush = if (enabled) {
                Brush.linearGradient(
                    listOf(
                        Color(0xFF5BA8FF).copy(alpha = 0.75f),
                        Color(0xFF8D65FF).copy(alpha = 0.75f),
                        Color(0xFFE059D9).copy(alpha = 0.75f),
                    )
                )
            } else {
                Brush.linearGradient(
                    listOf(cs.outlineVariant.copy(alpha = 0.55f), cs.outlineVariant.copy(alpha = 0.55f))
                )
            },
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (enabled) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val x = size.width * (shift * 1.8f - 0.4f)
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF5BA8FF).copy(alpha = 0.14f),
                                Color(0xFF8D65FF).copy(alpha = 0.16f),
                                Color(0xFFE059D9).copy(alpha = 0.14f),
                            )
                        )
                    )
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.12f),
                                Color.Transparent,
                            ),
                            start = Offset(x - 140f, 0f),
                            end = Offset(x + 140f, size.height),
                        )
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnimatedPremiumBadge(
                    iconKey = iconKey,
                    size = 44.dp,
                    showHalo = enabled,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        if (enabled) {
                            Spacer(Modifier.width(6.dp))
                            AnimatedPremiumBadge(
                                iconKey = iconKey,
                                size = 18.dp,
                                showHalo = false,
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (enabled) "Анимация Premium активна · только вы" else "Включите, чтобы оживить значок",
                        fontSize = 11.5.sp,
                        color = cs.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = if (enabled) Color(0xFF8D65FF).copy(alpha = 0.22f) else cs.surfaceContainerHighest,
                ) {
                    Text(
                        text = if (enabled) "Локально" else "Выкл.",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (enabled) Color(0xFFD5BEFF) else cs.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}
