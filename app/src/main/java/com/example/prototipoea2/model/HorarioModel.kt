package com.example.prototipoea2.model
import com.google.gson.annotations.SerializedName
data class HorarioModel(
    val id: Long? = null,
    val idEmpleado: Long? = null,

    @SerializedName("fechaHoraEntrada")
    val horaEntrada: String? = null,
    @SerializedName("fechaHoraSalida")
    val horaSalida: String? = null,
    @Transient
    val mensaje: String? = null
)