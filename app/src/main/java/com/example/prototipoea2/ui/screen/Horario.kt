package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.viewmodel.HorarioViewModel

@Composable
fun GestionHorarioScreen(
    emailEmpleado: String,
    onRegresarPerfil: () -> Unit,
    horarioViewModel: HorarioViewModel = viewModel()
) { val context = LocalContext.current
    val state = horarioViewModel.uiState
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ){ Text(text = "Gestión de horario")

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    horarioViewModel.onRegistrarEntradaClick(
                        context = context,
                        emailEmpleado = emailEmpleado) }
            ) { Text(text = "Registrar entrada") }

            Spacer(modifier = Modifier.height(16.dp))

            state.horaEntrada?.let { hora ->
                Text(text = "Fecha y hora de entrada: $hora") }
            state.mensaje?.let { mensaje ->
                Text(text = mensaje) }

            Spacer(modifier = Modifier.height(24.dp))

            Button(onClick = onRegresarPerfil){
                Text(text = "Regresar al perfil")
            }
        }
    }
}