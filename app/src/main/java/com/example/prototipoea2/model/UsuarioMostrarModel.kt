package com.example.prototipoea2.model

data class UsuarioMostrarModel(
    val id: Long,
    val rut: String,
    val telefono: String,
    val nombre: String,
    val apellidos: String,
    val email: String,
    val admin: Boolean
)
