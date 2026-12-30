package upiicsmash.app

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePerfilScreen(navController: NavController, boleta: String) {
    val flujo = remember(boleta, ServidorPc.version) { MiembrosRepository.observarMiembro(boleta) }
    val miembro by flujo.collectAsState(initial = null)
    val actual: Miembro? = miembro

    var editando by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    var carrera by rememberSaveable { mutableStateOf("") }
    var posicion by rememberSaveable { mutableStateOf("") }
    var personaje by rememberSaveable { mutableStateOf("") }
    var procedencia by rememberSaveable { mutableStateOf("") }
    var estado by rememberSaveable { mutableStateOf(Estados.ACTIVO) }
    var dias by rememberSaveable { mutableStateOf("") }
    var marco by rememberSaveable { mutableStateOf("ninguno") }
    var fondo by rememberSaveable { mutableStateOf("") }
    var tema by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var mostrarCorreo by rememberSaveable { mutableStateOf(false) }
    var mostrarTelefono by rememberSaveable { mutableStateOf(false) }
    var nuevaPassword by remember { mutableStateOf("") }
    var confirmarPassword by remember { mutableStateOf("") }
    var quitarPassword by remember { mutableStateOf(false) }
    var verPassword by remember { mutableStateOf(false) }
    var nuevaFoto by rememberSaveable { mutableStateOf<Uri?>(null) }
    var nuevoFondo by rememberSaveable { mutableStateOf<Uri?>(null) }
    var confirmarBaja by remember { mutableStateOf(false) }
    var ocupado by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val esPropio = Sesion.boleta == boleta
    val puedeEditar = Sesion.esAdmin || esPropio

    val selector = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) nuevaFoto = uri
    }

    val selectorFondo = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            nuevoFondo = uri
            fondo = FONDO_PROPIO
        }
    }

    if (confirmarBaja) {
        AlertDialog(
            onDismissRequest = { confirmarBaja = false },
            title = { Text(if (esPropio) "Darse de baja" else "Dar de baja") },
            text = {
                Text(
                    if (esPropio) {
                        "¿Seguro que quieres darte de baja del club? Esta acción no se puede deshacer."
                    } else {
                        "¿Seguro que quieres dar de baja a este miembro? Esta acción no se puede deshacer."
                    }
                )
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                    onClick = {
                        confirmarBaja = false
                        ocupado = true
                        MiembrosRepository.eliminar(
                            boleta = boleta,
                            onOk = {
                                ocupado = false
                                Toast.makeText(context, "Baja realizada", Toast.LENGTH_SHORT).show()
                                if (esPropio) {
                                    Sesion.cerrar()
                                    navController.navigate(Login) {
                                        popUpTo<Listado> { inclusive = true }
                                    }
                                } else {
                                    navController.popBackStack()
                                }
                            },
                            onError = { error ->
                                ocupado = false
                                Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmarBaja = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Perfil del miembro") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Regresar")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (actual == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Miembro no encontrado")
            }
        } else {
            val esExterno = Validacion.esExterno(actual)
            val estadoActual = Estados.efectivo(actual)
            val puedeCambiarEstado = Sesion.esAdmin || estadoActual != Estados.SUSPENDIDO
            val imagenFondo: Any? = if (editando) {
                nuevoFondo ?: actual.fondoPropio
            } else {
                actual.fondoPropio
            }
            val temaVista = Temas.opcion(if (editando) tema else actual.tema)
            val temaActivo = if (editando) null else temaVista

            ContenedorTema(
                tema = temaActivo,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (temaVista != null) {
                        EncabezadoConTema(
                            foto = nuevaFoto ?: actual.fotoUrl,
                            tema = temaVista
                        )
                    } else {
                        EncabezadoPerfil(
                            foto = nuevaFoto ?: actual.fotoUrl,
                            marcoId = if (editando) marco else actual.marco,
                            fondoId = if (editando) fondo else actual.fondo,
                            fondoPropio = imagenFondo
                        )
                    }

                    if (editando) {
                        OutlinedButton(onClick = {
                            selector.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) {
                            Text("Cambiar foto")
                        }
                        SelectorTema(
                            temaId = tema,
                            onCambio = { tema = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (tema.isNotEmpty()) {
                            Text("Mientras el tema esté activo reemplaza el marco y el fondo")
                        }
                        SelectorMarco(
                            marcoId = marco,
                            onCambio = { marco = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        SelectorFondo(
                            fondoId = fondo,
                            imagenPropia = imagenFondo,
                            onCambio = { fondo = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                selectorFondo.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Text("Subir mi imagen de fondo")
                        }
                        Text(
                            if (esExterno) {
                                "ID de miembro: ${actual.boleta} (externo al IPN)"
                            } else {
                                "Boleta: ${actual.boleta} (no editable)"
                            }
                        )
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
                        if (esExterno) {
                            OutlinedTextField(
                                value = carrera,
                                onValueChange = { if (it.length <= 60) carrera = it },
                                label = { Text("Escuela o carrera (opcional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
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
                        }
                        SelectorPersonaje(
                            personajeId = personaje,
                            onCambio = { personaje = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (puedeCambiarEstado) {
                            SelectorEtiqueta(
                                titulo = "Estado",
                                seleccionado = estado,
                                opciones = if (Sesion.esAdmin) Estados.todos else Estados.sinSuspension,
                                onCambio = { estado = it },
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (Sesion.esAdmin && estado == Estados.SUSPENDIDO) {
                                OutlinedTextField(
                                    value = dias,
                                    onValueChange = { nuevo ->
                                        if (nuevo.length <= 3 && nuevo.all { it.isDigit() }) dias = nuevo
                                    },
                                    label = { Text("Días de suspensión") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            Text("Estado: suspendido (solo el administrador puede cambiarlo)")
                        }
                        OutlinedTextField(
                            value = posicion,
                            onValueChange = { nuevo ->
                                if (nuevo.length <= 3 && nuevo.all { it.isDigit() }) posicion = nuevo
                            },
                            label = { Text("Posición en el último torneo") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Contacto y visibilidad",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                        OutlinedTextField(
                            value = correo,
                            onValueChange = { if (it.length <= 80) correo = it },
                            label = { Text("Correo electrónico") },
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
                                text = "Mostrar correo en mi perfil",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                        OutlinedTextField(
                            value = telefono,
                            onValueChange = { nuevo ->
                                val limpio = nuevo.filter { it.isDigit() }
                                if (limpio.length <= 15) telefono = limpio
                            },
                            label = { Text("Número de teléfono") },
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
                                text = "Mostrar teléfono en mi perfil",
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }

                        Text(
                            text = "Seguridad",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                        Text(
                            text = if (actual.tienePassword) {
                                "Actualmente tu perfil tiene contraseña"
                            } else {
                                "Actualmente tu perfil no tiene contraseña"
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (actual.tienePassword) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Switch(
                                    checked = quitarPassword,
                                    onCheckedChange = {
                                        quitarPassword = it
                                        if (it) {
                                            nuevaPassword = ""
                                            confirmarPassword = ""
                                        }
                                    }
                                )
                                Text(
                                    text = "Quitar contraseña actual",
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                        if (!quitarPassword) {
                            OutlinedTextField(
                                value = nuevaPassword,
                                onValueChange = { if (it.length <= 64) nuevaPassword = it },
                                label = {
                                    Text(
                                        if (actual.tienePassword) {
                                            "Nueva contraseña (vacío = no cambiar)"
                                        } else {
                                            "Poner contraseña (mín. ${Validacion.MIN_PASSWORD} caracteres)"
                                        }
                                    )
                                },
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
                            if (nuevaPassword.isNotEmpty()) {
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
                        }

                        Button(
                            enabled = !ocupado,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                val suspendiendo = puedeCambiarEstado && estado == Estados.SUSPENDIDO
                                val usaImagenPropia = fondo == FONDO_PROPIO
                                val correoLimpio = Validacion.normalizarCorreo(correo)
                                val telLimpio = Validacion.limpiarTelefono(telefono)
                                val mensaje = when {
                                    !Validacion.nombreValido(nombre) -> "Escribe un nombre válido"
                                    !Validacion.nicknameValido(nickname) -> "El nickname debe tener de 2 a 20 caracteres"
                                    !esExterno && !Validacion.carreraValida(carrera) -> "Selecciona una carrera"
                                    !Validacion.procedenciaValida(procedencia) -> "Selecciona la procedencia"
                                    esExterno && correoLimpio.isEmpty() && telLimpio.isEmpty() ->
                                        "Debes mantener al menos un correo o teléfono para ingresar"
                                    correoLimpio.isNotEmpty() && !Validacion.correoValido(correoLimpio) ->
                                        "El correo electrónico no es válido"
                                    telLimpio.isNotEmpty() && !Validacion.telefonoValido(telLimpio) ->
                                        "El teléfono debe tener entre 10 y 15 dígitos"
                                    !quitarPassword && !Validacion.passwordValida(nuevaPassword) ->
                                        "La contraseña debe tener al menos ${Validacion.MIN_PASSWORD} caracteres"
                                    !quitarPassword && nuevaPassword.isNotEmpty() && nuevaPassword != confirmarPassword ->
                                        "Las contraseñas no coinciden"
                                    !Validacion.personajeValido(personaje) -> "Selecciona tu personaje principal"
                                    usaImagenPropia && nuevoFondo == null && actual.fondoPropio.isEmpty() ->
                                        "Sube una imagen para tu fondo"
                                    suspendiendo && (dias.toIntOrNull() ?: 0) <= 0 -> "Indica los días de suspensión"
                                    else -> null
                                }
                                if (mensaje != null) {
                                    Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                ocupado = true
                                val cambios = mutableMapOf<String, Any>(
                                    "nombreReal" to nombre.trim(),
                                    "nickname" to nickname.trim(),
                                    "carrera" to if (esExterno) {
                                        carrera.trim().ifEmpty { Validacion.CARRERA_EXTERNO }
                                    } else {
                                        carrera
                                    },
                                    "procedencia" to procedencia,
                                    "personajePrincipal" to personaje,
                                    "posicionUltimoTorneo" to (posicion.toIntOrNull() ?: 0),
                                    "marco" to marco,
                                    "fondo" to fondo,
                                    "tema" to tema,
                                    "correo" to correoLimpio,
                                    "telefono" to telLimpio,
                                    "mostrarCorreo" to mostrarCorreo,
                                    "mostrarTelefono" to mostrarTelefono
                                )
                                if (quitarPassword) {
                                    cambios["quitarPassword"] = true
                                } else if (nuevaPassword.isNotEmpty()) {
                                    cambios["password"] = nuevaPassword
                                }
                                if (!usaImagenPropia) cambios["fondoPropio"] = ""
                                if (puedeCambiarEstado) {
                                    cambios["estado"] = estado
                                    cambios["suspensionHasta"] = if (suspendiendo) {
                                        Estados.hastaMillis(dias.toInt())
                                    } else {
                                        0L
                                    }
                                }
                                MiembrosRepository.modificar(
                                    boleta = boleta,
                                    cambios = cambios,
                                    nuevaFoto = nuevaFoto,
                                    nuevoFondo = if (usaImagenPropia) nuevoFondo else null,
                                    onOk = {
                                        ocupado = false
                                        editando = false
                                        nuevaFoto = null
                                        nuevoFondo = null
                                        nuevaPassword = ""
                                        confirmarPassword = ""
                                        quitarPassword = false
                                        Toast.makeText(context, "Datos actualizados", Toast.LENGTH_SHORT).show()
                                    },
                                    onError = { error ->
                                        ocupado = false
                                        Toast.makeText(context, error, Toast.LENGTH_LONG).show()
                                    }
                                )
                            }
                        ) {
                            Text(if (ocupado) "Guardando..." else "Guardar")
                        }
                        OutlinedButton(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                editando = false
                                nuevaFoto = null
                                nuevoFondo = null
                                nuevaPassword = ""
                                confirmarPassword = ""
                                quitarPassword = false
                            }
                        ) {
                            Text("Cancelar")
                        }
                    } else {
                        Text(text = actual.nickname, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                        Text(text = actual.nombreReal, fontSize = 18.sp)
                        Procedencias.opcion(actual.procedencia)?.let { procedenciaActual ->
                            EtiquetaPunto(procedenciaActual.nombre, procedenciaActual.color)
                        }
                        EtiquetaPunto(
                            texto = Estados.texto(actual),
                            color = Estados.opcion(estadoActual).color
                        )
                        if (estadoActual == Estados.SUSPENDIDO) {
                            Text("Suspensión hasta: ${Estados.fecha(actual)}")
                        }
                        if (esExterno) {
                            if (puedeEditar) Text(text = "ID de miembro: ${actual.boleta}")
                        } else {
                            Text(text = "Boleta: ${actual.boleta}")
                        }
                        Text(text = "Carrera: ${actual.carrera}")
                        if (actual.correo.isNotEmpty() && (actual.mostrarCorreo || puedeEditar)) {
                            val etiqueta = if (!actual.mostrarCorreo) " (oculto)" else ""
                            Text(text = "Correo: ${actual.correo}$etiqueta")
                        }
                        if (actual.telefono.isNotEmpty() && (actual.mostrarTelefono || puedeEditar)) {
                            val etiqueta = if (!actual.mostrarTelefono) " (oculto)" else ""
                            Text(text = "Teléfono: ${actual.telefono}$etiqueta")
                        }
                        if (puedeEditar) {
                            Text(
                                text = "Contraseña: ${if (actual.tienePassword) "Configurada" else "Sin contraseña"}"
                            )
                        }
                        Text(
                            text = if (actual.posicionUltimoTorneo > 0) {
                                "Posición último torneo: ${actual.posicionUltimoTorneo}"
                            } else {
                                "Sin posición registrada"
                            }
                        )
                        Text(text = "Personaje principal", fontWeight = FontWeight.Bold)
                        ImagenPersonaje(actual.personajePrincipal, 120.dp)
                        Text(
                            text = Personajes.nombrePorId(actual.personajePrincipal)
                                .ifEmpty { "Sin personaje seleccionado" },
                            fontSize = 18.sp
                        )
                        Rocola(
                            boleta = actual.boleta,
                            tema = temaVista,
                            puedeSubir = puedeEditar
                        )
                        SeccionAsistencia(boleta = actual.boleta)
                        if (puedeEditar) {
                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { navController.navigate(PersonalizarTarjeta(boleta)) }
                            ) {
                                Text("Personalizar tarjeta de la lista")
                            }
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    nombre = actual.nombreReal
                                    nickname = actual.nickname
                                    carrera = actual.carrera
                                    procedencia = actual.procedencia
                                    personaje = actual.personajePrincipal
                                    posicion = actual.posicionUltimoTorneo.toString()
                                    marco = actual.marco
                                    fondo = actual.fondo
                                    tema = actual.tema
                                    correo = actual.correo
                                    telefono = actual.telefono
                                    mostrarCorreo = actual.mostrarCorreo
                                    mostrarTelefono = actual.mostrarTelefono
                                    nuevaPassword = ""
                                    confirmarPassword = ""
                                    quitarPassword = false
                                    nuevoFondo = null
                                    estado = estadoActual
                                    dias = if (estadoActual == Estados.SUSPENDIDO) {
                                        Estados.diasRestantes(actual).toString()
                                    } else {
                                        ""
                                    }
                                    editando = true
                                }
                            ) {
                                Text("Editar perfil")
                            }
                            Button(
                                enabled = !ocupado,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                onClick = { confirmarBaja = true }
                            ) {
                                Text(if (esPropio) "Darme de baja" else "Dar de baja / Banear")
                            }
                        }
                    }
                }
            }
        }
    }
}
