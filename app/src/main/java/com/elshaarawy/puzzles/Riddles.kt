package com.elshaarawy.puzzles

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

val riddles = listOf(
    Riddle("🚢 🌊", "نبي ورد ذكره مع الطوفان", "نوح"),
    Riddle("🐋 🌑", "نبي نادى في الظلمات", "يونس"),
    Riddle("🐘 🕋", "سورة تحكي قصة أصحابه", "الفيل"),
    Riddle("🐜 🏠", "سورة على اسم مخلوق صغير", "النمل"),
    Riddle("🐦 👑", "طائر جاء بالخبر من سبأ", "الهدهد"),
    Riddle("🔥 ❄️", "نبي كانت النار عليه بردا وسلاما", "إبراهيم"),
    Riddle("🐝 🍯", "سورة فيها ذكر الشفاء", "النحل"),
    Riddle("🐪 ⛰️", "نبي كانت الناقة آيته", "صالح"),
    Riddle("⭐ ☀️ 🌙", "نبي رأى رؤيا وهو صغير", "يوسف"),
)

@Composable
fun RiddleScreen(onBack: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    val riddle = riddles[index]
    val tiles = remember(index) {
        (riddle.answer.toList() + "بتسركمدلع".toList().shuffled().take(12 - riddle.answer.length)).shuffled()
    }
    var picked by remember(index) { mutableStateOf(emptyList<Int>()) }
    val typed = picked.joinToString("") { tiles[it].toString() }
    val solved = typed == riddle.answer
    val float by rememberInfiniteTransition(label = "r").animateFloat(
        -8f, 8f, infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "float"
    )

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar("لغز ${index + 1} من ${riddles.size}", onBack)
            Text(riddle.picture, Modifier.offset(y = float.dp).padding(vertical = 20.dp), fontSize = 72.sp)
            Text(riddle.hint, color = Cream, fontSize = 20.sp, textAlign = TextAlign.Center)
            Text(
                List(riddle.answer.length) { typed.getOrNull(it)?.toString() ?: "ـ" }.joinToString("  "),
                color = if (solved) Good else if (typed.length == riddle.answer.length) Bad else Gold,
                fontSize = 34.sp, fontWeight = FontWeight.Black
            )
            tiles.indices.chunked(4).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { i ->
                        GameButton(tiles[i].toString(), Modifier.weight(1f),
                            enabled = i !in picked && typed.length < riddle.answer.length) { picked = picked + i }
                    }
                }
            }
            if (solved) {
                GameButton(if (index == riddles.lastIndex) "من البداية" else "اللغز التالي", color = Good) {
                    index = (index + 1) % riddles.size
                }
            } else {
                GameButton("امسح", enabled = picked.isNotEmpty()) { picked = picked.dropLast(1) }
            }
        }
        if (solved) Confetti()
    }
}
