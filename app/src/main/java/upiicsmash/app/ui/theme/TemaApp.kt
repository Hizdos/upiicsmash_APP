package upiicsmash.app

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

object TemaApp {
    const val SISTEMA = "sistema"
    const val CLARO = "claro"
    const val OSCURO = "oscuro"
}

class OpcionTemaApp(val id: String, val nombre: String, val colores: List<Color>)

object OpcionesTemaApp {
    val todas: List<OpcionTemaApp> = listOf(
        OpcionTemaApp(TemaApp.SISTEMA, "Automático (según el teléfono)", listOf(Color.White, Color(0xFF1C1B1F))),
        OpcionTemaApp(TemaApp.CLARO, "Claro", listOf(Color.White, Color(0xFFE0E0E0))),
        OpcionTemaApp(TemaApp.OSCURO, "Oscuro", listOf(Color(0xFF1C1B1F), Color.Black))
    ) + Temas.todos.map { OpcionTemaApp(it.id, it.nombre, it.colores) }

    fun opcion(id: String): OpcionTemaApp =
        todas.firstOrNull { it.id == id } ?: todas.first()
}

object Preferencias {
    private const val ARCHIVO = "preferencias"
    private const val CLAVE_TEMA = "tema_app"

    private var almacen: SharedPreferences? = null

    var tema by mutableStateOf(TemaApp.SISTEMA)
        private set

    fun iniciar(context: Context) {
        val preferencias = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        almacen = preferencias
        val guardado = preferencias.getString(CLAVE_TEMA, TemaApp.SISTEMA) ?: TemaApp.SISTEMA
        tema = if (OpcionesTemaApp.todas.any { it.id == guardado }) guardado else TemaApp.SISTEMA
    }

    fun elegirTema(id: String) {
        tema = id
        almacen?.edit()?.putString(CLAVE_TEMA, id)?.apply()
    }
}

@Composable
private fun MuestraApariencia(opcion: OpcionTemaApp) {
    Box(
        modifier = Modifier
            .size(40.dp, 28.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Brush.horizontalGradient(opcion.colores))
    )
}

@Composable
fun SelectorTemaApp(modifier: Modifier = Modifier) {
    var expandido by remember { mutableStateOf(false) }
    val actual = OpcionesTemaApp.opcion(Preferencias.tema)
    Box(modifier = modifier) {
        OutlinedTextField(
            value = actual.nombre,
            onValueChange = {},
            readOnly = true,
            label = { Text("Apariencia") },
            leadingIcon = { MuestraApariencia(actual) },
            trailingIcon = {
                IconButton(onClick = { expandido = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir apariencia")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            OpcionesTemaApp.todas.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion.nombre) },
                    leadingIcon = { MuestraApariencia(opcion) },
                    onClick = {
                        Preferencias.elegirTema(opcion.id)
                        expandido = false
                    }
                )
            }
        }
    }
}