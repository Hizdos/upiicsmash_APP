package upiicsmash.app

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun FotoPerfil(modelo: Any?, tamano: Dp, modifier: Modifier = Modifier) {
    val forma = modifier
        .size(tamano)
        .clip(CircleShape)

    when {
        modelo == null || modelo == "" -> {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Sin foto",
                modifier = forma
            )
        }

        modelo is String -> {
            val bitmap = remember(modelo) {
                try {
                    val bytes = Base64.decode(modelo, Base64.NO_WRAP)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                } catch (e: Exception) {
                    null
                }
            }
            if (bitmap == null) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Sin foto",
                    modifier = forma
                )
            } else {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = forma
                )
            }
        }

        else -> {
            AsyncImage(
                model = modelo,
                contentDescription = "Foto de perfil",
                contentScale = ContentScale.Crop,
                modifier = forma
            )
        }
    }
}

@Composable
fun ImagenPersonaje(id: String, tamano: Dp, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val recurso = remember(id) {
        if (id.isEmpty()) {
            0
        } else {
            context.resources.getIdentifier(id.substringBeforeLast('.'), "drawable", context.packageName)
        }
    }
    if (recurso == 0) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = "Sin imagen",
            modifier = modifier.size(tamano)
        )
    } else {
        AsyncImage(
            model = recurso,
            contentDescription = Personajes.nombrePorId(id),
            contentScale = ContentScale.Fit,
            modifier = modifier.size(tamano)
        )
    }
}

@Composable
fun PuntoColor(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Composable
fun EtiquetaPunto(texto: String, color: Color, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        PuntoColor(color)
        Spacer(Modifier.width(6.dp))
        Text(text = texto)
    }
}

@Composable
fun SelectorCarrera(
    carrera: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = carrera,
            onValueChange = {},
            readOnly = true,
            label = { Text("Carrera") },
            trailingIcon = {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir carrera")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            Validacion.carreras.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onCambio(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
fun SelectorPersonaje(
    personajeId: String,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = Personajes.nombrePorId(personajeId),
            onValueChange = {},
            readOnly = true,
            label = { Text("Personaje principal") },
            leadingIcon = if (personajeId.isEmpty()) {
                null
            } else {
                { ImagenPersonaje(personajeId, 32.dp) }
            },
            trailingIcon = {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir personaje")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false },
            modifier = Modifier.heightIn(max = 320.dp)
        ) {
            Personajes.lista.forEach { personaje ->
                DropdownMenuItem(
                    text = { Text(personaje.nombre) },
                    leadingIcon = { ImagenPersonaje(personaje.id, 32.dp) },
                    onClick = {
                        onCambio(personaje.id)
                        expandido = false
                    }
                )
            }
        }
    }
}

@Composable
fun SelectorEtiqueta(
    titulo: String,
    seleccionado: String,
    opciones: List<OpcionEtiqueta>,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    val actual = opciones.firstOrNull { it.id == seleccionado }
    Box(modifier = modifier) {
        OutlinedTextField(
            value = actual?.nombre ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(titulo) },
            leadingIcon = if (actual == null) {
                null
            } else {
                { PuntoColor(actual.color) }
            },
            trailingIcon = {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir $titulo")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion.nombre) },
                    leadingIcon = { PuntoColor(opcion.color) },
                    onClick = {
                        onCambio(opcion.id)
                        expandido = false
                    }
                )
            }
        }
    }
}