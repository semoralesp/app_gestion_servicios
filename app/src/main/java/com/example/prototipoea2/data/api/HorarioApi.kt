package com.example.prototipoea2.data.api

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import com.example.prototipoea2.model.HorarioModel
interface HorarioApi {
    @POST("horarios/entrada")
    suspend fun registrarEntrada(
        @Query("idEmpleado") idEmpleado: Long
    ): HorarioModel
    @POST("horarios/salida")
    suspend fun registrarSalida(
        @Query("idEmpleado") idEmpleado: Long
    ): HorarioModel

    @GET("horarios")
    suspend fun obtenerHorarios(
        @Query("idEmpleado") idEmpleado: Long
    ): List<HorarioModel>
}