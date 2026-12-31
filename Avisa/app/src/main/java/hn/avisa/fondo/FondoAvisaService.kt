package hn.avisa.fondo

import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import hn.avisa.datos.Almacen
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch

/**
 * Fondo de pantalla animado ("live wallpaper"). Se redibuja cada minuto (reloj)
 * y cada vez que Avisa publica un mensaje, cambia un recordatorio o llegan
 * notificaciones. Mientras no está visible no dibuja nada, así que casi no
 * gasta batería.
 */
class FondoAvisaService : WallpaperService() {

    override fun onCreateEngine(): Engine = Motor()

    private inner class Motor : Engine() {
        private val alcance = MainScope()
        private val manejador = Handler(Looper.getMainLooper())
        private val dibujante = DibujanteFondo(this@FondoAvisaService)
        private var visible = false

        private val tic = object : Runnable {
            override fun run() {
                dibujar()
                val ahora = System.currentTimeMillis()
                manejador.postDelayed(this, 60_000L - ahora % 60_000L + 50)
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            Almacen.iniciar(applicationContext)
            alcance.launch {
                merge(Almacen.mensaje, Almacen.recordatorios, Almacen.notificaciones).collect {
                    if (visible) dibujar()
                }
            }
            alcance.launch {
                Almacen.versionFondo.drop(1).collect {
                    dibujante.invalidarFoto()
                    if (visible) dibujar()
                }
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            manejador.removeCallbacks(tic)
            if (visible) tic.run()
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            dibujante.invalidarFoto()
            dibujar()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            manejador.removeCallbacks(tic)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            manejador.removeCallbacks(tic)
            alcance.cancel()
            super.onDestroy()
        }

        private fun dibujar() {
            val holder = surfaceHolder
            val canvas = try {
                holder.lockHardwareCanvas()
            } catch (_: Exception) {
                null
            } ?: holder.lockCanvas() ?: return
            try {
                dibujante.dibujar(canvas)
            } finally {
                holder.unlockCanvasAndPost(canvas)
            }
        }
    }
}
