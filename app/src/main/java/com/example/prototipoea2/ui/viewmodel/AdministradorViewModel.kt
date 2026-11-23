package com.example.prototipoea2.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.api.RetrofitCliente
import com.example.prototipoea2.model.UsuarioMostrarModel
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import com.example.prototipoea2.model.UsuarioEditarModel

class AdministradorViewModel : ViewModel() {
    var trabajadores by mutableStateOf<List<UsuarioMostrarModel>>(emptyList())
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    fun cargarTrabajadores() {
        val autorizacion = RetrofitCliente.autorizacionAdmin
        if (autorizacion == null) {
            errorMessage = "Debes iniciar sesión como administrador."
            return
        }
        viewModelScope.launch {
            try {
                val usuarios = RetrofitCliente.usuarioApi.listarUsuarios(autorizacion)
                trabajadores = usuarios.filter { !it.admin }
                errorMessage = null
            } catch (e: HttpException) {
                errorMessage = "Error del servidor: ${e.code()}"

            } catch (e: IOException) {
                errorMessage = "No se pudo conectar con el servidor."
            }
        }
    }
    fun editarTrabajador(
        id: Long,
        usuario: UsuarioEditarModel,
        onSuccess: () -> Unit
    ) {
        val autorizacion = RetrofitCliente.autorizacionAdmin
        if (autorizacion == null) {
            errorMessage = "Debes iniciar sesión como administrador."
            return
        }
        viewModelScope.launch {
            try {
                val usuarioActualizado = RetrofitCliente.usuarioApi.editarUsuario(
                    autorizacion,
                    id,
                    usuario
                )
                trabajadores = trabajadores.map {
                    if (it.id == id) usuarioActualizado else it
                }
                errorMessage = null
                onSuccess()
            } catch (e: HttpException) {
                when (e.code()) {
                    400 -> errorMessage = "Revisa los datos ingresados."
                    404 -> errorMessage = "El trabajador no existe."
                    409 -> errorMessage = "El correo ya está registrado."
                    401, 403 -> errorMessage = "No tienes autorización para editar."
                    else -> errorMessage = "Error del servidor: ${e.code()}"
                }
            } catch (e: IOException) {
                errorMessage = "No se pudo conectar con el servidor."
            }
        }
    }
    fun eliminarTrabajador(
        id: Long,
        onSuccess: () -> Unit
    ) {
        val autorizacion = RetrofitCliente.autorizacionAdmin

        if (autorizacion == null) {
            errorMessage = "Debes iniciar sesión como administrador."
            return
        }
        viewModelScope.launch {
            try {
                RetrofitCliente.usuarioApi.eliminarUsuario(
                    autorizacion,
                    id
                )
                trabajadores = trabajadores.filter {
                    it.id != id
                }
                errorMessage = null
                onSuccess()
            } catch (e: HttpException) {
                when (e.code()) {
                    404 -> errorMessage = "El trabajador no existe."
                    401, 403 -> errorMessage = "No tienes autorización para eliminar."
                    else -> errorMessage = "Error del servidor: ${e.code()}"
                }
            } catch (e: IOException) {
                errorMessage = "No se pudo conectar con el servidor."
            }
        }
    }
}