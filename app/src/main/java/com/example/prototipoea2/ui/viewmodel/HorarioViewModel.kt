package com.example.prototipoea2.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.prototipoea2.model.HorarioModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.database.AppDatabase
import com.example.prototipoea2.data.local.entity.HorarioEntity
import kotlinx.coroutines.launch
import android.content.Context
import com.example.prototipoea2.data.api.RetrofitCliente

class HorarioViewModel : ViewModel() {
    var uiState by mutableStateOf(HorarioModel())
        private set
    fun onRegistrarEntradaClick(idEmpleado: Long) {
        viewModelScope.launch {
            try {
                val horario = RetrofitCliente.horarioApi
                    .registrarEntrada(idEmpleado)
                uiState = uiState.copy(
                    horaEntrada = horario.horaEntrada,
                    mensaje = "Entrada registrada"
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    mensaje = "No se pudo registrar la entrada"
                )
            }
        }
    }
    fun onRegistrarSalidaClick(idEmpleado: Long) {
        viewModelScope.launch {
            try {
                val horario = RetrofitCliente.horarioApi
                    .registrarSalida(idEmpleado)
                uiState = uiState.copy(
                    horaSalida = horario.horaSalida,
                    mensaje = "Salida registrada"
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    mensaje = "No se pudo registrar la salida"
                )
            }
        }
    }

}