package com.mahmoud.dailygoals.ui

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

val Cream = Color(0xFFF8EDDA)
val CreamCard = Color(0xFFFFF7E8)
val Brown = Color(0xFF4A3222)
val Olive = Color(0xFF6B7D3A)

private val colors = lightColorScheme(
    primary = Olive, onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E6C8), onPrimaryContainer = Brown,
    secondaryContainer = Color(0xFFEBDDC2), onSecondaryContainer = Brown,
    background = Cream, onBackground = Brown,
    surface = Cream, onSurface = Brown,
    surfaceVariant = Color(0xFFEBDDC2), onSurfaceVariant = Color(0xFF6E5847),
    surfaceContainer = CreamCard, surfaceContainerHigh = CreamCard, surfaceContainerHighest = CreamCard,
    outline = Color(0xFF86705C),
)

@Composable
fun GoalsTheme(content: @Composable () -> Unit) = MaterialTheme(colorScheme = colors, content = content)

/** زخارف هندسية خفيفة في ركنين. */
@Composable
fun Ornaments(modifier: Modifier) = Canvas(modifier) {
    val color = Color(0x1F906C3C)
    fun star(center: Offset, r: Float) {
        for (angle in listOf(0f, 45f)) {
            rotate(angle, center) {
                drawRect(color, center - Offset(r, r), Size(r * 2, r * 2), style = Stroke(1.dp.toPx()))
            }
        }
    }
    val u = 48.dp.toPx()
    for ((corner, dir) in listOf(Offset(0f, 0f) to 1f, Offset(size.width, size.height) to -1f)) {
        star(corner + Offset(u * dir, u * dir) * 0.5f, u * 0.6f)
        star(corner + Offset(u * dir, u * dir) * 0.5f, u * 0.3f)
        star(corner + Offset(u * 1.7f * dir, u * 0.45f * dir), u * 0.3f)
        star(corner + Offset(u * 0.45f * dir, u * 1.7f * dir), u * 0.3f)
    }
}
