package com.example.prototipoea2.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.api.RetrofitCliente
import com.example.prototipoea2.model.ProfileModel
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {
    var uiState by mutableStateOf(ProfileModel())
        private set

    fun loadProfile(idEmpleado: Long) {
        val autorizacion = RetrofitCliente.autorizacionUsuario
            ?: RetrofitCliente.autorizacionAdmin
        if (autorizacion == null) {
            Log.w("ProfileViewModel", "Sin autorizacion para cargar perfil")
            return
        }

        viewModelScope.launch {
            try {
                val perfil = RetrofitCliente.perfilApi
                    .obtenerPerfil(autorizacion, idEmpleado)
                uiState = perfil
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error al cargar perfil", e)
            }

            try {
                val trabajos = RetrofitCliente.trabajoApi
                    .obtenerTrabajos(autorizacion, idEmpleado)
                Log.d("ProfileViewModel", "Trabajos recibidos: ${trabajos.size}")

                val realizados = trabajos.count {
                    it.estado.trim().equals("Completado", ignoreCase = true)
                }
                val enProceso = trabajos.count {
                    it.estado.trim().equals("En Proceso", ignoreCase = true)
                }

                uiState = uiState.copy(
                    trabajosRealizados = realizados,
                    trabajosEnProceso = enProceso
                )
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error al cargar trabajos", e)
            }
        }
    }
}