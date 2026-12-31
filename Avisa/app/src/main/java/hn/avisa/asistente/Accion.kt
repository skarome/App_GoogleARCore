package hn.avisa.asistente

import hn.avisa.datos.Repeticion
import java.time.LocalDateTime

/** Lo que Avisa entendió de una orden escrita o dictada. */
sealed interface Accion {
    /** [momento] es null cuando no dije para cuándo. */
    data class CrearRecordatorio(
        val titulo: String,
        val momento: LocalDateTime?,
        val repeticion: Repeticion,
    ) : Accion

    data class PonerAlarma(val hora: Int, val minuto: Int, val etiqueta: String) : Accion
    data class AbrirApp(val nombre: String) : Accion

    /** [destino] es un número de teléfono o el nombre de un contacto. */
    data class Llamar(val destino: String) : Accion

    /** Sin [numero], WhatsApp deja elegir el contacto ([contacto] es sólo una pista). */
    data class EnviarWhatsApp(val numero: String?, val contacto: String?, val mensaje: String) : Accion
    data class EnviarCorreo(val destinatario: String?, val asunto: String, val cuerpo: String) : Accion
    data class CrearEvento(val titulo: String, val inicio: LocalDateTime?) : Accion
    data class Navegar(val destino: String) : Accion
    data class BuscarWeb(val consulta: String) : Accion
    data object ListarPendientes : Accion
    data class NoEntendido(val texto: String, val pista: String? = null) : Accion
}
