package com.mevlutcelik.kelimeler

import com.mevlutcelik.kelimeler.presentation.study.artOfDay
import org.junit.Assert.assertEquals
import org.junit.Test

class FinishedArtTest {
    @Test
    fun `art changes every day and starts over after the last one`() {
        for (size in 1..7) {
            val arts = List(size) { it }
            val shown = (20_000L until 20_000L + size).map { artOfDay(arts, it) }
            assertEquals(arts.toSet(), shown.toSet())
            assertEquals(shown.first(), artOfDay(arts, 20_000L + size))
        }
    }

    @Test
    fun `a day before 1970 does not crash`() {
        assertEquals(2, artOfDay(listOf(0, 1, 2), -1))
    }
}
