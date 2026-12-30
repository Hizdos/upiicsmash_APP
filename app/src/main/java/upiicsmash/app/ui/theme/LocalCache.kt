package upiicsmash.app

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicInteger

object EstadoConexion {
    private const val FALLOS_PARA_OFFLINE = 3
    private val fallosConsecutivos = AtomicInteger(0)
    private val mainHandler = Handler(Looper.getMainLooper())

    var enLinea by mutableStateOf(true)
        private set

    var ultimoError by mutableStateOf("")
        private set

    private fun enMain(bloque: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            bloque()
        } else {
            mainHandler.post(bloque)
        }
    }

    fun reportarExito() {
        fallosConsecutivos.set(0)
        enMain {
            if (!enLinea) enLinea = true
            if (ultimoError.isNotEmpty()) ultimoError = ""
        }
    }

    fun reportarFallo(detalle: String = "") {
        val total = fallosConsecutivos.incrementAndGet()
        enMain {
            if (detalle.isNotEmpty()) ultimoError = detalle
            if (total >= FALLOS_PARA_OFFLINE && enLinea) {
                enLinea = false
            }
        }
    }

    fun reiniciar() {
        fallosConsecutivos.set(0)
        enMain {
            enLinea = true
            ultimoError = ""
        }
    }
}

object CacheLocal {
    const val MIEMBROS = "miembros.json"

    private var carpeta: File? = null

    fun iniciar(context: Context) {
        val directorio = File(context.filesDir, "cache")
        directorio.mkdirs()
        carpeta = directorio
    }

    fun nombreAsistencia(boleta: String): String =
        "asistencia_" + boleta.filter { it.isLetterOrDigit() } + ".json"

    fun nombreMiembro(boleta: String): String =
        "miembro_" + boleta.filter { it.isLetterOrDigit() } + ".json"

    fun guardar(nombre: String, texto: String) {
        val directorio = carpeta ?: return
        try {
            val destino = File(directorio, nombre)
            val temporal = File(directorio, "$nombre.tmp")
            temporal.writeText(texto, Charsets.UTF_8)
            if (!temporal.renameTo(destino)) {
                destino.writeText(texto, Charsets.UTF_8)
                temporal.delete()
            }
        } catch (e: Exception) {
            return
        }
    }

    fun leer(nombre: String): String? {
        val directorio = carpeta ?: return null
        return try {
            val archivo = File(directorio, nombre)
            if (archivo.exists()) archivo.readText(Charsets.UTF_8) else null
        } catch (e: Exception) {
            null
        }
    }

    fun fecha(nombre: String): Long {
        val directorio = carpeta ?: return 0L
        val archivo = File(directorio, nombre)
        return if (archivo.exists()) archivo.lastModified() else 0L
    }

    fun formatearFecha(milisegundos: Long): String =
        SimpleDateFormat("d/M/yyyy HH:mm", Locale.getDefault()).format(Date(milisegundos))
}
