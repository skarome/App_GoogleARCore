package hn.avisa.recordatorios

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.getSystemService
import hn.avisa.datos.Almacen
import hn.avisa.datos.Recordatorio

/** Programa cada recordatorio como una alarma del sistema (suena aunque la app esté cerrada). */
object ProgramadorAlarmas {

    fun puedeUsarExactas(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        return context.getSystemService<AlarmManager>()?.canScheduleExactAlarms() == true
    }

    fun programar(context: Context, r: Recordatorio) {
        if (r.completado) {
            cancelar(context, r.id)
            return
        }
        val alarmas = context.getSystemService<AlarmManager>() ?: return
        val pi = intentAlarma(context, r.id)
        // Sin el permiso de alarmas exactas Android puede retrasar el aviso unos minutos.
        if (puedeUsarExactas(context)) {
            alarmas.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, r.momento, pi)
        } else {
            alarmas.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, r.momento, pi)
        }
    }

    fun cancelar(context: Context, id: Int) {
        context.getSystemService<AlarmManager>()?.cancel(intentAlarma(context, id))
    }

    /** Tras reiniciar el teléfono o cambiar permisos, Android olvida las alarmas: se vuelven a crear. */
    fun reprogramarTodos(context: Context) {
        val ahora = System.currentTimeMillis()
        Almacen.recordatorios.value
            .filter { !it.completado && (it.momento > ahora || !it.avisado) }
            .forEach { programar(context, it) }
    }

    private fun intentAlarma(context: Context, id: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            id,
            Intent(context, ReceptorAlarma::class.java)
                .setAction(ReceptorAlarma.ACCION_DISPARAR)
                .putExtra(ReceptorAlarma.EXTRA_ID, id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
