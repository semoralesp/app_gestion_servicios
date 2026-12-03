package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.model.EmpleadoResumen
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.PantallaBase
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.HorarioViewModel

@Composable
fun GestionHorarioAdminScreen(
    idEmpleado: Long,
    onRegresarAdmin: () -> Unit,
    horarioViewModel: HorarioViewModel = viewModel()
) {
    val colores = LocalColoresApp.current
    var usuarioFiltroId by rememberSaveable { mutableStateOf<Long?>(null) }

    val empleadosDisponibles: List<EmpleadoResumen> = remember(
        horarioViewModel.empleados,
        horarioViewModel.historial,
        idEmpleado
    ) {
        val mapaBase = horarioViewModel.empleados.associateBy { it.id }.toMutableMap()
        horarioViewModel.historial.mapNotNull { it.idEmpleado }.forEach { empId ->
            mapaBase.putIfAbsent(empId, EmpleadoResumen(id = empId))
        }
        mapaBase.putIfAbsent(idEmpleado, EmpleadoResumen(id = idEmpleado))
        mapaBase.values.sortedBy { it.nombreCompleto.lowercase() }
    }

    val nombresPorId: Map<Long, String> = remember(empleadosDisponibles) {
        empleadosDisponibles.associate { it.id to it.nombreCompleto }
    }

    LaunchedEffect(idEmpleado) {
        horarioViewModel.cargarEmpleados()
        horarioViewModel.cargarHistorial(null)
    }

    val horariosFiltrados = remember(horarioViewModel.historial, usuarioFiltroId) {
        val invertidos = horarioViewModel.historial.reversed()
        if (usuarioFiltroId == null) {
            invertidos
        } else {
            invertidos.filter { it.idEmpleado == usuarioFiltroId }
        }
    }

    PantallaBase(tituloHeader = "GESTIÓN DE HORARIOS") {
        TarjetaFormulario {
            Text(
                text = "Todos los registros de horario",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colores.textoPrincipal
            )

            SelectorFiltroUsuario(
                empleados = empleadosDisponibles,
                usuarioSeleccionadoId = usuarioFiltroId,
                onSeleccionarUsuario = { usuarioFiltroId = it }
            )

            horarioViewModel.mensajeHistorial?.let { mensaje ->
                Text(text = mensaje, color = colores.textoPrincipal)
            }

            if (
                horariosFiltrados.isEmpty() &&
                horarioViewModel.mensajeHistorial == null
            ) {
                Text(
                    text = "No hay registros de horario para el filtro seleccionado",
                    color = colores.textoSecundario
                )
            }

            horariosFiltrados.forEach { horario ->
                key(horario.id) {
                    val nombreEmpleado = horario.idEmpleado?.let { empId ->
                        nombresPorId[empId] ?: "Usuario #$empId"
                    } ?: "Sin asignar"

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colores.fondoInput, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Empleado: $nombreEmpleado",
                            fontWeight = FontWeight.SemiBold,
                            color = colores.textoPrincipal
                        )
                        Text(
                            text = "Entrada: " + (horario.horaEntrada?.let {
                                formatearFechaHoraAdminHorario(it)
                            } ?: "Sin registro"),
                            color = colores.textoPrincipal
                        )
                        horario.direccionEntrada?.let { dir ->
                            Text("Ubicación entrada: $dir", color = colores.textoSecundario)
                        }
                        Text(
                            text = "Salida: " + (horario.horaSalida?.let {
                                formatearFechaHoraAdminHorario(it)
                            } ?: "Sin registro"),
                            color = colores.textoPrincipal
                        )
                        horario.direccionSalida?.let { dir ->
                            Text("Ubicación salida: $dir", color = colores.textoSecundario)
                        }
                    }
                }
            }
        }

        BotonPrincipal(
            texto = "Volver",
            onClick = onRegresarAdmin,
            secundario = true
        )
    }
}

private fun formatearFechaHoraAdminHorario(valor: String): String {
    val fecha = valor.substringBefore("T")
    val tiempo = valor.substringAfter("T").take(5)
    val partes = fecha.split("-")
    return if (partes.size == 3) {
        "${partes[2]}/${partes[1]}/${partes[0]} $tiempo"
    } else {
        valor
    }
}