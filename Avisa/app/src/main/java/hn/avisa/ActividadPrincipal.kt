package hn.avisa

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import hn.avisa.interfaz.pantallas.PantallaAjustes
import hn.avisa.interfaz.pantallas.PantallaApps
import hn.avisa.interfaz.pantallas.PantallaAsistente
import hn.avisa.interfaz.pantallas.PantallaRecordatorios
import hn.avisa.interfaz.tema.TemaAvisa

private enum class Seccion(val titulo: String, val icono: ImageVector) {
    ASISTENTE("Avisa", Icons.Filled.AutoAwesome),
    RECORDATORIOS("Pendientes", Icons.Filled.Notifications),
    APPS("Apps", Icons.Filled.Apps),
    AJUSTES("Ajustes", Icons.Filled.Settings),
}

class ActividadPrincipal : ComponentActivity() {

    private val pedirNotificaciones = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pedirNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            TemaAvisa {
                var seccion by rememberSaveable { mutableIntStateOf(0) }
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            Seccion.entries.forEachIndexed { i, s ->
                                NavigationBarItem(
                                    selected = seccion == i,
                                    onClick = { seccion = i },
                                    icon = { Icon(s.icono, contentDescription = null) },
                                    label = { Text(s.titulo) },
                                )
                            }
                        }
                    },
                ) { relleno ->
                    val modificador = Modifier.padding(relleno)
                    when (Seccion.entries[seccion]) {
                        Seccion.ASISTENTE -> PantallaAsistente(modificador)
                        Seccion.RECORDATORIOS -> PantallaRecordatorios(modificador)
                        Seccion.APPS -> PantallaApps(modificador)
                        Seccion.AJUSTES -> PantallaAjustes(modificador)
                    }
                }
            }
        }
    }
}
