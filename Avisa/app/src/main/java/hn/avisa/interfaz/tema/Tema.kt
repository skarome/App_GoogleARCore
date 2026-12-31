package hn.avisa.interfaz.tema

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val Indigo = Color(0xFF1E3A8A)
private val IndigoClaro = Color(0xFFB4C5FF)
private val Verde = Color(0xFF0F766E)
private val VerdeClaro = Color(0xFF7DD3C0)
private val Naranja = Color(0xFFC2410C)

private val EsquemaClaro = lightColorScheme(primary = Indigo, secondary = Verde, tertiary = Naranja)
private val EsquemaOscuro = darkColorScheme(primary = IndigoClaro, secondary = VerdeClaro, tertiary = Color(0xFFFFB59A))

/** Usa los colores del fondo del teléfono (Material You) en Android 12+. */
@Composable
fun TemaAvisa(contenido: @Composable () -> Unit) {
    val oscuro = isSystemInDarkTheme()
    val esquema = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (oscuro) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        oscuro -> EsquemaOscuro
        else -> EsquemaClaro
    }
    MaterialTheme(colorScheme = esquema, content = contenido)
}
