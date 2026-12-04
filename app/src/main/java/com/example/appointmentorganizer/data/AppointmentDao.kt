package com.example.appointmentorganizer.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    // scheduled ones, nearest first
    @Query("SELECT * FROM appointments WHERE status = 'SCHEDULED' ORDER BY dateTime ASC")
    fun getUpcoming(): Flow<List<Appointment>>

    // completed + cancelled, newest first
    @Query("SELECT * FROM appointments WHERE status != 'SCHEDULED' ORDER BY dateTime DESC")
    fun getCompleted(): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getById(id: Int): Appointment?

    @Insert
    suspend fun insert(appointment: Appointment): Long

    @Update
    suspend fun update(appointment: Appointment)

    @Delete
    suspend fun delete(appointment: Appointment)
}
