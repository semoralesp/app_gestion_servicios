package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.Footer
import com.example.prototipoea2.ui.components.Header
import com.example.prototipoea2.ui.viewmodel.AlmuerzoViewModel

@Composable
fun GastoAlmuerzoScreen(
    emailEmpleado: String,
    onRegresarPerfil:() -> Unit,
    almuerzoViewModel: AlmuerzoViewModel = viewModel()
){  val state = almuerzoViewModel.uiState
    val context = LocalContext.current
    Scaffold(
        topBar = { Header("Registre su almuerzo") },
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
                value = state.nombreLocal,
                onValueChange = {almuerzoViewModel.onNombreLocal(it)},
                label = { Text("Nombre del Local") },
                isError = state.errorNombreLocal,
                supportingText = {
                    if (state.errorNombreLocal) {
                        Text("El nombre del local es obligatorio") }
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true

            )
            OutlinedTextField(
                value = state.descripcion,
                onValueChange = {almuerzoViewModel.onDescripcion(it)},
                label = {Text("Descripcion del almuerzo")},
                isError = state.errorDescripcion,
                supportingText = {
                    if (state.errorDescripcion){
                        Text("La descripcion es obligatoria")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )
            OutlinedTextField(
                value = if(state.costo <0) "" else state.costo.toString(),
                    onValueChange = { textoIngresado ->
                        val costoInt=textoIngresado.filter{it.isDigit()}.toIntOrNull()?:0
                        almuerzoViewModel.onCosto(costoInt)
                    },
                label = {Text("Costo(Ej: $5000)")},
                isError = state.errorCosto,
                supportingText = {
                    if(state.errorCosto){
                        Text("Ingrese un costo valido mayor a 0")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = {almuerzoViewModel.onRegistrarAlmuerzoClick(
                    context=context,
                    emailEmpleado = emailEmpleado
                )},
                modifier = Modifier.fillMaxWidth()
            ){
                Text("Ingresar almuerzo")  }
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