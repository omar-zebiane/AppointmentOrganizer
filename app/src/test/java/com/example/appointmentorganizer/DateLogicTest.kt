package com.example.appointmentorganizer

import com.example.appointmentorganizer.data.ReminderOption
import com.example.appointmentorganizer.reminder.ReminderScheduler
import com.example.appointmentorganizer.ui.durationLabel
import com.example.appointmentorganizer.ui.monthCells
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth

class DateLogicTest {

    private val appointmentTime = LocalDateTime.of(2026, 12, 18, 10, 0)
    private val now = LocalDateTime.of(2026, 12, 16, 8, 0)

    @Test
    fun reminder_fifteen_minutes_before() {
        assertEquals(
            LocalDateTime.of(2026, 12, 18, 9, 45),
            ReminderScheduler.reminderTime(ReminderOption.FIFTEEN_MINUTES, appointmentTime, now)
        )
    }

    @Test
    fun reminder_one_day_before() {
        assertEquals(
            LocalDateTime.of(2026, 12, 17, 10, 0),
            ReminderScheduler.reminderTime(ReminderOption.ONE_DAY, appointmentTime, now)
        )
    }

    @Test
    fun no_reminder_gives_null() {
        assertNull(ReminderScheduler.reminderTime(ReminderOption.NONE, appointmentTime, now))
    }

    @Test
    fun test_reminder_is_ten_seconds_after_now() {
        assertEquals(now.plusSeconds(10), ReminderScheduler.reminderTime(ReminderOption.DEMO_10_SECONDS, appointmentTime, now))
    }

    @Test
    fun december_2026_starts_on_tuesday() {
        // 1 Dec 2026 is a Tuesday, so one blank cell (monday) before it
        val cells = monthCells(YearMonth.of(2026, 12))
        assertNull(cells[0])
        assertEquals(LocalDate.of(2026, 12, 1), cells[1])
        assertEquals(0, cells.size % 7) // always full weeks
        assertEquals(31, cells.count { it != null })
    }

    @Test
    fun duration_labels() {
        assertEquals("30 min", durationLabel(30))
        assertEquals("1 h", durationLabel(60))
        assertEquals("1 h 30 min", durationLabel(90))
    }
}
