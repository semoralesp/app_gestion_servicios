package com.example.prototipoea2.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.viewmodel.HorarioViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.MaterialTheme

@Composable
fun GestionHorarioScreen(
    idEmpleado: Long,
    onRegresarPerfil: () -> Unit,
    horarioViewModel: HorarioViewModel = viewModel()
) {
    val state = horarioViewModel.uiState
    val context = LocalContext.current
    LaunchedEffect(idEmpleado) {
        horarioViewModel.cargarHistorial(idEmpleado)
    }
    var esEntrada by remember {
        mutableStateOf(true)
    }
    val permisos = arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION
    )
    val launcherPermisos = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        val permitido =
            resultado[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    resultado[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (permitido) {
            if (esEntrada) {
                horarioViewModel.onRegistrarEntradaClick(
                    idEmpleado, context)
            } else {
                horarioViewModel.onRegistrarSalidaClick(
                    idEmpleado, context)
            }
        } else {
            horarioViewModel.mostrarMensaje(
                "Debes permitir el acceso a la ubicación.")
        }
    }
    fun solicitarUbicacion(entrada: Boolean) {
        esEntrada = entrada
        val permitido = permisos.any { permiso ->
            ContextCompat.checkSelfPermission(
                context, permiso) == PackageManager.PERMISSION_GRANTED
        }
        if (permitido) {
            if (entrada) {
                horarioViewModel.onRegistrarEntradaClick(
                    idEmpleado, context)
            } else {
                horarioViewModel.onRegistrarSalidaClick(idEmpleado, context)
            }
        } else {
            launcherPermisos.launch(permisos)
        }
    }
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoPantalla)
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            TarjetaFormulario {
                Text(text = "Gestión de horario")
                Button(
                    onClick = {
                        solicitarUbicacion(true)
                    },
                    enabled = !horarioViewModel.registrando,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BotonOscuro)
                ) {
                    Text(
                        text = "Registrar entrada",
                        color = Color.White)
                }
                state.horaEntrada?.let { hora ->
                    Text(
                        text = "Fecha y hora de entrada: " + formatearFechaHora(hora))
                    Text(
                        text = "Ubicación de entrada: " + (state.direccionEntrada ?: "Dirección no disponible"))
                }

                Button(
                    onClick = {
                        solicitarUbicacion(false)
                    },
                    enabled = !horarioViewModel.registrando,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BotonOscuro)
                ) {
                    Text(
                        text = "Registrar salida",
                        color = Color.White)
                }

                state.horaSalida?.let { hora ->

                    Text(
                        text = "Fecha y hora de salida: " + formatearFechaHora(hora))
                    Text(
                        text = "Ubicación de salida: " +
                                (state.direccionSalida ?: "Dirección no disponible")
                    )
                }
                state.mensaje?.let { mensaje ->
                    Text(text = mensaje)
                }
            }
            Text(
                text = "Historial de asistencia",
                style = MaterialTheme.typography.headlineSmall
            )
            horarioViewModel.mensajeHistorial?.let { mensaje ->
                Text(text = mensaje)
            }
            if (
                horarioViewModel.historial.isEmpty() &&
                horarioViewModel.mensajeHistorial == null
            ) {
                Text("No hay asistencias registradas.")
            }
            for (horario in horarioViewModel.historial) {
                TarjetaFormulario {
                    Text(
                        text = "Entrada: " +
                                (horario.horaEntrada?.let {
                                    formatearFechaHora(it)
                                } ?: "Sin registro")
                    )
                    Text(
                        text = "Salida: " +
                                (horario.horaSalida?.let {
                                    formatearFechaHora(it)
                                } ?: "Sin registro")
                    )
                }
            }
            Button(
                onClick = onRegresarPerfil,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Gray
                )
            ) {
                Text(
                    text = "Regresar al perfil",
                    color = Color.White
                )
            }
        }
    }
}
private fun formatearFechaHora(valor: String): String {
    val fecha = valor.substringBefore("T")
    val tiempo = valor.substringAfter("T").take(5)
    val partes = fecha.split("-")
    return if (partes.size == 3) {
        "${partes[2]}/${partes[1]}/${partes[0]} $tiempo" }
    else {
        valor
    }
}