package com.example.prototipoea2.ui.screen

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.Footer
import com.example.prototipoea2.ui.components.Header
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.viewmodel.TrabajoViewModel
import java.io.File
import java.io.FileOutputStream
import androidx.compose.runtime.saveable.rememberSaveable
@Composable
fun GestionTrabajoScreen(
    idEmpleado: Long,
    onRegresarPerfil: () -> Unit,
    trabajoViewModel: TrabajoViewModel = viewModel()
) {
    val state = trabajoViewModel.uiState
    val context = LocalContext.current
    var idTrabajoSeleccionado by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(idEmpleado) {
        trabajoViewModel.cargarTrabajos(idEmpleado)
    }

    var fotoBitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }

    val BotonOscuro = Color(0xFF13111C)

    LaunchedEffect(state.fotoTrabajo) {
        if (state.fotoTrabajo == null) {
            fotoBitmap = null
        }
    }

    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->

        if (bitmap != null) {
            try {
                val archivo = File(
                    context.filesDir,
                    "foto_trabajo_${System.currentTimeMillis()}.png"
                )

                FileOutputStream(archivo).use { salida ->
                    bitmap.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        salida
                    )
                }

                fotoBitmap = bitmap

                trabajoViewModel.onFotoTrabajo(
                    archivo.absolutePath
                )

            } catch (e: Exception) {
                trabajoViewModel.onFotoTrabajo(null)
            }
        }
    }
    val launcherCamaraAdicional = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()) {
        bitmap -> val idTrabajo = idTrabajoSeleccionado
        idTrabajoSeleccionado = null
        if (bitmap != null && idTrabajo != null) {
            try {
                val archivo = File(context.filesDir, "foto_trabajo_${idTrabajo}_${System.currentTimeMillis()}.png")
                FileOutputStream(archivo).use { salida ->
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, salida))
                }
                trabajoViewModel.agregarFotoTrabajo(idTrabajo, archivo)
            } catch (e: Exception) {
                android.widget.Toast.makeText(context, "No se pudo guardar la fotografía", android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = { Header("Registre su trabajo") },
        bottomBar = { Footer() }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF8F9FA))
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            TarjetaFormulario {

                InputGris(
                    value = state.nombreTrabajo,
                    onValueChange = {
                        trabajoViewModel.onNombreTrabajo(it)
                    },
                    label = "Nombre del trabajo",
                    isError = state.errorNombreTrabajo,
                    supportingText = {
                        if (state.errorNombreTrabajo) {
                            Text("El nombre es obligatorio")
                        }
                    }
                )

                InputGris(
                    value = state.descripcion,
                    onValueChange = {
                        trabajoViewModel.onDescripcion(it)
                    },
                    label = "Descripcion del trabajo",
                    isError = state.errorDescripcion,
                    supportingText = {
                        if (state.errorDescripcion) {
                            Text("La descripcion es obligatoria")
                        }
                    },
                    singleLine = false,
                    minLines = 2
                )

                Text("Estado del trabajo")

                SelectorEstadoTrabajo(
                    estadoActual = state.estado,
                    onEstadoSeleccionado = {
                        trabajoViewModel.onEstado(it)
                    }
                )

                Button(
                    onClick = {
                        launcherCamara.launch(null)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BotonOscuro
                    )
                ) {
                    Text(
                        "Tomar fotografía",
                        color = Color.White
                    )
                }

                fotoBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Foto del trabajo",
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Fit
                    )
                }

                Button(
                    onClick = {
                        trabajoViewModel.onRegistrarTrabajoClick(
                            idEmpleado = idEmpleado
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BotonOscuro
                    )
                ) {
                    Text(
                        "Ingresar trabajo",
                        color = Color.White
                    )
                }

                state.mensaje?.let { mensaje ->
                    Text(text = mensaje)
                }
            }

            TarjetaFormulario {

                Text("Mis trabajos")

                if (trabajoViewModel.trabajos.isEmpty()) {
                    Text("No hay trabajos registrados")
                }

                trabajoViewModel.trabajos.reversed().forEach { trabajo ->

                    key(trabajo.id) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Color(0xFFF8F9FA),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(12.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                "Trabajo: ${trabajo.nombreTrabajo}"
                            )

                            Text(
                                "Descripción: ${trabajo.descripcion}"
                            )

                            Text(
                                "Fecha: ${trabajo.fecha ?: "-"}"
                            )
                            Button(
                                onClick = { trabajo.id?.let { id ->
                                    idTrabajoSeleccionado = id
                                    launcherCamaraAdicional.launch(null) } },
                                enabled = trabajo.id != null && !trabajoViewModel.subiendoFoto,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BotonOscuro)
                            ) {
                                Text(
                                    "Agregar fotografía",
                                    color = Color.White
                                )
                            }

                            SelectorEstadoTrabajo(
                                estadoActual = trabajo.estado,
                                habilitado =
                                    !trabajoViewModel.actualizandoEstado,
                                onEstadoSeleccionado = { nuevoEstado ->

                                    trabajo.id?.let { id ->

                                        trabajoViewModel.actualizarEstado(
                                            id,
                                            nuevoEstado
                                        )
                                    }
                                }
                            )
                        }
                    }
                }

                trabajoViewModel.mensajeHistorial?.let { mensaje ->
                    Text(mensaje)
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
                    "Regresar al perfil",
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun SelectorEstadoTrabajo(
    estadoActual: String,
    onEstadoSeleccionado: (String) -> Unit,
    habilitado: Boolean = true
) {
    var expandido by remember {
        mutableStateOf(false)
    }

    val estados = listOf(
        "Pendiente",
        "En Proceso",
        "Completado"
    )

    Box {

        Button(
            onClick = {
                expandido = true
            },
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF13111C)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                "Estado: $estadoActual",
                color = Color.White
            )
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = {
                expandido = false
            }
        ) {
            estados.forEach { estado ->

                DropdownMenuItem(
                    text = {
                        Text(estado)
                    },
                    onClick = {
                        onEstadoSeleccionado(estado)
                        expandido = false
                    }
                )
            }
        }
    }
}