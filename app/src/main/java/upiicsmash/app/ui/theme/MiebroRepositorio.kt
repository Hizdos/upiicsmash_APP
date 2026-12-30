package upiicsmash.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

private class RespuestaHttp(val codigo: Int, val cuerpo: String)

object MiembrosRepository {
    var contexto: Context? = null

    private const val ESPERA_MS = 4500L
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun errorDeRed(e: Exception): String =
        "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"

    private fun llamar(metodo: String, ruta: String, cuerpo: String? = null): RespuestaHttp {
        val conexion = URL(ServidorPc.URL_BASE + ruta).openConnection() as HttpURLConnection
        try {
            conexion.requestMethod = metodo
            conexion.connectTimeout = 10000
            conexion.readTimeout = 20000
            if (cuerpo != null) {
                conexion.doOutput = true
                conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conexion.outputStream.use { it.write(cuerpo.toByteArray(Charsets.UTF_8)) }
            }
            val codigo = conexion.responseCode
            val flujo = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val texto = flujo?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            return RespuestaHttp(codigo, texto)
        } finally {
            conexion.disconnect()
        }
    }

    private fun mensajeError(respuesta: RespuestaHttp): String =
        try {
            JSONObject(respuesta.cuerpo).optString("error").ifEmpty { "Error ${respuesta.codigo}" }
        } catch (e: Exception) {
            "Error ${respuesta.codigo}"
        }

    private fun aMiembro(o: JSONObject) = Miembro(
        nombreReal = o.optString("nombreReal"),
        nickname = o.optString("nickname"),
        boleta = o.optString("boleta"),
        carrera = o.optString("carrera"),
        fotoUrl = o.optString("fotoUrl"),
        posicionUltimoTorneo = o.optInt("posicionUltimoTorneo"),
        personajePrincipal = o.optString("personajePrincipal"),
        estado = o.optString("estado", "activo"),
        procedencia = o.optString("procedencia"),
        suspensionHasta = o.optLong("suspensionHasta"),
        marco = o.optString("marco", "ninguno").ifEmpty { "ninguno" },
        fondo = o.optString("fondo"),
        fondoPropio = o.optString("fondoPropio"),
        tema = o.optString("tema"),
        tarjeta = o.optString("tarjeta"),
        tarjetaFondo = o.optString("tarjetaFondo"),
        telefono = o.optString("telefono"),
        correo = o.optString("correo"),
        mostrarTelefono = o.optBoolean("mostrarTelefono", false),
        mostrarCorreo = o.optBoolean("mostrarCorreo", false),
        tienePassword = o.optBoolean("tienePassword", false)
    )

    private fun aJson(m: Miembro, password: String = "") = JSONObject()
        .put("boleta", m.boleta)
        .put("nombreReal", m.nombreReal)
        .put("nickname", m.nickname)
        .put("carrera", m.carrera)
        .put("fotoUrl", m.fotoUrl)
        .put("posicionUltimoTorneo", m.posicionUltimoTorneo)
        .put("personajePrincipal", m.personajePrincipal)
        .put("estado", m.estado)
        .put("procedencia", m.procedencia)
        .put("suspensionHasta", m.suspensionHasta)
        .put("marco", m.marco)
        .put("fondo", m.fondo)
        .put("tema", m.tema)
        .put("telefono", m.telefono)
        .put("correo", m.correo)
        .put("mostrarTelefono", m.mostrarTelefono)
        .put("mostrarCorreo", m.mostrarCorreo)
        .apply {
            if (password.isNotEmpty()) put("password", password)
        }

    private fun parsearLista(texto: String): List<Miembro> {
        val arreglo = JSONArray(texto)
        return List(arreglo.length()) { aMiembro(arreglo.getJSONObject(it)) }
    }

    private fun leerCache(): List<Miembro>? {
        val texto = CacheLocal.leer(CacheLocal.MIEMBROS) ?: return null
        return try {
            parsearLista(texto)
        } catch (e: Exception) {
            null
        }
    }

    private fun leerCacheMiembro(boleta: String): Miembro? {
        val texto = CacheLocal.leer(CacheLocal.nombreMiembro(boleta)) ?: return null
        return try {
            aMiembro(JSONObject(texto))
        } catch (e: Exception) {
            null
        }
    }

    private fun actualizarCache() {
        try {
            val r = llamar("GET", "/miembros")
            if (r.codigo == 200) {
                parsearLista(r.cuerpo)
                CacheLocal.guardar(CacheLocal.MIEMBROS, r.cuerpo)
                EstadoConexion.reportarExito()
            }
        } catch (e: Exception) {
            return
        }
    }

    private fun ejecutar(onOk: () -> Unit, onError: (String) -> Unit, bloque: () -> String?) {
        scope.launch {
            val error = try {
                bloque()
            } catch (e: IOException) {
                errorDeRed(e)
            } catch (e: Exception) {
                e.message ?: "Error inesperado"
            }
            if (error == null) actualizarCache()
            withContext(Dispatchers.Main) {
                if (error == null) onOk() else onError(error)
            }
        }
    }

    fun observarMiembros(): Flow<List<Miembro>> = flow {
        leerCache()?.let { emit(it) }
        while (true) {
            val lista = try {
                val r = llamar("GET", "/miembros")
                if (r.codigo == 200) {
                    val parseada = parsearLista(r.cuerpo)
                    CacheLocal.guardar(CacheLocal.MIEMBROS, r.cuerpo)
                    EstadoConexion.reportarExito()
                    parseada
                } else {
                    EstadoConexion.reportarFallo("HTTP ${r.codigo}")
                    null
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                EstadoConexion.reportarFallo(e.message ?: "Error de red")
                null
            }
            if (lista != null) emit(lista)
            delay(ESPERA_MS)
        }
    }.flowOn(Dispatchers.IO)

    fun observarMiembro(boleta: String): Flow<Miembro?> = flow<Miembro?> {
        val inicial = leerCacheMiembro(boleta) ?: leerCache()?.firstOrNull { it.boleta == boleta }
        if (inicial != null) emit(inicial)
        while (true) {
            var emitir = false
            var valor: Miembro? = null
            try {
                val r = llamar("GET", "/miembros/$boleta")
                if (r.codigo == 200) {
                    valor = aMiembro(JSONObject(r.cuerpo))
                    CacheLocal.guardar(CacheLocal.nombreMiembro(boleta), r.cuerpo)
                    emitir = true
                    EstadoConexion.reportarExito()
                } else if (r.codigo == 404) {
                    emitir = true
                    EstadoConexion.reportarExito()
                } else {
                    EstadoConexion.reportarFallo("HTTP ${r.codigo}")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                EstadoConexion.reportarFallo(e.message ?: "Error de red")
            }
            if (emitir) emit(valor)
            delay(ESPERA_MS)
        }
    }.flowOn(Dispatchers.IO)

    fun login(
        identificador: String,
        password: String,
        onOk: (Miembro) -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            var miembroOk: Miembro? = null
            var error: String? = null
            try {
                val json = JSONObject()
                    .put("identificador", identificador.trim())
                    .put("password", password)
                    .toString()
                val r = llamar("POST", "/auth/login", json)
                if (r.codigo in 200..299) {
                    val cuerpo = JSONObject(r.cuerpo)
                    val objMiembro = cuerpo.getJSONObject("miembro")
                    val m = aMiembro(objMiembro)
                    CacheLocal.guardar(CacheLocal.nombreMiembro(m.boleta), objMiembro.toString())
                    miembroOk = m
                    EstadoConexion.reportarExito()
                } else {
                    EstadoConexion.reportarExito()
                    error = mensajeError(r)
                }
            } catch (e: Exception) {
                EstadoConexion.reportarFallo(e.message ?: "Error de red")
                val idLimpio = identificador.trim()
                val correoBuscado = Validacion.normalizarCorreo(idLimpio)
                val telBuscado = Validacion.limpiarTelefono(idLimpio)
                val enCache = leerCache()?.firstOrNull { m ->
                    m.boleta == idLimpio ||
                        (correoBuscado.isNotEmpty() && Validacion.normalizarCorreo(m.correo) == correoBuscado) ||
                        (telBuscado.isNotEmpty() && m.telefono == telBuscado)
                }
                if (enCache != null && !enCache.tienePassword) {
                    miembroOk = enCache
                } else if (enCache != null && enCache.tienePassword) {
                    error = "Se requiere conexión para verificar tu contraseña"
                } else {
                    error = errorDeRed(e)
                }
            }
            val resultado = miembroOk
            val mensaje = error
            withContext(Dispatchers.Main) {
                if (resultado != null) onOk(resultado) else onError(mensaje ?: "No se pudo iniciar sesión")
            }
        }
    }

    fun existe(boleta: String, onResultado: (Boolean) -> Unit, onError: (String) -> Unit) {
        scope.launch {
            var encontrado = false
            var error: String? = null
            try {
                val r = llamar("GET", "/miembros/$boleta")
                when (r.codigo) {
                    200 -> encontrado = true
                    404 -> encontrado = false
                    else -> error = mensajeError(r)
                }
                EstadoConexion.reportarExito()
            } catch (e: Exception) {
                EstadoConexion.reportarFallo(e.message ?: "Error de red")
                val guardados = leerCache()
                if (guardados != null) {
                    encontrado = guardados.any { it.boleta == boleta }
                } else {
                    error = errorDeRed(e)
                }
            }
            val mensaje = error
            withContext(Dispatchers.Main) {
                if (mensaje == null) onResultado(encontrado) else onError(mensaje)
            }
        }
    }

    fun registrar(
        miembro: Miembro,
        foto: Uri,
        password: String = "",
        onOk: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            var boletaFinal = miembro.boleta
            val error = try {
                val texto = imagenABase64(foto, 256, 70)
                val r = llamar("POST", "/miembros", aJson(miembro.copy(fotoUrl = texto), password).toString())
                if (r.codigo in 200..299) {
                    try {
                        val resp = JSONObject(r.cuerpo)
                        val asignada = resp.optString("boleta")
                        if (asignada.isNotEmpty()) boletaFinal = asignada
                    } catch (_: Exception) {
                    }
                    null
                } else {
                    mensajeError(r)
                }
            } catch (e: IOException) {
                errorDeRed(e)
            } catch (e: Exception) {
                e.message ?: "Error inesperado"
            }
            if (error == null) actualizarCache()
            val idConfirmado = boletaFinal
            withContext(Dispatchers.Main) {
                if (error == null) onOk(idConfirmado) else onError(error)
            }
        }
    }

    fun modificar(
        boleta: String,
        cambios: Map<String, Any>,
        nuevaFoto: Uri?,
        nuevoFondo: Uri?,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        ejecutar(onOk, onError) {
            val json = JSONObject()
            cambios.forEach { (clave, valor) -> json.put(clave, valor) }
            if (nuevaFoto != null) json.put("fotoUrl", imagenABase64(nuevaFoto, 256, 70))
            if (nuevoFondo != null) json.put("fondoPropio", imagenABase64(nuevoFondo, 720, 60))
            val r = llamar("PUT", "/miembros/$boleta", json.toString())
            if (r.codigo in 200..299) null else mensajeError(r)
        }
    }

    fun eliminar(boleta: String, onOk: () -> Unit, onError: (String) -> Unit) {
        ejecutar(onOk, onError) {
            val r = llamar("DELETE", "/miembros/$boleta")
            if (r.codigo in 200..299) null else mensajeError(r)
        }
    }

    private fun imagenABase64(uri: Uri, lado: Int, calidad: Int): String {
        try {
            return convertirImagen(uri, lado, calidad)
        } catch (e: IOException) {
            throw Exception("No se pudo leer la imagen elegida")
        }
    }

    private fun convertirImagen(uri: Uri, lado: Int, calidad: Int): String {
        val resolver = contexto?.contentResolver ?: throw Exception("Contexto no disponible")

        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }

        var muestra = 1
        while (limites.outWidth / muestra > lado * 2 || limites.outHeight / muestra > lado * 2) {
            muestra *= 2
        }

        val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
        val original = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, opciones)
        } ?: throw Exception("No se pudo leer la imagen")

        val escala = lado.toFloat() / max(original.width, original.height)
        val reducida = if (escala < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * escala).toInt(),
                (original.height * escala).toInt(),
                true
            )
        } else {
            original
        }

        val salida = ByteArrayOutputStream()
        reducida.compress(Bitmap.CompressFormat.JPEG, calidad, salida)
        return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
    }
}
