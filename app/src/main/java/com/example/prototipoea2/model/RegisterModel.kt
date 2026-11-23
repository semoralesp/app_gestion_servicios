package com.example.prototipoea2.model

import kotlin.jvm.Transient

data class RegisterModel(
    val rut: String = "",
    val telefono: String = "",
    val nombre: String = "",
    val apellidos: String = "",
    val email: String = "",
    @field:Transient
    val hasTriedRegister: Boolean = false,
    @field:Transient
    val emailError: Boolean = false,
    @field:Transient
    val errorMessage: String? = null
)
