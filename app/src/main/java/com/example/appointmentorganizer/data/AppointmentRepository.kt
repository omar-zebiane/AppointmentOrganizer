package com.example.appointmentorganizer.data

import kotlinx.coroutines.flow.Flow

class AppointmentRepository(private val dao: AppointmentDao) {

    val upcoming: Flow<List<Appointment>> = dao.getUpcoming()
    val completed: Flow<List<Appointment>> = dao.getCompleted()
    val all: Flow<List<Appointment>> = dao.getAll()

    suspend fun getAllOnce(): List<Appointment> = dao.getAllOnce()

    suspend fun getById(id: Int): Appointment? = dao.getById(id)

    // insert if new (id = 0), otherwise update. returns it with the real id
    suspend fun save(appointment: Appointment): Appointment {
        return if (appointment.id == 0) {
            val newId = dao.insert(appointment).toInt()
            appointment.copy(id = newId)
        } else {
            dao.update(appointment)
            appointment
        }
    }

    suspend fun delete(appointment: Appointment) = dao.delete(appointment)
}
