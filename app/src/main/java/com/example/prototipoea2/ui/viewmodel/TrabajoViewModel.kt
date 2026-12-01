package com.example.prototipoea2.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.example.prototipoea2.model.TrabajoModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.database.AppDatabase
import com.example.prototipoea2.data.local.entity.TrabajoEntity
import kotlinx.coroutines.launch
import com.example.prototipoea2.data.api.RetrofitCliente
import okhttp3.MultipartBody
import java.io.File
import okhttp3.MediaType
import okhttp3.RequestBody

class TrabajoViewModel : ViewModel() {
    var uiState by mutableStateOf(TrabajoModel())
        private set
    private var registrando = false
    var subiendoFoto by mutableStateOf(false)
        private set

    var trabajos by mutableStateOf<List<TrabajoModel>>(emptyList())
        private set
    var mensajeHistorial by mutableStateOf<String?>(null)
        private set
    var actualizandoEstado by mutableStateOf(false)
        private set
    fun onNombreTrabajo(nombreTrabajo: String) {
        uiState = uiState.copy(
            nombreTrabajo = nombreTrabajo,
            errorNombreTrabajo = false
        )
    }
    fun onDescripcion(descripcion: String) {
        uiState = uiState.copy(
            descripcion = descripcion,
            errorDescripcion = false
        )
    }
    fun onFotoTrabajo(fotoTrabajo: String?) {
        uiState = uiState.copy(
            fotoTrabajo = fotoTrabajo
        )
    }

    fun onEstado(estado: String) {
        uiState = uiState.copy(
            estado = estado
        )
    }

    fun cargarTrabajos(idEmpleado: Long) {
        val autorizacion = RetrofitCliente.autorizacionUsuario ?: return
        viewModelScope.launch {
            try {
                trabajos = RetrofitCliente.trabajoApi
                    .obtenerTrabajos(autorizacion, idEmpleado)
                mensajeHistorial = null
            } catch (e: Exception) {
                mensajeHistorial = "No se pudo cargar el historial"
            }
        }
    }

    fun actualizarEstado(idTrabajo: Long, estado: String) {
        if (actualizandoEstado) return
        val autorizacion =
            RetrofitCliente.autorizacionUsuario ?: return
        actualizandoEstado = true
        viewModelScope.launch {
            try {
                val respuesta = RetrofitCliente.trabajoApi
                    .actualizarEstado(autorizacion, idTrabajo, estado)
                trabajos = trabajos.map {
                    if (it.id == idTrabajo) respuesta else it
                }
                mensajeHistorial = "Estado actualizado correctamente"
            } catch (e: Exception) {
                mensajeHistorial = "No se pudo actualizar el estado"
            } finally {
                actualizandoEstado = false
            }
        }
    }
    fun onRegistrarTrabajoClick(idEmpleado: Long) {
        if (registrando) return
        val autorizacion = RetrofitCliente.autorizacionUsuario
        if (autorizacion == null) {
            uiState = uiState.copy(
                mensaje = "Debes iniciar sesión."
            )
            return
        }
        val nombre = uiState.nombreTrabajo.trim()
        val descripcion = uiState.descripcion.trim()
        val rutaFoto = uiState.fotoTrabajo
        if (nombre.isBlank() || descripcion.isBlank()) {
            uiState = uiState.copy(
                errorNombreTrabajo = nombre.isBlank(),
                errorDescripcion = descripcion.isBlank(),
                mensaje = "Complete los campos obligatorios"
            )
            return
        }
        val archivo = rutaFoto?.let { File(it) }
        if (archivo != null &&
            (!archivo.isFile || archivo.length() == 0L)
        ) {
            uiState = uiState.copy(
                mensaje = "No se encontró la fotografía"
            )
            return
        }
        uiState = uiState.copy(
            errorNombreTrabajo = false,
            errorDescripcion = false,
            mensaje = null
        )
        registrando = true
        viewModelScope.launch {
            var idTrabajo: Long? = null
            try {
                val trabajo = uiState.copy(
                    nombreTrabajo = nombre,
                    descripcion = descripcion,
                    idEmpleado = idEmpleado,
                    fotoTrabajo = null
                )
                val respuesta = RetrofitCliente.trabajoApi
                    .registrarTrabajo(autorizacion, trabajo)
                idTrabajo = respuesta.id
                if (archivo != null) {
                    val id = requireNotNull(idTrabajo)
                    val requestBody = RequestBody.create(
                        MediaType.parse("image/png"),
                        archivo
                    )
                    val multipart = MultipartBody.Part.createFormData(
                        "archivo",
                        archivo.name,
                        requestBody
                    )
                    RetrofitCliente.trabajoApi
                        .subirFoto(autorizacion, id, multipart)
                        .close()
                }
                uiState = TrabajoModel(
                    mensaje = "Trabajo registrado correctamente"
                )
            } catch (e: Exception) {
                uiState = uiState.copy(
                    mensaje = if (idTrabajo != null) {
                        "Trabajo registrado, pero no se pudo subir la fotografía. ID: $idTrabajo"
                    } else {
                        "No se pudo registrar el trabajo"
                    }
                )
            } finally {
                registrando = false
                if (idTrabajo != null) {
                    cargarTrabajos(idEmpleado)
                }
            }
        }
    }
    fun agregarFotoTrabajo(idTrabajo: Long, archivo: File) {
        if (subiendoFoto) return
        val autorizacion = RetrofitCliente.autorizacionUsuario
        if (autorizacion == null) {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        if (!archivo.isFile || archivo.length() == 0L) {
            mensajeHistorial = "No se encontró la fotografía"
            return
        }
        subiendoFoto = true
        mensajeHistorial = "Subiendo fotografía..."
        viewModelScope.launch {
            try {
                val requestBody = RequestBody.create(
                    MediaType.parse("image/png"),
                    archivo
                )
                val multipart = MultipartBody.Part.createFormData(
                    "archivo",
                    archivo.name,
                    requestBody
                )
                RetrofitCliente.trabajoApi
                    .subirFoto(autorizacion, idTrabajo, multipart).close()
                mensajeHistorial = "Fotografía agregada correctamente"
            } catch (e: retrofit2.HttpException) {
                mensajeHistorial = "Error al subir fotografía: ${e.code()}"
            } catch (e: java.io.IOException) {
                mensajeHistorial = "No se pudo conectar con el servidor"
            } finally {
                subiendoFoto = false
            }
        }
    }
}