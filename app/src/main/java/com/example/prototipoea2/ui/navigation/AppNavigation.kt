package com.example.prototipoea2.ui.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.prototipoea2.data.api.RetrofitCliente
import com.example.prototipoea2.ui.screen.AdministradorScreen
import com.example.prototipoea2.ui.screen.GastoAlmuerzoScreen
import com.example.prototipoea2.ui.screen.GestionHorarioScreen
import com.example.prototipoea2.ui.screen.GestionTrabajoScreen
import com.example.prototipoea2.ui.screen.LoginScreen
import com.example.prototipoea2.ui.screen.ProfileScreen
import com.example.prototipoea2.ui.screen.RegisterScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile/{idEmpleado}"
    const val GestionTrabajo = "gestion_trabajo/{idEmpleado}"
    const val Horario = "Ingreso_horario/{idEmpleado}"
    const val GastoAlmuerzo = "Gasto_almuerzo/{idEmpleado}"
    const val ADMIN = "administrador"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var idAdminActual by remember { mutableLongStateOf(4L) }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToProfile = { idEmpleado ->
                    navController.navigate("profile/$idEmpleado")
                },
                onNavigateToAdmin = {
                    navController.navigate(Routes.ADMIN) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegresarAdmin = {
                    navController.popBackStack()
                }
            )
        }
        composable(Routes.PROFILE) { backStackEntry ->
            val idEmpleado = backStackEntry.arguments
                ?.getString("idEmpleado")
                ?.toLongOrNull() ?: 0L

            ProfileScreen(
                idEmpleado = idEmpleado,
                onNavigateToLogin = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.LOGIN) {
                            inclusive = true
                        }
                    }
                },
                onNavigateToGestionTrabajo = {
                    navController.navigate("gestion_trabajo/$idEmpleado")
                },
                onNavigateToHorario = {
                    navController.navigate("Ingreso_horario/$idEmpleado")
                },
                onNavigateToGastoAlmuerzo = {
                    navController.navigate("Gasto_almuerzo/$idEmpleado")
                }
            )
        }
        composable(Routes.GestionTrabajo) { backStackEntry ->
            val idEmpleado = backStackEntry.arguments?.getString("idEmpleado")?.toLongOrNull()
            if (idEmpleado != null && idEmpleado > 0L) {
                GestionTrabajoScreen(
                    idEmpleado = idEmpleado,
                    onRegresarPerfil = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.Horario) { backStackEntry ->
            val idEmpleado = backStackEntry.arguments
                ?.getString("idEmpleado")
                ?.toLongOrNull()
            if (idEmpleado != null && idEmpleado > 0L) {
                GestionHorarioScreen(
                    idEmpleado = idEmpleado,
                    onRegresarPerfil = { navController.popBackStack() }
                )
            } else {
                Text(
                    text = "Error: No se recibió un ID válido. ID: $idEmpleado"
                )
            }
        }
        composable(Routes.GastoAlmuerzo) { backStackEntry ->
            val idEmpleado = backStackEntry.arguments
                ?.getString("idEmpleado")
                ?.toLongOrNull()
            if (idEmpleado != null && idEmpleado > 0L) {
                GastoAlmuerzoScreen(
                    idEmpleado = idEmpleado,
                    onRegresarPerfil = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.ADMIN) {
            AdministradorScreen(
                onNavigateToRegister = {
                    navController.navigate(Routes.REGISTER)
                },
                onNavigateToPerfil = {
                    navController.navigate("profile/$idAdminActual")
                },
                onNavigateToGestionTrabajo = {
                    navController.navigate("gestion_trabajo/$idAdminActual")
                },
                onNavigateToHorario = {
                    navController.navigate("Ingreso_horario/$idAdminActual")
                },
                onNavigateToGastoAlmuerzo = {
                    navController.navigate("Gasto_almuerzo/$idAdminActual")
                },
                onCerrarSesion = {
                    RetrofitCliente.borrarAutorizacionAdmin()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.ADMIN) {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}