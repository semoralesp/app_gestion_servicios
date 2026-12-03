package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.model.AlmuerzoModel
import com.example.prototipoea2.model.EmpleadoResumen
import com.example.prototipoea2.ui.components.Header
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.AlmuerzoViewModel

@Composable
fun GestionAlmuerzoScreen(
    idEmpleado: Long,
    onRegresarAdmin: () -> Unit,
    almuerzoViewModel: AlmuerzoViewModel = viewModel()
) {
    val colores = LocalColoresApp.current
    var usuarioFiltroId by rememberSaveable { mutableStateOf<Long?>(null) }

    var almuerzoAEditar by remember { mutableStateOf<AlmuerzoModel?>(null) }
    var almuerzoAEliminar by remember { mutableStateOf<AlmuerzoModel?>(null) }

    val empleadosDisponibles: List<EmpleadoResumen> = remember(
        almuerzoViewModel.empleados,
        almuerzoViewModel.historial,
        idEmpleado
    ) {
        val mapaBase = almuerzoViewModel.empleados.associateBy { it.id }.toMutableMap()
        almuerzoViewModel.historial.mapNotNull { it.idEmpleado }.forEach { empId ->
            mapaBase.putIfAbsent(empId, EmpleadoResumen(id = empId))
        }
        mapaBase.putIfAbsent(idEmpleado, EmpleadoResumen(id = idEmpleado))
        mapaBase.values.sortedBy { it.nombreCompleto.lowercase() }
    }

    val nombresPorId: Map<Long, String> = remember(empleadosDisponibles) {
        empleadosDisponibles.associate { it.id to it.nombreCompleto }
    }

    LaunchedEffect(idEmpleado) {
        almuerzoViewModel.cargarEmpleados()
        almuerzoViewModel.cargarHistorial(null)
    }

    val almuerzosFiltrados = remember(almuerzoViewModel.historial, usuarioFiltroId) {
        val invertidos = almuerzoViewModel.historial.reversed()
        if (usuarioFiltroId == null) {
            invertidos
        } else {
            invertidos.filter { it.idEmpleado == usuarioFiltroId }
        }
    }

    Scaffold(
        containerColor = colores.fondoPantalla,
        topBar = { Header("") }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colores.fondoPantalla)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaFormulario {
                Text(
                    text = "Todos los gastos de almuerzo",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = colores.textoPrincipal
                )

                SelectorFiltroUsuario(
                    empleados = empleadosDisponibles,
                    usuarioSeleccionadoId = usuarioFiltroId,
                    onSeleccionarUsuario = { usuarioFiltroId = it }
                )

                almuerzoViewModel.mensajeHistorial?.let { mensaje ->
                    Text(text = mensaje, color = colores.textoPrincipal)
                }

                if (
                    almuerzosFiltrados.isEmpty() &&
                    almuerzoViewModel.mensajeHistorial == null
                ) {
                    Text(
                        text = "No hay gastos de almuerzo registrados para el filtro seleccionado",
                        color = colores.textoSecundario
                    )
                }

                almuerzosFiltrados.forEach { almuerzo ->
                    key(almuerzo.id) {
                        val nombreEmpleado = almuerzo.idEmpleado?.let { empId ->
                            nombresPorId[empId] ?: "Usuario #$empId"
                        } ?: "Sin asignar"

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colores.fondoInput, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Local: ${almuerzo.nombreLocal}",
                                fontWeight = FontWeight.SemiBold,
                                color = colores.textoPrincipal
                            )
                            Text("Descripción: ${almuerzo.descripcion}", color = colores.textoPrincipal)
                            Text("Costo: \$${almuerzo.costo}", color = colores.textoPrincipal)
                            Text("Empleado: $nombreEmpleado", color = colores.textoPrincipal)
                            Text("Fecha: ${almuerzo.fecha ?: "-"}", color = colores.textoSecundario)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { almuerzoAEditar = almuerzo },
                                    enabled = almuerzo.id != null && !almuerzoViewModel.procesandoAccion,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colores.boton,
                                        contentColor = colores.textoBoton
                                    )
                                ) {
                                    Text("Editar", color = colores.textoBoton)
                                }

                                Button(
                                    onClick = { almuerzoAEliminar = almuerzo },
                                    enabled = almuerzo.id != null && !almuerzoViewModel.procesandoAccion,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Eliminar", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onRegresarAdmin,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Gray,
                    contentColor = Color.White
                )
            ) {
                Text("Volver", color = Color.White)
            }
        }
    }

    almuerzoAEditar?.let { almuerzo ->
        var nuevoLocal by remember(almuerzo.id) { mutableStateOf(almuerzo.nombreLocal) }
        var nuevaDescripcion by remember(almuerzo.id) { mutableStateOf(almuerzo.descripcion) }
        var nuevoCosto by remember(almuerzo.id) { mutableStateOf(almuerzo.costo.toString()) }
        var errorValidacion by remember { mutableStateOf(false) }

        AlertDialog(
            containerColor = colores.tarjeta,
            titleContentColor = colores.textoPrincipal,
            textContentColor = colores.textoPrincipal,
            onDismissRequest = { almuerzoAEditar = null },
            title = { Text("Editar gasto de almuerzo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InputGris(
                        value = nuevoLocal,
                        onValueChange = {
                            nuevoLocal = it
                            errorValidacion = false
                        },
                        label = "Nombre del local",
                        isError = errorValidacion && nuevoLocal.isBlank()
                    )
                    InputGris(
                        value = nuevaDescripcion,
                        onValueChange = {
                            nuevaDescripcion = it
                            errorValidacion = false
                        },
                        label = "Descripción del almuerzo",
                        isError = errorValidacion && nuevaDescripcion.isBlank(),
                        singleLine = false,
                        minLines = 2
                    )
                    InputGris(
                        value = nuevoCosto,
                        onValueChange = { texto ->
                            nuevoCosto = texto.filter { it.isDigit() }
                            errorValidacion = false
                        },
                        label = "Costo",
                        isError = errorValidacion && (nuevoCosto.toIntOrNull() ?: 0) <= 0,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    if (errorValidacion) {
                        Text(
                            text = "Completa local, descripción y un costo mayor a 0",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val costoInt = nuevoCosto.toIntOrNull() ?: 0
                        if (nuevoLocal.isBlank() || nuevaDescripcion.isBlank() || costoInt <= 0) {
                            errorValidacion = true
                        } else {
                            almuerzo.id?.let { id ->
                                almuerzoViewModel.editarAlmuerzo(
                                    idAlmuerzo = id,
                                    nuevoLocal = nuevoLocal.trim(),
                                    nuevaDescripcion = nuevaDescripcion.trim(),
                                    nuevoCosto = costoInt
                                )
                            }
                            almuerzoAEditar = null
                        }
                    }
                ) {
                    Text("Guardar", color = colores.textoPrincipal)
                }
            },
            dismissButton = {
                TextButton(onClick = { almuerzoAEditar = null }) {
                    Text("Cancelar", color = colores.textoSecundario)
                }
            }
        )
    }

    almuerzoAEliminar?.let { almuerzo ->
        AlertDialog(
            containerColor = colores.tarjeta,
            titleContentColor = colores.textoPrincipal,
            textContentColor = colores.textoPrincipal,
            onDismissRequest = { almuerzoAEliminar = null },
            title = { Text("Eliminar gasto de almuerzo") },
            text = {
                Text("¿Seguro que deseas eliminar \"${almuerzo.nombreLocal}\"? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        almuerzo.id?.let { id ->
                            almuerzoViewModel.eliminarAlmuerzo(id)
                        }
                        almuerzoAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { almuerzoAEliminar = null }) {
                    Text("Cancelar", color = colores.textoSecundario)
                }
            }
        )
    }
}