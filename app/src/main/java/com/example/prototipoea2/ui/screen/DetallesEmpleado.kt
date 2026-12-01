package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.Header
import com.example.prototipoea2.ui.components.Footer
import com.example.prototipoea2.ui.theme.BotonOscuro
import com.example.prototipoea2.ui.theme.FondoPantalla
import com.example.prototipoea2.ui.viewmodel.DetallesEmpleadoViewModel
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
@Composable
fun DetallesEmpleadoScreen(
    idEmpleado: Long,
    onRegresarAdmin: () -> Unit,
    viewModel: DetallesEmpleadoViewModel = viewModel()
) {
    var seccion by remember { mutableStateOf("Asistencia") }
    var fotoAmpliada by remember(idEmpleado) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(idEmpleado) {
        viewModel.cargarDetalles(idEmpleado)
    }
    fotoAmpliada?.let { bitmap -> AlertDialog(onDismissRequest = { fotoAmpliada = null },
            title = { Text("Fotografía del trabajo") },
            text = { Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Fotografía ampliada",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit) },
            confirmButton = {
                TextButton(
                    onClick = { fotoAmpliada = null }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
    Scaffold(
        topBar = { Header("DETALLES DEL TRABAJADOR") },
        bottomBar = { Footer() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoPantalla)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onRegresarAdmin,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BotonOscuro
                )
            ) {
                Text("Volver", color = Color.White)
            }
            viewModel.mensaje?.let {
                Text(it)
            }
            viewModel.empleado?.let { empleado ->
                Text(
                    text = "Datos personales",
                    style = MaterialTheme.typography.headlineSmall
                )
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${empleado.nombre} ${empleado.apellidos}",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text("RUT: ${empleado.rut}")
                        Text("Teléfono: ${empleado.telefono}")
                        Text("Correo: ${empleado.email}")
                    }
                }
                Text(
                    text = "Historiales",
                    style = MaterialTheme.typography.headlineSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = { seccion = "Asistencia" },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (seccion == "Asistencia")
                                    BotonOscuro
                                else
                                    Color.Gray
                        )
                    ) {
                        Text("Asistencia", color = Color.White)
                    }
                    Button(
                        onClick = { seccion = "Almuerzos" },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (seccion == "Almuerzos")
                                    BotonOscuro
                                else
                                    Color.Gray
                        )
                    ) {
                        Text("Almuerzos", color = Color.White)
                    }
                    Button(
                        onClick = { seccion = "Trabajos" },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                if (seccion == "Trabajos")
                                    BotonOscuro
                                else
                                    Color.Gray
                        )
                    ) {
                        Text("Trabajos", color = Color.White)
                    }
                }
                when (seccion) {
                    "Asistencia" -> {
                        Text(
                            "Historial de asistencia",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (viewModel.horarios.isEmpty()) {
                            Text("No hay asistencias registradas.")
                        }
                        for (horario in viewModel.horarios) {

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "Entrada: ${
                                            horario.horaEntrada
                                                ?.replace("T", " ")
                                                ?.take(16)
                                                ?: "Sin registro"
                                        }"
                                    )
                                    Text(
                                        "Salida: ${
                                            horario.horaSalida
                                                ?.replace("T", " ")
                                                ?.take(16)
                                                ?: "Sin registro"
                                        }"
                                    )
                                }
                            }
                        }
                    }
                    "Almuerzos" -> {

                        Text(
                            "Historial de almuerzos",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (viewModel.almuerzos.isEmpty()) {
                            Text("No hay almuerzos registrados.")
                        }
                        for (almuerzo in viewModel.almuerzos) {
                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        almuerzo.nombreLocal,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "Descripción: ${almuerzo.descripcion}"
                                    )
                                    Text(
                                        "Costo: $${almuerzo.costo}"
                                    )
                                    Text(
                                        "Fecha: ${almuerzo.fecha ?: "-"}"
                                    )
                                }
                            }
                        }
                    }
                    "Trabajos" -> {
                        Text(
                            "Historial de trabajos",
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (viewModel.trabajos.isEmpty()) {
                            Text("No hay trabajos registrados.")
                        }
                        for (trabajo in viewModel.trabajos) {

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        trabajo.nombreTrabajo,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "Descripción: ${trabajo.descripcion}"
                                    )
                                    Text(
                                        "Fecha: ${trabajo.fecha ?: "-"}"
                                    )
                                    Text(
                                        text = "Estado: ${trabajo.estado}",
                                        color = when (trabajo.estado) {
                                            "Completado" -> Color(0xFF2E7D32)
                                            "En Proceso" -> Color(0xFFF57C00)
                                            else -> Color.Gray
                                        }
                                    )
                                    Button(
                                        onClick = {
                                            trabajo.id?.let { id -> viewModel.cargarFotosTrabajo(id) }
                                        },
                                        enabled = trabajo.id != null && !viewModel.cargandoFotos,
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = BotonOscuro),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("Ver fotografías",
                                            color = Color.White)
                                    }
                                    if (
                                        trabajo.id != null &&
                                        viewModel.trabajoFotosSeleccionado == trabajo.id
                                    ) {
                                        if (viewModel.cargandoFotos) {
                                            CircularProgressIndicator()
                                        }
                                        viewModel.mensajeFotos?.let { mensaje ->
                                            Text(mensaje)
                                        }
                                        viewModel.fotografias.forEachIndexed { indice, bitmap -> Text("Fotografía ${indice + 1}")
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
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}