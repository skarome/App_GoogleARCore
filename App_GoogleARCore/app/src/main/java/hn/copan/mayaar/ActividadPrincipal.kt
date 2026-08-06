package hn.copan.mayaar

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.core.content.ContextCompat
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import hn.copan.mayaar.datos.RepositorioFigurasMaya
import hn.copan.mayaar.interfaz.pantallas.PantallaRa
import hn.copan.mayaar.interfaz.pantallas.PantallaDetalleFigura
import hn.copan.mayaar.interfaz.pantallas.PantallaListaFiguras
import hn.copan.mayaar.interfaz.pantallas.PantallaInicio
import hn.copan.mayaar.interfaz.tema.TemaMayaAr

private object Rutas {
    const val INICIO = "inicio"
    const val LISTA = "lista"
    const val DETALLE = "detalle/{idFigura}"
    const val RA = "ra?idFigura={idFigura}"

    fun detalle(idFigura: String) = "detalle/$idFigura"
    fun ra(idFigura: String? = null) = if (idFigura != null) "ra?idFigura=$idFigura" else "ra?idFigura="
}

class ActividadPrincipal : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TemaMayaAr {
                Surface(modifier = Modifier.fillMaxSize()) {
                    GrafoNavegacionMayaAr()
                }
            }
        }
    }
}

@Composable
private fun GrafoNavegacionMayaAr() {
    val controladorNavegacion = rememberNavController()

    NavHost(navController = controladorNavegacion, startDestination = Rutas.INICIO) {
        composable(Rutas.INICIO) {
            PantallaInicio(
                alExplorar = { controladorNavegacion.navigate(Rutas.LISTA) },
                alAbrirRa = { controladorNavegacion.navigate(Rutas.ra()) }
            )
        }
        composable(Rutas.LISTA) {
            PantallaListaFiguras(
                alHacerClicFigura = { figura -> controladorNavegacion.navigate(Rutas.detalle(figura.id)) }
            )
        }
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument("idFigura") { type = NavType.StringType })
        ) { entradaPila ->
            val idFigura = entradaPila.arguments?.getString("idFigura")
            val figura = RepositorioFigurasMaya.porId(idFigura.orEmpty())
            if (figura != null) {
                PantallaDetalleFigura(
                    figura = figura,
                    alVolver = { controladorNavegacion.popBackStack() },
                    alAbrirRa = { controladorNavegacion.navigate(Rutas.ra(it.id)) }
                )
            }
        }
        composable(
            route = Rutas.RA,
            arguments = listOf(navArgument("idFigura") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            })
        ) { entradaPila ->
            val idFigura = entradaPila.arguments?.getString("idFigura")?.ifBlank { null }
            PuertaPermisoCamara {
                PantallaRa(idFiguraInicial = idFigura)
            }
        }
    }
}

/** Pide el permiso de cámara antes de mostrar cualquier contenido de RA. */
@Composable
private fun PuertaPermisoCamara(contenido: @Composable () -> Unit) {
    val contexto = LocalContext.current
    var concedido by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                contexto,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var denegadoUnaVez by remember { mutableStateOf(false) }

    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { otorgado ->
        concedido = otorgado
        if (!otorgado) denegadoUnaVez = true
    }

    if (concedido) {
        contenido()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                if (denegadoUnaVez) stringResource(R.string.texto_permiso_denegado)
                else stringResource(R.string.motivo_permiso_camara),
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = { lanzador.launch(Manifest.permission.CAMERA) }) {
                Text(stringResource(R.string.boton_permitir_camara))
            }
        }
    }
}
