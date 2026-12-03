package com.example.prototipoea2.ui.viewmodel

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.api.RetrofitCliente
import com.example.prototipoea2.model.EmpleadoResumen
import com.example.prototipoea2.model.TrabajoModel
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody

class TrabajoViewModel : ViewModel() {
    var uiState by mutableStateOf(TrabajoModel())
        private set

    private var registrando = false

    var subiendoFoto by mutableStateOf(false)
        private set

    var trabajos by mutableStateOf<List<TrabajoModel>>(emptyList())
        private set

    var empleados by mutableStateOf<List<EmpleadoResumen>>(emptyList())
        private set

    var mensajeHistorial by mutableStateOf<String?>(null)
        private set

    var actualizandoEstado by mutableStateOf(false)
        private set

    var procesandoAccion by mutableStateOf(false)
        private set

    var cargandoFotos by mutableStateOf(false)
        private set

    var trabajoFotosSeleccionado by mutableStateOf<Long?>(null)
        private set

    var mensajeFotos by mutableStateOf<String?>(null)
        private set

    var fotografias by mutableStateOf<List<Bitmap>>(emptyList())
        private set

    private fun obtenerToken(): String? {
        return RetrofitCliente.autorizacionAdmin ?: RetrofitCliente.autorizacionUsuario
    }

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

    fun cargarEmpleados() {
        val autorizacion = obtenerToken() ?: return
        viewModelScope.launch {
            try {
                val respuesta = RetrofitCliente.usuarioApi
                    .listarUsuarios(autorizacion)
                android.util.Log.d(
                    "TrabajoVM",
                    "Usuarios recibidos (${respuesta.size}): ${respuesta.map { "${it.id}:${it.nombre} ${it.apellidos}" }}"
                )
                empleados = respuesta.map { usuario ->
                    EmpleadoResumen(
                        id = usuario.id,
                        nombre = usuario.nombre,
                        apellido = usuario.apellidos
                    )
                }
            } catch (e: Exception) {
                android.util.Log.e("TrabajoVM", "Error al cargar empleados", e)
                mensajeHistorial = "No se pudieron cargar los usuarios"
            }
        }
    }

    fun cargarTrabajos(idEmpleado: Long? = null) {
        val autorizacion = obtenerToken() ?: run {
            mensajeHistorial = "No se encontró token de sesión"
            return
        }
        viewModelScope.launch {
            try {
                trabajos = RetrofitCliente.trabajoApi
                    .obtenerTrabajos(autorizacion, idEmpleado)
                mensajeHistorial = null
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: retrofit2.HttpException) {
                android.util.Log.e(
                    "TrabajoVM",
                    "HTTP ${e.code()} al obtener trabajos (idEmpleado=$idEmpleado): ${e.response()?.errorBody()?.string()}",
                    e
                )
                mensajeHistorial = "Error del servidor (${e.code()}) al cargar el historial"
            } catch (e: java.io.IOException) {
                android.util.Log.e(
                    "TrabajoVM",
                    "Error de red/conexión al obtener trabajos (idEmpleado=$idEmpleado)",
                    e
                )
                mensajeHistorial = "No se pudo conectar al servidor para cargar el historial"
            } catch (e: Exception) {
                android.util.Log.e(
                    "TrabajoVM",
                    "Error inesperado al obtener trabajos (idEmpleado=$idEmpleado)",
                    e
                )
                mensajeHistorial = "No se pudo cargar el historial: ${e.localizedMessage ?: e::class.simpleName}"
            }
        }
    }

    fun actualizarEstado(idTrabajo: Long, estado: String) {
        if (actualizandoEstado) return
        val autorizacion = obtenerToken() ?: return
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

    fun editarTrabajo(
        idTrabajo: Long,
        nuevoNombre: String,
        nuevaDescripcion: String
    ) {
        if (procesandoAccion) return
        val autorizacion = obtenerToken() ?: run {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        val actual = trabajos.find { it.id == idTrabajo } ?: return
        procesandoAccion = true
        viewModelScope.launch {
            try {
                val actualizado = actual.copy(
                    nombreTrabajo = nuevoNombre,
                    descripcion = nuevaDescripcion
                )
                val respuesta = RetrofitCliente.trabajoApi
                    .actualizarTrabajo(autorizacion, idTrabajo, actualizado)
                trabajos = trabajos.map {
                    if (it.id == idTrabajo) respuesta else it
                }
                mensajeHistorial = "Trabajo actualizado correctamente"
            } catch (e: Exception) {
                mensajeHistorial = "No se pudo actualizar el trabajo"
            } finally {
                procesandoAccion = false
            }
        }
    }

    fun reasignarTrabajo(
        idTrabajo: Long,
        nuevoIdEmpleado: Long
    ) {
        if (procesandoAccion) return
        val autorizacion = obtenerToken() ?: run {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        val actual = trabajos.find { it.id == idTrabajo } ?: return
        procesandoAccion = true
        viewModelScope.launch {
            try {
                val reasignado = actual.copy(idEmpleado = nuevoIdEmpleado)
                val respuesta = RetrofitCliente.trabajoApi
                    .actualizarTrabajo(autorizacion, idTrabajo, reasignado)
                trabajos = trabajos.map {
                    if (it.id == idTrabajo) respuesta else it
                }
                mensajeHistorial = "Trabajo reasignado correctamente"
            } catch (e: Exception) {
                mensajeHistorial = "No se pudo reasignar el trabajo"
            } finally {
                procesandoAccion = false
            }
        }
    }

    fun eliminarTrabajo(idTrabajo: Long) {
        if (procesandoAccion) return
        val autorizacion = obtenerToken() ?: run {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        procesandoAccion = true
        viewModelScope.launch {
            try {
                val response = RetrofitCliente.trabajoApi
                    .eliminarTrabajo(autorizacion, idTrabajo)
                if (response.isSuccessful) {
                    trabajos = trabajos.filterNot { it.id == idTrabajo }
                    mensajeHistorial = "Trabajo eliminado correctamente"
                } else {
                    mensajeHistorial = "No se pudo eliminar el trabajo"
                }
            } catch (e: Exception) {
                mensajeHistorial = "No se pudo eliminar el trabajo"
            } finally {
                procesandoAccion = false
            }
        }
    }

    fun onRegistrarTrabajoClick(idEmpleado: Long) {
        if (registrando) return
        val autorizacion = obtenerToken()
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
        if (archivo != null && (!archivo.isFile || archivo.length() == 0L)) {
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
                    val requestBody = archivo.asRequestBody("image/png".toMediaTypeOrNull())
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
                    cargarTrabajos(null)
                }
            }
        }
    }

    fun agregarFotoTrabajo(idTrabajo: Long, archivo: File) {
        if (subiendoFoto) return
        val autorizacion = obtenerToken()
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
                val requestBody = archivo.asRequestBody("image/png".toMediaTypeOrNull())
                val multipart = MultipartBody.Part.createFormData(
                    "archivo",
                    archivo.name,
                    requestBody
                )
                RetrofitCliente.trabajoApi
                    .subirFoto(autorizacion, idTrabajo, multipart).close()
                mensajeHistorial = "Fotografía agregada correctamente"
                if (trabajoFotosSeleccionado == idTrabajo) {
                    cargarFotosTrabajo(idTrabajo)
                }
            } catch (e: retrofit2.HttpException) {
                mensajeHistorial = "Error al subir fotografía: ${e.code()}"
            } catch (e: java.io.IOException) {
                mensajeHistorial = "No se pudo conectar con el servidor"
            } finally {
                subiendoFoto = false
            }
        }
    }

    fun cargarFotosTrabajo(idTrabajo: Long) {
        if (cargandoFotos) return
        val autorizacion = obtenerToken() ?: run {
            trabajoFotosSeleccionado = idTrabajo
            mensajeFotos = "Debes iniciar sesión."
            return
        }
        cargandoFotos = true
        trabajoFotosSeleccionado = idTrabajo
        mensajeFotos = null
        fotografias = emptyList()
        viewModelScope.launch {
            try {
                val bitmaps = withContext(Dispatchers.IO) {
                    val listaFotos = RetrofitCliente.trabajoApi
                        .obtenerFotos(autorizacion, idTrabajo)
                    listaFotos.mapNotNull { foto ->
                        val idFoto = foto.id ?: return@mapNotNull null
                        RetrofitCliente.trabajoApi
                            .obtenerFotoPorId(autorizacion, idTrabajo, idFoto)
                            .use { stream ->
                                BitmapFactory.decodeStream(stream.byteStream())
                            }
                    }
                }
                fotografias = bitmaps
                if (bitmaps.isEmpty()) {
                    mensajeFotos = "No hay fotografías registradas para este trabajo."
                }
            } catch (e: retrofit2.HttpException) {
                mensajeFotos = if (e.code() == 404) {
                    "No hay fotografías registradas para este trabajo."
                } else {
                    "Error al cargar fotografías (${e.code()})"
                }
            } catch (e: Exception) {
                android.util.Log.e("TrabajoVM", "Error al cargar fotos de trabajo $idTrabajo", e)
                mensajeFotos = "No se pudieron cargar las fotografías"
            } finally {
                cargandoFotos = false
            }
        }
    }
}
