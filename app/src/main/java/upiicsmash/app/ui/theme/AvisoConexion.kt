package upiicsmash.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AvisoSinConexion() {
    if (EstadoConexion.enLinea) return
    val ultima = CacheLocal.fecha(CacheLocal.MIEMBROS)
    val texto = if (ultima > 0L) {
        "Sin conexión. Datos guardados el ${CacheLocal.formatearFecha(ultima)}"
    } else {
        "Sin conexión con el servidor"
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(8.dp)
    ) {
        Text(
            text = texto,
            color = MaterialTheme.colorScheme.onErrorContainer,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        if (EstadoConexion.ultimoError.isNotEmpty()) {
            Text(
                text = EstadoConexion.ultimoError,
                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
