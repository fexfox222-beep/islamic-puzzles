package com.elshaarawy.puzzles

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private val pairs = listOf(
    "نوح" to "السفينة", "يونس" to "الحوت", "موسى" to "العصا", "صالح" to "الناقة", "سليمان" to "الهدهد",
    "داود" to "الزبور", "عيسى" to "الإنجيل", "محمد ﷺ" to "القرآن", "إبراهيم" to "خليل الله", "يوسف" to "الرؤيا",
    "أيوب" to "الصبر", "آدم" to "أبو البشر", "هود" to "قوم عاد", "شعيب" to "مدين", "مريم" to "أم عيسى",
    "أبو بكر" to "الصديق", "عمر" to "الفاروق", "عثمان" to "ذو النورين", "حمزة" to "أسد الله", "بلال" to "الأذان",
    "خالد" to "سيف الله", "رمضان" to "الصيام", "مكة" to "الكعبة", "المدينة" to "الهجرة", "حراء" to "أول الوحي",
    "عرفة" to "الحج", "الفجر" to "ركعتان", "المغرب" to "ثلاث ركعات", "جبريل" to "الوحي", "زمزم" to "ماء مبارك",
)

private class Face(val text: String, val pair: Int)

@Composable
fun MemoryScreen(context: Context, onBack: () -> Unit) {
    val progress = remember { Progress(context, "memory") }
    var level by remember { mutableStateOf<Int?>(null) }
    val index = level
    if (index == null) {
        LevelMap("لعبة الذاكرة", 100, progress.done, onBack) { level = it }
        return
    }
    BackHandler { level = null }
    key(index) { MemoryBoard(index, progress, { level = null }) { level = if (index < 99) index + 1 else null } }
}

@Composable
private fun MemoryBoard(level: Int, progress: Progress, onBack: () -> Unit, onNext: () -> Unit) {
    val cards = remember {
        val random = Random(level)
        val count = (3 + level / 8).coerceAtMost(8)
        pairs.indices.shuffled(random).take(count)
            .flatMap { listOf(Face(pairs[it].first, it), Face(pairs[it].second, it)) }
            .shuffled(random)
    }
    var open by remember { mutableStateOf(emptyList<Int>()) }
    var found by remember { mutableStateOf(emptySet<Int>()) }
    val solved = found.size * 2 == cards.size

    LaunchedEffect(open) {
        if (open.size == 2) {
            val (a, b) = open
            if (cards[a].pair == cards[b].pair) found = found + cards[a].pair else delay(900)
            open = emptyList()
        }
    }
    LaunchedEffect(solved) { if (solved) progress.done = level + 1 }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar("مرحلة ${level + 1}", onBack)
            Text("وصّل كل كارت بصاحبه", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            cards.indices.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        val done = cards[i].pair in found
                        val up = done || i in open
                        val turn by animateFloatAsState(if (up) 180f else 0f, tween(350), label = "flip")
                        val front = turn > 90f
                        Box(
                            Modifier.weight(1f).height(86.dp)
                                .graphicsLayer { rotationY = if (front) turn - 180f else turn }
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (!front) Purple else if (done) Good else Paper)
                                .clickable(enabled = !up && open.size < 2) { open = open + i }
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(if (front) cards[i].text else "🏮", color = if (done) Color.White else Ink,
                                fontSize = if (front) 18.sp else 30.sp, fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center)
                        }
                    }
                }
            }
            if (solved) GameButton("المرحلة التالية", color = Good, onClick = onNext)
        }
        if (solved) Confetti()
    }
}
