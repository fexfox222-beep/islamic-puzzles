package com.elshaarawy.puzzles

import android.content.Context
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val prizes = listOf("100", "200", "300", "500", "1,000", "2,000", "4,000", "8,000", "16,000",
    "32,000", "64,000", "125,000", "250,000", "500,000", "1,000,000")

@Composable
fun QuizScreen(context: Context, quran: Quran, onBack: () -> Unit) {
    val bank = remember { Bank(context, quran) }
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(round) { bank.newGame() }
    var index by remember(round) { mutableIntStateOf(0) }
    var chosen by remember(round, index) { mutableStateOf<String?>(null) }
    var fiftyUsed by remember(round) { mutableStateOf(false) }
    var hidden by remember(round, index) { mutableStateOf(emptySet<String>()) }
    val q = questions[index]
    val options = remember(round, index) { q.options.shuffled() }
    val right = chosen == q.options[0]
    val last = index == questions.lastIndex
    val progress by animateFloatAsState((index + if (right) 1f else 0f) / questions.size, tween(600), label = "p")

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBar("السؤال ${index + 1} من ${questions.size}", onBack)
            LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth().height(14.dp), color = Good, trackColor = Paper)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Lantern(Modifier.size(70.dp))
                Text("رصيدك: ${prizes.getOrElse(index + (if (right) 1 else 0) - 1) { "0" }} ⭐",
                    color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
            AnimatedContent(q, transitionSpec = {
                (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
            }, label = "q") { shown ->
                Card(Modifier.fillMaxWidth()) {
                    Text(shown.text, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    shown.verse?.let {
                        Text(it, color = Ink, fontSize = 24.sp, lineHeight = 46.sp, textAlign = TextAlign.Center)
                    }
                }
            }
            options.forEach { option ->
                val color = when {
                    chosen != null && option == q.options[0] && right -> Good
                    chosen == option -> Bad
                    else -> listOf(Blue, Purple, Pink, Orange)[options.indexOf(option)]
                }
                GameButton(option, Modifier.fillMaxWidth(), color, enabled = option !in hidden) {
                    if (chosen == null) chosen = option
                }
            }
            if (chosen == null) {
                GameButton("✂️ احذف إجابتين", color = Sun, enabled = !fiftyUsed) {
                    fiftyUsed = true
                    hidden = q.options.drop(1).shuffled().take(2).toSet()
                }
            } else {
                Text(if (!right) "حاول تاني يا بطل! 💪" else if (last) "مبروك، أكملت المليون!" else "أحسنت يا بطل! 🎉",
                    color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
                val ref = q.ref
                if (right && ref != null) {
                    Text(quran.ayah(ref.first, ref.second), color = Ink, fontSize = 22.sp,
                        lineHeight = 42.sp, textAlign = TextAlign.Center)
                    Text("سورة رقم ${ref.first} - آية ${ref.second}", color = Ink, fontSize = 14.sp)
                }
                GameButton(if (right && !last) "السؤال التالي" else "العب من جديد", color = Good) {
                    if (right && !last) index++ else round++
                }
            }
        }
        if (right && last) Confetti()
    }
}
