package upiicsmash.app

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroMiembroScreen(navController: NavController) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var esExterno by rememberSaveable { mutableStateOf(false) }
    var boleta by rememberSaveable { mutableStateOf("") }
    var carrera by rememberSaveable { mutableStateOf("") }
    var procedencia by rememberSaveable { mutableStateOf(Procedencias.upiicsa.id) }
    var nickname by rememberSaveable { mutableStateOf("") }
    var posicion by rememberSaveable { mutableStateOf("") }
    var personaje by rememberSaveable { mutableStateOf("") }
    var estado by rememberSaveable { mutableStateOf(Estados.ACTIVO) }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var mostrarCorreo by rememberSaveable { mutableStateOf(false) }
    var mostrarTelefono by rememberSaveable { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var verPassword by remember { mutableStateOf(false) }
    var foto by rememberSaveable { mutableStateOf<Uri?>(null) }
    var guardando by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val selector = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) foto = uri
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de miembro") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FotoPerfil(foto, 120.dp)
            OutlinedButton(onClick = {
                selector.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }) {
                Text("Elegir foto de perfil")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                FilterChip(
                    selected = !esExterno,
                    onClick = {
                        esExterno = false
                        if (procedencia == Procedencias.externo.id) {
                            procedencia = Procedencias.upiicsa.id
                        }
                        if (carrera == Validacion.CARRERA_EXTERNO) carrera = ""
                    },
                    label = { Text("Alumno del IPN") }
                )
                FilterChip(
                    selected = esExterno,
                    onClick = {
                        esExterno = true
                        procedencia = Procedencias.externo.id
                        boleta = ""
                    },
                    label = { Text("Externo al IPN") }
                )
            }

            OutlinedTextField(
                value = nombre,
                onValueChange = { nuevo ->
                    if (nuevo.length <= 50 && nuevo.all { it.isLetter() || it == ' ' }) nombre = nuevo
                },
                label = { Text("Nombre real") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = nickname,
                onValueChange = { if (it.length <= 20) nickname = it },
                label = { Text("Nickname") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (!esExterno) {
                OutlinedTextField(
                    value = boleta,
                    onValueChange = { nuevo ->
                        if (nuevo.length <= 10 && nuevo.all { it.isDigit() }) boleta = nuevo
                    },
                    label = { Text("Boleta") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                SelectorCarrera(
                    carrera = carrera,
                    onCambio = { carrera = it },
                    modifier = Modifier.fillMaxWidth()
                )
                SelectorEtiqueta(
                    titulo = "Procedencia",
                    seleccionado = procedencia,
                    opciones = listOf(Procedencias.upiicsa, Procedencias.otraIpn),
                    onCambio = { procedencia = it },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Text(
                    text = "Como alumno externo se te asignará un ID automático. Debes registrar al menos correo o teléfono para ingresar.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = carrera,
                    onValueChange = { if (it.length <= 60) carrera = it },
                    label = { Text("Escuela o carrera (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SelectorPersonaje(
                personajeId = personaje,
                onCambio = { personaje = it },
                modifier = Modifier.fillMaxWidth()
            )
            SelectorEtiqueta(
                titulo = "Estado",
                seleccionado = estado,
                opciones = Estados.sinSuspension,
                onCambio = { estado = it },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = posicion,
                onValueChange = { nuevo ->
                    if (nuevo.length <= 3 && nuevo.all { it.isDigit() }) posicion = nuevo
                },
                label = { Text("Posición en el último torneo semanal") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Contacto e inicio de sesión",
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )
            OutlinedTextField(
                value = correo,
                onValueChange = { if (it.length <= 80) correo = it },
                label = { Text(if (esExterno) "Correo electrónico" else "Correo electrónico (opcional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(checked = mostrarCorreo, onCheckedChange = { mostrarCorreo = it })
                Text(
                    text = "Mostrar correo en mi perfil público",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            OutlinedTextField(
                value = telefono,
                onValueChange = { nuevo ->
                    val limpio = nuevo.filter { it.isDigit() }
                    if (limpio.length <= 15) telefono = limpio
                },
                label = { Text(if (esExterno) "Número de teléfono" else "Número de teléfono (opcional)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(checked = mostrarTelefono, onCheckedChange = { mostrarTelefono = it })
                Text(
                    text = "Mostrar teléfono en mi perfil público",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            OutlinedTextField(
                value = password,
                onValueChange = { if (it.length <= 64) password = it },
                label = { Text("Contraseña (opcional, mín. ${Validacion.MIN_PASSWORD} caracteres)") },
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
            if (password.isNotEmpty()) {
                OutlinedTextField(
                    value = confirmarPassword,
                    onValueChange = { if (it.length <= 64) confirmarPassword = it },
                    label = { Text("Confirmar contraseña") },
                    singleLine = true,
                    visualTransformation = if (verPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                enabled = !guardando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                onClick = {
                    val fotoElegida = foto
                    val correoLimpio = Validacion.normalizarCorreo(correo)
                    val telLimpio = Validacion.limpiarTelefono(telefono)
                    val mensaje = when {
                        !Validacion.nombreValido(nombre) -> "Escribe un nombre válido"
                        !Validacion.nicknameValido(nickname) -> "El nickname debe tener de 2 a 20 caracteres"
                        !esExterno && !Validacion.boletaValida(boleta) -> "La boleta debe tener de 8 a 10 dígitos"
                        !esExterno && !Validacion.carreraValida(carrera) -> "Selecciona una carrera"
                        !Validacion.procedenciaValida(procedencia) -> "Selecciona tu procedencia"
                        esExterno && correoLimpio.isEmpty() && telLimpio.isEmpty() ->
                            "Ingresa al menos un correo o número de teléfono"
                        correoLimpio.isNotEmpty() && !Validacion.correoValido(correoLimpio) ->
                            "El correo electrónico no es válido"
                        telLimpio.isNotEmpty() && !Validacion.telefonoValido(telLimpio) ->
                            "El teléfono debe tener entre 10 y 15 dígitos"
                        !Validacion.passwordValida(password) ->
                            "La contraseña debe tener al menos ${Validacion.MIN_PASSWORD} caracteres"
                        password.isNotEmpty() && password != confirmarPassword ->
                            "Las contraseñas no coinciden"
                        !Validacion.personajeValido(personaje) -> "Selecciona tu personaje principal"
                        fotoElegida == null -> "Elige una foto de perfil"
                        else -> null
                    }
                    if (mensaje != null || fotoElegida == null) {
                        Toast.makeText(context, mensaje ?: "Faltan datos", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    guardando = true
                    val miembro = Miembro(
                        nombreReal = nombre.trim(),
                        nickname = nickname.trim(),
                        boleta = if (esExterno) "" else boleta,
                        carrera = if (esExterno) {
                            carrera.trim().ifEmpty { Validacion.CARRERA_EXTERNO }
                        } else {
                            carrera
                        },
                        posicionUltimoTorneo = posicion.toIntOrNull() ?: 0,
                        personajePrincipal = personaje,
                        estado = estado,
                        procedencia = procedencia,
                        correo = correoLimpio,
                        telefono = telLimpio,
                        mostrarCorreo = mostrarCorreo,
                        mostrarTelefono = mostrarTelefono
                    )
                    MiembrosRepository.registrar(
                        miembro = miembro,
                        foto = fotoElegida,
                        password = password,
                        onOk = { boletaFinal ->
                            guardando = false
                            Toast.makeText(context, "Miembro registrado", Toast.LENGTH_SHORT).show()
                            if (Sesion.esAdmin) {
                                navController.popBackStack()
                            } else {
                                Sesion.boleta = boletaFinal
                                navController.navigate(Listado) {
                                    popUpTo<Login> { inclusive = true }
                                }
                            }
                        },
                        onError = { error ->
                            guardando = false
                            Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            ) {
                Text(if (guardando) "Guardando..." else "Registrar")
            }
        }
    }
}
