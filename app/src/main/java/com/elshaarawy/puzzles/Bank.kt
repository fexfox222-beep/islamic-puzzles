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

    private val endings = short.values.map { it.substringAfterLast(' ') }.distinct()

    // آيات قصيرة من المصحف كله للمستويات الصعبة
    private val wide = ayat.filter { (k, v) ->
        val words = v.split(' ')
        k.second > 1 && words.size in 5..12 && words.all { it.length > 2 }
    }
    private val wideEndings = wide.values.map { it.substringAfterLast(' ') }.distinct()

    private fun whichSura(pool: Map<Pair<Int, Int>, String>, range: IntRange): Question? {
        val (key, text) = pool.entries.random()
        if (ayat.values.count { it.contains(text) } != 1) return null
        val others = range.filter { it != key.first }.shuffled().take(3)
        return Question("هذه الآية من أي سورة؟", (listOf(key.first) + others).map { suraNames[it - 1] }, verse = text)
    }

    private fun completeAya(pool: Map<Pair<Int, Int>, String>, words: List<String>): Question? {
        val text = pool.values.random()
        val start = text.substringBeforeLast(' ')
        val last = text.substringAfterLast(' ')
        if (ayat.values.count { it.contains("$start ") } != 1) return null
        val others = words.filter { it != last }.shuffled().take(3)
        return Question("أكمل الآية بالكلمة الصحيحة", listOf(last) + others, verse = "$start ...")
    }

    private fun nextAya(): Question? {
        val (key, text) = wide.entries.random()
        val next = wide[key.first to key.second + 1] ?: return null
        if (ayat.values.count { it == text } != 1) return null
        val others = wide.values.filter { it != next && it != text }.shuffled().take(3)
        return Question("ما الآية التي تأتي بعد هذه الآية؟", listOf(next) + others, verse = text)
    }

    private fun countAyat(range: IntRange): Question {
        val sura = range.random()
        val right = ayaCount.getValue(sura)
        val others = (maxOf(3, right - 12)..right + 12).filter { it != right }.shuffled().take(3)
        return Question("كم عدد آيات سورة ${suraNames[sura - 1]}؟", (listOf(right) + others).map { it.toString() })
    }

    private fun neighbour(): Question {
        val sura = (2..113).random()
        val after = listOf(true, false).random()
        val right = if (after) sura + 1 else sura - 1
        val others = (maxOf(1, sura - 6)..minOf(114, sura + 6)).filter { it != right && it != sura }.shuffled().take(3)
        return Question("ما السورة التي تأتي ${if (after) "بعد" else "قبل"} سورة ${suraNames[sura - 1]} مباشرة؟",
            (listOf(right) + others).map { suraNames[it - 1] })
    }

    private fun generated(level: Int): Question {
        while (true) {
            val q = when (level) {
                1 -> whichSura(short, 78..114)
                2 -> completeAya(short, endings)
                3 -> if (Math.random() < 0.5) neighbour() else countAyat(78..114)
                4 -> if (Math.random() < 0.5) whichSura(wide, 1..114) else completeAya(wide, wideEndings)
                else -> if (Math.random() < 0.6) nextAya() else countAyat(2..77)
            }
            if (q != null) return q
        }
    }

    /**
     * ١٠٠ سؤال على ٥ مستويات، كل مستوى ٢٠ سؤال وأصعب من اللي قبله.
     * spare: أسئلة احتياطية لزرار "غيّر السؤال".
     */
    fun newGame(): Game {
        var seen = prefs.getStringSet("q", emptySet())!!.toSet()
        val used = mutableSetOf<String>()
        fun fresh(level: Int): Question {
            while (true) {
                val q = generated(level)
                if (used.add(q.text + q.verse)) return q
            }
        }
        val spare = mutableMapOf<Int, List<Question>>()
        val main = (1..5).flatMap { level ->
            val all = written.getValue(level)
            var unseen = all.filter { it.text !in seen }
            if (unseen.size < 12) {
                seen = seen - all.map { it.text }.toSet()
                unseen = all
            }
            val picked = unseen.shuffled().take(12)
            seen = seen + picked.map { it.text }
            spare[level] = List(3) { fresh(level) }
            (picked + List(8) { fresh(level) }).shuffled()
        }
        prefs.edit().putStringSet("q", seen).apply()
        return Game(main, spare)
    }
}

class Game(val questions: List<Question>, val spare: Map<Int, List<Question>>)
