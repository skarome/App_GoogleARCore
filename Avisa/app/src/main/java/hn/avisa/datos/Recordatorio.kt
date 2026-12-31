package hn.avisa.datos

import java.time.Instant
import java.time.ZoneId

enum class Repeticion { NINGUNA, DIARIA, SEMANAL }

/**
 * Un recordatorio programado con AlarmManager.
 *
 * @param momento hora del próximo aviso, en milisegundos epoch.
 * @param appPaquete app que se ofrece abrir desde la notificación (opcional).
 * @param avisado true cuando ya se mostró el aviso de un recordatorio único;
 *   evita volver a sonar recordatorios vencidos cada vez que se reinicia el teléfono.
 */
data class Recordatorio(
    val id: Int,
    val titulo: String,
    val momento: Long,
    val repeticion: Repeticion = Repeticion.NINGUNA,
    val appPaquete: String? = null,
    val completado: Boolean = false,
    val avisado: Boolean = false,
) {
    fun vencido(ahora: Long = System.currentTimeMillis()): Boolean =
        !completado && repeticion == Repeticion.NINGUNA && momento <= ahora

    /** Siguiente momento estrictamente posterior a [desde], o null si no se repite. */
    fun siguienteOcurrencia(desde: Long): Long? {
        if (repeticion == Repeticion.NINGUNA) return null
        val zona = ZoneId.systemDefault()
        var fecha = Instant.ofEpochMilli(momento).atZone(zona)
        while (!fecha.toInstant().isAfter(Instant.ofEpochMilli(desde))) {
            fecha = when (repeticion) {
                Repeticion.DIARIA -> fecha.plusDays(1)
                Repeticion.SEMANAL -> fecha.plusWeeks(1)
                Repeticion.NINGUNA -> return null
            }
        }
        return fecha.toInstant().toEpochMilli()
    }
}

/** Lo último que Avisa me dijo; es lo que se muestra en el fondo de pantalla. */
data class MensajeAsistente(
    val texto: String,
    val momento: Long,
    val recordatorioId: Int? = null,
)

/** Conteo de notificaciones sin leer de otra app (WhatsApp, Gmail, …). */
data class ResumenNotificacion(val app: String, val cantidad: Int)

/** Una orden que di y lo que respondió Avisa. */
data class Intercambio(val orden: String, val respuesta: String)
