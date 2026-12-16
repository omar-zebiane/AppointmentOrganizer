@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.appointmentorganizer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.appointmentorganizer.data.Appointment
import com.example.appointmentorganizer.data.Status
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

// month view: dots on days that have appointments, tap a day to see them
@Composable
fun CalendarScreen(
    viewModel: AppointmentViewModel,
    onBack: () -> Unit,
    onAppointmentClick: (Int) -> Unit,
    onAddOnDate: (LocalDate) -> Unit
) {
    val all by viewModel.all.collectAsStateWithLifecycle()
    val conflictIds by viewModel.conflictIds.collectAsStateWithLifecycle()
    val today = remember { LocalDate.now() }

    var month by rememberSaveable { mutableStateOf(YearMonth.from(today)) }
    var selectedDay by rememberSaveable { mutableStateOf(today) }

    // appointments grouped by day so each cell can look itself up quickly
    val byDay = remember(all) { all.groupBy { it.dateTime.toLocalDate() } }
    val dayAppointments = byDay[selectedDay].orEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendar") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onAddOnDate(selectedDay) },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Add on ${selectedDay.format(shortDay)}") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                MonthHeader(
                    month = month,
                    onPrevious = { month = month.minusMonths(1) },
                    onNext = { month = month.plusMonths(1) },
                    onToday = {
                        month = YearMonth.from(today)
                        selectedDay = today
                    }
                )
            }
            item {
                MonthGrid(
                    month = month,
                    today = today,
                    selectedDay = selectedDay,
                    byDay = byDay,
                    conflictIds = conflictIds,
                    onDayClick = { selectedDay = it }
                )
            }
            item {
                Text(
                    selectedDay.pretty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            if (dayAppointments.isEmpty()) {
                item {
                    Text(
                        "Nothing on this day.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(dayAppointments, key = { it.id }) {
                    DayAppointmentRow(
                        appointment = it,
                        hasConflict = it.id in conflictIds,
                        onClick = { onAppointmentClick(it.id) }
                    )
                }
            }
        }
    }
}

private val shortDay = DateTimeFormatter.ofPattern("d MMM")
private val monthTitle = DateTimeFormatter.ofPattern("MMMM yyyy")

@Composable
private fun MonthHeader(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
        }
        Text(
            month.format(monthTitle),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
        }
        TextButton(onClick = onToday) { Text("Today") }
    }
}

@Composable
private fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    selectedDay: LocalDate,
    byDay: Map<LocalDate, List<Appointment>>,
    conflictIds: Set<Int>,
    onDayClick: (LocalDate) -> Unit
) {
    // phone language, read the compose way so it updates if the language changes
    val locale = LocalConfiguration.current.locales[0]
    Column {
        // weekday names, monday first
        Row {
            DayOfWeek.entries.forEach {
                Text(
                    it.getDisplayName(TextStyle.SHORT, locale),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        monthCells(month).chunked(7).forEach { week ->
            Row {
                week.forEach { day ->
                    Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp)) {
                        if (day != null) {
                            DayCell(
                                day = day,
                                isToday = day == today,
                                isSelected = day == selectedDay,
                                appointments = byDay[day].orEmpty(),
                                hasConflict = byDay[day].orEmpty().any { it.id in conflictIds },
                                onClick = { onDayClick(day) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    day: LocalDate,
    isToday: Boolean,
    isSelected: Boolean,
    appointments: List<Appointment>,
    hasConflict: Boolean,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val scheduled = appointments.count { it.status == Status.SCHEDULED }
    val description = buildString {
        append(day.pretty())
        if (appointments.isNotEmpty()) append(", ${appointments.size} appointment(s)")
        if (hasConflict) append(", has a time conflict")
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(if (isSelected) colors.primary else Color.Transparent)
            .then(if (isToday && !isSelected) Modifier.border(1.dp, colors.primary, CircleShape) else Modifier)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description }
    ) {
        Text(
            day.dayOfMonth.toString(),
            color = if (isSelected) colors.onPrimary else colors.onSurface,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal
        )
        if (appointments.isNotEmpty()) {
            // red dot = double booking, normal dot = scheduled, grey = only completed ones
            val dotColor = when {
                hasConflict -> colors.error
                isSelected -> colors.onPrimary
                scheduled > 0 -> colors.primary
                else -> colors.outline
            }
            Box(Modifier.size(6.dp).clip(CircleShape).background(dotColor))
        }
    }
}

@Composable
private fun DayAppointmentRow(
    appointment: Appointment,
    hasConflict: Boolean,
    onClick: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(appointment.title, fontWeight = FontWeight.SemiBold)
                Text(
                    "${appointment.dateTime.toLocalTime().pretty()}–${appointment.endTime.toLocalTime().pretty()} · " +
                            "${appointment.category.label} · ${appointment.status.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (hasConflict) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    Icons.Default.Warning,
                    contentDescription = "Time conflict",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// the days to show for a month: nulls first so day 1 lands on the right weekday
// (monday = first column), then padded with nulls to full weeks
fun monthCells(month: YearMonth): List<LocalDate?> {
    val leading = month.atDay(1).dayOfWeek.value - 1 // monday=1 -> 0 blanks
    val days = (1..month.lengthOfMonth()).map { month.atDay(it) }
    val cells = List<LocalDate?>(leading) { null } + days
    val trailing = (7 - cells.size % 7) % 7
    return cells + List(trailing) { null }
}
