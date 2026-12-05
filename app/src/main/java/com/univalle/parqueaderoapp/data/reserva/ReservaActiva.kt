package com.univalle.parqueaderoapp.data.reserva

/** Reserva vigente (pendiente o confirmada) de quien tiene la sesión abierta. */
data class ReservaActiva(
    val id: String,
    val parqueaderoNombre: String,
    /** Ej. «Automóvil». null si el tipo no se pudo leer. */
    val tipoVehiculo: String?,
    /** null si el tipo de vehículo no requiere placa. */
    val placa: String?,
    val confirmada: Boolean,
    /** Código manual de ingreso. null si todavía no se pudo obtener. */
    val codigoIngreso: String? = null,
)
