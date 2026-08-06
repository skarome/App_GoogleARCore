package hn.copan.mayaar.interfaz.pantallas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import hn.copan.mayaar.R
import hn.copan.mayaar.datos.FiguraMaya
import hn.copan.mayaar.interfaz.componentes.IconoMarcador
import hn.copan.mayaar.interfaz.tema.OroMaya

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleFigura(
    figura: FiguraMaya,
    alVolver: () -> Unit,
    alAbrirRa: (FiguraMaya) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(figura.nombre, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = alVolver) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(20.dp, padding.calculateTopPadding() + 12.dp, 20.dp, 24.dp)
        ) {
            item {
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    IconoMarcador(figura, tamano = 72.dp)
                    Column(modifier = Modifier.padding(start = 16.dp)) {
                        Text(figura.descripcionCorta, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                Spacer(Modifier.height(20.dp))

                Text(stringResource(R.string.titulo_ficha_tecnica), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                FilaDato(stringResource(R.string.etiqueta_periodo), figura.periodo)
                FilaDato(stringResource(R.string.etiqueta_material), figura.material)
                FilaDato(stringResource(R.string.etiqueta_procedencia), figura.sitioOrigen)
                FilaDato(
                    stringResource(R.string.etiqueta_altura),
                    "${figura.alturaRealMetros} m (real) · ×${figura.factorEscalaAgrandado.toInt()} agrandado"
                )

                Spacer(Modifier.height(20.dp))
                HorizontalDivider()
                Spacer(Modifier.height(20.dp))

                Text(stringResource(R.string.titulo_historia), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(figura.historia, style = MaterialTheme.typography.bodyLarge)

                Spacer(Modifier.height(12.dp))
                val manejadorUri = LocalUriHandler.current
                Text(
                    text = stringResource(
                        R.string.formato_credito_foto,
                        figura.creditoFoto,
                        figura.licenciaFoto
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { manejadorUri.openUri(figura.urlFuenteFoto) }
                )

                Spacer(Modifier.height(28.dp))
                Button(
                    onClick = { alAbrirRa(figura) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = OroMaya)
                ) {
                    Icon(Icons.Filled.ViewInAr, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.boton_ver_ra))
                }
            }
        }
    }
}

@Composable
private fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(etiqueta, style = MaterialTheme.typography.labelLarge)
        Text(valor, style = MaterialTheme.typography.bodyMedium)
    }
}
