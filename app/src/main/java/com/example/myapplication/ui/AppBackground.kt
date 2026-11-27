package com.example.myapplication.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun AppGradientBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val baseBg = Color(0xFFEBF0F8)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    0.0f to primary.copy(alpha = 0.22f),
                    0.28f to primary.copy(alpha = 0.08f),
                    0.55f to baseBg,
                    1.0f to baseBg
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Quầng sáng lớn ở góc trên bên phải
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(size.width * 0.92f, size.height * 0.05f),
                    radius = size.width * 0.65f
                ),
                radius = size.width * 0.65f,
                center = Offset(size.width * 0.92f, size.height * 0.05f)
            )

            // Vòng tròn trang trí mảnh ở góc trên phải
            drawCircle(
                color = primary.copy(alpha = 0.12f),
                radius = size.width * 0.38f,
                center = Offset(size.width * 0.95f, size.height * 0.04f),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Quầng màu phụ dịu ở bên trái giữa màn hình
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tertiary.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.05f, size.height * 0.42f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.05f, size.height * 0.42f)
            )
        }
        content()
    }
}