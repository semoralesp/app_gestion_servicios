package com.example.prototipoea2.data.api

import com.example.prototipoea2.model.AlmuerzoModel
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Header

interface AlmuerzoApi {
    @POST("almuerzos")
    suspend fun registrarAlmuerzo(
        @Header("Authorization") autorizacion: String,
        @Body almuerzo: AlmuerzoModel
    ): AlmuerzoModel

    @GET("almuerzos")
    suspend fun obtenerAlmuerzos(
        @Header("Authorization") autorizacion: String,
        @Query("idEmpleado") idEmpleado: Long
    ): List<AlmuerzoModel>
}