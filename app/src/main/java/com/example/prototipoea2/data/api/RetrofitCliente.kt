package com.example.prototipoea2.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.Credentials
import kotlin.jvm.java
import kotlin.getValue
import okhttp3.OkHttpClient
import android.util.Log
object RetrofitCliente {
    var autorizacionAdmin: String? = null
        private set
    var autorizacionUsuario: String? = null
        private set
    fun guardarAutorizacionAdmin(email: String, password: String) {
        autorizacionAdmin = Credentials.basic(email, password)
    }
    fun guardarAutorizacionUsuario(email: String, password: String) {
        autorizacionUsuario = Credentials.basic(email, password)
    }
    fun borrarAutorizacionAdmin() {
        autorizacionAdmin = null
        autorizacionUsuario = null
    }
    private fun crearConexion(puerto: Int): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://192.168.100.46:$puerto/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val loginApi: LoginApi by lazy {
        crearConexion(8081).create(LoginApi::class.java)
    }
    val usuarioApi: UsuarioApi by lazy {
        crearConexion(8082).create(UsuarioApi::class.java)
    }
    val horarioApi: HorarioApi by lazy {
        crearConexion(8083).create(HorarioApi::class.java)
    }

    val almuerzoApi: AlmuerzoApi by lazy {
        crearConexion(8084).create(AlmuerzoApi::class.java)
    }

    val trabajoApi: TrabajoApi by lazy {
        crearConexion(8085).create(TrabajoApi::class.java)
    }
    val perfilApi: PerfilApi by lazy {
        crearConexion(8086).create(PerfilApi::class.java)
    }
}
