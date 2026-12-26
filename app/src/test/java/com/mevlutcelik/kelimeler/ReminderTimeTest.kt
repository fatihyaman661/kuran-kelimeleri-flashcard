package com.mevlutcelik.kelimeler

import com.mevlutcelik.kelimeler.data.reminder.ReminderScheduler.Companion.nextTrigger
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderTimeTest {
    private val istanbul = ZoneId.of("Europe/Istanbul")
    private val berlin = ZoneId.of("Europe/Berlin")

    private fun at(zone: ZoneId, y: Int, mo: Int, d: Int, h: Int, mi: Int) = ZonedDateTime.of(y, mo, d, h, mi, 0, 0, zone)

    @Test
    fun `later today when the time has not come yet`() {
        assertEquals(at(istanbul, 2026, 12, 9, 20, 0), nextTrigger(at(istanbul, 2026, 12, 9, 15, 30), 20 * 60))
    }

    @Test
    fun `tomorrow when the time has passed or is now`() {
        assertEquals(at(istanbul, 2026, 12, 10, 20, 0), nextTrigger(at(istanbul, 2026, 12, 9, 20, 0), 20 * 60))
        assertEquals(at(istanbul, 2026, 12, 10, 8, 15), nextTrigger(at(istanbul, 2026, 12, 9, 21, 0), 8 * 60 + 15))
    }

    @Test
    fun `month and year boundaries`() {
        assertEquals(at(istanbul, 2027, 1, 1, 7, 0), nextTrigger(at(istanbul, 2026, 12, 31, 23, 59), 7 * 60))
    }

    @Test
    fun `daylight saving gap moves forward instead of skipping the day`() {
        // 29 Mart 2026, Berlin: 02:00 → 03:00; 02:30 yok.
        val next = nextTrigger(at(berlin, 2026, 3, 29, 1, 0), 2 * 60 + 30)
        assertEquals(29, next.dayOfMonth)
        assertEquals(3, next.hour)
    }
}
