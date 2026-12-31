package hn.avisa.recordatorios

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.getSystemService
import hn.avisa.ActividadPrincipal
import hn.avisa.R
import hn.avisa.datos.Recordatorio
import hn.avisa.util.Formato

object Notificaciones {
    private const val CANAL_RECORDATORIOS = "recordatorios"

    fun crearCanales(context: Context) {
        val canal = NotificationChannel(
            CANAL_RECORDATORIOS,
            context.getString(R.string.canal_recordatorios),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply { description = context.getString(R.string.canal_recordatorios_desc) }
        context.getSystemService<NotificationManager>()?.createNotificationChannel(canal)
    }

    fun permitidas(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun mostrarRecordatorio(context: Context, r: Recordatorio) {
        // Aunque no haya permiso, el aviso igual aparece en el fondo de pantalla.
        if (!permitidas(context)) return

        val abrirAvisa = PendingIntent.getActivity(
            context,
            r.id,
            Intent(context, ActividadPrincipal::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val constructor = NotificationCompat.Builder(context, CANAL_RECORDATORIOS)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(r.titulo)
            .setContentText("Recordatorio · ${Formato.momentoAmigable(System.currentTimeMillis())}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(abrirAvisa)
            .setAutoCancel(true)
            .addAction(0, "Hecho", accion(context, r.id, ReceptorAlarma.ACCION_HECHO, 1))
            .addAction(0, "Posponer ${ReceptorAlarma.MINUTOS_POSPONER} min", accion(context, r.id, ReceptorAlarma.ACCION_POSPONER, 2))

        r.appPaquete?.let { paquete ->
            context.packageManager.getLaunchIntentForPackage(paquete)?.let { lanzar ->
                val nombre = runCatching {
                    context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(paquete, 0))
                }.getOrDefault("app")
                constructor.addAction(
                    0,
                    "Abrir $nombre",
                    PendingIntent.getActivity(context, r.id * 10 + 3, lanzar, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
                )
            }
        }

        try {
            NotificationManagerCompat.from(context).notify(r.id, constructor.build())
        } catch (_: SecurityException) {
            // El permiso se revocó entre la comprobación y el aviso.
        }
    }

    fun cancelar(context: Context, id: Int) {
        NotificationManagerCompat.from(context).cancel(id)
    }

    private fun accion(context: Context, id: Int, accion: String, n: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            id * 10 + n,
            Intent(context, ReceptorAlarma::class.java).setAction(accion).putExtra(ReceptorAlarma.EXTRA_ID, id),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
