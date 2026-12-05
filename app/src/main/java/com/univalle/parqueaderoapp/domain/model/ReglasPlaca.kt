package com.univalle.parqueaderoapp.domain.model

/** Reglas de la placa. No depende de pantallas ni de red. */
object ReglasPlaca {

    private val FORMATO_AUTOMOVIL = Regex("^[A-Z]{3}\\d{3}$")
    private val FORMATO_MOTOCICLETA = Regex("^[A-Z]{3}\\d{2}[A-Z]?$")

    /** Mayúsculas, sin espacios ni guiones: " tul-482 " queda "TUL482". */
    fun normalizar(texto: String): String =
        texto.uppercase().filter { it in 'A'..'Z' || it in '0'..'9' }

    /** Devuelve (es válida, mensaje de error). */
    fun validar(
        placa: String,
        tipoCodigo: String?,
        requierePlaca: Boolean
    ): Pair<Boolean, String?> {
        if (tipoCodigo == null || !requierePlaca) return Pair(true, null)
        if (placa.isEmpty()) return Pair(false, null)

        return when (tipoCodigo.uppercase()) {
            "AUTO", "AUTOMOVIL" ->
                if (FORMATO_AUTOMOVIL.matches(placa)) Pair(true, null)
                else Pair(false, "El auto requiere 3 letras y 3 números (Ej: ABC123)")
            "MOTO", "MOTOCICLETA" ->
                if (FORMATO_MOTOCICLETA.matches(placa)) Pair(true, null)
                else Pair(false, "La placa de una motocicleta debe tener 3 letras, 2 números y 1 letra (ej: ABC12D)")
            else -> Pair(true, null)
        }
    }
}