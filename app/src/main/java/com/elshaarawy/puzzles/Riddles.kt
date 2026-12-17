package com.elshaarawy.puzzles

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class Riddle(val picture: String, val hint: String, val answer: String)

@Composable
fun RiddleScreen(context: Context, onBack: () -> Unit) {
    val riddles = remember {
        context.assets.open("riddles.txt").bufferedReader().readLines().filter { it.isNotBlank() }
            .map { it.split('|') }.map { Riddle(it[0], it[1], it[2]) }
    }
    val progress = remember { Progress(context, "riddles") }
    var level by remember { mutableStateOf<Int?>(null) }
    val index = level
    if (index == null) {
        LevelMap("خمّن الصورة", riddles.size, progress.done, onBack) { level = it }
        return
    }
    BackHandler { level = null }
    val riddle = riddles[index]
    val tiles = remember(index) {
        val extra = (maxOf(12, riddle.answer.length + 4) - riddle.answer.length)
        (riddle.answer.toList() + "بتسركمدلعنيوهفقح".toList().shuffled().take(extra)).shuffled()
    }
    var picked by remember(index) { mutableStateOf(emptyList<Int>()) }
    val typed = picked.joinToString("") { tiles[it].toString() }
    val solved = typed == riddle.answer
    LaunchedEffect(solved) { if (solved) progress.done = index + 1 }
    val float by rememberInfiniteTransition(label = "r").animateFloat(
        -8f, 8f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float"
    )

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar("لغز ${index + 1} من ${riddles.size}") { level = null }
            Card(Modifier.fillMaxWidth()) {
                Text(riddle.picture, Modifier.offset(y = float.dp).padding(vertical = 16.dp), fontSize = 68.sp)
                Text(riddle.hint, color = Ink, fontSize = 20.sp, textAlign = TextAlign.Center)
            }
            Text(
                List(riddle.answer.length) { typed.getOrNull(it)?.toString() ?: "ـ" }.joinToString(" "),
                color = if (solved) Good else if (typed.length == riddle.answer.length) Bad else Ink,
                fontSize = 34.sp, fontWeight = FontWeight.Black
            )
            tiles.indices.chunked(5).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        GameButton(tiles[i].toString(), Modifier.weight(1f), color = listOf(Blue, Purple, Pink, Orange)[i % 4],
                            enabled = i !in picked && typed.length < riddle.answer.length) { picked = picked + i }
                    }
                }
            }
            if (solved) {
                GameButton(if (index == riddles.lastIndex) "الخريطة" else "اللغز التالي", color = Good) {
                    level = if (index == riddles.lastIndex) null else index + 1
                }
            } else {
                GameButton("امسح", enabled = picked.isNotEmpty()) { picked = picked.dropLast(1) }
            }
        }
        if (solved) Confetti()
    }
}
