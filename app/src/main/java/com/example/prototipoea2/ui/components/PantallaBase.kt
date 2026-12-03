package com.example.prototipoea2.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.prototipoea2.ui.theme.LocalColoresApp

@Composable
fun PantallaBase(
    tituloHeader: String,
    scrollable: Boolean = true,
    horizontalAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colores = LocalColoresApp.current

    Scaffold(
        containerColor = colores.fondoPantalla,
        topBar = { Header(tituloHeader) },
        bottomBar = { Footer() }
    ) { innerPadding ->
        val modifierBase = Modifier
            .fillMaxSize()
            .background(colores.fondoPantalla)
            .padding(innerPadding)
            .then(
                if (scrollable) Modifier.verticalScroll(rememberScrollState())
                else Modifier
            )
            .padding(16.dp)

        Column(
            modifier = modifierBase,
            horizontalAlignment = horizontalAlignment,
            verticalArrangement = verticalArrangement,
            content = content
        )
    }
}