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

class HorarioViewModel : ViewModel() {
    var uiState by mutableStateOf(HorarioModel())
        private set

    fun onRegistrarEntradaClick(
        context: Context,
        emailEmpleado: String
    ) {
        var fechaHora = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        viewModelScope.launch {
            try {
                val horario= HorarioEntity(
                    emailEmpleado = emailEmpleado,
                    fechaHoraEntrada = fechaHora
                )
                val horarioDao = AppDatabase
                    .getDatabase(context)
                    .horarioDao()
                horarioDao.insertarHorario(horario)
                uiState=uiState.copy(
                    horaEntrada = fechaHora, mensaje = "Entrada registrada"
                )
            }catch (e: Exception){
                uiState=uiState.copy(mensaje = "No se pudo registrar")
            }
        }



    }

}