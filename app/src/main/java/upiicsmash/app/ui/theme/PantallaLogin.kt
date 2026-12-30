package upiicsmash.app

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun LoginScreen(navController: NavController) {
    var esExterno by remember { mutableStateOf(false) }
    var identificador by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var verPassword by remember { mutableStateOf(false) }
    var clave by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var mostrarServidor by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val versionServidor = ServidorPc.version

    if (mostrarServidor) {
        DialogoServidor(onDismiss = { mostrarServidor = false })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        SelectorTemaApp(modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))

        Text(text = "UPIICSMASH", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text(text = "Registro y consulta de miembros del club")
        Spacer(Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            FilterChip(
                selected = !esExterno,
                onClick = {
                    esExterno = false
                    identificador = ""
                },
                label = { Text("Alumno IPN") }
            )
            FilterChip(
                selected = esExterno,
                onClick = {
                    esExterno = true
                    identificador = ""
                },
                label = { Text("Externo al IPN") }
            )
        }
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = identificador,
            onValueChange = { if (it.length <= 80) identificador = it },
            label = {
                Text(if (esExterno) "Correo o teléfono" else "Boleta, correo o teléfono")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (esExterno) KeyboardType.Email else KeyboardType.Text
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { if (it.length <= 64) password = it },
            label = { Text("Contraseña (si tu perfil tiene)") },
            singleLine = true,
            visualTransformation = if (verPassword) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(onClick = { verPassword = !verPassword }) {
                    Icon(
                        imageVector = if (verPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (verPassword) "Ocultar contraseña" else "Ver contraseña"
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                val idLimpio = identificador.trim()
                val esValido = if (esExterno) {
                    Validacion.correoValido(idLimpio) || Validacion.telefonoValido(idLimpio)
                } else {
                    Validacion.boletaValida(idLimpio) ||
                        Validacion.correoValido(idLimpio) ||
                        Validacion.telefonoValido(idLimpio)
                }
                if (!esValido) {
                    val aviso = if (esExterno) {
                        "Ingresa un correo o teléfono válido"
                    } else {
                        "Ingresa una boleta, correo o teléfono válido"
                    }
                    Toast.makeText(context, aviso, Toast.LENGTH_SHORT).show()
                    return@Button
                }
                cargando = true
                MiembrosRepository.login(
                    identificador = idLimpio,
                    password = password,
                    onOk = { miembro ->
                        cargando = false
                        Sesion.boleta = miembro.boleta
                        Sesion.esAdmin = false
                        navController.navigate(Listado) {
                            popUpTo<Login> { inclusive = true }
                        }
                    },
                    onError = { mensaje ->
                        cargando = false
                        Toast.makeText(context, mensaje, Toast.LENGTH_LONG).show()
                    }
                )
            }
        ) {
            Text(if (cargando) "Ingresando..." else "Entrar como miembro")
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                Sesion.cerrar()
                navController.navigate(Registro)
            }
        ) {
            Text("Registrarme")
        }

        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = clave,
            onValueChange = { clave = it },
            label = { Text("Clave de administrador") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                if (clave == Sesion.CLAVE_ADMIN) {
                    Sesion.boleta = ""
                    Sesion.esAdmin = true
                    navController.navigate(Listado) {
                        popUpTo<Login> { inclusive = true }
                    }
                } else {
                    Toast.makeText(context, "Clave incorrecta", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            Text("Entrar como administrador")
        }

        Spacer(Modifier.height(16.dp))
        TextButton(onClick = { mostrarServidor = true }) {
            Icon(Icons.Default.Settings, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Configurar servidor")
        }
        Text(
            text = remember(versionServidor) { ServidorPc.URL_BASE },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
