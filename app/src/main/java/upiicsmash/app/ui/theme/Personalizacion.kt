package upiicsmash.app

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

const val FONDO_PROPIO = "propio"

data class Marco(val id: String, val nombre: String, val colores: List<Color>)

object Marcos {
    val ninguno = Marco("ninguno", "Sin marco", emptyList())
    val guinda = Marco("guinda", "Guinda IPN", listOf(Color(0xFF7B1E3A)))
    val dorado = Marco(
        "dorado", "Dorado",
        listOf(Color(0xFFFFD54F), Color(0xFFFF8F00), Color(0xFFFFD54F))
    )
    val plata = Marco(
        "plata", "Plata",
        listOf(Color(0xFFE0E0E0), Color(0xFF757575), Color(0xFFE0E0E0))
    )
    val arcoiris = Marco(
        "arcoiris", "Arcoíris",
        listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta)
    )
    val fuego = Marco(
        "fuego", "Fuego",
        listOf(Color(0xFFD50000), Color(0xFFFF6D00), Color(0xFFFFD600), Color(0xFFFF6D00))
    )
    val hielo = Marco(
        "hielo", "Hielo",
        listOf(Color(0xFF80DEEA), Color(0xFF1565C0), Color(0xFFE1F5FE), Color(0xFF80DEEA))
    )

    val todos = listOf(ninguno, guinda, dorado, plata, arcoiris, fuego, hielo)

    val ado = Marco(
        "ado", "Ado",
        listOf(Color(0xFF2979FF), Color(0xFF000000), Color(0xFFFFFFFF), Color(0xFF000000))
    )
    val miku = Marco(
        "miku", "Hatsune Miku",
        listOf(Color(0xFF39C5BB), Color(0xFFFFFFFF), Color(0xFFE12885), Color(0xFFFFFFFF))
    )
    val teto = Marco(
        "teto", "Kasane Teto",
        listOf(Color(0xFFE5384F), Color(0xFFFFFFFF), Color(0xFF3A3A3A), Color(0xFFFFFFFF))
    )
    val sakura = Marco(
        "sakura", "Sakura",
        listOf(Color(0xFFF48FB1), Color(0xFFFFFFFF), Color(0xFFF06292), Color(0xFFFFFFFF))
    )
    val upiicsa = Marco(
        "upiicsa", "UPIICSA",
        listOf(Color(0xFF007A3D), Color(0xFFFFD600), Color(0xFF00A859), Color(0xFFFFD600))
    )
    val ipn = Marco(
        "ipn", "IPN",
        listOf(Color(0xFF7B1E3A), Color(0xFFFFFFFF), Color(0xFF5A1228), Color(0xFFFFFFFF))
    )

    fun opcion(id: String): Marco =
        (todos + ado + miku + teto + sakura + upiicsa + ipn).firstOrNull { it.id == id } ?: ninguno
}

data class Fondo(val id: String, val nombre: String, val colores: List<Color>)

object Fondos {
    val sin = Fondo("", "Sin fondo", emptyList())

    val todos = listOf(
        sin,
        Fondo("grad_guinda", "Guinda IPN", listOf(Color(0xFF7B1E3A), Color(0xFF3D0F1D))),
        Fondo("grad_noche", "Noche", listOf(Color(0xFF1A237E), Color(0xFF000000))),
        Fondo("grad_atardecer", "Atardecer", listOf(Color(0xFFFF7043), Color(0xFF6A1B9A))),
        Fondo("grad_oceano", "Océano", listOf(Color(0xFF00ACC1), Color(0xFF0D47A1))),
        Fondo("grad_bosque", "Bosque", listOf(Color(0xFF66BB6A), Color(0xFF1B5E20))),
        Fondo("fondo_1", "Imagen 1", emptyList()),
        Fondo("fondo_2", "Imagen 2", emptyList()),
        Fondo("fondo_3", "Imagen 3", emptyList()),
        Fondo("fondo_4", "Imagen 4", emptyList()),
        Fondo("fondo_5", "Imagen 5", emptyList()),
        Fondo("fondo_6", "Imagen 6", emptyList())
    )

    fun opcion(id: String): Fondo = todos.firstOrNull { it.id == id } ?: sin

    fun nombre(id: String): String = if (id == FONDO_PROPIO) "Mi imagen" else opcion(id).nombre
}

private fun pincelMarco(marco: Marco): Brush =
    if (marco.colores.size == 1) {
        SolidColor(marco.colores[0])
    } else {
        Brush.sweepGradient(marco.colores + marco.colores.first())
    }

@Composable
fun FotoConMarco(modelo: Any?, tamano: Dp, marcoId: String, modifier: Modifier = Modifier) {
    val marco = Marcos.opcion(marcoId)
    if (marco.colores.isEmpty()) {
        FotoPerfil(modelo, tamano, modifier)
    } else {
        val grosor = tamano / 16
        Box(
            modifier = modifier
                .border(grosor, pincelMarco(marco), CircleShape)
                .padding(grosor)
        ) {
            FotoPerfil(modelo, tamano)
        }
    }
}

@Composable
fun MuestraMarco(marco: Marco, tamano: Dp) {
    val pincel = if (marco.colores.isEmpty()) SolidColor(Color.Gray) else pincelMarco(marco)
    val grosor = if (marco.colores.isEmpty()) 1.dp else 4.dp
    Box(modifier = Modifier.size(tamano).border(grosor, pincel, CircleShape))
}

@Composable
private fun FondoGris(modifier: Modifier) {
    Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant))
}

@Composable
private fun FondoImagenPropia(imagen: Any?, modifier: Modifier) {
    when {
        imagen is String && imagen.isNotEmpty() -> {
            val bitmap = remember(imagen) {
                try {
                    val bytes = Base64.decode(imagen, Base64.NO_WRAP)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } catch (e: Exception) {
                    null
                }
            }
            if (bitmap == null) {
                FondoGris(modifier)
            } else {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Mi imagen de fondo",
                    contentScale = ContentScale.Crop,
                    modifier = modifier
                )
            }
        }

        imagen != null && imagen !is String -> {
            AsyncImage(
                model = imagen,
                contentDescription = "Mi imagen de fondo",
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }

        else -> FondoGris(modifier)
    }
}

@Composable
fun FondoPerfil(fondoId: String, modifier: Modifier = Modifier, imagenPropia: Any? = null) {
    val context = LocalContext.current
    val fondo = Fondos.opcion(fondoId)
    val recurso = remember(fondoId) {
        if (fondoId != FONDO_PROPIO && fondo.colores.isEmpty() && fondoId.isNotEmpty()) {
            context.resources.getIdentifier(
                fondoId.substringBeforeLast('.'),
                "drawable",
                context.packageName
            )
        } else {
            0
        }
    }
    when {
        fondoId == FONDO_PROPIO -> FondoImagenPropia(imagenPropia, modifier)

        fondo.colores.isNotEmpty() -> {
            Box(modifier = modifier.background(Brush.verticalGradient(fondo.colores)))
        }

        recurso != 0 -> {
            AsyncImage(
                model = recurso,
                contentDescription = fondo.nombre,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }

        else -> FondoGris(modifier)
    }
}

@Composable
fun EncabezadoPerfil(foto: Any?, marcoId: String, fondoId: String, fondoPropio: Any? = null) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        FondoPerfil(
            fondoId = fondoId,
            imagenPropia = fondoPropio,
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
        )
        FotoConMarco(
            modelo = foto,
            tamano = 120.dp,
            marcoId = marcoId,
            modifier = Modifier.offset(y = 60.dp)
        )
    }
    Spacer(Modifier.height(60.dp))
}

@Composable
fun SelectorMarco(
    marcoId: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    val actual = Marcos.opcion(marcoId)
    Box(modifier = modifier) {
        OutlinedTextField(
            value = actual.nombre,
            onValueChange = {},
            readOnly = true,
            label = { Text("Marco de la foto") },
            leadingIcon = { MuestraMarco(actual, 28.dp) },
            trailingIcon = {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir marco")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            Marcos.todos.forEach { marco ->
                DropdownMenuItem(
                    text = { Text(marco.nombre) },
                    leadingIcon = { MuestraMarco(marco, 28.dp) },
                    onClick = {
                        onCambio(marco.id)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
fun SelectorFondo(
    fondoId: String,
    imagenPropia: Any?,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = Fondos.nombre(fondoId),
            onValueChange = {},
            readOnly = true,
            label = { Text("Fondo del perfil") },
            leadingIcon = {
                FondoPerfil(
                    fondoId = fondoId,
                    imagenPropia = imagenPropia,
                    modifier = Modifier
                        .size(40.dp, 28.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            },
            trailingIcon = {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir fondo")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false },
            modifier = Modifier.heightIn(max = 320.dp)
        ) {
            Fondos.todos.forEach { fondo ->
                DropdownMenuItem(
                    text = { Text(fondo.nombre) },
                    leadingIcon = {
                        FondoPerfil(
                            fondoId = fondo.id,
                            modifier = Modifier
                                .size(40.dp, 28.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                    },
                    onClick = {
                        onCambio(fondo.id)
                        expandido = false
                    }
                )
            }
        }
    }
}