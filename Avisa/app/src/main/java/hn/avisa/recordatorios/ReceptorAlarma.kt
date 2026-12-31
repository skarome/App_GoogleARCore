package hn.avisa.recordatorios

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import hn.avisa.datos.Almacen
import hn.avisa.datos.Repeticion
import hn.avisa.util.Formato

/** Recibe la alarma de un recordatorio y los botones "Hecho" / "Posponer" de su notificación. */
class ReceptorAlarma : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Almacen.iniciar(context)
        val id = intent.getIntExtra(EXTRA_ID, -1)
        val r = Almacen.recordatorio(id) ?: return
        val ahora = System.currentTimeMillis()

        when (intent.action) {
            ACCION_DISPARAR -> {
                if (r.completado) return
                Notificaciones.mostrarRecordatorio(context, r)
                Almacen.publicarMensaje("⏰ ${r.titulo}", r.id)
                val siguiente = r.siguienteOcurrencia(ahora)
                if (siguiente != null) {
                    val proximo = r.copy(momento = siguiente)
                    Almacen.guardar(proximo)
                    ProgramadorAlarmas.programar(context, proximo)
                } else {
                    Almacen.guardar(r.copy(avisado = true))
                }
            }

            ACCION_HECHO -> {
                // Uno que se repite ya quedó programado para la próxima vez al dispararse.
                if (r.repeticion == Repeticion.NINGUNA) {
                    Almacen.guardar(r.copy(completado = true))
                    ProgramadorAlarmas.cancelar(context, r.id)
                }
                Notificaciones.cancelar(context, r.id)
                Almacen.limpiarMensaje(r.id)
            }

            ACCION_POSPONER -> {
                val nuevoMomento = ahora + MINUTOS_POSPONER * 60_000L
                val pospuesto = if (r.repeticion == Repeticion.NINGUNA) {
                    r.copy(momento = nuevoMomento, avisado = false)
                } else {
                    // No muevo la serie; creo un aviso aparte sólo para esta vez.
                    r.copy(id = Almacen.nuevoId(), momento = nuevoMomento, repeticion = Repeticion.NINGUNA, avisado = false)
                }
                Almacen.guardar(pospuesto)
                ProgramadorAlarmas.programar(context, pospuesto)
                Notificaciones.cancelar(context, r.id)
                Almacen.publicarMensaje("💤 Pospuesto hasta las ${Formato.hora(nuevoMomento)}: ${r.titulo}", pospuesto.id)
            }
        }
    }

    companion object {
        const val ACCION_DISPARAR = "hn.avisa.DISPARAR"
        const val ACCION_HECHO = "hn.avisa.HECHO"
        const val ACCION_POSPONER = "hn.avisa.POSPONER"
        const val EXTRA_ID = "id"
        const val MINUTOS_POSPONER = 10
    }
}
