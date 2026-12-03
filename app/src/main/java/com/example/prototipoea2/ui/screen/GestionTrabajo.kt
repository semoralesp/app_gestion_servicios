package com.example.prototipoea2.ui.screen

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.components.PantallaBase
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.TrabajoViewModel
import java.io.File
import java.io.FileOutputStream

@Composable
fun GestionTrabajoScreen(
    idEmpleado: Long,
    onRegresarPerfil: () -> Unit,
    trabajoViewModel: TrabajoViewModel = viewModel()
) {
    val state = trabajoViewModel.uiState
    val context = LocalContext.current
    val colores = LocalColoresApp.current
    var idTrabajoSeleccionado by rememberSaveable { mutableStateOf<Long?>(null) }

    LaunchedEffect(idEmpleado) {
        trabajoViewModel.cargarTrabajos(idEmpleado)
    }

    var fotoBitmap by remember {
        mutableStateOf<Bitmap?>(null)
    }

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

    PantallaBase(tituloHeader = "Registre su trabajo") {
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

            Text("Estado del trabajo", color = colores.textoPrincipal)

            SelectorEstadoTrabajo(
                estadoActual = state.estado,
                onEstadoSeleccionado = {
                    trabajoViewModel.onEstado(it)
                }
            )

            BotonPrincipal(
                texto = "Tomar fotografía",
                onClick = { launcherCamara.launch(null) }
            )

            fotoBitmap?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto del trabajo",
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.Fit
                )
            }

            BotonPrincipal(
                texto = "Ingresar trabajo",
                onClick = {
                    trabajoViewModel.onRegistrarTrabajoClick(
                        idEmpleado = idEmpleado
                    )
                }
            )

            state.mensaje?.let { mensaje ->
                Text(text = mensaje, color = colores.textoPrincipal)
            }
        }

        TarjetaFormulario {
            Text("Mis trabajos", color = colores.textoPrincipal)

            if (trabajoViewModel.trabajos.isEmpty()) {
                Text("No hay trabajos registrados", color = colores.textoSecundario)
            }

            trabajoViewModel.trabajos.reversed().forEach { trabajo ->
                key(trabajo.id) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                colores.fondoInput,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Trabajo: ${trabajo.nombreTrabajo}", color = colores.textoPrincipal)
                        Text("Descripción: ${trabajo.descripcion}", color = colores.textoPrincipal)
                        Text("Fecha: ${trabajo.fecha ?: "-"}", color = colores.textoSecundario)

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
                            Text(
                                "Agregar fotografía",
                                color = colores.textoBoton
                            )
                        }

                        SelectorEstadoTrabajo(
                            estadoActual = trabajo.estado,
                            habilitado = !trabajoViewModel.actualizandoEstado,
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
                Text(mensaje, color = colores.textoPrincipal)
            }
        }

        BotonPrincipal(
            texto = "Regresar al perfil",
            onClick = onRegresarPerfil,
            secundario = true
        )
    }
}