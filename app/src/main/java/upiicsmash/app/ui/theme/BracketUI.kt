package upiicsmash.app

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ColoresBracket(
    val oscuro: Boolean,
    val fondo: Color,
    val fondoGradiente: List<Color>,
    val fondoSecundario: Color,
    val tarjeta: Color,
    val tarjetaElevada: Color,
    val borde: Color,
    val acento: Color,
    val acentoOscuro: Color,
    val onAcento: Color,
    val ganador: Color,
    val ganadorFondo: Color,
    val enVivo: Color,
    val verde: Color,
    val ambar: Color,
    val texto: Color,
    val textoSuave: Color,
    val scorePendiente: Color,
    val lineaBracket: Color
)

@Composable
fun paletaBracketActual(): ColoresBracket {
    val seleccion = Preferencias.tema
    val tema = Temas.opcion(seleccion)
    val sistemaOscuro = isSystemInDarkTheme()
    val cs = MaterialTheme.colorScheme
    val oscuro = when {
        tema != null -> tema.oscuro
        seleccion == TemaApp.CLARO -> false
        seleccion == TemaApp.OSCURO -> true
        else -> sistemaOscuro
    }

    val fondo = if (tema != null) {
        tema.colores.first()
    } else if (oscuro) {
        Color(0xFF0A0B0E)
    } else {
        cs.background
    }

    val acento = when {
        tema != null -> tema.acento
        oscuro -> Color(0xFFE5192D)
        else -> cs.primary
    }

    val texto = tema?.texto ?: if (oscuro) Color(0xFFF4F6FA) else cs.onBackground
    val textoSuave = texto.copy(alpha = if (oscuro) 0.68f else 0.62f)

    val tarjeta = if (oscuro) {
        lerp(fondo, Color.White, 0.08f)
    } else {
        lerp(Color.White, fondo, 0.25f)
    }
    val tarjetaElevada = if (oscuro) {
        lerp(fondo, Color.White, 0.13f)
    } else {
        Color.White
    }
    val fondoSecundario = if (oscuro) {
        lerp(fondo, Color.White, 0.04f)
    } else {
        lerp(fondo, Color.Black, 0.035f)
    }

    val fondoGradiente = when {
        tema != null -> tema.colores
        oscuro -> listOf(Color(0xFF1B090D), fondo)
        else -> listOf(lerp(acento, fondo, 0.85f), fondo)
    }

    val ganador = if (tema != null) tema.acento else Color(0xFFF57C00)
    val ganadorFondo = lerp(tarjetaElevada, ganador, if (oscuro) 0.28f else 0.16f)
    val acentoOscuro = lerp(fondo, acento, if (oscuro) 0.30f else 0.16f)
    val borde = if (tema != null) {
        tema.acento.copy(alpha = if (oscuro) 0.38f else 0.30f)
    } else if (oscuro) {
        Color(0xFF2B3244)
    } else {
        cs.outlineVariant
    }

    return ColoresBracket(
        oscuro = oscuro,
        fondo = fondo,
        fondoGradiente = fondoGradiente,
        fondoSecundario = fondoSecundario,
        tarjeta = tarjeta,
        tarjetaElevada = tarjetaElevada,
        borde = borde,
        acento = acento,
        acentoOscuro = acentoOscuro,
        onAcento = Color.White,
        ganador = ganador,
        ganadorFondo = ganadorFondo,
        enVivo = if (tema != null) tema.acento else Color(0xFFFF2E43),
        verde = if (oscuro) Color(0xFF2ECC71) else Color(0xFF2E7D32),
        ambar = if (oscuro) Color(0xFFF5B041) else Color(0xFFD98200),
        texto = texto,
        textoSuave = textoSuave,
        scorePendiente = if (oscuro) {
            lerp(tarjetaElevada, Color.White, 0.12f)
        } else {
            lerp(fondo, Color.Black, 0.08f)
        },
        lineaBracket = texto.copy(alpha = if (oscuro) 0.32f else 0.28f)
    )
}

@Composable
private fun EncabezadoBracketEsports(
    paleta: ColoresBracket,
    titulo: String,
    subtitulo: String,
    onBack: () -> Unit,
    acciones: @Composable () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(paleta.fondoGradiente))
            .statusBarsPadding()
    ) {
        // Barra superior con logos oficiales Smash + UPIICSA adaptados al tema
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = paleta.texto
                )
            }
            Image(
                painter = painterResource(id = R.drawable.logo_smash_ultimate),
                contentDescription = "Super Smash Bros. Ultimate",
                colorFilter = ColorFilter.tint(paleta.texto),
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(34.dp)
            )
            Box(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .width(1.5.dp)
                    .height(24.dp)
                    .background(paleta.acento)
            )
            Image(
                painter = painterResource(id = R.drawable.logo_upiicsa),
                contentDescription = "UPIICSA",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(30.dp)
            )
            Spacer(Modifier.weight(1f))
            // Indicador EN VIVO
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(paleta.acentoOscuro)
                    .border(1.dp, paleta.acento, RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (EstadoConexion.enLinea) paleta.verde else paleta.enVivo
                        )
                )
                Text(
                    text = if (EstadoConexion.enLinea) "EN VIVO" else "OFFLINE",
                    color = paleta.texto,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
            }
        }

        // Cinta de título adaptada al tema
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(paleta.acentoOscuro, paleta.tarjeta, paleta.fondo)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(36.dp)
                    .background(paleta.acento)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo.uppercase(),
                    color = paleta.texto,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitulo,
                    color = paleta.textoSuave,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            acciones()
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(paleta.acento, paleta.acento.copy(alpha = 0.4f), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
private fun TarjetaEstadistica(
    paleta: ColoresBracket,
    valor: String,
    etiqueta: String,
    icono: ImageVector,
    colorAcento: Color,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(8.dp)
    Column(
        modifier = modifier
            .clip(forma)
            .background(paleta.tarjeta)
            .border(1.dp, colorAcento.copy(alpha = 0.55f), forma)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = colorAcento,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = valor,
            color = paleta.texto,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = etiqueta,
            color = colorAcento,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun BadgeEstadoTorneo(paleta: ColoresBracket, estado: String) {
    val color = when (estado) {
        "finalizado" -> paleta.verde
        "registro" -> paleta.ambar
        else -> paleta.enVivo
    }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color, RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = BracketUtils.textoEstado(estado),
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.6.sp
        )
    }
}

@Composable
fun TorneosScreen(navController: NavController) {
    val paleta = paletaBracketActual()
    val flujoTorneos = remember(ServidorPc.version) { BracketRepository.observarTorneos() }
    val torneos by flujoTorneos.collectAsState(initial = emptyList())
    var mostrarCrear by remember { mutableStateOf(false) }

    if (mostrarCrear) {
        DialogoCrearTorneo(
            paleta = paleta,
            onDismiss = { mostrarCrear = false },
            onCreado = { idNuevo ->
                mostrarCrear = false
                navController.navigate(BracketDetalle(idNuevo))
            }
        )
    }

    val enCurso = torneos.count { it.estado == "en_curso" }
    val finalizados = torneos.count { it.estado == "finalizado" }
    val totalJugadores = torneos.sumOf { it.totalJugadores }

    Scaffold(
        containerColor = paleta.fondo,
        floatingActionButton = {
            if (Sesion.esAdmin) {
                FloatingActionButton(
                    onClick = { mostrarCrear = true },
                    containerColor = paleta.acento,
                    contentColor = paleta.onAcento
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Crear torneo")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(paleta.fondo, paleta.fondoGradiente.last())))
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            EncabezadoBracketEsports(
                paleta = paleta,
                titulo = "Bracket",
                subtitulo = if (Sesion.esAdmin) {
                    "Administración de torneos en tiempo real"
                } else {
                    "Torneos del club UPIICSMASH · Actualización en vivo"
                },
                onBack = { navController.popBackStack() }
            )

            AvisoSinConexion()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TarjetaEstadistica(
                    paleta = paleta,
                    valor = torneos.size.toString(),
                    etiqueta = "TORNEOS",
                    icono = Icons.Default.EmojiEvents,
                    colorAcento = paleta.textoSuave,
                    modifier = Modifier.weight(1f)
                )
                TarjetaEstadistica(
                    paleta = paleta,
                    valor = enCurso.toString(),
                    etiqueta = "EN CURSO",
                    icono = Icons.Default.PlayArrow,
                    colorAcento = paleta.enVivo,
                    modifier = Modifier.weight(1f)
                )
                TarjetaEstadistica(
                    paleta = paleta,
                    valor = finalizados.toString(),
                    etiqueta = "CERRADOS",
                    icono = Icons.Default.CheckCircle,
                    colorAcento = paleta.verde,
                    modifier = Modifier.weight(1f)
                )
                TarjetaEstadistica(
                    paleta = paleta,
                    valor = totalJugadores.toString(),
                    etiqueta = "JUGADORES",
                    icono = Icons.Default.Groups,
                    colorAcento = paleta.ambar,
                    modifier = Modifier.weight(1f)
                )
            }

            if (torneos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = paleta.textoSuave,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Aún no hay torneos creados",
                            color = paleta.texto,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (Sesion.esAdmin) {
                                "Pulsa + para crear el primer bracket"
                            } else {
                                "Cuando un administrador cree un torneo aparecerá aquí en vivo"
                            },
                            color = paleta.textoSuave,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(torneos, key = { it.id }) { torneo ->
                        TarjetaTorneoCard(
                            paleta = paleta,
                            torneo = torneo,
                            onClick = { navController.navigate(BracketDetalle(torneo.id)) }
                        )
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun TarjetaTorneoCard(
    paleta: ColoresBracket,
    torneo: TorneoResumen,
    onClick: () -> Unit
) {
    val forma = RoundedCornerShape(10.dp)
    val acento = when (torneo.estado) {
        "finalizado" -> paleta.verde
        "registro" -> paleta.ambar
        else -> paleta.acento
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(paleta.tarjeta)
            .border(1.dp, paleta.borde, forma)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .width(5.dp)
                .height(94.dp)
                .background(acento)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = torneo.nombre,
                    color = paleta.texto,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                BadgeEstadoTorneo(paleta, torneo.estado)
            }
            Text(
                text = listOfNotNull(
                    torneo.fecha.takeIf { it.isNotEmpty() },
                    "${torneo.totalJugadores} jugadores",
                    "Bo${torneo.mejorDe}"
                ).joinToString(" · "),
                color = paleta.textoSuave,
                fontSize = 12.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (torneo.campeon.isNotEmpty()) {
                        "Campeón: ${torneo.campeon}"
                    } else {
                        "Partidas: ${torneo.partidasFinalizadas}/${torneo.totalPartidas}" +
                            if (torneo.partidasEnVivo > 0) " · ${torneo.partidasEnVivo} en juego" else ""
                    },
                    color = if (torneo.campeon.isNotEmpty()) paleta.ganador else paleta.texto,
                    fontSize = 12.sp,
                    fontWeight = if (torneo.campeon.isNotEmpty()) FontWeight.Bold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "VER ›",
                    color = paleta.acento,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun BracketDetalleScreen(navController: NavController, torneoId: Int) {
    val paleta = paletaBracketActual()
    val flujo = remember(torneoId, ServidorPc.version) { BracketRepository.observarTorneo(torneoId) }
    val detalle by flujo.collectAsState(initial = null)
    var zoom by remember { mutableFloatStateOf(0.85f) }
    var partidaSeleccionada by remember { mutableStateOf<PartidaTorneo?>(null) }
    var confirmarEliminar by remember { mutableStateOf(false) }
    var mostrarEstado by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val actual = detalle
    val partidaViva = partidaSeleccionada?.let { sel ->
        actual?.partidas?.firstOrNull { it.id == sel.id } ?: sel
    }

    if (partidaViva != null && actual != null) {
        if (Sesion.esAdmin) {
            DialogoEditarPartida(
                paleta = paleta,
                torneo = actual.torneo,
                partida = partidaViva,
                onDismiss = { partidaSeleccionada = null },
                onGuardado = { partidaSeleccionada = null }
            )
        } else {
            DialogoVerPartida(
                paleta = paleta,
                torneo = actual.torneo,
                partida = partidaViva,
                onDismiss = { partidaSeleccionada = null }
            )
        }
    }

    if (confirmarEliminar && actual != null) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            containerColor = paleta.tarjetaElevada,
            titleContentColor = paleta.texto,
            textContentColor = paleta.textoSuave,
            title = { Text("Eliminar torneo") },
            text = { Text("¿Seguro que deseas eliminar \"${actual.torneo.nombre}\" y todas sus partidas?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = paleta.acento,
                        contentColor = paleta.onAcento
                    ),
                    onClick = {
                        confirmarEliminar = false
                        BracketRepository.eliminarTorneo(
                            id = actual.torneo.id,
                            onOk = {
                                Toast.makeText(context, "Torneo eliminado", Toast.LENGTH_SHORT).show()
                                navController.popBackStack()
                            },
                            onError = { err ->
                                Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) {
                    Text("Cancelar", color = paleta.textoSuave)
                }
            }
        )
    }

    if (mostrarEstado && actual != null) {
        AlertDialog(
            onDismissRequest = { mostrarEstado = false },
            containerColor = paleta.tarjetaElevada,
            titleContentColor = paleta.texto,
            title = { Text("Estado del torneo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("registro" to "Por iniciar", "en_curso" to "En curso", "finalizado" to "Finalizado")
                        .forEach { (id, etiqueta) ->
                            val activo = actual.torneo.estado == id
                            OutlinedButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    mostrarEstado = false
                                    BracketRepository.actualizarTorneo(
                                        id = actual.torneo.id,
                                        estado = id,
                                        onOk = {
                                            Toast.makeText(context, "Estado actualizado", Toast.LENGTH_SHORT).show()
                                        },
                                        onError = { err ->
                                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            ) {
                                Text(
                                    text = if (activo) "✓ $etiqueta" else etiqueta,
                                    color = if (activo) paleta.ganador else paleta.texto
                                )
                            }
                        }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarEstado = false }) {
                    Text("Cerrar", color = paleta.textoSuave)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(paleta.fondo)
    ) {
        EncabezadoBracketEsports(
            paleta = paleta,
            titulo = actual?.torneo?.nombre ?: "Bracket",
            subtitulo = if (actual != null) {
                "${actual.torneo.totalJugadores} jugadores · Eliminación directa · Bo${actual.torneo.mejorDe}"
            } else {
                "Cargando torneo..."
            },
            onBack = { navController.popBackStack() },
            acciones = {
                if (Sesion.esAdmin && actual != null) {
                    IconButton(onClick = { confirmarEliminar = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar torneo",
                            tint = paleta.enVivo
                        )
                    }
                }
            }
        )

        AvisoSinConexion()

        if (actual == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Cargando bracket...",
                    color = paleta.textoSuave
                )
            }
            return@Column
        }

        // Barra de estado + campeón + controles de zoom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(paleta.fondoSecundario)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = Sesion.esAdmin) { mostrarEstado = true }
            ) {
                BadgeEstadoTorneo(paleta, actual.torneo.estado)
                if (actual.torneo.campeon.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = paleta.ganador,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = actual.torneo.campeon,
                            color = paleta.ganador,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else if (Sesion.esAdmin) {
                    Text(
                        text = "Toca una partida para editar",
                        color = paleta.textoSuave,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { zoom = (zoom - 0.15f).coerceAtLeast(0.45f) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.ZoomOut,
                        contentDescription = "Alejar",
                        tint = paleta.texto,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "${(zoom * 100).toInt()}%",
                    color = paleta.texto,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                IconButton(
                    onClick = { zoom = (zoom + 0.15f).coerceAtMost(1.5f) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Default.ZoomIn,
                        contentDescription = "Acercar",
                        tint = paleta.texto,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
        HorizontalDivider(color = paleta.borde, thickness = 1.dp)

        VistaArbolBracket(
            paleta = paleta,
            torneo = actual.torneo,
            partidas = actual.partidas,
            zoom = zoom,
            onMatchClick = { partida -> partidaSeleccionada = partida },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun VistaArbolBracket(
    paleta: ColoresBracket,
    torneo: TorneoResumen,
    partidas: List<PartidaTorneo>,
    zoom: Float,
    onMatchClick: (PartidaTorneo) -> Unit,
    modifier: Modifier = Modifier
) {
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()

    val totalRondas = torneo.totalRondas.coerceAtLeast(1)
    val matchesR1 = 1 shl (totalRondas - 1)

    val codeW: Dp = 24.dp * zoom
    val cardW: Dp = 196.dp * zoom
    val colW: Dp = codeW + cardW
    val connectorW: Dp = 32.dp * zoom
    val headerH: Dp = 34.dp
    val baseSlotH: Dp = 74.dp * zoom
    val cardH: Dp = 56.dp * zoom

    val treeW = colW * totalRondas + connectorW * (totalRondas - 1) + 28.dp
    val treeH = baseSlotH * matchesR1 + 24.dp

    val porPosicion = remember(partidas) {
        partidas.associateBy { it.ronda to it.indice }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(paleta.fondo, paleta.fondoGradiente.last())))
            .horizontalScroll(hScroll)
            .verticalScroll(vScroll)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column {
            // Encabezados de ronda
            Row(modifier = Modifier.height(headerH)) {
                for (r in 1..totalRondas) {
                    Box(
                        modifier = Modifier
                            .width(colW)
                            .fillMaxHeight()
                            .padding(start = codeW, bottom = 6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (r == totalRondas) paleta.acentoOscuro else paleta.tarjeta
                            )
                            .border(
                                1.dp,
                                if (r == totalRondas) paleta.acento else paleta.borde,
                                RoundedCornerShape(4.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = BracketUtils.nombreRonda(r, totalRondas).uppercase(),
                            color = if (r == totalRondas) paleta.texto else paleta.textoSuave,
                            fontSize = (10f * zoom.coerceAtLeast(0.75f)).sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.7.sp,
                            maxLines = 1
                        )
                    }
                    if (r < totalRondas) Spacer(Modifier.width(connectorW))
                }
            }

            // Lienzo con conectores ortogonales + tarjetas de partida estilo Challonge
            Box(
                modifier = Modifier
                    .width(treeW)
                    .height(treeH)
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val colWPx = colW.toPx()
                    val connWPx = connectorW.toPx()
                    val baseSlotPx = baseSlotH.toPx()
                    val codeWPx = codeW.toPx()
                    val strokePx = (1.8f * zoom).coerceAtLeast(1.1f) * density

                    for (r in 1 until totalRondas) {
                        val count = 1 shl (totalRondas - r)
                        val spacing = baseSlotPx * (1 shl (r - 1))
                        val nextSpacing = baseSlotPx * (1 shl r)
                        val leftX = (r - 1) * (colWPx + connWPx)
                        val startX = leftX + colWPx
                        val midX = startX + connWPx / 2f
                        val endX = startX + connWPx + codeWPx

                        for (i in 0 until count) {
                            val partida = porPosicion[r to i]
                            val decidido = partida != null && partida.ganador != 0
                            val colorLinea = if (decidido) {
                                paleta.ganador.copy(alpha = 0.9f)
                            } else {
                                paleta.lineaBracket
                            }
                            val startY = (i + 0.5f) * spacing
                            val targetY = ((i / 2) + 0.5f) * nextSpacing

                            drawLine(
                                color = colorLinea,
                                start = Offset(startX, startY),
                                end = Offset(midX, startY),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = colorLinea,
                                start = Offset(midX, startY),
                                end = Offset(midX, targetY),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = colorLinea,
                                start = Offset(midX, targetY),
                                end = Offset(endX, targetY),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }

                for (r in 1..totalRondas) {
                    val count = 1 shl (totalRondas - r)
                    val spacing = baseSlotH * (1 shl (r - 1))
                    val leftX = (colW + connectorW) * (r - 1)

                    for (i in 0 until count) {
                        val partida = porPosicion[r to i] ?: continue
                        val topY = spacing * (i + 0.5f) - cardH / 2
                        CartaPartidaBracket(
                            paleta = paleta,
                            partida = partida,
                            codeW = codeW,
                            cardW = cardW,
                            cardH = cardH,
                            zoom = zoom,
                            onClick = { onMatchClick(partida) },
                            modifier = Modifier.offset(x = leftX, y = topY)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartaPartidaBracket(
    paleta: ColoresBracket,
    partida: PartidaTorneo,
    codeW: Dp,
    cardW: Dp,
    cardH: Dp,
    zoom: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val forma = RoundedCornerShape(4.dp)
    val colorBorde = when {
        partida.enVivo -> paleta.enVivo
        partida.ganador != 0 -> paleta.ganador.copy(alpha = 0.7f)
        else -> paleta.borde
    }
    val grosorBorde = if (partida.enVivo) 1.8.dp else 1.dp
    val scoreW = (28.dp * zoom).coerceAtLeast(18.dp)
    val fontNombre = (11f * zoom).coerceAtLeast(8.5f).sp
    val fontScore = (11f * zoom).coerceAtLeast(8.5f).sp
    val fontCodigo = (9.5f * zoom).coerceAtLeast(7.5f).sp

    Row(
        modifier = modifier
            .width(codeW + cardW)
            .height(cardH),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(codeW)
                .padding(end = 3.dp),
            contentAlignment = Alignment.CenterEnd
        ) {
            Text(
                text = partida.codigo,
                color = if (partida.enVivo) paleta.enVivo else paleta.textoSuave,
                fontSize = fontCodigo,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }

        Column(
            modifier = Modifier
                .width(cardW)
                .fillMaxHeight()
                .clip(forma)
                .background(paleta.tarjetaElevada)
                .border(grosorBorde, colorBorde, forma)
                .clickable(onClick = onClick)
        ) {
            FilaJugadorBracket(
                paleta = paleta,
                nombre = partida.j1Nombre.ifEmpty { if (partida.esBye) "BYE" else "TBD" },
                personaje = partida.j1Personaje,
                score = partida.j1Score,
                esGanador = partida.ganador == 1,
                esVacio = partida.j1Nombre.isEmpty(),
                scoreW = scoreW,
                fontNombre = fontNombre,
                fontScore = fontScore,
                iconSize = (16.dp * zoom).coerceAtLeast(10.dp),
                modifier = Modifier.weight(1f)
            )
            HorizontalDivider(color = paleta.borde, thickness = 0.8.dp)
            FilaJugadorBracket(
                paleta = paleta,
                nombre = partida.j2Nombre.ifEmpty { if (partida.esBye) "BYE" else "TBD" },
                personaje = partida.j2Personaje,
                score = partida.j2Score,
                esGanador = partida.ganador == 2,
                esVacio = partida.j2Nombre.isEmpty(),
                scoreW = scoreW,
                fontNombre = fontNombre,
                fontScore = fontScore,
                iconSize = (16.dp * zoom).coerceAtLeast(10.dp),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun FilaJugadorBracket(
    paleta: ColoresBracket,
    nombre: String,
    personaje: String,
    score: Int,
    esGanador: Boolean,
    esVacio: Boolean,
    scoreW: Dp,
    fontNombre: TextUnit,
    fontScore: TextUnit,
    iconSize: Dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (esGanador) paleta.ganadorFondo else Color.Transparent),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (personaje.isNotEmpty() && !esVacio) {
            Spacer(Modifier.width(4.dp))
            ImagenPersonaje(id = personaje, tamano = iconSize)
        }
        Text(
            text = nombre,
            color = when {
                esVacio -> paleta.textoSuave.copy(alpha = 0.55f)
                else -> paleta.texto
            },
            fontSize = fontNombre,
            fontWeight = if (esGanador) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 5.dp)
        )
        Box(
            modifier = Modifier
                .width(scoreW)
                .fillMaxHeight()
                .background(if (esGanador) paleta.ganador else paleta.scorePendiente),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (esVacio) "-" else score.toString(),
                color = if (esGanador) Color.White else paleta.texto,
                fontSize = fontScore,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
private fun DialogoVerPartida(
    paleta: ColoresBracket,
    torneo: TorneoResumen,
    partida: PartidaTorneo,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = paleta.tarjetaElevada,
        titleContentColor = paleta.texto,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Partida ${partida.codigo}", fontWeight = FontWeight.ExtraBold)
                Text(
                    text = BracketUtils.nombreRonda(partida.ronda, torneo.totalRondas),
                    color = paleta.textoSuave,
                    fontSize = 13.sp
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (partida.enVivo) {
                    Text(
                        text = "● PARTIDA EN CURSO",
                        color = paleta.enVivo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                FilaResumenPartida(
                    paleta = paleta,
                    nombre = partida.j1Nombre.ifEmpty { if (partida.esBye) "BYE" else "Por definir" },
                    personaje = partida.j1Personaje,
                    score = partida.j1Score,
                    esGanador = partida.ganador == 1
                )
                Text(
                    text = "VS",
                    color = paleta.textoSuave,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                FilaResumenPartida(
                    paleta = paleta,
                    nombre = partida.j2Nombre.ifEmpty { if (partida.esBye) "BYE" else "Por definir" },
                    personaje = partida.j2Personaje,
                    score = partida.j2Score,
                    esGanador = partida.ganador == 2
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = paleta.texto)
            }
        }
    )
}

@Composable
private fun FilaResumenPartida(
    paleta: ColoresBracket,
    nombre: String,
    personaje: String,
    score: Int,
    esGanador: Boolean
) {
    val forma = RoundedCornerShape(8.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(if (esGanador) paleta.ganadorFondo else paleta.tarjeta)
            .border(1.dp, if (esGanador) paleta.ganador else paleta.borde, forma)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (personaje.isNotEmpty()) {
            ImagenPersonaje(personaje, 28.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = nombre,
            color = paleta.texto,
            fontWeight = if (esGanador) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (esGanador) paleta.ganador else paleta.scorePendiente),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = score.toString(),
                color = if (esGanador) Color.White else paleta.texto,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun DialogoEditarPartida(
    paleta: ColoresBracket,
    torneo: TorneoResumen,
    partida: PartidaTorneo,
    onDismiss: () -> Unit,
    onGuardado: () -> Unit
) {
    val context = LocalContext.current
    var j1Nombre by remember(partida.id) { mutableStateOf(partida.j1Nombre) }
    var j2Nombre by remember(partida.id) { mutableStateOf(partida.j2Nombre) }
    var j1Score by remember(partida.id) { mutableIntStateOf(partida.j1Score) }
    var j2Score by remember(partida.id) { mutableIntStateOf(partida.j2Score) }
    var ganador by remember(partida.id) { mutableIntStateOf(partida.ganador) }
    var enVivo by remember(partida.id) { mutableStateOf(partida.enVivo) }
    var guardando by remember { mutableStateOf(false) }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = paleta.texto,
        unfocusedTextColor = paleta.texto,
        focusedLabelColor = paleta.acento,
        unfocusedLabelColor = paleta.textoSuave,
        focusedBorderColor = paleta.acento,
        unfocusedBorderColor = paleta.borde
    )

    AlertDialog(
        onDismissRequest = { if (!guardando) onDismiss() },
        containerColor = paleta.tarjetaElevada,
        titleContentColor = paleta.texto,
        title = {
            Text(
                text = "Partida ${partida.codigo} · ${BracketUtils.nombreRonda(partida.ronda, torneo.totalRondas)}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = j1Nombre,
                    onValueChange = { j1Nombre = it },
                    label = { Text("Jugador 1") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Marcador J1", color = paleta.textoSuave, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (j1Score > 0) j1Score-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "Restar", tint = paleta.texto)
                        }
                        Text(
                            text = j1Score.toString(),
                            color = paleta.texto,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            modifier = Modifier.width(28.dp),
                            textAlign = TextAlign.Center
                        )
                        IconButton(onClick = { j1Score++ }) {
                            Icon(Icons.Default.Add, contentDescription = "Sumar", tint = paleta.texto)
                        }
                    }
                }

                HorizontalDivider(color = paleta.borde)

                OutlinedTextField(
                    value = j2Nombre,
                    onValueChange = { j2Nombre = it },
                    label = { Text("Jugador 2") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Marcador J2", color = paleta.textoSuave, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (j2Score > 0) j2Score-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "Restar", tint = paleta.texto)
                        }
                        Text(
                            text = j2Score.toString(),
                            color = paleta.texto,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            modifier = Modifier.width(28.dp),
                            textAlign = TextAlign.Center
                        )
                        IconButton(onClick = { j2Score++ }) {
                            Icon(Icons.Default.Add, contentDescription = "Sumar", tint = paleta.texto)
                        }
                    }
                }

                HorizontalDivider(color = paleta.borde)

                Text(
                    text = "Ganador (avanza automáticamente)",
                    color = paleta.textoSuave,
                    fontSize = 12.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = ganador == 1,
                        enabled = j1Nombre.isNotBlank(),
                        onClick = {
                            ganador = if (ganador == 1) 0 else 1
                            if (ganador == 1) enVivo = false
                        },
                        label = {
                            Text(
                                text = j1Nombre.ifBlank { "J1" },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = paleta.ganador,
                            selectedLabelColor = Color.White,
                            labelColor = paleta.texto
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    FilterChip(
                        selected = ganador == 2,
                        enabled = j2Nombre.isNotBlank(),
                        onClick = {
                            ganador = if (ganador == 2) 0 else 2
                            if (ganador == 2) enVivo = false
                        },
                        label = {
                            Text(
                                text = j2Nombre.ifBlank { "J2" },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = paleta.ganador,
                            selectedLabelColor = Color.White,
                            labelColor = paleta.texto
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Partida en curso (LIVE)", color = paleta.texto)
                    Switch(
                        checked = enVivo,
                        onCheckedChange = {
                            enVivo = it
                            if (it) ganador = 0
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = paleta.acento
                        )
                    )
                }

                OutlinedButton(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        j1Score = 0
                        j2Score = 0
                        ganador = 0
                        enVivo = false
                    }
                ) {
                    Icon(
                        Icons.Default.RemoveCircleOutline,
                        contentDescription = null,
                        tint = paleta.textoSuave
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Limpiar resultado", color = paleta.textoSuave)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !guardando,
                colors = ButtonDefaults.buttonColors(
                    containerColor = paleta.acento,
                    contentColor = paleta.onAcento
                ),
                onClick = {
                    guardando = true
                    val cambios = mapOf<String, Any>(
                        "j1Nombre" to j1Nombre.trim(),
                        "j2Nombre" to j2Nombre.trim(),
                        "j1Score" to j1Score,
                        "j2Score" to j2Score,
                        "ganador" to ganador,
                        "enVivo" to enVivo
                    )
                    BracketRepository.actualizarPartida(
                        torneoId = torneo.id,
                        partidaId = partida.id,
                        cambios = cambios,
                        onOk = {
                            guardando = false
                            Toast.makeText(context, "Partida actualizada", Toast.LENGTH_SHORT).show()
                            onGuardado()
                        },
                        onError = { err ->
                            guardando = false
                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            ) {
                Text(if (guardando) "Guardando..." else "Guardar")
            }
        },
        dismissButton = {
            TextButton(enabled = !guardando, onClick = onDismiss) {
                Text("Cancelar", color = paleta.textoSuave)
            }
        }
    )
}

@Composable
private fun DialogoCrearTorneo(
    paleta: ColoresBracket,
    onDismiss: () -> Unit,
    onCreado: (Int) -> Unit
) {
    val context = LocalContext.current
    val flujoMiembros = remember(ServidorPc.version) { MiembrosRepository.observarMiembros() }
    val miembros by flujoMiembros.collectAsState(initial = emptyList())

    val fechaHoy = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
    }
    var nombre by remember { mutableStateOf("") }
    var fecha by remember { mutableStateOf(fechaHoy) }
    var mejorDe by remember { mutableIntStateOf(3) }
    var mezclar by remember { mutableStateOf(true) }
    var busqueda by remember { mutableStateOf("") }
    var invitado by remember { mutableStateOf("") }
    val seleccionados = remember { mutableStateListOf<String>() }
    val invitados = remember { mutableStateListOf<String>() }
    var creando by remember { mutableStateOf(false) }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = paleta.texto,
        unfocusedTextColor = paleta.texto,
        focusedLabelColor = paleta.acento,
        unfocusedLabelColor = paleta.textoSuave,
        focusedBorderColor = paleta.acento,
        unfocusedBorderColor = paleta.borde
    )

    val filtrados = miembros.filter { m ->
        val q = busqueda.trim()
        q.isEmpty() || m.nickname.contains(q, ignoreCase = true) || m.nombreReal.contains(q, ignoreCase = true)
    }.sortedBy { if (it.posicionUltimoTorneo <= 0) Int.MAX_VALUE else it.posicionUltimoTorneo }

    val totalJugadores = seleccionados.size + invitados.size

    AlertDialog(
        onDismissRequest = { if (!creando) onDismiss() },
        containerColor = paleta.tarjetaElevada,
        titleContentColor = paleta.texto,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = paleta.acento)
                Text("Nuevo torneo", fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { if (it.length <= 50) nombre = it },
                    label = { Text("Nombre del torneo") },
                    placeholder = { Text("Ej. Torneo Semanal #12") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = fecha,
                    onValueChange = { if (it.length <= 20) fecha = it },
                    label = { Text("Fecha") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Formato:", color = paleta.textoSuave, fontSize = 12.sp)
                    FilterChip(
                        selected = mejorDe == 3,
                        onClick = { mejorDe = 3 },
                        label = { Text("Bo3") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = paleta.acento,
                            selectedLabelColor = paleta.onAcento,
                            labelColor = paleta.texto
                        )
                    )
                    FilterChip(
                        selected = mejorDe == 5,
                        onClick = { mejorDe = 5 },
                        label = { Text("Bo5") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = paleta.acento,
                            selectedLabelColor = paleta.onAcento,
                            labelColor = paleta.texto
                        )
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mezclar llaves al azar", color = paleta.texto, fontSize = 13.sp)
                    Switch(
                        checked = mezclar,
                        onCheckedChange = { mezclar = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = paleta.acento
                        )
                    )
                }

                HorizontalDivider(color = paleta.borde)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Participantes ($totalJugadores / 64)",
                        color = paleta.texto,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    TextButton(onClick = {
                        if (seleccionados.size == miembros.size) {
                            seleccionados.clear()
                        } else {
                            seleccionados.clear()
                            miembros.take(64).forEach { seleccionados.add(it.boleta) }
                        }
                    }) {
                        Text(
                            text = if (seleccionados.size == miembros.size && miembros.isNotEmpty()) "Quitar" else "Todos",
                            color = paleta.ganador,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = invitado,
                        onValueChange = { if (it.length <= 24) invitado = it },
                        label = { Text("Agregar invitado") },
                        singleLine = true,
                        colors = coloresCampo,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        colors = ButtonDefaults.buttonColors(
                            containerColor = paleta.acento,
                            contentColor = paleta.onAcento
                        ),
                        enabled = invitado.isNotBlank() && totalJugadores < 64,
                        onClick = {
                            invitados.add(invitado.trim())
                            invitado = ""
                        }
                    ) {
                        Text("+")
                    }
                }

                if (invitados.isNotEmpty()) {
                    invitados.toList().forEachIndexed { idx, nombreInv ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(paleta.tarjeta)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                nombreInv,
                                color = paleta.texto,
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp
                            )
                            IconButton(
                                modifier = Modifier.size(28.dp),
                                onClick = { invitados.removeAt(idx) }
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Quitar",
                                    tint = paleta.enVivo,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = busqueda,
                    onValueChange = { busqueda = it },
                    label = { Text("Buscar miembro") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = null,
                            tint = paleta.textoSuave
                        )
                    },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    filtrados.forEach { m ->
                        val marcado = m.boleta in seleccionados
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (marcado) seleccionados.remove(m.boleta)
                                    else if (totalJugadores < 64) seleccionados.add(m.boleta)
                                }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = marcado,
                                onCheckedChange = {
                                    if (marcado) seleccionados.remove(m.boleta)
                                    else if (totalJugadores < 64) seleccionados.add(m.boleta)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = paleta.acento,
                                    uncheckedColor = paleta.textoSuave
                                )
                            )
                            if (m.personajePrincipal.isNotEmpty()) {
                                ImagenPersonaje(m.personajePrincipal, 22.dp)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(
                                text = m.nickname,
                                color = paleta.texto,
                                fontSize = 13.sp,
                                modifier = Modifier.weight(1f)
                            )
                            if (m.posicionUltimoTorneo > 0) {
                                Text(
                                    text = "#${m.posicionUltimoTorneo}",
                                    color = paleta.ganador,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !creando && nombre.isNotBlank() && totalJugadores >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = paleta.acento,
                    contentColor = paleta.onAcento
                ),
                onClick = {
                    creando = true
                    val mapaMiembros = miembros.associateBy { it.boleta }
                    val seeds = mutableListOf<JugadorSeed>()
                    seleccionados.forEach { b ->
                        val m = mapaMiembros[b]
                        if (m != null) {
                            seeds.add(
                                JugadorSeed(
                                    boleta = m.boleta,
                                    nombre = m.nickname,
                                    personaje = m.personajePrincipal
                                )
                            )
                        }
                    }
                    invitados.forEach { g ->
                        seeds.add(JugadorSeed(nombre = g))
                    }
                    BracketRepository.crearTorneo(
                        nombre = nombre,
                        fecha = fecha,
                        mejorDe = mejorDe,
                        jugadores = seeds,
                        mezclar = mezclar,
                        onOk = { idNuevo ->
                            creando = false
                            Toast.makeText(context, "Bracket creado", Toast.LENGTH_SHORT).show()
                            onCreado(idNuevo)
                        },
                        onError = { err ->
                            creando = false
                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            ) {
                Text(if (creando) "Creando..." else "Crear bracket")
            }
        },
        dismissButton = {
            TextButton(enabled = !creando, onClick = onDismiss) {
                Text("Cancelar", color = paleta.textoSuave)
            }
        }
    )
}
