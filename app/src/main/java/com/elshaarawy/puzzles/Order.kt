package com.elshaarawy.puzzles

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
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

/** مراحل من جزء عم، من الأقصر للأطول، والنص من ملف المصحف زي ما هو. */
@Composable
fun OrderScreen(context: Context, quran: Quran, onBack: () -> Unit) {
    val levels = remember {
        quran.all().filter { (k, v) ->
            val words = v.split(' ')
            k.first >= 67 && k.second > 1 && words.size in 3..9 && words.all { it.length > 2 }
        }.entries.sortedWith(compareBy({ it.value.split(' ').size }, { -it.key.first }, { it.key.second }))
    }
    val progress = remember { Progress(context, "order") }
    var level by remember { mutableStateOf<Int?>(null) }
    val index = level
    if (index == null) {
        LevelMap("رتّب الآية", levels.size, progress.done, onBack) { level = it }
        return
    }
    BackHandler { level = null }
    val answer = remember(index) { levels[index].value.split(' ') }
    val mixed = remember(index) { answer.shuffled() }
    var picked by remember(index) { mutableStateOf(emptyList<Int>()) }
    val solved = picked.map { mixed[it] } == answer
    val wrong = picked.size == answer.size && !solved
    LaunchedEffect(solved) { if (solved) progress.done = index + 1 }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar("مرحلة ${index + 1}") { level = null }
            Text("سورة رقم ${levels[index].key.first} - آية ${levels[index].key.second}", color = Ink, fontSize = 16.sp)
            Card(Modifier.fillMaxWidth().animateContentSize()) {
                Text(
                    if (picked.isEmpty()) "دوس على الكلمات بالترتيب" else picked.joinToString(" ") { mixed[it] },
                    color = if (solved) Good else if (wrong) Bad else Ink,
                    fontSize = 26.sp, lineHeight = 60.sp, textAlign = TextAlign.Center,
                    fontFamily = if (picked.isEmpty()) null else LocalQuranFont.current
                )
            }
            mixed.indices.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        GameButton(mixed[i], Modifier.weight(1f), Purple, enabled = i !in picked) { picked = picked + i }
                    }
                }
            }
            if (solved) {
                GameButton("المرحلة التالية", color = Good) {
                    level = if (index < levels.lastIndex) index + 1 else null
                }
            } else {
                GameButton("امسح آخر كلمة", color = Orange, enabled = picked.isNotEmpty()) { picked = picked.dropLast(1) }
            }
        }
        if (solved) Confetti()
    }
}
