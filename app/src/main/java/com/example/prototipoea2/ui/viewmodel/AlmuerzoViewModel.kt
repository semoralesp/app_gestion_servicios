package com.example.prototipoea2.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.api.RetrofitCliente
import com.example.prototipoea2.model.AlmuerzoModel
import com.example.prototipoea2.model.EmpleadoResumen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class AlmuerzoViewModel : ViewModel() {
    var uiState by mutableStateOf(AlmuerzoModel())
        private set

    var historial by mutableStateOf<List<AlmuerzoModel>>(emptyList())
        private set

    var empleados by mutableStateOf<List<EmpleadoResumen>>(emptyList())
        private set

    var mensajeHistorial by mutableStateOf<String?>(null)
        private set

    var procesandoAccion by mutableStateOf(false)
        private set

    private var cargaHistorial: Job? = null

    private fun obtenerToken(): String? {
        return RetrofitCliente.autorizacionAdmin ?: RetrofitCliente.autorizacionUsuario
    }

    fun cargarEmpleados() {
        val autorizacion = obtenerToken() ?: return
        viewModelScope.launch {
            try {
                val respuesta = RetrofitCliente.usuarioApi
                    .listarUsuarios(autorizacion)
                empleados = respuesta.map { usuario ->
                    EmpleadoResumen(
                        id = usuario.id,
                        nombre = usuario.nombre,
                        apellido = usuario.apellidos
                    )
                }
            } catch (e: Exception) {
                Log.e("AlmuerzoVM", "Error al cargar empleados", e)
                mensajeHistorial = "No se pudieron cargar los usuarios"
            }
        }
    }

    fun cargarHistorial(idEmpleado: Long? = null) {
        cargaHistorial?.cancel()
        historial = emptyList()
        val autorizacion = obtenerToken()
        if (autorizacion == null) {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        mensajeHistorial = "Cargando historial..."
        cargaHistorial = viewModelScope.launch {
            try {
                historial = RetrofitCliente.almuerzoApi.obtenerAlmuerzos(
                    autorizacion,
                    idEmpleado
                )
                mensajeHistorial = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AlmuerzoVM", "Error al cargar historial (idEmpleado=$idEmpleado)", e)
                mensajeHistorial = "No se pudo cargar el historial."
            }
        }
    }

    fun editarAlmuerzo(
        idAlmuerzo: Long,
        nuevoLocal: String,
        nuevaDescripcion: String,
        nuevoCosto: Int
    ) {
        if (procesandoAccion) return
        val autorizacion = obtenerToken() ?: run {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        val actual = historial.find { it.id == idAlmuerzo } ?: return
        procesandoAccion = true
        viewModelScope.launch {
            try {
                val actualizado = actual.copy(
                    nombreLocal = nuevoLocal,
                    descripcion = nuevaDescripcion,
                    costo = nuevoCosto
                )
                val respuesta = RetrofitCliente.almuerzoApi
                    .actualizarAlmuerzo(autorizacion, idAlmuerzo, actualizado)
                historial = historial.map {
                    if (it.id == idAlmuerzo) respuesta else it
                }
                mensajeHistorial = "Almuerzo actualizado correctamente"
            } catch (e: Exception) {
                Log.e("AlmuerzoVM", "Error al actualizar almuerzo", e)
                mensajeHistorial = "No se pudo actualizar el gasto de almuerzo"
            } finally {
                procesandoAccion = false
            }
        }
    }

    fun reasignarAlmuerzo(
        idAlmuerzo: Long,
        nuevoIdEmpleado: Long
    ) {
        if (procesandoAccion) return
        val autorizacion = obtenerToken() ?: run {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        val actual = historial.find { it.id == idAlmuerzo } ?: return
        procesandoAccion = true
        viewModelScope.launch {
            try {
                val reasignado = actual.copy(idEmpleado = nuevoIdEmpleado)
                val respuesta = RetrofitCliente.almuerzoApi
                    .actualizarAlmuerzo(autorizacion, idAlmuerzo, reasignado)
                historial = historial.map {
                    if (it.id == idAlmuerzo) respuesta else it
                }
                mensajeHistorial = "Almuerzo reasignado correctamente"
            } catch (e: Exception) {
                Log.e("AlmuerzoVM", "Error al reasignar almuerzo", e)
                mensajeHistorial = "No se pudo reasignar el gasto de almuerzo"
            } finally {
                procesandoAccion = false
            }
        }
    }

    fun eliminarAlmuerzo(idAlmuerzo: Long) {
        if (procesandoAccion) return
        val autorizacion = obtenerToken() ?: run {
            mensajeHistorial = "Debes iniciar sesión."
            return
        }
        procesandoAccion = true
        viewModelScope.launch {
            try {
                val response = RetrofitCliente.almuerzoApi
                    .eliminarAlmuerzo(autorizacion, idAlmuerzo)
                if (response.isSuccessful) {
                    historial = historial.filterNot { it.id == idAlmuerzo }
                    mensajeHistorial = "Almuerzo eliminado correctamente"
                } else {
                    mensajeHistorial = "No se pudo eliminar el gasto de almuerzo"
                }
            } catch (e: Exception) {
                Log.e("AlmuerzoVM", "Error al eliminar almuerzo", e)
                mensajeHistorial = "No se pudo eliminar el gasto de almuerzo"
            } finally {
                procesandoAccion = false
            }
        }
    }

    fun onNombreLocal(nombreLocal: String) {
        uiState = uiState.copy(
            nombreLocal = nombreLocal,
            errorNombreLocal = false
        )
    }

    fun onDescripcion(descripcion: String) {
        uiState = uiState.copy(
            descripcion = descripcion,
            errorDescripcion = false
        )
    }

    fun onCosto(costo: Int) {
        uiState = uiState.copy(
            costo = costo,
            errorCosto = false
        )
    }

    fun onRegistrarAlmuerzoClick(idEmpleado: Long) {
        val autorizacion = obtenerToken()
        if (autorizacion == null) {
            uiState = uiState.copy(
                mensaje = "Debes iniciar sesión."
            )
            return
        }
        val nombreLocal = uiState.nombreLocal.trim()
        val descripcion = uiState.descripcion.trim()
        val costo = uiState.costo
        if (nombreLocal.isBlank() || descripcion.isBlank() || costo <= 0) {
            uiState = uiState.copy(
                errorNombreLocal = nombreLocal.isBlank(),
                errorDescripcion = descripcion.isBlank(),
                errorCosto = costo <= 0,
                mensaje = "Complete los campos obligatorios"
            )
            return
        }
        uiState = uiState.copy(
            errorNombreLocal = false,
            errorDescripcion = false,
            errorCosto = false,
            mensaje = null
        )
        viewModelScope.launch {
            try {
                val almuerzo = uiState.copy(
                    nombreLocal = nombreLocal,
                    descripcion = descripcion,
                    idEmpleado = idEmpleado
                )
                RetrofitCliente.almuerzoApi
                    .registrarAlmuerzo(autorizacion, almuerzo)
                uiState = uiState.copy(
                    mensaje = "Gasto de almuerzo registrado!"
                )
                cargarHistorial(idEmpleado)
            } catch (e: Exception) {
                Log.e("AlmuerzoVM", "Error al registrar almuerzo", e)
                uiState = uiState.copy(
                    mensaje = "No se pudo registrar el gasto de almuerzo"
                )
            }
        }
    }
}