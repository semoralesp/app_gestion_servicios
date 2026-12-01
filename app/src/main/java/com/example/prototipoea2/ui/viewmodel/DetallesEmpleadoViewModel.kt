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

class DetallesEmpleadoViewModel : ViewModel() {
    var empleado by mutableStateOf<UsuarioMostrarModel?>(null)
        private set
    var horarios by mutableStateOf<List<HorarioModel>>(emptyList())
        private set
    var almuerzos by mutableStateOf<List<AlmuerzoModel>>(emptyList())
        private set
    var trabajos by mutableStateOf<List<TrabajoModel>>(emptyList())
        private set
    var mensaje by mutableStateOf<String?>(null)
        private set
    fun cargarDetalles(idEmpleado: Long) {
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
}