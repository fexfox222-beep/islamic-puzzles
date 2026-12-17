package com.elshaarawy.puzzles

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

val Night = Color(0xFF071E22)
val Deep = Color(0xFF0F3B40)
val Gold = Color(0xFFE8B84B)
val Cream = Color(0xFFF7F0DC)
val Good = Color(0xFF2E9E6A)
val Bad = Color(0xFFC0473E)

/** نجوم ثمانية بتلف بهدوء ورا كل الشاشات. */
@Composable
fun StarBackground() {
    val spin by rememberInfiniteTransition(label = "bg").animateFloat(
        0f, 360f, infiniteRepeatable(tween(40000, easing = LinearEasing)), label = "spin"
    )
    Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Deep, Night)))) {
        val step = size.width / 3f
        var row = 0
        var y = 0f
        while (y < size.height + step) {
            var x = if (row % 2 == 0) 0f else step / 2
            while (x < size.width + step) {
                val c = Offset(x, y)
                val s = step * 0.34f
                val square = Offset(c.x - s / 2, c.y - s / 2)
                for (turn in listOf(0f, 45f)) rotate(spin + turn, c) {
                    drawRect(Gold.copy(alpha = 0.08f), square, Size(s, s), style = Stroke(2.dp.toPx()))
                }
                x += step
            }
            y += step
            row++
        }
    }
}

@Composable
fun GameButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Deep,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.93f else 1f, spring(dampingRatio = 0.4f), label = "press")
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier
            .graphicsScale(scale)
            .clip(shape)
            .background(color)
            .border(1.5.dp, Gold.copy(alpha = if (enabled) 0.8f else 0.25f), shape)
            .clickable(source, indication = null, enabled = enabled, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (enabled) Cream else Cream.copy(alpha = 0.3f), fontSize = 18.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

fun Modifier.graphicsScale(s: Float) = this.then(
    Modifier.graphicsLayer { scaleX = s; scaleY = s }
)

private class Piece(val x: Float, val speed: Float, val size: Float, val color: Color)

/** احتفال بالفوز. */
@Composable
fun Confetti() {
    val pieces = remember {
        List(90) {
            Piece(Random.nextFloat(), 0.7f + Random.nextFloat(), 8f + Random.nextFloat() * 14f,
                listOf(Gold, Cream, Good, Color(0xFF5BC0EB)).random())
        }
    }
    val time = remember { Animatable(0f) }
    LaunchedEffect(Unit) { time.animateTo(1f, tween(2600, easing = LinearEasing)) }
    Canvas(Modifier.fillMaxSize()) {
        if (time.value < 1f) pieces.forEach {
            val at = Offset(it.x * size.width, time.value * it.speed * size.height * 1.4f - 40f)
            rotate(time.value * 720f * it.speed, at) {
                drawRect(it.color, at, Size(it.size, it.size * 1.6f))
            }
        }
    }
}

@Composable
fun TopBar(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        GameButton("رجوع", onClick = onBack)
        Text(title, Modifier.weight(1f), color = Gold, fontSize = 22.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
