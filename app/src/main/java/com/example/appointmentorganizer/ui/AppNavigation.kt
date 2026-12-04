package com.example.appointmentorganizer.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val LIST = "list"
    const val FORM = "form?id={id}"
    fun form(id: Int = -1) = "form?id=$id"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    // same viewmodel for both screens
    val viewModel: AppointmentViewModel = viewModel()

    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            AppointmentListScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(Routes.form()) },
                onAppointmentClick = { id -> navController.navigate(Routes.form(id)) }
            )
        }
        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entry ->
            AppointmentFormScreen(
                viewModel = viewModel,
                appointmentId = entry.arguments?.getInt("id") ?: -1,
                onDone = { navController.popBackStack() }
            )
        }
    }
}
