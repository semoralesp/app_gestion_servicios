package com.example.prototipoea2.data.api

import com.example.prototipoea2.model.HorarioModel
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface HorarioApi {
    @POST("horarios/entrada")
    suspend fun registrarEntrada(
        @Header("Authorization") autorizacion: String,
        @Query("idEmpleado") idEmpleado: Long,
        @Query("latitud") latitud: Double? = null,
        @Query("longitud") longitud: Double? = null,
        @Query("direccion") direccion: String? = null,
        @Query("precision") precision: Double? = null
    ): HorarioModel

    @POST("horarios/salida")
    suspend fun registrarSalida(
        @Header("Authorization") autorizacion: String,
        @Query("idEmpleado") idEmpleado: Long,
        @Query("latitud") latitud: Double? = null,
        @Query("longitud") longitud: Double? = null,
        @Query("direccion") direccion: String? = null,
        @Query("precision") precision: Double? = null
    ): HorarioModel

    @GET("horarios")
    suspend fun obtenerHorarios(
        @Header("Authorization") autorizacion: String,
        @Query("idEmpleado") idEmpleado: Long? = null
    ): List<HorarioModel>
}