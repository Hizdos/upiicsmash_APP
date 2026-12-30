package upiicsmash.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class CancionSubida(val id: Int, val titulo: String, val artista: String, val portada: String)

class MetadatosAudio(val artista: String, val portada: Bitmap?)

class Carta(
    val id: String,
    val titulo: String,
    val artista: String,
    val portada: Bitmap?,
    val portadaRecurso: Int,
    val recursoAudio: Int,
    val url: String,
    val cancionId: Int
)

private fun escalar(original: Bitmap, lado: Int): Bitmap {
    val escala = lado.toFloat() / max(original.width, original.height)
    if (escala >= 1f) return original
    return Bitmap.createScaledBitmap(
        original,
        (original.width * escala).toInt().coerceAtLeast(1),
        (original.height * escala).toInt().coerceAtLeast(1),
        true
    )
}

private fun reducirBitmap(bytes: ByteArray, lado: Int): Bitmap? {
    val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, limites)
    if (limites.outWidth <= 0 || limites.outHeight <= 0) return null
    var muestra = 1
    while (limites.outWidth / muestra > lado * 2 || limites.outHeight / muestra > lado * 2) {
        muestra *= 2
    }
    val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
    val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opciones) ?: return null
    return escalar(original, lado)
}

private fun bitmapABase64(bitmap: Bitmap): String {
    val salida = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 75, salida)
    return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
}

private fun base64ABitmap(texto: String): Bitmap? {
    if (texto.isEmpty()) return null
    return try {
        val bytes = Base64.decode(texto, Base64.NO_WRAP)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    } catch (e: Exception) {
        null
    }
}

private fun leerImagenUri(context: Context, uri: Uri, lado: Int): Bitmap? {
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
    return reducirBitmap(bytes, lado)
}

private fun extraerMetadatos(configurar: (MediaMetadataRetriever) -> Unit): MetadatosAudio {
    val lector = MediaMetadataRetriever()
    return try {
        configurar(lector)
        var artista = lector.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST).orEmpty().trim()
        if (artista.isEmpty()) {
            artista = lector.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUMARTIST).orEmpty().trim()
        }
        val bytes = lector.embeddedPicture
        MetadatosAudio(artista, if (bytes != null) reducirBitmap(bytes, 256) else null)
    } catch (e: Exception) {
        MetadatosAudio("", null)
    } finally {
        try {
            lector.release()
        } catch (e: Exception) {
            // sin acción
        }
    }
}

object MusicaRepository {
    const val MAX_BYTES = 15L * 1024 * 1024
    const val MAX_CANCIONES = 5

    fun urlArchivo(id: Int): String = "${ServidorPc.URL_BASE}/musica/archivo/$id"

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

    suspend fun listar(boleta: String): Result<List<CancionSubida>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conexion = URL("${ServidorPc.URL_BASE}/musica/$boleta")
                    .openConnection() as HttpURLConnection
                try {
                    conexion.connectTimeout = 4000
                    conexion.readTimeout = 8000
                    val texto = conexion.inputStream.bufferedReader().use { it.readText() }
                    val arreglo = JSONArray(texto)
                    List(arreglo.length()) { indice ->
                        val objeto = arreglo.getJSONObject(indice)
                        CancionSubida(
                            id = objeto.getInt("id"),
                            titulo = objeto.optString("titulo"),
                            artista = objeto.optString("artista"),
                            portada = objeto.optString("portada")
                        )
                    }
                } finally {
                    conexion.disconnect()
                }
            }
        }

    private fun extension(tipo: String?, nombre: String): String {
        val porNombre = nombre.substringAfterLast('.', "").lowercase()
        if (porNombre in setOf("mp3", "m4a", "aac", "ogg", "wav", "flac")) return porNombre
        return when (tipo) {
            "audio/mp4", "audio/x-m4a" -> "m4a"
            "audio/aac" -> "aac"
            "audio/ogg" -> "ogg"
            "audio/wav", "audio/x-wav" -> "wav"
            "audio/flac" -> "flac"
            else -> "mp3"
        }
    }

    private fun enviarPortada(id: Int, bitmap: Bitmap) {
        val cuerpo = JSONObject().put("portada", bitmapABase64(bitmap)).toString()
        val conexion = URL("${ServidorPc.URL_BASE}/musica/cancion/$id/portada")
            .openConnection() as HttpURLConnection
        try {
            conexion.requestMethod = "PUT"
            conexion.connectTimeout = 5000
            conexion.readTimeout = 15000
            conexion.doOutput = true
            conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            conexion.outputStream.use { it.write(cuerpo.toByteArray(Charsets.UTF_8)) }
            if (conexion.responseCode !in 200..299) throw Exception(mensajeDe(conexion))
        } finally {
            conexion.disconnect()
        }
    }

    suspend fun subir(context: Context, boleta: String, uri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                var nombre = "Canción"
                var tamano = -1L
                resolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val indiceNombre = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        val indiceTamano = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (indiceNombre >= 0 && !cursor.isNull(indiceNombre)) {
                            nombre = cursor.getString(indiceNombre)
                        }
                        if (indiceTamano >= 0 && !cursor.isNull(indiceTamano)) {
                            tamano = cursor.getLong(indiceTamano)
                        }
                    }
                }
                if (tamano <= 0) throw Exception("No se pudo leer el tamaño del archivo")
                if (tamano > MAX_BYTES) throw Exception("La canción pesa más de 15 MB")

                val metadatos = extraerMetadatos { it.setDataSource(context, uri) }
                val titulo = nombre.substringBeforeLast('.').trim().take(40).ifEmpty { "Canción" }
                val artista = metadatos.artista.take(40)
                val ext = extension(resolver.getType(uri), nombre)
                val direccion = "${ServidorPc.URL_BASE}/musica/$boleta" +
                        "?titulo=${URLEncoder.encode(titulo, "UTF-8")}" +
                        "&artista=${URLEncoder.encode(artista, "UTF-8")}&ext=$ext"

                val conexion = URL(direccion).openConnection() as HttpURLConnection
                val idNuevo = try {
                    conexion.requestMethod = "POST"
                    conexion.connectTimeout = 5000
                    conexion.readTimeout = 60000
                    conexion.doOutput = true
                    conexion.setFixedLengthStreamingMode(tamano)
                    conexion.setRequestProperty("Content-Type", "application/octet-stream")
                    val entrada = resolver.openInputStream(uri)
                        ?: throw Exception("No se pudo abrir el archivo")
                    entrada.use { origen ->
                        conexion.outputStream.use { destino -> origen.copyTo(destino) }
                    }
                    if (conexion.responseCode !in 200..299) throw Exception(mensajeDe(conexion))
                    val respuesta = conexion.inputStream.bufferedReader().use { it.readText() }
                    JSONObject(respuesta).getInt("id")
                } finally {
                    conexion.disconnect()
                }

                val portada = metadatos.portada
                if (portada != null) {
                    try {
                        enviarPortada(idNuevo, portada)
                    } catch (e: Exception) {
                        // la canción ya se subió; la portada puede ponerse después
                    }
                }
            }
        }

    suspend fun ponerPortada(context: Context, id: Int, uri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bitmap = leerImagenUri(context, uri, 256)
                    ?: throw Exception("No se pudo leer la imagen")
                enviarPortada(id, bitmap)
            }
        }

    suspend fun eliminar(id: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val conexion = URL("${ServidorPc.URL_BASE}/musica/cancion/$id")
                    .openConnection() as HttpURLConnection
                try {
                    conexion.requestMethod = "DELETE"
                    conexion.connectTimeout = 4000
                    conexion.readTimeout = 6000
                    if (conexion.responseCode !in 200..299) throw Exception(mensajeDe(conexion))
                } finally {
                    conexion.disconnect()
                }
            }
        }
}

class ReproductorRocola(private val context: Context) {
    private var reproductor: MediaPlayer? = null
    private var cola: List<Carta> = emptyList()
    private var preparado = false

    var actualId by mutableStateOf("")
        private set
    var sonando by mutableStateOf(false)
        private set
    var mensaje by mutableStateOf("")
        private set

    fun alternar(carta: Carta, lista: List<Carta>) {
        cola = lista
        val actual = reproductor
        if (actual != null && actualId == carta.id) {
            if (!preparado) return
            try {
                if (actual.isPlaying) {
                    actual.pause()
                    sonando = false
                } else {
                    actual.start()
                    sonando = true
                }
            } catch (e: IllegalStateException) {
                liberar()
            }
            return
        }
        reproducir(carta)
    }

    fun iniciar(carta: Carta, lista: List<Carta>) {
        cola = lista
        reproducir(carta)
    }

    fun siguiente() {
        val indice = cola.indexOfFirst { it.id == actualId }
        if (indice >= 0 && indice + 1 < cola.size) {
            reproducir(cola[indice + 1])
        } else {
            liberar()
        }
    }

    private fun reproducir(carta: Carta) {
        liberar()
        mensaje = ""
        val nuevo = MediaPlayer()
        try {
            if (carta.recursoAudio != 0) {
                context.resources.openRawResourceFd(carta.recursoAudio).use { archivo ->
                    nuevo.setDataSource(archivo.fileDescriptor, archivo.startOffset, archivo.length)
                }
            } else {
                nuevo.setDataSource(carta.url)
            }
            nuevo.setOnPreparedListener {
                preparado = true
                it.start()
                sonando = true
            }
            nuevo.setOnCompletionListener { siguiente() }
            nuevo.setOnErrorListener { _, _, _ ->
                liberar()
                mensaje = "No se pudo reproducir la canción"
                true
            }
            reproductor = nuevo
            actualId = carta.id
            nuevo.prepareAsync()
        } catch (e: Exception) {
            nuevo.release()
            liberar()
            mensaje = "No se pudo reproducir la canción"
        }
    }

    fun liberar() {
        try {
            reproductor?.release()
        } catch (e: Exception) {
            reproductor = null
        }
        reproductor = null
        preparado = false
        sonando = false
        actualId = ""
    }
}

private val RANGOS = listOf("A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K")
private val PALOS = listOf("♠", "♥", "♣", "♦")
private val VERDE_TAPETE = Color(0xFF0B5D3B)
private val ROJO_CARTA = Color(0xFFC62828)
private val NEGRO_CARTA = Color(0xFF212121)
private val DORADO = Color(0xFFFFC107)

@Composable
private fun CartaPoker(
    carta: Carta,
    indice: Int,
    activa: Boolean,
    acento: Color,
    onClick: () -> Unit
) {
    val rango = RANGOS[indice % RANGOS.size]
    val palo = PALOS[indice % PALOS.size]
    val colorPalo = if (palo == "♥" || palo == "♦") ROJO_CARTA else NEGRO_CARTA
    val forma = RoundedCornerShape(10.dp)
    val subida by animateDpAsState(if (activa) (-14).dp else 0.dp, label = "subida")

    Box(
        modifier = Modifier
            .offset(y = subida)
            .zIndex(if (activa) 1f else 0f)
            .width(130.dp)
            .height(182.dp)
            .shadow(if (activa) 10.dp else 4.dp, forma)
            .clip(forma)
            .background(Color(0xFFFDFDFD))
            .border(
                if (activa) 3.dp else 1.dp,
                if (activa) acento else Color(0xFF9E9E9E),
                forma
            )
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = rango, color = colorPalo, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 16.sp)
            Text(text = palo, color = colorPalo, fontSize = 16.sp, lineHeight = 16.sp)
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 8.dp, bottom = 6.dp)
                .rotate(180f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = rango, color = colorPalo, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 16.sp)
            Text(text = palo, color = colorPalo, fontSize = 16.sp, lineHeight = 16.sp)
        }
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFE0E0E0)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    carta.portada != null -> {
                        Image(
                            bitmap = carta.portada.asImageBitmap(),
                            contentDescription = "Portada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    carta.portadaRecurso != 0 -> {
                        AsyncImage(
                            model = carta.portadaRecurso,
                            contentDescription = "Portada",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    else -> Text(text = "♪", fontSize = 32.sp, color = colorPalo)
                }
            }
            Text(
                text = carta.titulo,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = NEGRO_CARTA,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(top = 6.dp)
                    .width(88.dp)
            )
            Text(
                text = carta.artista,
                fontSize = 10.sp,
                color = Color(0xFF616161),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(88.dp)
            )
        }
    }
}

@Composable
fun Rocola(boleta: String, tema: Tema?, puedeSubir: Boolean) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val reproductor = remember { ReproductorRocola(context.applicationContext) }
    var subidas by remember { mutableStateOf<List<CancionSubida>>(emptyList()) }
    var estado by remember { mutableStateOf("") }
    var ocupado by remember { mutableStateOf(false) }
    var recargar by remember { mutableIntStateOf(0) }
    var seleccion by remember { mutableStateOf("") }
    var idPortada by remember { mutableIntStateOf(0) }
    var desplegada by remember { mutableStateOf(true) }
    val estadoLista = rememberLazyListState()
    val separacion by animateDpAsState(if (desplegada) 10.dp else (-70).dp, label = "separacion")

    val colorTexto = tema?.texto ?: Color.White
    val acento = tema?.acento ?: DORADO
    val fondoRocola: Brush = if (tema != null) {
        Brush.horizontalGradient(tema.colores)
    } else {
        SolidColor(VERDE_TAPETE)
    }
    val colorBoton = tema?.acento ?: Color.White
    val colorSobreBoton = if (tema != null) Color.White else VERDE_TAPETE
    val forma = RoundedCornerShape(16.dp)

    DisposableEffect(Unit) {
        onDispose { reproductor.liberar() }
    }

    val metadatosTema by produceState<Map<String, MetadatosAudio>>(emptyMap(), tema?.id) {
        val pistas = tema?.pistas.orEmpty()
        value = withContext(Dispatchers.IO) {
            val mapa = HashMap<String, MetadatosAudio>()
            for (pista in pistas) {
                val recurso = context.resources.getIdentifier(pista.archivo, "raw", context.packageName)
                if (recurso != 0) {
                    mapa[pista.archivo] = extraerMetadatos { lector ->
                        context.resources.openRawResourceFd(recurso).use { archivo ->
                            lector.setDataSource(archivo.fileDescriptor, archivo.startOffset, archivo.length)
                        }
                    }
                }
            }
            mapa
        }
    }

    val cartasTema = remember(tema, metadatosTema) {
        tema?.pistas.orEmpty().mapNotNull { pista ->
            val audio = context.resources.getIdentifier(pista.archivo, "raw", context.packageName)
            if (audio == 0) {
                null
            } else {
                val meta = metadatosTema[pista.archivo]
                Carta(
                    id = pista.archivo,
                    titulo = pista.titulo,
                    artista = meta?.artista.orEmpty(),
                    portada = meta?.portada,
                    portadaRecurso = context.resources.getIdentifier(
                        "portada_${pista.archivo}",
                        "drawable",
                        context.packageName
                    ),
                    recursoAudio = audio,
                    url = "",
                    cancionId = 0
                )
            }
        }
    }
    val faltantes = (tema?.pistas?.size ?: 0) - cartasTema.size

    LaunchedEffect(boleta, recargar) {
        MusicaRepository.listar(boleta)
            .onSuccess { lista ->
                subidas = lista
                estado = ""
            }
            .onFailure {
                estado = "No se pudo cargar la música subida"
            }
    }

    val cartasSubidas = remember(subidas) {
        subidas.map {
            Carta(
                id = "s${it.id}",
                titulo = it.titulo,
                artista = it.artista,
                portada = base64ABitmap(it.portada),
                portadaRecurso = 0,
                recursoAudio = 0,
                url = MusicaRepository.urlArchivo(it.id),
                cancionId = it.id
            )
        }
    }
    val lista = cartasTema + cartasSubidas

    LaunchedEffect(reproductor.actualId) {
        if (reproductor.actualId.isNotEmpty()) seleccion = reproductor.actualId
    }

    val enfoque = if (reproductor.actualId.isNotEmpty()) reproductor.actualId else seleccion
    val indiceEnfoque = lista.indexOfFirst { it.id == enfoque }
    val enfocada = lista.getOrNull(indiceEnfoque)

    LaunchedEffect(enfoque, lista.size) {
        val indice = lista.indexOfFirst { it.id == enfoque }
        if (indice >= 0) estadoLista.animateScrollToItem(indice)
    }

    fun mover(delta: Int) {
        if (lista.isEmpty()) return
        val destino = if (indiceEnfoque < 0) {
            if (delta > 0) 0 else lista.lastIndex
        } else {
            (indiceEnfoque + delta).coerceIn(0, lista.lastIndex)
        }
        if (indiceEnfoque >= 0 && destino == indiceEnfoque) return
        val carta = lista[destino]
        seleccion = carta.id
        if (reproductor.actualId.isNotEmpty()) reproductor.iniciar(carta, lista)
    }

    val selectorAudio = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            ocupado = true
            estado = "Subiendo canción..."
            scope.launch {
                MusicaRepository.subir(context, boleta, uri)
                    .onSuccess {
                        estado = ""
                        recargar++
                    }
                    .onFailure {
                        estado = it.message ?: "No se pudo subir la canción"
                    }
                ocupado = false
            }
        }
    }

    val selectorPortada = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val destino = idPortada
        if (uri != null && destino != 0) {
            ocupado = true
            estado = "Subiendo portada..."
            scope.launch {
                MusicaRepository.ponerPortada(context, destino, uri)
                    .onSuccess {
                        estado = ""
                        recargar++
                    }
                    .onFailure {
                        estado = it.message ?: "No se pudo subir la portada"
                    }
                ocupado = false
            }
        }
    }

    CompositionLocalProvider(LocalContentColor provides colorTexto) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(forma)
                .background(fondoRocola)
                .border(2.dp, acento, forma)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rocola",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (lista.size > 1) {
                        OutlinedButton(
                            onClick = { desplegada = !desplegada },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = colorTexto)
                        ) {
                            Text(if (desplegada) "Recoger" else "Desplegar")
                        }
                    }
                }

                if (lista.isEmpty()) {
                    Text(text = "Aún no hay canciones")
                } else {
                    LazyRow(
                        state = estadoLista,
                        flingBehavior = rememberSnapFlingBehavior(estadoLista),
                        horizontalArrangement = Arrangement.spacedBy(separacion),
                        contentPadding = PaddingValues(
                            top = 20.dp,
                            bottom = 8.dp,
                            end = if (desplegada) 8.dp else 70.dp
                        )
                    ) {
                        itemsIndexed(lista, key = { _, carta -> carta.id }) { indice, carta ->
                            CartaPoker(
                                carta = carta,
                                indice = indice,
                                activa = carta.id == enfoque,
                                acento = acento,
                                onClick = {
                                    seleccion = carta.id
                                    reproductor.alternar(carta, lista)
                                }
                            )
                        }
                    }

                    if (enfocada != null) {
                        val encabezado = listOf(enfocada.titulo, enfocada.artista)
                            .filter { it.isNotEmpty() }
                            .joinToString(" — ")
                        if (encabezado.isNotEmpty()) {
                            Text(
                                text = encabezado,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    } else {
                        Text(text = "Desliza la baraja o toca una carta")
                    }

                    val sonandoEnfocada = enfocada != null &&
                            reproductor.actualId == enfocada.id && reproductor.sonando

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        IconButton(
                            enabled = lista.size > 1 && indiceEnfoque != 0,
                            onClick = { mover(-1) }
                        ) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Anterior")
                        }
                        IconButton(onClick = {
                            val objetivo = enfocada ?: lista.first()
                            seleccion = objetivo.id
                            reproductor.alternar(objetivo, lista)
                        }) {
                            Icon(
                                imageVector = if (sonandoEnfocada) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (sonandoEnfocada) "Pausar" else "Reproducir"
                            )
                        }
                        IconButton(
                            enabled = lista.size > 1 && indiceEnfoque != lista.lastIndex,
                            onClick = { mover(1) }
                        ) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Siguiente")
                        }
                        if (indiceEnfoque >= 0) {
                            Text(
                                text = "${indiceEnfoque + 1} / ${lista.size}",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }

                    if (enfocada != null && enfocada.cancionId != 0 && puedeSubir) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            OutlinedButton(
                                enabled = !ocupado,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colorTexto),
                                onClick = {
                                    idPortada = enfocada.cancionId
                                    selectorPortada.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                            ) {
                                Text("Portada")
                            }
                            IconButton(onClick = {
                                scope.launch {
                                    if (reproductor.actualId == enfocada.id) reproductor.liberar()
                                    seleccion = ""
                                    MusicaRepository.eliminar(enfocada.cancionId)
                                        .onSuccess { recargar++ }
                                        .onFailure { estado = it.message ?: "No se pudo eliminar" }
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar canción"
                                )
                            }
                        }
                    }
                }

                if (reproductor.mensaje.isNotEmpty()) {
                    Text(text = reproductor.mensaje)
                }
                if (estado.isNotEmpty()) {
                    Text(text = estado)
                }
                if (puedeSubir && faltantes > 0) {
                    Text(text = "Faltan $faltantes canciones del tema en res/raw")
                }
                if (puedeSubir) {
                    Button(
                        enabled = !ocupado && subidas.size < MusicaRepository.MAX_CANCIONES,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorBoton,
                            contentColor = colorSobreBoton
                        ),
                        onClick = { selectorAudio.launch(arrayOf("audio/*")) }
                    ) {
                        Text("Subir canción (${subidas.size}/${MusicaRepository.MAX_CANCIONES})")
                    }
                }
            }
        }
    }
}