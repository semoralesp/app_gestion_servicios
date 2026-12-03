package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.components.PantallaBase
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.AlmuerzoViewModel

@Composable
fun GastoAlmuerzoScreen(
    idEmpleado: Long,
    onRegresarPerfil: () -> Unit,
    almuerzoViewModel: AlmuerzoViewModel = viewModel()
) {
    val state = almuerzoViewModel.uiState
    val colores = LocalColoresApp.current

    LaunchedEffect(idEmpleado) {
        almuerzoViewModel.cargarHistorial(idEmpleado)
    }

    PantallaBase(tituloHeader = "Registre su almuerzo") {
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

            BotonPrincipal(
                texto = "Ingresar almuerzo",
                onClick = {
                    almuerzoViewModel.onRegistrarAlmuerzoClick(
                        idEmpleado = idEmpleado
                    )
                }
            )

            state.mensaje?.let { mensaje ->
                Text(text = mensaje, color = colores.textoPrincipal)
            }
        }

        Text(
            text = "Historial de almuerzos",
            style = MaterialTheme.typography.headlineSmall,
            color = colores.textoPrincipal
        )

        almuerzoViewModel.mensajeHistorial?.let { mensaje ->
            Text(text = mensaje, color = colores.textoPrincipal)
        }

        if (
            almuerzoViewModel.historial.isEmpty() &&
            almuerzoViewModel.mensajeHistorial == null
        ) {
            Text("No hay almuerzos registrados.", color = colores.textoSecundario)
        }

        for (almuerzo in almuerzoViewModel.historial) {
            TarjetaFormulario {
                Text(
                    text = almuerzo.nombreLocal,
                    style = MaterialTheme.typography.titleMedium,
                    color = colores.textoPrincipal
                )
                Text(
                    text = "Descripción: ${almuerzo.descripcion}",
                    color = colores.textoPrincipal
                )
                Text(
                    text = "Costo: \$${almuerzo.costo}",
                    color = colores.textoPrincipal
                )
                Text(
                    text = "Fecha: ${almuerzo.fecha ?: "-"}",
                    color = colores.textoSecundario
                )
            }
        }

        BotonPrincipal(
            texto = "Regresar al perfil",
            onClick = onRegresarPerfil,
            secundario = true
        )
    }
}