package upiicsmash.app

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object Sesion {
    const val CLAVE_ADMIN = "UPIICSMASH"

    var boleta by mutableStateOf("")
    var esAdmin by mutableStateOf(false)

    fun cerrar() {
        boleta = ""
        esAdmin = false
    }
}