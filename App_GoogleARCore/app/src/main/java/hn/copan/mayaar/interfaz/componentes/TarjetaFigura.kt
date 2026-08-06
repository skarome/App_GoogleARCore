package hn.copan.mayaar.interfaz.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import hn.copan.mayaar.datos.FiguraMaya
import hn.copan.mayaar.datos.FormaMarcador

@Composable
fun TarjetaFigura(figura: FiguraMaya, alHacerClic: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = alHacerClic),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconoMarcador(figura)
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(text = figura.nombre, style = MaterialTheme.typography.titleMedium)
                Text(text = figura.periodo, style = MaterialTheme.typography.bodyMedium)
                Text(text = figura.descripcionCorta, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun IconoMarcador(figura: FiguraMaya, tamano: androidx.compose.ui.unit.Dp = 56.dp) {
    val icono = when (figura.formaMarcador) {
        FormaMarcador.ESTELA -> Icons.Filled.ViewInAr
        FormaMarcador.CABEZA -> Icons.Filled.Face
        FormaMarcador.ALTAR -> Icons.Filled.AccountBalance
        FormaMarcador.FIGURA_SENTADA -> Icons.Filled.SelfImprovement
    }
    val color = try {
        Color(android.graphics.Color.parseColor(figura.colorMarcadorHex))
    } catch (e: IllegalArgumentException) {
        MaterialTheme.colorScheme.primary
    }
    Column(
        modifier = Modifier
            .size(tamano)
            .background(color, CircleShape),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = icono, contentDescription = null, tint = Color.White)
    }
}
