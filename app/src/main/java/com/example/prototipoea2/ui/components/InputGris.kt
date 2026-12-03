package com.example.prototipoea2.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.prototipoea2.ui.theme.LocalColoresApp

@Composable
fun InputGris(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    supportingText: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    singleLine: Boolean = true,
    minLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val colores = LocalColoresApp.current

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = isError,
        supportingText = supportingText,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = keyboardOptions,
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colores.fondoInput,
            unfocusedContainerColor = colores.fondoInput,
            disabledContainerColor = colores.fondoInput,
            errorContainerColor = colores.fondoInput,
            focusedTextColor = colores.textoPrincipal,
            unfocusedTextColor = colores.textoPrincipal,
            disabledTextColor = colores.textoSecundario,
            focusedPlaceholderColor = colores.textoSecundario,
            unfocusedPlaceholderColor = colores.textoSecundario,
            focusedLabelColor = colores.textoPrincipal,
            unfocusedLabelColor = colores.textoSecundario,
            cursorColor = colores.textoPrincipal,
            focusedBorderColor = colores.boton,
            unfocusedBorderColor = colores.textoSecundario.copy(alpha = 0.4f)
        ),
        modifier = modifier.fillMaxWidth()
    )
}