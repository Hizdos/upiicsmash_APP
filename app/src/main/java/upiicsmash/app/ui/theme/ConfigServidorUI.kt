package upiicsmash.app

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun DialogoServidor(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var urlTexto by remember { mutableStateOf(ServidorPc.URL_BASE) }
    var probando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = { if (!probando) onDismiss() },
        title = { Text("Configurar servidor") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pega la URL de Cloudflare Tunnel",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = urlTexto,
                    onValueChange = {
                        urlTexto = it
                        mensaje = ""
                    },
                    label = { Text("URL del servidor") },
                    placeholder = { Text("https://ejemplo.trycloudflare.com") },
                    singleLine = true,
                    enabled = !probando,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    enabled = !probando && urlTexto.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        probando = true
                        mensaje = "Probando conexión..."
                        esError = false
                        scope.launch {
                            ServidorPc.probarConexion(urlTexto)
                                .onSuccess { urlOk ->
                                    urlTexto = urlOk
                                    esError = false
                                    mensaje = "Conexión exitosa con $urlOk"
                                }
                                .onFailure { error ->
                                    esError = true
                                    mensaje = error.message ?: "No se pudo conectar"
                                }
                            probando = false
                        }
                    }
                ) {
                    Text(if (probando) "Probando..." else "Probar conexión")
                }
                if (mensaje.isNotEmpty()) {
                    Text(
                        text = mensaje,
                        color = if (esError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !probando,
                onClick = {
                    if (ServidorPc.guardarUrl(context, urlTexto)) {
                        Toast.makeText(context, "Servidor actualizado", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    } else {
                        esError = true
                        mensaje = "Ingresa una URL válida"
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(
                enabled = !probando,
                onClick = onDismiss
            ) {
                Text("Cancelar")
            }
        }
    )
}
