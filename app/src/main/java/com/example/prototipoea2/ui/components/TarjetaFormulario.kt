package com.example.prototipoea2.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.prototipoea2.ui.theme.LocalColoresApp

@Composable
fun TarjetaFormulario(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colores = LocalColoresApp.current

    Card(
        colors = CardDefaults.cardColors(
            containerColor = colores.tarjeta,
            contentColor = colores.textoPrincipal
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            content()
        }
    }
}