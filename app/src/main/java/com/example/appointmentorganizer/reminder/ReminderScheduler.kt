package com.example.appointmentorganizer.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.appointmentorganizer.data.Appointment
import com.example.appointmentorganizer.data.ReminderOption
import com.example.appointmentorganizer.data.Status
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private fun workName(appointmentId: Int) = "reminder_$appointmentId"

    // when the notification should show (null = no reminder)
    fun reminderTime(
        option: ReminderOption,
        appointmentTime: LocalDateTime,
        now: LocalDateTime = LocalDateTime.now()
    ): LocalDateTime? = when (option) {
        ReminderOption.NONE -> null
        ReminderOption.DEMO_10_SECONDS -> now.plusSeconds(10)
        else -> appointmentTime.minusMinutes(option.minutesBefore)
    }

    fun schedule(context: Context, appointment: Appointment) {
        // remove the old one first in case the date changed
        cancel(context, appointment.id)
        if (appointment.status != Status.SCHEDULED) return

        val now = LocalDateTime.now()
        val fireAt = reminderTime(appointment.reminder, appointment.dateTime, now) ?: return

        val delayMillis = when {
            fireAt.isAfter(now) -> Duration.between(now, fireAt).toMillis()
            // reminder time passed but the appointment didn't yet, so notify now
            appointment.dateTime.isAfter(now) -> 0L
            else -> return // appointment is already in the past
        }

        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_APPOINTMENT_ID to appointment.id))
            .addTag("reminder")
            .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(workName(appointment.id), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(context: Context, appointmentId: Int) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(appointmentId))
    }
}
