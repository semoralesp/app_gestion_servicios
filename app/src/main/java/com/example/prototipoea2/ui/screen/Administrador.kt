package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.model.UsuarioEditarModel
import com.example.prototipoea2.ui.components.BotonPrincipal
import com.example.prototipoea2.ui.components.InputGris
import com.example.prototipoea2.ui.components.PantallaBase
import com.example.prototipoea2.ui.components.TarjetaFormulario
import com.example.prototipoea2.ui.theme.LocalColoresApp
import com.example.prototipoea2.ui.viewmodel.AdministradorViewModel

@Composable
fun AdministradorScreen(
    onNavigateToRegister: () -> Unit,
    onNavigateToPerfil: () -> Unit = {},
    onNavigateToGestionTrabajo: () -> Unit = {},
    onNavigateToHorario: () -> Unit = {},
    onNavigateToGastoAlmuerzo: () -> Unit = {},
    onCerrarSesion: () -> Unit,
    onNavigateToDetalles: (Long) -> Unit,
    viewModel: AdministradorViewModel = viewModel()
) {
    val colores = LocalColoresApp.current
    var idEditando by remember { mutableStateOf<Long?>(null) }
    var datosEdicion by remember { mutableStateOf(UsuarioEditarModel()) }
    var idEliminando by remember { mutableStateOf<Long?>(null) }

    PantallaBase(tituloHeader = "ADMINISTRADOR") {
        Text(
            text = "Gestión de trabajadores",
            style = MaterialTheme.typography.headlineMedium,
            color = colores.textoPrincipal
        )

        BotonPrincipal(
            texto = "Registrar trabajador",
            onClick = onNavigateToRegister
        )

        BotonPrincipal(
            texto = "Ver trabajadores",
            onClick = { viewModel.cargarTrabajadores() }
        )

        BotonPrincipal(
            texto = "Gestionar Trabajos",
            onClick = onNavigateToGestionTrabajo
        )

        BotonPrincipal(
            texto = "Gestionar Registros de Horario",
            onClick = onNavigateToHorario
        )

        BotonPrincipal(
            texto = "Gestionar Gastos de Almuerzo",
            onClick = onNavigateToGastoAlmuerzo
        )

        BotonPrincipal(
            texto = "Mi perfil",
            onClick = onNavigateToPerfil
        )

        BotonPrincipal(
            texto = "Cerrar sesión",
            onClick = onCerrarSesion,
            secundario = true
        )

        viewModel.errorMessage?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        for (trabajador in viewModel.trabajadores) {
            TarjetaFormulario {
                Text("ID: ${trabajador.id}", color = colores.textoPrincipal)
                Text("Nombre: ${trabajador.nombre} ${trabajador.apellidos}", color = colores.textoPrincipal)
                Text("RUT: ${trabajador.rut}", color = colores.textoPrincipal)
                Text("Teléfono: ${trabajador.telefono}", color = colores.textoPrincipal)
                Text("Correo: ${trabajador.email}", color = colores.textoPrincipal)

                BotonPrincipal(
                    texto = "Detalles",
                    onClick = { onNavigateToDetalles(trabajador.id) }
                )

                BotonPrincipal(
                    texto = "Editar",
                    onClick = {
                        idEditando = trabajador.id
                        datosEdicion = UsuarioEditarModel(
                            telefono = trabajador.telefono,
                            nombre = trabajador.nombre,
                            apellidos = trabajador.apellidos,
                            email = trabajador.email
                        )
                    }
                )

                if (idEditando == trabajador.id) {
                    Text("Editar trabajador", color = colores.textoPrincipal)
                    InputGris(
                        value = datosEdicion.nombre,
                        onValueChange = {
                            datosEdicion = datosEdicion.copy(nombre = it)
                        },
                        label = "Nombre"
                    )
                    InputGris(
                        value = datosEdicion.apellidos,
                        onValueChange = {
                            datosEdicion = datosEdicion.copy(apellidos = it)
                        },
                        label = "Apellidos"
                    )
                    InputGris(
                        value = datosEdicion.telefono,
                        onValueChange = {
                            datosEdicion = datosEdicion.copy(telefono = it)
                        },
                        label = "Teléfono"
                    )
                    InputGris(
                        value = datosEdicion.email,
                        onValueChange = {
                            datosEdicion = datosEdicion.copy(email = it)
                        },
                        label = "Correo electrónico"
                    )
                    BotonPrincipal(
                        texto = "Guardar cambios",
                        onClick = {
                            viewModel.editarTrabajador(
                                trabajador.id,
                                datosEdicion
                            ) {
                                idEditando = null
                            }
                        }
                    )
                    BotonPrincipal(
                        texto = "Cancelar",
                        onClick = { idEditando = null },
                        secundario = true
                    )
                }

                Button(
                    onClick = { idEliminando = trabajador.id },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    )
                ) {
                    Text("Eliminar", color = Color.White)
                }

                if (idEliminando == trabajador.id) {
                    AlertDialog(
                        containerColor = colores.tarjeta,
                        titleContentColor = colores.textoPrincipal,
                        textContentColor = colores.textoPrincipal,
                        onDismissRequest = { idEliminando = null },
                        title = { Text("Eliminar trabajador") },
                        text = {
                            Text(
                                "¿Seguro que deseas eliminar a ${trabajador.nombre} ${trabajador.apellidos}?"
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    viewModel.eliminarTrabajador(trabajador.id) {
                                        idEliminando = null
                                        if (idEditando == trabajador.id) {
                                            idEditando = null
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Eliminar", color = Color.White)
                            }
                        },
                        dismissButton = {
                            Button(
                                onClick = { idEliminando = null },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Gray,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Cancelar", color = Color.White)
                            }
                        }
                    )
                }
            }
        }
    }
}