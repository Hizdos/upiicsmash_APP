package upiicsmash.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SeccionAsistencia(boleta: String) {
    var registros by remember { mutableStateOf<List<Asistencia>>(emptyList()) }
    var mensaje by remember { mutableStateOf("Cargando asistencias...") }
    var recargar by remember { mutableIntStateOf(0) }

    LaunchedEffect(boleta, recargar) {
        AsistenciaRepository.historial(boleta)
            .onSuccess { historial ->
                registros = historial.registros
                mensaje = when {
                    historial.desdeCache ->
                        "Sin conexión. Datos guardados el ${CacheLocal.formatearFecha(historial.fecha)}"
                    historial.registros.isEmpty() -> "Sin asistencias registradas"
                    else -> ""
                }
            }
            .onFailure {
                mensaje = "Sin conexión y sin datos guardados"
            }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = "Asistencias: ${registros.size}", fontWeight = FontWeight.Bold)
        if (mensaje.isNotEmpty()) {
            Text(text = mensaje)
        }
        registros.take(10).forEach { registro ->
            Text(text = "${registro.fecha}   ${registro.hora}")
        }
        OutlinedButton(onClick = { recargar++ }) {
            Text("Actualizar asistencias")
        }
    }
}