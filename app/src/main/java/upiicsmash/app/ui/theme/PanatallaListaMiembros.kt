package upiicsmash.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListadoMiembrosScreen(navController: NavController) {
    val flujo = remember(ServidorPc.version) { MiembrosRepository.observarMiembros() }
    val miembros by flujo.collectAsState(initial = emptyList())
    var busqueda by rememberSaveable { mutableStateOf("") }
    var mostrarServidor by remember { mutableStateOf(false) }

    if (mostrarServidor) {
        DialogoServidor(onDismiss = { mostrarServidor = false })
    }

    val filtrados = miembros
        .filter { miembro ->
            val texto = busqueda.trim()
            texto.isEmpty() || listOf(
                miembro.boleta,
                miembro.nombreReal,
                miembro.nickname,
                miembro.carrera,
                if (miembro.mostrarCorreo) miembro.correo else "",
                if (miembro.mostrarTelefono) miembro.telefono else "",
                miembro.posicionUltimoTorneo.toString(),
                Estados.opcion(Estados.efectivo(miembro)).nombre,
                Procedencias.opcion(miembro.procedencia)?.nombre ?: ""
            ).any { campo -> campo.contains(texto, ignoreCase = true) }
        }
        .sortedBy { if (it.posicionUltimoTorneo <= 0) Int.MAX_VALUE else it.posicionUltimoTorneo }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(if (Sesion.esAdmin) "Miembros (Admin)" else "Miembros") },
                actions = {
                    IconButton(onClick = { navController.navigate(Profesores) }) {
                        Icon(Icons.Default.Cake, contentDescription = "Reseñas de profes")
                    }
                    IconButton(onClick = { navController.navigate(Torneos) }) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = "Bracket")
                    }
                    IconButton(onClick = { mostrarServidor = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "Configurar servidor")
                    }
                    if (!Sesion.esAdmin) {
                        IconButton(onClick = { navController.navigate(Detalle(Sesion.boleta)) }) {
                            Icon(Icons.Default.Person, contentDescription = "Mi perfil")
                        }
                    }
                    IconButton(onClick = {
                        Sesion.cerrar()
                        navController.navigate(Login) {
                            popUpTo<Listado> { inclusive = true }
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Salir")
                    }
                }
            )
        },
        floatingActionButton = {
            if (Sesion.esAdmin) {
                FloatingActionButton(onClick = { navController.navigate(Registro) }) {
                    Icon(Icons.Default.Add, contentDescription = "Agregar miembro")
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            AvisoSinConexion()
            // Accesos directos a Bracket y Reseñas de Profes adaptados al tema actual
            val paletaBracket = paletaBracketActual()
            val formaBanner = RoundedCornerShape(12.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(formaBanner)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    paletaBracket.fondo,
                                    paletaBracket.acentoOscuro,
                                    paletaBracket.tarjeta
                                )
                            )
                        )
                        .border(1.5.dp, paletaBracket.acento, formaBanner)
                        .clickable { navController.navigate(Torneos) }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = paletaBracket.acento,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "BRACKET",
                                color = paletaBracket.texto,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Torneos en vivo",
                                color = paletaBracket.textoSuave,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(formaBanner)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    paletaBracket.tarjeta,
                                    paletaBracket.acentoOscuro,
                                    paletaBracket.fondo
                                )
                            )
                        )
                        .border(1.5.dp, paletaBracket.acento, formaBanner)
                        .clickable { navController.navigate(Profesores) }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Cake,
                            contentDescription = null,
                            tint = paletaBracket.acento,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "PROFES",
                                color = paletaBracket.texto,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "Reseñas y pasteles",
                                color = paletaBracket.textoSuave,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar por boleta, nombre, nickname, carrera, estado o posición") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
            if (filtrados.isEmpty()) {
                Text(
                    text = "No hay miembros para mostrar",
                    modifier = Modifier.padding(16.dp)
                )
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtrados, key = { it.boleta }) { miembro ->
                    TarjetaMiembroPersonalizada(
                        miembro = miembro,
                        onClick = { navController.navigate(Detalle(miembro.boleta)) }
                    )
                }
            }
        }
    }
}
