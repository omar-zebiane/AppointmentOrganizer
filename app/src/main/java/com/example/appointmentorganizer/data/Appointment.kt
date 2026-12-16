package com.example.appointmentorganizer.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val category: Category,
    val dateTime: LocalDateTime,
    val status: Status = Status.SCHEDULED,
    val notes: String = "",
    val reminder: ReminderOption = ReminderOption.FIFTEEN_MINUTES,
    // added in db version 2
    val durationMinutes: Int = 30,
    val location: String = ""
) {
    // used to check if two appointments overlap
    val endTime: LocalDateTime get() = dateTime.plusMinutes(durationMinutes.toLong())
}

enum class Category(val label: String) {
    DOCTOR("Doctor"),
    DENTIST("Dentist"),
    CAR_SERVICE("Car service"),
    HAIRCUT("Haircut"),
    HOME_REPAIR("Home repair"),
    MEETING("Meeting"),
    OTHER("Other")
}

enum class Status(val label: String) {
    SCHEDULED("Scheduled"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

// DEMO_10_SECONDS is for testing, it fires 10 sec after saving
enum class ReminderOption(val label: String, val minutesBefore: Long) {
    NONE("No reminder", -1),
    AT_TIME("At time of appointment", 0),
    FIVE_MINUTES("5 minutes before", 5),
    FIFTEEN_MINUTES("15 minutes before", 15),
    ONE_HOUR("1 hour before", 60),
    ONE_DAY("1 day before", 60 * 24),
    DEMO_10_SECONDS("Test (10 seconds after saving)", -1)
}
