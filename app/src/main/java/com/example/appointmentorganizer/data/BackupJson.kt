package com.example.appointmentorganizer.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDateTime

// turns the appointments into a json backup file and back.
// the file can be saved to google drive / downloads and imported on another phone
object BackupJson {

    private const val FORMAT_VERSION = 1

    fun toJson(appointments: List<Appointment>): String {
        val list = JSONArray()
        appointments.forEach { a ->
            list.put(
                JSONObject()
                    .put("title", a.title)
                    .put("category", a.category.name)
                    .put("dateTime", a.dateTime.toString()) // ISO format, e.g. 2026-12-18T09:30
                    .put("durationMinutes", a.durationMinutes)
                    .put("location", a.location)
                    .put("status", a.status.name)
                    .put("notes", a.notes)
                    .put("reminder", a.reminder.name)
            )
        }
        return JSONObject()
            .put("app", "AppointmentOrganizer")
            .put("formatVersion", FORMAT_VERSION)
            .put("exportedAt", LocalDateTime.now().toString())
            .put("appointments", list)
            .toString(2)
    }

    // ids are left at 0 so room gives them new ones when importing.
    // throws if the file isn't one of our backups
    fun fromJson(text: String): List<Appointment> {
        val root = JSONObject(text)
        require(root.optString("app") == "AppointmentOrganizer") { "This is not an Appointment Organizer backup" }
        val list = root.getJSONArray("appointments")
        return (0 until list.length()).map { i ->
            val o = list.getJSONObject(i)
            Appointment(
                title = o.getString("title"),
                category = enumOr(o.optString("category"), Category.OTHER),
                dateTime = LocalDateTime.parse(o.getString("dateTime")),
                durationMinutes = o.optInt("durationMinutes", 30),
                location = o.optString("location", ""),
                status = enumOr(o.optString("status"), Status.SCHEDULED),
                notes = o.optString("notes", ""),
                reminder = enumOr(o.optString("reminder"), ReminderOption.FIFTEEN_MINUTES)
            )
        }
    }

    // unknown values (e.g. from a newer version) fall back to a default instead of crashing
    private inline fun <reified T : Enum<T>> enumOr(name: String, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default
}
