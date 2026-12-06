package com.univalle.parqueaderoapp.data.reserva

import java.time.Instant
/** Reserva vigente (pendiente o confirmada) de quien tiene la sesión abierta. */
data class ReservaActiva(
    val id: String,
    val parqueaderoNombre: String,
    val parqueaderoDireccion: String = "",
    val latitud: Double? = null,
    val longitud: Double? = null,
    val tipoVehiculo: String?,
    val placa: String?,
    val confirmada: Boolean,
    val venceEn: Instant? = null,
    val creadaEn: Instant? = null,
    val duracionHoras: Int? = null,
    val tarifaHora: Double? = null,
    val montoPagado: Double? = null,
    val pagadoOnline: Boolean = false,
    val codigoIngreso: String? = null,
)