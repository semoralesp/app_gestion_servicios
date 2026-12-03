package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.PantallaBase
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    idEmpleado: Long,
    onNavigateToLogin: () -> Unit,
    onNavigateToGestionTrabajo: () -> Unit,
    onNavigateToHorario: () -> Unit,
    onNavigateToGastoAlmuerzo: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val state = viewModel.uiState
    val lifecycleOwner = LocalLifecycleOwner.current
    val colores = LocalColoresApp.current

    LaunchedEffect(idEmpleado) {
        viewModel.loadProfile(idEmpleado)
    }

    DisposableEffect(lifecycleOwner, idEmpleado) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadProfile(idEmpleado)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    PantallaBase(tituloHeader = "MI PERFIL") {
        TarjetaFormulario {
            Text(
                text = "Datos personales",
                style = MaterialTheme.typography.headlineSmall,
                color = colores.textoPrincipal
            )

            Spacer(modifier = Modifier.height(8.dp))

            ProfileData("RUT", state.rut)
            ProfileData("Teléfono", state.telefono)
            ProfileData("Nombre", state.nombre)
            ProfileData("Apellidos", state.apellidos)
            ProfileData("Correo electrónico", state.email)
        }

        TarjetaFormulario {
            Text(
                text = "Resumen de trabajos",
                style = MaterialTheme.typography.headlineSmall,
                color = colores.textoPrincipal
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = colores.azulFondo)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Realizados",
                            style = MaterialTheme.typography.titleMedium,
                            color = colores.textoSecundario
                        )
                        Text(
                            text = state.trabajosRealizados.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colores.azulTexto
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = colores.verdeFondo)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "En proceso",
                            style = MaterialTheme.typography.titleMedium,
                            color = colores.textoSecundario
                        )
                        Text(
                            text = state.trabajosEnProceso.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = colores.verdeTexto
                        )
                    }
                }
            }
        }

        BotonPrincipal(
            texto = "Mis Trabajos",
            onClick = onNavigateToGestionTrabajo
        )

        BotonPrincipal(
            texto = "Registrar horario",
            onClick = onNavigateToHorario
        )

        BotonPrincipal(
            texto = "Gastos de Almuerzo",
            onClick = onNavigateToGastoAlmuerzo
        )

        BotonPrincipal(
            texto = "Volver al inicio de sesión",
            onClick = onNavigateToLogin,
            secundario = true
        )
    }
}

@Composable
private fun ProfileData(
    label: String,
    value: String
) {
    val colores = LocalColoresApp.current

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colores.textoSecundario
        )
        Text(
            text = value.ifBlank { "No disponible" },
            style = MaterialTheme.typography.bodyLarge,
            color = colores.textoPrincipal
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}