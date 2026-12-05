package com.univalle.parqueaderoapp.data.fidelizacion

/** Avance de sellos del conductor en un parqueadero. */
data class SellosParqueadero(
    val parqueaderoId: String,
    val parqueaderoNombre: String,
    val requeridos: Int,
    val horasRecompensa: Int,
    val saldo: Int,
    val recompensaDisponible: Boolean,
) {
    /** Sellos que se pintan: nunca más que los requeridos. */
    val sellosVisibles: Int get() = saldo.coerceIn(0, requeridos)
    val faltan: Int get() = (requeridos - saldo).coerceAtLeast(0)
}
