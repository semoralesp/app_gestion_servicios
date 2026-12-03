package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.prototipoea2.model.EmpleadoResumen
import com.example.prototipoea2.ui.theme.LocalColoresApp

@Composable
fun SelectorFiltroUsuario(
    empleados: List<EmpleadoResumen>,
    usuarioSeleccionadoId: Long?,
    onSeleccionarUsuario: (Long?) -> Unit
) {
    val colores = LocalColoresApp.current
    var expandido by remember { mutableStateOf(false) }

    val etiquetaActual = if (usuarioSeleccionadoId == null) {
        "Todos los usuarios"
    } else {
        empleados.find { it.id == usuarioSeleccionadoId }?.nombreCompleto
            ?: "Usuario #$usuarioSeleccionadoId"
    }

    Box {
        OutlinedButton(
            onClick = { expandido = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, colores.textoSecundario.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = colores.fondoInput,
                contentColor = colores.textoPrincipal
            )
        ) {
            Text(
                text = "Filtrar por usuario: $etiquetaActual",
                color = colores.textoPrincipal
            )
        }

        DropdownMenu(
            containerColor = colores.tarjeta,
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            DropdownMenuItem(
                text = { Text("Todos los usuarios", color = colores.textoPrincipal) },
                onClick = {
                    onSeleccionarUsuario(null)
                    expandido = false
                }
            )
            empleados.forEach { empleado ->
                DropdownMenuItem(
                    text = { Text(empleado.nombreCompleto, color = colores.textoPrincipal) },
                    onClick = {
                        onSeleccionarUsuario(empleado.id)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
fun SelectorEstadoTrabajo(
    estadoActual: String,
    onEstadoSeleccionado: (String) -> Unit,
    habilitado: Boolean = true
) {
    val colores = LocalColoresApp.current
    var expandido by remember { mutableStateOf(false) }

    val estados = listOf(
        "Pendiente",
        "En Proceso",
        "Completado"
    )

    Box {
        Button(
            onClick = { expandido = true },
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = colores.boton,
                contentColor = colores.textoBoton
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "Estado: $estadoActual",
                color = colores.textoBoton
            )
        }

        DropdownMenu(
            containerColor = colores.tarjeta,
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            estados.forEach { estado ->
                DropdownMenuItem(
                    text = { Text(estado, color = colores.textoPrincipal) },
                    onClick = {
                        onEstadoSeleccionado(estado)
                        expandido = false
                    }
                )
            }
        }
    }
}