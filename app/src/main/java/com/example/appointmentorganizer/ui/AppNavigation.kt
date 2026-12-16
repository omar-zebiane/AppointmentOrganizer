package com.example.appointmentorganizer.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import java.time.LocalDate

object Routes {
    const val LIST = "list"
    const val CALENDAR = "calendar"
    const val BACKUP = "backup"

    // id = -1 means new. date is an epoch day, used when adding from the calendar
    const val FORM = "form?id={id}&date={date}"
    fun form(id: Int = -1, date: LocalDate? = null) = "form?id=$id&date=${date?.toEpochDay() ?: -1L}"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // same viewmodel for all screens
    val viewModel: AppointmentViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            AppointmentListScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(Routes.form()) },
                onAppointmentClick = { id -> navController.navigate(Routes.form(id)) },
                onCalendarClick = { navController.navigate(Routes.CALENDAR) },
                onBackupClick = { navController.navigate(Routes.BACKUP) }
            )
        }
        composable(
            route = Routes.FORM,
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                    defaultValue = -1
                },
                navArgument("date") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            )
        ) { entry ->
            val epochDay = entry.arguments?.getLong("date") ?: -1L
            AppointmentFormScreen(
                viewModel = viewModel,
                appointmentId = entry.arguments?.getInt("id") ?: -1,
                initialDate = if (epochDay == -1L) null else LocalDate.ofEpochDay(epochDay),
                onDone = { navController.popBackStack() }
            )
        }
        composable(Routes.CALENDAR) {
            CalendarScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onAppointmentClick = { id -> navController.navigate(Routes.form(id)) },
                onAddOnDate = { day -> navController.navigate(Routes.form(date = day)) }
            )
        }
        composable(Routes.BACKUP) {
            BackupScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
