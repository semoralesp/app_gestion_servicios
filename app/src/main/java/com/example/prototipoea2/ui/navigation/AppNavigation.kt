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
import com.example.prototipoea2.ui.screen.DetallesEmpleadoScreen
import com.example.prototipoea2.ui.screen.GastoAlmuerzoScreen
import com.example.prototipoea2.ui.screen.GestionAlmuerzoScreen
import com.example.prototipoea2.ui.screen.GestionHorarioAdminScreen
import com.example.prototipoea2.ui.screen.GestionHorarioScreen
import com.example.prototipoea2.ui.screen.GestionTrabajoAdminScreen
import com.example.prototipoea2.ui.screen.GestionTrabajoScreen
import com.example.prototipoea2.ui.screen.LoginScreen
import com.example.prototipoea2.ui.screen.ProfileScreen
import com.example.prototipoea2.ui.screen.RegisterScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val PROFILE = "profile/{idEmpleado}"
    const val GestionTrabajo = "gestion_trabajo/{idEmpleado}"
    const val GESTION_TRABAJO_ADMIN = "gestion_trabajo_admin/{idEmpleado}"
    const val Horario = "Ingreso_horario/{idEmpleado}"
    const val GESTION_HORARIO_ADMIN = "gestion_horario_admin/{idEmpleado}"
    const val GastoAlmuerzo = "Gasto_almuerzo/{idEmpleado}"
    const val GESTION_ALMUERZO_ADMIN = "gestion_almuerzo_admin/{idEmpleado}"
    const val ADMIN = "administrador"
    const val DETALLES_EMPLEADO = "detalles_empleado/{idEmpleado}"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    var idAdminActual by remember { mutableLongStateOf(0L) }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onNavigateToProfile = { idEmpleado ->
                    navController.navigate("profile/$idEmpleado")
                },
                onNavigateToAdmin = { idEmpleado ->
                    idAdminActual = idEmpleado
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
                    RetrofitCliente.borrarAutorizacionAdmin()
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
        composable(Routes.GESTION_TRABAJO_ADMIN) { backStackEntry ->
            val idEmpleado = backStackEntry.arguments?.getString("idEmpleado")?.toLongOrNull()
            if (idEmpleado != null && idEmpleado > 0L) {
                GestionTrabajoAdminScreen(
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
        composable(Routes.GESTION_HORARIO_ADMIN) { backStackEntry ->
            val idEmpleado = backStackEntry.arguments
                ?.getString("idEmpleado")
                ?.toLongOrNull()
            if (idEmpleado != null && idEmpleado > 0L) {
                GestionHorarioAdminScreen(
                    idEmpleado = idEmpleado,
                    onRegresarAdmin = { navController.popBackStack() }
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
        composable(Routes.GESTION_ALMUERZO_ADMIN) { backStackEntry ->
            val idEmpleado = backStackEntry.arguments
                ?.getString("idEmpleado")
                ?.toLongOrNull()
            if (idEmpleado != null && idEmpleado > 0L) {
                GestionAlmuerzoScreen(
                    idEmpleado = idEmpleado,
                    onRegresarAdmin = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.DETALLES_EMPLEADO) { backStackEntry ->
            val idEmpleado = backStackEntry.arguments
                ?.getString("idEmpleado")
                ?.toLongOrNull()
            if (
                RetrofitCliente.autorizacionAdmin != null &&
                idEmpleado != null &&
                idEmpleado > 0L
            ) {
                DetallesEmpleadoScreen(
                    idEmpleado = idEmpleado,
                    onRegresarAdmin = {
                        navController.popBackStack()
                    }
                )
            } else {
                Text("No tienes autorización o el ID no es válido.")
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
                    navController.navigate("gestion_trabajo_admin/$idAdminActual")
                },
                onNavigateToHorario = {
                    navController.navigate("gestion_horario_admin/$idAdminActual")
                },
                onNavigateToGastoAlmuerzo = {
                    navController.navigate("gestion_almuerzo_admin/$idAdminActual")
                },
                onNavigateToDetalles = { idEmpleado: Long ->
                    navController.navigate("detalles_empleado/$idEmpleado")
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