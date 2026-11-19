package com.example.prototipoea2.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.Credentials

object RetrofitCliente {
    var autorizacionAdmin: String? = null
        private set
    fun guardarAutorizacionAdmin(email: String, password: String) {
        autorizacionAdmin = Credentials.basic(email, password)
    }
    fun borrarAutorizacionAdmin() {
        autorizacionAdmin = null
    }
    private fun crearConexion(puerto: Int): Retrofit {
        return Retrofit.Builder()
            .baseUrl("http://10.0.2.2:$puerto/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    val loginApi: LoginApi by lazy {
        crearConexion(8081).create(LoginApi::class.java)
    }
    val usuarioApi: UsuarioApi by lazy {
        crearConexion(8082).create(UsuarioApi::class.java)
    }
}
