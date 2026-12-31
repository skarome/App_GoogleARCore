package hn.avisa.notificaciones

import android.app.Notification
import android.content.Context
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import hn.avisa.asistente.Apps
import hn.avisa.datos.Almacen
import hn.avisa.datos.ResumenNotificacion

/**
 * Cuenta las notificaciones pendientes de otras apps (WhatsApp, Gmail, Teams…)
 * para mostrarlas en el fondo de pantalla. Sólo funciona si activo el "acceso a
 * notificaciones" en Ajustes; no guarda ni envía el contenido de los mensajes.
 */
class EscuchaNotificaciones : NotificationListenerService() {

    override fun onListenerConnected() {
        Almacen.iniciar(applicationContext)
        recalcular()
    }

    override fun onListenerDisconnected() {
        Almacen.actualizarNotificaciones(emptyList())
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) = recalcular()

    override fun onNotificationRemoved(sbn: StatusBarNotification?) = recalcular()

    private fun recalcular() {
        val activas = runCatching { activeNotifications }.getOrNull() ?: return
        val resumen = activas
            .filter { it.packageName != packageName && it.isClearable && !it.isOngoing }
            // Los resúmenes de grupo repiten los mensajes que ya cuento por separado.
            .filter { it.notification.flags and Notification.FLAG_GROUP_SUMMARY == 0 }
            .groupingBy { it.packageName }
            .eachCount()
            .map { (paquete, cantidad) -> ResumenNotificacion(Apps.nombre(this, paquete) ?: paquete, cantidad) }
            .sortedByDescending { it.cantidad }
        Almacen.actualizarNotificaciones(resumen)
    }

    companion object {
        fun tieneAcceso(context: Context): Boolean =
            context.packageName in NotificationManagerCompat.getEnabledListenerPackages(context)
    }
}
