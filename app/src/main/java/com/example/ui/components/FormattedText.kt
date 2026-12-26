package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoFontFamily

private val TOKEN_REGEX = Regex(
    """(\|\|.+?\|\|)|(\*\*.+?\*\*)|(\*.+?\*)|(~~.+?~~)|(`.+?`)"""
)

@Composable
fun FormattedMessageText(
    rawText: String,
    textColor: Color,
    fontSize: TextUnit = 15.sp,
    modifier: Modifier = Modifier,
) {
    val hasSpoiler = remember(rawText) { rawText.contains("||") }
    var spoilerRevealed by remember(rawText) { mutableStateOf(false) }
    val spoilerBg by animateColorAsState(
        targetValue = if (spoilerRevealed) Color.Transparent else textColor.copy(alpha = 0.25f),
        label = "spoilerBg",
    )
    val spoilerFg by animateColorAsState(
        targetValue = if (spoilerRevealed) textColor else Color.Transparent,
        label = "spoilerFg",
    )
    val codeBg = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)

    val annotated: AnnotatedString = remember(rawText, textColor, spoilerRevealed, spoilerBg, spoilerFg, codeBg) {
        buildAnnotatedString {
            var lastIdx = 0
            for (match in TOKEN_REGEX.findAll(rawText)) {
                if (match.range.first > lastIdx) {
                    append(rawText.substring(lastIdx, match.range.first))
                }
                val token = match.value
                when {
                    token.startsWith("||") && token.endsWith("||") -> {
                        val inner = token.removePrefix("||").removeSuffix("||")
                        val start = length
                        append(if (spoilerRevealed) inner else " ".repeat(inner.length.coerceAtLeast(6).coerceAtMost(16)) + if (!spoilerRevealed) "" else "")
                        addStyle(
                            SpanStyle(
                                color = spoilerFg,
                                background = spoilerBg,
                                fontWeight = FontWeight.Medium,
                            ),
                            start,
                            length,
                        )
                    }
                    token.startsWith("**") && token.endsWith("**") -> {
                        val start = length
                        append(token.removePrefix("**").removeSuffix("**"))
                        addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, length)
                    }
                    token.startsWith("*") && token.endsWith("*") -> {
                        val start = length
                        append(token.removePrefix("*").removeSuffix("*"))
                        addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, length)
                    }
                    token.startsWith("~~") && token.endsWith("~~") -> {
                        val start = length
                        append(token.removePrefix("~~").removeSuffix("~~"))
                        addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), start, length)
                    }
                    token.startsWith("`") && token.endsWith("`") -> {
                        val start = length
                        append(token.removePrefix("`").removeSuffix("`"))
                        addStyle(
                            SpanStyle(
                                fontFamily = MonoFontFamily,
                                background = codeBg,
                                fontSize = (fontSize.value - 1f).sp,
                            ),
                            start,
                            length,
                        )
                    }
                }
                lastIdx = match.range.last + 1
            }
            if (lastIdx < rawText.length) {
                append(rawText.substring(lastIdx))
            }
        }
    }

    Text(
        text = annotated,
        color = textColor,
        fontSize = fontSize,
        lineHeight = (fontSize.value + 6f).sp,
        modifier = if (hasSpoiler) {
            modifier.clickable { spoilerRevealed = !spoilerRevealed }
        } else modifier,
    )
}
