package com.example.prototipoea2.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.api.RetrofitCliente
import com.example.prototipoea2.model.RegisterModel
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class RegisterViewModel : ViewModel() {
    var uiState by mutableStateOf(RegisterModel())
        private set
    fun onRutChanged(rut: String) {
        uiState = uiState.copy(
            rut = rut,
            errorMessage = null
        )
    }
    fun onTelefonoChanged(telefono: String) {
        uiState = uiState.copy(
            telefono = telefono,
            errorMessage = null
        )
    }
    fun onNombreChanged(nombre: String) {
        uiState = uiState.copy(
            nombre = nombre,
            errorMessage = null
        )
    }
    fun onApellidosChanged(apellidos: String) {
        uiState = uiState.copy(
            apellidos = apellidos,
            errorMessage = null
        )
    }
    fun onEmailChanged(email: String) {
        uiState = uiState.copy(
            email = email,
            errorMessage = null,
            emailError = false
        )
    }
    fun onRegisterClick(context: Context, onSuccess: () -> Unit) {
        val state = uiState
        uiState = uiState.copy(
            hasTriedRegister = true,
            emailError = false
        )
        if (
            state.rut.isBlank() ||
            state.telefono.isBlank() ||
            state.nombre.isBlank() ||
            state.apellidos.isBlank() ||
            state.email.isBlank()
        ) {
            uiState = uiState.copy(
                errorMessage = "Por favor completa todos los campos."
            )
            return
        }
        if (!state.email.trim().endsWith("@electromechanic.cl", ignoreCase = true)) {
            uiState = uiState.copy(
                errorMessage = "El correo debe pertenecer a @electromechanic.cl.",
                emailError = true
            )
            return
        }
        val autorizacion = RetrofitCliente.autorizacionAdmin
        if (autorizacion == null) {
            uiState = uiState.copy(
                errorMessage = "Debes iniciar sesión como administrador."
            )
            return
        }
        viewModelScope.launch {
            try {
                RetrofitCliente.usuarioApi.registrarUsuario(
                    autorizacion,
                    state
                )
                uiState = uiState.copy(
                    errorMessage = null,
                    emailError = false
                )
                onSuccess()
            } catch (e: HttpException) {
                when (e.code()) {
                    400 -> {
                        uiState = uiState.copy(
                            errorMessage = "Revisa los datos ingresados, especialmente el RUT."
                        )
                    }
                    409 -> {
                        uiState = uiState.copy(
                            errorMessage = "El RUT o el correo ya están registrados.",
                            emailError = true
                        )
                    }
                    401, 403 -> {
                        uiState = uiState.copy(
                            errorMessage = "No tienes autorización para registrar trabajadores."
                        )
                    }
                    else -> {
                        uiState = uiState.copy(
                            errorMessage = "Error del servidor: ${e.code()}"
                        )
                    }
                }
            } catch (e: IOException) {
                uiState = uiState.copy(
                    errorMessage = "No se pudo conectar con el servidor."
                )
            }
        }
    }
}