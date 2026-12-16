package com.example.appointmentorganizer

import com.example.appointmentorganizer.data.Appointment
import com.example.appointmentorganizer.data.BackupJson
import com.example.appointmentorganizer.data.Category
import com.example.appointmentorganizer.data.ReminderOption
import com.example.appointmentorganizer.data.Status
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class BackupJsonTest {

    @Test
    fun export_then_import_gives_back_the_same_appointments() {
        val original = listOf(
            Appointment(
                id = 7,
                title = "Dentist check-up",
                category = Category.DENTIST,
                dateTime = LocalDateTime.of(2026, 12, 18, 9, 30),
                status = Status.SCHEDULED,
                notes = "bring x-rays",
                reminder = ReminderOption.ONE_HOUR,
                durationMinutes = 45,
                location = "Hamra Street, Beirut"
            ),
            Appointment(
                id = 8,
                title = "Oil change",
                category = Category.CAR_SERVICE,
                dateTime = LocalDateTime.of(2026, 11, 2, 15, 0),
                status = Status.COMPLETED
            )
        )

        val restored = BackupJson.fromJson(BackupJson.toJson(original))

        // ids are reset to 0 so the database gives new ones on import
        assertEquals(original.map { it.copy(id = 0) }, restored)
    }

    @Test(expected = IllegalArgumentException::class)
    fun random_json_is_rejected() {
        BackupJson.fromJson("""{"hello": "world"}""")
    }

    @Test
    fun unknown_category_falls_back_to_other() {
        val json = """
            {"app":"AppointmentOrganizer","appointments":[
              {"title":"X","category":"SPACESHIP","dateTime":"2026-12-18T10:00"}
            ]}
        """.trimIndent()
        assertEquals(Category.OTHER, BackupJson.fromJson(json).single().category)
    }
}
