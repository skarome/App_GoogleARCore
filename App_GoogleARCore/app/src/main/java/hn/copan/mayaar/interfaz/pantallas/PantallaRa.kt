package hn.copan.mayaar.interfaz.pantallas

/*
 * Pantalla de Realidad Aumentada.
 *
 * Usa la librería SceneView (io.github.sceneview:arsceneview:4.25.0), sucesora
 * mantenida de Sceneform, que envuelve ARCore + Google Filament en
 * composables de Jetpack Compose. Dentro del content lambda de ARSceneView,
 * el receiver es ARSceneScope, que expone composables con el mismo nombre
 * que las clases de nodo que envuelven (AnchorNode, ModelNode) — por eso
 * aquí se usan sin importar esas clases directamente. Verifiqué las firmas
 * contra el .jar/.aar reales de la versión 4.25.0 (decompilado con javap) y
 * el -sources.jar publicado en Maven Central, no solo contra documentación.
 * Dejé la versión fijada a 4.25.0 en app/build.gradle.kts a propósito: la
 * 4.26.0 rediseñó buena parte de esta API (soporte XR, colas de sesiones
 * colaborativas, splats), así que subir de versión implica volver a
 * verificar las firmas igual que hice aquí.
 *
 * Flujo:
 *  1. Se arma un AugmentedImageDatabase con las imágenes de referencia de
 *     todas las figuras (carpeta assets/augmented_images, formato JPG).
 *  2. Cuando ARCore reconoce una imagen y la empieza a trackear, se ancla el
 *     modelo 3D correspondiente (carpeta assets/models, formato GLB) sobre ella.
 *  3. Un botón permite alternar entre "tamaño real" y "agrandado" cambiando
 *     la escala del nodo.
 */

import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.google.ar.core.Anchor
import com.google.ar.core.AugmentedImage
import com.google.ar.core.AugmentedImageDatabase
import com.google.ar.core.Config
import com.google.ar.core.TrackingState
import hn.copan.mayaar.R
import hn.copan.mayaar.datos.FiguraMaya
import hn.copan.mayaar.datos.RepositorioFigurasMaya
import hn.copan.mayaar.interfaz.tema.OroMaya
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader

/** Modelo 3D + ancla que ARCore ya está rastreando activamente. */
private data class FiguraRastreada(
    val figura: FiguraMaya,
    val ancla: Anchor
)

@Composable
fun PantallaRa(
    idFiguraInicial: String? = null,
    alReconocerFigura: (FiguraMaya) -> Unit = {}
) {
    val contexto = LocalContext.current
    val motor = rememberEngine()
    val cargadorModelos = rememberModelLoader(motor)

    var rastreada by remember { mutableStateOf<FiguraRastreada?>(null) }
    var agrandado by remember { mutableStateOf(false) }
    val idsRastreados = remember { mutableStateOf(mutableSetOf<Int>()) }

    Box(modifier = Modifier.fillMaxSize()) {
        ARSceneView(
            modifier = Modifier.fillMaxSize(),
            engine = motor,
            modelLoader = cargadorModelos,
            planeRenderer = false,
            focusMode = Config.FocusMode.AUTO,
            sessionConfiguration = { session, config ->
                val baseDatos = AugmentedImageDatabase(session)
                RepositorioFigurasMaya.figuras.forEach { figura ->
                    try {
                        contexto.assets.open("augmented_images/${figura.archivoImagenReferencia}").use { entrada ->
                            val mapaBits = BitmapFactory.decodeStream(entrada)
                            // Ancho físico aproximado de la ficha/foto impresa (metros);
                            // depende del tamaño real con el que se imprima o se muestre.
                            baseDatos.addImage(figura.id, mapaBits, 0.20f)
                        }
                    } catch (e: Exception) {
                        // Si la imagen no tiene suficiente detalle para ser rastreada,
                        // se omite en vez de tumbar toda la pantalla de RA.
                    }
                }
                config.augmentedImageDatabase = baseDatos
            },
            onSessionUpdated = { session, frame ->
                frame.getUpdatedTrackables(AugmentedImage::class.java).forEach { imagen ->
                    if (imagen.trackingState == TrackingState.TRACKING &&
                        !idsRastreados.value.contains(imagen.index)
                    ) {
                        val figura = RepositorioFigurasMaya.porId(imagen.name) ?: return@forEach
                        idsRastreados.value.add(imagen.index)
                        val ancla = imagen.createAnchor(imagen.centerPose)
                        rastreada = FiguraRastreada(figura, ancla)
                        alReconocerFigura(figura)
                    }
                }
            }
        ) {
            rastreada?.let { actual ->
                // Los modelos se modelaron a 1 unidad = 1 metro de altura con la base en el
                // origen (ver blender/README.md), así que la escala real es directamente la
                // altura real de la pieza, multiplicada por el factor "agrandado" si aplica.
                val escala = actual.figura.alturaRealMetros *
                    if (agrandado) actual.figura.factorEscalaAgrandado else 1f

                AnchorNode(anchor = actual.ancla) {
                    rememberModelInstance(cargadorModelos, "models/${actual.figura.archivoModelo}")
                        ?.let { instancia ->
                            ModelNode(
                                modelInstance = instancia,
                                position = Position(0f, 0f, 0f),
                                scale = Scale(escala)
                            )
                        }
                }
            }
        }

        // Overlay de estado / controles.
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth()
        ) {
            val figuraSugerida = remember(idFiguraInicial) { idFiguraInicial?.let(RepositorioFigurasMaya::porId) }
            Text(
                text = rastreada?.let { stringResource(R.string.prefijo_mostrando) + it.figura.nombre }
                    ?: figuraSugerida?.let { stringResource(R.string.titulo_ra) + "\n(" + it.nombre + ")" }
                    ?: stringResource(R.string.titulo_ra),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .background(
                        MaterialTheme.colorScheme.background.copy(alpha = 0.75f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(12.dp)
                    .fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium
            )
        }

        rastreada?.let { actual ->
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp)
            ) {
                Button(
                    onClick = { agrandado = !agrandado },
                    colors = ButtonDefaults.buttonColors(containerColor = OroMaya)
                ) {
                    Text(
                        if (agrandado) stringResource(R.string.boton_tamano_real)
                        else stringResource(
                            R.string.formato_agrandado,
                            actual.figura.factorEscalaAgrandado.toInt()
                        )
                    )
                }
            }
        }
    }
}
