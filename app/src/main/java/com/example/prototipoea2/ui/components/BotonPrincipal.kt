package com.example.prototipoea2.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.prototipoea2.ui.theme.LocalColoresApp

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    secundario: Boolean = false
) {
    val colores = LocalColoresApp.current
    val fondo = if (secundario) Color.Gray else colores.boton
    val textoColor = if (secundario) Color.White else colores.textoBoton

    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = fondo,
            contentColor = textoColor
        )
    ) {
        Text(text = texto, color = textoColor)
    }
}