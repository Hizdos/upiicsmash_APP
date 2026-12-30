package upiicsmash.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class Apartado(val id: String, val nombre: String)

object Apartados {
    val todos = listOf(
        Apartado("nickname", "Nickname"),
        Apartado("nombre", "Nombre real"),
        Apartado("boleta", "Boleta / Externo"),
        Apartado("carrera", "Carrera"),
        Apartado("correo", "Correo electrónico"),
        Apartado("telefono", "Teléfono"),
        Apartado("posicion", "Posición en el torneo"),
        Apartado("procedencia", "Procedencia"),
        Apartado("estado", "Estado"),
        Apartado("personaje", "Personaje principal")
    )

    val ordenBase = todos.map { it.id }

    fun nombre(id: String): String = todos.firstOrNull { it.id == id }?.nombre ?: id
}

data class ConfigTarjeta(
    val orden: List<String> = Apartados.ordenBase,
    val ocultos: Set<String> = setOf("personaje", "correo", "telefono"),
    val fuente: String = "sans",
    val escala: String = "normal",
    val velo: Int = 35,
    val fotoAlFinal: Boolean = false
) {
    fun aJson(): String = JSONObject()
        .put("orden", JSONArray(orden))
        .put("ocultos", JSONArray(ocultos.toList()))
        .put("fuente", fuente)
        .put("escala", escala)
        .put("velo", velo)
        .put("fotoAlFinal", fotoAlFinal)
        .toString()

    companion object {
        fun desdeJson(texto: String): ConfigTarjeta {
            if (texto.isBlank()) return ConfigTarjeta()
            return try {
                val o = JSONObject(texto)
                val orden = mutableListOf<String>()
                val arregloOrden = o.optJSONArray("orden")
                if (arregloOrden != null) {
                    for (i in 0 until arregloOrden.length()) {
                        val id = arregloOrden.optString(i)
                        if (id in Apartados.ordenBase && id !in orden) orden.add(id)
                    }
                }
                for (id in Apartados.ordenBase) {
                    if (id !in orden) orden.add(id)
                }
                val ocultos = if (o.has("ocultos")) {
                    val conjunto = mutableSetOf<String>()
                    val arregloOcultos = o.optJSONArray("ocultos")
                    if (arregloOcultos != null) {
                        for (i in 0 until arregloOcultos.length()) conjunto.add(arregloOcultos.optString(i))
                    }
                    conjunto
                } else {
                    setOf("personaje", "correo", "telefono")
                }
                ConfigTarjeta(
                    orden = orden,
                    ocultos = ocultos,
                    fuente = o.optString("fuente", "sans").ifEmpty { "sans" },
                    escala = o.optString("escala", "normal").ifEmpty { "normal" },
                    velo = o.optInt("velo", 35).coerceIn(0, 80),
                    fotoAlFinal = o.optBoolean("fotoAlFinal", false)
                )
            } catch (e: Exception) {
                ConfigTarjeta()
            }
        }
    }
}

private fun valorEscala(id: String): Float = when (id) {
    "pequena" -> 0.85f
    "grande" -> 1.2f
    else -> 1f
}

private fun intercambiar(lista: List<String>, i: Int, j: Int): List<String> {
    val copia = lista.toMutableList()
    val auxiliar = copia[i]
    copia[i] = copia[j]
    copia[j] = auxiliar
    return copia
}

@Composable
fun familiaFuente(id: String): FontFamily {
    val context = LocalContext.current
    return remember(id) {
        when (id) {
            "sans" -> FontFamily.SansSerif
            "serif" -> FontFamily.Serif
            "mono" -> FontFamily.Monospace
            "cursiva" -> FontFamily.Cursive
            else -> {
                val recurso = context.resources.getIdentifier(id, "font", context.packageName)
                if (recurso != 0) FontFamily(Font(recurso)) else FontFamily.Default
            }
        }
    }
}

@Composable
fun opcionesFuente(): List<Pair<String, String>> {
    val context = LocalContext.current
    return remember {
        val base = listOf(
            "sans" to "Sans-serif",
            "serif" to "Serif",
            "mono" to "Monoespaciada",
            "cursiva" to "Cursiva"
        )
        val propias = (1..3).mapNotNull { numero ->
            val id = "fuente_$numero"
            if (context.resources.getIdentifier(id, "font", context.packageName) != 0) {
                id to "Mi fuente $numero"
            } else {
                null
            }
        }
        base + propias
    }
}

object TarjetaRepository {
    private const val MAX_BYTES = 3 * 1024 * 1024
    private const val MAX_ORIGINAL = 30L * 1024 * 1024

    fun urlFondo(archivo: String): String = "${ServidorPc.URL_BASE}/fondos-tarjeta/$archivo"

    private fun mensajeDe(conexion: HttpURLConnection): String {
        val texto = try {
            conexion.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
        } catch (e: Exception) {
            ""
        }
        return try {
            JSONObject(texto).optString("error").ifEmpty { "Error ${conexion.responseCode}" }
        } catch (e: Exception) {
            "Error ${conexion.responseCode}"
        }
    }

    private fun esGif(bytes: ByteArray): Boolean =
        bytes.size >= 4 &&
                bytes[0] == 'G'.code.toByte() &&
                bytes[1] == 'I'.code.toByte() &&
                bytes[2] == 'F'.code.toByte() &&
                bytes[3] == '8'.code.toByte()

    private fun reducirImagen(bytes: ByteArray): ByteArray {
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, limites)
        if (limites.outWidth <= 0 || limites.outHeight <= 0) throw Exception("La imagen no es válida")
        var muestra = 1
        while (limites.outWidth / muestra > 2160 || limites.outHeight / muestra > 2160) {
            muestra *= 2
        }
        val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opciones)
            ?: throw Exception("No se pudo leer la imagen")
        val escala = 1080f / max(original.width, original.height)
        val reducida = if (escala < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * escala).toInt().coerceAtLeast(1),
                (original.height * escala).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }
        val salida = ByteArrayOutputStream()
        reducida.compress(Bitmap.CompressFormat.JPEG, 80, salida)
        return salida.toByteArray()
    }

    suspend fun subirFondo(context: Context, boleta: String, uri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                var tamano = -1L
                resolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val indice = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (indice >= 0 && !cursor.isNull(indice)) tamano = cursor.getLong(indice)
                    }
                }
                if (tamano > MAX_ORIGINAL) throw Exception("El archivo es demasiado grande")
                val original = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw Exception("No se pudo leer el archivo")

                val gif = esGif(original)
                val cuerpo = if (gif) {
                    if (original.size > MAX_BYTES) throw Exception("El GIF pesa más de 3 MB, usa uno más pequeño")
                    original
                } else {
                    reducirImagen(original)
                }
                if (cuerpo.size > MAX_BYTES) throw Exception("La imagen pesa más de 3 MB")
                val extension = if (gif) "gif" else "jpg"

                val conexion = URL("${ServidorPc.URL_BASE}/miembros/$boleta/fondo-tarjeta?ext=$extension")
                    .openConnection() as HttpURLConnection
                try {
                    conexion.requestMethod = "POST"
                    conexion.connectTimeout = 5000
                    conexion.readTimeout = 30000
                    conexion.doOutput = true
                    conexion.setFixedLengthStreamingMode(cuerpo.size)
                    conexion.setRequestProperty("Content-Type", "application/octet-stream")
                    conexion.outputStream.use { it.write(cuerpo) }
                    if (conexion.responseCode !in 200..299) throw Exception(mensajeDe(conexion))
                } finally {
                    conexion.disconnect()
                }
            }
        }

    suspend fun quitarFondo(boleta: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conexion = URL("${ServidorPc.URL_BASE}/miembros/$boleta/fondo-tarjeta")
                    .openConnection() as HttpURLConnection
                try {
                    conexion.requestMethod = "DELETE"
                    conexion.connectTimeout = 5000
                    conexion.readTimeout = 10000
                    if (conexion.responseCode !in 200..299) throw Exception(mensajeDe(conexion))
                } finally {
                    conexion.disconnect()
                }
            }
        }
}

@Composable
private fun LineaPunto(texto: String, colorPunto: Color, estilo: TextStyle, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PuntoColor(colorPunto)
        Spacer(Modifier.width(6.dp))
        Text(text = texto, style = estilo, color = color)
    }
}

@Composable
private fun LineaApartado(
    id: String,
    miembro: Miembro,
    familia: FontFamily,
    escala: Float,
    color: Color
) {
    fun estilo(tamano: Float) = TextStyle(fontFamily = familia, fontSize = (tamano * escala).sp)

    when (id) {
        "nickname" -> Text(
            text = miembro.nickname,
            style = estilo(18f),
            color = color,
            fontWeight = FontWeight.Bold
        )

        "nombre" -> Text(text = miembro.nombreReal, style = estilo(14f), color = color)

        "boleta" -> Text(
            text = if (Validacion.esExterno(miembro)) {
                "Alumno externo al IPN"
            } else {
                "Boleta: ${miembro.boleta}"
            },
            style = estilo(13f),
            color = color
        )

        "correo" -> if (miembro.mostrarCorreo && miembro.correo.isNotEmpty()) {
            Text(text = miembro.correo, style = estilo(13f), color = color)
        }

        "telefono" -> if (miembro.mostrarTelefono && miembro.telefono.isNotEmpty()) {
            Text(text = miembro.telefono, style = estilo(13f), color = color)
        }

        "carrera" -> if (miembro.carrera.isNotEmpty()) {
            Text(text = miembro.carrera, style = estilo(13f), color = color)
        }

        "posicion" -> Text(
            text = if (miembro.posicionUltimoTorneo > 0) {
                "Posición último torneo: ${miembro.posicionUltimoTorneo}"
            } else {
                "Sin posición registrada"
            },
            style = estilo(13f),
            color = color
        )

        "procedencia" -> Procedencias.opcion(miembro.procedencia)?.let { procedencia ->
            LineaPunto(procedencia.nombre, procedencia.color, estilo(13f), color)
        }

        "estado" -> LineaPunto(
            texto = Estados.texto(miembro),
            colorPunto = Estados.opcion(Estados.efectivo(miembro)).color,
            estilo = estilo(13f),
            color = color
        )

        "personaje" -> if (miembro.personajePrincipal.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ImagenPersonaje(miembro.personajePrincipal, 28.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = Personajes.nombrePorId(miembro.personajePrincipal),
                    style = estilo(13f),
                    color = color
                )
            }
        }
    }
}

@Composable
fun TarjetaMiembroPersonalizada(
    miembro: Miembro,
    onClick: () -> Unit,
    fondoLocal: Any? = null,
    ignorarFondoRemoto: Boolean = false
) {
    val config = remember(miembro.tarjeta) { ConfigTarjeta.desdeJson(miembro.tarjeta) }
    val familia = familiaFuente(config.fuente)
    val escala = valorEscala(config.escala)
    val fondo: Any? = when {
        fondoLocal != null -> fondoLocal
        !ignorarFondoRemoto && miembro.tarjetaFondo.isNotEmpty() ->
            TarjetaRepository.urlFondo(miembro.tarjetaFondo)
        else -> null
    }
    val marcoId = Temas.opcion(miembro.tema)?.marco ?: miembro.marco

    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        val colorTexto = if (fondo != null) Color.White else LocalContentColor.current
        Box {
            if (fondo != null) {
                AsyncImage(
                    model = fondo,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = config.velo / 100f))
                )
            }
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!config.fotoAlFinal) {
                    FotoConMarco(miembro.fotoUrl, 64.dp, marcoId)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    config.orden.filter { it !in config.ocultos }.forEach { id ->
                        LineaApartado(id, miembro, familia, escala, colorTexto)
                    }
                }
                if (config.fotoAlFinal) {
                    FotoConMarco(miembro.fotoUrl, 64.dp, marcoId)
                }
            }
        }
    }
}

@Composable
private fun SelectorOpciones(
    titulo: String,
    seleccionado: String,
    opciones: List<Pair<String, String>>,
    onCambio: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandido by remember { mutableStateOf(false) }
    val nombre = opciones.firstOrNull { it.first == seleccionado }?.second
        ?: opciones.firstOrNull()?.second.orEmpty()
    Box(modifier = modifier) {
        OutlinedTextField(
            value = nombre,
            onValueChange = {},
            readOnly = true,
            label = { Text(titulo) },
            trailingIcon = {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir $titulo")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opciones.forEach { (id, texto) ->
                DropdownMenuItem(
                    text = { Text(texto) },
                    onClick = {
                        onCambio(id)
                        expandido = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalizarTarjetaScreen(navController: NavController, boleta: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val flujo = remember(boleta) { MiembrosRepository.observarMiembro(boleta) }
    val miembro by flujo.collectAsState(initial = null)
    val actual: Miembro? = miembro
    var json by rememberSaveable { mutableStateOf<String?>(null) }
    var fondoNuevo by rememberSaveable { mutableStateOf<Uri?>(null) }
    var quitarFondo by rememberSaveable { mutableStateOf(false) }
    var ocupado by remember { mutableStateOf(false) }
    val puedeEditar = Sesion.esAdmin || Sesion.boleta == boleta
    val fuentes = opcionesFuente()

    LaunchedEffect(actual != null) {
        if (json == null && actual != null) json = actual.tarjeta
    }

    val selector = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            fondoNuevo = uri
            quitarFondo = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Personalizar tarjeta") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        val textoJson = json
        if (actual == null || textoJson == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Cargando...")
            }
        } else if (!puedeEditar) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Solo el dueño del perfil o el administrador pueden personalizar la tarjeta")
            }
        } else {
            val config = ConfigTarjeta.desdeJson(textoJson)
            val vista = actual.copy(tarjeta = textoJson)
            val conFondo = fondoNuevo != null || (!quitarFondo && actual.tarjetaFondo.isNotEmpty())

            fun cambiar(nueva: ConfigTarjeta) {
                json = nueva.aJson()
            }

            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Vista previa",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                TarjetaMiembroPersonalizada(
                    miembro = vista,
                    onClick = {},
                    fondoLocal = fondoNuevo,
                    ignorarFondoRemoto = quitarFondo
                )

                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Apartados", fontWeight = FontWeight.Bold)
                    config.orden.forEachIndexed { indice, id ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Switch(
                                checked = id !in config.ocultos,
                                onCheckedChange = { visible ->
                                    cambiar(
                                        config.copy(
                                            ocultos = if (visible) config.ocultos - id else config.ocultos + id
                                        )
                                    )
                                }
                            )
                            Text(
                                text = Apartados.nombre(id),
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp)
                            )
                            IconButton(
                                enabled = indice > 0,
                                onClick = {
                                    cambiar(config.copy(orden = intercambiar(config.orden, indice, indice - 1)))
                                }
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Subir")
                            }
                            IconButton(
                                enabled = indice < config.orden.lastIndex,
                                onClick = {
                                    cambiar(config.copy(orden = intercambiar(config.orden, indice, indice + 1)))
                                }
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Bajar")
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Switch(
                            checked = config.fotoAlFinal,
                            onCheckedChange = { cambiar(config.copy(fotoAlFinal = it)) }
                        )
                        Text(
                            text = "Foto al final de la tarjeta",
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }

                    SelectorOpciones(
                        titulo = "Tipo de letra",
                        seleccionado = config.fuente,
                        opciones = fuentes,
                        onCambio = { cambiar(config.copy(fuente = it)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SelectorOpciones(
                        titulo = "Tamaño del texto",
                        seleccionado = config.escala,
                        opciones = listOf("pequena" to "Pequeño", "normal" to "Normal", "grande" to "Grande"),
                        onCambio = { cambiar(config.copy(escala = it)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text(text = "Fondo", fontWeight = FontWeight.Bold)
                    Button(
                        enabled = !ocupado,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            selector.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text("Subir imagen o GIF")
                    }
                    if (conFondo) {
                        OutlinedButton(
                            enabled = !ocupado,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                fondoNuevo = null
                                quitarFondo = true
                            }
                        ) {
                            Text("Quitar fondo")
                        }
                        Text("Oscurecer el fondo: ${config.velo}%")
                        Slider(
                            value = config.velo.toFloat(),
                            onValueChange = { cambiar(config.copy(velo = it.toInt())) },
                            valueRange = 0f..80f
                        )
                    }
                    Text("Imágenes y GIF de hasta 3 MB. Las imágenes grandes se reducen solas.")

                    Button(
                        enabled = !ocupado,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val uriFondo = fondoNuevo
                            val quitar = quitarFondo
                            ocupado = true
                            scope.launch {
                                val resultado = when {
                                    uriFondo != null -> TarjetaRepository.subirFondo(context, boleta, uriFondo)
                                    quitar -> TarjetaRepository.quitarFondo(boleta)
                                    else -> Result.success(Unit)
                                }
                                if (resultado.isFailure) {
                                    ocupado = false
                                    Toast.makeText(
                                        context,
                                        resultado.exceptionOrNull()?.message ?: "No se pudo guardar el fondo",
                                        Toast.LENGTH_LONG
                                    ).show()
                                    return@launch
                                }
                                MiembrosRepository.modificar(
                                    boleta = boleta,
                                    cambios = mapOf("tarjeta" to textoJson),
                                    nuevaFoto = null,
                                    nuevoFondo = null,
                                    onOk = {
                                        ocupado = false
                                        Toast.makeText(context, "Tarjeta guardada", Toast.LENGTH_SHORT).show()
                                        navController.popBackStack()
                                    },
                                    onError = { error ->
                                        ocupado = false
                                        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                    }
                                )
                            }
                        }
                    ) {
                        Text(if (ocupado) "Guardando..." else "Guardar")
                    }
                    OutlinedButton(
                        enabled = !ocupado,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { navController.popBackStack() }
                    ) {
                        Text("Cancelar")
                    }
                }
            }
        }
    }
}