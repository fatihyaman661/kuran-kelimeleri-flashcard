package com.mevlutcelik.kelimeler.data.recitation

/** Bir kelimenin kayıtta başladığı an; [word] ayetteki sırası (0'dan). */
data class WordStart(val word: Int, val startMs: Int)

/**
 * Kıraat kaydında her kelimenin başlangıcı (data/kiraat-zamanlari.txt, scripts/build_recitation.py üretir).
 * Her satır bir ayettir: `sure:ayet a b c …`. Sayılar sırayla kelimelerin başlangıcıdır: saniyenin yüzde biri,
 * bir öncekine göre fark olarak. `-` zamanı bilinmeyen kelime, # ile başlayan satır açıklamadır.
 */
class RecitationTimings private constructor(private val verses: Map<VerseRef, List<WordStart>>) {

    val size get() = verses.size

    fun of(verse: VerseRef): List<WordStart> = verses[verse].orEmpty()

    companion object {
        fun parse(lines: Sequence<String>): RecitationTimings = RecitationTimings(
            lines.filter { it.isNotBlank() && !it.startsWith("#") }.associate { line ->
                val parts = line.split(' ')
                val (surah, ayah) = parts[0].split(':').map(String::toInt)
                var hundredths = 0
                VerseRef(surah, ayah) to parts.drop(1).mapIndexedNotNull { word, item ->
                    if (item == "-") return@mapIndexedNotNull null
                    hundredths += item.toInt()
                    WordStart(word, hundredths * 10)
                }
            },
        )
    }
}

/** [positionMs] anında okunan kelime; ilk kelimeden önce null. Kelime arasındaki nefeste son kelime kalır. */
fun List<WordStart>.wordAt(positionMs: Int): Int? = lastOrNull { it.startMs <= positionMs }?.word
