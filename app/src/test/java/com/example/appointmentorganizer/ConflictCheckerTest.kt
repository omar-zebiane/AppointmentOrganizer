package com.example.appointmentorganizer

import com.example.appointmentorganizer.data.Appointment
import com.example.appointmentorganizer.data.Category
import com.example.appointmentorganizer.data.ConflictChecker
import com.example.appointmentorganizer.data.Status
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class ConflictCheckerTest {

    private fun appt(id: Int, hour: Int, minute: Int = 0, duration: Int = 60, status: Status = Status.SCHEDULED) =
        Appointment(
            id = id,
            title = "A$id",
            category = Category.OTHER,
            dateTime = LocalDateTime.of(2026, 12, 18, hour, minute),
            durationMinutes = duration,
            status = status
        )

    @Test
    fun overlapping_appointments_conflict() {
        // 10:00-11:00 and 10:30-11:30
        assertTrue(ConflictChecker.overlaps(appt(1, 10), appt(2, 10, 30)))
    }

    @Test
    fun back_to_back_appointments_do_not_conflict() {
        // 10:00-11:00 then 11:00-12:00
        assertFalse(ConflictChecker.overlaps(appt(1, 10), appt(2, 11)))
    }

    @Test
    fun one_inside_another_conflicts() {
        // 09:00-13:00 contains 10:00-10:15
        assertTrue(ConflictChecker.overlaps(appt(1, 9, duration = 240), appt(2, 10, duration = 15)))
    }

    @Test
    fun completed_appointments_are_ignored() {
        val done = appt(2, 10, status = Status.COMPLETED)
        assertTrue(ConflictChecker.conflictsFor(appt(1, 10), listOf(done)).isEmpty())
    }

    @Test
    fun an_appointment_does_not_conflict_with_itself() {
        // editing appointment 1 shouldn't warn about appointment 1
        val a = appt(1, 10)
        assertTrue(ConflictChecker.conflictsFor(a, listOf(a)).isEmpty())
    }

    @Test
    fun ids_with_conflicts_finds_all_clashing_ones() {
        val list = listOf(
            appt(1, 9),             // 09-10, clashes with 2
            appt(2, 9, 30),         // 09:30-10:30
            appt(3, 12),            // alone
            appt(4, 14, duration = 30),
            appt(5, 14, 15)         // clashes with 4
        )
        assertEquals(setOf(1, 2, 4, 5), ConflictChecker.idsWithConflicts(list))
    }
}
