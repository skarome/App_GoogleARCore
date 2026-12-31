package hn.avisa.asistente

import hn.avisa.datos.Repeticion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class InterpreteComandosTest {

    // Viernes 25 de septiembre de 2026, 10:00 a. m.
    private val ahora = LocalDateTime.of(2026, 9, 25, 10, 0)

    private fun interpretar(texto: String) = InterpreteComandos.interpretar(texto, ahora)

    @Test
    fun recordatorioManianaConPeriodo() {
        assertEquals(
            Accion.CrearRecordatorio("Pagar la luz", LocalDateTime.of(2026, 9, 26, 8, 0), Repeticion.NINGUNA),
            interpretar("Recuérdame pagar la luz mañana a las 8 de la mañana"),
        )
    }

    @Test
    fun recordatorioRelativo() {
        assertEquals(
            Accion.CrearRecordatorio("Llamar a Juan", LocalDateTime.of(2026, 9, 25, 10, 20), Repeticion.NINGUNA),
            interpretar("recuérdame llamar a Juan en 20 minutos"),
        )
        assertEquals(
            Accion.CrearRecordatorio("Revisar el correo", LocalDateTime.of(2026, 9, 25, 10, 30), Repeticion.NINGUNA),
            interpretar("recuérdame revisar el correo en media hora"),
        )
    }

    @Test
    fun recordatorioDiario() {
        assertEquals(
            Accion.CrearRecordatorio("Tomar la pastilla", LocalDateTime.of(2026, 9, 25, 21, 0), Repeticion.DIARIA),
            interpretar("Recuérdame tomar la pastilla todos los días a las 9 pm"),
        )
    }

    @Test
    fun recordatorioSemanal() {
        assertEquals(
            Accion.CrearRecordatorio("Pagar la renta", LocalDateTime.of(2026, 9, 28, 7, 0), Repeticion.SEMANAL),
            interpretar("Recuérdame pagar la renta cada lunes a las 7 am"),
        )
    }

    @Test
    fun horaAmbiguaDeLaTarde() {
        assertEquals(
            Accion.CrearRecordatorio("Reunión con contabilidad", LocalDateTime.of(2026, 9, 28, 15, 0), Repeticion.NINGUNA),
            interpretar("recuérdame la reunión con contabilidad el lunes a las 3"),
        )
    }

    @Test
    fun horaYaPasadaSeMueveALaNoche() {
        assertEquals(
            Accion.CrearRecordatorio("Tengo que enviar el reporte", LocalDateTime.of(2026, 9, 25, 20, 0), Repeticion.NINGUNA),
            interpretar("avísame a las 8 que tengo que enviar el reporte"),
        )
    }

    @Test
    fun recordatorioSinFecha() {
        assertEquals(
            Accion.CrearRecordatorio("Comprar tóner", null, Repeticion.NINGUNA),
            interpretar("Recuérdame comprar tóner"),
        )
    }

    @Test
    fun fechaNumerica() {
        assertEquals(
            Accion.CrearRecordatorio("Declaración de impuestos", LocalDateTime.of(2026, 10, 15, 9, 0), Repeticion.NINGUNA),
            interpretar("recuérdame la declaración de impuestos el 15/10"),
        )
    }

    @Test
    fun alarmas() {
        assertEquals(Accion.PonerAlarma(5, 0, ""), interpretar("Despiértame a las 5 de la mañana"))
        assertEquals(Accion.PonerAlarma(6, 30, ""), interpretar("pon una alarma para mañana a las 6:30 am"))
        assertTrue(interpretar("pon una alarma") is Accion.NoEntendido)
    }

    @Test
    fun abrirApps() {
        assertEquals(Accion.AbrirApp("WhatsApp"), interpretar("Abre WhatsApp"))
        assertEquals(Accion.AbrirApp("Excel"), interpretar("por favor abre la app de Excel"))
    }

    @Test
    fun whatsapp() {
        assertEquals(
            Accion.EnviarWhatsApp("50499887766", null, "ya voy en camino"),
            interpretar("manda un whatsapp al +504 9988-7766 diciendo ya voy en camino"),
        )
        assertEquals(
            Accion.EnviarWhatsApp(null, "mamá", "que llego tarde"),
            interpretar("mándale un mensaje a mamá diciendo que llego tarde"),
        )
    }

    @Test
    fun correo() {
        assertEquals(
            Accion.EnviarCorreo("jefe@empresa.com", "Informe semanal", "adjunto el informe"),
            interpretar("envía un correo a jefe@empresa.com asunto Informe semanal diciendo adjunto el informe"),
        )
    }

    @Test
    fun llamar() {
        assertEquals(Accion.Llamar("9988-7766"), interpretar("llama al 9988-7766"))
    }

    @Test
    fun evento() {
        assertEquals(
            Accion.CrearEvento("Reunión con el equipo", LocalDateTime.of(2026, 10, 3, 10, 0)),
            interpretar("agenda una reunión con el equipo el 3 de octubre a las 10"),
        )
    }

    @Test
    fun otrasOrdenes() {
        assertEquals(Accion.ListarPendientes, interpretar("¿Qué tengo pendiente?"))
        assertEquals(Accion.ListarPendientes, interpretar("que tengo que hacer hoy"))
        assertEquals(Accion.BuscarWeb("tipo de cambio del dólar"), interpretar("busca el tipo de cambio del dólar"))
        assertEquals(Accion.Navegar("municipalidad"), interpretar("cómo llego a la municipalidad"))
        assertTrue(interpretar("hola") is Accion.NoEntendido)
    }
}
