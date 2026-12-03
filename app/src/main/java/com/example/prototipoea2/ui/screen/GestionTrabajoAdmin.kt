package com.example.prototipoea2.ui.screen

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.model.EmpleadoResumen
import com.example.prototipoea2.model.TrabajoModel
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.TrabajoViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun GestionTrabajoAdminScreen(
    idEmpleado: Long,
    onRegresarPerfil: () -> Unit,
    trabajoViewModel: TrabajoViewModel = viewModel()
) {
    val context = LocalContext.current
    val colores = LocalColoresApp.current

    var idTrabajoSeleccionado by rememberSaveable { mutableStateOf<Long?>(null) }
    var usuarioFiltroId by rememberSaveable { mutableStateOf<Long?>(null) }

    var trabajoAEditar by remember { mutableStateOf<TrabajoModel?>(null) }
    var trabajoAReasignar by remember { mutableStateOf<TrabajoModel?>(null) }
    var trabajoAEliminar by remember { mutableStateOf<TrabajoModel?>(null) }
    var fotoAmpliada by remember { mutableStateOf<Bitmap?>(null) }

    val empleadosDisponibles: List<EmpleadoResumen> = remember(
        trabajoViewModel.empleados,
        trabajoViewModel.trabajos,
        idEmpleado
    ) {
        val mapaBase = trabajoViewModel.empleados.associateBy { it.id }.toMutableMap()
        trabajoViewModel.trabajos.mapNotNull { it.idEmpleado }.forEach { empId ->
            mapaBase.putIfAbsent(empId, EmpleadoResumen(id = empId))
        }
        mapaBase.putIfAbsent(idEmpleado, EmpleadoResumen(id = idEmpleado))
        mapaBase.values.sortedBy { it.nombreCompleto.lowercase() }
    }

    val nombresPorId: Map<Long, String> = remember(empleadosDisponibles) {
        empleadosDisponibles.associate { it.id to it.nombreCompleto }
    }

    LaunchedEffect(idEmpleado) {
        trabajoViewModel.cargarEmpleados()
        trabajoViewModel.cargarTrabajos(null)
    }

    val trabajosFiltrados = remember(trabajoViewModel.trabajos, usuarioFiltroId) {
        val invertidos = trabajoViewModel.trabajos.reversed()
        if (usuarioFiltroId == null) {
            invertidos
        } else {
            invertidos.filter { it.idEmpleado == usuarioFiltroId }
        }
    }

    val launcherCamaraAdicional = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        val idTrabajo = idTrabajoSeleccionado
        idTrabajoSeleccionado = null
        if (bitmap != null && idTrabajo != null) {
            try {
                val archivo = File(
                    context.filesDir,
                    "foto_trabajo_${idTrabajo}_${System.currentTimeMillis()}.png"
                )
                FileOutputStream(archivo).use { salida ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, salida))
                }
                trabajoViewModel.agregarFotoTrabajo(idTrabajo, archivo)
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "No se pudo guardar la fotografía",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fotoAmpliada?.let { bitmap ->
        AlertDialog(
            containerColor = colores.tarjeta,
            titleContentColor = colores.textoPrincipal,
            textContentColor = colores.textoPrincipal,
            onDismissRequest = { fotoAmpliada = null },
            title = { Text("Fotografía del trabajo") },
            text = {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Fotografía ampliada",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit
                )
            },
            confirmButton = {
                TextButton(onClick = { fotoAmpliada = null }) {
                    Text("Cerrar", color = colores.textoPrincipal)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colores.fondoPantalla)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TarjetaFormulario {
            Text(
                text = "Todos los trabajos",
                fontWeight = FontWeight.Bold,
                color = colores.textoPrincipal
            )

            SelectorFiltroUsuario(
                empleados = empleadosDisponibles,
                usuarioSeleccionadoId = usuarioFiltroId,
                onSeleccionarUsuario = { usuarioFiltroId = it }
            )

            if (trabajosFiltrados.isEmpty()) {
                Text(
                    text = "No hay trabajos registrados para el filtro seleccionado",
                    color = colores.textoSecundario
                )
            }

            trabajosFiltrados.forEach { trabajo ->
                key(trabajo.id) {
                    val nombreEmpleado = trabajo.idEmpleado?.let { empId ->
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
                            text = "Trabajo: ${trabajo.nombreTrabajo}",
                            fontWeight = FontWeight.SemiBold,
                            color = colores.textoPrincipal
                        )
                        Text("Descripción: ${trabajo.descripcion}", color = colores.textoPrincipal)
                        Text("Empleado: $nombreEmpleado", color = colores.textoPrincipal)
                        Text("Fecha: ${trabajo.fecha ?: "-"}", color = colores.textoSecundario)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { trabajoAEditar = trabajo },
                                enabled = trabajo.id != null && !trabajoViewModel.procesandoAccion,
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
                                onClick = { trabajoAReasignar = trabajo },
                                enabled = trabajo.id != null && !trabajoViewModel.procesandoAccion,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colores.boton,
                                    contentColor = colores.textoBoton
                                )
                            ) {
                                Text("Reasignar", color = colores.textoBoton)
                            }
                        }

                        Button(
                            onClick = { trabajoAEliminar = trabajo },
                            enabled = trabajo.id != null && !trabajoViewModel.procesandoAccion,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Eliminar trabajo", color = Color.White)
                        }

                        Button(
                            onClick = {
                                trabajo.id?.let { id ->
                                    idTrabajoSeleccionado = id
                                    launcherCamaraAdicional.launch(null)
                                }
                            },
                            enabled = trabajo.id != null && !trabajoViewModel.subiendoFoto,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colores.boton,
                                contentColor = colores.textoBoton
                            )
                        ) {
                            Text("Agregar fotografía", color = colores.textoBoton)
                        }

                        Button(
                            onClick = {
                                trabajo.id?.let { id ->
                                    trabajoViewModel.cargarFotosTrabajo(id)
                                }
                            },
                            enabled = trabajo.id != null && !trabajoViewModel.cargandoFotos,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colores.boton,
                                contentColor = colores.textoBoton
                            )
                        ) {
                            Text("Ver imágenes", color = colores.textoBoton)
                        }

                        if (
                            trabajo.id != null &&
                            trabajoViewModel.trabajoFotosSeleccionado == trabajo.id
                        ) {
                            if (trabajoViewModel.cargandoFotos) {
                                CircularProgressIndicator(color = colores.textoPrincipal)
                            }
                            trabajoViewModel.mensajeFotos?.let { mensaje ->
                                Text(mensaje, color = colores.textoPrincipal)
                            }
                            trabajoViewModel.fotografias.forEachIndexed { indice, bitmap ->
                                Text("Fotografía ${indice + 1}", color = colores.textoPrincipal)
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Fotografía del trabajo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clickable {
                                            fotoAmpliada = bitmap
                                        },
                                    contentScale = ContentScale.Fit
                                )
                            }
                        }

                        SelectorEstadoTrabajo(
                            estadoActual = trabajo.estado,
                            habilitado = !trabajoViewModel.actualizandoEstado,
                            onEstadoSeleccionado = { nuevoEstado ->
                                trabajo.id?.let { id ->
                                    trabajoViewModel.actualizarEstado(id, nuevoEstado)
                                }
                            }
                        )
                    }
                }
            }

            trabajoViewModel.mensajeHistorial?.let { mensaje ->
                Text(mensaje, color = colores.textoPrincipal)
            }
        }

        BotonPrincipal(
            texto = "Regresar al perfil",
            onClick = onRegresarPerfil,
            secundario = true
        )
    }

    trabajoAEditar?.let { trabajo ->
        var nuevoNombre by remember(trabajo.id) { mutableStateOf(trabajo.nombreTrabajo) }
        var nuevaDescripcion by remember(trabajo.id) { mutableStateOf(trabajo.descripcion) }
        var errorValidacion by remember { mutableStateOf(false) }

        AlertDialog(
            containerColor = colores.tarjeta,
            titleContentColor = colores.textoPrincipal,
            textContentColor = colores.textoPrincipal,
            onDismissRequest = { trabajoAEditar = null },
            title = { Text("Editar trabajo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    InputGris(
                        value = nuevoNombre,
                        onValueChange = {
                            nuevoNombre = it
                            errorValidacion = false
                        },
                        label = "Nombre del trabajo",
                        isError = errorValidacion && nuevoNombre.isBlank()
                    )
                    InputGris(
                        value = nuevaDescripcion,
                        onValueChange = {
                            nuevaDescripcion = it
                            errorValidacion = false
                        },
                        label = "Descripción del trabajo",
                        isError = errorValidacion && nuevaDescripcion.isBlank(),
                        singleLine = false,
                        minLines = 2
                    )
                    if (errorValidacion) {
                        Text(
                            text = "Completa nombre y descripción",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (nuevoNombre.isBlank() || nuevaDescripcion.isBlank()) {
                            errorValidacion = true
                        } else {
                            trabajo.id?.let { id ->
                                trabajoViewModel.editarTrabajo(
                                    idTrabajo = id,
                                    nuevoNombre = nuevoNombre.trim(),
                                    nuevaDescripcion = nuevaDescripcion.trim()
                                )
                            }
                            trabajoAEditar = null
                        }
                    }
                ) {
                    Text("Guardar", color = colores.textoPrincipal)
                }
            },
            dismissButton = {
                TextButton(onClick = { trabajoAEditar = null }) {
                    Text("Cancelar", color = colores.textoSecundario)
                }
            }
        )
    }

    trabajoAReasignar?.let { trabajo ->
        var usuarioDestinoId by remember(trabajo.id) {
            mutableStateOf(trabajo.idEmpleado ?: empleadosDisponibles.firstOrNull()?.id)
        }
        var menuExpandido by remember { mutableStateOf(false) }

        val usuarioDestinoNombre = empleadosDisponibles.find { it.id == usuarioDestinoId }?.nombreCompleto
            ?: "Seleccionar empleado"

        AlertDialog(
            containerColor = colores.tarjeta,
            titleContentColor = colores.textoPrincipal,
            textContentColor = colores.textoPrincipal,
            onDismissRequest = { trabajoAReasignar = null },
            title = { Text("Reasignar trabajo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Trabajo: ${trabajo.nombreTrabajo}")
                    Box {
                        Button(
                            onClick = { menuExpandido = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colores.boton,
                                contentColor = colores.textoBoton
                            )
                        ) {
                            Text("Empleado: $usuarioDestinoNombre", color = colores.textoBoton)
                        }
                        DropdownMenu(
                            containerColor = colores.tarjeta,
                            expanded = menuExpandido,
                            onDismissRequest = { menuExpandido = false }
                        ) {
                            empleadosDisponibles.forEach { empleado ->
                                DropdownMenuItem(
                                    text = { Text(empleado.nombreCompleto, color = colores.textoPrincipal) },
                                    onClick = {
                                        usuarioDestinoId = empleado.id
                                        menuExpandido = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idTrab = trabajo.id
                        val idUsu = usuarioDestinoId
                        if (idTrab != null && idUsu != null) {
                            trabajoViewModel.reasignarTrabajo(
                                idTrabajo = idTrab,
                                nuevoIdEmpleado = idUsu
                            )
                        }
                        trabajoAReasignar = null
                    }
                ) {
                    Text("Reasignar", color = colores.textoPrincipal)
                }
            },
            dismissButton = {
                TextButton(onClick = { trabajoAReasignar = null }) {
                    Text("Cancelar", color = colores.textoSecundario)
                }
            }
        )
    }

    trabajoAEliminar?.let { trabajo ->
        AlertDialog(
            containerColor = colores.tarjeta,
            titleContentColor = colores.textoPrincipal,
            textContentColor = colores.textoPrincipal,
            onDismissRequest = { trabajoAEliminar = null },
            title = { Text("Eliminar trabajo") },
            text = {
                Text("¿Seguro que deseas eliminar \"${trabajo.nombreTrabajo}\"? Esta acción no se puede deshacer.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        trabajo.id?.let { id ->
                            trabajoViewModel.eliminarTrabajo(id)
                        }
                        trabajoAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { trabajoAEliminar = null }) {
                    Text("Cancelar", color = colores.textoSecundario)
                }
            }
        )
    }
}