package hn.avisa.asistente

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.AlarmClock
import android.provider.CalendarContract
import hn.avisa.datos.Almacen
import hn.avisa.datos.Recordatorio
import hn.avisa.datos.Repeticion
import hn.avisa.recordatorios.ProgramadorAlarmas
import hn.avisa.util.Formato

/**
 * Lleva a cabo una [Accion] usando las apps del teléfono (WhatsApp, Gmail,
 * Calendario, Reloj, Maps…) mediante intents, y devuelve lo que Avisa
 * responde. [Respuesta.publicar] indica si la respuesta va al fondo de pantalla.
 */
class EjecutorAcciones(private val context: Context) {

    data class Respuesta(val texto: String, val publicar: Boolean = true)

    fun ejecutar(accion: Accion): Respuesta = when (accion) {
        is Accion.CrearRecordatorio -> crearRecordatorio(accion)
        is Accion.PonerAlarma -> ponerAlarma(accion)
        is Accion.AbrirApp -> abrirApp(accion.nombre)
        is Accion.Llamar -> llamar(accion.destino)
        is Accion.EnviarWhatsApp -> whatsapp(accion)
        is Accion.EnviarCorreo -> correo(accion)
        is Accion.CrearEvento -> evento(accion)
        is Accion.Navegar -> abrir(
            Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + Uri.encode(accion.destino))),
            "Abriendo la ruta hacia ${accion.destino}.",
            respaldo = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(accion.destino))),
        )
        is Accion.BuscarWeb -> abrir(
            Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + Uri.encode(accion.consulta))),
            "Buscando «${accion.consulta}».",
            publicar = false,
        )
        Accion.ListarPendientes -> listarPendientes()
        is Accion.NoEntendido -> Respuesta(accion.pista ?: AYUDA, publicar = false)
    }

    private fun crearRecordatorio(a: Accion.CrearRecordatorio): Respuesta {
        val momento = a.momento
            ?: return Respuesta("¿Para cuándo te recuerdo «${a.titulo}»? Por ejemplo: «mañana a las 9» o «en 30 minutos».", publicar = false)
        val r = Recordatorio(
            id = Almacen.nuevoId(),
            titulo = a.titulo,
            momento = Formato.aMillis(momento),
            repeticion = a.repeticion,
        )
        Almacen.guardar(r)
        ProgramadorAlarmas.programar(context, r)
        val cuando = Formato.momentoAmigable(r.momento)
        val repite = when (a.repeticion) {
            Repeticion.DIARIA -> " y todos los días a esa hora"
            Repeticion.SEMANAL -> " y cada semana"
            Repeticion.NINGUNA -> ""
        }
        return Respuesta("Listo: te recordaré «${r.titulo}» $cuando$repite.")
    }

    private fun ponerAlarma(a: Accion.PonerAlarma): Respuesta {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, a.hora)
            .putExtra(AlarmClock.EXTRA_MINUTES, a.minuto)
            .putExtra(AlarmClock.EXTRA_SKIP_UI, false)
        if (a.etiqueta.isNotEmpty()) intent.putExtra(AlarmClock.EXTRA_MESSAGE, a.etiqueta)
        return abrir(intent, "Alarma lista para las %02d:%02d.".format(a.hora, a.minuto))
    }

    private fun abrirApp(nombre: String): Respuesta {
        val paquete = Apps.buscar(context, nombre)
            ?: return Respuesta("No encontré la app «$nombre» en este teléfono.", publicar = false)
        val intent = context.packageManager.getLaunchIntentForPackage(paquete)
            ?: return Respuesta("No puedo abrir «$nombre».", publicar = false)
        return abrir(intent, "Abriendo ${Apps.nombre(context, paquete) ?: nombre}.", publicar = false)
    }

    private fun llamar(destino: String): Respuesta {
        val digitos = destino.filter { it.isDigit() || it == '+' }
        return if (digitos.count { it.isDigit() } >= 3) {
            // ACTION_DIAL abre el marcador con el número; no llama sin que yo toque el botón.
            abrir(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digitos")), "Marcando $destino.", publicar = false)
        } else {
            abrir(
                Intent(Intent.ACTION_DIAL),
                "Abrí el marcador: busca a $destino en tus contactos.",
                publicar = false,
            )
        }
    }

    private fun whatsapp(a: Accion.EnviarWhatsApp): Respuesta {
        val url = buildString {
            append("https://wa.me/")
            a.numero?.let(::append)
            if (a.mensaje.isNotEmpty()) append("?text=").append(Uri.encode(a.mensaje))
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        val texto = when {
            a.numero != null -> "Mensaje listo en WhatsApp; sólo toca enviar."
            a.contacto != null -> "Elige a ${a.contacto} en WhatsApp y toca enviar."
            else -> "Elige el contacto en WhatsApp y toca enviar."
        }
        return abrir(intent, texto, publicar = false)
    }

    private fun correo(a: Accion.EnviarCorreo): Respuesta {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + (a.destinatario ?: "")))
        if (a.destinatario != null) intent.putExtra(Intent.EXTRA_EMAIL, arrayOf(a.destinatario))
        if (a.asunto.isNotEmpty()) intent.putExtra(Intent.EXTRA_SUBJECT, a.asunto)
        if (a.cuerpo.isNotEmpty()) intent.putExtra(Intent.EXTRA_TEXT, a.cuerpo)
        return abrir(intent, "Correo redactado${a.destinatario?.let { " para $it" } ?: ""}; revísalo y envíalo.", publicar = false)
    }

    private fun evento(a: Accion.CrearEvento): Respuesta {
        val intent = Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI)
            .putExtra(CalendarContract.Events.TITLE, a.titulo)
        a.inicio?.let {
            val inicio = Formato.aMillis(it)
            intent.putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, inicio)
                .putExtra(CalendarContract.EXTRA_EVENT_END_TIME, inicio + 60 * 60_000L)
        }
        val cuando = a.inicio?.let { " para " + Formato.momentoAmigable(Formato.aMillis(it)) }.orEmpty()
        return abrir(intent, "Evento «${a.titulo}»$cuando listo en tu calendario; toca guardar.")
    }

    private fun listarPendientes(): Respuesta {
        val pendientes = Almacen.recordatorios.value.filter { !it.completado }
        if (pendientes.isEmpty()) return Respuesta("No tienes pendientes. ¡Todo en orden!")
        val ahora = System.currentTimeMillis()
        val lista = pendientes.take(5).joinToString("\n") { r ->
            val marca = if (r.vencido(ahora)) "⚠️" else "•"
            "$marca ${r.titulo} — ${Formato.momentoAmigable(r.momento)}"
        }
        val extra = if (pendientes.size > 5) "\n…y ${pendientes.size - 5} más." else ""
        val titulo = if (pendientes.size == 1) "Tienes 1 pendiente:" else "Tienes ${pendientes.size} pendientes:"
        return Respuesta("$titulo\n$lista$extra")
    }

    private fun abrir(intent: Intent, texto: String, publicar: Boolean = true, respaldo: Intent? = null): Respuesta {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            Respuesta(texto, publicar)
        } catch (_: ActivityNotFoundException) {
            if (respaldo != null) abrir(respaldo, texto, publicar) else Respuesta("No hay ninguna app para eso en este teléfono.", false)
        } catch (_: SecurityException) {
            Respuesta("Android no me dejó abrir esa app.", false)
        }
    }

    companion object {
        const val AYUDA = "No te entendí. Prueba con:\n" +
            "• «Recuérdame pagar la luz mañana a las 8»\n" +
            "• «Abre WhatsApp»\n" +
            "• «Manda un WhatsApp al 99887766 diciendo ya voy»\n" +
            "• «Agenda una reunión el lunes a las 10»\n" +
            "• «Pon una alarma a las 6 de la mañana»\n" +
            "• «¿Qué tengo pendiente?»"
    }
}
