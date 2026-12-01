package com.example.prototipoea2.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.api.RetrofitCliente
import com.example.prototipoea2.model.LoginModel
import com.example.prototipoea2.model.LoginRespuestaModel
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class LoginViewModel : ViewModel() {
    var uiState by mutableStateOf(LoginModel())
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    fun onEmailChanged(email: String) {
        uiState = uiState.copy(
            email = email,
            emailError = false
        )
        errorMessage = null
    }
    fun onPasswordChanged(password: String) {
        uiState = uiState.copy(
            password = password,
            passwordError = false
        )
        errorMessage = null
    }
    fun onLoginClick(onSuccess: (LoginRespuestaModel) -> Unit) {
        val email = uiState.email.trim()
        val password = uiState.password
        RetrofitCliente.borrarAutorizacionAdmin()

        uiState = uiState.copy(
            hasTriedLogin = true,
            emailError = false,
            passwordError = false
        )
        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(
                emailError = email.isBlank(),
                passwordError = password.isBlank()
            )
            errorMessage = "Ingresa correo y contraseña."
            return
        }
        if (!email.endsWith("@electromechanic.cl", ignoreCase = true)) {
            uiState = uiState.copy(emailError = true)
            errorMessage = "Debes ingresar un correo @electromechanic.cl."
            return
        }
        viewModelScope.launch {
            try {
                val respuesta = RetrofitCliente.loginApi.iniciarSesion(
                    LoginModel(email, password)
                )
                RetrofitCliente.guardarAutorizacionUsuario(email, password)
                if (respuesta.admin) {
                    RetrofitCliente.guardarAutorizacionAdmin(email, password)
                }
                errorMessage = null
                onSuccess(respuesta)
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    uiState = uiState.copy(
                        emailError = true,
                        passwordError = true
                    )
                    errorMessage = "Correo o contraseña incorrectos."
                } else {
                    errorMessage = "Error del servidor: ${e.code()}"
                }
            } catch (e: IOException) {
                android.util.Log.e(
                    "ElectroMechanicLogin",
                    "Error de conexión con Spring Boot",
                    e
                )

                errorMessage = "Error de conexión: ${e.message}"
            }
        }
    }
}