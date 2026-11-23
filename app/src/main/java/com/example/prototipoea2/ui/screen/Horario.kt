package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.viewmodel.HorarioViewModel

@Composable
fun GestionHorarioScreen(
    idEmpleado: Long,
    onRegresarPerfil: () -> Unit,
    horarioViewModel: HorarioViewModel = viewModel()
) {
    val state = horarioViewModel.uiState

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoPantalla)
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaFormulario {
                Text(text = "Gestión de horario")

                Button(
                    onClick = {
                        horarioViewModel.onRegistrarEntradaClick(
                            idEmpleado = idEmpleado
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
                ) {
                    Text(text = "Registrar entrada", color = Color.White)
                }

                Button(
                    onClick = {
                        horarioViewModel.onRegistrarSalidaClick(
                            idEmpleado = idEmpleado
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
                ) {
                    Text(text = "Registrar salida", color = Color.White)
                }

                state.horaEntrada?.let { hora ->
                    Text(text = "Fecha y hora de entrada: ${formatearFechaHora(hora)}")
                }

                state.horaSalida?.let { hora ->
                    Text(text = "Fecha y hora de salida: ${formatearFechaHora(hora)}")
                }

                state.mensaje?.let { mensaje ->
                    Text(text = mensaje)
                }
            }

            Button(
                onClick = onRegresarPerfil,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text(text = "Regresar al perfil", color = Color.White)
            }
        }
    }
}

private fun formatearFechaHora(valor: String): String {
    val fecha = valor.substringBefore("T")
    val tiempo = valor.substringAfter("T").take(5)
    val partes = fecha.split("-")
    return if (partes.size == 3) {
        "${partes[2]}/${partes[1]}/${partes[0]} $tiempo"
    } else {
        valor
    }
}