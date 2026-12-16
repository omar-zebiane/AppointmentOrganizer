package com.example.appointmentorganizer.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// reads/writes the backup file the user picked (google drive, downloads, ...)
class BackupManager(
    private val context: Context,
    private val repository: AppointmentRepository
) {

    // returns how many appointments were exported
    suspend fun export(uri: Uri): Int = withContext(Dispatchers.IO) {
        val appointments = repository.getAllOnce()
        context.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()?.use {
            it.write(BackupJson.toJson(appointments))
        } ?: error("Could not open the file")
        appointments.size
    }

    // adds the appointments from the file, skipping ones we already have
    // (same title and same date/time). returns the ones that were added
    suspend fun import(uri: Uri): List<Appointment> = withContext(Dispatchers.IO) {
        val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Could not open the file")
        val fromFile = BackupJson.fromJson(text)
        val existing = repository.getAllOnce().map { it.title to it.dateTime }.toSet()
        fromFile
            .distinctBy { it.title to it.dateTime }
            .filter { (it.title to it.dateTime) !in existing }
            .map { repository.save(it) }
    }
}
