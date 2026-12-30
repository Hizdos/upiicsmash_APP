package upiicsmash.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

data class PistaTema(val archivo: String, val titulo: String)

data class Tema(
    val id: String,
    val nombre: String,
    val colores: List<Color>,
    val acento: Color,
    val texto: Color,
    val oscuro: Boolean,
    val marco: String,
    val pistas: List<PistaTema>
)

object Temas {
    val ado = Tema(
        id = "ado",
        nombre = "Ado",
        colores = listOf(Color(0xFF000000), Color(0xFF071634), Color(0xFF0D2B6B)),
        acento = Color(0xFF2979FF),
        texto = Color.White,
        oscuro = true,
        marco = "ado",
        pistas = listOf(
            PistaTema("patient_a", "Patient A"),
            PistaTema("mirror", "Mirror"),
            PistaTema("aishite", "Aishite"),
            PistaTema("azura_chan", "Asura-Chan"),
            PistaTema("aiaia", "Aiaia"),
            PistaTema("show", "Show"),
            PistaTema("rule", "Rule"),
            PistaTema("cap", "Crime and pushment")
        )
    )

    val miku = Tema(
        id = "miku",
        nombre = "Hatsune Miku",
        colores = listOf(Color(0xFFE6FBF8), Color(0xFF8EE3DA), Color(0xFF39C5BB)),
        acento = Color(0xFF14948A),
        texto = Color(0xFF053B37),
        oscuro = false,
        marco = "miku",
        pistas = listOf(
            PistaTema("miku_1", "Canción 1"),
            PistaTema("miku_2", "Canción 2"),
            PistaTema("miku_3", "Canción 3"),
            PistaTema("miku_4", "Canción 4"),
            PistaTema("miku_5", "Canción 5")
        )
    )

    val teto = Tema(
        id = "teto",
        nombre = "Kasane Teto",
        colores = listOf(Color(0xFF1B0A0D), Color(0xFF4A111B), Color(0xFF7A1B2B)),
        acento = Color(0xFFE5384F),
        texto = Color.White,
        oscuro = true,
        marco = "teto",
        pistas = listOf(
            PistaTema("teto_1", "Canción 1"),
            PistaTema("teto_2", "Canción 2"),
            PistaTema("teto_3", "Canción 3"),
            PistaTema("teto_4", "Canción 4"),
            PistaTema("teto_5", "Canción 5")
        )
    )

    val sakura = Tema(
        id = "sakura",
        nombre = "Sakura",
        colores = listOf(Color(0xFFFFF0F5), Color(0xFFF8BBD0)),
        acento = Color(0xFFD81B60),
        texto = Color(0xFF4A1F2E),
        oscuro = false,
        marco = "sakura",
        pistas = emptyList()
    )

    val upiicsa = Tema(
        id = "upiicsa",
        nombre = "UPIICSA",
        colores = listOf(Color(0xFFF2FBF4), Color(0xFFD6F2DC), Color(0xFFFFF3B0)),
        acento = Color(0xFF007A3D),
        texto = Color(0xFF0B3D20),
        oscuro = false,
        marco = "upiicsa",
        pistas = emptyList()
    )

    val ipn = Tema(
        id = "ipn",
        nombre = "IPN",
        colores = listOf(Color(0xFF2A0914), Color(0xFF541328), Color(0xFF7B1E3A)),
        acento = Color(0xFFB52B52),
        texto = Color.White,
        oscuro = true,
        marco = "ipn",
        pistas = emptyList()
    )

    val todos = listOf(ado, miku, teto, sakura, upiicsa, ipn)

    fun opcion(id: String): Tema? = todos.firstOrNull { it.id == id }
}

@Composable
fun ContenedorTema(
    tema: Tema?,
    modifier: Modifier = Modifier,
    fondoTransparente: Boolean = false,
    contenido: @Composable () -> Unit
) {
    if (tema == null) {
        Surface(
            modifier = modifier,
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            contenido()
        }
    } else {
        val fondo = if (fondoTransparente) Color.Transparent else tema.colores.first()
        val esquema = if (tema.oscuro) {
            darkColorScheme(
                primary = tema.acento,
                onPrimary = Color.White,
                secondary = tema.acento,
                surface = tema.colores.first(),
                onSurface = tema.texto,
                background = fondo,
                onBackground = tema.texto,
                outline = tema.texto.copy(alpha = 0.5f)
            )
        } else {
            lightColorScheme(
                primary = tema.acento,
                onPrimary = Color.White,
                secondary = tema.acento,
                surface = tema.colores.first(),
                onSurface = tema.texto,
                background = fondo,
                onBackground = tema.texto,
                outline = tema.texto.copy(alpha = 0.5f)
            )
        }
        MaterialTheme(
            colorScheme = esquema,
            typography = MaterialTheme.typography,
            shapes = MaterialTheme.shapes
        ) {
            Surface(
                modifier = modifier.background(Brush.verticalGradient(tema.colores)),
                color = Color.Transparent,
                contentColor = tema.texto
            ) {
                contenido()
            }
        }
    }
}

@Composable
fun FondoTema(tema: Tema, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val recurso = remember(tema.id) {
        context.resources.getIdentifier("tema_${tema.id}", "drawable", context.packageName)
    }
    if (recurso != 0) {
        AsyncImage(
            model = recurso,
            contentDescription = tema.nombre,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(Brush.verticalGradient(tema.colores)))
    }
}

@Composable
fun EncabezadoConTema(foto: Any?, tema: Tema) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        FondoTema(
            tema = tema,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
        )
        FotoConMarco(
            modelo = foto,
            tamano = 120.dp,
            marcoId = tema.marco,
            modifier = Modifier.offset(y = 60.dp)
        )
    }
    Spacer(Modifier.height(60.dp))
}

@Composable
private fun MuestraTema(tema: Tema?) {
    val modificador = Modifier
        .size(40.dp, 28.dp)
        .clip(RoundedCornerShape(4.dp))
    if (tema == null) {
        Box(modifier = modificador.background(Color.Gray))
    } else {
        Box(modifier = modificador.background(Brush.horizontalGradient(tema.colores)))
    }
}

@Composable
fun SelectorTema(
    temaId: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    val actual = Temas.opcion(temaId)
    Box(modifier = modifier) {
        OutlinedTextField(
            value = actual?.nombre ?: "Sin tema",
            onValueChange = {},
            readOnly = true,
            label = { Text("Tema especial") },
            leadingIcon = { MuestraTema(actual) },
            trailingIcon = {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir tema")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            DropdownMenuItem(
                text = { Text("Sin tema") },
                leadingIcon = { MuestraTema(null) },
                onClick = {
                    onCambio("")
                    expandido = false
                }
            )
            Temas.todos.forEach { tema ->
                DropdownMenuItem(
                    text = { Text(tema.nombre) },
                    leadingIcon = { MuestraTema(tema) },
                    onClick = {
                        onCambio(tema.id)
                        expandido = false
                    }
                )
            }
        }
    }
}