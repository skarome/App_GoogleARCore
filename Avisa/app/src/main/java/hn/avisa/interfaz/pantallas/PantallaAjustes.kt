package hn.avisa.interfaz.pantallas

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import hn.avisa.datos.Almacen
import hn.avisa.fondo.Fondo
import hn.avisa.notificaciones.EscuchaNotificaciones
import hn.avisa.recordatorios.Notificaciones
import hn.avisa.recordatorios.ProgramadorAlarmas
import kotlinx.coroutines.launch

/** Permisos y fondo de pantalla. Todo lo que Avisa necesita se activa desde aquí. */
@Composable
fun PantallaAjustes(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val alcance = rememberCoroutineScope()
    // Al volver de la pantalla de ajustes del sistema, se vuelven a leer los estados.
    var refresco by remember { mutableIntStateOf(0) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { refresco++ }

    val pedirNotificaciones = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { refresco++ }
    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            alcance.launch {
                val ok = Fondo.guardarFoto(context, uri)
                Toast.makeText(context, if (ok) "Foto de fondo actualizada" else "No pude usar esa foto", Toast.LENGTH_SHORT).show()
                refresco++
            }
        }
    }

    val estado = remember(refresco) {
        Estado(
            fondo = Fondo.estaActivo(context),
            notificaciones = Notificaciones.permitidas(context),
            exactas = ProgramadorAlarmas.puedeUsarExactas(context),
            lectorNotificaciones = EscuchaNotificaciones.tieneAcceso(context),
            hayFoto = Almacen.archivoFondo(context).exists(),
        )
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Ajustes", style = MaterialTheme.typography.titleLarge)

        Tarjeta(
            titulo = "Fondo de pantalla de Avisa",
            descripcion = "Muestra la hora, lo último que te dijo Avisa, tus próximos pendientes y los mensajes sin leer, " +
                "en la pantalla de inicio y de bloqueo.",
            listo = estado.fondo,
        ) {
            Button(onClick = {
                abrir(context, Fondo.intentActivar(context)) || abrir(context, Fondo.intentSelectorGeneral())
            }) { Text(if (estado.fondo) "Volver a aplicar" else "Poner como fondo") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text(if (estado.hayFoto) "Cambiar foto" else "Usar una foto mía") }
                if (estado.hayFoto) {
                    OutlinedButton(onClick = { Fondo.quitarFoto(context); refresco++ }) { Text("Quitar foto") }
                }
            }
        }

        Tarjeta(
            titulo = "Notificaciones",
            descripcion = "Para avisarte de cada recordatorio con botones de «Hecho» y «Posponer».",
            listo = estado.notificaciones,
        ) {
            if (!estado.notificaciones) {
                Button(onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pedirNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        abrir(context, Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                    }
                }) { Text("Permitir") }
            }
        }

        Tarjeta(
            titulo = "Alarmas a la hora exacta",
            descripcion = "Sin este permiso Android puede atrasar los recordatorios unos minutos para ahorrar batería.",
            listo = estado.exactas,
        ) {
            if (!estado.exactas && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Button(onClick = {
                    abrir(context, Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                }) { Text("Permitir") }
            }
        }

        Tarjeta(
            titulo = "Leer notificaciones de otras apps",
            descripcion = "Opcional. Cuenta los mensajes sin leer de WhatsApp, Gmail, Teams, etc. para mostrarlos en el fondo. " +
                "El contenido de los mensajes no se guarda ni sale del teléfono.",
            listo = estado.lectorNotificaciones,
        ) {
            Button(onClick = { abrir(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }) {
                Text(if (estado.lectorNotificaciones) "Revisar acceso" else "Dar acceso")
            }
        }

        Tarjeta(
            titulo = "Ahorro de batería",
            descripcion = "Algunas marcas (Xiaomi, Realme, Samsung…) cierran apps en segundo plano. Si un recordatorio no suena, " +
                "pon esta app como «Sin restricciones» en el uso de batería.",
            listo = null,
        ) {
            OutlinedButton(onClick = { abrir(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }) {
                Text("Abrir ajustes de batería")
            }
        }
    }
}

private data class Estado(
    val fondo: Boolean,
    val notificaciones: Boolean,
    val exactas: Boolean,
    val lectorNotificaciones: Boolean,
    val hayFoto: Boolean,
)

@Composable
private fun Tarjeta(titulo: String, descripcion: String, listo: Boolean?, acciones: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (listo != null) {
                    Icon(
                        if (listo) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                        contentDescription = if (listo) "Activo" else "Falta activar",
                        tint = if (listo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    )
                }
            }
            Text(descripcion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            acciones()
        }
    }
}

private fun abrir(context: Context, intent: Intent): Boolean = try {
    context.startActivity(intent)
    true
} catch (_: ActivityNotFoundException) {
    false
}
