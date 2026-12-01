package com.example.prototipoea2.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.database.AppDatabase
import com.example.prototipoea2.model.ProfileModel
import kotlinx.coroutines.launch
import com.example.prototipoea2.data.api.RetrofitCliente

class ProfileViewModel : ViewModel() {
    var uiState by mutableStateOf(ProfileModel())
        private set

    fun loadProfile(idEmpleado: Long) {
        val autorizacion = RetrofitCliente.autorizacionUsuario
        if (autorizacion == null) return
        viewModelScope.launch {
            try {
                val perfil = RetrofitCliente.perfilApi
                    .obtenerPerfil(autorizacion, idEmpleado)
                uiState = perfil
                val trabajos = RetrofitCliente.trabajoApi
                    .obtenerTrabajos(autorizacion, idEmpleado)
                uiState = uiState.copy(
                    trabajosRealizados = trabajos.count {
                        it.estado == "Completado"
                    },
                    trabajosEnProceso = trabajos.count {
                        it.estado == "En Proceso"
                    }
                )
            } catch (e: Exception) {
                android.util.Log.e(
                    "ProfileViewModel",
                    "Error al cargar perfil",
                    e
                )
            }
        }
    }
}