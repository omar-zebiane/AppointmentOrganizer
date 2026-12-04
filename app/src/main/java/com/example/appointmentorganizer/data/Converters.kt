package com.example.appointmentorganizer.data

import androidx.room.TypeConverter
import java.time.LocalDateTime
import java.time.ZoneId

// room can't save LocalDateTime so we store it as a Long (millis)
class Converters {

    @TypeConverter
    fun fromDateTime(value: LocalDateTime?): Long? =
        value?.atZone(ZoneId.systemDefault())?.toInstant()?.toEpochMilli()

    @TypeConverter
    fun toDateTime(value: Long?): LocalDateTime? =
        value?.let {
            java.time.Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDateTime()
        }
}
