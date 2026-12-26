package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

@Composable
fun QrCodeView(
    data: String,
    size: Dp = 212.dp,
    modifier: Modifier = Modifier,
) {
    val matrix = remember(data) {
        if (data.isBlank()) null
        else runCatching {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to 0,
            )
            QRCodeWriter().encode(data, BarcodeFormat.QR_CODE, 0, 0, hints)
        }.getOrNull()
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(16.dp)
            .semantics { contentDescription = "QR-код для входа в Telegram" },
        contentAlignment = Alignment.Center,
    ) {
        if (matrix != null) {
            Canvas(modifier = Modifier.size(size - 32.dp)) {
                val cols = matrix.width
                val rows = matrix.height
                val cellW = this.size.width / cols
                val cellH = this.size.height / rows
                val dotColor = Color(0xFF0B1320)
                val radius = CornerRadius(cellW * 0.22f, cellH * 0.22f)
                for (y in 0 until rows) {
                    for (x in 0 until cols) {
                        if (matrix.get(x, y)) {
                            drawRoundRect(
                                color = dotColor,
                                topLeft = Offset(x * cellW, y * cellH),
                                size = Size(cellW + 0.4f, cellH + 0.4f),
                                cornerRadius = radius,
                            )
                        }
                    }
                }
            }
        }
    }
}
