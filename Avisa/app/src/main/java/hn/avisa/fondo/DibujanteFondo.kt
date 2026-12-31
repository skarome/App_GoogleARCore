package hn.avisa.fondo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import hn.avisa.datos.Almacen
import hn.avisa.util.Formato
import java.time.LocalDate
import kotlin.math.max

/**
 * Dibuja el fondo de pantalla: foto elegida (o degradado), reloj, el último
 * mensaje de Avisa en grande, los próximos recordatorios y el resumen de
 * notificaciones sin leer. Deja libre la parte de abajo para el dock de apps.
 */
class DibujanteFondo(private val context: Context) {
    private val dp = context.resources.displayMetrics.density
    private var foto: Bitmap? = null
    private var fotoCargada = false

    private val pintura = Paint(Paint.ANTI_ALIAS_FLAG)
    private val texto = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

    fun invalidarFoto() {
        foto = null
        fotoCargada = false
    }

    fun dibujar(canvas: Canvas) {
        val ancho = canvas.width.toFloat()
        val alto = canvas.height.toFloat()
        dibujarFondo(canvas, ancho, alto)

        val margen = 24 * dp
        val anchoTarjeta = (ancho - 2 * margen).toInt()
        var y = alto * 0.09f

        // Reloj y fecha
        texto.typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        texto.textSize = 64 * dp
        texto.setShadowLayer(8 * dp, 0f, 2 * dp, 0x66000000)
        y += texto.textSize
        canvas.drawText(Formato.hora(System.currentTimeMillis()), margen, y, texto)
        texto.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        texto.textSize = 17 * dp
        y += 30 * dp
        canvas.drawText(Formato.fechaLarga(LocalDate.now()), margen, y, texto)
        texto.clearShadowLayer()
        y += 28 * dp

        // Mensaje de Avisa
        val mensaje = Almacen.mensaje.value
        val esAviso = mensaje?.recordatorioId != null
        y = tarjeta(
            canvas, margen, y, anchoTarjeta,
            encabezado = if (mensaje != null) "Avisa · ${Formato.hora(mensaje.momento)}" else "Avisa",
            cuerpo = mensaje?.texto ?: "Todo en orden. Sin avisos nuevos.",
            tamCuerpo = if (mensaje != null) 22f else 17f,
            fondo = if (esAviso) 0xE6C2410C.toInt() else 0x99000000.toInt(),
            maxLineas = 6,
        )

        // Próximos recordatorios
        val ahora = System.currentTimeMillis()
        val pendientes = Almacen.recordatorios.value.filter { !it.completado }.take(4)
        if (pendientes.isNotEmpty()) {
            val lineas = pendientes.joinToString("\n") { r ->
                val marca = if (r.vencido(ahora)) "⚠" else "•"
                "$marca ${Formato.momentoAmigable(r.momento)}  ${r.titulo}"
            }
            y = tarjeta(canvas, margen, y + 12 * dp, anchoTarjeta, "Próximos", lineas, 15f, 0x80000000.toInt(), 4)
        }

        // Notificaciones sin leer de otras apps
        val avisos = Almacen.notificaciones.value
        if (avisos.isNotEmpty()) {
            val resumen = avisos.take(4).joinToString("   ") { "${it.app}: ${it.cantidad}" }
            tarjeta(canvas, margen, y + 12 * dp, anchoTarjeta, "Sin leer", resumen, 15f, 0x80000000.toInt(), 2)
        }
    }

    /** Dibuja una tarjeta redondeada y devuelve la coordenada y de su borde inferior. */
    private fun tarjeta(
        canvas: Canvas,
        x: Float,
        y: Float,
        ancho: Int,
        encabezado: String,
        cuerpo: String,
        tamCuerpo: Float,
        fondo: Int,
        maxLineas: Int,
    ): Float {
        val relleno = 16 * dp
        val anchoTexto = (ancho - 2 * relleno).toInt()

        texto.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        texto.textSize = 12 * dp
        val altoEncabezado = 12 * dp + 8 * dp

        val pinturaCuerpo = TextPaint(texto).apply {
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            textSize = tamCuerpo * dp
        }
        val capa = StaticLayout.Builder.obtain(cuerpo, 0, cuerpo.length, pinturaCuerpo, anchoTexto)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2 * dp, 1f)
            .setMaxLines(maxLineas)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()

        val alto = relleno * 2 + altoEncabezado + capa.height
        pintura.color = fondo
        pintura.shader = null
        canvas.drawRoundRect(RectF(x, y, x + ancho, y + alto), 20 * dp, 20 * dp, pintura)

        texto.alpha = 200
        canvas.drawText(encabezado.uppercase(), x + relleno, y + relleno + 12 * dp, texto)
        texto.alpha = 255

        canvas.save()
        canvas.translate(x + relleno, y + relleno + altoEncabezado)
        capa.draw(canvas)
        canvas.restore()
        return y + alto
    }

    private fun dibujarFondo(canvas: Canvas, ancho: Float, alto: Float) {
        if (!fotoCargada) {
            foto = cargarFoto(ancho.toInt(), alto.toInt())
            fotoCargada = true
        }
        val imagen = foto
        if (imagen != null) {
            // Recorte centrado ("center crop") para llenar la pantalla sin deformar.
            val escala = max(ancho / imagen.width, alto / imagen.height)
            val w = (ancho / escala).toInt()
            val h = (alto / escala).toInt()
            val izq = (imagen.width - w) / 2
            val arr = (imagen.height - h) / 2
            pintura.shader = null
            pintura.isFilterBitmap = true
            canvas.drawBitmap(imagen, Rect(izq, arr, izq + w, arr + h), RectF(0f, 0f, ancho, alto), pintura)
            // Oscurezco un poco arriba para que el texto blanco se lea sobre cualquier foto.
            pintura.shader = LinearGradient(0f, 0f, 0f, alto, 0x99000000.toInt(), 0x33000000, Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, ancho, alto, pintura)
        } else {
            pintura.shader = LinearGradient(0f, 0f, ancho * 0.4f, alto, 0xFF1E3A8A.toInt(), 0xFF0F766E.toInt(), Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, ancho, alto, pintura)
        }
        pintura.shader = null
    }

    private fun cargarFoto(ancho: Int, alto: Int): Bitmap? {
        val archivo = Almacen.archivoFondo(context)
        if (!archivo.exists()) return null
        val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(archivo.path, opciones)
        var muestra = 1
        while (opciones.outWidth / (muestra * 2) >= ancho && opciones.outHeight / (muestra * 2) >= alto) muestra *= 2
        return BitmapFactory.decodeFile(archivo.path, BitmapFactory.Options().apply { inSampleSize = muestra })
    }
}
