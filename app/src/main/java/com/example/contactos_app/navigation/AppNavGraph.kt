package com.example.contactos_app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.contactos_app.ui.screens.ContactDetailScreen
import com.example.contactos_app.ui.screens.ContactFormScreen
import com.example.contactos_app.ui.screens.ContactListScreen
import com.example.contactos_app.viewmodel.ContactViewModel

@Composable
fun AppNavGraph(navController: NavHostController) {
    val viewModel: ContactViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Screen.ContactList.route
    ) {
        composable(Screen.ContactList.route) {
            ContactListScreen(
                viewModel = viewModel,
                onContactClick = { contactId ->
                    navController.navigate(Screen.ContactDetail.createRoute(contactId))
                },
                onAddContact = {
                    navController.navigate(Screen.ContactForm.createRoute())
                }
            )
        }

        composable(
            route = Screen.ContactDetail.route,
            arguments = listOf(navArgument("contactId") { type = NavType.IntType })
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getInt("contactId") ?: return@composable
            ContactDetailScreen(
                contactId = contactId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Screen.ContactForm.createRoute(contactId)) }
            )
        }

        composable(
            route = Screen.ContactForm.route,
            arguments = listOf(
                navArgument("contactId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val contactId = backStackEntry.arguments?.getInt("contactId")?.takeIf { it != -1 }
            ContactFormScreen(
                contactId = contactId,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
