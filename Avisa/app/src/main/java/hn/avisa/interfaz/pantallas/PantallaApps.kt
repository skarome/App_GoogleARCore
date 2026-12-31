package hn.avisa.interfaz.pantallas

import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import hn.avisa.asistente.Apps
import hn.avisa.asistente.InterpreteComandos
import hn.avisa.datos.Almacen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class FilaApp(val paquete: String, val nombre: String, val icono: ImageBitmap)

/** Lanzador propio: mis apps de trabajo marcadas con ★ arriba y el resto abajo, con buscador. */
@Composable
fun PantallaApps(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val favoritas by Almacen.favoritas.collectAsState()
    var filtro by remember { mutableStateOf("") }
    val apps by produceState<List<FilaApp>?>(null) {
        value = withContext(Dispatchers.IO) {
            Apps.instaladas(context).map { FilaApp(it.paquete, it.nombre, it.icono.toBitmap(96, 96).asImageBitmap()) }
        }
    }

    val lista = apps
    if (lista == null) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    val buscado = InterpreteComandos.normalizar(filtro.trim())
    val visibles = lista.filter { buscado.isEmpty() || InterpreteComandos.normalizar(it.nombre).contains(buscado) }
    val destacadas = lista.filter { it.paquete in favoritas }

    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        item { Text("Mis apps de trabajo", style = MaterialTheme.typography.titleLarge) }
        item {
            if (destacadas.isEmpty()) {
                Text(
                    "Marca con ★ las apps que usas para trabajar y aparecerán aquí.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                    items(destacadas, key = { it.paquete }) { app ->
                        Column(
                            Modifier.width(72.dp).clickable { abrir(context, app.paquete) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(app.icono, contentDescription = null, modifier = Modifier.size(52.dp))
                            Text(
                                app.nombre,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
        item {
            OutlinedTextField(
                value = filtro,
                onValueChange = { filtro = it },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                placeholder = { Text("Buscar app") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            )
        }
        items(visibles, key = { it.paquete }) { app ->
            Row(
                Modifier.fillMaxWidth().clickable { abrir(context, app.paquete) }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(app.icono, contentDescription = null, modifier = Modifier.size(40.dp))
                Text(app.nombre, Modifier.weight(1f).padding(horizontal = 12.dp))
                val esFavorita = app.paquete in favoritas
                IconButton(onClick = { Almacen.alternarFavorita(app.paquete) }) {
                    Icon(
                        if (esFavorita) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        contentDescription = if (esFavorita) "Quitar de mis apps" else "Agregar a mis apps",
                        tint = if (esFavorita) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private fun abrir(context: Context, paquete: String) {
    context.packageManager.getLaunchIntentForPackage(paquete)?.let(context::startActivity)
}
