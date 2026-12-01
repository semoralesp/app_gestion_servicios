package com.example.prototipoea2.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.prototipoea2.model.AlmuerzoModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.database.AppDatabase
import com.example.prototipoea2.data.local.entity.AlmuerzoEntity
import kotlinx.coroutines.launch
import com.example.prototipoea2.data.api.RetrofitCliente
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException

class AlmuerzoViewModel : ViewModel() {
    var uiState by mutableStateOf(AlmuerzoModel())
        private set
    var historial by mutableStateOf<List<AlmuerzoModel>>(emptyList())
        private set
    var mensajeHistorial by mutableStateOf<String?>(null)
        private set
    private var cargaHistorial: Job? = null
    fun cargarHistorial(idEmpleado: Long) {
        cargaHistorial?.cancel()
        historial = emptyList()
        val autorizacion = RetrofitCliente.autorizacionUsuario
        if (autorizacion == null) {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        mensajeHistorial = "Cargando historial..."
        cargaHistorial = viewModelScope.launch {
            try {
                historial = RetrofitCliente.almuerzoApi.obtenerAlmuerzos(
                    autorizacion,
                    idEmpleado
                )
                mensajeHistorial = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeHistorial = "No se pudo cargar el historial."
            }
        }
    }
    fun onNombreLocal(nombreLocal: String) {
        uiState = uiState.copy(
            nombreLocal = nombreLocal,
            errorNombreLocal = false
        )
    }
    fun onDescripcion(descripcion: String) {
        uiState = uiState.copy(
            descripcion = descripcion,
            errorDescripcion = false
        )
    }
    fun onCosto(costo: Int) {
        uiState = uiState.copy(
            costo = costo,
            errorCosto = false
        )
    }

    fun onRegistrarAlmuerzoClick(idEmpleado: Long) {
        val autorizacion = RetrofitCliente.autorizacionUsuario
        if (autorizacion == null) {
            uiState = uiState.copy(
                mensaje = "Debes iniciar sesión."
            )
            return
        }
        val nombreLocal = uiState.nombreLocal.trim()
        val descripcion = uiState.descripcion.trim()
        val costo = uiState.costo
        if (nombreLocal.isBlank() || descripcion.isBlank() || costo <= 0) {
            uiState = uiState.copy(
                errorNombreLocal = nombreLocal.isBlank(),
                errorDescripcion = descripcion.isBlank(),
                errorCosto = costo <= 0,
                mensaje = "Complete los campos obligatorios"
            )
            return
        }
        uiState = uiState.copy(
            errorNombreLocal = false,
            errorDescripcion = false,
            errorCosto = false,
            mensaje = null
        )
        viewModelScope.launch {
            try {
                val almuerzo = uiState.copy(
                    nombreLocal = nombreLocal,
                    descripcion = descripcion,
                    idEmpleado = idEmpleado
                )
                RetrofitCliente.almuerzoApi
                    .registrarAlmuerzo(autorizacion, almuerzo)
                uiState = uiState.copy(
                    mensaje = "Gasto de almuerzo registrado!"
                )
                cargarHistorial(idEmpleado)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    mensaje = "No se pudo registrar el gasto de almuerzo"
                )
            }
        }
    }
}