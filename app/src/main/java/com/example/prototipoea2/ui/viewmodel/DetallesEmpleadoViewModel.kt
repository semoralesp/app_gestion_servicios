package com.example.prototipoea2.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.data.api.RetrofitCliente
import com.example.prototipoea2.model.UsuarioMostrarModel
import com.example.prototipoea2.model.HorarioModel
import com.example.prototipoea2.model.AlmuerzoModel
import com.example.prototipoea2.model.TrabajoModel
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
class DetallesEmpleadoViewModel : ViewModel() {
    var empleado by mutableStateOf<UsuarioMostrarModel?>(null)
        private set
    var horarios by mutableStateOf<List<HorarioModel>>(emptyList())
        private set
    var almuerzos by mutableStateOf<List<AlmuerzoModel>>(emptyList())
        private set
    var trabajos by mutableStateOf<List<TrabajoModel>>(emptyList())
        private set
    var fotografias by mutableStateOf<List<Bitmap>>(emptyList())
        private set
    var trabajoFotosSeleccionado by mutableStateOf<Long?>(null)
        private set
    var cargandoFotos by mutableStateOf(false)
        private set
    var mensajeFotos by mutableStateOf<String?>(null)
        private set
    private var cargaFotosJob: Job? = null
    var mensaje by mutableStateOf<String?>(null)
        private set
    fun cargarDetalles(idEmpleado: Long) {
        cargaFotosJob?.cancel()
        fotografias = emptyList()
        trabajoFotosSeleccionado = null
        cargandoFotos = false
        mensajeFotos = null
        empleado = null
        horarios = emptyList()
        almuerzos = emptyList()
        trabajos = emptyList()
        val autorizacion = RetrofitCliente.autorizacionAdmin
        if (autorizacion == null) {
            mensaje = "Debes iniciar sesión como administrador."
            return
        }
        mensaje = "Cargando detalles..."
        viewModelScope.launch {
            try {
                val datosEmpleado =
                    RetrofitCliente.usuarioApi.obtenerUsuario(
                        autorizacion,
                        idEmpleado
                    )
                horarios =
                    RetrofitCliente.horarioApi.obtenerHorarios(
                        autorizacion,
                        idEmpleado
                    )
                almuerzos =
                    RetrofitCliente.almuerzoApi.obtenerAlmuerzos(
                        autorizacion,
                        idEmpleado
                    )
                trabajos =
                    RetrofitCliente.trabajoApi.obtenerTrabajos(
                        autorizacion,
                        idEmpleado
                    )
                empleado = datosEmpleado
                mensaje = null
            } catch (e: HttpException) {
                when (e.code()) {
                    401, 403 -> mensaje = "No tienes autorización."
                    404 -> mensaje = "El trabajador no existe."
                    else -> mensaje = "Error del servidor: ${e.code()}"
                }
            } catch (e: IOException) {
                mensaje = "No se pudo conectar con el servidor."
            }
        }
    }
    fun cargarFotosTrabajo(idTrabajo: Long) {
        val autorizacion = RetrofitCliente.autorizacionAdmin
        if (autorizacion == null) { mensajeFotos = "Debes iniciar sesión como administrador"
            return
        }
        cargaFotosJob?.cancel()
        trabajoFotosSeleccionado = idTrabajo
        fotografias = emptyList()
        cargandoFotos = true
        mensajeFotos = null
        cargaFotosJob = viewModelScope.launch {
            try {
                val lista = RetrofitCliente.trabajoApi.obtenerFotos(autorizacion, idTrabajo)
                val imagenes = withContext(Dispatchers.IO) {
                    lista.map { foto ->
                        RetrofitCliente.trabajoApi.obtenerFotoPorId(autorizacion, idTrabajo, foto.id).use { respuesta ->
                                BitmapFactory.decodeStream(respuesta.byteStream()) ?: throw IOException(
                                    "No se pudo leer la fotografía") }
                    }
                }
                fotografias = imagenes
                if (fotografias.isEmpty()) {
                    mensajeFotos = "Este trabajo no tiene fotografías"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                mensajeFotos = "Error al cargar fotografías: ${e.code()}"
            } catch (e: IOException) {
                mensajeFotos = "No se pudieron cargar las fotografías"
            } finally {
                if (trabajoFotosSeleccionado == idTrabajo) {
                    cargandoFotos = false
                }
            }
        }
    }
}