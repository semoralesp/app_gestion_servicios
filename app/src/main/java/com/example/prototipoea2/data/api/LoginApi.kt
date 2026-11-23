package com.example.prototipoea2.data.api

import com.example.prototipoea2.model.LoginModel
import com.example.prototipoea2.model.LoginRespuestaModel
import retrofit2.http.Body
import retrofit2.http.POST

interface LoginApi {
    @POST("auth/login")
    suspend fun iniciarSesion(@Body peticion: LoginModel): LoginRespuestaModel
}
