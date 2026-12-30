package upiicsmash.app

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlin.math.roundToInt

@Composable
private fun colorPastel(valor: Number, paleta: ColoresBracket): Color {
    val v = valor.toDouble()
    return when {
        v <= 0.0 -> paleta.textoSuave
        v < 4.0 -> Color(0xFFE53935)
        v < 7.0 -> paleta.ambar
        else -> paleta.verde
    }
}

@Composable
private fun EncabezadoProfesores(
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = paleta.texto
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(paleta.acentoOscuro)
                    .border(1.5.dp, paleta.acento, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Cake,
                    contentDescription = null,
                    tint = paleta.acento,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    color = paleta.texto,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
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
                        listOf(paleta.acento, paleta.acento.copy(alpha = 0.3f), Color.Transparent)
                    )
                )
        )
    }
}

@Composable
private fun FilaPasteles(
    cantidad: Int,
    paleta: ColoresBracket,
    tamanoIcono: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val lleno = colorPastel(cantidad, paleta)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..10) {
            Icon(
                imageVector = Icons.Default.Cake,
                contentDescription = null,
                tint = if (i <= cantidad) lleno else paleta.textoSuave.copy(alpha = 0.25f),
                modifier = Modifier.size(tamanoIcono)
            )
        }
    }
}

@Composable
private fun SelectorPasteles(
    valor: Int,
    paleta: ColoresBracket,
    onCambio: (Int) -> Unit
) {
    val colorActivo = colorPastel(valor, paleta)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Cake,
                contentDescription = null,
                tint = colorActivo,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "$valor / 10 pasteles",
                color = paleta.texto,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Text(
            text = PastelesUtils.descripcion(valor),
            color = colorActivo,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
        // Dos filas de 5 para que sea cómodo de tocar en cualquier teléfono
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(1..5, 6..10).forEach { rango ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    for (n in rango) {
                        val activo = n <= valor
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (activo) colorActivo.copy(alpha = 0.20f) else paleta.tarjeta
                                )
                                .border(
                                    1.dp,
                                    if (activo) colorActivo else paleta.borde,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onCambio(n) }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cake,
                                contentDescription = "$n pasteles",
                                tint = if (activo) colorActivo else paleta.textoSuave.copy(alpha = 0.35f),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = n.toString(),
                                color = if (activo) paleta.texto else paleta.textoSuave,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfesoresScreen(navController: NavController) {
    val paleta = paletaBracketActual()
    val flujo = remember(ServidorPc.version) { ProfesoresRepository.observarProfesores() }
    val profesores by flujo.collectAsState(initial = emptyList())
    var busqueda by rememberSaveable { mutableStateOf("") }
    var orden by rememberSaveable { mutableStateOf("mejor") }
    var mostrarCrear by remember { mutableStateOf(false) }

    val usuarioActual = remember(Sesion.boleta, Sesion.esAdmin) {
        if (Sesion.esAdmin) {
            null
        } else {
            CacheLocal.leer(CacheLocal.nombreMiembro(Sesion.boleta))
        }
    }
    val nombreCreador = remember(usuarioActual, Sesion.esAdmin, Sesion.boleta) {
        when {
            Sesion.esAdmin -> "Administrador"
            usuarioActual != null -> try {
                org.json.JSONObject(usuarioActual).optString("nickname").ifEmpty { Sesion.boleta }
            } catch (_: Exception) {
                Sesion.boleta
            }
            else -> Sesion.boleta
        }
    }

    if (mostrarCrear) {
        DialogoCrearProfesor(
            paleta = paleta,
            creadoPorBoleta = if (Sesion.esAdmin) "ADMIN" else Sesion.boleta,
            creadoPorNombre = nombreCreador,
            onDismiss = { mostrarCrear = false },
            onCreado = { idNuevo ->
                mostrarCrear = false
                navController.navigate(ProfesorDetalle(idNuevo))
            }
        )
    }

    val filtrados = profesores
        .filter { p ->
            val q = busqueda.trim()
            q.isEmpty() ||
                p.nombre.contains(q, ignoreCase = true) ||
                p.materia.contains(q, ignoreCase = true) ||
                p.academia.contains(q, ignoreCase = true)
        }
        .let { lista ->
            when (orden) {
                "peor" -> lista.sortedWith(
                    compareBy<ProfesorResumen> { if (it.totalResenas == 0) 99.0 else it.promedioPasteles }
                        .thenByDescending { it.totalResenas }
                )
                "recientes" -> lista.sortedByDescending { it.id }
                else -> lista.sortedWith(
                    compareByDescending<ProfesorResumen> { it.totalResenas > 0 }
                        .thenByDescending { it.promedioPasteles }
                        .thenByDescending { it.totalResenas }
                )
            }
        }

    Scaffold(
        containerColor = paleta.fondo,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { mostrarCrear = true },
                containerColor = paleta.acento,
                contentColor = paleta.onAcento
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Crear perfil de profesor")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(paleta.fondo, paleta.fondoGradiente.last())))
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            EncabezadoProfesores(
                paleta = paleta,
                titulo = "Reseñas de Profes",
                subtitulo = "Calificación de 1 a 10 pasteles · Perfiles creados por alumnos",
                onBack = { navController.popBackStack() }
            )

            AvisoSinConexion()

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                label = { Text("Buscar por profesor, materia o academia") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = paleta.textoSuave
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = paleta.texto,
                    unfocusedTextColor = paleta.texto,
                    focusedLabelColor = paleta.acento,
                    unfocusedLabelColor = paleta.textoSuave,
                    focusedBorderColor = paleta.acento,
                    unfocusedBorderColor = paleta.borde
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("mejor" to "Mejores", "peor" to "Más bajos", "recientes" to "Recientes")
                    .forEach { (id, etiqueta) ->
                        FilterChip(
                            selected = orden == id,
                            onClick = { orden = id },
                            label = { Text(etiqueta, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = paleta.acento,
                                selectedLabelColor = paleta.onAcento,
                                labelColor = paleta.texto
                            )
                        )
                    }
            }

            if (filtrados.isEmpty()) {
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
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = paleta.textoSuave,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (profesores.isEmpty()) {
                                "Aún no hay perfiles de profesores"
                            } else {
                                "No se encontraron coincidencias"
                            },
                            color = paleta.texto,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Pulsa + para crear el perfil de un profesor y calificarlo con pasteles",
                            color = paleta.textoSuave,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtrados, key = { it.id }) { prof ->
                        TarjetaProfesor(
                            profesor = prof,
                            paleta = paleta,
                            onClick = { navController.navigate(ProfesorDetalle(prof.id)) }
                        )
                    }
                    item { Spacer(Modifier.height(72.dp)) }
                }
            }
        }
    }
}

@Composable
private fun TarjetaProfesor(
    profesor: ProfesorResumen,
    paleta: ColoresBracket,
    onClick: () -> Unit
) {
    val forma = RoundedCornerShape(12.dp)
    val acentoScore = colorPastel(profesor.promedioPasteles, paleta)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(paleta.tarjeta)
            .border(1.dp, paleta.borde, forma)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Insignia de puntuación promedio en pasteles
        Column(
            modifier = Modifier
                .width(62.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(acentoScore.copy(alpha = 0.16f))
                .border(1.2.dp, acentoScore, RoundedCornerShape(10.dp))
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Cake,
                contentDescription = null,
                tint = acentoScore,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = PastelesUtils.formatearPromedio(profesor.promedioPasteles),
                color = paleta.texto,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = "/ 10",
                color = paleta.textoSuave,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = profesor.nombre,
                color = paleta.texto,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (profesor.materia.isNotEmpty()) {
                Text(
                    text = profesor.materia,
                    color = paleta.acento,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (profesor.academia.isNotEmpty()) {
                Text(
                    text = profesor.academia,
                    color = paleta.textoSuave,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (profesor.totalResenas > 0) {
                    FilaPasteles(
                        cantidad = profesor.promedioPasteles.roundToInt(),
                        paleta = paleta,
                        tamanoIcono = 11.dp
                    )
                }
                Text(
                    text = when (profesor.totalResenas) {
                        0 -> "Sin reseñas aún"
                        1 -> "1 reseña"
                        else -> "${profesor.totalResenas} reseñas"
                    },
                    color = paleta.textoSuave,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun ProfesorDetalleScreen(navController: NavController, profesorId: Int) {
    val context = LocalContext.current
    val paleta = paletaBracketActual()
    val flujo = remember(profesorId, ServidorPc.version) { ProfesoresRepository.observarProfesor(profesorId) }
    val detalle by flujo.collectAsState(initial = null)
    var mostrarResena by remember { mutableStateOf(false) }
    var confirmarEliminarProf by remember { mutableStateOf(false) }
    var resenaABorrar by remember { mutableStateOf<ResenaProfesor?>(null) }

    val actual = detalle
    val miembroCache = remember(Sesion.boleta, Sesion.esAdmin) {
        if (Sesion.esAdmin) null
        else CacheLocal.leer(CacheLocal.nombreMiembro(Sesion.boleta))
    }
    val autorNombre = remember(miembroCache, Sesion.esAdmin, Sesion.boleta) {
        when {
            Sesion.esAdmin -> "Administrador"
            miembroCache != null -> try {
                org.json.JSONObject(miembroCache).optString("nickname").ifEmpty { Sesion.boleta }
            } catch (_: Exception) {
                Sesion.boleta
            }
            else -> Sesion.boleta
        }
    }
    val autorPersonaje = remember(miembroCache) {
        if (miembroCache != null) try {
            org.json.JSONObject(miembroCache).optString("personajePrincipal")
        } catch (_: Exception) {
            ""
        } else ""
    }

    if (mostrarResena && actual != null) {
        DialogoEscribirResena(
            paleta = paleta,
            profesor = actual.profesor,
            autorBoleta = if (Sesion.esAdmin) "ADMIN" else Sesion.boleta,
            autorNombre = autorNombre,
            autorPersonaje = autorPersonaje,
            onDismiss = { mostrarResena = false },
            onPublicada = { mostrarResena = false }
        )
    }

    if (confirmarEliminarProf && actual != null) {
        AlertDialog(
            onDismissRequest = { confirmarEliminarProf = false },
            containerColor = paleta.tarjetaElevada,
            titleContentColor = paleta.texto,
            textContentColor = paleta.textoSuave,
            title = { Text("Eliminar perfil") },
            text = { Text("¿Seguro que quieres eliminar el perfil de ${actual.profesor.nombre} y todas sus reseñas?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = paleta.acento,
                        contentColor = paleta.onAcento
                    ),
                    onClick = {
                        confirmarEliminarProf = false
                        ProfesoresRepository.eliminarProfesor(
                            id = actual.profesor.id,
                            onOk = {
                                Toast.makeText(context, "Perfil eliminado", Toast.LENGTH_SHORT).show()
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
                TextButton(onClick = { confirmarEliminarProf = false }) {
                    Text("Cancelar", color = paleta.textoSuave)
                }
            }
        )
    }

    resenaABorrar?.let { target ->
        AlertDialog(
            onDismissRequest = { resenaABorrar = null },
            containerColor = paleta.tarjetaElevada,
            titleContentColor = paleta.texto,
            textContentColor = paleta.textoSuave,
            title = { Text("Eliminar reseña") },
            text = { Text("¿Deseas borrar este comentario?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(
                        containerColor = paleta.acento,
                        contentColor = paleta.onAcento
                    ),
                    onClick = {
                        resenaABorrar = null
                        ProfesoresRepository.eliminarResena(
                            profesorId = profesorId,
                            resenaId = target.id,
                            onOk = {
                                Toast.makeText(context, "Reseña eliminada", Toast.LENGTH_SHORT).show()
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
                TextButton(onClick = { resenaABorrar = null }) {
                    Text("Cancelar", color = paleta.textoSuave)
                }
            }
        )
    }

    val puedeEliminarProf = actual != null && (
        Sesion.esAdmin || (Sesion.boleta.isNotEmpty() && actual.profesor.creadoPorBoleta == Sesion.boleta)
    )

    Scaffold(
        containerColor = paleta.fondo,
        floatingActionButton = {
            if (actual != null) {
                FloatingActionButton(
                    onClick = { mostrarResena = true },
                    containerColor = paleta.acento,
                    contentColor = paleta.onAcento
                ) {
                    Icon(Icons.Default.RateReview, contentDescription = "Escribir reseña")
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
            EncabezadoProfesores(
                paleta = paleta,
                titulo = actual?.profesor?.nombre ?: "Perfil de profesor",
                subtitulo = actual?.profesor?.materia?.ifEmpty { "Reseñas con pasteles" } ?: "Cargando...",
                onBack = { navController.popBackStack() },
                acciones = {
                    if (puedeEliminarProf) {
                        IconButton(onClick = { confirmarEliminarProf = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Eliminar perfil",
                                tint = paleta.enVivo
                            )
                        }
                    }
                }
            )

            AvisoSinConexion()

            if (actual == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Cargando perfil...", color = paleta.textoSuave)
                }
                return@Column
            }

            val prof = actual.profesor
            val acentoScore = colorPastel(prof.promedioPasteles, paleta)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Resumen de calificación del profesor
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(paleta.tarjeta)
                            .border(1.2.dp, paleta.borde, RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (prof.academia.isNotEmpty()) {
                            Text(
                                text = prof.academia,
                                color = paleta.textoSuave,
                                fontSize = 12.sp
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cake,
                                contentDescription = null,
                                tint = acentoScore,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = PastelesUtils.formatearPromedio(prof.promedioPasteles),
                                color = paleta.texto,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "/ 10",
                                color = paleta.textoSuave,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        FilaPasteles(
                            cantidad = prof.promedioPasteles.roundToInt(),
                            paleta = paleta,
                            tamanoIcono = 20.dp
                        )
                        Text(
                            text = if (prof.totalResenas == 0) {
                                "Sin calificaciones todavía"
                            } else {
                                "${PastelesUtils.descripcion(prof.promedioPasteles.roundToInt())} · " +
                                    if (prof.totalResenas == 1) "1 reseña" else "${prof.totalResenas} reseñas"
                            },
                            color = paleta.textoSuave,
                            fontSize = 12.sp
                        )
                        if (prof.creadoPorNombre.isNotEmpty()) {
                            Text(
                                text = "Perfil creado por ${prof.creadoPorNombre}",
                                color = paleta.textoSuave.copy(alpha = 0.75f),
                                fontSize = 11.sp
                            )
                        }
                        Button(
                            onClick = { mostrarResena = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = paleta.acento,
                                contentColor = paleta.onAcento
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Agregar comentario y pasteles")
                        }
                    }
                }

                item {
                    Text(
                        text = "Comentarios (${actual.resenas.size})",
                        color = paleta.texto,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }

                if (actual.resenas.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(paleta.tarjeta)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Sé el primero en calificar a este profe con pasteles.",
                                color = paleta.textoSuave,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    items(actual.resenas, key = { it.id }) { resena ->
                        val puedeBorrar = Sesion.esAdmin ||
                            (Sesion.boleta.isNotEmpty() && resena.autorBoleta == Sesion.boleta)
                        TarjetaResena(
                            resena = resena,
                            paleta = paleta,
                            puedeBorrar = puedeBorrar,
                            onBorrar = { resenaABorrar = resena }
                        )
                    }
                }

                item { Spacer(Modifier.height(72.dp)) }
            }
        }
    }
}

@Composable
private fun TarjetaResena(
    resena: ResenaProfesor,
    paleta: ColoresBracket,
    puedeBorrar: Boolean,
    onBorrar: () -> Unit
) {
    val forma = RoundedCornerShape(12.dp)
    val acentoScore = colorPastel(resena.pasteles, paleta)
    val nombreMostrar = if (resena.anonimo) "Anónimo" else resena.autorNombre.ifEmpty { "Miembro" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(paleta.tarjetaElevada)
            .border(1.dp, paleta.borde, forma)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!resena.anonimo && resena.autorPersonaje.isNotEmpty()) {
                ImagenPersonaje(id = resena.autorPersonaje, tamano = 26.dp)
                Spacer(Modifier.width(8.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nombreMostrar,
                    color = paleta.texto,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                val meta = listOfNotNull(
                    resena.materia.takeIf { it.isNotEmpty() },
                    PastelesUtils.formatearFecha(resena.creadoEn).takeIf { it.isNotEmpty() }
                ).joinToString(" · ")
                if (meta.isNotEmpty()) {
                    Text(text = meta, color = paleta.textoSuave, fontSize = 10.sp)
                }
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(acentoScore.copy(alpha = 0.18f))
                    .border(1.dp, acentoScore, RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Cake,
                    contentDescription = null,
                    tint = acentoScore,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${resena.pasteles}/10",
                    color = paleta.texto,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp
                )
            }
            if (puedeBorrar) {
                IconButton(onClick = onBorrar, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar reseña",
                        tint = paleta.enVivo,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        FilaPasteles(cantidad = resena.pasteles, paleta = paleta, tamanoIcono = 13.dp)

        if (resena.comentario.isNotEmpty()) {
            Text(
                text = resena.comentario,
                color = paleta.texto,
                fontSize = 14.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
private fun DialogoCrearProfesor(
    paleta: ColoresBracket,
    creadoPorBoleta: String,
    creadoPorNombre: String,
    onDismiss: () -> Unit,
    onCreado: (Int) -> Unit
) {
    val context = LocalContext.current
    var nombre by remember { mutableStateOf("") }
    var materia by remember { mutableStateOf("") }
    var academia by remember { mutableStateOf("") }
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.School, contentDescription = null, tint = paleta.acento)
                Text("Nuevo perfil de profe", fontWeight = FontWeight.ExtraBold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { if (it.length <= 70) nombre = it },
                    label = { Text("Nombre del profesor") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = materia,
                    onValueChange = { if (it.length <= 70) materia = it },
                    label = { Text("Materia principal (opcional)") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = academia,
                    onValueChange = { if (it.length <= 70) academia = it },
                    label = { Text("Academia / carrera (opcional)") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !guardando && nombre.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(
                    containerColor = paleta.acento,
                    contentColor = paleta.onAcento
                ),
                onClick = {
                    guardando = true
                    ProfesoresRepository.crearProfesor(
                        nombre = nombre,
                        materia = materia,
                        academia = academia,
                        creadoPorBoleta = creadoPorBoleta,
                        creadoPorNombre = creadoPorNombre,
                        onOk = { idNuevo ->
                            guardando = false
                            Toast.makeText(context, "Perfil creado", Toast.LENGTH_SHORT).show()
                            onCreado(idNuevo)
                        },
                        onError = { err ->
                            guardando = false
                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            ) {
                Text(if (guardando) "Creando..." else "Crear")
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
private fun DialogoEscribirResena(
    paleta: ColoresBracket,
    profesor: ProfesorResumen,
    autorBoleta: String,
    autorNombre: String,
    autorPersonaje: String,
    onDismiss: () -> Unit,
    onPublicada: () -> Unit
) {
    val context = LocalContext.current
    var pasteles by remember { mutableIntStateOf(8) }
    var materia by remember { mutableStateOf(profesor.materia) }
    var comentario by remember { mutableStateOf("") }
    var anonimo by remember { mutableStateOf(false) }
    var enviando by remember { mutableStateOf(false) }

    val coloresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = paleta.texto,
        unfocusedTextColor = paleta.texto,
        focusedLabelColor = paleta.acento,
        unfocusedLabelColor = paleta.textoSuave,
        focusedBorderColor = paleta.acento,
        unfocusedBorderColor = paleta.borde
    )

    AlertDialog(
        onDismissRequest = { if (!enviando) onDismiss() },
        containerColor = paleta.tarjetaElevada,
        titleContentColor = paleta.texto,
        title = {
            Text(
                text = "Calificar a ${profesor.nombre}",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SelectorPasteles(
                    valor = pasteles,
                    paleta = paleta,
                    onCambio = { pasteles = it }
                )
                HorizontalDivider(color = paleta.borde)
                OutlinedTextField(
                    value = materia,
                    onValueChange = { if (it.length <= 70) materia = it },
                    label = { Text("Materia que tomaste (opcional)") },
                    singleLine = true,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { if (it.length <= 500) comentario = it },
                    label = { Text("Comentario") },
                    placeholder = { Text("Cuenta cómo explica, evalúa o si lo recomiendas...") },
                    minLines = 3,
                    maxLines = 6,
                    colors = coloresCampo,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Publicar como anónimo", color = paleta.texto, fontSize = 13.sp)
                    Switch(
                        checked = anonimo,
                        onCheckedChange = { anonimo = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = paleta.acento
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !enviando && comentario.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = paleta.acento,
                    contentColor = paleta.onAcento
                ),
                onClick = {
                    enviando = true
                    ProfesoresRepository.agregarResena(
                        profesorId = profesor.id,
                        autorBoleta = autorBoleta,
                        autorNombre = autorNombre,
                        autorPersonaje = autorPersonaje,
                        pasteles = pasteles,
                        materia = materia,
                        comentario = comentario,
                        anonimo = anonimo,
                        onOk = {
                            enviando = false
                            Toast.makeText(context, "Reseña publicada", Toast.LENGTH_SHORT).show()
                            onPublicada()
                        },
                        onError = { err ->
                            enviando = false
                            Toast.makeText(context, err, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            ) {
                Text(if (enviando) "Publicando..." else "Publicar")
            }
        },
        dismissButton = {
            TextButton(enabled = !enviando, onClick = onDismiss) {
                Text("Cancelar", color = paleta.textoSuave)
            }
        }
    )
}
