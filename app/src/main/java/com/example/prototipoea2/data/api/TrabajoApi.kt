package com.example.prototipoea2.data.api

import com.example.prototipoea2.model.FotoTrabajoModel
import com.example.prototipoea2.model.TrabajoModel
import okhttp3.MultipartBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface TrabajoApi {
    @POST("trabajos")
    suspend fun registrarTrabajo(
        @Header("Authorization") autorizacion: String,
        @Body trabajo: TrabajoModel
    ): TrabajoModel

    @GET("trabajos")
    suspend fun obtenerTrabajos(
        @Header("Authorization") autorizacion: String,
        @Query("idEmpleado") idEmpleado: Long? = null
    ): List<TrabajoModel>

    @PUT("trabajos/{idTrabajo}")
    suspend fun actualizarTrabajo(
        @Header("Authorization") autorizacion: String,
        @Path("idTrabajo") idTrabajo: Long,
        @Body trabajo: TrabajoModel
    ): TrabajoModel

    @DELETE("trabajos/{idTrabajo}")
    suspend fun eliminarTrabajo(
        @Header("Authorization") autorizacion: String,
        @Path("idTrabajo") idTrabajo: Long
    ): Response<Unit>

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