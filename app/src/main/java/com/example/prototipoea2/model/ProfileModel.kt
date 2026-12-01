package com.example.prototipoea2.model

data class ProfileModel(
    val id: Long? = null,
    val rut: String = "",
    val telefono: String = "",
    val nombre: String = "",
    val apellidos: String = "",
    val email: String = "",
    @Transient
    val trabajosRealizados: Int = 0,
    @Transient
    val trabajosEnProceso: Int = 0
)