package com.example.appointmentorganizer.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.appointmentorganizer.data.AppDatabase
import com.example.appointmentorganizer.data.Appointment
import com.example.appointmentorganizer.data.AppointmentRepository
import com.example.appointmentorganizer.data.Status
import com.example.appointmentorganizer.reminder.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppointmentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        AppointmentRepository(AppDatabase.getDatabase(application).appointmentDao())

    val upcoming: StateFlow<List<Appointment>> = repository.upcoming
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val completed: StateFlow<List<Appointment>> = repository.completed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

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
}
