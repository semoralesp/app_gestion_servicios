package com.example.prototipoea2.ui.screen

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

@Composable
fun GestionTrabajoScreen(
    emailEmpleado: String,
    onRegresarPerfil: () -> Unit,
    trabajoViewModel: TrabajoViewModel = viewModel()
) {
    val state = trabajoViewModel.uiState
    val context = LocalContext.current
    var fotoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val BotonOscuro = Color(0xFF13111C)
    val launcherCamara = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            try {
                val archivo = File(
                    context.filesDir,
                    "foto_trabajo_${System.currentTimeMillis()}.jpg"
                )
                FileOutputStream(archivo).use { salida ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, salida)
                }
                fotoBitmap = bitmap
                trabajoViewModel.onFotoTrabajo(archivo.absolutePath)
            } catch (e: Exception) {
                trabajoViewModel.onFotoTrabajo(null)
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaFormulario {
                InputGris(
                    value = state.nombreTrabajo,
                    onValueChange = { trabajoViewModel.onNombreTrabajo(it) },
                    label = "Nombre del trabajo",
                    isError = state.errorNombre,
                    supportingText = {
                        if (state.errorNombre) {
                            Text("El nombre es obligatorio")
                        }
                    }
                )
                InputGris(
                    value = state.descripcion,
                    onValueChange = { trabajoViewModel.onDescripcion(it) },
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
                Button(
                    onClick = { launcherCamara.launch(null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
                ) {
                    Text("Tomar fotografía", color = Color.White)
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
                            context = context,
                            emailEmpleado = emailEmpleado
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
                ) {
                    Text("Ingresar trabajo", color = Color.White)
                }

                state.mensaje?.let { mensaje ->
                    Text(text = mensaje)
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