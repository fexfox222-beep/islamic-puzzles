package com.elshaarawy.puzzles

import android.content.Context

/** أول اختيار هو الصح، وبيتلخبط وقت العرض. */
class Question(val text: String, val options: List<String>, val ref: Pair<Int, Int>? = null, val verse: String? = null)

private val suraNames = ("الفاتحة,البقرة,آل عمران,النساء,المائدة,الأنعام,الأعراف,الأنفال,التوبة,يونس,هود,يوسف,الرعد,إبراهيم,الحجر,النحل," +
    "الإسراء,الكهف,مريم,طه,الأنبياء,الحج,المؤمنون,النور,الفرقان,الشعراء,النمل,القصص,العنكبوت,الروم,لقمان,السجدة,الأحزاب,سبأ,فاطر,يس," +
    "الصافات,ص,الزمر,غافر,فصلت,الشورى,الزخرف,الدخان,الجاثية,الأحقاف,محمد,الفتح,الحجرات,ق,الذاريات,الطور,النجم,القمر,الرحمن,الواقعة," +
    "الحديد,المجادلة,الحشر,الممتحنة,الصف,الجمعة,المنافقون,التغابن,الطلاق,التحريم,الملك,القلم,الحاقة,المعارج,نوح,الجن,المزمل,المدثر," +
    "القيامة,الإنسان,المرسلات,النبأ,النازعات,عبس,التكوير,الانفطار,المطففين,الانشقاق,البروج,الطارق,الأعلى,الغاشية,الفجر,البلد,الشمس," +
    "الليل,الضحى,الشرح,التين,العلق,القدر,البينة,الزلزلة,العاديات,القارعة,التكاثر,العصر,الهمزة,الفيل,قريش,الماعون,الكوثر,الكافرون," +
    "النصر,المسد,الإخلاص,الفلق,الناس").split(',')

/** بنك الأسئلة: المكتوبة في الملف + أسئلة بتتولد من نص المصحف نفسه. */
class Bank(context: Context, quran: Quran) {
    private val prefs = context.getSharedPreferences("seen", Context.MODE_PRIVATE)
    private val written: Map<Int, List<Question>> = context.assets.open("questions.txt")
        .bufferedReader().readLines().filter { it.isNotBlank() }
        .map { it.split('|') }
        .groupBy({ it[0].toInt() }, { Question(it[1], it.drop(2)) })

    private val ayat = quran.all()
    private val ayaCount = ayat.keys.groupingBy { it.first }.eachCount()

    // آيات قصيرة من جزء عم، من غير أول آية عشان البسملة
    private val short = ayat.filter { (k, v) ->
        val words = v.split(' ')
        k.first >= 78 && k.second > 1 && words.size in 3..9 && words.all { it.length > 2 }
    }

    private fun whichSura(): Question? {
        val (key, text) = short.entries.random()
        if (ayat.values.count { it.contains(text) } != 1) return null
        val others = (78..114).filter { it != key.first }.shuffled().take(3)
        return Question("هذه الآية من أي سورة؟", (listOf(key.first) + others).map { suraNames[it - 1] }, verse = text)
    }

    private fun completeAya(): Question? {
        val text = short.values.random()
        val start = text.substringBeforeLast(' ')
        val last = text.substringAfterLast(' ')
        if (ayat.values.count { it.contains("$start ") } != 1) return null
        val others = short.values.map { it.substringAfterLast(' ') }.distinct().filter { it != last }.shuffled().take(3)
        return Question("أكمل الآية بالكلمة الصحيحة", listOf(last) + others, verse = "$start ...")
    }

    private fun countAyat(): Question {
        val sura = (78..114).random()
        val right = ayaCount.getValue(sura)
        val others = (3..50).filter { it != right }.sortedBy { kotlin.math.abs(it - right) + Math.random() * 6 }.take(3)
        return Question("كم عدد آيات سورة ${suraNames[sura - 1]}؟", (listOf(right) + others).map { it.toString() })
    }

    private fun generated(make: () -> Question?): Question {
        while (true) make()?.let { return it }
    }

    /** ١٥ سؤال من السهل للصعب، والمكتوبة اللي ظهرت ما تتكررش لحد ما البنك يخلص. */
    fun newGame(): List<Question> {
        var seen = prefs.getStringSet("q", emptySet())!!.toSet()
        val game = (1..3).flatMap { level ->
            val all = written.getValue(level)
            var fresh = all.filter { it.text !in seen }
            if (fresh.size < 3) {
                seen = seen - all.map { it.text }.toSet()
                fresh = all
            }
            val picked = fresh.shuffled().take(3)
            seen = seen + picked.map { it.text }
            val auto = when (level) {
                1 -> listOf(generated(::whichSura), generated(::whichSura))
                2 -> listOf(generated(::completeAya), generated(::completeAya))
                else -> listOf(countAyat(), generated(::completeAya))
            }
            (picked + auto).shuffled()
        }
        prefs.edit().putStringSet("q", seen).apply()
        return game
    }
}
