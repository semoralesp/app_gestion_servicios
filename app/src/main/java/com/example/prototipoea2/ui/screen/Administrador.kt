package com.example.prototipoea2.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prototipoea2.model.UsuarioEditarModel
import com.example.prototipoea2.ui.components.Footer
import com.example.prototipoea2.ui.components.Header
import com.example.prototipoea2.ui.theme.BotonOscuro
import com.example.prototipoea2.ui.theme.FondoPantalla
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
    var idEditando by remember { mutableStateOf<Long?>(null) }
    var datosEdicion by remember { mutableStateOf(UsuarioEditarModel()) }
    var idEliminando by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = { Header("ADMINISTRADOR") },
        bottomBar = { Footer() }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FondoPantalla)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Gestión de trabajadores",
                style = MaterialTheme.typography.headlineMedium
            )

            Button(
                onClick = onNavigateToRegister,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text("Registrar trabajador", color = Color.White)
            }

            Button(
                onClick = { viewModel.cargarTrabajadores() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text("Ver trabajadores", color = Color.White)
            }

            Text(
                text = "Funciones Principales",
                style = MaterialTheme.typography.titleMedium
            )

            Button(
                onClick = onNavigateToPerfil,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text("Mi perfil", color = Color.White)
            }

            Button(
                onClick = onNavigateToGestionTrabajo,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text("Gestionar Trabajos", color = Color.White)
            }

            Button(
                onClick = onNavigateToHorario,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text("Registrar horario", color = Color.White)
            }

            Button(
                onClick = onNavigateToGastoAlmuerzo,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BotonOscuro)
            ) {
                Text("Gastos de Almuerzo", color = Color.White)
            }

            Button(
                onClick = onCerrarSesion,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
            ) {
                Text("Cerrar sesión", color = Color.White)
            }

            viewModel.errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error
                )
            }

            for (trabajador in viewModel.trabajadores) {
                Text("ID: ${trabajador.id}")
                Text("Nombre: ${trabajador.nombre} ${trabajador.apellidos}")
                Text("RUT: ${trabajador.rut}")
                Text("Teléfono: ${trabajador.telefono}")
                Text("Correo: ${trabajador.email}")
                Button(
                    onClick = {
                        onNavigateToDetalles(trabajador.id)
                    }
                ) {
                    Text("Detalles")
                }
                Button(
                    onClick = {
                        idEditando = trabajador.id
                        datosEdicion = UsuarioEditarModel(
                            telefono = trabajador.telefono,
                            nombre = trabajador.nombre,
                            apellidos = trabajador.apellidos,
                            email = trabajador.email
                        )
                    }
                ) {
                    Text("Editar")
                }

                if (idEditando == trabajador.id) {
                    Text("Editar trabajador")
                    OutlinedTextField(
                        value = datosEdicion.nombre,
                        onValueChange = {
                            datosEdicion = datosEdicion.copy(nombre = it)
                        },
                        label = { Text("Nombre") }
                    )
                    OutlinedTextField(
                        value = datosEdicion.apellidos,
                        onValueChange = {
                            datosEdicion = datosEdicion.copy(apellidos = it)
                        },
                        label = { Text("Apellidos") }
                    )
                    OutlinedTextField(
                        value = datosEdicion.telefono,
                        onValueChange = {
                            datosEdicion = datosEdicion.copy(telefono = it)
                        },
                        label = { Text("Teléfono") }
                    )
                    OutlinedTextField(
                        value = datosEdicion.email,
                        onValueChange = {
                            datosEdicion = datosEdicion.copy(email = it)
                        },
                        label = { Text("Correo electrónico") }
                    )
                    Button(
                        onClick = {
                            viewModel.editarTrabajador(
                                trabajador.id,
                                datosEdicion
                            ) {
                                idEditando = null
                            }
                        }
                    ) {
                        Text("Guardar cambios")
                    }
                    Button(
                        onClick = {
                            idEditando = null
                        }
                    ) {
                        Text("Cancelar")
                    }
                }

                Button(
                    onClick = {
                        idEliminando = trabajador.id
                    }
                ) {
                    Text("Eliminar")
                }

                if (idEliminando == trabajador.id) {
                    AlertDialog(
                        onDismissRequest = {
                            idEliminando = null
                        },
                        title = {
                            Text("Eliminar trabajador")
                        },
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
                                }
                            ) {
                                Text("Eliminar")
                            }
                        },
                        dismissButton = {
                            Button(
                                onClick = {
                                    idEliminando = null
                                }
                            ) {
                                Text("Cancelar")
                            }
                        }
                    )
                }
            }
        }
    }
}