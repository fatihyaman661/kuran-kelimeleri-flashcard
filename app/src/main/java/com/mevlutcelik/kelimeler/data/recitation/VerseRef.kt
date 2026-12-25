package com.mevlutcelik.kelimeler.data.recitation

/** Bir ayetin yeri; sure ve ayet numarası Hafs (Kûfe) sayımına göre. */
data class VerseRef(val surah: Int, val ayah: Int) {
    companion object {
        private val SOURCE = Regex("""(\d+)/(\d+)$""")

        /** Örneğin kaynağından okur ("Bakara 2/255"); tanınmayan biçimde null. */
        fun ofSource(source: String?): VerseRef? {
            val (surah, ayah) = SOURCE.find(source ?: return null)?.destructured ?: return null
            return VerseRef(surah.toInt(), ayah.toInt())
        }
    }
}

/** [index] sırasındaki (0'dan) kelimenin metindeki aralığı; kelimeler boşlukla ayrılır. */
fun wordRange(text: String, index: Int): IntRange? {
    var start = 0
    repeat(index) {
        start = text.indexOf(' ', start) + 1
        if (start == 0) return null
    }
    val end = text.indexOf(' ', start).let { if (it == -1) text.length else it }
    return (start until end).takeUnless { it.isEmpty() }
}
