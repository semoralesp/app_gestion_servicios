package com.example.prototipoea2.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.components.PantallaBase
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    onRegresarAdmin: () -> Unit,
    viewModel: RegisterViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current
    val colores = LocalColoresApp.current

    PantallaBase(tituloHeader = "REGISTRAR TRABAJADOR") {
        TarjetaFormulario {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Registrar trabajador",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colores.textoPrincipal
                )
            }

            InputGris(
                value = state.rut,
                onValueChange = { viewModel.onRutChanged(it) },
                label = "RUT",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                isError = state.hasTriedRegister && state.rut.isBlank(),
                trailingIcon = {
                    if (state.hasTriedRegister && state.rut.isBlank()) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "RUT obligatorio",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            InputGris(
                value = state.telefono,
                onValueChange = { viewModel.onTelefonoChanged(it) },
                label = "Teléfono",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                isError = state.hasTriedRegister && state.telefono.isBlank(),
                trailingIcon = {
                    if (state.hasTriedRegister && state.telefono.isBlank()) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Teléfono obligatorio",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            InputGris(
                value = state.nombre,
                onValueChange = { viewModel.onNombreChanged(it) },
                label = "Nombre",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                isError = state.hasTriedRegister && state.nombre.isBlank(),
                trailingIcon = {
                    if (state.hasTriedRegister && state.nombre.isBlank()) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Nombre obligatorio",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            InputGris(
                value = state.apellidos,
                onValueChange = { viewModel.onApellidosChanged(it) },
                label = "Apellidos",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                isError = state.hasTriedRegister && state.apellidos.isBlank(),
                trailingIcon = {
                    if (state.hasTriedRegister && state.apellidos.isBlank()) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Apellidos obligatorios",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            InputGris(
                value = state.email,
                onValueChange = { viewModel.onEmailChanged(it) },
                label = "Correo electrónico",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = (state.hasTriedRegister && state.email.isBlank()) || state.emailError,
                trailingIcon = {
                    if ((state.hasTriedRegister && state.email.isBlank()) || state.emailError) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Correo electrónico incorrecto",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            state.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            BotonPrincipal(
                texto = "Registrar trabajador",
                onClick = {
                    viewModel.onRegisterClick(context) {
                        Toast.makeText(
                            context,
                            "Trabajador registrado correctamente.",
                            Toast.LENGTH_SHORT
                        ).show()
                        onRegresarAdmin()
                    }
                }
            )
        }
    }
}