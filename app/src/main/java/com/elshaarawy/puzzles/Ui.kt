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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.random.Random

val Ink = Color(0xFF23395B)
val Orange = Color(0xFFFF8A3D)
val Sun = Color(0xFFFFC93C)
val Blue = Color(0xFF4DA8FF)
val Purple = Color(0xFF9B6BFF)
val Pink = Color(0xFFFF6FA5)
val Good = Color(0xFF2FBF71)
val Bad = Color(0xFFFF5A5F)
val Paper = Color(0xFFFFFDF6)

/** سماء فيها غيوم بتتحرك ونجوم بتلمع وتلال خضرا. */
@Composable
fun SkyBackground() {
    val move = rememberInfiniteTransition(label = "sky")
    val drift by move.animateFloat(0f, 1f, infiniteRepeatable(tween(30000, easing = LinearEasing)), label = "d")
    val twinkle by move.animateFloat(0.3f, 1f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "t")
    Canvas(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF9EDCFF), Color(0xFFFFF4D6))))) {
        val w = size.width
        val h = size.height
        listOf(0.08f to 0.0f, 0.25f to 0.45f, 0.55f to 0.75f).forEach { (y, offset) ->
            val x = ((drift + offset) % 1f) * (w * 1.4f) - w * 0.2f
            val r = w * 0.07f
            val c = Color.White.copy(alpha = 0.85f)
            drawCircle(c, r, Offset(x, y * h))
            drawCircle(c, r * 1.35f, Offset(x + r, y * h - r * 0.4f))
            drawCircle(c, r, Offset(x + r * 2.2f, y * h))
        }
        listOf(0.1f to 0.18f, 0.85f to 0.12f, 0.7f to 0.35f, 0.2f to 0.6f, 0.92f to 0.68f).forEach { (x, y) ->
            star(Offset(x * w, y * h), w * 0.025f * twinkle, Sun)
        }
        drawOval(Color(0xFFA8E06C), Offset(-w * 0.4f, h * 0.9f), Size(w * 1.3f, h * 0.3f))
        drawOval(Color(0xFF7FD05A), Offset(w * 0.2f, h * 0.93f), Size(w * 1.3f, h * 0.3f))
    }
}

fun DrawScope.star(center: Offset, radius: Float, color: Color) {
    val half = radius * 0.8f
    for (turn in listOf(0f, 45f)) rotate(turn, center) {
        drawRect(color, Offset(center.x - half, center.y - half), Size(half * 2, half * 2))
    }
}

/** نونو الفانوس: شخصية اللعبة، بينط ويرمش. */
@Composable
fun Lantern(modifier: Modifier = Modifier) {
    val move = rememberInfiniteTransition(label = "lantern")
    val jump by move.animateFloat(0f, 1f, infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "j")
    val blink by move.animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "b")
    Canvas(modifier) {
        val u = size.minDimension / 100f
        val dx = size.width / 2 - 50 * u
        val dy = -jump * 6 * u + 6 * u
        fun at(x: Float, y: Float) = Offset(dx + x * u, dy + y * u)
        drawCircle(Sun.copy(alpha = 0.25f + jump * 0.2f), 48 * u, at(50f, 52f))
        drawCircle(Orange, 8 * u, at(50f, 10f), style = Stroke(4 * u))
        drawArc(Purple, 180f, 180f, true, at(24f, 14f), Size(52 * u, 34 * u))
        drawRoundRect(Sun, at(26f, 30f), Size(48 * u, 48 * u), androidx.compose.ui.geometry.CornerRadius(16 * u))
        drawRoundRect(Purple, at(22f, 76f), Size(56 * u, 12 * u), androidx.compose.ui.geometry.CornerRadius(6 * u))
        val eye = if (blink > 0.94f) 1.5f else 9f
        for (x in listOf(37f, 57f)) drawOval(Ink, at(x, 46f - eye / 2), Size(7 * u, eye * u))
        for (x in listOf(33f, 67f)) drawCircle(Pink.copy(alpha = 0.6f), 4 * u, at(x, 58f))
        drawArc(Ink, 20f, 140f, false, at(41f, 52f), Size(18 * u, 14 * u), style = Stroke(3 * u))
    }
}

/** زرار كبير ملوّن ليه ضل، بينزل لما تدوس عليه. */
@Composable
fun GameButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Blue,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.93f else 1f, spring(dampingRatio = 0.4f), label = "press")
    val shape = RoundedCornerShape(24.dp)
    val face = if (enabled) color else Color(0xFFB9C6D3)
    Box(
        modifier
            .graphicsScale(scale)
            .clip(shape)
            .background(lerp(face, Color.Black, 0.25f))
            .clickable(source, indication = null, enabled = enabled, onClick = onClick)
            .padding(bottom = 5.dp)
            .clip(shape)
            .background(face)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = if (color == Sun || color == Paper) Ink else Color.White, fontSize = 19.sp,
            fontWeight = FontWeight.Black, textAlign = TextAlign.Center)
    }
}

fun Modifier.graphicsScale(s: Float) = this.then(
    Modifier.graphicsLayer { scaleX = s; scaleY = s }
)

/** كارت أبيض للكلام عشان يبقى واضح للأطفال. */
@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.clip(RoundedCornerShape(24.dp)).background(Paper).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

private class Piece(val x: Float, val speed: Float, val size: Float, val color: Color)

/** احتفال بالفوز. */
@Composable
fun Confetti() {
    val pieces = remember {
        List(90) {
            Piece(Random.nextFloat(), 0.7f + Random.nextFloat(), 8f + Random.nextFloat() * 14f,
                listOf(Sun, Pink, Good, Blue, Purple).random())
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
        GameButton("رجوع", color = Orange, onClick = onBack)
        Text(title, Modifier.weight(1f), color = Ink, fontSize = 22.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
