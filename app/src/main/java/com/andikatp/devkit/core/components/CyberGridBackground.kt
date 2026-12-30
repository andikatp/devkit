package com.andikatp.devkit.core.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import com.andikatp.devkit.core.theme.CyberDarkBg
import com.andikatp.devkit.core.theme.CyberGridLine
import com.andikatp.devkit.core.theme.DevkitTheme

@Composable
fun CyberGridBackground(
    modifier: Modifier = Modifier,
    gridColor: Color = CyberGridLine.copy(alpha = 0.12f),
    dotColor: Color = CyberGridLine.copy(alpha = 0.3f),
    backgroundColor: Color = CyberDarkBg,
    gridSpacing: Float = 60f,
    content: @Composable () -> Unit = {}
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            // Draw base background gradient
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF162032),
                        backgroundColor
                    ),
                    center = Offset(width / 2f, height / 3f),
                    radius = maxOf(width, height) * 0.8f
                )
            )

            // Draw vertical grid lines
            var x = 0f
            while (x < width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }

            // Draw horizontal grid lines
            var y = 0f
            while (y < height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }

            // Draw intersection dots for cyberpunk grid aesthetic
            var dx = 0f
            while (dx < width) {
                var dy = 0f
                while (dy < height) {
                    drawCircle(
                        color = dotColor,
                        radius = 1.5f,
                        center = Offset(dx, dy)
                    )
                    dy += gridSpacing
                }
                dx += gridSpacing
            }
        }
        content()
    }
}

@Preview(name = "Cyber Grid Background Preview", showBackground = true)
@Composable
fun CyberGridBackgroundPreview() {
    DevkitTheme {
        CyberGridBackground(modifier = Modifier.fillMaxSize())
    }
}
