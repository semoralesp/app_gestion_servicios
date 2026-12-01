package com.example.prototipoea2.model

import com.google.gson.annotations.SerializedName

data class TrabajoModel(
    val nombreTrabajo: String = "",
    val descripcion: String = "",
    val estado: String = "Pendiente",
    val fecha: String? = null,

    @SerializedName("foto")
    val fotoTrabajo: String? = null,
    @Transient
    val errorNombreTrabajo: Boolean = false,
    @Transient
    val errorDescripcion: Boolean = false,
    @Transient
    val mensaje: String? = null,
    val id: Long? = null,
    val idEmpleado: Long? = null
)