package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.Footer
import com.example.prototipoea2.ui.components.Header
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.BotonOscuro
import com.example.prototipoea2.ui.theme.FondoPantalla
import com.example.prototipoea2.ui.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    email: String,
    onNavigateToLogin: () -> Unit,
    onNavigateToGestionTrabajo: () -> Unit,
    onNavigateToHorario: () -> Unit,
    onNavigateToGastoAlmuerzo: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    LaunchedEffect(email) {
        viewModel.loadProfile(context, email)
    }

    Scaffold(
        topBar = { Header("MI PERFIL") },
        bottomBar = { Footer() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoPantalla)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaFormulario {
                Text(
                    text = "Datos personales",
                    style = MaterialTheme.typography.headlineSmall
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
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Realizados",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.DarkGray
                            )
                            Text(
                                text = state.trabajosRealizados.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF3B5BDB)
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FFF4))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "En proceso",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.DarkGray
                            )
                            Text(
                                text = state.trabajosEnProceso.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF0CA678)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onNavigateToGestionTrabajo,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text("Gestionar Trabajos", color = Color.White)
            }

            Button(
                onClick = onNavigateToHorario,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text(text = "Registrar entrada", color = Color.White)
            }

            Button(
                onClick = onNavigateToGastoAlmuerzo,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text("Gastos de Almuerzo", color = Color.White)
            }

            Button(
                onClick = onNavigateToLogin,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("Volver al inicio de sesión", color = Color.White)
            }
        }
    }
}

@Composable
private fun ProfileData(
    label: String,
    value: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray
        )
        Text(
            text = value.ifBlank { "No disponible" },
            style = MaterialTheme.typography.bodyLarge
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
}