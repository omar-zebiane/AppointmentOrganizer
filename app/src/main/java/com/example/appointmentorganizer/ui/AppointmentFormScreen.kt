@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.appointmentorganizer.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.appointmentorganizer.data.Appointment
import com.example.appointmentorganizer.data.Category
import com.example.appointmentorganizer.data.ReminderOption
import com.example.appointmentorganizer.data.Status
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import kotlinx.coroutines.launch

// same screen for add and edit
@Composable
fun AppointmentFormScreen(
    viewModel: AppointmentViewModel,
    appointmentId: Int, // -1 = new
    onDone: () -> Unit
) {
    val isEdit = appointmentId != -1
    val defaultStart = remember { LocalDateTime.now().plusHours(1).withMinute(0) }

    // rememberSaveable so the form doesn't reset when rotating
    var title by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.DOCTOR) }
    var date by rememberSaveable { mutableStateOf(defaultStart.toLocalDate()) }
    var time by rememberSaveable { mutableStateOf(defaultStart.toLocalTime()) }
    var status by rememberSaveable { mutableStateOf(Status.SCHEDULED) }
    var notes by rememberSaveable { mutableStateOf("") }
    var reminder by rememberSaveable { mutableStateOf(ReminderOption.FIFTEEN_MINUTES) }
    var loaded by rememberSaveable { mutableStateOf(!isEdit) }
    var titleError by rememberSaveable { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    fun saveAppointment() {
        if (title.isBlank()) {
            titleError = true
            // go back up so the user sees the error on the title
            scope.launch { scrollState.animateScrollTo(0) }
            return
        }
        viewModel.save(
            Appointment(
                id = if (isEdit) appointmentId else 0,
                title = title.trim(),
                category = category,
                dateTime = LocalDateTime.of(date, time),
                status = status,
                notes = notes.trim(),
                reminder = reminder
            )
        )
        onDone()
    }

    // load the appointment when editing
    LaunchedEffect(appointmentId) {
        if (isEdit && !loaded) {
            viewModel.getById(appointmentId)?.let {
                title = it.title
                category = it.category
                date = it.dateTime.toLocalDate()
                time = it.dateTime.toLocalTime()
                status = it.status
                notes = it.notes
                reminder = it.reminder
            }
            loaded = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit appointment" else "New appointment") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        // save button stays at the bottom so you don't have to scroll to it
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Button(
                    onClick = { saveAppointment() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding() // stays above the keyboard
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(if (isEdit) "Save changes" else "Create appointment")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; titleError = false },
                label = { Text("Title *") },
                placeholder = { Text("e.g. Car oil change") },
                isError = titleError,
                supportingText = { if (titleError) Text("Title is required") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            DropdownField(
                label = "Category",
                selected = category,
                options = Category.entries,
                optionLabel = { it.label },
                onSelected = { category = it }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.weight(1f)) {
                    Text(date.pretty())
                }
                OutlinedButton(onClick = { showTimePicker = true }, modifier = Modifier.weight(1f)) {
                    Text(time.pretty())
                }
            }

            if (isEdit) {
                DropdownField(
                    label = "Status",
                    selected = status,
                    options = Status.entries,
                    optionLabel = { it.label },
                    onSelected = { status = it }
                )
            }

            ReminderSection(
                selected = reminder,
                appointmentTime = LocalDateTime.of(date, time),
                onSelected = { reminder = it }
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes (address, phone, what to bring...)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showDatePicker) {
        // the date picker uses UTC millis
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = time.hour,
            initialMinute = time.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    time = LocalTime.of(timeState.hour, timeState.minute)
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun <T> DropdownField(
    label: String,
    selected: T,
    options: List<T>,
    optionLabel: (T) -> String,
    onSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = optionLabel(selected),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Default.ArrowDropDown, contentDescription = null) },
            modifier = Modifier.fillMaxWidth()
        )
        // so clicking anywhere on the field opens the menu
        // (the semantics part lets TalkBack read it, because this box covers the text field)
        Box(
            Modifier
                .matchParentSize()
                .clickable(onClickLabel = "Choose $label") { expanded = true }
                .semantics { contentDescription = "$label: ${optionLabel(selected)}" }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
