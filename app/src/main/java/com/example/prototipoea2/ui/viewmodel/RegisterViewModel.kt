package com.example.prototipoea2.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.prototipoea2.model.RegisterModel

class RegisterViewModel : ViewModel() {
    var uiState by mutableStateOf(RegisterModel())
        private set
    fun onRutChanged(rut: String) {
        uiState = uiState.copy(rut = rut)
    }
    fun onTelefonoChanged(telefono: String) {
        uiState = uiState.copy(telefono = telefono)
    }
    fun onNombreChanged(nombre: String) {
        uiState = uiState.copy(nombre = nombre)
    }
    fun onApellidosChanged(apellidos: String) {
        uiState = uiState.copy(apellidos = apellidos)
    }
    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email)
    }
}
