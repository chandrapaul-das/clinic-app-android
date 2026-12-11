package com.example.clinic_app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.clinic_app.ui.screens.auth.LoginScreen
import com.example.clinic_app.ui.screens.auth.TenantOnboardingScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object PatientSearch : Screen("patient_search")
}

@Composable
fun AppNavigation(
    startDestination: String = Screen.Login.route,
    onTenantConfigLoaded: (primaryHex: String?, secondaryHex: String?) -> Unit = { _, _ -> }
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToOnboarding = {
                    navController.navigate(Screen.Onboarding.route)
                }
            )
        }

        composable(Screen.Onboarding.route) {
            TenantOnboardingScreen(
                onOnboardingSuccess = {
                    navController.navigate(Screen.Dashboard.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Dashboard.route) {
            // Dashboard Container Screen
            com.example.clinic_app.ui.screens.dashboard.DashboardScreen(
                onNavigateToSearch = {
                    navController.navigate(Screen.PatientSearch.route)
                }
            )
        }

        composable(Screen.PatientSearch.route) {
            // Patient Search Screen
            com.example.clinic_app.ui.screens.patients.PatientSearchScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
