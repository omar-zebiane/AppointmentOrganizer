package com.example.appointmentorganizer

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.appointmentorganizer.reminder.NotificationHelper
import com.example.appointmentorganizer.ui.AppNavigation
import com.example.appointmentorganizer.ui.theme.AppointmentOrganizerTheme

class MainActivity : ComponentActivity() {

    // notification permission (android 13+)
    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        NotificationHelper.createChannel(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            AppointmentOrganizerTheme {
                AppNavigation()
            }
        }
    }
}
