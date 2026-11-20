package com.example.prototipoea2.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.prototipoea2.model.TrabajoModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.database.AppDatabase
import com.example.prototipoea2.data.local.entity.TrabajoEntity
import kotlinx.coroutines.launch
import com.example.prototipoea2.data.api.RetrofitCliente

class TrabajoViewModel: ViewModel() {
    var uiState by mutableStateOf(TrabajoModel())
        private set

    fun onNombreTrabajo(nombreTrabajo: String){
        uiState = uiState.copy(
            nombreTrabajo = nombreTrabajo,
            errorNombreTrabajo = false
        )

    }
    fun onDescripcion(descripcion: String){
        uiState = uiState.copy(
            descripcion = descripcion,
            errorDescripcion = false
        )
    }
    fun onFotoTrabajo(fotoTrabajo: String?){
        uiState = uiState.copy(
            fotoTrabajo= fotoTrabajo
        )
    }
    fun onRegistrarTrabajoClick(idEmpleado: Long){
        val nombre = uiState.nombreTrabajo.trim()
        val descripcion = uiState.descripcion.trim()


        if (nombre.isBlank()|| descripcion.isBlank()){
            uiState = uiState.copy(
                errorNombreTrabajo = nombre.isBlank(),
                errorDescripcion = descripcion.isBlank(),
                mensaje = "Complete los campos obligatorios"
            )
            return
        }
        uiState = uiState.copy(
            errorNombreTrabajo = false,
            errorDescripcion = false,
            mensaje = null
        )
        viewModelScope.launch {
            try {
                val trabajo = uiState.copy(
                    nombreTrabajo = nombre,
                    descripcion = descripcion,
                    idEmpleado = idEmpleado
                )
                RetrofitCliente.trabajoApi.registrarTrabajo(trabajo)
                uiState=uiState.copy(mensaje = "Trabajo registrado!")

            }catch (e: Exception){
                uiState= uiState.copy( mensaje = "No se pudo registrar el trabajo")
            }
        }

    }



}