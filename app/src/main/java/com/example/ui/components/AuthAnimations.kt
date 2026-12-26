package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnlineGreen

@Composable
fun AnimatedAuthStepIndicator(
    stepIndex: Int,
    totalSteps: Int = 3,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(totalSteps) { idx ->
            val isCurrent = idx == stepIndex
            val isReached = idx <= stepIndex
            val width by animateDpAsState(
                targetValue = if (isCurrent) 28.dp else 8.dp,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                label = "stepWidth",
            )
            val color by animateColorAsState(
                targetValue = when {
                    isCurrent -> cs.primary
                    isReached -> cs.primary.copy(alpha = 0.55f)
                    else -> cs.outlineVariant.copy(alpha = 0.65f)
                },
                animationSpec = tween(260),
                label = "stepColor",
            )
            Box(
                modifier = Modifier
                    .width(width)
                    .height(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}

@Composable
fun AnimatedAuthHeroBanner(
    connectionLabel: String,
    isConnecting: Boolean,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val infinite = rememberInfiniteTransition(label = "heroAmbient")

    val orbDrift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "orbDrift",
    )
    val floatY by infinite.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "emblemFloat",
    )
    val haloScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloScale",
    )
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.34f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloAlpha",
    )
    val dotAlpha by infinite.animateFloat(
        initialValue = 0.45f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "statusDotAlpha",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(30.dp))
            .border(
                width = 0.9.dp,
                color = cs.outlineVariant.copy(alpha = 0.58f),
                shape = RoundedCornerShape(30.dp),
            ),
        contentAlignment = Alignment.Center,
    ) {
        val pContainer = cs.primaryContainer
        val tContainer = cs.tertiaryContainer
        val primaryColor = cs.primary
        val tertiaryColor = cs.tertiary

        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(pContainer, tContainer, primaryColor.copy(alpha = 0.32f)),
                    start = Offset(0f, size.height * (0.2f * orbDrift)),
                    end = Offset(size.width, size.height * (1f - 0.15f * orbDrift)),
                )
            )
            val orb1Center = Offset(
                x = size.width * (0.18f + 0.16f * orbDrift),
                y = size.height * (0.20f + 0.12f * orbDrift),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                    center = orb1Center,
                    radius = size.maxDimension * 0.54f,
                ),
                radius = size.maxDimension * 0.54f,
                center = orb1Center,
            )
            val orb2Center = Offset(
                x = size.width * (0.86f - 0.14f * orbDrift),
                y = size.height * (0.82f - 0.14f * orbDrift),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiaryColor.copy(alpha = 0.32f), Color.Transparent),
                    center = orb2Center,
                    radius = size.maxDimension * 0.52f,
                ),
                radius = size.maxDimension * 0.52f,
                center = orb2Center,
            )
            val orb3Center = Offset(
                x = size.width * (0.50f + 0.10f * (0.5f - orbDrift)),
                y = size.height * 0.12f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primaryColor.copy(alpha = 0.22f), Color.Transparent),
                    center = orb3Center,
                    radius = size.maxDimension * 0.38f,
                ),
                radius = size.maxDimension * 0.38f,
                center = orb3Center,
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.graphicsLayer {
                    translationY = floatY.dp.toPx()
                },
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .graphicsLayer {
                            scaleX = haloScale
                            scaleY = haloScale
                            alpha = haloAlpha
                        }
                        .clip(CircleShape)
                        .background(cs.primary)
                )
                Surface(
                    shape = CircleShape,
                    color = cs.primary,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = null,
                            tint = cs.onPrimary,
                            modifier = Modifier
                                .size(25.dp)
                                .graphicsLayer { rotationZ = -18f },
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "You Gram",
                color = cs.onPrimaryContainer,
                fontFamily = DisplayFontFamily,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
            )
            if (connectionLabel.isNotBlank()) {
                Spacer(Modifier.height(5.dp))
                Surface(
                    shape = CircleShape,
                    color = cs.surfaceContainerLowest.copy(alpha = 0.26f),
                    border = BorderStroke(0.6.dp, cs.onPrimaryContainer.copy(alpha = 0.14f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .alpha(if (isConnecting) dotAlpha else 1f)
                                .clip(CircleShape)
                                .background(if (isConnecting) cs.primary else OnlineGreen)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = connectionLabel,
                            color = cs.onPrimaryContainer.copy(alpha = 0.88f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnimatedOtpBoxes(
    code: String,
    codeLength: Int,
    hasError: Boolean,
    errorKey: String?,
    focusRequester: FocusRequester,
    onTapBoxes: () -> Unit,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = MaterialTheme.colorScheme
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(errorKey) {
        if (!errorKey.isNullOrBlank()) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 420
                    0f at 0
                    (-14f) at 60
                    14f at 120
                    (-10f) at 185
                    10f at 250
                    (-5f) at 315
                    5f at 365
                    0f at 420
                },
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "otpCursor")
    val cursorAlpha by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 560, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "cursorBlink",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shakeOffset.value }
            .clickable(
                interactionSource = null,
                indication = null,
                onClick = onTapBoxes,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(codeLength) { index ->
                val char = code.getOrNull(index)?.toString().orEmpty()
                val isActive = index == code.length.coerceAtMost(codeLength - 1)
                val isFilled = char.isNotEmpty()

                val boxScale by animateFloatAsState(
                    targetValue = when {
                        isFilled -> 1.04f
                        isActive -> 1.02f
                        else -> 1f
                    },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium,
                    ),
                    label = "otpBoxScale_$index",
                )
                val borderWidth by animateDpAsState(
                    targetValue = if (isActive || hasError) 2.dp else 1.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "otpBorderWidth_$index",
                )
                val borderColor by animateColorAsState(
                    targetValue = when {
                        hasError -> cs.error
                        isActive -> cs.primary
                        isFilled -> cs.primary.copy(alpha = 0.58f)
                        else -> cs.outlineVariant.copy(alpha = 0.6f)
                    },
                    animationSpec = tween(200),
                    label = "otpBorderColor_$index",
                )
                val containerColor by animateColorAsState(
                    targetValue = when {
                        hasError -> cs.errorContainer.copy(alpha = 0.25f)
                        isActive -> cs.primaryContainer.copy(alpha = 0.42f)
                        isFilled -> cs.surfaceContainerHighest.copy(alpha = 0.92f)
                        else -> cs.surfaceContainerHigh
                    },
                    animationSpec = tween(200),
                    label = "otpBgColor_$index",
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(58.dp)
                        .graphicsLayer {
                            scaleX = boxScale
                            scaleY = boxScale
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(containerColor)
                        .border(
                            width = borderWidth,
                            color = borderColor,
                            shape = RoundedCornerShape(16.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isFilled) {
                        AnimatedContent(
                            targetState = char,
                            transitionSpec = {
                                (scaleIn(
                                    initialScale = 0.45f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                ) + fadeIn(tween(120))) togetherWith
                                    (scaleOut(targetScale = 0.5f) + fadeOut(tween(90)))
                            },
                            label = "otpDigit_$index",
                        ) { digit ->
                            Text(
                                text = digit,
                                fontFamily = MonoFontFamily,
                                fontSize = if (codeLength >= 6) 22.sp else 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = cs.onSurface,
                            )
                        }
                    } else if (isActive && !hasError) {
                        Box(
                            modifier = Modifier
                                .width(2.2.dp)
                                .height(24.dp)
                                .alpha(cursorAlpha)
                                .clip(CircleShape)
                                .background(cs.primary)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(cs.outlineVariant.copy(alpha = 0.5f))
                        )
                    }
                }
            }
        }

        BasicTextField(
            value = code,
            onValueChange = onCodeChange,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            singleLine = true,
            textStyle = TextStyle(color = Color.Transparent, fontSize = 1.sp),
            cursorBrush = SolidColor(Color.Transparent),
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .focusRequester(focusRequester)
                .testTag("otp_code_input"),
        )
    }
}
