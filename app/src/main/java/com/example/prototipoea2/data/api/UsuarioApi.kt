package com.example.prototipoea2.data.api

import com.example.prototipoea2.model.RegisterModel
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import com.example.prototipoea2.model.UsuarioMostrarModel
import retrofit2.http.GET
import com.example.prototipoea2.model.UsuarioEditarModel
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.DELETE

interface UsuarioApi {
    @POST("usuarios")
    suspend fun registrarUsuario(
        @Header("Authorization") autorizacion: String,
        @Body usuario: RegisterModel
    ): Long
    @GET("usuarios")
    suspend fun listarUsuarios(
        @Header("Authorization") autorizacion: String
    ): List<UsuarioMostrarModel>
    @GET("usuarios/{id}")
    suspend fun obtenerUsuario(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long
    ): UsuarioMostrarModel
    @PUT("usuarios/{id}")
    suspend fun editarUsuario(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long,
        @Body usuario: UsuarioEditarModel
    ): UsuarioMostrarModel
    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(
        @Header("Authorization") autorizacion: String,
        @Path("id") id: Long
    ): Unit
}