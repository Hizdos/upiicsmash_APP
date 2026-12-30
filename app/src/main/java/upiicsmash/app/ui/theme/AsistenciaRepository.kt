package upiicsmash.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class Asistencia(val boleta: String, val fecha: String, val hora: String)

data class HistorialAsistencia(
    val registros: List<Asistencia>,
    val desdeCache: Boolean,
    val fecha: Long
)

object ServidorPc {
    private const val ARCHIVO_PREFS = "preferencias"
    private const val CLAVE_URL = "url_servidor"
    const val URL_DEFECTO = "http://192.168.101.110:5000"

    @Volatile
    var URL_BASE: String = URL_DEFECTO
        private set

    var version by mutableIntStateOf(0)
        private set

    fun iniciar(context: Context) {
        val prefs = context.getSharedPreferences(ARCHIVO_PREFS, Context.MODE_PRIVATE)
        val guardada = prefs.getString(CLAVE_URL, URL_DEFECTO) ?: URL_DEFECTO
        URL_BASE = normalizarUrl(guardada) ?: URL_DEFECTO
    }

    fun normalizarUrl(entrada: String): String? {
        val limpia = entrada.trim().trimEnd('/')
        if (limpia.isEmpty()) return null
        val conEsquema = if (limpia.startsWith("http://", ignoreCase = true) ||
            limpia.startsWith("https://", ignoreCase = true)
        ) {
            limpia
        } else {
            val esLocal = limpia.startsWith("192.168.") ||
                limpia.startsWith("10.") ||
                limpia.startsWith("172.") ||
                limpia.startsWith("127.") ||
                limpia.startsWith("localhost", ignoreCase = true)
            if (esLocal) "http://$limpia" else "https://$limpia"
        }
        return try {
            val url = URL(conEsquema)
            val protocolo = url.protocol.lowercase()
            if ((protocolo == "http" || protocolo == "https") && url.host.isNotBlank()) {
                conEsquema.trimEnd('/')
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    fun guardarUrl(context: Context, nuevaUrl: String): Boolean {
        val normalizada = normalizarUrl(nuevaUrl) ?: return false
        URL_BASE = normalizada
        context.getSharedPreferences(ARCHIVO_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(CLAVE_URL, normalizada)
            .apply()
        EstadoConexion.reiniciar()
        version++
        return true
    }

    suspend fun probarConexion(entrada: String): Result<String> =
        withContext(Dispatchers.IO) {
            val urlBase = normalizarUrl(entrada)
                ?: return@withContext Result.failure(Exception("URL no válida"))
            try {
                var codigo = consultarEstado("$urlBase/ping")
                if (codigo == 404) {
                    codigo = consultarEstado("$urlBase/miembros")
                }
                if (codigo in 200..299) {
                    Result.success(urlBase)
                } else {
                    Result.failure(Exception("El servidor respondió con código $codigo"))
                }
            } catch (e: Exception) {
                Result.failure(Exception("No se pudo conectar: ${e.message ?: "error de red"}"))
            }
        }

    private fun consultarEstado(direccion: String): Int {
        val conexion = URL(direccion).openConnection() as HttpURLConnection
        return try {
            conexion.requestMethod = "GET"
            conexion.connectTimeout = 6000
            conexion.readTimeout = 8000
            conexion.responseCode
        } finally {
            conexion.disconnect()
        }
    }
}

object AsistenciaRepository {
    suspend fun historial(boleta: String): Result<HistorialAsistencia> =
        withContext(Dispatchers.IO) {
            val archivo = CacheLocal.nombreAsistencia(boleta)
            try {
                val conexion = URL("${ServidorPc.URL_BASE}/asistencia/$boleta")
                    .openConnection() as HttpURLConnection
                val texto = try {
                    conexion.connectTimeout = 8000
                    conexion.readTimeout = 10000
                    val codigo = conexion.responseCode
                    if (codigo !in 200..299) {
                        throw Exception("HTTP $codigo")
                    }
                    conexion.inputStream.bufferedReader().use { it.readText() }
                } finally {
                    conexion.disconnect()
                }
                EstadoConexion.reportarExito()
                val lista = parsear(texto)
                CacheLocal.guardar(archivo, texto)
                Result.success(HistorialAsistencia(lista, false, System.currentTimeMillis()))
            } catch (e: Exception) {
                val guardado = CacheLocal.leer(archivo)
                if (guardado != null) {
                    try {
                        Result.success(
                            HistorialAsistencia(parsear(guardado), true, CacheLocal.fecha(archivo))
                        )
                    } catch (error: Exception) {
                        Result.failure(error)
                    }
                } else {
                    Result.failure(e)
                }
            }
        }

    private fun parsear(texto: String): List<Asistencia> {
        val arreglo = JSONArray(texto)
        return List(arreglo.length()) { indice ->
            val objeto = arreglo.getJSONObject(indice)
            Asistencia(
                boleta = objeto.getString("boleta"),
                fecha = objeto.getString("fecha"),
                hora = objeto.getString("hora")
            )
        }
    }
}
