package com.mevlutcelik.kelimeler

import com.mevlutcelik.fsrs.Rating
import com.mevlutcelik.kelimeler.data.study.LastRound
import org.junit.Assert.assertEquals
import org.junit.Test

class LastRoundTest {

    @Test
    fun `words not known in the last round wait for the next session`() {
        val round = LastRound()
            .after("a", Rating.Again, newLeft = 0, reviewsDue = 0)
            .after("b", Rating.Hard, newLeft = 0, reviewsDue = 0)
            .after("c", Rating.Good, newLeft = 0, reviewsDue = 0)
            .after("d", Rating.Easy, newLeft = 0, reviewsDue = 0)
        assertEquals(setOf("a", "b"), round.waiting)
    }

    @Test
    fun `words keep repeating while new words or reviews remain`() {
        assertEquals(LastRound(), LastRound().after("a", Rating.Again, newLeft = 1, reviewsDue = 0))
        assertEquals(LastRound(), LastRound().after("a", Rating.Again, newLeft = 0, reviewsDue = 1))
    }

    @Test
    fun `undoing the answer brings the word back`() {
        assertEquals(setOf("b"), LastRound(setOf("a", "b")).undo("a").waiting)
    }
}
