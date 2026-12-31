package hn.avisa.interfaz.pantallas

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import hn.avisa.asistente.EjecutorAcciones
import hn.avisa.asistente.InterpreteComandos
import hn.avisa.datos.Almacen
import hn.avisa.util.Formato
import java.util.Locale

private val EJEMPLOS = listOf(
    "Recuérdame pagar la luz mañana a las 8",
    "¿Qué tengo pendiente?",
    "Abre WhatsApp",
    "Agenda una reunión el lunes a las 10",
    "Pon una alarma a las 6 de la mañana",
    "Recuérdame tomar agua todos los días a las 3",
)

@Composable
fun PantallaAsistente(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val conversacion by Almacen.conversacion.collectAsState()
    val mensaje by Almacen.mensaje.collectAsState()
    val leerEnVoz by Almacen.leerEnVoz.collectAsState()
    var orden by rememberSaveable { mutableStateOf("") }
    val ejecutor = remember { EjecutorAcciones(context) }

    var vozLista by remember { mutableStateOf(false) }
    val voz = remember {
        TextToSpeech(context.applicationContext) { estado -> vozLista = estado == TextToSpeech.SUCCESS }
    }
    LaunchedEffect(vozLista) {
        if (vozLista) voz.language = Locale.forLanguageTag("es")
    }
    DisposableEffect(Unit) { onDispose { voz.shutdown() } }

    fun procesar(texto: String, dictado: Boolean) {
        if (texto.isBlank()) return
        val respuesta = ejecutor.ejecutar(InterpreteComandos.interpretar(texto))
        Almacen.agregarIntercambio(texto.trim(), respuesta.texto)
        if (respuesta.publicar) Almacen.publicarMensaje(respuesta.texto)
        if (dictado && leerEnVoz && vozLista) {
            voz.speak(respuesta.texto.replace("•", ""), TextToSpeech.QUEUE_FLUSH, null, "respuesta")
        }
        orden = ""
    }

    val dictar = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            resultado.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.let { procesar(it, dictado = true) }
        }
    }

    val lista = rememberLazyListState()
    LaunchedEffect(conversacion.size) {
        if (conversacion.isNotEmpty()) lista.animateScrollToItem(conversacion.lastIndex + 1)
    }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(saludo(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.SemiBold)
                Text(Formato.fechaLarga(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { Almacen.cambiarLeerEnVoz(!leerEnVoz) }) {
                Icon(
                    if (leerEnVoz) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                    contentDescription = if (leerEnVoz) "Respuestas en voz alta" else "Respuestas en silencio",
                )
            }
        }

        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = lista, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                Card(
                    Modifier.fillMaxWidth().padding(top = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("En tu fondo de pantalla", style = MaterialTheme.typography.labelMedium)
                        Text(
                            mensaje?.texto ?: "Todo en orden. Sin avisos nuevos.",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
            items(conversacion) { intercambio ->
                Column(Modifier.fillMaxWidth()) {
                    Burbuja(intercambio.orden, propia = true)
                    Spacer(Modifier.padding(2.dp))
                    Burbuja(intercambio.respuesta, propia = false)
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
            items(EJEMPLOS) { ejemplo -> SuggestionChip(onClick = { orden = ejemplo }, label = { Text(ejemplo) }) }
        }

        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 12.dp)) {
            OutlinedTextField(
                value = orden,
                onValueChange = { orden = it },
                placeholder = { Text("Escribe una orden…") },
                modifier = Modifier.weight(1f),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { procesar(orden, dictado = false) }),
                trailingIcon = {
                    IconButton(onClick = { procesar(orden, dictado = false) }, enabled = orden.isNotBlank()) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar")
                    }
                },
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(onClick = {
                val idioma = Locale.getDefault().takeIf { it.language == "es" }?.toLanguageTag() ?: "es-419"
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE, idioma)
                    .putExtra(RecognizerIntent.EXTRA_PROMPT, "¿Qué necesitas?")
                try {
                    dictar.launch(intent)
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(context, "Este teléfono no tiene reconocimiento de voz", Toast.LENGTH_LONG).show()
                }
            }) {
                Icon(Icons.Filled.Mic, contentDescription = "Dictar orden")
            }
        }
    }
}

@Composable
private fun Burbuja(texto: String, propia: Boolean) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (propia) Arrangement.End else Arrangement.Start) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (propia) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Text(texto, Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun saludo(): String = when (java.time.LocalTime.now().hour) {
    in 5..11 -> "Buenos días"
    in 12..18 -> "Buenas tardes"
    else -> "Buenas noches"
}
