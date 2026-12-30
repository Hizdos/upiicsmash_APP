package upiicsmash.app

import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class OpcionEtiqueta(val id: String, val nombre: String, val color: Color)

object Estados {
    const val ACTIVO = "activo"
    const val SUSPENDIDO = "suspendido"
    const val GRADUADO = "graduado"

    private const val DIA_MS = 24L * 60 * 60 * 1000

    val activo = OpcionEtiqueta(ACTIVO, "Miembro activo", Color(0xFF2E7D32))
    val suspendido = OpcionEtiqueta(SUSPENDIDO, "Suspendido", Color(0xFFF9A825))
    val graduado = OpcionEtiqueta(GRADUADO, "Graduado", Color(0xFF1565C0))

    val todos = listOf(activo, suspendido, graduado)
    val sinSuspension = listOf(activo, graduado)

    fun opcion(id: String): OpcionEtiqueta = todos.firstOrNull { it.id == id } ?: activo

    fun efectivo(miembro: Miembro): String =
        if (miembro.estado == SUSPENDIDO && miembro.suspensionHasta <= System.currentTimeMillis()) {
            ACTIVO
        } else {
            miembro.estado
        }

    fun diasRestantes(miembro: Miembro): Int {
        val resta = miembro.suspensionHasta - System.currentTimeMillis()
        if (resta <= 0) return 0
        return ((resta + DIA_MS - 1) / DIA_MS).toInt()
    }

    fun hastaMillis(dias: Int): Long = System.currentTimeMillis() + dias * DIA_MS

    fun fecha(miembro: Miembro): String =
        SimpleDateFormat("d/M/yyyy", Locale.getDefault()).format(Date(miembro.suspensionHasta))

    fun texto(miembro: Miembro): String {
        val id = efectivo(miembro)
        if (id != SUSPENDIDO) return opcion(id).nombre
        val dias = diasRestantes(miembro)
        return if (dias == 1) "Suspendido: 1 día restante" else "Suspendido: $dias días restantes"
    }
}

object Procedencias {
    val GUINDA = Color(0xFF7B1E3A)

    val upiicsa = OpcionEtiqueta("upiicsa", "UPIICSA", GUINDA)
    val otraIpn = OpcionEtiqueta("otra_ipn", "Otra escuela del IPN", GUINDA)
    val externo = OpcionEtiqueta("externo", "Externo al IPN", Color(0xFF616161))

    val todas = listOf(upiicsa, otraIpn, externo)

    fun opcion(id: String): OpcionEtiqueta? = todas.firstOrNull { it.id == id }
}