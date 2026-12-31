package hn.avisa.datos

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Estado compartido por toda la app: la pantalla, las alarmas, el lector de
 * notificaciones y el fondo de pantalla animado corren en el mismo proceso,
 * así que todos observan los mismos StateFlow y el fondo se redibuja solo
 * cuando algo cambia. Se guarda en SharedPreferences como JSON.
 */
object Almacen {
    private const val PREFS = "avisa"
    private const val CLAVE_RECORDATORIOS = "recordatorios"
    private const val CLAVE_MENSAJE = "mensaje"
    private const val CLAVE_FAVORITAS = "favoritas"
    private const val CLAVE_SIGUIENTE_ID = "siguiente_id"
    private const val CLAVE_LEER_EN_VOZ = "leer_en_voz"

    private lateinit var prefs: SharedPreferences

    private val _recordatorios = MutableStateFlow<List<Recordatorio>>(emptyList())
    val recordatorios: StateFlow<List<Recordatorio>> = _recordatorios.asStateFlow()

    private val _mensaje = MutableStateFlow<MensajeAsistente?>(null)
    val mensaje: StateFlow<MensajeAsistente?> = _mensaje.asStateFlow()

    private val _favoritas = MutableStateFlow<Set<String>>(emptySet())
    val favoritas: StateFlow<Set<String>> = _favoritas.asStateFlow()

    private val _notificaciones = MutableStateFlow<List<ResumenNotificacion>>(emptyList())
    val notificaciones: StateFlow<List<ResumenNotificacion>> = _notificaciones.asStateFlow()

    private val _versionFondo = MutableStateFlow(0)
    val versionFondo: StateFlow<Int> = _versionFondo.asStateFlow()

    private val _conversacion = MutableStateFlow<List<Intercambio>>(emptyList())
    val conversacion: StateFlow<List<Intercambio>> = _conversacion.asStateFlow()

    private val _leerEnVoz = MutableStateFlow(true)
    val leerEnVoz: StateFlow<Boolean> = _leerEnVoz.asStateFlow()

    @Synchronized
    fun iniciar(context: Context) {
        if (::prefs.isInitialized) return
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        _recordatorios.value = leerRecordatorios()
        _mensaje.value = prefs.getString(CLAVE_MENSAJE, null)?.let(::mensajeDesdeJson)
        _favoritas.value = prefs.getStringSet(CLAVE_FAVORITAS, emptySet()).orEmpty().toSet()
        _leerEnVoz.value = prefs.getBoolean(CLAVE_LEER_EN_VOZ, true)
    }

    fun archivoFondo(context: Context) = File(context.filesDir, "fondo.jpg")

    // ------------------------------------------------------------ recordatorios

    @Synchronized
    fun nuevoId(): Int {
        val id = prefs.getInt(CLAVE_SIGUIENTE_ID, 1)
        prefs.edit().putInt(CLAVE_SIGUIENTE_ID, id + 1).apply()
        return id
    }

    fun recordatorio(id: Int): Recordatorio? = _recordatorios.value.firstOrNull { it.id == id }

    @Synchronized
    fun guardar(r: Recordatorio) {
        val lista = _recordatorios.value.filterNot { it.id == r.id } + r
        escribirRecordatorios(lista.sortedBy { it.momento })
    }

    @Synchronized
    fun eliminar(id: Int) {
        escribirRecordatorios(_recordatorios.value.filterNot { it.id == id })
    }

    private fun escribirRecordatorios(lista: List<Recordatorio>) {
        _recordatorios.value = lista
        val json = JSONArray()
        lista.forEach { r ->
            json.put(
                JSONObject()
                    .put("id", r.id)
                    .put("titulo", r.titulo)
                    .put("momento", r.momento)
                    .put("repeticion", r.repeticion.name)
                    .put("app", r.appPaquete ?: JSONObject.NULL)
                    .put("completado", r.completado)
                    .put("avisado", r.avisado),
            )
        }
        prefs.edit().putString(CLAVE_RECORDATORIOS, json.toString()).apply()
    }

    private fun leerRecordatorios(): List<Recordatorio> {
        val texto = prefs.getString(CLAVE_RECORDATORIOS, null) ?: return emptyList()
        val json = runCatching { JSONArray(texto) }.getOrNull() ?: return emptyList()
        return (0 until json.length()).mapNotNull { i ->
            val o = json.optJSONObject(i) ?: return@mapNotNull null
            Recordatorio(
                id = o.getInt("id"),
                titulo = o.getString("titulo"),
                momento = o.getLong("momento"),
                repeticion = runCatching { Repeticion.valueOf(o.getString("repeticion")) }.getOrDefault(Repeticion.NINGUNA),
                appPaquete = if (o.isNull("app")) null else o.getString("app"),
                completado = o.optBoolean("completado"),
                avisado = o.optBoolean("avisado"),
            )
        }.sortedBy { it.momento }
    }

    // ---------------------------------------------------------------- mensajes

    /** Lo que se publique aquí aparece en grande en el fondo de pantalla. */
    fun publicarMensaje(texto: String, recordatorioId: Int? = null) {
        val m = MensajeAsistente(texto, System.currentTimeMillis(), recordatorioId)
        _mensaje.value = m
        prefs.edit().putString(
            CLAVE_MENSAJE,
            JSONObject()
                .put("texto", m.texto)
                .put("momento", m.momento)
                .put("recordatorio", m.recordatorioId ?: JSONObject.NULL)
                .toString(),
        ).apply()
    }

    /** Borra el mensaje del fondo; si se pasa [recordatorioId], sólo si es de ese recordatorio. */
    fun limpiarMensaje(recordatorioId: Int? = null) {
        val actual = _mensaje.value ?: return
        if (recordatorioId != null && actual.recordatorioId != recordatorioId) return
        _mensaje.value = null
        prefs.edit().remove(CLAVE_MENSAJE).apply()
    }

    private fun mensajeDesdeJson(texto: String): MensajeAsistente? = runCatching {
        val o = JSONObject(texto)
        MensajeAsistente(
            texto = o.getString("texto"),
            momento = o.getLong("momento"),
            recordatorioId = if (o.isNull("recordatorio")) null else o.getInt("recordatorio"),
        )
    }.getOrNull()

    fun agregarIntercambio(orden: String, respuesta: String) {
        _conversacion.update { (it + Intercambio(orden, respuesta)).takeLast(30) }
    }

    fun cambiarLeerEnVoz(activo: Boolean) {
        _leerEnVoz.value = activo
        prefs.edit().putBoolean(CLAVE_LEER_EN_VOZ, activo).apply()
    }

    // ------------------------------------------------------------------- otros

    @Synchronized
    fun alternarFavorita(paquete: String) {
        val nuevas = _favoritas.value.let { if (paquete in it) it - paquete else it + paquete }
        _favoritas.value = nuevas
        prefs.edit().putStringSet(CLAVE_FAVORITAS, nuevas).apply()
    }

    fun actualizarNotificaciones(resumen: List<ResumenNotificacion>) {
        _notificaciones.value = resumen
    }

    fun fondoCambiado() {
        _versionFondo.update { it + 1 }
    }
}
