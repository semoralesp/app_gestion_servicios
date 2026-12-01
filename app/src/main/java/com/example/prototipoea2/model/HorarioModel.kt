package com.example.prototipoea2.model
import com.google.gson.annotations.SerializedName
data class HorarioModel(
    val id: Long? = null,
    val idEmpleado: Long? = null,

    @SerializedName("fechaHoraEntrada")
    val horaEntrada: String? = null,
    @SerializedName("fechaHoraSalida")
    val horaSalida: String? = null,
    val latitudEntrada: Double? = null,
    val longitudEntrada: Double? = null,
    val direccionEntrada: String? = null,
    val precisionEntrada: Double? = null,
    val latitudSalida: Double? = null,
    val longitudSalida: Double? = null,
    val direccionSalida: String? = null,
    val precisionSalida: Double? = null,
    @Transient
    val mensaje: String? = null
)