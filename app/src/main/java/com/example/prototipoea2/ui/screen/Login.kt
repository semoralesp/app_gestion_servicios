package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.components.PantallaBase
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    onNavigateToProfile: (Long) -> Unit,
    onNavigateToAdmin: (Long) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val state = viewModel.uiState
    val colores = LocalColoresApp.current

    PantallaBase(tituloHeader = "INICIAR SESIÓN") {
        TarjetaFormulario {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Iniciar sesión",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colores.textoPrincipal
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            InputGris(
                value = state.email,
                onValueChange = { viewModel.onEmailChanged(it) },
                label = "Correo electrónico",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                isError = (state.hasTriedLogin && state.email.isBlank()) || state.emailError,
                trailingIcon = {
                    if ((state.hasTriedLogin && state.email.isBlank()) || state.emailError) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Correo electrónico incorrecto",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            InputGris(
                value = state.password,
                onValueChange = { viewModel.onPasswordChanged(it) },
                label = "Contraseña",
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                isError = (state.hasTriedLogin && state.password.isBlank()) || state.passwordError,
                trailingIcon = {
                    if ((state.hasTriedLogin && state.password.isBlank()) || state.passwordError) {
                        Icon(
                            imageVector = Icons.Filled.Error,
                            contentDescription = "Contraseña incorrecta",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )

            if (viewModel.errorMessage != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = viewModel.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            BotonPrincipal(
                texto = "Ingresar",
                onClick = {
                    viewModel.onLoginClick { respuesta ->
                        if (respuesta.admin) {
                            onNavigateToAdmin(respuesta.id)
                        } else {
                            onNavigateToProfile(respuesta.id)
                        }
                    }
                }
            )
        }
    }
}