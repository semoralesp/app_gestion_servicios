package com.example.prototipoea2.data.api

import com.example.prototipoea2.model.TrabajoModel
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.http.*
import com.example.prototipoea2.model.FotoTrabajoModel

interface TrabajoApi {
    @POST("trabajos")
    suspend fun registrarTrabajo(
        @Header("Authorization") autorizacion: String,
        @Body trabajo: TrabajoModel
    ): TrabajoModel

    @GET("trabajos")
    suspend fun obtenerTrabajos(
        @Header("Authorization") autorizacion: String,
        @Query("idEmpleado") idEmpleado: Long
    ): List<TrabajoModel>

    @Multipart
    @POST("trabajos/{idTrabajo}/foto")
    suspend fun subirFoto(
        @Header("Authorization") autorizacion: String,
        @Path("idTrabajo") idTrabajo: Long,
        @Part archivo: MultipartBody.Part
    ): ResponseBody

    @GET("trabajos/{idTrabajo}/foto")
    suspend fun obtenerFoto(
        @Header("Authorization") autorizacion: String,
        @Path("idTrabajo") idTrabajo: Long
    ): ResponseBody

    @PUT("trabajos/{idTrabajo}/estado")
    suspend fun actualizarEstado(
        @Header("Authorization") autorizacion: String,
        @Path("idTrabajo") idTrabajo: Long,
        @Query("estado") estado: String
    ): TrabajoModel
    @GET("trabajos/{idTrabajo}/fotos")
    suspend fun obtenerFotos(
        @Header("Authorization") autorizacion: String,
        @Path("idTrabajo") idTrabajo: Long
    ): List<FotoTrabajoModel>

    @GET("trabajos/{idTrabajo}/fotos/{idFoto}")
    suspend fun obtenerFotoPorId(
        @Header("Authorization") autorizacion: String,
        @Path("idTrabajo") idTrabajo: Long,
        @Path("idFoto") idFoto: Long
    ): ResponseBody
}