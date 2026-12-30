package upiicsmash.app

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
object Login

@Serializable
object Listado

@Serializable
object Registro

@Serializable
data class Detalle(val boleta: String)

@Serializable
data class PersonalizarTarjeta(val boleta: String)

@Serializable
object Torneos

@Serializable
data class BracketDetalle(val torneoId: Int)

@Serializable
object Profesores

@Serializable
data class ProfesorDetalle(val profesorId: Int)

@Composable
fun NavManager(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Login, modifier = modifier) {
        composable<Login> {
            LoginScreen(navController)
        }
        composable<Listado> {
            ListadoMiembrosScreen(navController)
        }
        composable<Registro> {
            RegistroMiembroScreen(navController)
        }
        composable<Detalle> { entrada ->
            val detalle = entrada.toRoute<Detalle>()
            DetallePerfilScreen(navController, detalle.boleta)
        }
        composable<PersonalizarTarjeta> { entrada ->
            val ruta = entrada.toRoute<PersonalizarTarjeta>()
            PersonalizarTarjetaScreen(navController, ruta.boleta)
        }
        composable<Torneos> {
            TorneosScreen(navController)
        }
        composable<BracketDetalle> { entrada ->
            val ruta = entrada.toRoute<BracketDetalle>()
            BracketDetalleScreen(navController, ruta.torneoId)
        }
        composable<Profesores> {
            ProfesoresScreen(navController)
        }
        composable<ProfesorDetalle> { entrada ->
            val ruta = entrada.toRoute<ProfesorDetalle>()
            ProfesorDetalleScreen(navController, ruta.profesorId)
        }
    }
}
