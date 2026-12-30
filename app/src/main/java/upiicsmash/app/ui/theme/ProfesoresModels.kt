package upiicsmash.app

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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

data class ProfesorResumen(
    val id: Int,
    val nombre: String,
    val materia: String = "",
    val academia: String = "",
    val creadoPorBoleta: String = "",
    val creadoPorNombre: String = "",
    val creadoEn: Long = 0L,
    val promedioPasteles: Double = 0.0,
    val totalResenas: Int = 0
)

data class ResenaProfesor(
    val id: Int,
    val profesorId: Int,
    val autorBoleta: String = "",
    val autorNombre: String = "",
    val autorPersonaje: String = "",
    val pasteles: Int = 1,
    val materia: String = "",
    val comentario: String = "",
    val anonimo: Boolean = false,
    val creadoEn: Long = 0L
)

data class ProfesorDetalleData(
    val profesor: ProfesorResumen,
    val resenas: List<ResenaProfesor>
)

object PastelesUtils {
    fun descripcion(pasteles: Int): String = when (pasteles) {
        1 -> "Muy mala experiencia"
        2 -> "Bastante mal"
        3 -> "Mal"
        4 -> "Algo difícil / flojo"
        5 -> "Regular"
        6 -> "Aceptable"
        7 -> "Bueno"
        8 -> "Muy bueno"
        9 -> "Excelente"
        10 -> "¡Un pastelote! 10/10"
        else -> "Sin calificar"
    }

    fun formatearPromedio(promedio: Double): String =
        if (promedio <= 0.0) "-" else String.format(Locale.getDefault(), "%.1f", promedio)

    fun formatearFecha(millis: Long): String =
        if (millis <= 0L) "" else SimpleDateFormat("d/M/yyyy HH:mm", Locale.getDefault()).format(Date(millis))
}

object ProfesoresRepository {
    private const val ESPERA_MS = 4500L
    private const val CACHE_PROFESORES = "profesores.json"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun cacheProfesor(id: Int): String = "profesor_$id.json"

    private class Respuesta(val codigo: Int, val cuerpo: String)

    private fun llamar(metodo: String, ruta: String, cuerpo: String? = null): Respuesta {
        val conexion = URL(ServidorPc.URL_BASE + ruta).openConnection() as HttpURLConnection
        return try {
            conexion.requestMethod = metodo
            conexion.connectTimeout = 10000
            conexion.readTimeout = 20000
            if (cuerpo != null) {
                conexion.doOutput = true
                conexion.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                conexion.outputStream.use { it.write(cuerpo.toByteArray(Charsets.UTF_8)) }
            }
            val codigo = conexion.responseCode
            val stream = if (codigo in 200..299) conexion.inputStream else conexion.errorStream
            val texto = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            Respuesta(codigo, texto)
        } finally {
            conexion.disconnect()
        }
    }

    private fun mensajeError(r: Respuesta): String =
        try {
            JSONObject(r.cuerpo).optString("error").ifEmpty { "Error ${r.codigo}" }
        } catch (_: Exception) {
            "Error ${r.codigo}"
        }

    private fun parsearProfesor(o: JSONObject) = ProfesorResumen(
        id = o.optInt("id"),
        nombre = o.optString("nombre"),
        materia = o.optString("materia"),
        academia = o.optString("academia"),
        creadoPorBoleta = o.optString("creadoPorBoleta"),
        creadoPorNombre = o.optString("creadoPorNombre"),
        creadoEn = o.optLong("creadoEn", 0L),
        promedioPasteles = o.optDouble("promedioPasteles", 0.0),
        totalResenas = o.optInt("totalResenas", 0)
    )

    private fun parsearResena(o: JSONObject) = ResenaProfesor(
        id = o.optInt("id"),
        profesorId = o.optInt("profesorId"),
        autorBoleta = o.optString("autorBoleta"),
        autorNombre = o.optString("autorNombre"),
        autorPersonaje = o.optString("autorPersonaje"),
        pasteles = o.optInt("pasteles", 1).coerceIn(1, 10),
        materia = o.optString("materia"),
        comentario = o.optString("comentario"),
        anonimo = o.optBoolean("anonimo", false),
        creadoEn = o.optLong("creadoEn", 0L)
    )

    private fun parsearLista(texto: String): List<ProfesorResumen> {
        val arr = JSONArray(texto)
        return List(arr.length()) { parsearProfesor(arr.getJSONObject(it)) }
    }

    private fun parsearDetalle(texto: String): ProfesorDetalleData {
        val o = JSONObject(texto)
        val profesor = parsearProfesor(o.getJSONObject("profesor"))
        val arr = o.optJSONArray("resenas") ?: JSONArray()
        val resenas = List(arr.length()) { parsearResena(arr.getJSONObject(it)) }
        return ProfesorDetalleData(profesor, resenas)
    }

    private fun actualizarCacheLista() {
        try {
            val r = llamar("GET", "/profesores")
            if (r.codigo == 200) {
                parsearLista(r.cuerpo)
                CacheLocal.guardar(CACHE_PROFESORES, r.cuerpo)
                EstadoConexion.reportarExito()
            }
        } catch (_: Exception) {
        }
    }

    fun observarProfesores(): Flow<List<ProfesorResumen>> = flow {
        CacheLocal.leer(CACHE_PROFESORES)?.let { texto ->
            runCatching { parsearLista(texto) }.getOrNull()?.let { emit(it) }
        }
        while (true) {
            var lista: List<ProfesorResumen>? = null
            try {
                val r = llamar("GET", "/profesores")
                when {
                    r.codigo == 200 -> {
                        val parseada = parsearLista(r.cuerpo)
                        CacheLocal.guardar(CACHE_PROFESORES, r.cuerpo)
                        lista = parseada
                        EstadoConexion.reportarExito()
                    }
                    r.codigo == 404 -> {
                        EstadoConexion.reportarExito()
                    }
                    else -> {
                        EstadoConexion.reportarFallo("HTTP ${r.codigo}")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                EstadoConexion.reportarFallo(e.message ?: "Error de red")
            }
            if (lista != null) emit(lista)
            delay(ESPERA_MS)
        }
    }.flowOn(Dispatchers.IO)

    fun observarProfesor(id: Int): Flow<ProfesorDetalleData?> = flow {
        val archivo = cacheProfesor(id)
        CacheLocal.leer(archivo)?.let { texto ->
            runCatching { parsearDetalle(texto) }.getOrNull()?.let { emit(it) }
        }
        while (true) {
            var emitir = false
            var valor: ProfesorDetalleData? = null
            try {
                val r = llamar("GET", "/profesores/$id")
                when (r.codigo) {
                    200 -> {
                        val detalle = parsearDetalle(r.cuerpo)
                        CacheLocal.guardar(archivo, r.cuerpo)
                        valor = detalle
                        emitir = true
                        EstadoConexion.reportarExito()
                    }
                    404 -> {
                        valor = null
                        emitir = true
                        EstadoConexion.reportarExito()
                    }
                    else -> {
                        EstadoConexion.reportarFallo("HTTP ${r.codigo}")
                    }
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

    fun crearProfesor(
        nombre: String,
        materia: String,
        academia: String,
        creadoPorBoleta: String,
        creadoPorNombre: String,
        onOk: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            var idNuevo: Int? = null
            var error: String? = null
            try {
                val cuerpo = JSONObject()
                    .put("nombre", nombre.trim())
                    .put("materia", materia.trim())
                    .put("academia", academia.trim())
                    .put("creadoPorBoleta", creadoPorBoleta)
                    .put("creadoPorNombre", creadoPorNombre)
                    .toString()
                val r = llamar("POST", "/profesores", cuerpo)
                if (r.codigo in 200..299) {
                    idNuevo = JSONObject(r.cuerpo).optInt("id")
                    EstadoConexion.reportarExito()
                    actualizarCacheLista()
                } else {
                    error = mensajeError(r)
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"
            } catch (e: Exception) {
                error = e.message ?: "Error al crear perfil"
            }
            val idFinal = idNuevo
            val msg = error
            withContext(Dispatchers.Main) {
                if (idFinal != null && msg == null) onOk(idFinal) else onError(msg ?: "Error")
            }
        }
    }

    fun eliminarProfesor(id: Int, onOk: () -> Unit, onError: (String) -> Unit) {
        scope.launch {
            var error: String? = null
            try {
                val r = llamar("DELETE", "/profesores/$id")
                if (r.codigo in 200..299) {
                    EstadoConexion.reportarExito()
                    actualizarCacheLista()
                } else {
                    error = mensajeError(r)
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"
            } catch (e: Exception) {
                error = e.message ?: "Error al eliminar perfil"
            }
            val msg = error
            withContext(Dispatchers.Main) {
                if (msg == null) onOk() else onError(msg)
            }
        }
    }

    fun agregarResena(
        profesorId: Int,
        autorBoleta: String,
        autorNombre: String,
        autorPersonaje: String,
        pasteles: Int,
        materia: String,
        comentario: String,
        anonimo: Boolean,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            var error: String? = null
            try {
                val cuerpo = JSONObject()
                    .put("autorBoleta", autorBoleta)
                    .put("autorNombre", autorNombre)
                    .put("autorPersonaje", autorPersonaje)
                    .put("pasteles", pasteles.coerceIn(1, 10))
                    .put("materia", materia.trim())
                    .put("comentario", comentario.trim())
                    .put("anonimo", anonimo)
                    .toString()
                val r = llamar("POST", "/profesores/$profesorId/resenas", cuerpo)
                if (r.codigo in 200..299) {
                    CacheLocal.guardar(cacheProfesor(profesorId), r.cuerpo)
                    EstadoConexion.reportarExito()
                    actualizarCacheLista()
                } else {
                    error = mensajeError(r)
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"
            } catch (e: Exception) {
                error = e.message ?: "Error al publicar reseña"
            }
            val msg = error
            withContext(Dispatchers.Main) {
                if (msg == null) onOk() else onError(msg)
            }
        }
    }

    fun eliminarResena(
        profesorId: Int,
        resenaId: Int,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            var error: String? = null
            try {
                val r = llamar("DELETE", "/profesores/$profesorId/resenas/$resenaId")
                if (r.codigo in 200..299) {
                    CacheLocal.guardar(cacheProfesor(profesorId), r.cuerpo)
                    EstadoConexion.reportarExito()
                    actualizarCacheLista()
                } else {
                    error = mensajeError(r)
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"
            } catch (e: Exception) {
                error = e.message ?: "Error al eliminar reseña"
            }
            val msg = error
            withContext(Dispatchers.Main) {
                if (msg == null) onOk() else onError(msg)
            }
        }
    }
}
