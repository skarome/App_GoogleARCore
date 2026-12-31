package hn.avisa.asistente

import hn.avisa.datos.Repeticion
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters

/**
 * Convierte una orden en español ("recuérdame pagar la luz mañana a las 8")
 * en una [Accion]. No usa Android, así que se prueba con JUnit normal.
 *
 * Trabaja sobre una copia en minúsculas y sin tildes del texto (misma longitud
 * que el original) para poder buscar con expresiones regulares simples y luego
 * recortar el título del texto original, con sus tildes y mayúsculas.
 */
object InterpreteComandos {

    fun interpretar(texto: String, ahora: LocalDateTime = LocalDateTime.now()): Accion {
        val t = Texto(texto.trim())
        if (t.actual.isBlank()) return Accion.NoEntendido(texto)
        t.buscar(RE_CORTESIA)?.let(t::quitar)
        t.buscar(RE_POR_FAVOR)?.let(t::quitar)

        if (t.buscar(RE_LISTAR) != null) return Accion.ListarPendientes

        t.buscar(RE_ABRIR)?.let { m ->
            t.quitar(m)
            val nombre = limpiar(t.restante())
            if (nombre.isNotEmpty()) return Accion.AbrirApp(nombre)
        }

        t.buscar(RE_RECORDAR)?.let { m ->
            t.quitar(m)
            val tiempo = extraerTiempo(t, ahora)
            val titulo = limpiar(t.restante())
            if (titulo.isEmpty()) {
                return Accion.NoEntendido(texto, "¿Qué quieres que te recuerde?")
            }
            return Accion.CrearRecordatorio(titulo, tiempo.momento, tiempo.repeticion)
        }

        t.buscar(RE_ALARMA)?.let { m ->
            t.quitar(m)
            val tiempo = extraerTiempo(t, ahora)
            val momento = tiempo.momento
                ?: return Accion.NoEntendido(texto, "¿A qué hora pongo la alarma?")
            return Accion.PonerAlarma(momento.hour, momento.minute, limpiar(t.restante()))
        }

        t.buscar(RE_CORREO)?.let { m ->
            t.quitar(m)
            val destinatario = t.buscar(RE_EMAIL)?.let { e -> t.original(e.range).also { t.quitar(e) } }
            val cuerpo = t.buscar(RE_CUERPO)?.let { c ->
                t.original(c.groups[1]!!.range).also { t.quitar(c) }
            }.orEmpty()
            val asunto = t.buscar(RE_ASUNTO)?.let { a ->
                t.original(a.groups[1]!!.range).also { t.quitar(a) }
            }.orEmpty()
            return Accion.EnviarCorreo(destinatario, limpiar(asunto, capitalizar = false), cuerpo.trim())
        }

        t.buscar(RE_WHATSAPP)?.let { m ->
            t.quitar(m)
            val numero = t.buscar(RE_TELEFONO)?.let { n -> soloDigitos(n.value).also { t.quitar(n) } }
            val mensaje = t.buscar(RE_CUERPO)?.let { c ->
                t.original(c.groups[1]!!.range).also { t.quitar(c) }
            }
            val resto = limpiar(t.restante(), capitalizar = false)
            return if (mensaje != null) {
                Accion.EnviarWhatsApp(numero, resto.ifEmpty { null }, mensaje.trim())
            } else {
                Accion.EnviarWhatsApp(numero, null, resto)
            }
        }

        t.buscar(RE_LLAMAR)?.let { m ->
            t.quitar(m)
            val destino = limpiar(t.restante(), capitalizar = false)
            if (destino.isNotEmpty()) return Accion.Llamar(destino)
        }

        t.buscar(RE_EVENTO)?.let { m ->
            t.quitar(m)
            val tiempo = extraerTiempo(t, ahora)
            val titulo = limpiar(t.restante()).ifEmpty { "Evento" }
            return Accion.CrearEvento(titulo, tiempo.momento)
        }

        t.buscar(RE_NAVEGAR)?.let { m ->
            t.quitar(m)
            val destino = limpiar(t.restante(), capitalizar = false)
            if (destino.isNotEmpty()) return Accion.Navegar(destino)
        }

        t.buscar(RE_BUSCAR)?.let { m ->
            t.quitar(m)
            val consulta = limpiar(t.restante(), capitalizar = false)
            if (consulta.isNotEmpty()) return Accion.BuscarWeb(consulta)
        }

        return Accion.NoEntendido(texto)
    }

    // ---------------------------------------------------------------- tiempo

    internal data class Tiempo(val momento: LocalDateTime?, val repeticion: Repeticion)

    internal fun extraerTiempo(t: Texto, ahora: LocalDateTime): Tiempo {
        val hoy = ahora.toLocalDate()
        var repeticion = Repeticion.NINGUNA
        var diaSemana: DayOfWeek? = null

        t.buscar(RE_DIARIO)?.let { t.quitar(it); repeticion = Repeticion.DIARIA }
        t.buscar(RE_SEMANAL_DIA)?.let {
            t.quitar(it)
            repeticion = Repeticion.SEMANAL
            diaSemana = DIAS[it.groupValues[1]]
        }
        t.buscar(RE_SEMANAL)?.let { t.quitar(it); repeticion = Repeticion.SEMANAL }

        t.buscar(RE_RELATIVO)?.let { m ->
            t.quitar(m)
            val media = m.groupValues[1] == "media" || m.groupValues[1] == "medio"
            val n = numero(m.groupValues[1]) ?: 1
            val unidad = m.groupValues[2]
            val momento = when {
                unidad.startsWith("min") -> ahora.plusMinutes(n.toLong())
                unidad.startsWith("hora") -> if (media) ahora.plusMinutes(30) else ahora.plusHours(n.toLong())
                unidad.startsWith("dia") -> if (media) ahora.plusHours(12) else ahora.plusDays(n.toLong())
                else -> ahora.plusWeeks(n.toLong())
            }
            return Tiempo(momento.withSecond(0).withNano(0), repeticion)
        }

        var periodo: String? = null
        var fecha: LocalDate? = null
        var fechaExacta = false
        var mediodia = false

        t.buscar(RE_ESTA_PERIODO)?.let { t.quitar(it); periodo = it.groupValues[1]; fecha = hoy }
        t.buscar(RE_PERIODO)?.let { t.quitar(it); periodo = it.groupValues[1] }
        t.buscar(RE_MEDIODIA)?.let { t.quitar(it); mediodia = true }

        if (fecha == null) {
            val relativo = t.buscar(RE_PASADO_MANANA)?.let { t.quitar(it); hoy.plusDays(2) }
                ?: t.buscar(RE_MANANA)?.let { t.quitar(it); hoy.plusDays(1) }
                ?: t.buscar(RE_HOY)?.let { t.quitar(it); hoy }
            if (relativo != null) {
                fecha = relativo
                fechaExacta = true
            }
        }
        if (fecha == null) {
            t.buscar(RE_FECHA_TEXTO)?.let { m ->
                t.quitar(m)
                fecha = fechaSegura(m.groupValues[3].toIntOrNull(), MESES.getValue(m.groupValues[2]), m.groupValues[1].toInt(), hoy)
                fechaExacta = fecha != null
            }
        }
        if (fecha == null) {
            t.buscar(RE_FECHA_NUM)?.let { m ->
                t.quitar(m)
                val anio = m.groupValues[3].toIntOrNull()?.let { if (it < 100) 2000 + it else it }
                fecha = fechaSegura(anio, m.groupValues[2].toInt(), m.groupValues[1].toInt(), hoy)
                fechaExacta = fecha != null
            }
        }
        if (fecha == null && diaSemana == null) {
            t.buscar(RE_DIA_SEMANA)?.let { t.quitar(it); diaSemana = DIAS[it.groupValues[1]] }
        }

        var hora: Int? = null
        var minuto = 0
        var sufijo: String? = null
        val mHora = t.buscar(RE_HORA) ?: t.buscar(RE_HORA_AMPM) ?: t.buscar(RE_HORA_PUNTOS)
        if (mHora != null) {
            t.quitar(mHora)
            val g = mHora.groups
            var hh = g[1]!!.value.toInt()
            minuto = g[2]?.value?.toInt() ?: 0
            when (g[3]?.value) {
                "y media" -> minuto = 30
                "y cuarto" -> minuto = 15
                "menos cuarto" -> { hh -= 1; minuto = 45 }
            }
            hora = hh
            sufijo = g[4]?.value
        }

        val dia = fecha ?: diaSemana?.let { hoy.with(TemporalAdjusters.nextOrSame(it)) }
        if (hora == null && !mediodia && periodo == null && dia == null) return Tiempo(null, repeticion)

        var ambigua = false
        var h = when {
            hora != null -> hora
            mediodia -> 12
            else -> when (periodo) {
                "manana" -> 8
                "tarde" -> 15
                "noche" -> 20
                "madrugada" -> 5
                else -> 9
            }
        }
        if (hora != null) {
            when {
                sufijo?.startsWith("p") == true -> if (h < 12) h += 12
                sufijo?.startsWith("a") == true -> if (h == 12) h = 0
                periodo == "tarde" || periodo == "noche" -> if (h < 12) h += 12
                periodo != null -> Unit
                h in 1..11 -> ambigua = true
            }
        }
        if (h !in 0..23 || minuto !in 0..59) return Tiempo(null, repeticion)

        // "a las 3" casi siempre es de la tarde; de 7 a 11 decide lo que venga primero.
        if (ambigua && h <= 6) {
            h += 12
            ambigua = false
        }
        var momento = (dia ?: hoy).atTime(h, minuto)
        if (ambigua && !momento.isAfter(ahora) && momento.plusHours(12).isAfter(ahora)) {
            momento = momento.plusHours(12)
        }
        if (!momento.isAfter(ahora)) {
            momento = when {
                dia == null -> momento.plusDays(1)
                diaSemana != null && !fechaExacta -> momento.plusWeeks(1)
                repeticion == Repeticion.DIARIA -> momento.plusDays(1)
                repeticion == Repeticion.SEMANAL -> momento.plusWeeks(1)
                else -> momento
            }
        }
        return Tiempo(momento, repeticion)
    }

    private fun fechaSegura(anio: Int?, mes: Int, dia: Int, hoy: LocalDate): LocalDate? {
        val fecha = runCatching { LocalDate.of(anio ?: hoy.year, mes, dia) }.getOrNull() ?: return null
        return if (anio == null && fecha.isBefore(hoy)) fecha.plusYears(1) else fecha
    }

    private fun numero(s: String): Int? = when (s) {
        "un", "una", "uno", "media", "medio" -> 1
        "dos" -> 2
        "tres" -> 3
        "cuatro" -> 4
        "cinco" -> 5
        "diez" -> 10
        "quince" -> 15
        "veinte" -> 20
        "treinta" -> 30
        else -> s.toIntOrNull()
    }

    // --------------------------------------------------------------- utilidades

    private val PALABRAS_SOBRANTES = setOf(
        "que", "de", "a", "para", "el", "la", "los", "las", "un", "una", "y", "por", "en", "al", "del", "con",
    )

    /** Quita puntuación y palabras sueltas ("que", "de", "a"…) de los extremos. */
    internal fun limpiar(s: String, capitalizar: Boolean = true): String {
        val palabras = s.trim().trim(*PUNTUACION).split(Regex("\\s+")).filter { it.isNotEmpty() }.toMutableList()
        while (palabras.isNotEmpty() && normalizar(palabras.first()) in PALABRAS_SOBRANTES) palabras.removeAt(0)
        while (palabras.isNotEmpty() && normalizar(palabras.last()) in PALABRAS_SOBRANTES) palabras.removeAt(palabras.lastIndex)
        val limpio = palabras.joinToString(" ").trim(*PUNTUACION)
        return if (capitalizar) limpio.replaceFirstChar { it.uppercaseChar() } else limpio
    }

    private val PUNTUACION = charArrayOf(' ', ',', '.', ';', ':', '¡', '!', '¿', '?', '-', '"', '«', '»')

    private fun soloDigitos(s: String) = s.filter { it.isDigit() }

    internal fun normalizar(s: String) = String(CharArray(s.length) { normalizarChar(s[it]) })

    private fun normalizarChar(c: Char): Char = when (c) {
        'á', 'à', 'ä', 'â', 'Á', 'À', 'Ä', 'Â' -> 'a'
        'é', 'è', 'ë', 'ê', 'É', 'È', 'Ë', 'Ê' -> 'e'
        'í', 'ì', 'ï', 'î', 'Í', 'Ì', 'Ï', 'Î' -> 'i'
        'ó', 'ò', 'ö', 'ô', 'Ó', 'Ò', 'Ö', 'Ô' -> 'o'
        'ú', 'ù', 'ü', 'û', 'Ú', 'Ù', 'Ü', 'Û' -> 'u'
        'ñ', 'Ñ' -> 'n'
        '¿', '¡', ',', ';', '\n', '\t' -> ' '
        else -> c.lowercaseChar()
    }

    /**
     * Texto original + copia normalizada de la misma longitud. Lo que se va
     * reconociendo (fechas, horas, palabras de la orden) se "borra" de la copia
     * con espacios, y [restante] devuelve lo que queda del texto original.
     */
    internal class Texto(private val textoOriginal: String) {
        private val trabajo = CharArray(textoOriginal.length) { normalizarChar(textoOriginal[it]) }
        val actual: String get() = String(trabajo)
        fun buscar(re: Regex): MatchResult? = re.find(actual)
        fun quitar(m: MatchResult) = quitar(m.range)
        fun quitar(r: IntRange) = r.forEach { trabajo[it] = ' ' }
        fun original(r: IntRange) = textoOriginal.substring(r.first, r.last + 1)
        fun restante(): String = buildString {
            textoOriginal.indices.forEach { append(if (trabajo[it] == ' ') ' ' else textoOriginal[it]) }
        }.replace(Regex("\\s+"), " ").trim()
    }

    // ---------------------------------------------------------------- patrones

    private val DIAS = mapOf(
        "lunes" to DayOfWeek.MONDAY, "martes" to DayOfWeek.TUESDAY, "miercoles" to DayOfWeek.WEDNESDAY,
        "jueves" to DayOfWeek.THURSDAY, "viernes" to DayOfWeek.FRIDAY,
        "sabado" to DayOfWeek.SATURDAY, "sabados" to DayOfWeek.SATURDAY,
        "domingo" to DayOfWeek.SUNDAY, "domingos" to DayOfWeek.SUNDAY,
    )
    private val MESES = mapOf(
        "enero" to 1, "febrero" to 2, "marzo" to 3, "abril" to 4, "mayo" to 5, "junio" to 6, "julio" to 7,
        "agosto" to 8, "septiembre" to 9, "setiembre" to 9, "octubre" to 10, "noviembre" to 11, "diciembre" to 12,
    )
    private const val DIA = "lunes|martes|miercoles|jueves|viernes|sabado|domingo"
    private const val AMPM = """am|pm|a\.\s?m\.?|p\.\s?m\.?"""
    private const val INICIO_CUERPO = """diciendo|que diga|que dice|que le diga|y dile|dile|con el texto|mensaje:"""

    private val RE_CORTESIA = Regex("""^\s*(?:(?:oye|hola|avisa|asistente|porfa|por favor)\s+)+""")
    private val RE_POR_FAVOR = Regex("""\s+por favor\s*[.!]?\s*$""")

    private val RE_LISTAR = Regex(
        """^\s*(?:que (?:tengo|hay)\b|cuales son mis pendientes|mis (?:pendientes|recordatorios)|""" +
            """(?:lista|muestrame|dime) (?:de |mis )?(?:pendientes|recordatorios)|mi agenda|pendientes\b)""",
    )
    private val RE_ABRIR = Regex(
        """^\s*(?:abre|abrir|abreme|abrime|lanza|inicia|ejecuta|entra a|entrar a)\s+(?:(?:la\s+)?app(?:licacion)?\s+(?:de\s+)?|el\s+|la\s+)?""",
    )
    private val RE_RECORDAR = Regex(
        """^\s*(?:recuerdame|recordarme|recuerda(?:me)?|avisame|no me dejes olvidar|""" +
            """(?:haz|hazme|crea|pon|ponme|agrega|anade)\s+un recordatorio|recordatorio:?)""",
    )
    private val RE_ALARMA = Regex(
        """^\s*(?:(?:pon|ponme|programa|crea|activa|agrega)\s+(?:una\s+)?alarma|alarma|despiertame|levantame)\b(?:\s+para)?""",
    )
    private val RE_CORREO = Regex(
        """^\s*(?:(?:manda|mandale|envia|enviale|escribe|escribele|redacta)\s+)?(?:un\s+|el\s+)?(?:correo|email|e-mail|mail)(?:\s+electronico)?\b(?:\s+(?:al|a|para)\b)?""",
    )
    private val RE_EMAIL = Regex("""[\w.+-]+@[\w-]+(?:\.[\w-]+)+""")
    private val RE_ASUNTO = Regex("""\basunto:?\s+(.+?)\s*$""")
    private val RE_CUERPO = Regex("""(?:\b(?:$INICIO_CUERPO)|(?<!asunto):)\s*(\S.*)$""")
    private val RE_WHATSAPP = Regex(
        """^\s*(?:(?:manda|mandale|envia|enviale|escribe|escribele)\s+)?(?:un\s+)?(?:(?:mensaje\s+(?:de|por)\s+)?(?:whatsapp|whats app|wasap|guasap|wsp|whats)|mensaje)\b(?:\s+(?:al|a|para)\b)?""",
    )
    private val RE_TELEFONO = Regex("""\+?\d[\d\s-]{5,}\d""")
    private val RE_LLAMAR = Regex("""^\s*(?:llama|llamale|llamar|marca|marcale|marcar|telefonea)\b(?:\s+(?:al|a)\b)?""")
    private val RE_EVENTO = Regex(
        """^\s*(?:agendame|agendar|agenda|programa|programar|crea|crear|anota|anotar|nueva|nuevo)\s+(?:un\s+|una\s+)?(?=(?:reunion|cita|evento|junta|videollamada|llamada)\b)|^\s*(?:agendame|agendar|agenda)\b""",
    )
    private val RE_NAVEGAR = Regex("""^\s*(?:como llego|llevame|navega|navegar|ruta|direcciones|indicaciones)\s+(?:a|al|hacia|hasta|para ir a)\b""")
    private val RE_BUSCAR = Regex("""^\s*(?:busca|buscar|buscame|googlea|investiga)\b(?:\s+en\s+(?:google|internet))?""")

    private val RE_DIARIO = Regex("""\b(?:todos los dias|todo los dias|cada dia|diariamente|a diario)\b""")
    private val RE_SEMANAL_DIA = Regex("""\b(?:todos los|cada)\s+(lunes|martes|miercoles|jueves|viernes|sabados?|domingos?)\b""")
    private val RE_SEMANAL = Regex("""\b(?:cada semana|todas las semanas|semanalmente)\b""")
    private val RE_RELATIVO = Regex(
        """\b(?:en|dentro de)\s+(\d+|un|una|dos|tres|cuatro|cinco|diez|quince|veinte|treinta|media|medio)\s+(minutos?|mins?|horas?|dias?|semanas?)\b""",
    )
    private val RE_ESTA_PERIODO = Regex("""\besta\s+(manana|tarde|noche)\b""")
    private val RE_PERIODO = Regex("""\b(?:de|en|por)\s+la\s+(manana|tarde|noche|madrugada)\b""")
    private val RE_MEDIODIA = Regex("""\b(?:al|del|a)\s+mediodia\b""")
    private val RE_PASADO_MANANA = Regex("""\bpasado\s+manana\b""")
    private val RE_MANANA = Regex("""\bmanana\b""")
    private val RE_HOY = Regex("""\bhoy\b""")
    private val RE_DIA_SEMANA = Regex("""\b(?:el\s+proximo\s+|el\s+|este\s+|proximo\s+)?($DIA)(?:\s+proximo|\s+que\s+viene)?\b""")
    private val RE_FECHA_TEXTO = Regex("""\b(?:el\s+)?(\d{1,2})\s+de\s+(${MESES.keys.joinToString("|")})(?:\s+(?:de|del)\s+(\d{4}))?\b""")
    private val RE_FECHA_NUM = Regex("""\b(?:el\s+)?(\d{1,2})/(\d{1,2})(?:/(\d{2,4}))?\b""")
    private val RE_HORA = Regex(
        """\b(?:a|para|como a|tipo|sobre)\s+las?\s+(\d{1,2})(?::(\d{2}))?(?:\s+(y media|y cuarto|menos cuarto))?(?:\s*($AMPM))?(?!\w)""",
    )
    private val RE_HORA_AMPM = Regex("""\b(\d{1,2})(?::(\d{2}))?()\s*($AMPM)(?!\w)""")
    private val RE_HORA_PUNTOS = Regex("""\b(\d{1,2}):(\d{2})\b()()""")
}
