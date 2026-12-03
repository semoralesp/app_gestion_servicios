package com.example.prototipoea2.model

data class EmpleadoResumen(
    val id: Long,
    val nombre: String = "",
    val apellido: String = ""
) {
    val nombreCompleto: String
        get() = listOf(nombre.trim(), apellido.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifEmpty { "Usuario #$id" }
}