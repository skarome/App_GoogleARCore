package hn.avisa.fondo

import android.app.WallpaperInfo
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import hn.avisa.datos.Almacen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

/** Acciones de la pantalla de ajustes relacionadas con el fondo de pantalla. */
object Fondo {

    fun estaActivo(context: Context): Boolean {
        val info: WallpaperInfo? = WallpaperManager.getInstance(context).wallpaperInfo
        return info?.packageName == context.packageName
    }

    /** Abre el selector del sistema con este fondo ya elegido; sólo falta tocar "Establecer". */
    fun intentActivar(context: Context): Intent =
        Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)
            .putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, ComponentName(context, FondoAvisaService::class.java))

    fun intentSelectorGeneral(): Intent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)

    /**
     * Copia la foto elegida a la carpeta privada de la app, reducida y con la
     * orientación ya aplicada (ImageDecoder respeta el EXIF de la cámara).
     */
    suspend fun guardarFoto(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val maximo = 2048
            val bitmap: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                    val lado = max(info.size.width, info.size.height)
                    if (lado > maximo) {
                        val escala = maximo.toFloat() / lado
                        decoder.setTargetSize((info.size.width * escala).toInt(), (info.size.height * escala).toInt())
                    }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
                var muestra = 1
                while (max(opciones.outWidth, opciones.outHeight) / muestra > maximo) muestra *= 2
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = muestra })
                } ?: error("No se pudo leer la imagen")
            }
            Almacen.archivoFondo(context).outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            Almacen.fondoCambiado()
        }.isSuccess
    }

    fun quitarFoto(context: Context) {
        Almacen.archivoFondo(context).delete()
        Almacen.fondoCambiado()
    }
}
