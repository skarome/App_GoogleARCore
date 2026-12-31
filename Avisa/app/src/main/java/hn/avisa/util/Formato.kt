package hn.avisa.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formato {
    private val ES = Locale.forLanguageTag("es")
    private val HORA = DateTimeFormatter.ofPattern("HH:mm", ES)
    private val DIA_CORTO = DateTimeFormatter.ofPattern("EEE d MMM", ES)
    private val FECHA_LARGA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ES)

    fun aLocal(millis: Long): LocalDateTime =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDateTime()

    fun aMillis(fecha: LocalDateTime): Long =
        fecha.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    fun hora(millis: Long): String = aLocal(millis).format(HORA)

    /** "hoy 08:00", "mañana 15:30", "lun 28 sep 09:00". */
    fun momentoAmigable(millis: Long, hoy: LocalDate = LocalDate.now()): String {
        val fecha = aLocal(millis)
        val dia = when (fecha.toLocalDate()) {
            hoy -> "hoy"
            hoy.plusDays(1) -> "mañana"
            hoy.minusDays(1) -> "ayer"
            else -> fecha.format(DIA_CORTO).replace(".", "")
        }
        return "$dia ${fecha.format(HORA)}"
    }

    /** "viernes 25 de septiembre" con mayúscula inicial. */
    fun fechaLarga(fecha: LocalDate = LocalDate.now()): String =
        fecha.format(FECHA_LARGA).replaceFirstChar { it.uppercaseChar() }
}
