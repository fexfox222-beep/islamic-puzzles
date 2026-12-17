package com.elshaarawy.puzzles

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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

@Composable
fun QuizScreen(context: Context, quran: Quran, onBack: () -> Unit) {
    val bank = remember { Bank(context, quran) }
    var round by remember { mutableIntStateOf(0) }
    val game by produceState<Pair<Int, Game>?>(null, round) {
        value = withContext(Dispatchers.Default) { round to bank.newGame() }
    }
    val ready = game?.takeIf { it.first == round }?.second
    if (ready == null) {
        Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
            Scholar(Modifier.size(150.dp))
            Text("العالِم الصغير بيجهّز الأسئلة...", color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
        return
    }
    val questions = remember(ready) { ready.questions.toMutableStateList() }
    var index by remember(round) { mutableIntStateOf(0) }
    var swaps by remember(round) { mutableIntStateOf(0) }
    var chosen by remember(round, index, swaps) { mutableStateOf<String?>(null) }
    var fifty by remember(round) { mutableIntStateOf(5) }
    var skips by remember(round) { mutableIntStateOf(3) }
    var hidden by remember(round, index, swaps) { mutableStateOf(emptySet<String>()) }
    val q = questions[index]
    val level = index / 20 + 1
    val options = remember(q) { q.options.shuffled() }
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
            Text("المستوى $level من 5  " + "⭐".repeat(level), color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth().height(14.dp), color = Good, trackColor = Paper)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Scholar(Modifier.size(70.dp))
                Text("رصيدك: ${"%,d".format((index + if (right) 1 else 0) * 10000)} ⭐",
                    color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
            AnimatedContent(q, contentKey = { it }, transitionSpec = {
                (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
            }, label = "q") { shown ->
                Card(Modifier.fillMaxWidth()) {
                    Text(shown.text, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    shown.verse?.let {
                        Text(it, color = Ink, fontSize = 24.sp, fontFamily = LocalQuranFont.current, lineHeight = 46.sp, textAlign = TextAlign.Center)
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GameButton("✂️ احذف ($fifty)", Modifier.weight(1f), Sun, enabled = fifty > 0 && hidden.isEmpty()) {
                        fifty--
                        hidden = q.options.drop(1).shuffled().take(2).toSet()
                    }
                    GameButton("🔄 غيّر ($skips)", Modifier.weight(1f), Sun, enabled = skips > 0) {
                        val spare = ready.spare.getValue(level)
                        questions[index] = spare[swaps % spare.size]
                        skips--
                        swaps++
                    }
                }
            } else {
                Text(if (!right) "حاول تاني يا بطل! 💪" else if (last) "مبروك، أكملت المليون!" else "أحسنت يا بطل! 🎉",
                    color = Ink, fontSize = 22.sp, fontWeight = FontWeight.Black)
                val ref = q.ref
                if (right && ref != null) {
                    Text(quran.ayah(ref.first, ref.second), color = Ink, fontSize = 22.sp, fontFamily = LocalQuranFont.current,
                        lineHeight = 52.sp, textAlign = TextAlign.Center)
                    Text("سورة رقم ${ref.first} - آية ${ref.second}", color = Ink, fontSize = 14.sp)
                }
                GameButton(if (right && !last) "السؤال التالي" else "العب من جديد", color = Good) {
                    if (right && !last) index++ else round++
                }
            }
        }
        if (right && (last || (index + 1) % 10 == 0)) key(index) { Confetti() }
    }
}
