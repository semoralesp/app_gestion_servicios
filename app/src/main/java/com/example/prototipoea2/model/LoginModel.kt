package com.example.prototipoea2.model

import kotlin.jvm.Transient

data class LoginModel(
    val email: String = "",
    val password: String = "",
    @field:Transient
    val hasTriedLogin: Boolean = false,
    @field:Transient
    val emailError: Boolean = false,
    @field:Transient
    val passwordError: Boolean = false
)