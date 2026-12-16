package com.example.appointmentorganizer.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appointmentorganizer.data.AppDatabase
import com.example.appointmentorganizer.data.Appointment
import com.example.appointmentorganizer.data.AppointmentRepository
import com.example.appointmentorganizer.data.BackupManager
import com.example.appointmentorganizer.data.ConflictChecker
import com.example.appointmentorganizer.data.Status
import com.example.appointmentorganizer.reminder.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppointmentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        AppointmentRepository(AppDatabase.getDatabase(application).appointmentDao())

    private val backupManager = BackupManager(application, repository)

    val upcoming: StateFlow<List<Appointment>> = repository.upcoming
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val completed: StateFlow<List<Appointment>> = repository.completed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // all appointments, for the calendar
    val all: StateFlow<List<Appointment>> = repository.all
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ids of upcoming appointments that overlap with another one
    val conflictIds: StateFlow<Set<Int>> = repository.upcoming
        .map { ConflictChecker.idsWithConflicts(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    suspend fun getById(id: Int): Appointment? = repository.getById(id)

    fun save(appointment: Appointment) {
        viewModelScope.launch {
            val saved = repository.save(appointment)
            // schedule the reminder (or cancel it if not needed anymore)
            ReminderScheduler.schedule(getApplication(), saved)
        }
    }

    fun markCompleted(appointment: Appointment) {
        save(appointment.copy(status = Status.COMPLETED))
    }

    fun delete(appointment: Appointment) {
        viewModelScope.launch {
            repository.delete(appointment)
            ReminderScheduler.cancel(getApplication(), appointment.id)
        }
    }

    // backup: returns a message to show on screen
    suspend fun exportBackup(uri: Uri): String = try {
        val count = backupManager.export(uri)
        "Backup saved ($count appointment${if (count == 1) "" else "s"})."
    } catch (e: Exception) {
        "Export failed: ${e.message}"
    }

    suspend fun importBackup(uri: Uri): String = try {
        val added = backupManager.import(uri)
        // imported appointments need their reminders scheduled too
        added.forEach { ReminderScheduler.schedule(getApplication(), it) }
        if (added.isEmpty()) "Nothing new to import, you already have all of these."
        else "Restored ${added.size} appointment${if (added.size == 1) "" else "s"}."
    } catch (e: Exception) {
        "Import failed: ${e.message}"
    }
}
