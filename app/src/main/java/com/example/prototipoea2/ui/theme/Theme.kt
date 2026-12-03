package com.example.prototipoea2.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class ColoresApp(
    val fondoPantalla: Color,
    val tarjeta: Color,
    val boton: Color,
    val textoBoton: Color,
    val fondoInput: Color,
    val textoPrincipal: Color,
    val textoSecundario: Color,
    val azulFondo: Color,
    val azulTexto: Color,
    val verdeFondo: Color,
    val verdeTexto: Color,
    val naranjaFondo: Color,
    val naranjaTexto: Color,
    val moradoFondo: Color,
    val moradoTexto: Color
)

private val ColoresClaroApp = ColoresApp(
    fondoPantalla = FondoPantallaClaro,
    tarjeta = BlancoTarjetaClaro,
    boton = BotonOscuroClaro,
    textoBoton = Color.White,
    fondoInput = FondoInputClaro,
    textoPrincipal = TextoPrincipalClaro,
    textoSecundario = TextoSecundarioClaro,
    azulFondo = AzulPastelFondoClaro,
    azulTexto = AzulPastelTextoClaro,
    verdeFondo = VerdePastelFondoClaro,
    verdeTexto = VerdePastelTextoClaro,
    naranjaFondo = NaranjaPastelFondoClaro,
    naranjaTexto = NaranjaPastelTextoClaro,
    moradoFondo = MoradoPastelFondoClaro,
    moradoTexto = MoradoPastelTextoClaro
)

private val ColoresOscuroApp = ColoresApp(
    fondoPantalla = FondoPantallaOscuro,
    tarjeta = BlancoTarjetaOscuro,
    boton = BotonClaroEnOscuro,
    textoBoton = Color(0xFF13111C),
    fondoInput = FondoInputOscuro,
    textoPrincipal = TextoPrincipalOscuro,
    textoSecundario = TextoSecundarioOscuro,
    azulFondo = AzulPastelFondoOscuro,
    azulTexto = AzulPastelTextoOscuro,
    verdeFondo = VerdePastelFondoOscuro,
    verdeTexto = VerdePastelTextoOscuro,
    naranjaFondo = NaranjaPastelFondoOscuro,
    naranjaTexto = NaranjaPastelTextoOscuro,
    moradoFondo = MoradoPastelFondoOscuro,
    moradoTexto = MoradoPastelTextoOscuro
)

val LocalColoresApp = staticCompositionLocalOf { ColoresClaroApp }

private val DarkColorScheme = darkColorScheme(
    primary = BotonClaroEnOscuro,
    onPrimary = Color(0xFF13111C),
    secondary = AzulPastelTextoOscuro,
    onSecondary = Color(0xFF121118),
    tertiary = VerdePastelTextoOscuro,
    onTertiary = Color(0xFF121118),
    background = FondoPantallaOscuro,
    onBackground = TextoPrincipalOscuro,
    surface = BlancoTarjetaOscuro,
    onSurface = TextoPrincipalOscuro,
    surfaceVariant = FondoInputOscuro,
    onSurfaceVariant = TextoSecundarioOscuro
)

private val LightColorScheme = lightColorScheme(
    primary = BotonOscuroClaro,
    onPrimary = Color.White,
    secondary = AzulPastelTextoClaro,
    onSecondary = Color.White,
    tertiary = VerdePastelTextoClaro,
    onTertiary = Color.White,
    background = FondoPantallaClaro,
    onBackground = TextoPrincipalClaro,
    surface = BlancoTarjetaClaro,
    onSurface = TextoPrincipalClaro,
    surfaceVariant = FondoInputClaro,
    onSurfaceVariant = TextoSecundarioClaro
)

@Composable
fun PrototipoEA2Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val coloresApp = if (darkTheme) ColoresOscuroApp else ColoresClaroApp

    androidx.compose.runtime.CompositionLocalProvider(
        LocalColoresApp provides coloresApp
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}