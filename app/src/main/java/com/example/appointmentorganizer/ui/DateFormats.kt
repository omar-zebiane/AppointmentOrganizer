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
