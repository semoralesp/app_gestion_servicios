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

class AlmuerzoViewModel: ViewModel() {
    var uiState by mutableStateOf(AlmuerzoModel())
        private set

    fun onNombreLocal(nombreLocal: String){
        uiState = uiState.copy(
            nombreLocal = nombreLocal,
            errorNombreLocal = false
        )

    }
    fun onDescripcion(descripcion: String){
        uiState = uiState.copy(
            descripcion = descripcion,
            errorDescripcion = false
        )
    }
    fun onCosto(costo: Int){
        uiState = uiState.copy(
            costo = costo,
            errorCosto= false
        )
    }
    fun onRegistrarAlmuerzoClick(emailEmpleado: String, context: Context){
        val nombreLocal = uiState.nombreLocal.trim()
        val descripcion = uiState.descripcion.trim()
        val costo= uiState.costo



        if (nombreLocal.isBlank()|| descripcion.isBlank()|| costo<0){
            uiState = uiState.copy(
                errorNombreLocal = nombreLocal.isBlank(),
                errorDescripcion = descripcion.isBlank(),
                errorCosto = costo < 0,

                mensaje = "Complete los campos obligatorios"
            )
            return
        }
        uiState = uiState.copy(
            errorNombreLocal = false,
            errorDescripcion = false,
            mensaje = null
        )
        viewModelScope.launch {
            try {
                AppDatabase.getDatabase(context)
                    .almuerzoDao()
                    .registrarAlmuerzo(
                        AlmuerzoEntity(
                            nombreLocal = nombreLocal,
                            descripcion = descripcion,
                            emailEmpleado = emailEmpleado,
                            costo = uiState.costo
                        )
                    )
                uiState=uiState.copy(mensaje = "Gasto de almuerzo registrado!")

            }catch (e: Exception){
                uiState= uiState.copy( mensaje = "No se pudo registrar el gasto de almuerzo")
            }
        }

    }



}