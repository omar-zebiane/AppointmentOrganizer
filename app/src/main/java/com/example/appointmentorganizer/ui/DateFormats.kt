package com.example.appointmentorganizer.ui

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")
val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun LocalDate.pretty(): String = format(dateFormatter)
fun LocalTime.pretty(): String = format(timeFormatter)
fun LocalDateTime.pretty(): String = "${toLocalDate().pretty()} at ${toLocalTime().pretty()}"

// duration choices in the form
val durationOptions = listOf(15, 30, 45, 60, 90, 120, 180, 240)

fun durationLabel(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    return when {
        h == 0 -> "$m min"
        m == 0 -> "$h h"
        else -> "$h h $m min"
    }
}
