package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.Footer
import com.example.prototipoea2.ui.components.Header
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.viewmodel.AlmuerzoViewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.MaterialTheme

val FondoPantalla = Color(0xFFF8F9FA)
val BotonOscuro = Color(0xFF13111C)

@Composable
fun GastoAlmuerzoScreen(
    idEmpleado: Long,
    onRegresarPerfil: () -> Unit,
    almuerzoViewModel: AlmuerzoViewModel = viewModel()
) {
    val state = almuerzoViewModel.uiState
    LaunchedEffect(idEmpleado) {
        almuerzoViewModel.cargarHistorial(idEmpleado)
    }
    Scaffold(
        topBar = { Header("Registre su almuerzo") },
        bottomBar = { Footer() },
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
                InputGris(
                    value = state.nombreLocal,
                    onValueChange = { almuerzoViewModel.onNombreLocal(it) },
                    label = "Nombre del Local",
                    isError = state.errorNombreLocal,
                    supportingText = {
                        if (state.errorNombreLocal) {
                            Text("El nombre del local es obligatorio")
                        }
                    }
                )

                InputGris(
                    value = state.descripcion,
                    onValueChange = { almuerzoViewModel.onDescripcion(it) },
                    label = "Descripcion del almuerzo",
                    isError = state.errorDescripcion,
                    supportingText = {
                        if (state.errorDescripcion) {
                            Text("La descripcion es obligatoria")
                        }
                    },
                    singleLine = false,
                    minLines = 2
                )

                InputGris(
                    value = if (state.costo < 0) "" else state.costo.toString(),
                    onValueChange = { textoIngresado ->
                        val costoInt = textoIngresado.filter { it.isDigit() }.toIntOrNull() ?: 0
                        almuerzoViewModel.onCosto(costoInt)
                    },
                    label = "Costo(Ej: $5000)",
                    isError = state.errorCosto,
                    supportingText = {
                        if (state.errorCosto) {
                            Text("Ingrese un costo valido mayor a 0")
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )

                Button(
                    onClick = {
                        almuerzoViewModel.onRegistrarAlmuerzoClick(
                            idEmpleado = idEmpleado
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
                ) {
                    Text("Ingresar almuerzo", color = Color.White)
                }

                state.mensaje?.let { mensaje ->
                    Text(text = mensaje)
                }
            }
            Text(
                text = "Historial de almuerzos",
                style = MaterialTheme.typography.headlineSmall
            )
            almuerzoViewModel.mensajeHistorial?.let { mensaje ->
                Text(text = mensaje)
            }
            if (
                almuerzoViewModel.historial.isEmpty() &&
                almuerzoViewModel.mensajeHistorial == null
            ) {
                Text("No hay almuerzos registrados.")
            }
            for (almuerzo in almuerzoViewModel.historial) {
                TarjetaFormulario {
                    Text(
                        text = almuerzo.nombreLocal,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Descripción: ${almuerzo.descripcion}"
                    )
                    Text(
                        text = "Costo: \$${almuerzo.costo}"
                    )
                    Text(
                        text = "Fecha: ${almuerzo.fecha ?: "-"}"
                    )
                }
            }
            Button(
                onClick = onRegresarPerfil,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("Regresar al perfil", color = Color.White)
            }
        }
    }
}