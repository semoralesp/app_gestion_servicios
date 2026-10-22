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

class TrabajoViewModel: ViewModel() {
    var uiState by mutableStateOf(TrabajoModel())
        private set

    fun onNombreTrabajo(nombreTrabajo: String){
        uiState = uiState.copy(
            nombreTrabajo = nombreTrabajo,
            errorNombre = false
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
    fun onRegistrarTrabajoClick(emailEmpleado: String, context: Context){
        val nombre = uiState.nombreTrabajo.trim()
        val descripcion = uiState.descripcion.trim()


        if (nombre.isBlank()|| descripcion.isBlank()){
            uiState = uiState.copy(
                errorNombre = nombre.isBlank(),
                errorDescripcion = descripcion.isBlank(),
                mensaje = "Complete los campos obligatorios"
            )
            return
        }
        uiState = uiState.copy(
            errorNombre = false,
            errorDescripcion = false,
            mensaje = null
        )
        viewModelScope.launch {
            try {
                AppDatabase.getDatabase(context)
                    .trabajoDao()
                    .registrarTrabajo(
                        TrabajoEntity(
                            nombreTrabajo = nombre,
                            descripcion = descripcion,
                            emailEmpleado = emailEmpleado,
                            fotoTrabajo = uiState.fotoTrabajo
                        )
                    )
                uiState=uiState.copy(mensaje = "Trabajo registrado!")

            }catch (e: Exception){
                uiState= uiState.copy( mensaje = "No se pudo registrar el trabajo")
            }
        }

    }



}