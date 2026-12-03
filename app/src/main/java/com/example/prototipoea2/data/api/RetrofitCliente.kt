package com.example.prototipoea2.data.api

import android.util.Log
import java.util.concurrent.TimeUnit
import okhttp3.Credentials
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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

    private fun crearConexion(baseUrl: String): Retrofit {
        val loggingInterceptor = HttpLoggingInterceptor(
            HttpLoggingInterceptor.Logger { mensaje ->
                Log.d("RetrofitHTTP", mensaje)
            }
        ).apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .callTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val loginApi: LoginApi by lazy {
        crearConexion("https://service-login-qxe7.onrender.com/").create(LoginApi::class.java)
    }
    val usuarioApi: UsuarioApi by lazy {
        crearConexion("https://service-usuario.onrender.com/").create(UsuarioApi::class.java)
    }
    val horarioApi: HorarioApi by lazy {
        crearConexion("https://service-horario.onrender.com/").create(HorarioApi::class.java)
    }
    val almuerzoApi: AlmuerzoApi by lazy {
        crearConexion("https://service-almuerzo.onrender.com/").create(AlmuerzoApi::class.java)
    }
    val trabajoApi: TrabajoApi by lazy {
        crearConexion("https://service-trabajo.onrender.com/").create(TrabajoApi::class.java)
    }
    val perfilApi: PerfilApi by lazy {
        crearConexion("https://service-perfil.onrender.com/").create(PerfilApi::class.java)
    }
}