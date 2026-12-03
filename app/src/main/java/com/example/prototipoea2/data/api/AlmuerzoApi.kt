package com.example.prototipoea2.data.api

import com.example.prototipoea2.model.AlmuerzoModel
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AlmuerzoApi {
    @POST("almuerzos")
    suspend fun registrarAlmuerzo(
        @Header("Authorization") autorizacion: String,
        @Body almuerzo: AlmuerzoModel
    ): AlmuerzoModel

    @GET("almuerzos")
    suspend fun obtenerAlmuerzos(
        @Header("Authorization") autorizacion: String,
        @Query("idEmpleado") idEmpleado: Long? = null
    ): List<AlmuerzoModel>

    @PUT("almuerzos/{idAlmuerzo}")
    suspend fun actualizarAlmuerzo(
        @Header("Authorization") autorizacion: String,
        @Path("idAlmuerzo") idAlmuerzo: Long,
        @Body almuerzo: AlmuerzoModel
    ): AlmuerzoModel

    @DELETE("almuerzos/{id}")
    suspend fun eliminarAlmuerzo(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long
    ): Response<Unit>
}