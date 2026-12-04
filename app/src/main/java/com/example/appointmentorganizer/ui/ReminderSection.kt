package com.example.appointmentorganizer.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appointmentorganizer.data.ReminderOption
import com.example.appointmentorganizer.reminder.ReminderScheduler
import java.time.LocalDateTime

@Composable
fun ReminderSection(
    selected: ReminderOption,
    appointmentTime: LocalDateTime,
    onSelected: (ReminderOption) -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp).selectableGroup()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Notifications, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Reminder", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            ReminderOption.entries.forEach { option ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = option == selected,
                            onClick = { onSelected(option) },
                            role = Role.RadioButton
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = option == selected, onClick = null)
                    Spacer(Modifier.width(8.dp))
                    Text(option.label, modifier = Modifier.padding(vertical = 10.dp))
                }
            }

            // tell the user when the notification will come
            val now = LocalDateTime.now()
            val fireAt = ReminderScheduler.reminderTime(selected, appointmentTime, now)
            val preview = when {
                fireAt == null -> "You won't get a notification for this appointment."
                selected == ReminderOption.DEMO_10_SECONDS -> "You'll get the notification about 10 seconds after saving."
                fireAt.isAfter(now) -> "You'll be notified on ${fireAt.pretty()}."
                appointmentTime.isAfter(now) -> "That time already passed - you'll be notified right after saving."
                else -> "This appointment is in the past, so no reminder will be sent."
            }
            Text(
                preview,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
