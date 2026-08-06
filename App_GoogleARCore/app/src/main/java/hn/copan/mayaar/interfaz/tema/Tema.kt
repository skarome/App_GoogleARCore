package hn.copan.mayaar.interfaz.tema

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaColorMaya = darkColorScheme(
    primary = OroMaya,
    onPrimary = TextoTinta,
    secondary = Terracota,
    onSecondary = Color.White,
    tertiary = JadeClaro,
    background = JadeOscuro,
    onBackground = FondoPiedra,
    surface = JadeOscuro,
    onSurface = FondoPiedra,
    surfaceVariant = JadeClaro,
    onSurfaceVariant = FondoPiedra
)

@Composable
fun TemaMayaAr(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaColorMaya,
        typography = TipografiaMaya,
        content = contenido
    )
}
