package com.hydratrack.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun WaveHeader(
    modifier: Modifier = Modifier,
    height: Dp = 190.dp,
) {
    val waveColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width, size.height * 0.62f)
            cubicTo(
                size.width * 0.72f, size.height * 0.95f,
                size.width * 0.42f, size.height * 0.42f,
                0f, size.height * 0.78f,
            )
            close()
        }
        drawPath(path = path, color = waveColor)
    }
}
