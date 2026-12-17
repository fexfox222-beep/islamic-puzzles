package com.elshaarawy.puzzles

import android.content.Context

/** يقرأ نص تنزيل كما هو من الملف، من غير أي تعديل على الحروف. */
class Quran(context: Context) {
    private val ayat: Map<Pair<Int, Int>, String> by lazy {
        context.assets.open("quran.txt").bufferedReader(Charsets.UTF_8).useLines { lines ->
            lines.mapNotNull { line ->
                val p = line.split('|', limit = 3)
                val sura = p[0].removePrefix("\uFEFF").toIntOrNull()
                val aya = p.getOrNull(1)?.toIntOrNull()
                if (p.size == 3 && sura != null && aya != null) (sura to aya) to p[2] else null
            }.toMap()
        }
    }

    fun all(): Map<Pair<Int, Int>, String> = ayat

    /** في ملف تنزيل البسملة ملتصقة بأول آية، فنعرضها في سطر لوحدها. */
    fun ayah(sura: Int, aya: Int): String {
        val text = ayat[sura to aya] ?: return ""
        if (aya != 1 || sura == 1 || sura == 9) return text
        val words = text.split(' ')
        return words.take(4).joinToString(" ") + "\n" + words.drop(4).joinToString(" ")
    }
}
