package com.example.prototipoea2.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prototipoea2.model.HorarioModel
import com.example.prototipoea2.data.api.RetrofitCliente
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import java.util.Locale
class HorarioViewModel : ViewModel() {
    var uiState by mutableStateOf(HorarioModel())
        private set
    var registrando by mutableStateOf(false)
        private set
    fun onRegistrarEntradaClick(
        idEmpleado: Long,
        context: Context
    ) { registrarHorario(idEmpleado, context, true) }
    fun onRegistrarSalidaClick(
        idEmpleado: Long, context: Context) {
        registrarHorario(idEmpleado, context, false) }
    fun mostrarMensaje(mensaje: String) {
        uiState = uiState.copy(mensaje = mensaje)
    }
    private fun registrarHorario(
        idEmpleado: Long,
        context: Context,
        entrada: Boolean
    ) {
        if (registrando) return

        registrando = true

        uiState = uiState.copy(
            mensaje = "Obteniendo ubicación..."
        )

        viewModelScope.launch {
            try {
                val ubicacion = obtenerUbicacion(context.applicationContext)
                if (ubicacion == null) {
                    mostrarMensaje("No se pudo obtener la ubicación. Activa el GPS.")
                    return@launch
                }

                val direccion = obtenerDireccion(
                    context.applicationContext, ubicacion
                )

                val horario = if (entrada) {
                    RetrofitCliente.horarioApi.registrarEntrada(
                        idEmpleado, ubicacion.latitude, ubicacion.longitude, direccion, ubicacion.accuracy.toDouble())
                } else {
                    RetrofitCliente.horarioApi.registrarSalida(
                        idEmpleado, ubicacion.latitude, ubicacion.longitude, direccion, ubicacion.accuracy.toDouble())
                }
                uiState = horario.copy(
                    mensaje = if (entrada) {
                        "Entrada registrada correctamente"
                    } else {
                        "Salida registrada correctamente"
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mostrarMensaje(
                    if (entrada) {
                        "No se pudo registrar la entrada"
                    } else {
                        "No se pudo registrar la salida"
                    }
                )
            } finally {
                registrando = false
            }
        }
    }
    @SuppressLint("MissingPermission")
    private suspend fun obtenerUbicacion(
        context: Context
    ): Location? = suspendCancellableCoroutine { continuation ->
        val cliente = LocationServices
            .getFusedLocationProviderClient(context)
        val token = CancellationTokenSource()
        val solicitud = CurrentLocationRequest.Builder()
            .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
            .setMaxUpdateAgeMillis(0L)
            .setDurationMillis(15000L)
            .build()
        cliente.getCurrentLocation(solicitud, token.token)
            .addOnSuccessListener { ubicacion ->
                if (continuation.isActive) {
                    continuation.resume(ubicacion)}
            }
            .addOnFailureListener { error ->
                if (continuation.isActive) { continuation.resumeWithException(error) }
            }
            .addOnCanceledListener {
                continuation.cancel()
            }
        continuation.invokeOnCancellation {
            token.cancel()
        }
    }
    @Suppress("DEPRECATION")
    private suspend fun obtenerDireccion(
        context: Context, ubicacion: Location
    ): String? = withContext(Dispatchers.IO) {
        try {
            val geocoder = Geocoder(
                context, Locale("es", "CL")
            )
            val direcciones = geocoder.getFromLocation(
                ubicacion.latitude, ubicacion.longitude, 1
            )
            direcciones?.firstOrNull()?.getAddressLine(0)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }
}