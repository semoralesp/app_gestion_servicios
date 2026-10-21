package com.example.prototipoea2.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.prototipoea2.model.HorarioModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class HorarioViewModel : ViewModel() {
    var uiState by mutableStateOf(HorarioModel())
        private set

    fun onRegistrarEntradaClick() {
        var fechaHora = SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(Date())

        uiState=uiState.copy(
            horaEntrada = fechaHora,
            mensaje = "Hora obtenida correctamente: $fechaHora"
        )
    }

}