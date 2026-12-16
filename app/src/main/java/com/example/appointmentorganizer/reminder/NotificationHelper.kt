package com.example.appointmentorganizer.reminder

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.appointmentorganizer.MainActivity
import com.example.appointmentorganizer.data.Appointment
import com.example.appointmentorganizer.ui.pretty

object NotificationHelper {

    const val CHANNEL_ID = "appointment_reminders"

    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Appointment reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminders before your upcoming appointments"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission") // we check it below
    fun showReminder(context: Context, appointment: Appointment) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return // no permission
        }

        createChannel(context)

        // open the app when the notification is clicked
        val openApp = PendingIntent.getActivity(
            context,
            appointment.id,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle("Reminder: ${appointment.title}")
            .setContentText("${appointment.category.label} - ${appointment.dateTime.pretty()}")
            .setStyle(
                NotificationCompat.BigTextStyle().bigText(
                    "${appointment.category.label} - ${appointment.dateTime.pretty()}" +
                            (if (appointment.location.isNotBlank()) "\n${appointment.location}" else "") +
                            (if (appointment.notes.isNotBlank()) "\n${appointment.notes}" else "")
                )
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(appointment.id, notification)
    }
}
