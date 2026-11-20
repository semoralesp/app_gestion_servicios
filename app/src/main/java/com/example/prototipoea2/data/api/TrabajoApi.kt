package com.example.prototipoea2.data.api
import com.example.prototipoea2.model.TrabajoModel
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface TrabajoApi {
    @POST("trabajos")
    suspend fun registrarTrabajo(
        @Body trabajo: TrabajoModel
    ): TrabajoModel

    @GET("trabajos")
    suspend fun obtenerTrabajos(
        @Query("idEmpleado") idEmpleado: Long
    ): List<TrabajoModel>
}