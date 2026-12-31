package hn.avisa.asistente

import android.content.Context
import android.content.Intent
import android.graphics.drawable.Drawable

data class AppInstalada(val paquete: String, val nombre: String, val icono: Drawable)

/** Apps con ícono en el lanzador, y búsqueda por nombre ("abre whatsapp"). */
object Apps {

    /** Nombres comunes → paquete, para cuando la etiqueta no coincide con lo que digo. */
    private val ALIAS = mapOf(
        "whatsapp" to "com.whatsapp",
        "whatsapp business" to "com.whatsapp.w4b",
        "gmail" to "com.google.android.gm",
        "correo" to "com.google.android.gm",
        "calendario" to "com.google.android.calendar",
        "calendar" to "com.google.android.calendar",
        "maps" to "com.google.android.apps.maps",
        "mapas" to "com.google.android.apps.maps",
        "drive" to "com.google.android.apps.docs",
        "documentos" to "com.google.android.apps.docs.editors.docs",
        "docs" to "com.google.android.apps.docs.editors.docs",
        "hojas de calculo" to "com.google.android.apps.docs.editors.sheets",
        "sheets" to "com.google.android.apps.docs.editors.sheets",
        "keep" to "com.google.android.keep",
        "notas" to "com.google.android.keep",
        "fotos" to "com.google.android.apps.photos",
        "meet" to "com.google.android.apps.tachyon",
        "excel" to "com.microsoft.office.excel",
        "word" to "com.microsoft.office.word",
        "outlook" to "com.microsoft.office.outlook",
        "teams" to "com.microsoft.teams",
        "zoom" to "us.zoom.videomeetings",
        "telegram" to "org.telegram.messenger",
        "facebook" to "com.facebook.katana",
        "instagram" to "com.instagram.android",
        "chrome" to "com.android.chrome",
    )

    fun instaladas(context: Context): List<AppInstalada> {
        val pm = context.packageManager
        return lanzables(context)
            .map { AppInstalada(it.activityInfo.packageName, it.loadLabel(pm).toString(), it.loadIcon(pm)) }
            .sortedBy { it.nombre.lowercase() }
    }

    private fun lanzables(context: Context) = context.packageManager
        .queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        .filter { it.activityInfo.packageName != context.packageName }
        .distinctBy { it.activityInfo.packageName }

    fun nombre(context: Context, paquete: String): String? = runCatching {
        val pm = context.packageManager
        pm.getApplicationLabel(pm.getApplicationInfo(paquete, 0)).toString()
    }.getOrNull()

    /** Devuelve el paquete de la app que mejor coincide con [nombre], o null. */
    fun buscar(context: Context, nombre: String): String? {
        val pm = context.packageManager
        val buscado = InterpreteComandos.normalizar(nombre).trim()
        ALIAS[buscado]?.let { paquete ->
            if (pm.getLaunchIntentForPackage(paquete) != null) return paquete
        }
        val apps = lanzables(context).map {
            it.activityInfo.packageName to InterpreteComandos.normalizar(it.loadLabel(pm).toString())
        }
        return apps.firstOrNull { it.second == buscado }?.first
            ?: apps.firstOrNull { it.second.startsWith(buscado) }?.first
            ?: apps.firstOrNull { it.second.contains(buscado) }?.first
            ?: apps.firstOrNull { buscado.contains(it.second) && it.second.length >= 3 }?.first
    }
}
