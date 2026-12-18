package com.elshaarawy.puzzles

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** العمود 0 على اليمين لأن الشاشة من اليمين للشمال. */
class Word(val answer: String, val clue: String, val row: Int, val col: Int, val down: Boolean) {
    val cells = answer.indices.map { if (down) row + it to col else row to col + it }
}

@Composable
fun CrosswordScreen(context: Context, onBack: () -> Unit) {
    val levels = remember {
        context.assets.open("crosswords.txt").bufferedReader().readLines().filter { it.isNotBlank() }.map { line ->
            line.split(';').map {
                val p = it.split(',', limit = 5)
                Word(p[0], p[4], p[1].toInt(), p[2].toInt(), p[3] == "1")
            }
        }
    }
    val progress = remember { Progress(context, "crossword") }
    var level by remember { mutableStateOf<Int?>(null) }
    val current = level
    if (current == null) {
        LevelMap("الكلمات المتقاطعة", levels.size, progress.done, onBack) { level = it }
        return
    }
    BackHandler { level = null }
    key(current) {
        Board(levels[current], current, progress, { level = null }) {
            level = if (current < levels.lastIndex) current + 1 else null
        }
    }
}
@Composable
private fun Board(words: List<Word>, level: Int, progress: Progress, onBack: () -> Unit, onNext: () -> Unit) {
    val solution = remember { words.flatMap { w -> w.cells.zip(w.answer.toList()) }.toMap() }
    val rows = solution.keys.maxOf { it.first } + 1
    val cols = solution.keys.maxOf { it.second } + 1
    var filled by remember { mutableStateOf(emptyMap<Pair<Int, Int>, Char>()) }
    var selected by remember { mutableIntStateOf(0) }
    var cursor by remember { mutableIntStateOf(0) }
    val word = words[selected]
    val solved = solution.all { same(filled[it.key], it.value) }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar("مرحلة ${level + 1}", onBack)
            LaunchedEffect(solved) { if (solved) progress.done = level + 1 }
            Column(Modifier.fillMaxWidth(if (cols < 7) cols / 7f else 1f)) {
                for (r in 0 until rows) Row {
                    for (c in 0 until cols) {
                        val key = r to c
                        val cell = Modifier.weight(1f).aspectRatio(1f).padding(1.5.dp)
                        if (key !in solution) Spacer(cell) else {
                            val wordDone = words.any { w -> key in w.cells && w.cells.all { same(filled[it], solution[it]) } }
                            val color by animateColorAsState(
                                when {
                                    wordDone -> Good
                                    word.cells.getOrNull(cursor) == key -> Sun
                                    key in word.cells -> Color(0xFFCDE9FF)
                                    else -> Paper
                                }, label = "cell"
                            )
                            Box(
                                cell.clip(RoundedCornerShape(6.dp)).background(color)
                                    .border(1.dp, Blue, RoundedCornerShape(6.dp))
                                    .clickable {
                                        val here = words.indices.filter { key in words[it].cells }
                                        selected = here.firstOrNull { it != selected } ?: here.first()
                                        cursor = words[selected].cells.indexOf(key)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(filled[key]?.toString() ?: "", color = if (wordDone) Color.White else Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Text(
                if (solved) "مبروك، حليت كل الكلمات!" else (if (word.down) "رأسي: " else "أفقي: ") + word.clue,
                color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center
            )
            "ابتثجحخدذرزسشصضطظعغفقكلمنهوية ىءأإآئؤ".filter { it != ' ' }.toList().chunked(8).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach { letter ->
                        Box(
                            Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(8.dp)).background(Paper)
                                .clickable {
                                    filled = filled + (word.cells[cursor] to letter)
                                    if (cursor < word.cells.lastIndex) cursor++
                                },
                            contentAlignment = Alignment.Center
                        ) { Text(letter.toString(), color = Ink, fontSize = 20.sp) }
                    }
                }
            }
            if (solved) GameButton("المرحلة التالية", color = Good, onClick = onNext)
            else GameButton("امسح", color = Orange) { filled = filled - word.cells[cursor]; if (cursor > 0) cursor-- }
        }
        if (solved) Confetti()
    }
}


/** الهمزات وأشكال الألف والياء/الألف المقصورة بتتعامل كحرف واحد، عشان الطفل ما يتعطلش على الهمزة. */
private fun norm(c: Char?): Char? = when (c) {
    'أ', 'إ', 'آ' -> 'ا'
    'ى' -> 'ي'
    'ؤ', 'ئ' -> 'ء'
    else -> c
}

private fun same(a: Char?, b: Char?): Boolean = a != null && norm(a) == norm(b)
