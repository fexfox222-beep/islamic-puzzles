package com.elshaarawy.puzzles

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** العمود 0 على اليمين لأن الشاشة من اليمين للشمال. */
class Word(val answer: String, val clue: String, val row: Int, val col: Int, val down: Boolean) {
    val cells = answer.indices.map { if (down) row + it to col else row to col + it }
}

private val words = listOf(
    Word("بدر", "أول غزوة كبرى", 0, 4, true),
    Word("زمزم", "ماء مبارك عند الكعبة", 1, 0, true),
    Word("هارون", "أخو موسى عليه السلام", 2, 2, false),
    Word("المدينة", "مدينة هاجر إليها النبي ﷺ", 2, 3, true),
    Word("مريم", "أم عيسى عليه السلام", 4, 0, false),
    Word("مكة", "مولد النبي ﷺ", 4, 5, true),
    Word("خديجة", "أم المؤمنين الأولى", 6, 1, false),
    Word("أحد", "جبل وغزوة", 7, 0, true),
    Word("حمزة", "أسد الله", 8, 0, false),
)

private val solution = words.flatMap { w -> w.cells.zip(w.answer.toList()) }.toMap()

@Composable
fun CrosswordScreen(onBack: () -> Unit) {
    var filled by remember { mutableStateOf(emptyMap<Pair<Int, Int>, Char>()) }
    var selected by remember { mutableIntStateOf(0) }
    var cursor by remember { mutableIntStateOf(0) }
    val word = words[selected]
    val solved = solution.all { filled[it.key] == it.value }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar("الكلمات المتقاطعة", onBack)
            Column(Modifier.fillMaxWidth()) {
                for (r in 0 until 10) Row {
                    for (c in 0 until 7) {
                        val key = r to c
                        val cell = Modifier.weight(1f).aspectRatio(1f).padding(1.5.dp)
                        if (key !in solution) Spacer(cell) else {
                            val wordDone = words.any { w -> key in w.cells && w.cells.all { filled[it] == solution[it] } }
                            val color by animateColorAsState(
                                when {
                                    wordDone -> Good
                                    word.cells.getOrNull(cursor) == key -> Gold
                                    key in word.cells -> Deep
                                    else -> Night
                                }, label = "cell"
                            )
                            Box(
                                cell.clip(RoundedCornerShape(6.dp)).background(color)
                                    .border(1.dp, Gold.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                    .clickable {
                                        val here = words.indices.filter { key in words[it].cells }
                                        selected = here.firstOrNull { it != selected } ?: here.first()
                                        cursor = words[selected].cells.indexOf(key)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(filled[key]?.toString() ?: "", color = Cream, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
            Text(
                if (solved) "مبروك، حليت كل الكلمات!" else (if (word.down) "رأسي: " else "أفقي: ") + word.clue,
                color = Gold, fontSize = 18.sp, textAlign = TextAlign.Center
            )
            "ابتةجحخدذرزسشصضطظعغفقكلمنهويأ".toList().chunked(7).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    row.forEach { letter ->
                        Box(
                            Modifier.weight(1f).height(42.dp).clip(RoundedCornerShape(8.dp)).background(Deep)
                                .clickable {
                                    filled = filled + (word.cells[cursor] to letter)
                                    if (cursor < word.cells.lastIndex) cursor++
                                },
                            contentAlignment = Alignment.Center
                        ) { Text(letter.toString(), color = Cream, fontSize = 20.sp) }
                    }
                }
            }
            GameButton("امسح") { filled = filled - word.cells[cursor]; if (cursor > 0) cursor-- }
        }
        if (solved) Confetti()
    }
}
