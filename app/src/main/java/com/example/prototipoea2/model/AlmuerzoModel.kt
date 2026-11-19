package com.example.prototipoea2.model

data class AlmuerzoModel (
    val nombreLocal: String="",
    val descripcion: String="",
    val costo: Int=0,
    val errorNombreLocal: Boolean= false,
    val errorDescripcion: Boolean= false,
    val errorCosto: Boolean= false,
    val mensaje: String? = null
)