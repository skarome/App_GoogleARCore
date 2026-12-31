package hn.avisa

import android.app.Application
import hn.avisa.datos.Almacen
import hn.avisa.recordatorios.Notificaciones

class AppAvisa : Application() {
    override fun onCreate() {
        super.onCreate()
        Almacen.iniciar(this)
        Notificaciones.crearCanales(this)
    }
}
