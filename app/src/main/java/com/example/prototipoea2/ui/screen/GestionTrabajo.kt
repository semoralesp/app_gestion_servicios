package com.example.prototipoea2.ui.screen

import android.widget.Button
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.util.TableInfo
import com.example.prototipoea2.ui.components.Footer
import com.example.prototipoea2.ui.components.Header
import com.example.prototipoea2.ui.viewmodel.TrabajoViewModel
import androidx.compose.material3.Button
import androidx.compose.ui.platform.LocalContext

@Composable
fun GestionTrabajoScreen(
    emailEmpleado: String,
    onRegresarPerfil:() -> Unit,
    trabajoViewModel: TrabajoViewModel = viewModel()){
    val state = trabajoViewModel.uiState
    val context = LocalContext.current

    Scaffold(
        topBar = { Header("Registre su trabajo") },
        bottomBar = { Footer() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.nombreTrabajo,
                onValueChange = {trabajoViewModel.onNombreTrabajo(it)},
                label = { Text("Nombre del trabajo") },
                isError = state.errorNombre,
                supportingText = {
                    if (state.errorNombre) {
                        Text("El nombre es obligatorio") }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true

            )
            OutlinedTextField(
                value = state.descripcion,
                onValueChange = {trabajoViewModel.onDescripcion(it)},
                label = {Text("Descripcion del trabajo")},
                isError = state.errorDescripcion,
                supportingText = {
                    if (state.errorDescripcion){
                        Text("La descripcion es obligatoria")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Button(
                onClick = {trabajoViewModel.onRegistrarTrabajoClick(
                    context=context,
                    emailEmpleado = emailEmpleado
                )},
                modifier = Modifier.fillMaxWidth()
                ){
                Text("Ingresar trabajo")  }
            state.mensaje?.let { mensaje -> Text(text = mensaje)
            }

            Button(
                onClick = onRegresarPerfil,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Regresar al perfil")
            }

        }

    }
}