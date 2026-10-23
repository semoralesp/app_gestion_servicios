package com.example.prototipoea2.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.prototipoea2.ui.screen.GastoAlmuerzoScreen
import com.example.prototipoea2.ui.screen.GestionTrabajoScreen
import com.example.prototipoea2.ui.screen.LoginScreen
import com.example.prototipoea2.ui.screen.ProfileScreen
import com.example.prototipoea2.ui.screen.RegisterScreen
import com.example.prototipoea2.ui.screen.GestionHorarioScreen
object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile/{email}"
    const val GestionTrabajo="gestion_trabajo/{email}"
    const val Horario = "Ingreso_horario/{email}"
    const val GastoAlmuerzo = "Gasto_almuerzo/{email}"


}
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onNavigateToProfile = { email ->
                    navController.navigate("profile/$email")
                }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable(Routes.PROFILE) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email").orEmpty()

            ProfileScreen(
                email = email,
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onNavigateToGestionTrabajo = {
                    navController.navigate(Routes.GestionTrabajo.replace("{email}", Uri.encode(email)))
                },
                onNavigateToHorario = {
                    navController.navigate(Routes.Horario.replace("{email}", Uri.encode(email)))
                },
                onNavigateToGastoAlmuerzo = {
                    navController.navigate(Routes.GastoAlmuerzo.replace("{email}", Uri.encode(email)))
                }
            )
        }
        composable(Routes.GestionTrabajo) {backStackEntry ->
            val emailEmpleado = backStackEntry.arguments?.getString("email").orEmpty()
            GestionTrabajoScreen(
                emailEmpleado = emailEmpleado,
                onRegresarPerfil = {navController.popBackStack()}
            )
        }
        composable(Routes.Horario) {backStackEntry ->
            val emailEmpleado = backStackEntry.arguments?.getString("email").orEmpty()
            GestionHorarioScreen(
                emailEmpleado = emailEmpleado,
                onRegresarPerfil = { navController.popBackStack()
                }
            )
        }

        composable(Routes.GastoAlmuerzo){backStackEntry ->
            val emailEmpleado = backStackEntry.arguments?.getString("email").orEmpty()
            GastoAlmuerzoScreen(emailEmpleado = emailEmpleado, onRegresarPerfil = {navController.popBackStack()})
        }
    }
}