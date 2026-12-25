package com.mevlutcelik.kelimeler

import com.mevlutcelik.kelimeler.data.recitation.RecitationTimings
import com.mevlutcelik.kelimeler.data.recitation.VerseRef
import com.mevlutcelik.kelimeler.data.recitation.WordStart
import com.mevlutcelik.kelimeler.data.recitation.isOffline
import com.mevlutcelik.kelimeler.data.recitation.trimCache
import com.mevlutcelik.kelimeler.data.recitation.wordAt
import com.mevlutcelik.kelimeler.data.recitation.wordRange
import java.io.File
import java.io.IOException
import java.net.ConnectException
import java.net.UnknownHostException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class RecitationTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `verse is read from the example source`() {
        assertEquals(VerseRef(2, 255), VerseRef.ofSource("Bakara 2/255"))
        assertNull(VerseRef.ofSource("Bakara"))
        assertNull(VerseRef.ofSource(null))
    }

    @Test
    fun `word ranges follow the spaces`() {
        val text = "قَالَ رَبِّ ٱغْفِرْ"
        assertEquals(text.split(' '), (0..2).map { text.substring(wordRange(text, it)!!) })
        assertNull(wordRange(text, 3))
    }

    @Test
    fun `differences add up and unknown words are skipped`() {
        val timings = RecitationTimings.parse(sequenceOf("# açıklama", "1:1 6 56 - 184", "1:2 10"))
        val words = timings.of(VerseRef(1, 1))
        assertEquals(listOf(WordStart(0, 60), WordStart(1, 620), WordStart(3, 2460)), words)
        assertNull(words.wordAt(59))
        assertEquals(1, words.wordAt(2459))
        assertEquals(3, words.wordAt(99_999))
        assertTrue(timings.of(VerseRef(9, 9)).isEmpty())
    }

    @Test
    fun `bundled timings cover the mushaf`() {
        val timings = File("../data/kiraat-zamanlari.txt").useLines { RecitationTimings.parse(it) }
        assertEquals(6235, timings.size)
        assertEquals(listOf(60, 620, 1320, 2460), timings.of(VerseRef(1, 1)).map { it.startMs })
        // Kelime sırası metne uymadığı için bilerek dışarıda.
        assertTrue(timings.of(VerseRef(10, 1)).isEmpty())
    }

    @Test
    fun `offline is told apart from server errors`() {
        assertTrue(isOffline(UnknownHostException("everyayah.com")))
        assertTrue(isOffline(ConnectException("Network is unreachable")))
        assertFalse(isOffline(IOException("HTTP 503: 001001.mp3")))
    }

    @Test
    fun `cache drops the least recently played files first`() {
        val files = (1..4).map { i ->
            folder.newFile("$i.mp3").apply { writeBytes(ByteArray(100)); setLastModified(i * 10_000L) }
        }
        trimCache(files.shuffled(), maxBytes = 250)
        assertEquals(listOf(false, false, true, true), files.map { it.exists() })
        trimCache(files.takeLast(1), maxBytes = 10)
        assertTrue(files.last().exists())
    }
}
