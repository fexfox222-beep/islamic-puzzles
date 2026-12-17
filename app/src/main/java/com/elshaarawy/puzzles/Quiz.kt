package com.elshaarawy.puzzles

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

/** أول اختيار هو الصح، وبيتلخبط وقت العرض. */
class Question(val text: String, val options: List<String>, val ref: Pair<Int, Int>? = null)

val questions = listOf(
    Question("كم عدد سور القرآن الكريم؟", listOf("114", "110", "120", "104")),
    Question("ما أطول سورة في القرآن؟", listOf("البقرة", "آل عمران", "النساء", "الأعراف")),
    Question("ما أقصر سورة في القرآن؟", listOf("الكوثر", "الإخلاص", "العصر", "النصر"), 108 to 1),
    Question("من النبي الذي التقمه الحوت؟", listOf("يونس", "يوسف", "أيوب", "إلياس"), 37 to 142),
    Question("أين نزل الوحي أول مرة؟", listOf("غار حراء", "غار ثور", "المسجد الحرام", "جبل عرفات")),
    Question("ما أول ما نزل من القرآن؟", listOf("أول سورة العلق", "أول سورة المدثر", "سورة الفاتحة", "أول سورة القلم"), 96 to 1),
    Question("من أول من آمن من الرجال؟", listOf("أبو بكر الصديق", "عمر بن الخطاب", "عثمان بن عفان", "حمزة بن عبد المطلب")),
    Question("من الملقب بالفاروق؟", listOf("عمر بن الخطاب", "أبو بكر الصديق", "علي بن أبي طالب", "خالد بن الوليد")),
    Question("من أول مؤذن في الإسلام؟", listOf("بلال بن رباح", "عبد الله بن مسعود", "سلمان الفارسي", "أنس بن مالك")),
    Question("في أي عام وُلد النبي ﷺ؟", listOf("عام الفيل", "عام الحزن", "عام الفتح", "عام الوفود")),
    Question("في أي سنة هجرية كانت غزوة بدر؟", listOf("الثانية", "الأولى", "الثالثة", "الخامسة")),
    Question("من النبي الذي أُمر بصنع الفلك؟", listOf("نوح", "هود", "صالح", "لوط"), 11 to 37),
    Question("ما السورة التي لا تبدأ بالبسملة؟", listOf("التوبة", "الأنفال", "النمل", "محمد"), 9 to 1),
    Question("في أي سورة وردت البسملة مرتين؟", listOf("النمل", "هود", "التوبة", "العلق"), 27 to 30),
    Question("من الصحابي الذي ذُكر اسمه في القرآن؟", listOf("زيد بن حارثة", "أسامة بن زيد", "أبو بكر الصديق", "علي بن أبي طالب"), 33 to 37),
)

@Composable
fun QuizScreen(quran: Quran, onBack: () -> Unit) {
    var round by remember { mutableIntStateOf(0) }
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
            LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth().height(10.dp), color = Gold, trackColor = Deep)
            AnimatedContent(index, transitionSpec = {
                (slideInHorizontally { -it } + fadeIn()) togetherWith (slideOutHorizontally { it } + fadeOut())
            }, label = "q") { i ->
                Text(questions[i].text, Modifier.fillMaxWidth().padding(vertical = 24.dp), color = Cream,
                    fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
            options.forEach { option ->
                val color = when {
                    chosen != null && option == q.options[0] && right -> Good
                    chosen == option -> Bad
                    else -> Deep
                }
                GameButton(option, Modifier.fillMaxWidth(), color, enabled = option !in hidden) {
                    if (chosen == null) chosen = option
                }
            }
            if (chosen == null) {
                GameButton("حذف إجابتين", enabled = !fiftyUsed) {
                    fiftyUsed = true
                    hidden = q.options.drop(1).shuffled().take(2).toSet()
                }
            } else {
                Text(if (!right) "إجابة خاطئة" else if (last) "مبروك، أكملت المليون!" else "إجابة صحيحة",
                    color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                val ref = q.ref
                if (right && ref != null) {
                    Text(quran.ayah(ref.first, ref.second), color = Cream, fontSize = 22.sp,
                        lineHeight = 42.sp, textAlign = TextAlign.Center)
                    Text("سورة رقم ${ref.first} - آية ${ref.second}", color = Gold, fontSize = 14.sp)
                }
                GameButton(if (right && !last) "السؤال التالي" else "العب من جديد") {
                    if (right && !last) index++ else round++
                }
            }
        }
        if (right && last) Confetti()
    }
}
