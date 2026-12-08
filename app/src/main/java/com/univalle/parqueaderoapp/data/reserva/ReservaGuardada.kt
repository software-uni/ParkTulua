package com.univalle.parqueaderoapp.data.reserva

import java.time.Instant

enum class EstadoReserva {
    PENDIENTE, CONFIRMADA, UTILIZADA, CANCELADA, VENCIDA;

    /** Pendiente o confirmada: la reserva sigue vigente. */
    val activa: Boolean get() = this == PENDIENTE || this == CONFIRMADA

    companion object {
        fun desdeCodigo(codigo: String): EstadoReserva? = when (codigo) {
            "pendiente" -> PENDIENTE
            "confirmada" -> CONFIRMADA
            "utilizada" -> UTILIZADA
            "cancelada" -> CANCELADA
            "vencida" -> VENCIDA
            else -> null
        }
    }
}

/** Reserva de una cuenta, tal como se muestra en "reservas guardadas". */
data class ReservaGuardada(
    val id: String,
    val parqueaderoNombre: String,
    val tipoVehiculo: String?,
    val placa: String?,
    val estado: EstadoReserva,
    /** Instante límite para llegar. */
    val venceEn: Instant,
    val creadaEn: Instant,
    val enParqueadero: Boolean = false,
)
