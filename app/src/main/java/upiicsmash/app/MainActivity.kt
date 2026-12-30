package upiicsmash.app

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import coil.Coil
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import upiicsmash.app.ui.theme.UpiicsmashTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CacheLocal.iniciar(applicationContext)
        Preferencias.iniciar(applicationContext)
        ServidorPc.iniciar(applicationContext)
        MiembrosRepository.contexto = applicationContext
        Coil.setImageLoader(
            ImageLoader.Builder(applicationContext)
                .components {
                    if (Build.VERSION.SDK_INT >= 28) {
                        add(ImageDecoderDecoder.Factory())
                    } else {
                        add(GifDecoder.Factory())
                    }
                }
                .build()
        )
        enableEdgeToEdge()
        setContent {
            val seleccion = Preferencias.tema
            val sistemaOscuro = isSystemInDarkTheme()
            val temaEspecial = Temas.opcion(seleccion)
            val oscuro = when {
                temaEspecial != null -> temaEspecial.oscuro
                seleccion == TemaApp.CLARO -> false
                seleccion == TemaApp.OSCURO -> true
                else -> sistemaOscuro
            }

            SideEffect {
                val controlador = WindowCompat.getInsetsController(window, window.decorView)
                controlador.isAppearanceLightStatusBars = !oscuro
                controlador.isAppearanceLightNavigationBars = !oscuro
            }

            UpiicsmashTheme(darkTheme = oscuro) {
                ContenedorTema(
                    tema = temaEspecial,
                    modifier = Modifier.fillMaxSize(),
                    fondoTransparente = true
                ) {
                    NavManager()
                }
            }
        }
    }
}