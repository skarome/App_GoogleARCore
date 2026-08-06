package hn.copan.mayaar.interfaz.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import hn.copan.mayaar.R
import hn.copan.mayaar.datos.FiguraMaya
import hn.copan.mayaar.datos.RepositorioFigurasMaya
import hn.copan.mayaar.interfaz.componentes.TarjetaFigura

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListaFiguras(alHacerClicFigura: (FiguraMaya) -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_lista)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, padding.calculateTopPadding() + 8.dp, 16.dp, 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(RepositorioFigurasMaya.figuras) { figura ->
                TarjetaFigura(figura = figura, alHacerClic = { alHacerClicFigura(figura) })
            }
        }
    }
}
