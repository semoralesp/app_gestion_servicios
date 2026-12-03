package com.example.prototipoea2.model

data class AlmuerzoModel (
    val nombreLocal: String = "",
    val descripcion: String = "",
    val costo: Int = 0,
    @Transient
    val errorNombreLocal: Boolean = false,
    @Transient
    val errorDescripcion: Boolean = false,
    @Transient
    val errorCosto: Boolean = false,
    @Transient
    val mensaje: String? = null,
    val id: Long? = null,
    val idEmpleado: Long? = null,
    val fecha: String? = null
)