package com.example.prototipoea2.data.api

import com.example.prototipoea2.model.ProfileModel
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Header

interface PerfilApi {

    @GET("perfil/{idEmpleado}")
    suspend fun obtenerPerfil(
        @Header("Authorization") autorizacion: String,
        @Path("idEmpleado") idEmpleado: Long
    ): ProfileModel
}