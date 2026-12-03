package com.example.prototipoea2.ui.screen

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.PantallaBase
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.DetallesEmpleadoViewModel

@Composable
fun DetallesEmpleadoScreen(
    idEmpleado: Long,
    onRegresarAdmin: () -> Unit,
    viewModel: DetallesEmpleadoViewModel = viewModel()
) {
    val colores = LocalColoresApp.current
    var seccion by remember { mutableStateOf("Asistencia") }
    var fotoAmpliada by remember(idEmpleado) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(idEmpleado) {
        viewModel.cargarDetalles(idEmpleado)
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

    PantallaBase(tituloHeader = "DETALLES DEL TRABAJADOR") {
        BotonPrincipal(
            texto = "Volver",
            onClick = onRegresarAdmin
        )

        viewModel.mensaje?.let {
            Text(it, color = colores.textoPrincipal)
        }

        viewModel.empleado?.let { empleado ->
            Text(
                text = "Datos personales",
                style = MaterialTheme.typography.headlineSmall,
                color = colores.textoPrincipal
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = colores.tarjeta,
                    contentColor = colores.textoPrincipal
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${empleado.nombre} ${empleado.apellidos}",
                        style = MaterialTheme.typography.titleLarge,
                        color = colores.textoPrincipal
                    )
                    Text("RUT: ${empleado.rut}", color = colores.textoPrincipal)
                    Text("Teléfono: ${empleado.telefono}", color = colores.textoPrincipal)
                    Text("Correo: ${empleado.email}", color = colores.textoPrincipal)
                }
            }

            Text(
                text = "Historiales",
                style = MaterialTheme.typography.headlineSmall,
                color = colores.textoPrincipal
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf("Asistencia", "Almuerzos", "Trabajos").forEach { tab ->
                    val activo = seccion == tab
                    Button(
                        onClick = { seccion = tab },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(4.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activo) colores.boton else Color.Gray,
                            contentColor = if (activo) colores.textoBoton else Color.White
                        )
                    ) {
                        Text(
                            text = tab,
                            color = if (activo) colores.textoBoton else Color.White
                        )
                    }
                }
            }

            when (seccion) {
                "Asistencia" -> {
                    Text(
                        "Historial de asistencia",
                        style = MaterialTheme.typography.titleMedium,
                        color = colores.textoPrincipal
                    )
                    if (viewModel.horarios.isEmpty()) {
                        Text("No hay asistencias registradas.", color = colores.textoSecundario)
                    }
                    for (horario in viewModel.horarios) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = colores.tarjeta,
                                contentColor = colores.textoPrincipal
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "Entrada: ${
                                        horario.horaEntrada
                                            ?.replace("T", " ")
                                            ?.take(16)
                                            ?: "Sin registro"
                                    }",
                                    color = colores.textoPrincipal
                                )
                                Text(
                                    "Salida: ${
                                        horario.horaSalida
                                            ?.replace("T", " ")
                                            ?.take(16)
                                            ?: "Sin registro"
                                    }",
                                    color = colores.textoPrincipal
                                )
                            }
                        }
                    }
                }

                "Almuerzos" -> {
                    Text(
                        "Historial de almuerzos",
                        style = MaterialTheme.typography.titleMedium,
                        color = colores.textoPrincipal
                    )
                    if (viewModel.almuerzos.isEmpty()) {
                        Text("No hay almuerzos registrados.", color = colores.textoSecundario)
                    }
                    for (almuerzo in viewModel.almuerzos) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = colores.tarjeta,
                                contentColor = colores.textoPrincipal
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    almuerzo.nombreLocal,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colores.textoPrincipal
                                )
                                Text(
                                    "Descripción: ${almuerzo.descripcion}",
                                    color = colores.textoPrincipal
                                )
                                Text(
                                    "Costo: $${almuerzo.costo}",
                                    color = colores.textoPrincipal
                                )
                                Text(
                                    "Fecha: ${almuerzo.fecha ?: "-"}",
                                    color = colores.textoSecundario
                                )
                            }
                        }
                    }
                }

                "Trabajos" -> {
                    Text(
                        "Historial de trabajos",
                        style = MaterialTheme.typography.titleMedium,
                        color = colores.textoPrincipal
                    )
                    if (viewModel.trabajos.isEmpty()) {
                        Text("No hay trabajos registrados.", color = colores.textoSecundario)
                    }
                    for (trabajo in viewModel.trabajos) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = colores.tarjeta,
                                contentColor = colores.textoPrincipal
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    trabajo.nombreTrabajo,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colores.textoPrincipal
                                )
                                Text(
                                    "Descripción: ${trabajo.descripcion}",
                                    color = colores.textoPrincipal
                                )
                                Text(
                                    "Fecha: ${trabajo.fecha ?: "-"}",
                                    color = colores.textoSecundario
                                )
                                Text(
                                    text = "Estado: ${trabajo.estado}",
                                    color = when (trabajo.estado) {
                                        "Completado" -> colores.verdeTexto
                                        "En Proceso" -> colores.naranjaTexto
                                        else -> colores.textoSecundario
                                    }
                                )
                                Button(
                                    onClick = {
                                        trabajo.id?.let { id -> viewModel.cargarFotosTrabajo(id) }
                                    },
                                    enabled = trabajo.id != null && !viewModel.cargandoFotos,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colores.boton,
                                        contentColor = colores.textoBoton
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "Ver fotografías",
                                        color = colores.textoBoton
                                    )
                                }
                                if (
                                    trabajo.id != null &&
                                    viewModel.trabajoFotosSeleccionado == trabajo.id
                                ) {
                                    if (viewModel.cargandoFotos) {
                                        CircularProgressIndicator(color = colores.textoPrincipal)
                                    }
                                    viewModel.mensajeFotos?.let { mensaje ->
                                        Text(mensaje, color = colores.textoPrincipal)
                                    }
                                    viewModel.fotografias.forEachIndexed { indice, bitmap ->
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
                            }
                        }
                    }
                }
            }
        }
    }
}