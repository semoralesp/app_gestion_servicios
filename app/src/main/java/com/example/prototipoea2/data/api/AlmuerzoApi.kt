package com.example.prototipoea2.data.api
import com.example.prototipoea2.model.AlmuerzoModel
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AlmuerzoApi {
    @POST("almuerzos")
    suspend fun registrarAlmuerzo(
        @Body almuerzo: AlmuerzoModel
    ): AlmuerzoModel

    @GET("almuerzos")
    suspend fun obtenerAlmuerzos(
        @Query("idEmpleado") idEmpleado: Long
    ): List<AlmuerzoModel>
}