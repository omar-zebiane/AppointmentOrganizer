package com.example.appointmentorganizer.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.appointmentorganizer.data.AppDatabase
import com.example.appointmentorganizer.data.Status

class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val id = inputData.getInt(KEY_APPOINTMENT_ID, -1)
        if (id == -1) return Result.failure()

        // get it again from the db in case it got edited or completed
        val appointment = AppDatabase.getDatabase(applicationContext)
            .appointmentDao()
            .getById(id)
            ?: return Result.success() // it was deleted

        if (appointment.status == Status.SCHEDULED) {
            NotificationHelper.showReminder(applicationContext, appointment)
        }
        return Result.success()
    }

    companion object {
        const val KEY_APPOINTMENT_ID = "appointment_id"
    }
}
