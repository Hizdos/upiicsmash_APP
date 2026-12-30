package upiicsmash.app

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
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

data class TorneoResumen(
    val id: Int,
    val nombre: String,
    val fecha: String,
    val formato: String = "eliminacion_directa",
    val estado: String = "en_curso",
    val totalRondas: Int = 1,
    val totalSlots: Int = 2,
    val totalJugadores: Int = 0,
    val totalPartidas: Int = 0,
    val partidasFinalizadas: Int = 0,
    val partidasEnVivo: Int = 0,
    val campeon: String = "",
    val mejorDe: Int = 3,
    val actualizadoEn: Long = 0L
)

data class PartidaTorneo(
    val id: Int,
    val torneoId: Int,
    val codigo: String,
    val ronda: Int,
    val indice: Int,
    val j1Boleta: String = "",
    val j1Nombre: String = "",
    val j1Personaje: String = "",
    val j1Score: Int = 0,
    val j2Boleta: String = "",
    val j2Nombre: String = "",
    val j2Personaje: String = "",
    val j2Score: Int = 0,
    val ganador: Int = 0,
    val enVivo: Boolean = false,
    val esBye: Boolean = false
)

data class TorneoDetalle(
    val torneo: TorneoResumen,
    val partidas: List<PartidaTorneo>
)

data class JugadorSeed(
    val boleta: String = "",
    val nombre: String,
    val personaje: String = ""
)

object BracketUtils {
    fun nombreRonda(ronda: Int, totalRondas: Int): String = when {
        totalRondas <= 0 -> "Ronda $ronda"
        ronda == totalRondas -> "Final"
        ronda == totalRondas - 1 -> "Semifinales"
        ronda == totalRondas - 2 -> "Cuartos"
        ronda == totalRondas - 3 -> "Octavos"
        ronda == totalRondas - 4 -> "Dieciseisavos"
        else -> "Ronda $ronda"
    }

    fun textoEstado(estado: String): String = when (estado) {
        "registro" -> "POR INICIAR"
        "finalizado" -> "FINALIZADO"
        else -> "EN CURSO"
    }
}

object BracketRepository {
    private const val ESPERA_MS = 3500L
    private const val CACHE_TORNEOS = "torneos.json"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private fun cacheTorneo(id: Int): String = "torneo_$id.json"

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

    private fun parsearTorneo(o: JSONObject) = TorneoResumen(
        id = o.optInt("id"),
        nombre = o.optString("nombre"),
        fecha = o.optString("fecha"),
        formato = o.optString("formato", "eliminacion_directa"),
        estado = o.optString("estado", "en_curso"),
        totalRondas = o.optInt("totalRondas", 1),
        totalSlots = o.optInt("totalSlots", 2),
        totalJugadores = o.optInt("totalJugadores", 0),
        totalPartidas = o.optInt("totalPartidas", 0),
        partidasFinalizadas = o.optInt("partidasFinalizadas", 0),
        partidasEnVivo = o.optInt("partidasEnVivo", 0),
        campeon = o.optString("campeon"),
        mejorDe = o.optInt("mejorDe", 3),
        actualizadoEn = o.optLong("actualizadoEn", 0L)
    )

    private fun parsearPartida(o: JSONObject) = PartidaTorneo(
        id = o.optInt("id"),
        torneoId = o.optInt("torneoId"),
        codigo = o.optString("codigo"),
        ronda = o.optInt("ronda"),
        indice = o.optInt("indice"),
        j1Boleta = o.optString("j1Boleta"),
        j1Nombre = o.optString("j1Nombre"),
        j1Personaje = o.optString("j1Personaje"),
        j1Score = o.optInt("j1Score", 0),
        j2Boleta = o.optString("j2Boleta"),
        j2Nombre = o.optString("j2Nombre"),
        j2Personaje = o.optString("j2Personaje"),
        j2Score = o.optInt("j2Score", 0),
        ganador = o.optInt("ganador", 0),
        enVivo = o.optBoolean("enVivo", false),
        esBye = o.optBoolean("esBye", false)
    )

    private fun parsearLista(texto: String): List<TorneoResumen> {
        val arr = JSONArray(texto)
        return List(arr.length()) { parsearTorneo(arr.getJSONObject(it)) }
    }

    private fun parsearDetalle(texto: String): TorneoDetalle {
        val o = JSONObject(texto)
        val torneo = parsearTorneo(o.getJSONObject("torneo"))
        val arr = o.optJSONArray("partidas") ?: JSONArray()
        val partidas = List(arr.length()) { parsearPartida(arr.getJSONObject(it)) }
        return TorneoDetalle(torneo, partidas)
    }

    fun observarTorneos(): Flow<List<TorneoResumen>> = flow {
        CacheLocal.leer(CACHE_TORNEOS)?.let { texto ->
            runCatching { parsearLista(texto) }.getOrNull()?.let { emit(it) }
        }
        while (true) {
            var lista: List<TorneoResumen>? = null
            try {
                val r = llamar("GET", "/torneos")
                when {
                    r.codigo == 200 -> {
                        val parseada = parsearLista(r.cuerpo)
                        CacheLocal.guardar(CACHE_TORNEOS, r.cuerpo)
                        lista = parseada
                        EstadoConexion.reportarExito()
                    }
                    r.codigo == 404 -> {
                        // El servidor está en línea, pero aún no tiene la ruta /torneos
                        EstadoConexion.reportarExito()
                    }
                    else -> {
                        EstadoConexion.reportarFallo("Servidor respondió HTTP ${r.codigo}")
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

    fun observarTorneo(id: Int): Flow<TorneoDetalle?> = flow {
        val archivo = cacheTorneo(id)
        CacheLocal.leer(archivo)?.let { texto ->
            runCatching { parsearDetalle(texto) }.getOrNull()?.let { emit(it) }
        }
        while (true) {
            var emitir = false
            var valor: TorneoDetalle? = null
            try {
                val r = llamar("GET", "/torneos/$id")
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
                        EstadoConexion.reportarFallo("Servidor respondió HTTP ${r.codigo}")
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

    fun crearTorneo(
        nombre: String,
        fecha: String,
        mejorDe: Int,
        jugadores: List<JugadorSeed>,
        mezclar: Boolean,
        onOk: (Int) -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            var idNuevo: Int? = null
            var error: String? = null
            try {
                val arrJugadores = JSONArray()
                jugadores.forEach { j ->
                    arrJugadores.put(
                        JSONObject()
                            .put("boleta", j.boleta)
                            .put("nombre", j.nombre)
                            .put("personaje", j.personaje)
                    )
                }
                val cuerpo = JSONObject()
                    .put("nombre", nombre.trim())
                    .put("fecha", fecha.trim())
                    .put("mejorDe", mejorDe)
                    .put("mezclar", mezclar)
                    .put("jugadores", arrJugadores)
                    .toString()
                val r = llamar("POST", "/torneos", cuerpo)
                if (r.codigo in 200..299) {
                    val o = JSONObject(r.cuerpo)
                    idNuevo = o.optInt("id")
                    val refresh = llamar("GET", "/torneos")
                    if (refresh.codigo == 200) CacheLocal.guardar(CACHE_TORNEOS, refresh.cuerpo)
                } else {
                    error = mensajeError(r)
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"
            } catch (e: Exception) {
                error = e.message ?: "Error al crear torneo"
            }
            val idFinal = idNuevo
            val msg = error
            withContext(Dispatchers.Main) {
                if (idFinal != null && msg == null) onOk(idFinal) else onError(msg ?: "Error")
            }
        }
    }

    fun actualizarTorneo(
        id: Int,
        estado: String? = null,
        nombre: String? = null,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            var error: String? = null
            try {
                val json = JSONObject()
                if (estado != null) json.put("estado", estado)
                if (nombre != null) json.put("nombre", nombre.trim())
                val r = llamar("PUT", "/torneos/$id", json.toString())
                if (r.codigo !in 200..299) error = mensajeError(r)
            } catch (e: IOException) {
                error = "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"
            } catch (e: Exception) {
                error = e.message ?: "Error al actualizar torneo"
            }
            val msg = error
            withContext(Dispatchers.Main) {
                if (msg == null) onOk() else onError(msg)
            }
        }
    }

    fun actualizarPartida(
        torneoId: Int,
        partidaId: Int,
        cambios: Map<String, Any>,
        onOk: () -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            var error: String? = null
            try {
                val json = JSONObject()
                cambios.forEach { (k, v) -> json.put(k, v) }
                val r = llamar("PUT", "/torneos/$torneoId/partidas/$partidaId", json.toString())
                if (r.codigo !in 200..299) {
                    error = mensajeError(r)
                } else {
                    CacheLocal.guardar(cacheTorneo(torneoId), r.cuerpo)
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"
            } catch (e: Exception) {
                error = e.message ?: "Error al guardar partida"
            }
            val msg = error
            withContext(Dispatchers.Main) {
                if (msg == null) onOk() else onError(msg)
            }
        }
    }

    fun eliminarTorneo(id: Int, onOk: () -> Unit, onError: (String) -> Unit) {
        scope.launch {
            var error: String? = null
            try {
                val r = llamar("DELETE", "/torneos/$id")
                if (r.codigo !in 200..299) {
                    error = mensajeError(r)
                } else {
                    val refresh = llamar("GET", "/torneos")
                    if (refresh.codigo == 200) CacheLocal.guardar(CACHE_TORNEOS, refresh.cuerpo)
                }
            } catch (e: IOException) {
                error = "No se pudo conectar con ${ServidorPc.URL_BASE}: ${e.message}"
            } catch (e: Exception) {
                error = e.message ?: "Error al eliminar torneo"
            }
            val msg = error
            withContext(Dispatchers.Main) {
                if (msg == null) onOk() else onError(msg)
            }
        }
    }
}
