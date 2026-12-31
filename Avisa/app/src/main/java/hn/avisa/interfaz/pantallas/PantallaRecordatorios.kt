package hn.avisa.interfaz.pantallas

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import hn.avisa.asistente.Apps
import hn.avisa.datos.Almacen
import hn.avisa.datos.Recordatorio
import hn.avisa.datos.Repeticion
import hn.avisa.recordatorios.Notificaciones
import hn.avisa.recordatorios.ProgramadorAlarmas
import hn.avisa.util.Formato
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset

@Composable
fun PantallaRecordatorios(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val recordatorios by Almacen.recordatorios.collectAsState()
    var creando by remember { mutableStateOf(false) }
    val pendientes = recordatorios.filter { !it.completado }
    val hechos = recordatorios.filter { it.completado }.sortedByDescending { it.momento }

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item { Text("Pendientes", style = MaterialTheme.typography.titleLarge) }
            if (pendientes.isEmpty()) {
                item {
                    Text(
                        "Nada pendiente. Toca + o dile a Avisa «recuérdame…».",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(pendientes, key = { it.id }) { r ->
                FilaRecordatorio(
                    r,
                    alMarcar = {
                        // Uno que se repite sólo se da por hecho esta vez; la serie sigue.
                        if (r.repeticion == Repeticion.NINGUNA) {
                            Almacen.guardar(r.copy(completado = true))
                            ProgramadorAlarmas.cancelar(context, r.id)
                        }
                        Notificaciones.cancelar(context, r.id)
                        Almacen.limpiarMensaje(r.id)
                    },
                    alEliminar = { eliminar(context, r) },
                )
            }
            if (hechos.isNotEmpty()) {
                item { Text("Hechos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 16.dp)) }
                items(hechos.take(20), key = { it.id }) { r ->
                    FilaRecordatorio(r, alMarcar = {
                        val reabierto = r.copy(completado = false, avisado = false)
                        Almacen.guardar(reabierto)
                        if (reabierto.momento > System.currentTimeMillis()) ProgramadorAlarmas.programar(context, reabierto)
                    }, alEliminar = { eliminar(context, r) })
                }
            }
        }
        FloatingActionButton(
            onClick = { creando = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) { Icon(Icons.Filled.Add, contentDescription = "Nuevo recordatorio") }
    }

    if (creando) {
        DialogoNuevoRecordatorio(
            alCerrar = { creando = false },
            alGuardar = { r ->
                Almacen.guardar(r)
                ProgramadorAlarmas.programar(context, r)
                Almacen.publicarMensaje("Nuevo recordatorio: «${r.titulo}» ${Formato.momentoAmigable(r.momento)}.")
                creando = false
            },
        )
    }
}

private fun eliminar(context: Context, r: Recordatorio) {
    ProgramadorAlarmas.cancelar(context, r.id)
    Notificaciones.cancelar(context, r.id)
    Almacen.eliminar(r.id)
    Almacen.limpiarMensaje(r.id)
}

@Composable
private fun FilaRecordatorio(r: Recordatorio, alMarcar: () -> Unit, alEliminar: () -> Unit) {
    val vencido = r.vencido()
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (vencido) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = alMarcar) {
                Icon(
                    if (r.completado) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = if (r.completado) "Marcar como pendiente" else "Marcar como hecho",
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    r.titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (r.completado) TextDecoration.LineThrough else null,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val detalle = buildString {
                        append(Formato.momentoAmigable(r.momento))
                        if (vencido) append(" · vencido")
                    }
                    Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (r.repeticion != Repeticion.NINGUNA) {
                        Icon(Icons.Filled.Repeat, contentDescription = "Se repite", modifier = Modifier.padding(start = 4.dp))
                        Text(
                            if (r.repeticion == Repeticion.DIARIA) "diario" else "semanal",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            IconButton(onClick = alEliminar) { Icon(Icons.Filled.Delete, contentDescription = "Eliminar") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoNuevoRecordatorio(alCerrar: () -> Unit, alGuardar: (Recordatorio) -> Unit) {
    val context = LocalContext.current
    var titulo by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(LocalDate.now()) }
    var hora by remember { mutableStateOf(LocalTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0)) }
    var repeticion by remember { mutableStateOf(Repeticion.NINGUNA) }
    var app by remember { mutableStateOf<String?>(null) }
    var eligiendoFecha by remember { mutableStateOf(false) }
    var eligiendoHora by remember { mutableStateOf(false) }
    var menuApps by remember { mutableStateOf(false) }
    val favoritas by Almacen.favoritas.collectAsState()
    val opcionesApps = remember(favoritas) { favoritas.mapNotNull { p -> Apps.nombre(context, p)?.let { p to it } }.sortedBy { it.second } }

    AlertDialog(
        onDismissRequest = alCerrar,
        title = { Text("Nuevo recordatorio") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(titulo, { titulo = it }, label = { Text("¿Qué te recuerdo?") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { eligiendoFecha = true }) {
                        Text(Formato.momentoAmigable(Formato.aMillis(fecha.atTime(hora))).substringBeforeLast(' '))
                    }
                    OutlinedButton(onClick = { eligiendoHora = true }) { Text("%02d:%02d".format(hora.hour, hora.minute)) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(Repeticion.NINGUNA to "Una vez", Repeticion.DIARIA to "Diario", Repeticion.SEMANAL to "Semanal").forEach { (valor, nombre) ->
                        FilterChip(selected = repeticion == valor, onClick = { repeticion = valor }, label = { Text(nombre) })
                    }
                }
                if (opcionesApps.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = menuApps, onExpandedChange = { menuApps = it }) {
                        OutlinedTextField(
                            value = opcionesApps.firstOrNull { it.first == app }?.second ?: "Ninguna",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("App para abrir desde el aviso") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuApps) },
                            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(expanded = menuApps, onDismissRequest = { menuApps = false }) {
                            DropdownMenuItem(text = { Text("Ninguna") }, onClick = { app = null; menuApps = false })
                            opcionesApps.forEach { (paquete, nombre) ->
                                DropdownMenuItem(text = { Text(nombre) }, onClick = { app = paquete; menuApps = false })
                            }
                        }
                    }
                } else {
                    Text(
                        "Marca apps con ★ en la pestaña Apps para poder abrirlas desde un aviso.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = titulo.isNotBlank(),
                onClick = {
                    var momento = LocalDateTime.of(fecha, hora)
                    if (repeticion != Repeticion.NINGUNA) {
                        while (!momento.isAfter(LocalDateTime.now())) {
                            momento = if (repeticion == Repeticion.DIARIA) momento.plusDays(1) else momento.plusWeeks(1)
                        }
                    }
                    alGuardar(
                        Recordatorio(
                            id = Almacen.nuevoId(),
                            titulo = titulo.trim(),
                            momento = Formato.aMillis(momento),
                            repeticion = repeticion,
                            appPaquete = app,
                        ),
                    )
                },
            ) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = alCerrar) { Text("Cancelar") } },
    )

    if (eligiendoFecha) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = fecha.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { eligiendoFecha = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { fecha = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    eligiendoFecha = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { eligiendoFecha = false }) { Text("Cancelar") } },
        ) { DatePicker(estado) }
    }

    if (eligiendoHora) {
        val estado = rememberTimePickerState(initialHour = hora.hour, initialMinute = hora.minute)
        AlertDialog(
            onDismissRequest = { eligiendoHora = false },
            confirmButton = {
                TextButton(onClick = {
                    hora = LocalTime.of(estado.hour, estado.minute)
                    eligiendoHora = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { eligiendoHora = false }) { Text("Cancelar") } },
            text = { TimePicker(estado) },
        )
    }
}
