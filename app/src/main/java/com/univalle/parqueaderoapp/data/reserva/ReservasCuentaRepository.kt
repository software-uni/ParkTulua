package com.univalle.parqueaderoapp.data.reserva

interface ReservasCuentaRepository {
    /** Reservas de la cuenta con sesión abierta, de la más reciente a la más antigua. */
    suspend fun obtenerReservas(): Result<List<ReservaGuardada>>
}
