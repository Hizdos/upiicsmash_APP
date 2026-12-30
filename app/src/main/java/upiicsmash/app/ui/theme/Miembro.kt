package upiicsmash.app

data class Miembro(
    val nombreReal: String = "",
    val nickname: String = "",
    val boleta: String = "",
    val carrera: String = "",
    val fotoUrl: String = "",
    val posicionUltimoTorneo: Int = 0,
    val personajePrincipal: String = "",
    val estado: String = "activo",
    val procedencia: String = "",
    val suspensionHasta: Long = 0L,
    val marco: String = "ninguno",
    val fondo: String = "",
    val fondoPropio: String = "",
    val tema: String = "",
    val tarjeta: String = "",
    val tarjetaFondo: String = "",
    val telefono: String = "",
    val correo: String = "",
    val mostrarTelefono: Boolean = false,
    val mostrarCorreo: Boolean = false,
    val tienePassword: Boolean = false
)

object Validacion {
    const val CARRERA_EXTERNO = "Externo al IPN"
    const val MIN_PASSWORD = 4

    val carreras = listOf(
        "Ingeniería Industrial",
        "Ingeniería en Informática",
        "Ingeniería en Transporte",
        "Ingeniería Ferroviaria",
        "Licenciatura en Administración Industrial",
        "Licenciatura en Ciencias de la Informática",
        "Licenciatura en Administración y Desarrollo Empresarial",
        "Otra carrera del IPN"
    )

    private val REGEX_CORREO = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

    fun boletaValida(boleta: String): Boolean =
        boleta.length in 8..10 && boleta.all { it.isDigit() }

    fun esExterno(miembro: Miembro): Boolean =
        miembro.procedencia == Procedencias.externo.id || miembro.boleta.startsWith("EXT")

    fun esIdValido(id: String): Boolean =
        boletaValida(id) || (id.startsWith("EXT") && id.length > 3 && id.drop(3).all { it.isDigit() })

    fun limpiarTelefono(telefono: String): String =
        telefono.filter { it.isDigit() }

    fun normalizarCorreo(correo: String): String =
        correo.trim().lowercase()

    fun telefonoValido(telefono: String): Boolean {
        val digitos = limpiarTelefono(telefono)
        return digitos.length in 10..15
    }

    fun correoValido(correo: String): Boolean =
        REGEX_CORREO.matches(normalizarCorreo(correo))

    fun passwordValida(password: String): Boolean =
        password.isEmpty() || password.length >= MIN_PASSWORD

    fun carreraValida(carrera: String, esExterno: Boolean = false): Boolean =
        if (esExterno) true else carrera in carreras

    fun nombreValido(nombre: String): Boolean =
        nombre.trim().length >= 3 && nombre.all { it.isLetter() || it == ' ' }

    fun nicknameValido(nickname: String): Boolean = nickname.trim().length in 2..20

    fun personajeValido(id: String): Boolean = Personajes.lista.any { it.id == id }

    fun procedenciaValida(id: String): Boolean = Procedencias.todas.any { it.id == id }
}
